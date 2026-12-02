package com.example.akari.data.ai

import kotlinx.serialization.Serializable

/**
 * Complete 19-specialist AI catalog for AKARI.
 * Voice AI, speech recognition, STT, TTS, and voice commands are strictly excluded.
 */
@Serializable
enum class AiSpecialistId(
    val id: String,
    val displayName: String,
    val shortCode: String,
    val category: SpecialistCategory,
    val description: String,
    val defaultSensitiveApproval: Boolean = false,
    val supportsCloudInference: Boolean = true,
    val estimatedMemoryMb: Int = 6,
) {
    CORE(
        id = "core",
        displayName = "Core AI Coordinator",
        shortCode = "CORE",
        category = SpecialistCategory.CORE,
        description = "Routes user requests, decomposes tasks, compresses prompts, and coordinates specialist results.",
        estimatedMemoryMb = 10,
    ),
    MANGA(
        id = "manga",
        displayName = "Manga Specialist",
        shortCode = "MNG",
        category = SpecialistCategory.MEDIA,
        description = "Series summaries, chapter recaps, arc structure, spoiler-safe reading notes, and tag analysis.",
        estimatedMemoryMb = 7,
    ),
    NOVEL(
        id = "novel",
        displayName = "Novel Specialist",
        shortCode = "NVL",
        category = SpecialistCategory.MEDIA,
        description = "Light novel synopsis, character/term glossary tracking, and chapter pacing summaries.",
        estimatedMemoryMb = 7,
    ),
    ANIME(
        id = "anime",
        displayName = "Anime Specialist",
        shortCode = "ANM",
        category = SpecialistCategory.MEDIA,
        description = "Adaptation mapping between manga/novel chapters and episodes, filler/canon sequence guidance.",
        estimatedMemoryMb = 6,
    ),
    OCR(
        id = "ocr",
        displayName = "OCR Specialist",
        shortCode = "OCR",
        category = SpecialistCategory.VISION_LANG,
        description = "Page contrast preprocessing, vertical/horizontal text detection, and multimodal panel text extraction.",
        estimatedMemoryMb = 9,
    ),
    TRANSLATION(
        id = "translation",
        displayName = "Translation Specialist",
        shortCode = "TRN",
        category = SpecialistCategory.VISION_LANG,
        description = "Context-aware manga/novel translation, glossary consistency, honorific preservation, and TM lookup.",
        estimatedMemoryMb = 8,
    ),
    EXTENSION(
        id = "extension",
        displayName = "Extension Specialist",
        shortCode = "EXT",
        category = SpecialistCategory.ECOSYSTEM,
        description = "Universal repository manifest inspection, capability mapping, trust verification, and adapter safety checks.",
        defaultSensitiveApproval = true,
        estimatedMemoryMb = 5,
    ),
    W2E(
        id = "w2e",
        displayName = "Website-to-Extension AI",
        shortCode = "W2E",
        category = SpecialistCategory.ECOSYSTEM,
        description = "Generates declarative HTTPS metadata/CSS selector blueprints with sandbox dry-run validation.",
        defaultSensitiveApproval = true,
        estimatedMemoryMb = 8,
    ),
    READING(
        id = "reading",
        displayName = "Reading Specialist",
        shortCode = "RDG",
        category = SpecialistCategory.PERSONALIZATION,
        description = "Tracks reading pace, stalled series, unread queues, daily chapter targets, and next-chapter guidance.",
        estimatedMemoryMb = 5,
    ),
    SEARCH(
        id = "search",
        displayName = "Search Specialist",
        shortCode = "SRC",
        category = SpecialistCategory.PERSONALIZATION,
        description = "Fuzzy local/remote catalogue search, genre & status query expansion, and source-aware ranking.",
        estimatedMemoryMb = 5,
    ),
    RECOMMENDATION(
        id = "recommendation",
        displayName = "Recommendation Specialist",
        shortCode = "REC",
        category = SpecialistCategory.PERSONALIZATION,
        description = "Builds transparent genre-affinity and completion-based reading recommendations from your shelf.",
        estimatedMemoryMb = 6,
    ),
    PERFORMANCE(
        id = "performance",
        displayName = "Performance Specialist",
        shortCode = "PRF",
        category = SpecialistCategory.SYSTEM,
        description = "Low-RAM profiler, specialist LRU lifecycle, prompt compression, cache trimming, and thermal/battery pacing.",
        supportsCloudInference = false,
        estimatedMemoryMb = 3,
    ),
    DATABASE(
        id = "database",
        displayName = "Database Specialist",
        shortCode = "DBS",
        category = SpecialistCategory.SYSTEM,
        description = "Audits Room library integrity, orphan cross-refs, duplicate metadata, and backup readiness.",
        defaultSensitiveApproval = true,
        supportsCloudInference = false,
        estimatedMemoryMb = 4,
    ),
    SECURITY(
        id = "security",
        displayName = "Security Specialist",
        shortCode = "SEC",
        category = SpecialistCategory.SYSTEM,
        description = "Enforces specialist permissions, secret redaction, HTTPS-only rules, and data access auditing.",
        defaultSensitiveApproval = true,
        supportsCloudInference = false,
        estimatedMemoryMb = 4,
    ),
    AUTOMATION(
        id = "automation",
        displayName = "Automation Specialist",
        shortCode = "AUT",
        category = SpecialistCategory.SYSTEM,
        description = "Executes guarded smart actions (category tagging, reading queue rules, unread sweeps) with explicit approval.",
        defaultSensitiveApproval = true,
        supportsCloudInference = false,
        estimatedMemoryMb = 4,
    ),
    UI(
        id = "ui",
        displayName = "UI Specialist",
        shortCode = "UIA",
        category = SpecialistCategory.SYSTEM,
        description = "Accessibility audit (48dp targets, content descriptions), E-Ink contrast tuning, and layout density hints.",
        supportsCloudInference = false,
        estimatedMemoryMb = 4,
    ),
    DIAGNOSTICS(
        id = "diagnostics",
        displayName = "Diagnostics Specialist",
        shortCode = "DGN",
        category = SpecialistCategory.SYSTEM,
        description = "Health checks across App Check, Firebase AI Logic, Room DB, network reachability, and error troubleshooting.",
        supportsCloudInference = false,
        estimatedMemoryMb = 4,
    ),
    KNOWLEDGE(
        id = "knowledge",
        displayName = "Knowledge Specialist",
        shortCode = "KNW",
        category = SpecialistCategory.KNOWLEDGE,
        description = "Manages RAG indexing, deduplication, staleness detection, feedback reinforcement, and source citations.",
        supportsCloudInference = false,
        estimatedMemoryMb = 6,
    ),
    MEDIA_PROCESSING(
        id = "media_processing",
        displayName = "Media Processing Specialist",
        shortCode = "MED",
        category = SpecialistCategory.VISION_LANG,
        description = "Image downscaling, EXIF scrubbing, grayscale/contrast filters, and low-RAM WebP thumbnail sizing.",
        supportsCloudInference = false,
        estimatedMemoryMb = 5,
    );

    companion object {
        fun fromId(id: String): AiSpecialistId = entries.firstOrNull { it.id == id } ?: CORE
    }
}

