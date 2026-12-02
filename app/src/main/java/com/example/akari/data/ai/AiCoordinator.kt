package com.example.akari.data.ai

import android.content.Context
import android.util.Log
import com.example.akari.data.local.AkariDao
import com.example.akari.data.repository.AkariRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import java.util.UUID

class AiCoordinator(
    context: Context,
    private val dao: AkariDao,
    private val repository: AkariRepository,
    val store: AiPreferencesStore,
    val runtime: LowRamAiRuntime,
    val security: AiSecurityManager,
    val knowledge: KnowledgeRagEngine,
    private val geminiGateway: GeminiAiGateway,
) {
    private val mediaAndVision = MediaAndVisionSpecialists(context, dao, store)
    private val ecosystemAndDiscovery = EcosystemAndDiscoverySpecialists(dao, repository, security)
    private val systemSpecialists = SystemSpecialists(context, dao, store, runtime, knowledge)

    fun detectBestSpecialist(prompt: String): AiSpecialistId {
        val lower = prompt.lowercase()
        return when {
            listOf("w2e", "website", "css selector", "scrape", "generate extension").any { it in lower } ->
                AiSpecialistId.W2E
            listOf("extension", "repository", "mihon", "lnreader", "trust repo", "manifest").any { it in lower } ->
                AiSpecialistId.EXTENSION
            listOf("ocr", "scan", "bubble", "text in image", "vision", "panel text").any { it in lower } ->
                AiSpecialistId.OCR
            listOf("translate", "translation", "japanese", "korean", "glossary", "honorific").any { it in lower } ->
                AiSpecialistId.TRANSLATION
            listOf("manga", "chapter", "spoiler", "arc", "panel").any { it in lower } ->
                AiSpecialistId.MANGA
            listOf("novel", "light novel", "prose", "volume").any { it in lower } ->
                AiSpecialistId.NOVEL
            listOf("anime", "episode", "adaptation", "filler").any { it in lower } ->
                AiSpecialistId.ANIME
            listOf("recommend", "similar", "like ", "suggestion", "discover next").any { it in lower } ->
                AiSpecialistId.RECOMMENDATION
            listOf("search", "find ", "lookup", "filter title").any { it in lower } ->
                AiSpecialistId.SEARCH
            listOf("read next", "progress", "stalled", "reading pace", "goal", "resume").any { it in lower } ->
                AiSpecialistId.READING
            listOf("ram", "memory", "cache", "slow", "optimize", "battery", "quantization").any { it in lower } ->
                AiSpecialistId.PERFORMANCE
            listOf("database", "room", "orphan", "duplicate", "backup", "storage").any { it in lower } ->
                AiSpecialistId.DATABASE
            listOf("security", "privacy", "permission", "redact", "audit", "https").any { it in lower } ->
                AiSpecialistId.SECURITY
            listOf("automate", "automation", "rule", "trigger", "schedule").any { it in lower } ->
                AiSpecialistId.AUTOMATION
            listOf("ui", "e-ink", "contrast", "accessibility", "layout", "touch target").any { it in lower } ->
                AiSpecialistId.UI
            listOf("diagnos", "troubleshoot", "error", "health", "app check", "log").any { it in lower } ->
                AiSpecialistId.DIAGNOSTICS
            listOf("knowledge", "rag", "index", "learn", "stale").any { it in lower } ->
                AiSpecialistId.KNOWLEDGE
            listOf("resize", "compress", "webp", "exif", "thumbnail", "media processing").any { it in lower } ->
                AiSpecialistId.MEDIA_PROCESSING
            else -> AiSpecialistId.CORE
        }
    }

    suspend fun execute(
        prompt: String,
        preferredSpecialist: AiSpecialistId? = null,
        explicitApprovalGranted: Boolean = false,
        targetMangaId: Long? = null,
        urlInput: String? = null,
        onStreamUpdate: ((String) -> Unit)? = null,
    ): AiTaskResult {
        val startedAt = System.currentTimeMillis()
        val requestId = UUID.randomUUID().toString()
        val general = store.generalSettings.value

        val resolvedSpecialist = when {
            preferredSpecialist != null -> preferredSpecialist
            general.enableCoordinatorAutoRouting -> detectBestSpecialist(prompt)
            else -> AiSpecialistId.CORE
        }

        // 1. Security Gate & Sanitization
        when (
            val secOutcome = security.evaluateRequest(
                specialistId = resolvedSpecialist,
                prompt = prompt,
                explicitApprovalGranted = explicitApprovalGranted,
                mangaId = targetMangaId,
                urlInput = urlInput,
            )
        ) {
            is SecurityCheckOutcome.Denied -> {
                recordActivity(resolvedSpecialist, prompt, AiExecutionOrigin.BLOCKED_SECURITY, startedAt, false, 0, 0)
                return AiTaskResult(
                    requestId = requestId,
                    specialistId = resolvedSpecialist,
                    title = resolvedSpecialist.displayName,
                    responseText = "",
                    origin = AiExecutionOrigin.BLOCKED_SECURITY,
                    durationMs = System.currentTimeMillis() - startedAt,
                    errorMessage = secOutcome.reason,
                )
            }
            is SecurityCheckOutcome.NeedsApproval -> {
                recordActivity(resolvedSpecialist, prompt, AiExecutionOrigin.AWAITING_APPROVAL, startedAt, false, 0, 0)
                return AiTaskResult(
                    requestId = requestId,
                    specialistId = resolvedSpecialist,
                    title = "${resolvedSpecialist.displayName} — Approval Required",
                    responseText = "Action paused by security policy: ${secOutcome.pending.riskReason}",
                    origin = AiExecutionOrigin.AWAITING_APPROVAL,
                    durationMs = System.currentTimeMillis() - startedAt,
                    pendingApproval = secOutcome.pending,
                )
            }
            is SecurityCheckOutcome.Allowed -> {
                val safePrompt = secOutcome.sanitizedPrompt
                return runAuthorized(
                    requestId = requestId,
                    specialistId = resolvedSpecialist,
                    prompt = safePrompt,
                    targetMangaId = targetMangaId,
                    urlInput = urlInput,
                    startedAt = startedAt,
                    onStreamUpdate = onStreamUpdate,
                )
            }
        }
    }

    private suspend fun runAuthorized(
        requestId: String,
        specialistId: AiSpecialistId,
        prompt: String,
        targetMangaId: Long?,
        urlInput: String?,
        startedAt: Long,
        onStreamUpdate: ((String) -> Unit)?,
    ): AiTaskResult {
        val trace = mutableListOf<String>()
        val general = store.generalSettings.value
        val specCfg = store.getSpecialistConfig(specialistId)
        val coreCfg = store.getSpecialistConfig(AiSpecialistId.CORE)

        val unloaded = runtime.ensureSpecialistLoaded(specialistId)
        trace += "Loaded ${specialistId.shortCode} on demand"
        if (unloaded.isNotEmpty()) {
            trace += "LRU unloaded ${unloaded.joinToString { it.shortCode }}"
        }

        val cacheKey = "${specialistId.id}|$targetMangaId|${urlInput.orEmpty()}|${prompt.trim()}"
        val cached = runtime.lookupCache(cacheKey)
        if (cached != null) {
            trace += "Returned from Low-RAM LRU cache"
            recordActivity(specialistId, prompt, AiExecutionOrigin.CACHED, startedAt, true, 0, 0)
            return AiTaskResult(
                requestId = requestId,
                specialistId = specialistId,
                title = "${specialistId.displayName} (Cached)",
                responseText = cached.first,
                origin = AiExecutionOrigin.CACHED,
                routingTrace = if (coreCfg.includeExecutionTrace) trace else emptyList(),
                durationMs = System.currentTimeMillis() - startedAt,
                modelUsed = cached.second,
            )
        }

        runtime.beginTask()
        try {
            // 2. RAG Knowledge Retrieval
            val kSettings = store.knowledgeSettings.value
            val hits = if (kSettings.ragEnabled) {
                knowledge.search(prompt)
            } else {
                emptyList()
            }
            if (hits.isNotEmpty()) {
                trace += "RAG retrieved ${hits.size} grounded source(s)"
            }

            // 3. Local Specialist Domain Execution (always produces grounded data from Room/Bitmap/Repositories)
            val localReport = runLocalSpecialistDomain(specialistId, prompt, targetMangaId, urlInput, specCfg)
            trace += "Executed ${specialistId.displayName} domain logic"

            val ragContextBlock = if (hits.isNotEmpty()) {
                buildString {
                    appendLine("GROUNDED AKARI CONTEXT:")
                    hits.forEach { hit ->
                        appendLine("- [${hit.document.kind.label}: ${hit.document.title}] ${hit.document.content}")
                    }
                }
            } else {
                ""
            }

            val rawCombinedContext = buildString {
                if (specCfg.customPromptHint.isNotBlank()) {
                    appendLine("Specialist Hint: ${specCfg.customPromptHint}")
                }
                appendLine(localReport)
                if (ragContextBlock.isNotBlank()) appendLine(ragContextBlock)
            }

            val (compressedContext, tokensSaved) = runtime.compressPromptForBudget(rawCombinedContext)
            if (tokensSaved > 0) {
                trace += "Prompt compression saved ~$tokensSaved tokens"
            }

            val shouldCallCloud = !general.offlineFirstMode &&
                general.cloudRoutingMode != CloudRoutingMode.LOCAL_ONLY &&
                specialistId.supportsCloudInference &&
                specCfg.allowCloudFallback &&
                !runtime.isBatteryConstrained() &&
                (
                    general.cloudRoutingMode == CloudRoutingMode.CLOUD_PREFERRED ||
                        shouldUseHybridCloud(specialistId, prompt)
                    )

            if (!shouldCallCloud) {
                val finalOutput = buildLocalFinalOutput(
                    specialistId = specialistId,
                    localReport = localReport,
                    hits = hits,
                    strictCitation = kSettings.strictSourceCitation,
                    trace = if (coreCfg.includeExecutionTrace) trace else emptyList(),
                )
                val sanitized = security.sanitizeAiOutput(finalOutput)
                runtime.storeCache(cacheKey, sanitized, "akari-local-rag-v1")
                recordActivity(specialistId, prompt, AiExecutionOrigin.LOCAL_SPECIALIST, startedAt, true, hits.size, tokensSaved)
                return AiTaskResult(
                    requestId = requestId,
                    specialistId = specialistId,
                    title = specialistId.displayName,
                    responseText = sanitized,
                    origin = AiExecutionOrigin.LOCAL_SPECIALIST,
                    citations = hits,
                    routingTrace = if (coreCfg.includeExecutionTrace) trace else emptyList(),
                    durationMs = System.currentTimeMillis() - startedAt,
                    compressedTokensSaved = tokensSaved,
                    modelUsed = "akari-local-rag-v1",
                )
            }

            // 4. Cloud Gemini Inference via Firebase AI Logic (transparent error propagation; never mocks failures)
            trace += "Routing to Firebase AI Logic (gemini-4-hydrogen -> gemini-3.5-flash-lite failover)"
            return invokeCloudInference(
                requestId = requestId,
                specialistId = specialistId,
                prompt = prompt,
                compressedContext = compressedContext,
                localReport = localReport,
                hits = hits,
                trace = trace,
                tokensSaved = tokensSaved,
                cacheKey = cacheKey,
                startedAt = startedAt,
                stream = general.streamingResponses,
                onStreamUpdate = onStreamUpdate,
            )
        } finally {
            runtime.endTask()
        }
    }

    private suspend fun invokeCloudInference(
        requestId: String,
        specialistId: AiSpecialistId,
        prompt: String,
        compressedContext: String,
        localReport: String,
        hits: List<KnowledgeSearchHit>,
        trace: MutableList<String>,
        tokensSaved: Int,
        cacheKey: String,
        startedAt: Long,
        stream: Boolean,
        onStreamUpdate: ((String) -> Unit)?,
    ): AiTaskResult {
        val coreCfg = store.getSpecialistConfig(AiSpecialistId.CORE)
        return try {
            val gatewayResult = when (specialistId) {
                AiSpecialistId.OCR -> {
                    val ocrCfg = store.getSpecialistConfig(AiSpecialistId.OCR)
                    val medCfg = store.getSpecialistConfig(AiSpecialistId.MEDIA_PROCESSING)
                    val (bitmap, telemetry) = mediaAndVision.prepareOcrBitmapAndTelemetry(ocrCfg, medCfg)
                    if (bitmap != null) {
                        val instr = "You are AKARI's OCR Specialist (${ocrCfg.ocrScriptMode.label}). Extract and transcribe any visible manga/page text cleanly without inventing unseen dialogue. Telemetry:\n$telemetry\nUser ask: $prompt"
                        geminiGateway.generateVisionAnalysis(bitmap, instr, stream, onStreamUpdate)
                    } else {
                        geminiGateway.generateText("You are AKARI's OCR Specialist.", "$compressedContext\n\nUser request: $prompt", stream, onStreamUpdate)
                    }
                }
                AiSpecialistId.W2E -> {
                    geminiGateway.generateW2eStructuredJson(
                        "Generate a safe, read-only CSS selector blueprint JSON for an HTTPS manga/novel site.\nContext:\n$compressedContext\nUser request: $prompt",
                    )
                }
                else -> {
                    val systemInstruction = "You are AKARI's ${specialistId.displayName}. Be concise, factual, grounded in AKARI's library context below, and never invent chapter details. Voice AI is disabled."
                    val userPayload = "Local Domain Analysis:\n$compressedContext\n\nUser Request: $prompt"
                    geminiGateway.generateText(systemInstruction, userPayload, stream, onStreamUpdate)
                }
            }

            val combined = security.sanitizeAiOutput(
                buildString {
                    appendLine(gatewayResult.text.trim())
                    appendLine()
                    appendLine("--- Local Grounding Summary ---")
                    append(localReport)
                },
            )
            runtime.storeCache(cacheKey, combined, gatewayResult.modelUsed)
            recordActivity(specialistId, prompt, AiExecutionOrigin.HYBRID_CLOUD_LOCAL, startedAt, true, hits.size, tokensSaved)
            AiTaskResult(
                requestId = requestId,
                specialistId = specialistId,
                title = specialistId.displayName,
                responseText = combined,
                origin = AiExecutionOrigin.HYBRID_CLOUD_LOCAL,
                citations = hits,
                routingTrace = if (coreCfg.includeExecutionTrace) trace else emptyList(),
                durationMs = System.currentTimeMillis() - startedAt,
                compressedTokensSaved = tokensSaved,
                modelUsed = gatewayResult.modelUsed,
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini inference timed out for ${specialistId.id}", e)
            recordActivity(specialistId, prompt, AiExecutionOrigin.GEMINI_CLOUD, startedAt, false, hits.size, tokensSaved)
            AiTaskResult(
                requestId = requestId,
                specialistId = specialistId,
                title = "${specialistId.displayName} — Timeout",
                responseText = localReport,
                origin = AiExecutionOrigin.GEMINI_CLOUD,
                citations = hits,
                routingTrace = if (coreCfg.includeExecutionTrace) trace else emptyList(),
                durationMs = System.currentTimeMillis() - startedAt,
                compressedTokensSaved = tokensSaved,
                errorMessage = "Gemini cloud generation timed out after fallback attempt. Local domain report shown above; or switch to Offline Mode in AI Settings.",
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic inference failed for ${specialistId.id}", e)
            recordActivity(specialistId, prompt, AiExecutionOrigin.GEMINI_CLOUD, startedAt, false, hits.size, tokensSaved)
            AiTaskResult(
                requestId = requestId,
                specialistId = specialistId,
                title = "${specialistId.displayName} — Cloud Error",
                responseText = localReport,
                origin = AiExecutionOrigin.GEMINI_CLOUD,
                citations = hits,
                routingTrace = if (coreCfg.includeExecutionTrace) trace else emptyList(),
                durationMs = System.currentTimeMillis() - startedAt,
                compressedTokensSaved = tokensSaved,
                errorMessage = e.localizedMessage ?: "Firebase AI Logic inference failed.",
            )
        }
    }

    private suspend fun runLocalSpecialistDomain(
        id: AiSpecialistId,
        prompt: String,
        targetMangaId: Long?,
        urlInput: String?,
        cfg: SpecialistConfig,
    ): String {
        return when (id) {
            AiSpecialistId.CORE -> {
                val depth = cfg.multiStepPlanningDepth
                val autoTarget = detectBestSpecialist(prompt)
                val libraryCount = dao.getLibraryMangaList().size
                val snap = runtime.refreshSnapshot()
                buildString {
                    appendLine("CORE AI COORDINATOR")
                    appendLine("Planning Depth: $depth steps • Primary Domain Hint: ${autoTarget.displayName}")
                    appendLine("Library Context: $libraryCount favorite titles • Available RAM: ${snap.availableDeviceRamMb} MB")
                    if (autoTarget != AiSpecialistId.CORE) {
                        appendLine()
                        append(runLocalSpecialistDomain(autoTarget, prompt, targetMangaId, urlInput, store.getSpecialistConfig(autoTarget)))
                    } else {
                        append("Ready to coordinate all 19 specialized AI modules across reading, OCR, translation, W2E, knowledge RAG, and diagnostics.")
                    }
                }.trim()
            }
            AiSpecialistId.MANGA -> mediaAndVision.runMangaSpecialist(prompt, targetMangaId, cfg)
            AiSpecialistId.NOVEL -> mediaAndVision.runNovelSpecialist(prompt, targetMangaId, cfg)
            AiSpecialistId.ANIME -> mediaAndVision.runAnimeSpecialist(prompt, targetMangaId, cfg)
            AiSpecialistId.OCR -> {
                val medCfg = store.getSpecialistConfig(AiSpecialistId.MEDIA_PROCESSING)
                mediaAndVision.prepareOcrBitmapAndTelemetry(cfg, medCfg).second
            }
            AiSpecialistId.TRANSLATION -> mediaAndVision.runTranslationLocal(prompt, cfg)
            AiSpecialistId.EXTENSION -> ecosystemAndDiscovery.runExtensionSpecialist(cfg)
            AiSpecialistId.W2E -> {
                val target = urlInput ?: extractUrl(prompt) ?: "https://example-manga.org/series"
                val bp = ecosystemAndDiscovery.generateW2eBlueprint(target, cfg)
                buildString {
                    appendLine("WEBSITE-TO-EXTENSION (W2E) BLUEPRINT")
                    appendLine("Target URL: ${bp.targetUrl}")
                    appendLine("Source ID: ${bp.sourceId} • Dry Run Validated: ${bp.dryRunPassed}")
                    appendLine("Title Selector: ${bp.titleSelector}")
                    appendLine("Chapter Selector: ${bp.chapterSelector}")
                    appendLine("Image Selector: ${bp.imageSelector}")
                    if (bp.warnings.isNotEmpty()) {
                        appendLine("Warnings: ${bp.warnings.joinToString("; ")}")
                    }
                    append(bp.manifestJson)
                }.trim()
            }
            AiSpecialistId.READING -> ecosystemAndDiscovery.runReadingAssistant(cfg)
            AiSpecialistId.SEARCH -> ecosystemAndDiscovery.runSearchSpecialist(prompt, cfg)
            AiSpecialistId.RECOMMENDATION -> ecosystemAndDiscovery.runRecommendationSpecialist(cfg)
            AiSpecialistId.PERFORMANCE -> systemSpecialists.runPerformanceSpecialist(cfg)
            AiSpecialistId.DATABASE -> systemSpecialists.runDatabaseSpecialist(cfg)
            AiSpecialistId.SECURITY -> systemSpecialists.runSecuritySpecialist(cfg)
            AiSpecialistId.AUTOMATION -> systemSpecialists.runAutomationSpecialist(cfg)
            AiSpecialistId.UI -> systemSpecialists.runUiSpecialist(cfg)
            AiSpecialistId.DIAGNOSTICS -> systemSpecialists.runDiagnosticsSpecialist(cfg)
            AiSpecialistId.KNOWLEDGE -> systemSpecialists.runKnowledgeSpecialist(cfg)
            AiSpecialistId.MEDIA_PROCESSING -> mediaAndVision.runMediaProcessingSpecialist(cfg)
        }
    }

    private fun shouldUseHybridCloud(specialistId: AiSpecialistId, prompt: String): Boolean {
        if (prompt.startsWith("cloud:", ignoreCase = true)) return true
        return specialistId in setOf(
            AiSpecialistId.CORE,
            AiSpecialistId.MANGA,
            AiSpecialistId.NOVEL,
            AiSpecialistId.OCR,
            AiSpecialistId.TRANSLATION,
        ) && prompt.length > 24
    }

    private fun buildLocalFinalOutput(
        specialistId: AiSpecialistId,
        localReport: String,
        hits: List<KnowledgeSearchHit>,
        strictCitation: Boolean,
        trace: List<String>,
    ): String = buildString {
        appendLine(localReport)
        if (strictCitation && hits.isNotEmpty()) {
            appendLine()
            appendLine("Grounded Knowledge Citations (${hits.size}):")
            hits.forEach { hit ->
                appendLine("• [${hit.document.kind.label}] ${hit.document.title} (${(hit.score * 100).toInt()}%) -> ${hit.document.sourceUri}")
            }
        }
        if (trace.isNotEmpty()) {
            appendLine()
            append("Execution Trace [${specialistId.shortCode}]: ${trace.joinToString(" -> ")}")
        }
    }.trim()

    private fun extractUrl(prompt: String): String? =
        Regex("https?://\\S+").find(prompt)?.value

    private fun recordActivity(
        specialistId: AiSpecialistId,
        prompt: String,
        origin: AiExecutionOrigin,
        startedAt: Long,
        success: Boolean,
        ragHitsCount: Int,
        compressedTokensSaved: Int,
    ) {
        store.recordActivity(
            AiActivityRecord(
                id = UUID.randomUUID().toString(),
                timestampMs = System.currentTimeMillis(),
                specialistId = specialistId,
                promptSummary = prompt.take(80),
                origin = origin,
                durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L),
                success = success,
                ragHitsCount = ragHitsCount,
                compressedTokensSaved = compressedTokensSaved,
            ),
        )
    }

    companion object {
        private const val TAG = "AiCoordinator"
    }
}
