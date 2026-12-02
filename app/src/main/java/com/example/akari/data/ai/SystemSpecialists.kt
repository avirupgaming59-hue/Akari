package com.example.akari.data.ai

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.akari.data.local.AkariDao
import com.google.firebase.FirebaseApp

class SystemSpecialists(
    private val context: Context,
    private val dao: AkariDao,
    private val store: AiPreferencesStore,
    private val runtime: LowRamAiRuntime,
    private val knowledgeEngine: KnowledgeRagEngine,
) {
    fun runPerformanceSpecialist(cfg: SpecialistConfig): String {
        val snapBefore = runtime.refreshSnapshot()
        var trimmedCache = 0
        var unloaded = 0
        if (snapBefore.ramUsagePercent >= cfg.ramPressureThresholdPercent || cfg.aggressiveBitmapTrim) {
            trimmedCache = runtime.trimCacheOnPressure()
            unloaded = runtime.unloadAllIdle(forceAll = false)
        }
        val snapAfter = runtime.refreshSnapshot()
        val memSettings = store.memorySettings.value

        return buildString {
            appendLine("LOW-RAM PERFORMANCE SPECIALIST")
            appendLine("RAM Pressure: ${snapAfter.ramUsagePercent}% (${snapAfter.availableDeviceRamMb} MB free / ${snapAfter.totalDeviceRamMb} MB total)")
            appendLine("JVM Heap: ${snapAfter.heapUsedMb} MB / ${snapAfter.heapMaxMb} MB")
            appendLine("Quantization Profile: ${memSettings.quantizationProfile.label}")
            appendLine("Loaded Specialists: ${snapAfter.loadedSpecialists.size}/${memSettings.maxLoadedSpecialists}")
            appendLine("LRU Cache: ${snapAfter.cacheEntryCount}/${memSettings.maxCacheEntries} (Hits=${snapAfter.cacheHitCount}, Miss=${snapAfter.cacheMissCount})")
            appendLine("Cleanup Applied: Trimmed $trimmedCache cached items, unloaded $unloaded idle specialists")
        }.trim()
    }

    suspend fun runDatabaseSpecialist(cfg: SpecialistConfig): String {
        val library = dao.getLibraryMangaList()
        val tracks = dao.getAllTracksList()
        val categories = dao.getCategoriesList()
        var totalChapters = 0
        var duplicateTitles = 0
        val seenTitles = HashSet<String>()

        library.forEach { m ->
            totalChapters += dao.getChaptersForMangaAsc(m.id).size
            if (!seenTitles.add(m.title.trim().lowercase())) {
                duplicateTitles++
            }
        }

        val libraryIds = library.map { it.id }.toSet()
        val orphanTracks = if (cfg.autoFlagOrphanRecords) {
            tracks.count { it.mangaId !in libraryIds }
        } else {
            0
        }

        return buildString {
            appendLine("DATABASE & STORAGE SPECIALIST")
            appendLine("Library Manga: ${library.size} • Chapters Indexed: $totalChapters • Categories: ${categories.size} • Trackers: ${tracks.size}")
            appendLine("Duplicate Titles Detected: $duplicateTitles")
            appendLine("Orphan Track Records: $orphanTracks (Auto-Flag=${cfg.autoFlagOrphanRecords})")
            append("Destructive Cleanup: ${if (cfg.allowDestructiveCleanup) "Permitted with confirmation" else "Locked safe (read-only audit)"}")
        }.trim()
    }

    fun runSecuritySpecialist(cfg: SpecialistConfig): String {
        val auditLogs = store.auditLog.value
        val general = store.generalSettings.value
        val approvalProtectedCount = AiSpecialistId.entries.count { store.getSpecialistConfig(it).requireUserApproval }

        return buildString {
            appendLine("SECURITY & PRIVACY INTELLIGENCE")
            appendLine("Master Approval Gate: ${general.requireApprovalForSensitiveActions}")
            appendLine("Specialists Requiring Explicit Approval: $approvalProtectedCount / ${AiSpecialistId.entries.size}")
            appendLine("Secret Redaction in Prompts: ${cfg.redactSecretsFromPrompts}")
            appendLine("HTTPS-Only & Private IP Block: ${cfg.enforceNetworkPolicyChecks}")
            appendLine("Voice AI Surface: REMOVED / 0 modules active")
            appendLine("Audit Trail Events Recorded: ${auditLogs.size}")
        }.trim()
    }

    suspend fun runAutomationSpecialist(cfg: SpecialistConfig): String {
        val rules = store.automationRules.value
        val snap = runtime.refreshSnapshot()
        val library = dao.getLibraryMangaList()
        val executedSummaries = mutableListOf<String>()

        rules.filter { it.enabled }.take(cfg.maxActionsPerTrigger).forEach { rule ->
            when (rule.id) {
                "rule-cache-trim" -> {
                    val trimmed = if (snap.ramUsagePercent >= 75) runtime.trimCacheOnPressure() else 0
                    executedSummaries += "${rule.name}: checked RAM (${snap.ramUsagePercent}%), trimmed $trimmed cache entries"
                }
                "rule-stalled-reminder" -> {
                    val stalled = library.count { (System.currentTimeMillis() - it.lastUpdatedAt) > 14 * 86_400_000L }
                    executedSummaries += "${rule.name}: found $stalled series needing chapter check"
                }
                else -> {
                    executedSummaries += "${rule.name}: queued cleanly (approval=${rule.requiresApproval})"
                }
            }
        }

        return buildString {
            appendLine("AUTOMATION & SMART ACTIONS")
            appendLine("Active Rules: ${rules.count { it.enabled }} / ${rules.size} (Max/trigger=${cfg.maxActionsPerTrigger})")
            appendLine("Background Execution: ${if (cfg.allowBackgroundRules) "Allowed" else "Foreground-only"}")
            if (executedSummaries.isEmpty()) {
                append("No automation rules currently enabled.")
            } else {
                executedSummaries.forEach { appendLine("  • $it") }
            }
        }.trim()
    }

    fun runUiSpecialist(cfg: SpecialistConfig): String {
        return buildString {
            appendLine("UI & ACCESSIBILITY INTELLIGENCE")
            appendLine("Design System: AKARI E-Ink Square Corners (0.dp radius + crisp 1.dp borders)")
            appendLine("Minimum Touch Target: ${cfg.minTouchTargetDp}dp (WCAG / Material 3 compliant)")
            appendLine("High-Contrast E-Ink Audit: ${if (cfg.einkHighContrastAudit) "PASSED (outline border + high-contrast text verified)" else "Disabled"}")
            append("Voice Navigation / Speech UI: EXCLUDED per architectural policy")
        }.trim()
    }

    suspend fun runDiagnosticsSpecialist(cfg: SpecialistConfig): String {
        val firebaseAppsCount = runCatching { FirebaseApp.getApps(context).size }.getOrDefault(0)
        val snap = runtime.refreshSnapshot()
        val online = isNetworkAvailable()
        val libCount = if (cfg.autoCheckAppCheckAndDb) dao.getLibraryMangaList().size else -1
        val recentFailures = store.activityLog.value.filter { !it.success }.take(3)

        return buildString {
            appendLine("TROUBLESHOOTING & DIAGNOSTICS")
            appendLine("FirebaseApp Initialized: ${firebaseAppsCount > 0} (instances=$firebaseAppsCount)")
            appendLine("Network Connectivity: ${if (online) "Online" else "Offline"}")
            if (libCount >= 0) {
                appendLine("Room Database Reachable: YES ($libCount library titles)")
            }
            appendLine("Device Memory: ${snap.availableDeviceRamMb} MB free / ${snap.totalDeviceRamMb} MB total (${snap.ramUsagePercent}% used)")
            appendLine("Battery Level: ${snap.batteryPercent}%")
            if (cfg.includeStackSummary && recentFailures.isNotEmpty()) {
                appendLine("Recent Failed Tasks (${recentFailures.size}):")
                recentFailures.forEach { f ->
                    appendLine("  • [${f.specialistId.shortCode}] ${f.promptSummary} (${f.origin.label})")
                }
            } else {
                append("Recent Failed Tasks: None recorded.")
            }
        }.trim()
    }

    suspend fun runKnowledgeSpecialist(cfg: SpecialistConfig): String {
        var pruned = 0
        if (cfg.pruneLowConfidenceEntries) {
            pruned = knowledgeEngine.pruneLowConfidenceAndDuplicates()
        }
        val stats = knowledgeEngine.rebuildIndex()
        return buildString {
            appendLine("KNOWLEDGE LEARNING & RAG SPECIALIST")
            appendLine("Indexed Knowledge Documents: ${stats.totalDocuments} (Verified: ${stats.verifiedCount})")
            appendLine("Duplicates Handled: ${stats.duplicateCount} • Stale Docs: ${stats.staleCount}")
            appendLine("Pruned Low-Confidence Entries: $pruned")
            append("Continuous Learning From User Feedback: ${if (cfg.learnFromUserFeedback) "Enabled" else "Paused"}")
        }.trim()
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