@Serializable
enum class SpecialistCategory(val label: String) {
    CORE("Core Coordination"),
    MEDIA("Media Intelligence"),
    VISION_LANG("Vision & Translation"),
    ECOSYSTEM("Extensions & W2E"),
    PERSONALIZATION("Reading & Discovery"),
    KNOWLEDGE("Knowledge & RAG"),
    SYSTEM("System, Low-RAM & Security"),
}

@Serializable
enum class CloudRoutingMode(val label: String) {
    AUTO_HYBRID("Hybrid (Local + Gemini Cloud)"),
    LOCAL_ONLY("Local Only (Offline)"),
    CLOUD_PREFERRED("Gemini Cloud Preferred"),
}

@Serializable
enum class QuantizationProfile(
    val label: String,
    val contextMultiplier: Float,
    val memoryBudgetMb: Int,
) {
    INT4_COMPACT("INT4 Compact (Android 11 Low-RAM)", 0.70f, 36),
    INT8_BALANCED("INT8 Balanced", 1.0f, 64),
    FP16_HIGH_QUALITY("FP16 High Context", 1.35f, 112),
}

@Serializable
enum class SpecialistPriority(val label: String) {
    LOW_MEMORY("Low Memory"),
    BALANCED("Balanced"),
    HIGH_ACCURACY("High Accuracy"),
}

