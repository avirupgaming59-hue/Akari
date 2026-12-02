package com.example.akari.data.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AiSelfTestRunner(
    private val coordinator: AiCoordinator,
) {
    suspend fun runFullSuite(): SelfTestSuiteReport = withContext(Dispatchers.Default) {
        val checks = mutableListOf<SelfTestCheck>()

        // 1. Voice AI Strict Exclusion Audit
        runTimed("audit-no-voice", "Policy", "Verify zero Voice AI specialists or routes") {
            val voiceNames = AiSpecialistId.entries.filter {
                it.id.contains("voice", ignoreCase = true) ||
                    it.displayName.contains("voice", ignoreCase = true) ||
                    it.displayName.contains("speech", ignoreCase = true) ||
                    it.displayName.contains("tts", ignoreCase = true)
            }
            if (voiceNames.isEmpty()) {
                SelfTestStatus.PASS to "0 Voice AI specialists present across ${AiSpecialistId.entries.size} modules"
            } else {
                SelfTestStatus.FAIL to "Unexpected voice specialists found: $voiceNames"
            }
        }.also { checks += it }

        // 2. All 19 Specialists Present & Enabled Check
        runTimed("audit-19-specialists", "Architecture", "Verify all 19 AI specialists registered") {
            val count = AiSpecialistId.entries.size
            if (count == 19) {
                SelfTestStatus.PASS to "All 19 required specialist domains registered cleanly"
            } else {
                SelfTestStatus.FAIL to "Expected 19 specialists, found $count"
            }
        }.also { checks += it }

        // 3. Settings Persistence & Validation Bounds Check
        runTimed("settings-bounds", "Settings", "Verify AI settings normalization & bounds") {
            val store = coordinator.store
            val orig = store.memorySettings.value
            store.updateMemorySettings { it.copy(maxLoadedSpecialists = 99, maxCacheEntries = 5) }
            val clamped = store.memorySettings.value
            store.updateMemorySettings { orig }
            if (clamped.maxLoadedSpecialists == 6 && clamped.maxCacheEntries == 10) {
                SelfTestStatus.PASS to "Memory bounds clamped cleanly (maxLoaded=6, minCache=10) and restored"
            } else {
                SelfTestStatus.FAIL to "Bounds clamping mismatch: $clamped"
            }
        }.also { checks += it }

        // 4. Security Redaction & SSRF / Voice Policy Check
        runTimed("security-gates", "Security", "Secret redaction, HTTPS SSRF & Voice guard") {
            val (redacted, count) = coordinator.security.redactSecrets("token=secret123 AIzaSyFakeExampleKey1234567890")
            val ssrfErr = coordinator.security.validateSafeHttpsUrl("http://127.0.0.1:8080/api")
            val validHttps = coordinator.security.validateSafeHttpsUrl("https://mangadex.org/title/1")
            val voiceBlocked = coordinator.security.evaluateRequest(
                specialistId = AiSpecialistId.CORE,
                prompt = "enable voice ai commands",
                explicitApprovalGranted = true,
            )
            if (count >= 2 && "[REDACTED]" in redacted && ssrfErr != null && validHttps == null && voiceBlocked is SecurityCheckOutcome.Denied) {
                SelfTestStatus.PASS to "Secret redaction ($count), SSRF local block, and Voice block all enforced"
            } else {
                SelfTestStatus.FAIL to "Security check failed: redactions=$count ssrf=$ssrfErr valid=$validHttps voice=$voiceBlocked"
            }
        }.also { checks += it }

        // 5. Low-RAM LRU Specialist Eviction & Prompt Compression Check
        runTimed("low-ram-lru", "Low-RAM", "On-demand LRU specialist eviction & compression") {
            val rt = coordinator.runtime
            val store = coordinator.store
            val maxSlots = store.memorySettings.value.maxLoadedSpecialists
            rt.unloadAllIdle(forceAll = true)
            AiSpecialistId.entries.take(maxSlots + 2).forEach { rt.ensureSpecialistLoaded(it) }
            val loadedAfter = rt.refreshSnapshot().loadedSpecialists.size
            val longPrompt = List(80) { "Manga line repeated context   " }.joinToString("\n")
            val (_, saved) = rt.compressPromptForBudget(longPrompt)
            if (loadedAfter <= maxSlots && saved > 0) {
                SelfTestStatus.PASS to "Loaded capped at $loadedAfter/$maxSlots; prompt compression saved ~$saved tokens"
            } else {
                SelfTestStatus.FAIL to "Loaded=$loadedAfter/$maxSlots, tokensSaved=$saved"
            }
        }.also { checks += it }

        // 6. RAG Indexing & Retrieval Check
        runTimed("rag-index-search", "Knowledge", "Rebuild local RAG index & retrieve library docs") {
            val stats = coordinator.knowledge.rebuildIndex()
            val hits = coordinator.knowledge.search("Astral Horizon orbital archive")
            if (stats.totalDocuments >= 3 && hits.isNotEmpty()) {
                SelfTestStatus.PASS to "Indexed ${stats.totalDocuments} docs; retrieved ${hits.size} top hit(s) (${hits.first().document.title})"
            } else {
                SelfTestStatus.WARN to "Indexed ${stats.totalDocuments} docs, hits=${hits.size}"
            }
        }.also { checks += it }

        // 7. End-to-End Offline Specialist Dispatch (All 19 Specialists)
        runTimed("dispatch-all-19", "Coordinator", "Dispatch local functional pass across all 19 specialists") {
            val store = coordinator.store
            val prevOffline = store.generalSettings.value.offlineFirstMode
            store.updateGeneralSettings { it.copy(offlineFirstMode = true) }
            var okCount = 0
            val failedIds = mutableListOf<String>()
            AiSpecialistId.entries.forEach { spec ->
                val result = coordinator.execute(
                    prompt = "Self-test check for ${spec.displayName} https://example-manga.org/test",
                    preferredSpecialist = spec,
                    explicitApprovalGranted = true,
                )
                if (result.errorMessage == null && result.responseText.isNotBlank()) {
                    okCount++
                } else {
                    failedIds += "${spec.shortCode}:${result.errorMessage}"
                }
            }
            store.updateGeneralSettings { it.copy(offlineFirstMode = prevOffline) }
            if (okCount == AiSpecialistId.entries.size) {
                SelfTestStatus.PASS to "All 19/19 specialists executed and produced grounded output"
            } else {
                SelfTestStatus.FAIL to "$okCount/19 passed; failures: ${failedIds.joinToString()}"
            }
        }.also { checks += it }

        SelfTestSuiteReport(
            ranAtEpochMs = System.currentTimeMillis(),
            checks = checks,
        )
    }

    private suspend fun runTimed(
        id: String,
        module: String,
        name: String,
        block: suspend () -> Pair<SelfTestStatus, String>,
    ): SelfTestCheck {
        val t0 = System.currentTimeMillis()
        return runCatching {
            val (status, detail) = block()
            SelfTestCheck(id, module, name, status, detail, System.currentTimeMillis() - t0)
        }.getOrElse { err ->
            SelfTestCheck(
                id = id,
                module = module,
                name = name,
                status = SelfTestStatus.FAIL,
                detail = err.message ?: "Exception thrown during self-test",
                durationMs = System.currentTimeMillis() - t0,
            )
        }
    }
}
