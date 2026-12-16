package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.LibraryDisplayMode
import com.example.model.LibrarySortMode
import com.example.model.NovelReaderTheme
import com.example.model.NovelTextAlign
import com.example.model.ReaderScaleMode
import com.example.model.ReadingMode
import com.example.model.TapZonePreset
import com.example.model.VideoAspectRatio
import com.example.ui.theme.AkariThemePreset
import com.example.ui.theme.AppFontChoice
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CustomColorOverrides
import com.example.universal.AkariSettingsValidator
import com.example.universal.AkariUniversalSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val Context.akariDataStore by preferencesDataStore(name = "akari_preferences")

@Serializable
data class AppPreferencesState(
    val schemaVersion: Int = 2,
    // Section 3: Theme & Appearance (Permanent Square E-book UI Default)
    val themeMode: AppThemeMode = AppThemeMode.SQUARE_EBOOK,
    val themePreset: AkariThemePreset = AkariThemePreset.EBOOK_INK,
    val amoledBlack: Boolean = false,
    val dynamicColor: Boolean = false,
    val cornerRadiusDp: Int = 0,
    val borderThicknessDp: Int = 1,
    val preserveArtworkColor: Boolean = true,
    val fontChoice: AppFontChoice = AppFontChoice.PLUS_JAKARTA,
    val fontScale: Float = 1.0f,
    val fontWeightBias: Int = 400,
    val spacingUnitDp: Int = 8,
    val enableAnimations: Boolean = true,
    val iconTheme: String = "OUTLINED_SQUARE",
    val customPrimaryHex: Long? = null,
    val customSecondaryHex: Long? = null,
    val customAccentHex: Long? = null,
    val customBackgroundHex: Long? = null,
    val customSurfaceHex: Long? = null,
    val customTextHex: Long? = null,
    val customBorderHex: Long? = null,

    // Section 12: Interface & Navigation Settings
    val fiveColumnSettingsGrid: Boolean = true,
    val compactInterfaceMode: Boolean = false,
    val gestureNavigationEnabled: Boolean = true,
    val showStatusBar: Boolean = true,
    val showNavigationBar: Boolean = true,
    val screenOrientation: String = "SYSTEM",
    val gridSpanCount: Int = 3,

    // Section 4: Library & Collection
    val libraryDisplayMode: LibraryDisplayMode = LibraryDisplayMode.COMFORTABLE_GRID,
    val librarySortMode: LibrarySortMode = LibrarySortMode.TITLE,
    val librarySortAscending: Boolean = true,
    val filterUnreadOnly: Boolean = false,
    val filterDownloadedOnly: Boolean = false,
    val filterBookmarkedOnly: Boolean = false,
    val libraryMediaFilter: String = "ALL",
    val autoUpdateLibrary: Boolean = true,
    val autoUpdateFrequencyHours: Int = 12,
    val autoDownloadNewChapters: Boolean = false,
    val duplicateTitleCheck: Boolean = true,
    val trackerAutoSync: Boolean = true,

    // Section 5: Manga & Comic Reader
    val defaultReadingMode: ReadingMode = ReadingMode.RIGHT_TO_LEFT,
    val readerScaleMode: ReaderScaleMode = ReaderScaleMode.FIT_WIDTH,
    val cropBorders: Boolean = false,
    val tapZonePreset: TapZonePreset = TapZonePreset.DEFAULT,
    val volumeKeyNavigation: Boolean = true,
    val readerGrayscale: Boolean = false,
    val readerContrast: Float = 1.0f,
    val readerBrightness: Float = 1.0f,
    val showPageNumbers: Boolean = true,
    val keepScreenOn: Boolean = true,
    val doublePageSpread: Boolean = false,

    // Section 6: Novel & Light Novel Reader
    val novelFontChoice: AppFontChoice = AppFontChoice.SERIF,
    val novelFontSizeSp: Float = 17f,
    val novelLineHeightMultiplier: Float = 1.55f,
    val novelParagraphSpacingDp: Int = 12,
    val novelTextAlign: NovelTextAlign = NovelTextAlign.LEFT,
    val novelMarginDp: Int = 20,
    val novelReaderTheme: NovelReaderTheme = NovelReaderTheme.PURE_WHITE,
    val novelPagedMode: Boolean = false,
    val novelTtsRate: Float = 1.0f,
    val novelTtsPitch: Float = 1.0f,

    // Section 7: Anime & Video Player
    val videoDefaultQuality: String = "1080p",
    val videoPlaybackSpeed: Float = 1.0f,
    val videoAspectRatio: VideoAspectRatio = VideoAspectRatio.FIT,
    val videoAutoNextEpisode: Boolean = true,
    val videoSkipIntroOutro: Boolean = true,
    val videoPipEnabled: Boolean = true,
    val videoSubtitleSizeSp: Float = 16f,
    val videoSubtitleColorHex: Long = 0xFFFFFFFF,
    val videoSubtitleOffsetMs: Long = 0L,
    val videoAudioOffsetMs: Long = 0L,
    val videoPreferHardwareDecode: Boolean = true,
    val videoBackgroundPlay: Boolean = false,

    // Section 8 & 17: Storage, Cache & SAF
    val safTreeUri: String? = null,
    val safFolderDisplayName: String = "Internal App Vault",
    val sdCardPreferred: Boolean = false,
    val imageCacheLimitMb: Int = 250,
    val autoCleanCache: Boolean = true,
    val downloadedOnlyMode: Boolean = false,
    val incognitoMode: Boolean = false,
    val onboardingCompleted: Boolean = false,

    // Section 13: Connection & Network
    val proxyEnabled: Boolean = false,
    val proxyHost: String = "",
    val proxyPort: Int = 8080,
    val requestTimeoutSec: Int = 15,
    val retryCount: Int = 2,
    val dohEnabled: Boolean = false,
    val customUserAgent: String = "AKARI-Android/1.0",
    val wifiOnlyDownloads: Boolean = false,
    val offlineMode: Boolean = false,

    // Section 11: Security & Privacy
    val appLockEnabled: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val pinHash: String? = null,
    val pinSalt: String? = null,
    val autoLockTimeoutSec: Int = 60,
    val blockScreenshots: Boolean = false,

    // Section 9 & 10: Cloud Account, Google Drive 15 GB & Living Master Backup
    val googleAccountUid: String? = null,
    val googleAccountEmail: String? = null,
    val googleAccountDisplayName: String? = null,
    val driveConnected: Boolean = false,
    val driveQuotaUsedBytes: Long = 0L,
    val driveQuotaTotalBytes: Long = 16_106_127_360L, // 15 GiB
    val livingMasterBackupEnabled: Boolean = true,
    val livingMasterIntervalHours: Int = 1,
    val backupEncrypted: Boolean = true,
    val backupConflictPolicy: String = "MERGE_NEWEST",
    val lastBackupVersion: Int = 0,
    val lastBackupAt: Long = 0L,

    // Section 18: AI, OCR & Translation
    val aiEngineMode: String = "HYBRID", // HYBRID, FIREBASE_AI, MLKIT_ONLY, CUSTOM_KEY
    val aiTargetLanguage: String = "en",
    val aiAutoTranslateOverlay: Boolean = false,
    val customAiEndpoint: String = "https://api.openai.com/v1/chat/completions",
    val customAiModel: String = "gpt-4o-mini",
    val customAiKeyEncrypted: String? = null,

    // Section 1 & 2: Universal Hub Settings
    val universalSettings: AkariUniversalSettings = AkariUniversalSettings(),
) {
    fun toCustomColorOverrides(): CustomColorOverrides = CustomColorOverrides(
        primaryColor = customPrimaryHex,
        secondaryColor = customSecondaryHex,
        accentColor = customAccentHex,
        backgroundColor = customBackgroundHex,
        surfaceColor = customSurfaceHex,
        textColor = customTextHex,
        borderColor = customBorderHex,
    )
}