@Serializable
enum class SummaryDepth(val label: String) {
    BRIEF("Brief"),
    STANDARD("Standard"),
    DETAILED("Detailed"),
}

@Serializable
enum class OcrScriptMode(val label: String) {
    AUTO("Auto Detect"),
    JAPANESE_VERTICAL("Japanese (Vertical)"),
    KOREAN_HANGUL("Korean (Hangul)"),
    CHINESE("Chinese"),
    LATIN("English / Latin"),
}

@Serializable
enum class TranslationTone(val label: String) {
    NATURAL("Natural"),
    LITERAL("Literal"),
    LITERARY("Literary"),
}

@Serializable
data class GeneralAiSettings(
    val aiMasterEnabled: Boolean = true,
    val offlineFirstMode: Boolean = false,
    val cloudRoutingMode: CloudRoutingMode = CloudRoutingMode.AUTO_HYBRID,
    val enableCoordinatorAutoRouting: Boolean = true,
    val streamingResponses: Boolean = true,
    val requireApprovalForSensitiveActions: Boolean = true,
    val maxActivityLogEntries: Int = 100,
) {
    fun normalized(): GeneralAiSettings = copy(
        maxActivityLogEntries = maxActivityLogEntries.coerceIn(20, 500),
    )
}

@Serializable
data class MemoryAiSettings(
    val lowRamModeEnabled: Boolean = true,
    val quantizationProfile: QuantizationProfile = QuantizationProfile.INT4_COMPACT,
    val maxLoadedSpecialists: Int = 2,
    val autoUnloadIdleSeconds: Int = 120,
    val maxContextTokens: Int = 1536,
    val promptCompressionEnabled: Boolean = true,
    val resultCacheEnabled: Boolean = true,
    val maxCacheEntries: Int = 48,
    val backgroundThrottleOnLowBattery: Boolean = true,
    val maxConcurrentAiTasks: Int = 1,
) {
    fun normalized(): MemoryAiSettings = copy(
        maxLoadedSpecialists = maxLoadedSpecialists.coerceIn(1, 6),
        autoUnloadIdleSeconds = autoUnloadIdleSeconds.coerceIn(30, 600),
        maxContextTokens = maxContextTokens.coerceIn(512, 4096),
        maxCacheEntries = maxCacheEntries.coerceIn(10, 200),
        maxConcurrentAiTasks = maxConcurrentAiTasks.coerceIn(1, 3),
    )
}

@Serializable
data class KnowledgeAiSettings(
    val ragEnabled: Boolean = true,
    val autoIndexLibrary: Boolean = true,
    val autoIndexExtensions: Boolean = true,
    val topKRetrieval: Int = 4,
    val minSimilarityThreshold: Float = 0.12f,
    val deduplicateOnIndex: Boolean = true,
    val staleAfterDays: Int = 30,
    val strictSourceCitation: Boolean = true,
) {
    fun normalized(): KnowledgeAiSettings = copy(
        topKRetrieval = topKRetrieval.coerceIn(1, 10),
        minSimilarityThreshold = minSimilarityThreshold.coerceIn(0.02f, 0.90f),
        staleAfterDays = staleAfterDays.coerceIn(1, 365),
    )
}

