package com.akari.reader.data.local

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
import com.akari.reader.core.model.AnimePreferences
import com.akari.reader.core.model.DownloadPreferences
import com.akari.reader.core.model.MangaPreferences
import com.akari.reader.core.model.MangaScaleMode
import com.akari.reader.core.model.MangaTapZonePreset
import com.akari.reader.core.model.NovelFontFamily
import com.akari.reader.core.model.NovelPreferences
import com.akari.reader.core.model.NovelReadingLayout
import com.akari.reader.core.model.NovelSurfaceTheme
import com.akari.reader.core.model.ReaderMode
import com.akari.reader.core.model.ReaderOrientation
import com.akari.reader.core.model.ReaderPreferences
import com.akari.reader.core.model.StorageBackend
import com.akari.reader.core.model.StoragePreferences
import com.akari.reader.core.model.ThemeCustomization
import com.akari.reader.core.model.ThemeMode
import com.akari.reader.core.model.TranslationStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.akariDataStore: DataStore<Preferences> by preferencesDataStore(name = "akari_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PRESET_ID = stringPreferencesKey("theme_preset_id")
        val ACCENT_ARGB = longPreferencesKey("accent_argb")
        val SECONDARY_ARGB = longPreferencesKey("secondary_argb")
        val CUSTOM_PALETTE_JSON = stringPreferencesKey("theme_custom_palette_json")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val FLOATING_AI_ORB = booleanPreferencesKey("floating_ai_orb")

        // Manga Reader
        val MANGA_READER_MODE = stringPreferencesKey("manga_reader_mode")
        val MANGA_SCALE_MODE = stringPreferencesKey("manga_scale_mode")
        val MANGA_CUSTOM_SCALE = floatPreferencesKey("manga_custom_scale")
        val MANGA_ORIENTATION = stringPreferencesKey("manga_orientation")
        val MANGA_TAP_ZONE = stringPreferencesKey("manga_tap_zone")
        val MANGA_TRANSITION_ANIM = booleanPreferencesKey("manga_transition_anim")
        val MANGA_BORDER_CROP = booleanPreferencesKey("manga_border_crop")
        val MANGA_ROTATION_DEG = intPreferencesKey("manga_rotation_deg")
        val MANGA_KEEP_AWAKE = booleanPreferencesKey("manga_keep_awake")
        val MANGA_PRELOAD_COUNT = intPreferencesKey("manga_preload_count")
        val MANGA_CACHE_LIMIT_MB = intPreferencesKey("manga_cache_limit_mb")

        // Novel Reader
        val NOVEL_LAYOUT = stringPreferencesKey("novel_layout")
        val NOVEL_FONT_SIZE = floatPreferencesKey("novel_font_size")
        val NOVEL_LINE_HEIGHT = floatPreferencesKey("novel_line_height")
        val NOVEL_MARGIN_DP = intPreferencesKey("novel_margin_dp")
        val NOVEL_PARAGRAPH_SPACING_DP = intPreferencesKey("novel_paragraph_spacing_dp")
        val NOVEL_INDENT_DP = intPreferencesKey("novel_indent_dp")
        val NOVEL_FONT_FAMILY = stringPreferencesKey("novel_font_family")
        val NOVEL_JUSTIFY = booleanPreferencesKey("novel_justify")
        val NOVEL_SURFACE = stringPreferencesKey("novel_surface")
        val NOVEL_CUSTOM_BG_ARGB = longPreferencesKey("novel_custom_bg_argb")
        val NOVEL_CUSTOM_TEXT_ARGB = longPreferencesKey("novel_custom_text_argb")
        val NOVEL_AUTO_SCROLL_ENABLED = booleanPreferencesKey("novel_auto_scroll_enabled")
        val NOVEL_AUTO_SCROLL_WPM = intPreferencesKey("novel_auto_scroll_wpm")
        val NOVEL_TAP_TO_TURN = booleanPreferencesKey("novel_tap_to_turn")
        val NOVEL_KEEP_AWAKE = booleanPreferencesKey("novel_keep_awake")
        val NOVEL_SHOW_STATS = booleanPreferencesKey("novel_show_stats")

        // Anime Viewer
        val ANIME_AUTO_PLAY_NEXT = booleanPreferencesKey("anime_auto_play_next")
        val ANIME_SKIP_INTRO_SEC = intPreferencesKey("anime_skip_intro_sec")
        val ANIME_KEEP_AWAKE = booleanPreferencesKey("anime_keep_awake")
        val ANIME_GESTURES_ENABLED = booleanPreferencesKey("anime_gestures_enabled")
        val ANIME_GESTURE_SENSITIVITY = floatPreferencesKey("anime_gesture_sensitivity")
        val ANIME_DOUBLE_TAP_SEEK_SEC = intPreferencesKey("anime_double_tap_seek_sec")
        val ANIME_AUDIO_LANG = stringPreferencesKey("anime_audio_lang")
        val ANIME_SUB_SIZE_SP = floatPreferencesKey("anime_sub_size_sp")
        val ANIME_SUB_TEXT_ARGB = longPreferencesKey("anime_sub_text_argb")
        val ANIME_SUB_BG_OPACITY = floatPreferencesKey("anime_sub_bg_opacity")
        val ANIME_SUB_BOTTOM_DP = intPreferencesKey("anime_sub_bottom_dp")
        val ANIME_SUB_CHARSET = stringPreferencesKey("anime_sub_charset")
        val ANIME_PIP_ENABLED = booleanPreferencesKey("anime_pip_enabled")

        // Downloads & Storage & Cloud WebView
        val DL_MAX_CONCURRENT = intPreferencesKey("dl_max_concurrent")
        val DL_WIFI_ONLY = booleanPreferencesKey("dl_wifi_only")
        val DL_SKIP_DUPLICATES = booleanPreferencesKey("dl_skip_duplicates")
        val STORAGE_BACKEND = stringPreferencesKey("storage_backend")
        val STORAGE_SD_TREE_URI = stringPreferencesKey("storage_sd_tree_uri")
        val STORAGE_SAF_DISPLAY_NAME = stringPreferencesKey("storage_saf_display_name")
        val STORAGE_CACHE_CAP_MB = intPreferencesKey("storage_cache_cap_mb")
        val STORAGE_LARGE_WARN_MB = intPreferencesKey("storage_large_warn_mb")
        val CLOUD_ORIGIN_URL = stringPreferencesKey("cloud_origin_url")

        // AI
        val AI_TARGET_LANG = stringPreferencesKey("ai_target_lang")
        val AI_STYLE = stringPreferencesKey("ai_style")
    }

    private val themeJson = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }

    val themeCustomization: Flow<ThemeCustomization> = context.akariDataStore.data.map { prefs ->
        val customPalette = prefs[Keys.CUSTOM_PALETTE_JSON]
            ?.takeIf { it.isNotBlank() }
            ?.let { raw ->
                runCatching {
                    themeJson.decodeFromString<com.akari.reader.core.model.AkariColorPalette>(raw)
                }.getOrNull()
            }
        ThemeCustomization(
            themeMode =
            prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.AMOLED,
            presetId = prefs[Keys.PRESET_ID] ?: "black_ebook",
            accentColorArgb = prefs[Keys.ACCENT_ARGB] ?: 0xFFD94436L,
            secondaryColorArgb = prefs[Keys.SECONDARY_ARGB] ?: 0xFF4C73F0L,
            customPalette = customPalette,
        )
    }

    val activeLanguageCode: Flow<String> = context.akariDataStore.data.map { prefs ->
        prefs[Keys.LANGUAGE_CODE] ?: "en"
    }

    val floatingAiOrbEnabled: Flow<Boolean> = context.akariDataStore.data.map { prefs ->
        prefs[Keys.FLOATING_AI_ORB] ?: true
    }

    val readerPreferences: Flow<ReaderPreferences> = context.akariDataStore.data.map { prefs ->
        val mangaMode = prefs[Keys.MANGA_READER_MODE]?.let { runCatching { ReaderMode.valueOf(it) }.getOrNull() }
            ?: ReaderMode.VERTICAL_WEBTOON
        val novelFontSize = prefs[Keys.NOVEL_FONT_SIZE] ?: 18f
        val novelLineHeight = prefs[Keys.NOVEL_LINE_HEIGHT] ?: 1.6f
        val novelMargin = prefs[Keys.NOVEL_MARGIN_DP] ?: 20
        val novelFontFamily =
            prefs[Keys.NOVEL_FONT_FAMILY]?.let { runCatching { NovelFontFamily.valueOf(it) }.getOrNull() }
                ?: NovelFontFamily.SERIF
        val novelJustify = prefs[Keys.NOVEL_JUSTIFY] ?: false
        val novelSurface = prefs[Keys.NOVEL_SURFACE]?.let { runCatching { NovelSurfaceTheme.valueOf(it) }.getOrNull() }
            ?: NovelSurfaceTheme.FOLLOW_APP

        ReaderPreferences(
            mangaReaderMode = mangaMode,
            novelFontSizeSp = novelFontSize,
            novelLineHeightMultiplier = novelLineHeight,
            novelHorizontalMarginDp = novelMargin,
            novelFontFamily = novelFontFamily,
            novelJustifyText = novelJustify,
            novelSurfaceTheme = novelSurface,
            manga = MangaPreferences(
                readerMode = mangaMode,
                scaleMode = prefs[Keys.MANGA_SCALE_MODE]?.let { runCatching { MangaScaleMode.valueOf(it) }.getOrNull() }
                    ?: MangaScaleMode.FIT_WIDTH,
                customScaleFactor = (prefs[Keys.MANGA_CUSTOM_SCALE] ?: 1.0f).coerceIn(0.6f, 2.5f),
                orientation =
                prefs[Keys.MANGA_ORIENTATION]?.let { runCatching { ReaderOrientation.valueOf(it) }.getOrNull() }
                    ?: ReaderOrientation.SYSTEM,
                tapZonePreset =
                prefs[Keys.MANGA_TAP_ZONE]?.let { runCatching { MangaTapZonePreset.valueOf(it) }.getOrNull() }
                    ?: MangaTapZonePreset.EDGES_NEXT_PREV,
                pageTransitionAnimated = prefs[Keys.MANGA_TRANSITION_ANIM] ?: true,
                borderCropEnabled = prefs[Keys.MANGA_BORDER_CROP] ?: false,
                rotationDegrees = (prefs[Keys.MANGA_ROTATION_DEG] ?: 0) % 360,
                keepScreenAwake = prefs[Keys.MANGA_KEEP_AWAKE] ?: true,
                preloadPagesCount = (prefs[Keys.MANGA_PRELOAD_COUNT] ?: 3).coerceIn(1, 6),
                diskCacheLimitMb = (prefs[Keys.MANGA_CACHE_LIMIT_MB] ?: 150).coerceIn(50, 1024),
            ),
            novel = NovelPreferences(
                readingLayout =
                prefs[Keys.NOVEL_LAYOUT]?.let { runCatching { NovelReadingLayout.valueOf(it) }.getOrNull() }
                    ?: NovelReadingLayout.CONTINUOUS_SCROLL,
                fontSizeSp = novelFontSize,
                lineHeightMultiplier = novelLineHeight,
                horizontalMarginDp = novelMargin,
                paragraphSpacingDp = (prefs[Keys.NOVEL_PARAGRAPH_SPACING_DP] ?: 16).coerceIn(4, 36),
                firstLineIndentDp = (prefs[Keys.NOVEL_INDENT_DP] ?: 0).coerceIn(0, 32),
                fontFamily = novelFontFamily,
                justifyText = novelJustify,
                surfaceTheme = novelSurface,
                customBgArgb = prefs[Keys.NOVEL_CUSTOM_BG_ARGB] ?: 0xFFFAF6EEL,
                customTextArgb = prefs[Keys.NOVEL_CUSTOM_TEXT_ARGB] ?: 0xFF1D1B18L,
                autoScrollEnabled = prefs[Keys.NOVEL_AUTO_SCROLL_ENABLED] ?: false,
                autoScrollSpeedWpm = (prefs[Keys.NOVEL_AUTO_SCROLL_WPM] ?: 240).coerceIn(80, 600),
                tapToTurnPages = prefs[Keys.NOVEL_TAP_TO_TURN] ?: true,
                keepScreenAwake = prefs[Keys.NOVEL_KEEP_AWAKE] ?: true,
                showReadingStats = prefs[Keys.NOVEL_SHOW_STATS] ?: true,
            ),
            anime = AnimePreferences(
                autoPlayNextEpisode = prefs[Keys.ANIME_AUTO_PLAY_NEXT] ?: true,
                skipIntroSeconds = (prefs[Keys.ANIME_SKIP_INTRO_SEC] ?: 85).coerceIn(10, 180),
                keepScreenAwake = prefs[Keys.ANIME_KEEP_AWAKE] ?: true,
                gesturesEnabled = prefs[Keys.ANIME_GESTURES_ENABLED] ?: true,
                gestureSensitivity = (prefs[Keys.ANIME_GESTURE_SENSITIVITY] ?: 1.0f).coerceIn(0.4f, 2.0f),
                doubleTapSeekSeconds = (prefs[Keys.ANIME_DOUBLE_TAP_SEEK_SEC] ?: 10).coerceIn(5, 30),
                preferredAudioLang = prefs[Keys.ANIME_AUDIO_LANG] ?: "ja",
                subtitleFontSizeSp = (prefs[Keys.ANIME_SUB_SIZE_SP] ?: 17f).coerceIn(12f, 30f),
                subtitleTextArgb = prefs[Keys.ANIME_SUB_TEXT_ARGB] ?: 0xFFFFFFFFL,
                subtitleBgOpacity = (prefs[Keys.ANIME_SUB_BG_OPACITY] ?: 0.72f).coerceIn(0f, 0.95f),
                subtitleBottomPaddingDp = (prefs[Keys.ANIME_SUB_BOTTOM_DP] ?: 48).coerceIn(12, 120),
                subtitleCharset = prefs[Keys.ANIME_SUB_CHARSET] ?: "UTF-8",
                pipEnabled = prefs[Keys.ANIME_PIP_ENABLED] ?: true,
            ),
            downloads = DownloadPreferences(
                maxConcurrentDownloads = (prefs[Keys.DL_MAX_CONCURRENT] ?: 2).coerceIn(1, 4),
                wifiOnly = prefs[Keys.DL_WIFI_ONLY] ?: false,
                skipDuplicates = prefs[Keys.DL_SKIP_DUPLICATES] ?: true,
            ),
            storage = StoragePreferences(
                activeBackend =
                prefs[Keys.STORAGE_BACKEND]?.let { runCatching { StorageBackend.valueOf(it) }.getOrNull() }
                    ?: StorageBackend.INTERNAL,
                safTreeUri = prefs[Keys.STORAGE_SD_TREE_URI] ?: "",
                safDisplayName = prefs[Keys.STORAGE_SAF_DISPLAY_NAME] ?: "",
                cacheCapMb = (prefs[Keys.STORAGE_CACHE_CAP_MB] ?: 250).coerceIn(50, 2048),
                largeDownloadWarningMb = (prefs[Keys.STORAGE_LARGE_WARN_MB] ?: 150).coerceIn(25, 2000),
                cloudLibraryOriginUrl = prefs[Keys.CLOUD_ORIGIN_URL] ?: "",
            ),
        )
    }

    val mangaPreferences: Flow<MangaPreferences> = readerPreferences.map { it.manga }
    val novelPreferences: Flow<NovelPreferences> = readerPreferences.map { it.novel }
    val animePreferences: Flow<AnimePreferences> = readerPreferences.map { it.anime }
    val downloadPreferences: Flow<DownloadPreferences> = readerPreferences.map { it.downloads }
    val storagePreferences: Flow<StoragePreferences> = readerPreferences.map { it.storage }

    val aiTargetLanguage: Flow<String> = context.akariDataStore.data.map { prefs ->
        prefs[Keys.AI_TARGET_LANG] ?: "bn"
    }

    val aiTranslationStyle: Flow<TranslationStyle> = context.akariDataStore.data.map { prefs ->
        prefs[Keys.AI_STYLE]?.let { runCatching { TranslationStyle.valueOf(it) }.getOrNull() }
            ?: TranslationStyle.NATURAL
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.akariDataStore.edit {
            it[Keys.THEME_MODE] = mode.name
            it.remove(Keys.CUSTOM_PALETTE_JSON)
        }
    }

    suspend fun setThemeColors(accentArgb: Long, secondaryArgb: Long) {
        context.akariDataStore.edit {
            it[Keys.ACCENT_ARGB] = accentArgb
            it[Keys.SECONDARY_ARGB] = secondaryArgb
            val currentJson = it[Keys.CUSTOM_PALETTE_JSON]
            if (!currentJson.isNullOrBlank()) {
                val parsed = runCatching {
                    themeJson.decodeFromString<com.akari.reader.core.model.AkariColorPalette>(currentJson)
                }.getOrNull()
                if (parsed != null) {
                    val updated = parsed.copy(
                        primaryAccentArgb = accentArgb,
                        secondaryAccentArgb = secondaryArgb,
                        buttonBackgroundArgb = accentArgb,
                    )
                    it[Keys.CUSTOM_PALETTE_JSON] = themeJson.encodeToString(
                        com.akari.reader.core.model.AkariColorPalette.serializer(),
                        updated,
                    )
                }
            }
        }
    }

    suspend fun setThemePreset(
        presetId: String,
        mode: ThemeMode,
        palette: com.akari.reader.core.model.AkariColorPalette,
    ) {
        context.akariDataStore.edit {
            it[Keys.PRESET_ID] = presetId
            it[Keys.THEME_MODE] = mode.name
            it[Keys.ACCENT_ARGB] = palette.primaryAccentArgb
            it[Keys.SECONDARY_ARGB] = palette.secondaryAccentArgb
            it[Keys.CUSTOM_PALETTE_JSON] = themeJson.encodeToString(
                com.akari.reader.core.model.AkariColorPalette.serializer(),
                palette,
            )
        }
    }

    suspend fun setCustomColorPalette(palette: com.akari.reader.core.model.AkariColorPalette) {
        context.akariDataStore.edit {
            it[Keys.PRESET_ID] = "custom"
            it[Keys.ACCENT_ARGB] = palette.primaryAccentArgb
            it[Keys.SECONDARY_ARGB] = palette.secondaryAccentArgb
            it[Keys.CUSTOM_PALETTE_JSON] = themeJson.encodeToString(
                com.akari.reader.core.model.AkariColorPalette.serializer(),
                palette,
            )
        }
    }

    suspend fun resetThemeToBlackEbook() {
        context.akariDataStore.edit {
            it[Keys.THEME_MODE] = ThemeMode.AMOLED.name
            it[Keys.PRESET_ID] = "black_ebook"
            it[Keys.ACCENT_ARGB] = 0xFFD94436L
            it[Keys.SECONDARY_ARGB] = 0xFF4C73F0L
            it.remove(Keys.CUSTOM_PALETTE_JSON)
        }
    }

    suspend fun setLanguageCode(code: String) {
        context.akariDataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun setFloatingAiOrbEnabled(enabled: Boolean) {
        context.akariDataStore.edit { it[Keys.FLOATING_AI_ORB] = enabled }
    }

    suspend fun setMangaReaderMode(mode: ReaderMode) {
        context.akariDataStore.edit { it[Keys.MANGA_READER_MODE] = mode.name }
    }

    suspend fun updateMangaPreferences(transform: (MangaPreferences) -> MangaPreferences) {
        val current = readerPreferences.first().manga
        val next = transform(current)
        context.akariDataStore.edit {
            it[Keys.MANGA_READER_MODE] = next.readerMode.name
            it[Keys.MANGA_SCALE_MODE] = next.scaleMode.name
            it[Keys.MANGA_CUSTOM_SCALE] = next.customScaleFactor.coerceIn(0.6f, 2.5f)
            it[Keys.MANGA_ORIENTATION] = next.orientation.name
            it[Keys.MANGA_TAP_ZONE] = next.tapZonePreset.name
            it[Keys.MANGA_TRANSITION_ANIM] = next.pageTransitionAnimated
            it[Keys.MANGA_BORDER_CROP] = next.borderCropEnabled
            it[Keys.MANGA_ROTATION_DEG] = ((next.rotationDegrees % 360) + 360) % 360
            it[Keys.MANGA_KEEP_AWAKE] = next.keepScreenAwake
            it[Keys.MANGA_PRELOAD_COUNT] = next.preloadPagesCount.coerceIn(1, 6)
            it[Keys.MANGA_CACHE_LIMIT_MB] = next.diskCacheLimitMb.coerceIn(50, 1024)
        }
    }

    suspend fun setNovelTypography(fontSizeSp: Float, lineHeight: Float) {
        context.akariDataStore.edit {
            it[Keys.NOVEL_FONT_SIZE] = fontSizeSp.coerceIn(13f, 28f)
            it[Keys.NOVEL_LINE_HEIGHT] = lineHeight.coerceIn(1.2f, 2.2f)
        }
    }

    suspend fun setNovelLayoutAndFont(marginDp: Int, fontFamily: NovelFontFamily, justify: Boolean) {
        context.akariDataStore.edit {
            it[Keys.NOVEL_MARGIN_DP] = marginDp.coerceIn(10, 44)
            it[Keys.NOVEL_FONT_FAMILY] = fontFamily.name
            it[Keys.NOVEL_JUSTIFY] = justify
        }
    }

    suspend fun setNovelSurfaceTheme(surface: NovelSurfaceTheme) {
        context.akariDataStore.edit { it[Keys.NOVEL_SURFACE] = surface.name }
    }

    suspend fun updateNovelPreferences(transform: (NovelPreferences) -> NovelPreferences) {
        val current = readerPreferences.first().novel
        val next = transform(current)
        context.akariDataStore.edit {
            it[Keys.NOVEL_LAYOUT] = next.readingLayout.name
            it[Keys.NOVEL_FONT_SIZE] = next.fontSizeSp.coerceIn(13f, 28f)
            it[Keys.NOVEL_LINE_HEIGHT] = next.lineHeightMultiplier.coerceIn(1.2f, 2.2f)
            it[Keys.NOVEL_MARGIN_DP] = next.horizontalMarginDp.coerceIn(10, 44)
            it[Keys.NOVEL_PARAGRAPH_SPACING_DP] = next.paragraphSpacingDp.coerceIn(4, 36)
            it[Keys.NOVEL_INDENT_DP] = next.firstLineIndentDp.coerceIn(0, 32)
            it[Keys.NOVEL_FONT_FAMILY] = next.fontFamily.name
            it[Keys.NOVEL_JUSTIFY] = next.justifyText
            it[Keys.NOVEL_SURFACE] = next.surfaceTheme.name
            it[Keys.NOVEL_CUSTOM_BG_ARGB] = next.customBgArgb
            it[Keys.NOVEL_CUSTOM_TEXT_ARGB] = next.customTextArgb
            it[Keys.NOVEL_AUTO_SCROLL_ENABLED] = next.autoScrollEnabled
            it[Keys.NOVEL_AUTO_SCROLL_WPM] = next.autoScrollSpeedWpm.coerceIn(80, 600)
            it[Keys.NOVEL_TAP_TO_TURN] = next.tapToTurnPages
            it[Keys.NOVEL_KEEP_AWAKE] = next.keepScreenAwake
            it[Keys.NOVEL_SHOW_STATS] = next.showReadingStats
        }
    }

    suspend fun resetNovelPreferences() {
        updateNovelPreferences { NovelPreferences() }
    }

    suspend fun updateAnimePreferences(transform: (AnimePreferences) -> AnimePreferences) {
        val current = readerPreferences.first().anime
        val next = transform(current)
        context.akariDataStore.edit {
            it[Keys.ANIME_AUTO_PLAY_NEXT] = next.autoPlayNextEpisode
            it[Keys.ANIME_SKIP_INTRO_SEC] = next.skipIntroSeconds.coerceIn(10, 180)
            it[Keys.ANIME_KEEP_AWAKE] = next.keepScreenAwake
            it[Keys.ANIME_GESTURES_ENABLED] = next.gesturesEnabled
            it[Keys.ANIME_GESTURE_SENSITIVITY] = next.gestureSensitivity.coerceIn(0.4f, 2.0f)
            it[Keys.ANIME_DOUBLE_TAP_SEEK_SEC] = next.doubleTapSeekSeconds.coerceIn(5, 30)
            it[Keys.ANIME_AUDIO_LANG] = next.preferredAudioLang
            it[Keys.ANIME_SUB_SIZE_SP] = next.subtitleFontSizeSp.coerceIn(12f, 30f)
            it[Keys.ANIME_SUB_TEXT_ARGB] = next.subtitleTextArgb
            it[Keys.ANIME_SUB_BG_OPACITY] = next.subtitleBgOpacity.coerceIn(0f, 0.95f)
            it[Keys.ANIME_SUB_BOTTOM_DP] = next.subtitleBottomPaddingDp.coerceIn(12, 120)
            it[Keys.ANIME_SUB_CHARSET] = next.subtitleCharset
            it[Keys.ANIME_PIP_ENABLED] = next.pipEnabled
        }
    }

    suspend fun updateDownloadPreferences(transform: (DownloadPreferences) -> DownloadPreferences) {
        val current = readerPreferences.first().downloads
        val next = transform(current)
        context.akariDataStore.edit {
            it[Keys.DL_MAX_CONCURRENT] = next.maxConcurrentDownloads.coerceIn(1, 4)
            it[Keys.DL_WIFI_ONLY] = next.wifiOnly
            it[Keys.DL_SKIP_DUPLICATES] = next.skipDuplicates
        }
    }

    suspend fun updateStoragePreferences(transform: (StoragePreferences) -> StoragePreferences) {
        val current = readerPreferences.first().storage
        val next = transform(current)
        context.akariDataStore.edit {
            it[Keys.STORAGE_BACKEND] = next.activeBackend.name
            it[Keys.STORAGE_SD_TREE_URI] = next.safTreeUri
            it[Keys.STORAGE_SAF_DISPLAY_NAME] = next.safDisplayName
            it[Keys.STORAGE_CACHE_CAP_MB] = next.cacheCapMb.coerceIn(50, 2048)
            it[Keys.STORAGE_LARGE_WARN_MB] = next.largeDownloadWarningMb.coerceIn(25, 2000)
            it[Keys.CLOUD_ORIGIN_URL] = next.cloudLibraryOriginUrl.trim()
        }
    }

    suspend fun setCloudLibrarySettings(baseUrl: String, authHeader: String = "") {
        updateStoragePreferences { it.copy(cloudLibraryOriginUrl = baseUrl.trim()) }
    }

    suspend fun setAiTranslationSettings(targetLang: String, style: TranslationStyle) {
        context.akariDataStore.edit {
            it[Keys.AI_TARGET_LANG] = targetLang
            it[Keys.AI_STYLE] = style.name
        }
    }

    suspend fun exportSnapshot(): PreferencesBackupSnapshot {
        val prefs = context.akariDataStore.data.first()
        val rp = readerPreferences.first()
        return PreferencesBackupSnapshot(
            themeMode = prefs[Keys.THEME_MODE] ?: ThemeMode.AMOLED.name,
            themePresetId = prefs[Keys.PRESET_ID] ?: "black_ebook",
            accentColorArgb = prefs[Keys.ACCENT_ARGB] ?: 0xFFD94436L,
            secondaryColorArgb = prefs[Keys.SECONDARY_ARGB] ?: 0xFF4C73F0L,
            customPaletteJson = prefs[Keys.CUSTOM_PALETTE_JSON] ?: "",
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
            floatingAiOrb = prefs[Keys.FLOATING_AI_ORB] ?: true,
            mangaReaderMode = rp.mangaReaderMode.name,
            novelFontSizeSp = rp.novel.fontSizeSp,
            novelLineHeight = rp.novel.lineHeightMultiplier,
            novelHorizontalMarginDp = rp.novel.horizontalMarginDp,
            novelFontFamily = rp.novel.fontFamily.name,
            novelJustifyText = rp.novel.justifyText,
            novelSurfaceTheme = rp.novel.surfaceTheme.name,
            aiTargetLanguage = prefs[Keys.AI_TARGET_LANG] ?: "bn",
            aiTranslationStyle = prefs[Keys.AI_STYLE] ?: TranslationStyle.NATURAL.name,
            novelLayout = rp.novel.readingLayout.name,
            novelParagraphSpacingDp = rp.novel.paragraphSpacingDp,
            novelFirstLineIndentDp = rp.novel.firstLineIndentDp,
            novelCustomBgArgb = rp.novel.customBgArgb,
            novelCustomTextArgb = rp.novel.customTextArgb,
            novelAutoScrollSpeedWpm = rp.novel.autoScrollSpeedWpm,
            novelTapToTurn = rp.novel.tapToTurnPages,
            novelKeepAwake = rp.novel.keepScreenAwake,
            mangaScaleMode = rp.manga.scaleMode.name,
            mangaCustomScale = rp.manga.customScaleFactor,
            mangaOrientation = rp.manga.orientation.name,
            mangaBorderCrop = rp.manga.borderCropEnabled,
            mangaKeepAwake = rp.manga.keepScreenAwake,
            animeAutoPlayNext = rp.anime.autoPlayNextEpisode,
            animeSkipIntroSec = rp.anime.skipIntroSeconds,
            animeGesturesEnabled = rp.anime.gesturesEnabled,
            animeSubSizeSp = rp.anime.subtitleFontSizeSp,
            dlMaxConcurrent = rp.downloads.maxConcurrentDownloads,
            dlWifiOnly = rp.downloads.wifiOnly,
            cloudOriginUrl = rp.storage.cloudLibraryOriginUrl,
        )
    }

    suspend fun restoreSnapshot(snapshot: PreferencesBackupSnapshot) {
        context.akariDataStore.edit {
            it[Keys.THEME_MODE] = snapshot.themeMode
            it[Keys.PRESET_ID] = snapshot.themePresetId
            it[Keys.ACCENT_ARGB] = snapshot.accentColorArgb
            it[Keys.SECONDARY_ARGB] = snapshot.secondaryColorArgb
            if (snapshot.customPaletteJson.isNotBlank()) {
                it[Keys.CUSTOM_PALETTE_JSON] = snapshot.customPaletteJson
            } else {
                it.remove(Keys.CUSTOM_PALETTE_JSON)
            }
            it[Keys.LANGUAGE_CODE] = snapshot.languageCode
            it[Keys.FLOATING_AI_ORB] = snapshot.floatingAiOrb
            it[Keys.MANGA_READER_MODE] = snapshot.mangaReaderMode
            it[Keys.NOVEL_FONT_SIZE] = snapshot.novelFontSizeSp.coerceIn(13f, 28f)
            it[Keys.NOVEL_LINE_HEIGHT] = snapshot.novelLineHeight.coerceIn(1.2f, 2.2f)
            it[Keys.NOVEL_MARGIN_DP] = snapshot.novelHorizontalMarginDp.coerceIn(10, 44)
            it[Keys.NOVEL_FONT_FAMILY] = snapshot.novelFontFamily
            it[Keys.NOVEL_JUSTIFY] = snapshot.novelJustifyText
            it[Keys.NOVEL_SURFACE] = snapshot.novelSurfaceTheme
            it[Keys.AI_TARGET_LANG] = snapshot.aiTargetLanguage
            it[Keys.AI_STYLE] = snapshot.aiTranslationStyle
            it[Keys.NOVEL_LAYOUT] = snapshot.novelLayout
            it[Keys.NOVEL_PARAGRAPH_SPACING_DP] = snapshot.novelParagraphSpacingDp.coerceIn(4, 36)
            it[Keys.NOVEL_INDENT_DP] = snapshot.novelFirstLineIndentDp.coerceIn(0, 32)
            it[Keys.NOVEL_CUSTOM_BG_ARGB] = snapshot.novelCustomBgArgb
            it[Keys.NOVEL_CUSTOM_TEXT_ARGB] = snapshot.novelCustomTextArgb
            it[Keys.NOVEL_AUTO_SCROLL_WPM] = snapshot.novelAutoScrollSpeedWpm.coerceIn(80, 600)
            it[Keys.NOVEL_TAP_TO_TURN] = snapshot.novelTapToTurn
            it[Keys.NOVEL_KEEP_AWAKE] = snapshot.novelKeepAwake
            it[Keys.MANGA_SCALE_MODE] = snapshot.mangaScaleMode
            it[Keys.MANGA_CUSTOM_SCALE] = snapshot.mangaCustomScale.coerceIn(0.6f, 2.5f)
            it[Keys.MANGA_ORIENTATION] = snapshot.mangaOrientation
            it[Keys.MANGA_BORDER_CROP] = snapshot.mangaBorderCrop
            it[Keys.MANGA_KEEP_AWAKE] = snapshot.mangaKeepAwake
            it[Keys.ANIME_AUTO_PLAY_NEXT] = snapshot.animeAutoPlayNext
            it[Keys.ANIME_SKIP_INTRO_SEC] = snapshot.animeSkipIntroSec.coerceIn(10, 180)
            it[Keys.ANIME_GESTURES_ENABLED] = snapshot.animeGesturesEnabled
            it[Keys.ANIME_SUB_SIZE_SP] = snapshot.animeSubSizeSp.coerceIn(12f, 30f)
            it[Keys.DL_MAX_CONCURRENT] = snapshot.dlMaxConcurrent.coerceIn(1, 4)
            it[Keys.DL_WIFI_ONLY] = snapshot.dlWifiOnly
            it[Keys.CLOUD_ORIGIN_URL] = snapshot.cloudOriginUrl
        }
    }
}

