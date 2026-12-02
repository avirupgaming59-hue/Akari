package com.example.akari.data.ai

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.LinkedHashMap

/**
 * Low-RAM execution supervisor tuned for constrained Android 11+ (API 30+) devices.
 * Handles on-demand specialist loading/unloading, LRU eviction, result caching,
 * context window trimming, and prompt compression.
 */
class LowRamAiRuntime(
    private val context: Context,
    private val store: AiPreferencesStore,
) {
    private val lock = Any()
    private val loadedLastUsedMs = LinkedHashMap<AiSpecialistId, Long>(8, 0.75f, true)
    private val resultCache = object : LinkedHashMap<String, CachedResponse>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CachedResponse>?): Boolean {
            return size > store.memorySettings.value.maxCacheEntries
        }
    }

    private var cacheHits = 0
    private var cacheMisses = 0
    private var activeTasks = 0

    private val _snapshot = MutableStateFlow(captureSnapshot())
    val snapshot: StateFlow<AiRuntimeSnapshot> = _snapshot.asStateFlow()

    private data class CachedResponse(
        val response: String,
        val modelUsed: String,
        val storedAtMs: Long,
    )

    fun ensureSpecialistLoaded(specialistId: AiSpecialistId): List<AiSpecialistId> {
        val unloaded = mutableListOf<AiSpecialistId>()
        synchronized(lock) {
            val settings = store.memorySettings.value
            val now = System.currentTimeMillis()
            evictIdleLocked(now, settings.autoUnloadIdleSeconds * 1000L, unloaded)
            loadedLastUsedMs[specialistId] = now
            while (loadedLastUsedMs.size > settings.maxLoadedSpecialists) {
                val eldestKey = loadedLastUsedMs.keys.firstOrNull { it != specialistId }
                    ?: loadedLastUsedMs.keys.firstOrNull()
                    ?: break
                if (eldestKey != specialistId) {
                    loadedLastUsedMs.remove(eldestKey)
                    unloaded += eldestKey
                } else {
                    break
                }
            }
        }
        refreshSnapshot()
        return unloaded
    }

    fun unloadSpecialist(specialistId: AiSpecialistId): Boolean {
        val removed = synchronized(lock) {
            loadedLastUsedMs.remove(specialistId) != null
        }
        refreshSnapshot()
        return removed
    }

    fun unloadAllIdle(forceAll: Boolean = false): Int {
        val count = synchronized(lock) {
            if (forceAll) {
                val n = loadedLastUsedMs.size
                loadedLastUsedMs.clear()
                n
            } else {
                val now = System.currentTimeMillis()
                val idleMs = store.memorySettings.value.autoUnloadIdleSeconds * 1000L
                val removed = mutableListOf<AiSpecialistId>()
                evictIdleLocked(now, idleMs, removed)
                removed.size
            }
        }
        refreshSnapshot()
        return count
    }

    fun trimCacheOnPressure(): Int {
        val cleared = synchronized(lock) {
            val before = resultCache.size
            val keep = (before / 2).coerceAtLeast(0)
            val iterator = resultCache.entries.iterator()
            var removed = 0
            while (iterator.hasNext() && resultCache.size > keep) {
                iterator.next()
                iterator.remove()
                removed++
            }
            removed
        }
        refreshSnapshot()
        return cleared
    }

    fun clearAllCache(): Int {
        val cleared = synchronized(lock) {
            val size = resultCache.size
            resultCache.clear()
            size
        }
        refreshSnapshot()
        return cleared
    }

    fun lookupCache(key: String): Pair<String, String>? {
        if (!store.memorySettings.value.resultCacheEnabled) return null
        val hit = synchronized(lock) {
            val entry = resultCache[key]
            if (entry != null) {
                cacheHits++
                entry.response to entry.modelUsed
            } else {
                cacheMisses++
                null
            }
        }
        refreshSnapshot()
        return hit
    }

    fun storeCache(key: String, response: String, modelUsed: String) {
        if (!store.memorySettings.value.resultCacheEnabled || response.isBlank()) return
        synchronized(lock) {
            resultCache[key] = CachedResponse(
                response = response,
                modelUsed = modelUsed,
                storedAtMs = System.currentTimeMillis(),
            )
            val max = store.memorySettings.value.maxCacheEntries
            val it = resultCache.entries.iterator()
            while (resultCache.size > max && it.hasNext()) {
                it.next()
                it.remove()
            }
        }
        refreshSnapshot()
    }

    fun beginTask() {
        synchronized(lock) { activeTasks++ }
        refreshSnapshot()
    }

    fun endTask() {
        synchronized(lock) { activeTasks = (activeTasks - 1).coerceAtLeast(0) }
        refreshSnapshot()
    }

    /**
     * Compresses prompt whitespace, removes duplicate blank lines, and enforces
     * the quantization-scaled maxContextTokens character budget (~4 chars/token).
     */
    fun compressPromptForBudget(rawText: String): Pair<String, Int> {
        val settings = store.memorySettings.value
        val effectiveTokens = (settings.maxContextTokens * settings.quantizationProfile.contextMultiplier).toInt()
        val maxChars = (effectiveTokens * 4).coerceAtLeast(512)
        val originalApproxTokens = (rawText.length / 4).coerceAtLeast(1)

        val compacted = if (settings.promptCompressionEnabled) {
            rawText
                .lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .joinToString("\n")
                .replace(Regex(" {2,}"), " ")
        } else {
            rawText.trim()
        }

        val bounded = if (compacted.length > maxChars) {
            compacted.take(maxChars - 32) + "\n...[trimmed for low-RAM]"
        } else {
            compacted
        }
        val finalApproxTokens = (bounded.length / 4).coerceAtLeast(1)
        val saved = (originalApproxTokens - finalApproxTokens).coerceAtLeast(0)
        return bounded to saved
    }

    fun isBatteryConstrained(): Boolean {
        if (!store.memorySettings.value.backgroundThrottleOnLowBattery) return false
        return captureBatteryPercent() in 1..20
    }

    fun refreshSnapshot(): AiRuntimeSnapshot {
        val snap = captureSnapshot()
        _snapshot.value = snap
        return snap
    }

    private fun evictIdleLocked(
        nowMs: Long,
        idleWindowMs: Long,
        outRemoved: MutableList<AiSpecialistId>,
    ) {
        val iterator = loadedLastUsedMs.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (nowMs - entry.value > idleWindowMs) {
                outRemoved += entry.key
                iterator.remove()
            }
        }
    }

    private fun captureSnapshot(): AiRuntimeSnapshot {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)

        val totalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1024L)
        val availMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(64L)
        val runtime = Runtime.getRuntime()
        val heapUsedMb = ((runtime.totalMemory() - runtime.freeMemory()) / (1024L * 1024L)).coerceAtLeast(1L)
        val heapMaxMb = (runtime.maxMemory() / (1024L * 1024L)).coerceAtLeast(128L)
        val ramUsagePercent = (((totalMb - availMb).toFloat() / totalMb.toFloat()) * 100f).toInt().coerceIn(5, 99)

        val loaded: List<AiSpecialistId>
        val cacheCount: Int
        val hits: Int
        val misses: Int
        val tasks: Int
        synchronized(lock) {
            loaded = loadedLastUsedMs.keys.toList()
            cacheCount = resultCache.size
            hits = cacheHits
            misses = cacheMisses
            tasks = activeTasks
        }

        return AiRuntimeSnapshot(
            totalDeviceRamMb = totalMb,
            availableDeviceRamMb = availMb,
            heapUsedMb = heapUsedMb,
            heapMaxMb = heapMaxMb,
            ramUsagePercent = ramUsagePercent,
            isLowMemoryDevice = memInfo.lowMemory || totalMb <= 4096L,
            batteryPercent = captureBatteryPercent(),
            loadedSpecialists = loaded,
            cacheEntryCount = cacheCount,
            cacheHitCount = hits,
            cacheMissCount = misses,
            activeTaskCount = tasks,
        )
    }

    private fun captureBatteryPercent(): Int {
        return runCatching {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
        }.getOrDefault(100)
    }
}