@Serializable
data class SpecialistConfig(
    val specialistId: AiSpecialistId,
    val enabled: Boolean = true,
    val allowCloudFallback: Boolean = specialistId.supportsCloudInference,
    val requireUserApproval: Boolean = specialistId.defaultSensitiveApproval,
    val priorityMode: SpecialistPriority = SpecialistPriority.LOW_MEMORY,
    val customPromptHint: String = "",
    // Domain-specific settings (each used by its dedicated specialist)
    val multiStepPlanningDepth: Int = 3,
    val includeExecutionTrace: Boolean = true,
    val spoilerGuardEnabled: Boolean = true,
    val detectFillerArcs: Boolean = true,
    val analyzePanelContext: Boolean = true,
    val trackGlossaryEntities: Boolean = true,
    val summaryDepth: SummaryDepth = SummaryDepth.STANDARD,
    val episodeSyncOffset: Int = 0,
    val highlightCanonicalOrder: Boolean = true,
    val ocrScriptMode: OcrScriptMode = OcrScriptMode.AUTO,
    val preprocessContrastBoost: Boolean = true,
    val minOcrConfidence: Float = 0.55f,
    val targetLanguage: String = "en",
    val preserveHonorifics: Boolean = true,
    val useTranslationMemory: Boolean = true,
    val translationTone: TranslationTone = TranslationTone.NATURAL,
    val strictManifestValidation: Boolean = true,
    val blockUntrustedRepos: Boolean = true,
    val inspectSelectorsBeforeEnable: Boolean = true,
    val allowedHttpsOnly: Boolean = true,
    val maxGeneratedSelectors: Int = 18,
    val sandboxDryRunBeforeSave: Boolean = true,
    val dailyReadingGoalChapters: Int = 5,
    val detectStalledSeriesDays: Int = 14,
    val autoSuggestNextChapter: Boolean = true,
    val fuzzyTypoTolerance: Boolean = true,
    val includeAltTitles: Boolean = true,
    val maxSearchResults: Int = 15,
    val excludeLibraryDuplicates: Boolean = true,
    val weightGenreSimilarity: Float = 0.75f,
    val includeHiddenGems: Boolean = true,
    val ramPressureThresholdPercent: Int = 80,
    val aggressiveBitmapTrim: Boolean = true,
    val autoFlagOrphanRecords: Boolean = true,
    val allowDestructiveCleanup: Boolean = false,
    val redactSecretsFromPrompts: Boolean = true,
    val enforceNetworkPolicyChecks: Boolean = true,
    val auditAllReadsWrites: Boolean = true,
    val allowBackgroundRules: Boolean = false,
    val maxActionsPerTrigger: Int = 2,
    val einkHighContrastAudit: Boolean = true,
    val minTouchTargetDp: Int = 48,
    val includeStackSummary: Boolean = true,
    val autoCheckAppCheckAndDb: Boolean = true,
    val learnFromUserFeedback: Boolean = true,
    val pruneLowConfidenceEntries: Boolean = true,
    val maxImageDimensionPx: Int = 1024,
    val stripExifBeforeVision: Boolean = true,
    val compressWebpQuality: Int = 80,
) {
    fun normalized(): SpecialistConfig = copy(
        allowCloudFallback = allowCloudFallback && specialistId.supportsCloudInference,
        multiStepPlanningDepth = multiStepPlanningDepth.coerceIn(1, 5),
        episodeSyncOffset = episodeSyncOffset.coerceIn(-12, 12),
        minOcrConfidence = minOcrConfidence.coerceIn(0.30f, 0.95f),
        targetLanguage = targetLanguage.ifBlank { "en" }.take(8),
        maxGeneratedSelectors = maxGeneratedSelectors.coerceIn(5, 40),
        dailyReadingGoalChapters = dailyReadingGoalChapters.coerceIn(1, 50),
        detectStalledSeriesDays = detectStalledSeriesDays.coerceIn(1, 90),
        maxSearchResults = maxSearchResults.coerceIn(5, 50),
        weightGenreSimilarity = weightGenreSimilarity.coerceIn(0.10f, 1.0f),
        ramPressureThresholdPercent = ramPressureThresholdPercent.coerceIn(50, 95),
        maxActionsPerTrigger = maxActionsPerTrigger.coerceIn(1, 5),
        minTouchTargetDp = minTouchTargetDp.coerceIn(48, 64),
        maxImageDimensionPx = maxImageDimensionPx.coerceIn(512, 2048),
        compressWebpQuality = compressWebpQuality.coerceIn(40, 95),
    )
}

@Serializable
enum class KnowledgeSourceKind(val label: String) {
    LIBRARY_MANGA("Library Title"),
    CHAPTER_NOTE("Chapter / Note"),
    EXTENSION_MANIFEST("Extension Manifest"),
    DOCUMENTATION("AKARI Docs"),
    TRANSLATION_GLOSSARY("Translation Glossary"),
    USER_LEARNED("User Learned Note"),
}

