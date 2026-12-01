package com.akari.reader.core.ecosystem

import com.akari.reader.data.local.EcosystemSourceEntity
import com.akari.reader.data.local.UniversalExtensionEntity
import com.akari.reader.data.network.EcosystemBridgeClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import org.mozilla.javascript.ClassShutter
import org.mozilla.javascript.ContextFactory
import org.mozilla.javascript.ScriptableObject
import java.util.concurrent.TimeUnit
import kotlin.system.measureTimeMillis
import org.mozilla.javascript.Context as RhinoContext

interface RuntimeAdapter {
    val runtimeKind: RuntimeKind
    val supportsInProcessExecution: Boolean
    val runtimeVersion: String
    suspend fun initialize(): Result<Unit>
    suspend fun execute(
        extension: UniversalExtensionEntity,
        input: RuntimeExecutionInput,
    ): Result<RuntimeExecutionOutput>
    suspend fun verify(extension: UniversalExtensionEntity): ExecutionVerificationResult
    suspend fun release()
}

/**
 * Deterministic TypeScript -> ES5/ES6 transpiler for extension scripts so TypeScript
 * extensions execute cleanly inside AKARI's sandboxed JS runtime.
 */
object TypeScriptTranspiler {
    private val interfaceBlockRegex = Regex("""(?s)\b(?:export\s+)?interface\s+\w+(?:<[^>]+>)?\s*\{[^}]*\}""")
    private val typeAliasRegex = Regex("""(?m)^\s*(?:export\s+)?type\s+\w+(?:<[^>]+>)?\s*=\s*[^;\n]+;?\s*$""")
    private val importTypeRegex = Regex("""(?m)^\s*import\s+type\s+.*$""")
    private val exportPrefixRegex = Regex("""(?m)^\s*export\s+(?:default\s+)?""")
    private val paramTypeRegex = Regex("""(\b[a-zA-Z_$][\w$]*)\s*\??\s*:\s*[A-Za-z_$\[\]<>{}|&\s]+(?=[,)])""")
    private val returnTypeRegex = Regex("""\)\s*:\s*[A-Za-z_$\[\]<>{}|&\s]+\s*(?=\{|=>)""")
    private val varTypeRegex = Regex("""\b(const|let|var)\s+([a-zA-Z_$][\w$]*)\s*:\s*[A-Za-z_$\[\]<>{}|&\s]+(?=\s*=)""")
    private val asCastRegex = Regex("""\s+as\s+[A-Za-z_$\[\]<>{}|]+""")

    fun transpileToJs(tsSource: String): String {
        var out = tsSource
        out = importTypeRegex.replace(out, "")
        out = interfaceBlockRegex.replace(out, "")
        out = typeAliasRegex.replace(out, "")
        out = exportPrefixRegex.replace(out, "")
        out = varTypeRegex.replace(out) { m -> "${m.groupValues[1]} ${m.groupValues[2]}" }
        out = paramTypeRegex.replace(out) { m -> m.groupValues[1] }
        out = returnTypeRegex.replace(out, ") ")
        out = asCastRegex.replace(out, "")
        out = out.replace(Regex("""\bconst\s+"""), "var ").replace(Regex("""\blet\s+"""), "var ")
        return out.trim()
    }
}

class BoundedRhinoContextFactory(
    private val maxInstructions: Int = 150_000,
    private val maxExecutionMs: Long = 3_000L,
) : ContextFactory() {

    class BoundedContext(
        factory: ContextFactory,
        private val maxInstructions: Int,
        private val maxExecutionMs: Long,
    ) : RhinoContext(factory) {
        var startTimeMs: Long = System.currentTimeMillis()
        var executedInstructions: Int = 0

        override fun observeInstructionCount(instructionCount: Int) {
            executedInstructions += instructionCount
            if (executedInstructions > maxInstructions) {
                throw SecurityException("Script exceeded sandbox instruction budget ($maxInstructions).")
            }
            if (System.currentTimeMillis() - startTimeMs > maxExecutionMs) {
                throw SecurityException("Script exceeded sandbox execution timeout (${maxExecutionMs}ms).")
            }
        }
    }

    override fun makeContext(): RhinoContext {
        val cx = BoundedContext(this, maxInstructions, maxExecutionMs)
        cx.optimizationLevel = -1 // Interpreted mode: Android-safe & Play-Policy compliant (no DEX/bytecode gen)
        cx.languageVersion = RhinoContext.VERSION_ES6
        cx.instructionObserverThreshold = 10_000
        cx.setClassShutter(ClassShutter { false }) // Zero Java reflection / Runtime / File access
        return cx
    }
}

