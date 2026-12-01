package akari.core.database

import akari.core.media.MangaReaderOverride
import akari.core.media.MangaReaderSettings
import akari.core.media.MangaReaderSettingsScope
import akari.core.media.resolveMangaReaderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class MangaScopedSettingsState(
    val global: MangaReaderSettings = MangaReaderSettings(),
    val deviceOverride: MangaReaderOverride = MangaReaderOverride(),
    val mangaOverride: MangaReaderOverride = MangaReaderOverride(),
    val resolved: MangaReaderSettings = MangaReaderSettings(),
) {
    val hasMangaOverride: Boolean get() = !mangaOverride.isEmpty()
    val hasDeviceOverride: Boolean get() = !deviceOverride.isEmpty()

    /**
     * Settings values currently editable in the requested scope tab.
     */
    fun editableSettingsFor(scope: MangaReaderSettingsScope): MangaReaderSettings = when (scope) {
        MangaReaderSettingsScope.GLOBAL -> global
        MangaReaderSettingsScope.DEVICE -> deviceOverride.applyTo(global)
        MangaReaderSettingsScope.MANGA -> resolved
    }
}

class MangaReaderSettingsRepository(
    private val db: AkariDatabase,
    private val settingsRepository: SettingsRepository,
) {
    private val overrideDao = db.mangaReaderOverrideDao()
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = false }

    fun observeEffectiveSettings(entryId: String): Flow<MangaScopedSettingsState> {
        return combine(
            settingsRepository.settings,
            overrideDao.observeByEntry(entryId),
        ) { appSettings, entity ->
            val global = appSettings.globalMangaSettings.normalized()
            val device = appSettings.deviceMangaOverride
            val manga = entity?.overrideJson?.let { raw ->
                runCatching { json.decodeFromString<MangaReaderOverride>(raw) }.getOrNull()
            } ?: MangaReaderOverride()
            MangaScopedSettingsState(
                global = global,
                deviceOverride = device,
                mangaOverride = manga,
                resolved = resolveMangaReaderSettings(
                    globalDefault = global,
                    deviceOverride = device,
                    mangaOverride = manga,
                ),
            )
        }
    }

    suspend fun updateInScope(
        entryId: String,
        scope: MangaReaderSettingsScope,
        transform: (currentEffectiveInScope: MangaReaderSettings, currentOverride: MangaReaderOverride) -> Pair<MangaReaderSettings, MangaReaderOverride>,
    ) {
        when (scope) {
            MangaReaderSettingsScope.GLOBAL -> {
                val currentGlobal = currentGlobalSnapshot()
                val (updatedGlobal, _) = transform(currentGlobal, MangaReaderOverride())
                settingsRepository.saveGlobalMangaSettings(updatedGlobal.normalized())
            }
            MangaReaderSettingsScope.DEVICE -> {
                val currentGlobal = currentGlobalSnapshot()
                val currentDevice = currentDeviceOverrideSnapshot()
                val effective = currentDevice.applyTo(currentGlobal)
                val (_, updatedOverride) = transform(effective, currentDevice)
                settingsRepository.saveDeviceMangaOverride(updatedOverride)
            }
            MangaReaderSettingsScope.MANGA -> {
                val currentGlobal = currentGlobalSnapshot()
                val currentDevice = currentDeviceOverrideSnapshot()
                val currentManga = getMangaOverride(entryId)
                val effective = resolveMangaReaderSettings(currentGlobal, currentDevice, currentManga)
                val (_, updatedOverride) = transform(effective, currentManga)
                saveMangaOverride(entryId, updatedOverride)
            }
        }
    }

    suspend fun saveGlobal(settings: MangaReaderSettings) {
        settingsRepository.saveGlobalMangaSettings(settings.normalized())
    }

    suspend fun saveDeviceOverride(override: MangaReaderOverride) {
        settingsRepository.saveDeviceMangaOverride(override)
    }

    suspend fun getMangaOverride(entryId: String): MangaReaderOverride {
        val raw = overrideDao.getByEntry(entryId)?.overrideJson ?: return MangaReaderOverride()
        return runCatching { json.decodeFromString<MangaReaderOverride>(raw) }.getOrDefault(MangaReaderOverride())
    }

    suspend fun saveMangaOverride(entryId: String, override: MangaReaderOverride) {
        if (override.isEmpty()) {
            overrideDao.deleteByEntry(entryId)
        } else {
            overrideDao.upsert(
                MangaReaderOverrideEntity(
                    entryId = entryId,
                    overrideJson = json.encodeToString(override),
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun resetManga(entryId: String) {
        overrideDao.deleteByEntry(entryId)
    }

    suspend fun resetDeviceOverride() {
        settingsRepository.saveDeviceMangaOverride(MangaReaderOverride())
    }

    private suspend fun currentGlobalSnapshot(): MangaReaderSettings {
        var result = MangaReaderSettings()
        settingsRepository.settings.collectOnce { result = it.globalMangaSettings.normalized() }
        return result
    }

    private suspend fun currentDeviceOverrideSnapshot(): MangaReaderOverride {
        var result = MangaReaderOverride()
        settingsRepository.settings.collectOnce { result = it.deviceMangaOverride }
        return result
    }
}

private suspend inline fun <T> Flow<T>.collectOnce(crossinline block: (T) -> Unit) {
    try {
        collect { value ->
            block(value)
            throw StopFlowCollection()
        }
    } catch (_: StopFlowCollection) {
        // Intentional early exit on first emission
    }
}

private class StopFlowCollection : RuntimeException()