@Serializable
data class KnowledgeDocument(
    val id: String,
    val title: String,
    val content: String,
    val kind: KnowledgeSourceKind,
    val sourceUri: String,
    val updatedAtEpochMs: Long,
    val verified: Boolean = true,
    val confidence: Float = 1.0f,
    val tags: List<String> = emptyList(),
)

data class KnowledgeSearchHit(
    val document: KnowledgeDocument,
    val score: Float,
    val matchedTerms: List<String>,
    val isStale: Boolean,
)

@Serializable
enum class AiExecutionOrigin(val label: String) {
    LOCAL_SPECIALIST("Local Engine + RAG"),
    GEMINI_CLOUD("Gemini Cloud (Firebase AI Logic)"),
    HYBRID_CLOUD_LOCAL("Hybrid (RAG + Gemini Cloud)"),
    CACHED("LRU Result Cache"),
    BLOCKED_SECURITY("Blocked by Security Policy"),
    AWAITING_APPROVAL("Awaiting User Approval"),
    DISABLED("Disabled"),
}

@Serializable
data class AiActivityRecord(
    val id: String,
    val timestampMs: Long,
    val specialistId: AiSpecialistId,
    val promptSummary: String,
    val origin: AiExecutionOrigin,
    val durationMs: Long,
    val success: Boolean,
    val ragHitsCount: Int = 0,
    val compressedTokensSaved: Int = 0,
)

@Serializable
data class SecurityAuditEntry(
    val id: String,
    val timestampMs: Long,
    val specialistId: AiSpecialistId,
    val action: String,
    val targetResource: String,
    val outcome: String,
    val redactionsApplied: Int = 0,
)

@Serializable
data class AutomationRule(
    val id: String,
    val name: String,
    val triggerEvent: String,
    val actionDescription: String,
    val enabled: Boolean = false,
    val requiresApproval: Boolean = true,
)

data class AiRuntimeSnapshot(
    val totalDeviceRamMb: Long,
    val availableDeviceRamMb: Long,
    val heapUsedMb: Long,
    val heapMaxMb: Long,
    val ramUsagePercent: Int,
    val isLowMemoryDevice: Boolean,
    val batteryPercent: Int,
    val loadedSpecialists: List<AiSpecialistId>,
    val cacheEntryCount: Int,
    val cacheHitCount: Int,
    val cacheMissCount: Int,
    val activeTaskCount: Int,
)

data class AiPendingApproval(
    val requestId: String,
    val specialistId: AiSpecialistId,
    val summary: String,
    val riskReason: String,
    val prompt: String,
    val mangaId: Long? = null,
    val urlInput: String? = null,
)

data class AiTaskResult(
    val requestId: String,
    val specialistId: AiSpecialistId,
    val title: String,
    val responseText: String,
    val origin: AiExecutionOrigin,
    val citations: List<KnowledgeSearchHit> = emptyList(),
    val routingTrace: List<String> = emptyList(),
    val durationMs: Long = 0L,
    val compressedTokensSaved: Int = 0,
    val modelUsed: String = "local-deterministic-v1",
    val errorMessage: String? = null,
    val pendingApproval: AiPendingApproval? = null,
)

data class W2eBlueprintResult(
    val targetUrl: String,
    val sourceId: String,
    val titleSelector: String,
    val chapterSelector: String,
    val imageSelector: String,
    val manifestJson: String,
    val dryRunPassed: Boolean,
    val warnings: List<String>,
)

@Serializable
enum class SelfTestStatus(val label: String) {
    PASS("PASS"),
    WARN("WARN"),
    FAIL("FAIL"),
}

data class SelfTestCheck(
    val id: String,
    val module: String,
    val name: String,
    val status: SelfTestStatus,
    val detail: String,
    val durationMs: Long = 0L,
)

data class SelfTestSuiteReport(
    val ranAtEpochMs: Long,
    val checks: List<SelfTestCheck>,
) {
    val passedCount: Int get() = checks.count { it.status == SelfTestStatus.PASS }
    val warnCount: Int get() = checks.count { it.status == SelfTestStatus.WARN }
    val failCount: Int get() = checks.count { it.status == SelfTestStatus.FAIL }
}
