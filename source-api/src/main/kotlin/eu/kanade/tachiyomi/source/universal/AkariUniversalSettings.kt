package eu.kanade.tachiyomi.source.universal

import kotlinx.serialization.Serializable

@Serializable
enum class MangaReadingMode { PAGED, CONTINUOUS_VERTICAL, CONTINUOUS_HORIZONTAL, WEBTOON }

@Serializable
enum class ReadingDirection { LEFT_TO_RIGHT, RIGHT_TO_LEFT, VERTICAL }

@Serializable
enum class PageScaleMode { FIT_SCREEN, FIT_WIDTH, FIT_HEIGHT, ORIGINAL_SIZE, SMART_FIT }

@Serializable
enum class PageTransition { NONE, SLIDE, FADE, CURL }

@Serializable
enum class NovelScrollMode { CONTINUOUS, PAGED }

@Serializable
enum class VideoResizeMode { FIT, FILL, ZOOM, ORIGINAL }

@Serializable
enum class VideoDecoderPreference { AUTO, HARDWARE, SOFTWARE }

@Serializable
data class MangaReaderSettings(
    val readingMode: MangaReadingMode = MangaReadingMode.PAGED,
    val direction: ReadingDirection = ReadingDirection.RIGHT_TO_LEFT,
    val scaleMode: PageScaleMode = PageScaleMode.FIT_SCREEN,
    val pageTransition: PageTransition = PageTransition.SLIDE,
    val cropBorders: Boolean = false,
    val dualPage: Boolean = false,
    val rotateToLandscape: Boolean = false,
    val keepScreenOn: Boolean = true,
    val volumeKeysNavigation: Boolean = false,
    val rememberLastPage: Boolean = true,
    val preloadPages: Int = 2,
)

@Serializable
data class NovelReaderSettings(
    val scrollMode: NovelScrollMode = NovelScrollMode.CONTINUOUS,
    val fontFamily: String = "default",
    val fontSizeSp: Int = 18,
    val lineSpacingPercent: Int = 140,
    val paragraphSpacingDp: Int = 8,
    val horizontalMarginDp: Int = 20,
    val verticalMarginDp: Int = 12,
    val textAlignmentJustified: Boolean = false,
    val keepScreenOn: Boolean = true,
    val useVolumeKeysForPaging: Boolean = false,
)

@Serializable
data class VideoPlayerSettings(
    val resizeMode: VideoResizeMode = VideoResizeMode.FIT,
    val decoder: VideoDecoderPreference = VideoDecoderPreference.AUTO,
    val defaultPlaybackSpeed: Float = 1f,
    val rememberPlaybackPosition: Boolean = true,
    val autoPlayNextEpisode: Boolean = false,
    val skipOpeningSeconds: Int = 0,
    val skipEndingSeconds: Int = 0,
    val preferredSubtitleLanguage: String? = null,
    val subtitlesEnabled: Boolean = true,
    val keepScreenOn: Boolean = true,
)

@Serializable
data class UniversalExtensionSettings(
    val showIncompatibleExtensions: Boolean = true,
    val allowUnverifiedRepositories: Boolean = false,
    val requireExplicitRepositoryTrust: Boolean = true,
    val allowThirdPartyCodeExecution: Boolean = false,
    val safeContentFilterEnabled: Boolean = true,
    val showAdultContent: Boolean = false,
    val autoUpdateExtensions: Boolean = false,
    val checkRepositoryUpdatesOnLaunch: Boolean = false,
)

@Serializable
data class AkariUniversalSettings(
    val manga: MangaReaderSettings = MangaReaderSettings(),
    val novel: NovelReaderSettings = NovelReaderSettings(),
    val video: VideoPlayerSettings = VideoPlayerSettings(),
    val extensions: UniversalExtensionSettings = UniversalExtensionSettings(),
)

/**
 * Central validation for persisted/imported settings. Values are clamped so a
 * malformed settings backup cannot request extreme preloading or typography.
 */
object AkariSettingsValidator {
    fun normalize(settings: AkariUniversalSettings): AkariUniversalSettings = settings.copy(
        manga = settings.manga.copy(
            preloadPages = settings.manga.preloadPages.coerceIn(0, 10),
        ),
        novel = settings.novel.copy(
            fontSizeSp = settings.novel.fontSizeSp.coerceIn(10, 48),
            lineSpacingPercent = settings.novel.lineSpacingPercent.coerceIn(80, 250),
            paragraphSpacingDp = settings.novel.paragraphSpacingDp.coerceIn(0, 48),
            horizontalMarginDp = settings.novel.horizontalMarginDp.coerceIn(0, 64),
            verticalMarginDp = settings.novel.verticalMarginDp.coerceIn(0, 64),
            fontFamily = settings.novel.fontFamily.take(80).ifBlank { "default" },
        ),
        video = settings.video.copy(
            defaultPlaybackSpeed = settings.video.defaultPlaybackSpeed.coerceIn(0.25f, 3f),
            skipOpeningSeconds = settings.video.skipOpeningSeconds.coerceIn(0, 600),
            skipEndingSeconds = settings.video.skipEndingSeconds.coerceIn(0, 600),
            preferredSubtitleLanguage = settings.video.preferredSubtitleLanguage
                ?.take(16)
                ?.ifBlank { null },
        ),
        extensions = settings.extensions.copy(
            // Never allow an imported settings file to silently enable unsafe modes.
            allowUnverifiedRepositories = false,
            requireExplicitRepositoryTrust = true,
            allowThirdPartyCodeExecution = false,
            safeContentFilterEnabled = true,
            showAdultContent = false,
        ),
    )
}