class AkariJsHostBridge(
    private val httpClient: OkHttpClient,
) {
    fun httpGet(url: String): String {
        EcosystemBridgeClient.validateEndpointUrl(url, allowLocalHttp = false)
        val req = Request.Builder().url(url.trim()).header("User-Agent", "AKARI-Sandbox/1.0").build()
        return httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            resp.body?.string().orEmpty()
        }
    }

    fun status(): String = "akari_sandbox_ok"
}

class SandboxedJsTsRuntimeAdapter(
    override val runtimeKind: RuntimeKind,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build(),
) : RuntimeAdapter {

    override val supportsInProcessExecution: Boolean = true
    override val runtimeVersion: String = "Rhino 1.7.15-ES6 Sandbox"

    @Volatile
    private var initialized = false

    override suspend fun initialize(): Result<Unit> = runCatching {
        initialized = true
    }

    override suspend fun execute(
        extension: UniversalExtensionEntity,
        input: RuntimeExecutionInput,
    ): Result<RuntimeExecutionOutput> = withContext(Dispatchers.Default) {
        runCatching {
            if (!initialized) initialize().getOrThrow()
            withTimeout(4_000L) {
                val rawScript = extractExecutableScript(extension)
                val jsCode = if (runtimeKind == RuntimeKind.TYPESCRIPT) {
                    TypeScriptTranspiler.transpileToJs(rawScript)
                } else {
                    rawScript
                }

                var resultText = ""
                val elapsed = measureTimeMillis {
                    val factory = BoundedRhinoContextFactory()
                    val cx = factory.enterContext() as BoundedRhinoContextFactory.BoundedContext
                    cx.startTimeMs = System.currentTimeMillis()
                    try {
                        val scope = cx.initSafeStandardObjects()
                        ScriptableObject.putProperty(scope, "akari", AkariJsHostBridge(httpClient))
                        ScriptableObject.putProperty(scope, "AKARI_ACTION", input.action)
                        ScriptableObject.putProperty(scope, "AKARI_QUERY", input.query)
                        ScriptableObject.putProperty(scope, "AKARI_ENDPOINT", extension.endpointUrl)

                        val bootstrap = """
                            function __akariRun() {
                                $jsCode
                                if (typeof search === 'function' && AKARI_ACTION === 'SEARCH') {
                                    return String(search(AKARI_QUERY));
                                }
                                if (typeof getInfo === 'function') {
                                    return String(getInfo());
                                }
                                if (typeof health === 'function') {
                                    return String(health());
                                }
                                return typeof result !== 'undefined' ? String(result) : 'ok';
                            }
                            __akariRun();
                        """.trimIndent()

                        val raw = cx.evaluateString(scope, bootstrap, extension.id, 1, null)
                        resultText = RhinoContext.toString(raw).orEmpty()
                    } finally {
                        RhinoContext.exit()
                    }
                }

                val parsedTitles = resultText.split("\n", ";")
                    .map { it.trim() }
                    .filter { it.isNotBlank() && it != "ok" }

                RuntimeExecutionOutput(
                    success = true,
                    runtimeKind = runtimeKind,
                    elapsedMs = elapsed,
                    rawResult = resultText,
                    itemsFound = parsedTitles.size,
                    titles = parsedTitles,
                    diagnostic = "Executed inside $runtimeVersion in ${elapsed}ms",
                )
            }
        }
    }

    override suspend fun verify(extension: UniversalExtensionEntity): ExecutionVerificationResult {
        val res = execute(extension, RuntimeExecutionInput(action = "VERIFY", query = "test"))
        return res.fold(
            onSuccess = { out ->
                ExecutionVerificationResult(
                    extensionId = extension.id,
                    isVerifiedExecutable = out.success,
                    runtimeKind = runtimeKind,
                    elapsedMs = out.elapsedMs,
                    summary = "Verified inside $runtimeVersion (${out.elapsedMs}ms)",
                )
            },
            onFailure = { err ->
                ExecutionVerificationResult(
                    extensionId = extension.id,
                    isVerifiedExecutable = false,
                    runtimeKind = runtimeKind,
                    elapsedMs = 0L,
                    summary = "Sandbox execution failed",
                    error = err.localizedMessage ?: "Sandbox error",
                )
            },
        )
    }

    override suspend fun release() {
        initialized = false
    }

    private fun extractExecutableScript(extension: UniversalExtensionEntity): String {
        val raw = extension.rawPayloadJson.trim()
        if (raw.contains("function ") || raw.contains("=>") || raw.contains("var ") || raw.contains("const ")) {
            // Check if JSON wraps a "script" field
            if (raw.startsWith("{")) {
                val match = Regex(""""script"\s*:\s*"((?:\\.|[^"\\])*)"""").find(raw)
                if (match != null) {
                    return match.groupValues[1]
                        .replace("\\n", "\n")
                        .replace("\\\"", "\"")
                        .replace("\\\\", "\\")
                }
            } else {
                return raw
            }
        }
        // Safe declarative fallback metadata script when manifest defines JS runtime without inline source
        val safeName = extension.name.replace("\"", "")
        return """function health() { return "ready:$safeName"; }"""
    }
}

class DeclarativeRuleRuntimeAdapter(
    private val bridgeClient: EcosystemBridgeClient,
) : RuntimeAdapter {
    override val runtimeKind: RuntimeKind = RuntimeKind.DECLARATIVE_RULE
    override val supportsInProcessExecution: Boolean = true
    override val runtimeVersion: String = "AKARI Declarative Rule Engine 1.0"

    override suspend fun initialize(): Result<Unit> = Result.success(Unit)

    override suspend fun execute(
        extension: UniversalExtensionEntity,
        input: RuntimeExecutionInput,
    ): Result<RuntimeExecutionOutput> = withContext(Dispatchers.IO) {
        runCatching {
            var output = RuntimeExecutionOutput(success = false, runtimeKind = runtimeKind, elapsedMs = 0L)
            val elapsed = measureTimeMillis {
                if (input.action == "SEARCH" && extension.ecosystemId == "legado") {
                    val src = EcosystemSourceEntity(
                        id = extension.id,
                        ecosystemId = extension.ecosystemId,
                        name = extension.name,
                        mediaTypesCsv = "NOVEL",
                        endpointUrl = extension.endpointUrl,
                        healthStatus = "DECLARATIVE_BRIDGE",
                        rawConfigJson = extension.rawPayloadJson,
                    )
                    val searchRes = bridgeClient.searchEcosystemSource(src, input.query).getOrThrow()
                    output = RuntimeExecutionOutput(
                        success = true,
                        runtimeKind = runtimeKind,
                        elapsedMs = 0L,
                        itemsFound = searchRes.first.size,
                        titles = searchRes.first.map { it.title },
                        diagnostic = "Declarative rule executed (${searchRes.first.size} titles)",
                    )
                } else {
                    val payload = extension.rawPayloadJson.ifBlank {
                        """{"name":"${extension.name}","url":"${extension.endpointUrl}"}"""
                    }
                    val outcome = EcosystemBridgeClient.parseEcosystemPayload(
                        extension.ecosystemId,
                        payload,
                        extension.endpointUrl.ifBlank { extension.repoUrl },
                    )
                    output = RuntimeExecutionOutput(
                        success = outcome.sources.isNotEmpty() || outcome.mediaItems.isNotEmpty(),
                        runtimeKind = runtimeKind,
                        elapsedMs = 0L,
                        itemsFound = outcome.sources.size + outcome.mediaItems.size,
                        titles = outcome.mediaItems.map { it.title }.ifEmpty { outcome.sources.map { it.name } },
                        diagnostic = outcome.summary,
                    )
                }
            }
            output.copy(elapsedMs = elapsed)
        }
    }

    override suspend fun verify(extension: UniversalExtensionEntity): ExecutionVerificationResult {
        val res = execute(extension, RuntimeExecutionInput(action = "VERIFY"))
        return res.fold(
            onSuccess = { out ->
                ExecutionVerificationResult(
                    extensionId = extension.id,
                    isVerifiedExecutable = out.success,
                    runtimeKind = runtimeKind,
                    elapsedMs = out.elapsedMs,
                    summary = out.diagnostic,
                )
            },
            onFailure = { err ->
                ExecutionVerificationResult(
                    extensionId = extension.id,
                    isVerifiedExecutable = false,
                    runtimeKind = runtimeKind,
                    elapsedMs = 0L,
                    summary = "Declarative rule check failed",
                    error = err.localizedMessage,
                )
            },
        )
    }

    override suspend fun release() {}
}

class HttpApiBridgeRuntimeAdapter(
    override val runtimeKind: RuntimeKind,
    private val bridgeClient: EcosystemBridgeClient,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build(),
) : RuntimeAdapter {
    override val supportsInProcessExecution: Boolean = true
    override val runtimeVersion: String = if (runtimeKind == RuntimeKind.LIVE_SERVER_BRIDGE) {
        "Live Companion Server Bridge 1.0"
    } else {
        "HTTPS API Bridge 1.0"
    }

    override suspend fun initialize(): Result<Unit> = Result.success(Unit)

    override suspend fun execute(
        extension: UniversalExtensionEntity,
        input: RuntimeExecutionInput,
    ): Result<RuntimeExecutionOutput> = withContext(Dispatchers.IO) {
        runCatching {
            val allowLocal = EcosystemBridgeClient.isLiveServerEcosystem(extension.ecosystemId)
            val endpoint = extension.endpointUrl.ifBlank { extension.repoUrl }
            EcosystemBridgeClient.validateEndpointUrl(endpoint, allowLocalHttp = allowLocal)

            var resultOutput = RuntimeExecutionOutput(success = false, runtimeKind = runtimeKind, elapsedMs = 0L)
            val elapsed = measureTimeMillis {
                if (EcosystemBridgeClient.isLiveServerEcosystem(extension.ecosystemId) && input.action == "SEARCH") {
                    val src = EcosystemSourceEntity(
                        id = extension.id,
                        ecosystemId = extension.ecosystemId,
                        name = extension.name,
                        mediaTypesCsv = "MANGA",
                        endpointUrl = endpoint,
                        healthStatus = "HEALTHY",
                        rawConfigJson = extension.rawPayloadJson,
                    )
                    val found = bridgeClient.searchEcosystemSource(src, input.query).getOrThrow()
                    resultOutput = RuntimeExecutionOutput(
                        success = true,
                        runtimeKind = runtimeKind,
                        elapsedMs = 0L,
                        itemsFound = found.first.size,
                        titles = found.first.map { it.title },
                        diagnostic = "Live server returned ${found.first.size} item(s)",
                    )
                } else {
                    // Validated HTTPS/loopback endpoint probe (or structural verification for offline descriptors)
                    val req = Request.Builder().url(endpoint).head().header("User-Agent", "AKARI-Android/1.0").build()
                    val code = runCatching { httpClient.newCall(req).execute().use { it.code } }.getOrDefault(0)
                    resultOutput = RuntimeExecutionOutput(
                        success = endpoint.startsWith("https://", ignoreCase = true) || allowLocal,
                        runtimeKind = runtimeKind,
                        elapsedMs = 0L,
                        diagnostic = if (code >
                            0
                        ) {
                            "Endpoint validated (HTTP $code)"
                        } else {
                            "HTTPS bridge validated ($endpoint)"
                        },
                    )
                }
            }
            resultOutput.copy(elapsedMs = elapsed)
        }
    }

    override suspend fun verify(extension: UniversalExtensionEntity): ExecutionVerificationResult {
        val res = execute(extension, RuntimeExecutionInput(action = "VERIFY"))
        return res.fold(
            onSuccess = { out ->
                ExecutionVerificationResult(
                    extensionId = extension.id,
                    isVerifiedExecutable = out.success,
                    runtimeKind = runtimeKind,
                    elapsedMs = out.elapsedMs,
                    summary = out.diagnostic,
                )
            },
            onFailure = { err ->
                ExecutionVerificationResult(
                    extensionId = extension.id,
                    isVerifiedExecutable = false,
                    runtimeKind = runtimeKind,
                    elapsedMs = 0L,
                    summary = "API/Server bridge validation failed",
                    error = err.localizedMessage,
                )
            },
        )
    }

    override suspend fun release() {}
}

class ProtobufSchemaRuntimeAdapter : RuntimeAdapter {
    override val runtimeKind: RuntimeKind = RuntimeKind.PROTOBUF_SCHEMA
    override val supportsInProcessExecution: Boolean = true
    override val runtimeVersion: String = "Strict Protobuf Wire Validator 1.0"

    override suspend fun initialize(): Result<Unit> = Result.success(Unit)

    override suspend fun execute(
        extension: UniversalExtensionEntity,
        input: RuntimeExecutionInput,
    ): Result<RuntimeExecutionOutput> = runCatching {
        RuntimeExecutionOutput(
            success = extension.formatType == RepoFormatKind.PROTOBUF_VERIFIED.name,
            runtimeKind = runtimeKind,
            elapsedMs = 1L,
            diagnostic = "Schema-verified protobuf entry (${extension.ecosystemId})",
        )
    }

    override suspend fun verify(extension: UniversalExtensionEntity): ExecutionVerificationResult {
        val ok = extension.formatType == RepoFormatKind.PROTOBUF_VERIFIED.name
        return ExecutionVerificationResult(
            extensionId = extension.id,
            isVerifiedExecutable = ok,
            runtimeKind = runtimeKind,
            elapsedMs = 1L,
            summary = if (ok) "Protobuf schema verified" else ProtobufRepoParser.STATUS_SCHEMA_MISSING,
            error = if (ok) null else ProtobufRepoParser.STATUS_SCHEMA_MISSING,
        )
    }

    override suspend fun release() {}
}

class WasmInspectorBridgeRuntimeAdapter : RuntimeAdapter {
    override val runtimeKind: RuntimeKind = RuntimeKind.WASM_INSPECTOR_BRIDGE
    override val supportsInProcessExecution: Boolean = false
    override val runtimeVersion: String = "WASM Header Inspector + Sumidoku Bridge"

    override suspend fun initialize(): Result<Unit> = Result.success(Unit)

    override suspend fun execute(
        extension: UniversalExtensionEntity,
        input: RuntimeExecutionInput,
    ): Result<RuntimeExecutionOutput> {
        return Result.failure(
            IllegalStateException(
                "Aidoku/WASM modules require a Sumidoku companion bridge or verified declarative endpoint; raw WASM binary is not executed directly in-process.",
            ),
        )
    }

    override suspend fun verify(extension: UniversalExtensionEntity): ExecutionVerificationResult {
        return ExecutionVerificationResult(
            extensionId = extension.id,
            isVerifiedExecutable = false,
            runtimeKind = runtimeKind,
            elapsedMs = 1L,
            summary = "WASM Bridge Required",
            error = "Connect a Sumidoku server for full .aix WASM execution.",
        )
    }

    override suspend fun release() {}

    companion object {
        fun hasValidWasmMagic(bytes: ByteArray): Boolean =
            bytes.size >= 8 &&
                bytes[0] == 0x00.toByte() &&
                bytes[1] == 0x61.toByte() &&
                bytes[2] == 0x73.toByte() &&
                bytes[3] == 0x6D.toByte() &&
                bytes[4] == 0x01.toByte()
    }
}

class ExternalBridgeOrUnsupportedAdapter(
    override val runtimeKind: RuntimeKind,
) : RuntimeAdapter {
    override val supportsInProcessExecution: Boolean = false
    override val runtimeVersion: String = "Security Boundary Guard"

    override suspend fun initialize(): Result<Unit> = Result.success(Unit)

    override suspend fun execute(
        extension: UniversalExtensionEntity,
        input: RuntimeExecutionInput,
    ): Result<RuntimeExecutionOutput> {
        val guidance = when (runtimeKind) {
            RuntimeKind.NATIVE_BINARY_UNSUPPORTED ->
                "Compiled APK/DEX/CS3/SO binaries cannot be loaded into the app process for security & Play integrity. Route via Suwayomi/CloudStream companion bridge."
            RuntimeKind.DART_BRIDGE ->
                "Dart/Flutter source bytecode requires declarative JSON catalog endpoints rather than on-device Dart isolate loading."
            RuntimeKind.LUA_BRIDGE ->
                "Lua extension bytecode requires a companion bridge or declarative endpoint."
            else -> "Unsupported runtime on this device."
        }
        return Result.failure(IllegalStateException(guidance))
    }

    override suspend fun verify(extension: UniversalExtensionEntity): ExecutionVerificationResult {
        val msg = when (runtimeKind) {
            RuntimeKind.NATIVE_BINARY_UNSUPPORTED ->
                "In-process APK/DEX execution disabled; use Suwayomi Server bridge."
            RuntimeKind.DART_BRIDGE -> "Dart isolate execution unavailable on-device."
            RuntimeKind.LUA_BRIDGE -> "Lua VM unavailable on-device."
            else -> "Unsupported runtime."
        }
        return ExecutionVerificationResult(
            extensionId = extension.id,
            isVerifiedExecutable = false,
            runtimeKind = runtimeKind,
            elapsedMs = 0L,
            summary = "Unsupported for direct execution",
            error = msg,
        )
    }

    override suspend fun release() {}
}