class PreferencesRepository(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val FULL_STATE_JSON = stringPreferencesKey("akari_full_preferences_v2")
    }

    val state: Flow<AppPreferencesState> = context.akariDataStore.data.map { prefs ->
        val raw = prefs[Keys.FULL_STATE_JSON]
        val decoded = if (!raw.isNullOrBlank()) {
            runCatching { json.decodeFromString<AppPreferencesState>(raw) }.getOrNull()
        } else {
            null
        }
        val base = decoded ?: AppPreferencesState()
        base.copy(
            schemaVersion = 2,
            cornerRadiusDp = base.cornerRadiusDp.coerceIn(0, 20),
            borderThicknessDp = base.borderThicknessDp.coerceIn(0, 3),
            fontScale = base.fontScale.coerceIn(0.8f, 1.4f),
            requestTimeoutSec = base.requestTimeoutSec.coerceIn(5, 60),
            retryCount = base.retryCount.coerceIn(0, 5),
            universalSettings = AkariSettingsValidator.migrate(base.universalSettings),
        )
    }

    suspend fun updatePreferences(transform: (AppPreferencesState) -> AppPreferencesState) {
        context.akariDataStore.edit { prefs ->
            val current = prefs[Keys.FULL_STATE_JSON]?.let {
                runCatching { json.decodeFromString<AppPreferencesState>(it) }.getOrNull()
            } ?: AppPreferencesState()
            val next = transform(current).let {
                it.copy(universalSettings = AkariSettingsValidator.normalize(it.universalSettings))
            }
            prefs[Keys.FULL_STATE_JSON] = json.encodeToString(next)
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) = updatePreferences { it.copy(themeMode = mode) }
    suspend fun setThemePreset(preset: AkariThemePreset) = updatePreferences { it.copy(themePreset = preset) }
    suspend fun setAmoledBlack(enabled: Boolean) = updatePreferences { it.copy(amoledBlack = enabled) }
    suspend fun setDynamicColor(enabled: Boolean) = updatePreferences { it.copy(dynamicColor = enabled) }
    suspend fun setLibraryDisplayMode(mode: LibraryDisplayMode) = updatePreferences { it.copy(libraryDisplayMode = mode) }
    suspend fun setLibrarySort(mode: LibrarySortMode, ascending: Boolean) = updatePreferences {
        it.copy(librarySortMode = mode, librarySortAscending = ascending)
    }
    suspend fun setLibraryFilters(unreadOnly: Boolean, downloadedOnly: Boolean, bookmarkedOnly: Boolean) =
        updatePreferences {
            it.copy(
                filterUnreadOnly = unreadOnly,
                filterDownloadedOnly = downloadedOnly,
                filterBookmarkedOnly = bookmarkedOnly,
            )
        }
    suspend fun setDefaultReadingMode(mode: ReadingMode) = updatePreferences { it.copy(defaultReadingMode = mode) }
    suspend fun setShowPageNumbers(show: Boolean) = updatePreferences { it.copy(showPageNumbers = show) }
    suspend fun setKeepScreenOn(keepOn: Boolean) = updatePreferences { it.copy(keepScreenOn = keepOn) }
    suspend fun setDownloadedOnlyMode(enabled: Boolean) = updatePreferences { it.copy(downloadedOnlyMode = enabled) }
    suspend fun setIncognitoMode(enabled: Boolean) = updatePreferences { it.copy(incognitoMode = enabled) }
    suspend fun setOnboardingCompleted(completed: Boolean) = updatePreferences { it.copy(onboardingCompleted = completed) }
    suspend fun updateUniversalSettings(settings: AkariUniversalSettings) = updatePreferences {
        it.copy(universalSettings = AkariSettingsValidator.normalize(settings))
    }

    suspend fun resetTheme() = updatePreferences {
        it.copy(
            themeMode = AppThemeMode.SQUARE_EBOOK,
            themePreset = AkariThemePreset.EBOOK_INK,
            amoledBlack = false,
            dynamicColor = false,
            cornerRadiusDp = 0,
            borderThicknessDp = 1,
            preserveArtworkColor = true,
            fontChoice = AppFontChoice.PLUS_JAKARTA,
            fontScale = 1.0f,
            fontWeightBias = 400,
            spacingUnitDp = 8,
            enableAnimations = true,
            customPrimaryHex = null,
            customSecondaryHex = null,
            customAccentHex = null,
            customBackgroundHex = null,
            customSurfaceHex = null,
            customTextHex = null,
            customBorderHex = null,
        )
    }

    suspend fun resetAllSettings() {
        context.akariDataStore.edit { prefs ->
            prefs[Keys.FULL_STATE_JSON] = json.encodeToString(AppPreferencesState(onboardingCompleted = true))
        }
    }

    suspend fun exportSettingsJson(): String {
        val current = state.first()
        return json.encodeToString(current)
    }

    suspend fun importSettingsJson(rawJson: String): Result<Unit> = runCatching {
        val decoded = json.decodeFromString<AppPreferencesState>(rawJson)
        updatePreferences { decoded }
    }
}
