package com.akari.reader.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class MediaType {
    MANGA,
    NOVEL,
    ANIME,
}

@Serializable
enum class ReadingStatus(val label: String) {
    UNSET("Unassigned"),
    READING("Reading"),
    WATCHING("Watching"),
    COMPLETED("Completed"),
    PLANNED("Plan to Read/Watch"),
    ON_HOLD("On Hold"),
    DROPPED("Dropped"),
}

@Serializable
enum class LibrarySort(val label: String) {
    LAST_READ("Last Read"),
    ALPHABETICAL("Title A–Z"),
    UNREAD_COUNT("Unread Count"),
    DATE_ADDED("Recently Added"),
}

@Serializable
enum class ReaderMode {
    VERTICAL_WEBTOON,
    CONTINUOUS_VERTICAL,
    LEFT_TO_RIGHT,
    RIGHT_TO_LEFT,
    DOUBLE_PAGE,
    AUTO_SPREAD,
}

@Serializable
enum class MangaScaleMode(val label: String) {
    FIT_WIDTH("Fit Width"),
    FIT_HEIGHT("Fit Height"),
    FIT_SCREEN("Fit Screen"),
    ORIGINAL("Original Size"),
    CUSTOM("Custom Scale"),
}

@Serializable
enum class ReaderOrientation(val label: String) {
    SYSTEM("System"),
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape"),
}

@Serializable
enum class MangaTapZonePreset(val label: String) {
    EDGES_NEXT_PREV("Edges Next/Prev"),
    KINDLE_TAP("Wide Next + Narrow Prev"),
    CENTER_ONLY("Center Menu Only"),
}

@Serializable
enum class NovelReadingLayout(val label: String) {
    CONTINUOUS_SCROLL("Continuous Scroll"),
    PAGED_HORIZONTAL("Paged Horizontal"),
    DOUBLE_PAGE("Double Page"),
}

@Serializable
enum class NovelSurfaceTheme {
    FOLLOW_APP,
    PAPER_LIGHT,
    WARM_SEPIA,
    DARK_INK,
    AMOLED_BLACK,
    CUSTOM,
}

@Serializable
enum class NovelFontFamily {
    SERIF,
    SANS,
    BENGALI,
    MONO,
}

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED,
}

@Serializable
enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED,
}

@Serializable
enum class StorageBackend(val label: String) {
    INTERNAL("Internal App Storage"),
    EXTERNAL_SAF("SD Card / External Folder (SAF)"),
}

@Serializable
data class StreamCandidate(
    val url: String,
    val label: String,
    val quality: String = "Auto",
    val headersJson: String = "{}",
    val isHls: Boolean = false,
)

@Serializable
data class AkariColorPalette(
    val appBackgroundArgb: Long,
    val mainSurfaceArgb: Long,
    val secondarySurfaceArgb: Long,
    val navigationBackgroundArgb: Long,
    val topBarBackgroundArgb: Long,
    val cardBackgroundArgb: Long,
    val primaryAccentArgb: Long,
    val secondaryAccentArgb: Long,
    val buttonBackgroundArgb: Long,
    val textColorArgb: Long,
    val iconColorArgb: Long,
    val borderColorArgb: Long,
    val highlightColorArgb: Long,
    val selectionColorArgb: Long,
)

@Serializable
data class ThemeCustomization(
    val themeMode: ThemeMode = ThemeMode.AMOLED,
    val presetId: String = "black_ebook",
    val accentColorArgb: Long = 0xFFD94436L,
    val secondaryColorArgb: Long = 0xFF4C73F0L,
    val customPalette: AkariColorPalette? = null,
)

data class MangaPreferences(
    val readerMode: ReaderMode = ReaderMode.VERTICAL_WEBTOON,
    val scaleMode: MangaScaleMode = MangaScaleMode.FIT_WIDTH,
    val customScaleFactor: Float = 1.0f,
    val orientation: ReaderOrientation = ReaderOrientation.SYSTEM,
    val tapZonePreset: MangaTapZonePreset = MangaTapZonePreset.EDGES_NEXT_PREV,
    val pageTransitionAnimated: Boolean = true,
    val borderCropEnabled: Boolean = false,
    val rotationDegrees: Int = 0,
    val keepScreenAwake: Boolean = true,
    val preloadPagesCount: Int = 3,
    val diskCacheLimitMb: Int = 150,
)

data class NovelPreferences(
    val readingLayout: NovelReadingLayout = NovelReadingLayout.CONTINUOUS_SCROLL,
    val fontSizeSp: Float = 18f,
    val lineHeightMultiplier: Float = 1.6f,
    val horizontalMarginDp: Int = 20,
    val paragraphSpacingDp: Int = 16,
    val firstLineIndentDp: Int = 0,
    val fontFamily: NovelFontFamily = NovelFontFamily.SERIF,
    val justifyText: Boolean = false,
    val surfaceTheme: NovelSurfaceTheme = NovelSurfaceTheme.FOLLOW_APP,
    val customBgArgb: Long = 0xFFFAF6EEL,
    val customTextArgb: Long = 0xFF1D1B18L,
    val autoScrollEnabled: Boolean = false,
    val autoScrollSpeedWpm: Int = 240,
    val tapToTurnPages: Boolean = true,
    val keepScreenAwake: Boolean = true,
    val showReadingStats: Boolean = true,
)

data class AnimePreferences(
    val autoPlayNextEpisode: Boolean = true,
    val skipIntroSeconds: Int = 85,
    val keepScreenAwake: Boolean = true,
    val gesturesEnabled: Boolean = true,
    val gestureSensitivity: Float = 1.0f,
    val doubleTapSeekSeconds: Int = 10,
    val preferredAudioLang: String = "ja",
    val subtitleFontSizeSp: Float = 17f,
    val subtitleTextArgb: Long = 0xFFFFFFFFL,
    val subtitleBgOpacity: Float = 0.72f,
    val subtitleBottomPaddingDp: Int = 48,
    val subtitleCharset: String = "UTF-8",
    val pipEnabled: Boolean = true,
)

data class DownloadPreferences(
    val maxConcurrentDownloads: Int = 2,
    val wifiOnly: Boolean = false,
    val skipDuplicates: Boolean = true,
)

data class StoragePreferences(
    val activeBackend: StorageBackend = StorageBackend.INTERNAL,
    val safTreeUri: String = "",
    val safDisplayName: String = "",
    val cacheCapMb: Int = 250,
    val largeDownloadWarningMb: Int = 150,
    val cloudLibraryOriginUrl: String = "",
)

data class ReaderPreferences(
    val mangaReaderMode: ReaderMode = ReaderMode.VERTICAL_WEBTOON,
    val novelFontSizeSp: Float = 18f,
    val novelLineHeightMultiplier: Float = 1.6f,
    val novelHorizontalMarginDp: Int = 20,
    val novelFontFamily: NovelFontFamily = NovelFontFamily.SERIF,
    val novelJustifyText: Boolean = false,
    val novelSurfaceTheme: NovelSurfaceTheme = NovelSurfaceTheme.FOLLOW_APP,
    val manga: MangaPreferences = MangaPreferences(),
    val novel: NovelPreferences = NovelPreferences(),
    val anime: AnimePreferences = AnimePreferences(),
    val downloads: DownloadPreferences = DownloadPreferences(),
    val storage: StoragePreferences = StoragePreferences(),
)
