package akari.core.database

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import akari.core.media.AkariThemePreset
import akari.core.media.AuthMode
import akari.core.media.EInkVisualMode
import akari.core.media.MangaReaderOverride
import akari.core.media.MangaReaderSettings
import akari.core.media.ReadingDirection
import akari.core.media.ThemeMode
import akari.core.media.toCanonicalReadingMode
import akari.core.media.toLegacyDirection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.akariDataStore: DataStore<Preferences> by preferencesDataStore(name = "akari_settings")
private val settingsJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

data class AkariSettings(
    val themePreset: AkariThemePreset = AkariThemePreset.TOKYO_NIGHT,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isAmoled: Boolean = false,
    val appLanguageTag: String = "system",
    val floatingHubVisible: Boolean = true,
    val hubOffsetX: Float = 0.85f,
    val hubOffsetY: Float = 0.78f,
    val defaultMangaDirection: ReadingDirection = ReadingDirection.RTL,
    val novelFontSizeSp: Int = 18,
    val novelLineHeightMultiplier: Float = 1.55f,
    val ocrOverlayEnabledByDefault: Boolean = true,
    val cloudAiConsentGranted: Boolean = false,
    val offlineOnlyMode: Boolean = false,
    val selectedAiProviderId: String = "local_on_device",
    val selectedAiModelId: String = "mlkit-on-device",
    val customOpenAiBaseUrl: String = "https://api.openai.com/v1",
    val cloudRuntimeEndpoint: String = "",
    val authMode: AuthMode = AuthMode.LOCAL_ONLY,
    val safLibraryTreeUri: String = "",
    val safBackupTreeUri: String = "",
    val rollingBackupRetentionCount: Int = 5,
    val biometricLockEnabled: Boolean = false,
    val aiRequestLimitPerSession: Int = 40,
    val aiTokensUsedTotal: Long = 0L,
    val globalMangaSettings: MangaReaderSettings = MangaReaderSettings(),
    val deviceMangaOverride: MangaReaderOverride = MangaReaderOverride(),
    val einkVisualMode: EInkVisualMode = EInkVisualMode.STANDARD_OLED,
    val diskCacheMaxMb: Int = 256,
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val IS_AMOLED = booleanPreferencesKey("is_amoled")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val HUB_VISIBLE = booleanPreferencesKey("hub_visible")
        val HUB_X = floatPreferencesKey("hub_x")
        val HUB_Y = floatPreferencesKey("hub_y")
        val MANGA_DIR = stringPreferencesKey("manga_dir")
        val NOVEL_FONT_SP = intPreferencesKey("novel_font_sp")
        val NOVEL_LINE_HEIGHT = floatPreferencesKey("novel_line_height")
        val OCR_OVERLAY = booleanPreferencesKey("ocr_overlay")
        val CLOUD_AI_CONSENT = booleanPreferencesKey("cloud_ai_consent")
        val OFFLINE_ONLY = booleanPreferencesKey("offline_only")
        val AI_PROVIDER_ID = stringPreferencesKey("ai_provider_id")
        val AI_MODEL_ID = stringPreferencesKey("ai_model_id")
        val CUSTOM_OPENAI_URL = stringPreferencesKey("custom_openai_url")
        val CLOUD_RUNTIME_URL = stringPreferencesKey("cloud_runtime_url")
        val AUTH_MODE = stringPreferencesKey("auth_mode")
        val SAF_LIBRARY_URI = stringPreferencesKey("saf_library_uri")
        val SAF_BACKUP_URI = stringPreferencesKey("saf_backup_uri")
        val BACKUP_RETENTION = intPreferencesKey("backup_retention")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val AI_REQUEST_LIMIT = intPreferencesKey("ai_request_limit")
        val AI_TOKENS_TOTAL = longPreferencesKey("ai_tokens_total")
        val GLOBAL_MANGA_SETTINGS_JSON = stringPreferencesKey("global_manga_settings_json")
        val DEVICE_MANGA_OVERRIDE_JSON = stringPreferencesKey("device_manga_override_json")
        val EINK_VISUAL_MODE = stringPreferencesKey("eink_visual_mode")
        val DISK_CACHE_MAX_MB = intPreferencesKey("disk_cache_max_mb")
    }

    val settings: Flow<AkariSettings> = context.akariDataStore.data.map { prefs ->
        val legacyDir = prefs[Keys.MANGA_DIR]?.let { runCatching { ReadingDirection.valueOf(it) }.getOrNull() }
            ?: ReadingDirection.RTL
        val globalManga = prefs[Keys.GLOBAL_MANGA_SETTINGS_JSON]?.let { raw ->
            runCatching { settingsJson.decodeFromString<MangaReaderSettings>(raw).normalized() }.getOrNull()
        } ?: MangaReaderSettings(readingMode = legacyDir.toCanonicalReadingMode())
        val deviceOverride = prefs[Keys.DEVICE_MANGA_OVERRIDE_JSON]?.let { raw ->
            runCatching { settingsJson.decodeFromString<MangaReaderOverride>(raw) }.getOrNull()
        } ?: MangaReaderOverride()

        AkariSettings(
            themePreset = prefs[Keys.THEME_PRESET]?.let { runCatching { AkariThemePreset.valueOf(it) }.getOrNull() }
                ?: AkariThemePreset.TOKYO_NIGHT,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            isAmoled = prefs[Keys.IS_AMOLED] ?: false,
            appLanguageTag = prefs[Keys.APP_LANGUAGE] ?: "system",
            floatingHubVisible = prefs[Keys.HUB_VISIBLE] ?: true,
            hubOffsetX = prefs[Keys.HUB_X] ?: 0.85f,
            hubOffsetY = prefs[Keys.HUB_Y] ?: 0.78f,
            defaultMangaDirection = legacyDir,
            novelFontSizeSp = prefs[Keys.NOVEL_FONT_SP] ?: 18,
            novelLineHeightMultiplier = prefs[Keys.NOVEL_LINE_HEIGHT] ?: 1.55f,
            ocrOverlayEnabledByDefault = prefs[Keys.OCR_OVERLAY] ?: true,
            cloudAiConsentGranted = prefs[Keys.CLOUD_AI_CONSENT] ?: false,
            offlineOnlyMode = prefs[Keys.OFFLINE_ONLY] ?: false,
            selectedAiProviderId = prefs[Keys.AI_PROVIDER_ID] ?: "local_on_device",
            selectedAiModelId = prefs[Keys.AI_MODEL_ID] ?: "mlkit-on-device",
            customOpenAiBaseUrl = prefs[Keys.CUSTOM_OPENAI_URL] ?: "https://api.openai.com/v1",
            cloudRuntimeEndpoint = prefs[Keys.CLOUD_RUNTIME_URL] ?: "",
            authMode = prefs[Keys.AUTH_MODE]?.let { runCatching { AuthMode.valueOf(it) }.getOrNull() }
                ?: AuthMode.LOCAL_ONLY,
            safLibraryTreeUri = prefs[Keys.SAF_LIBRARY_URI] ?: "",
            safBackupTreeUri = prefs[Keys.SAF_BACKUP_URI] ?: "",
            rollingBackupRetentionCount = prefs[Keys.BACKUP_RETENTION] ?: 5,
            biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK] ?: false,
            aiRequestLimitPerSession = prefs[Keys.AI_REQUEST_LIMIT] ?: 40,
            aiTokensUsedTotal = prefs[Keys.AI_TOKENS_TOTAL] ?: 0L,
            globalMangaSettings = globalManga,
            deviceMangaOverride = deviceOverride,
            einkVisualMode = prefs[Keys.EINK_VISUAL_MODE]?.let { runCatching { EInkVisualMode.valueOf(it) }.getOrNull() }
                ?: EInkVisualMode.STANDARD_OLED,
            diskCacheMaxMb = (prefs[Keys.DISK_CACHE_MAX_MB] ?: 256).coerceIn(64, 2048),
        )
    }

    suspend fun updateTheme(preset: AkariThemePreset, mode: ThemeMode, amoled: Boolean) {
        context.akariDataStore.edit {
            it[Keys.THEME_PRESET] = preset.name
            it[Keys.THEME_MODE] = mode.name
            it[Keys.IS_AMOLED] = amoled
        }
    }

    suspend fun setLanguageTag(tag: String) {
        context.akariDataStore.edit { it[Keys.APP_LANGUAGE] = tag }
    }

    suspend fun setFloatingHubVisible(visible: Boolean) {
        context.akariDataStore.edit { it[Keys.HUB_VISIBLE] = visible }
    }

    suspend fun updateHubPosition(xFraction: Float, yFraction: Float) {
        context.akariDataStore.edit {
            it[Keys.HUB_X] = xFraction.coerceIn(0.05f, 0.92f)
            it[Keys.HUB_Y] = yFraction.coerceIn(0.10f, 0.88f)
        }
    }

    suspend fun updateNovelTypography(fontSizeSp: Int, lineHeight: Float) {
        context.akariDataStore.edit {
            it[Keys.NOVEL_FONT_SP] = fontSizeSp.coerceIn(13, 28)
            it[Keys.NOVEL_LINE_HEIGHT] = lineHeight.coerceIn(1.2f, 2.1f)
        }
    }

    suspend fun setDefaultMangaDirection(direction: ReadingDirection) {
        context.akariDataStore.edit { prefs ->
            prefs[Keys.MANGA_DIR] = direction.name
            val existing = prefs[Keys.GLOBAL_MANGA_SETTINGS_JSON]?.let { raw ->
                runCatching { settingsJson.decodeFromString<MangaReaderSettings>(raw) }.getOrNull()
            } ?: MangaReaderSettings()
            prefs[Keys.GLOBAL_MANGA_SETTINGS_JSON] = settingsJson.encodeToString(
                existing.copy(readingMode = direction.toCanonicalReadingMode()).normalized(),
            )
        }
    }

    suspend fun saveGlobalMangaSettings(settings: MangaReaderSettings) {
        val normalized = settings.normalized()
        context.akariDataStore.edit { prefs ->
            prefs[Keys.GLOBAL_MANGA_SETTINGS_JSON] = settingsJson.encodeToString(normalized)
            prefs[Keys.MANGA_DIR] = normalized.readingMode.toLegacyDirection().name
        }
    }

    suspend fun saveDeviceMangaOverride(override: MangaReaderOverride) {
        context.akariDataStore.edit { prefs ->
            if (override.isEmpty()) {
                prefs.remove(Keys.DEVICE_MANGA_OVERRIDE_JSON)
            } else {
                prefs[Keys.DEVICE_MANGA_OVERRIDE_JSON] = settingsJson.encodeToString(override)
            }
        }
    }

    suspend fun setCloudAiConsent(granted: Boolean) {
        context.akariDataStore.edit { it[Keys.CLOUD_AI_CONSENT] = granted }
    }

    suspend fun setOfflineOnlyMode(offlineOnly: Boolean) {
        context.akariDataStore.edit { it[Keys.OFFLINE_ONLY] = offlineOnly }
    }

    suspend fun selectAiProvider(providerId: String, modelId: String) {
        context.akariDataStore.edit {
            it[Keys.AI_PROVIDER_ID] = providerId
            it[Keys.AI_MODEL_ID] = modelId
        }
    }

    suspend fun setCustomOpenAiUrl(url: String) {
        context.akariDataStore.edit { it[Keys.CUSTOM_OPENAI_URL] = url.trim() }
    }

    suspend fun setCloudRuntimeEndpoint(url: String) {
        context.akariDataStore.edit { it[Keys.CLOUD_RUNTIME_URL] = url.trim() }
    }

    suspend fun setAuthMode(mode: AuthMode) {
        context.akariDataStore.edit { it[Keys.AUTH_MODE] = mode.name }
    }

    suspend fun setSafLibraryTreeUri(uri: String) {
        context.akariDataStore.edit { it[Keys.SAF_LIBRARY_URI] = uri }
    }

    suspend fun setSafBackupTreeUri(uri: String) {
        context.akariDataStore.edit { it[Keys.SAF_BACKUP_URI] = uri }
    }

    suspend fun setBackupRetention(count: Int) {
        context.akariDataStore.edit { it[Keys.BACKUP_RETENTION] = count.coerceIn(1, 20) }
    }

    suspend fun setBiometricLock(enabled: Boolean) {
        context.akariDataStore.edit { it[Keys.BIOMETRIC_LOCK] = enabled }
    }

    suspend fun addTokenUsage(delta: Int) {
        if (delta <= 0) return
        context.akariDataStore.edit {
            val current = it[Keys.AI_TOKENS_TOTAL] ?: 0L
            it[Keys.AI_TOKENS_TOTAL] = current + delta
        }
    }

    suspend fun setEInkVisualMode(mode: EInkVisualMode) {
        context.akariDataStore.edit { it[Keys.EINK_VISUAL_MODE] = mode.name }
    }

    suspend fun setDiskCacheMaxMb(maxMb: Int) {
        context.akariDataStore.edit { it[Keys.DISK_CACHE_MAX_MB] = maxMb.coerceIn(64, 2048) }
    }

    suspend fun applyRestoredSettings(settings: AkariSettings) {
        context.akariDataStore.edit {
            it[Keys.THEME_PRESET] = settings.themePreset.name
            it[Keys.THEME_MODE] = settings.themeMode.name
            it[Keys.IS_AMOLED] = settings.isAmoled
            it[Keys.EINK_VISUAL_MODE] = settings.einkVisualMode.name
            it[Keys.DISK_CACHE_MAX_MB] = settings.diskCacheMaxMb.coerceIn(64, 2048)
            it[Keys.APP_LANGUAGE] = settings.appLanguageTag
            it[Keys.HUB_VISIBLE] = settings.floatingHubVisible
            it[Keys.MANGA_DIR] = settings.defaultMangaDirection.name
            it[Keys.NOVEL_FONT_SP] = settings.novelFontSizeSp
            it[Keys.NOVEL_LINE_HEIGHT] = settings.novelLineHeightMultiplier
            it[Keys.OCR_OVERLAY] = settings.ocrOverlayEnabledByDefault
            it[Keys.BACKUP_RETENTION] = settings.rollingBackupRetentionCount
            it[Keys.GLOBAL_MANGA_SETTINGS_JSON] = settingsJson.encodeToString(settings.globalMangaSettings.normalized())
            if (settings.deviceMangaOverride.isEmpty()) {
                it.remove(Keys.DEVICE_MANGA_OVERRIDE_JSON)
            } else {
                it[Keys.DEVICE_MANGA_OVERRIDE_JSON] = settingsJson.encodeToString(settings.deviceMangaOverride)
            }
        }
    }
}
