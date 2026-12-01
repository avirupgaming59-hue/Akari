package com.akari.reader.core.ecosystem

import com.akari.reader.data.local.UniversalExtensionEntity
import com.akari.reader.data.network.EcosystemBridgeClient
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Manages lazy initialization, memory-bounded LRU residency, execution isolation,
 * crash recovery, and cleanup of extension runtimes across AKARI.
 */
class UniversalRuntimeManager(
    private val bridgeClient: EcosystemBridgeClient,
    private val maxResidentRuntimes: Int = 3,
) {
    private val lock = Mutex()
    private val activeAdapters = object : LinkedHashMap<RuntimeKind, RuntimeAdapter>(8, 0.75f, true) {}
    private val failureCounts = mutableMapOf<RuntimeKind, Int>()

    suspend fun getOrInitializeRuntime(kind: RuntimeKind): Result<RuntimeAdapter> = lock.withLock {
        val existing = activeAdapters[kind]
        if (existing != null) {
            return Result.success(existing)
        }

        // Evict least-recently-used runtime(s) before initializing a new one so unused engines stay out of RAM
        while (activeAdapters.size >= maxResidentRuntimes) {
            val eldestKey = activeAdapters.keys.firstOrNull() ?: break
            val evicted = activeAdapters.remove(eldestKey)
            runCatching { evicted?.release() }
        }

        val adapter = createAdapter(kind)
        val initRes = adapter.initialize()
        if (initRes.isSuccess) {
            activeAdapters[kind] = adapter
            failureCounts[kind] = 0
            Result.success(adapter)
        } else {
            Result.failure(initRes.exceptionOrNull() ?: IllegalStateException("Failed to initialize ${kind.label}"))
        }
    }

    suspend fun executeIsolated(
        extension: UniversalExtensionEntity,
        input: RuntimeExecutionInput,
    ): Result<RuntimeExecutionOutput> {
        val kind = runCatching { RuntimeKind.valueOf(extension.runtimeKind) }
            .getOrDefault(RuntimeKind.HTTP_API_BRIDGE)

        val adapter = getOrInitializeRuntime(kind).getOrElse { return Result.failure(it) }
        return try {
            val res = adapter.execute(extension, input)
            if (res.isFailure) {
                recordFaultAndRecoverIfNeeded(kind)
            } else {
                lock.withLock { failureCounts[kind] = 0 }
            }
            res
        } catch (t: Throwable) {
            recoverRuntime(kind)
            Result.failure(
                IllegalStateException(
                    "Recovered from runtime fault (${kind.label}): ${t.localizedMessage ?: "unknown"}",
                    t,
                ),
            )
        }
    }

    suspend fun verifyExtensionExecution(extension: UniversalExtensionEntity): ExecutionVerificationResult {
        val kind = runCatching { RuntimeKind.valueOf(extension.runtimeKind) }
            .getOrDefault(RuntimeKind.HTTP_API_BRIDGE)

        val adapter = getOrInitializeRuntime(kind).getOrElse { err ->
            return ExecutionVerificationResult(
                extensionId = extension.id,
                isVerifiedExecutable = false,
                runtimeKind = kind,
                elapsedMs = 0L,
                summary = "Runtime initialization failed",
                error = err.localizedMessage,
            )
        }
        return try {
            adapter.verify(extension)
        } catch (t: Throwable) {
            recoverRuntime(kind)
            ExecutionVerificationResult(
                extensionId = extension.id,
                isVerifiedExecutable = false,
                runtimeKind = kind,
                elapsedMs = 0L,
                summary = "Crash recovered during verification",
                error = t.localizedMessage ?: "Execution fault",
            )
        }
    }

    suspend fun evictIdleRuntimes(keepKind: RuntimeKind? = null) = lock.withLock {
        val iterator = activeAdapters.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.key != keepKind) {
                runCatching { entry.value.release() }
                iterator.remove()
            }
        }
    }

    suspend fun activeRuntimeKinds(): Set<RuntimeKind> = lock.withLock {
        activeAdapters.keys.toSet()
    }

    private suspend fun recordFaultAndRecoverIfNeeded(kind: RuntimeKind) {
        val faults = lock.withLock {
            val count = (failureCounts[kind] ?: 0) + 1
            failureCounts[kind] = count
            count
        }
        if (faults >= 2) {
            recoverRuntime(kind)
        }
    }

    private suspend fun recoverRuntime(kind: RuntimeKind) = lock.withLock {
        val adapter = activeAdapters.remove(kind)
        runCatching { adapter?.release() }
        failureCounts[kind] = 0
    }

    private fun createAdapter(kind: RuntimeKind): RuntimeAdapter = when (kind) {
        RuntimeKind.JAVASCRIPT -> SandboxedJsTsRuntimeAdapter(RuntimeKind.JAVASCRIPT)
        RuntimeKind.TYPESCRIPT -> SandboxedJsTsRuntimeAdapter(RuntimeKind.TYPESCRIPT)
        RuntimeKind.DECLARATIVE_RULE -> DeclarativeRuleRuntimeAdapter(bridgeClient)
        RuntimeKind.HTTP_API_BRIDGE -> HttpApiBridgeRuntimeAdapter(RuntimeKind.HTTP_API_BRIDGE, bridgeClient)
        RuntimeKind.LIVE_SERVER_BRIDGE -> HttpApiBridgeRuntimeAdapter(RuntimeKind.LIVE_SERVER_BRIDGE, bridgeClient)
        RuntimeKind.PROTOBUF_SCHEMA -> ProtobufSchemaRuntimeAdapter()
        RuntimeKind.WASM_INSPECTOR_BRIDGE -> WasmInspectorBridgeRuntimeAdapter()
        RuntimeKind.DART_BRIDGE,
        RuntimeKind.LUA_BRIDGE,
        RuntimeKind.NATIVE_BINARY_UNSUPPORTED,
        -> ExternalBridgeOrUnsupportedAdapter(kind)
    }
}