@kotlinx.serialization.Serializable
data class PreferencesBackupSnapshot(
    val themeMode: String = ThemeMode.AMOLED.name,
    val themePresetId: String = "black_ebook",
    val accentColorArgb: Long = 0xFFD94436L,
    val secondaryColorArgb: Long = 0xFF4C73F0L,
    val cardCornerDp: Int = 2,
    val customPaletteJson: String = "",
    val languageCode: String = "en",
    val floatingAiOrb: Boolean = true,
    val mangaReaderMode: String = ReaderMode.VERTICAL_WEBTOON.name,
    val novelFontSizeSp: Float = 18f,
    val novelLineHeight: Float = 1.6f,
    val novelHorizontalMarginDp: Int = 20,
    val novelFontFamily: String = NovelFontFamily.SERIF.name,
    val novelJustifyText: Boolean = false,
    val novelSurfaceTheme: String = NovelSurfaceTheme.FOLLOW_APP.name,
    val aiTargetLanguage: String = "bn",
    val aiTranslationStyle: String = TranslationStyle.NATURAL.name,
    val novelLayout: String = NovelReadingLayout.CONTINUOUS_SCROLL.name,
    val novelParagraphSpacingDp: Int = 16,
    val novelFirstLineIndentDp: Int = 0,
    val novelCustomBgArgb: Long = 0xFFFAF6EEL,
    val novelCustomTextArgb: Long = 0xFF1D1B18L,
    val novelAutoScrollSpeedWpm: Int = 240,
    val novelTapToTurn: Boolean = true,
    val novelKeepAwake: Boolean = true,
    val mangaScaleMode: String = MangaScaleMode.FIT_WIDTH.name,
    val mangaCustomScale: Float = 1.0f,
    val mangaOrientation: String = ReaderOrientation.SYSTEM.name,
    val mangaBorderCrop: Boolean = false,
    val mangaKeepAwake: Boolean = true,
    val animeAutoPlayNext: Boolean = true,
    val animeSkipIntroSec: Int = 85,
    val animeGesturesEnabled: Boolean = true,
    val animeSubSizeSp: Float = 17f,
    val dlMaxConcurrent: Int = 2,
    val dlWifiOnly: Boolean = false,
    val cloudOriginUrl: String = "",
)
