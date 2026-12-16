package akari.core.media

import kotlinx.serialization.Serializable

@Serializable
enum class MangaReaderSettingsScope {
    GLOBAL,
    DEVICE,
    MANGA,
}

@Serializable
enum class MangaReaderCategory(
    val title: String,
    val shortLabel: String,
) {
    READING_MODES("Reading Modes", "Mode"),
    SCALING_SIZING("Scaling & Sizing", "Scale"),
    DOUBLE_PAGE("Double Page", "Spread"),
    CROPPING_MARGINS("Cropping & Margins", "Crop"),
    TAP_ZONES("Tap Zones & Controls", "Controls"),
    APPEARANCE("Appearance & Background", "Theme"),
    DISPLAY_SYSTEM("Display & System", "Screen"),
    CHAPTERS_LOADING("Chapters & Loading", "Chapters"),
    MEMORY_PERFORMANCE("Memory & Cache", "Memory"),
    EINK_ACCESSIBILITY("E-Ink & Accessibility", "Display+"),
}

@Serializable
enum class MangaReadingMode(val label: String) {
    RTL("RTL"),
    LTR("LTR"),
    VERTICAL_PAGED("Vertical"),
    WEBTOON("Webtoon"),
    CONTINUOUS_GAPPED("Gapped"),
    WATERFALL("Waterfall"),
}

fun MangaReadingMode.toLegacyDirection(): ReadingDirection = when (this) {
    MangaReadingMode.RTL -> ReadingDirection.RTL
    MangaReadingMode.LTR -> ReadingDirection.LTR
    MangaReadingMode.VERTICAL_PAGED,
    MangaReadingMode.WEBTOON,
    MangaReadingMode.CONTINUOUS_GAPPED,
    MangaReadingMode.WATERFALL,
    -> ReadingDirection.WEBTOON
}

fun ReadingDirection.toCanonicalReadingMode(): MangaReadingMode = when (this) {
    ReadingDirection.RTL -> MangaReadingMode.RTL
    ReadingDirection.LTR -> MangaReadingMode.LTR
    ReadingDirection.WEBTOON -> MangaReadingMode.WEBTOON
}

fun MangaReadingMode.isVerticalScrollMode(): Boolean =
    this == MangaReadingMode.WEBTOON ||
        this == MangaReadingMode.CONTINUOUS_GAPPED ||
        this == MangaReadingMode.WATERFALL

@Serializable
enum class MangaPageTransition(val label: String) {
    SLIDE("Slide"),
    NONE("Instant"),
    CURL_FADE("Fade"),
}

@Serializable
enum class MangaNavigationMethod(val label: String) {
    TAP_AND_SWIPE("Tap & Swipe"),
    SWIPE_ONLY("Swipe"),
    TAP_ONLY("Tap"),
}

@Serializable
enum class MangaZoomStartPosition(val label: String) {
    AUTO("Auto"),
    CENTER("Center"),
    LEFT("Left"),
    RIGHT("Right"),
}

@Serializable
enum class MangaScaleType(val label: String) {
    FIT_SCREEN("Fit Screen"),
    FIT_WIDTH("Fit Width"),
    FIT_HEIGHT("Fit Height"),
    ORIGINAL_SIZE("Original"),
    SMART_FIT("Smart Fit"),
    STRETCH("Stretch"),
}

@Serializable
enum class MangaWideSplitOrder(val label: String) {
    FOLLOW_DIRECTION("Follow Mode"),
    RTL_RIGHT_FIRST("Right First"),
    LTR_LEFT_FIRST("Left First"),
}

@Serializable
enum class MangaPageLayout(val label: String) {
    SINGLE_PAGE("Single"),
    DOUBLE_PAGE("Double"),
    AUTO_BY_WIDTH("Auto Split"),
}

@Serializable
enum class MangaCropMode(val label: String) {
    NONE("Off"),
    AUTO_LIGHT("Auto Light"),
    AUTO_AGGRESSIVE("Auto Tight"),
    MANUAL("Manual"),
}

@Serializable
enum class MangaTapZonePreset(val label: String) {
    DEFAULT("Default"),
    L_SHAPED("L-Shape"),
    KINDLE("Kindle"),
    EDGE("Edge"),
    RIGHT_AND_LEFT("Side Split"),
    DISABLED("Off"),
}

@Serializable
enum class MangaTapAction(val shortLabel: String) {
    NEXT_PAGE("Next"),
    PREV_PAGE("Prev"),
    TOGGLE_MENU("Menu"),
    ZOOM("Zoom"),
    OPEN_SETTINGS("Settings"),
    NONE("None"),
}

@Serializable
enum class MangaBackgroundPreset(val label: String) {
    BLACK("Black"),
    DARK_GRAY("Dark Gray"),
    WHITE("White"),
    WARM_SEPIA("Warm"),
    SYSTEM_DYNAMIC("System"),
}

@Serializable
enum class MangaOrientationLock(val label: String) {
    FREE("Auto"),
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape"),
    LOCKED_CURRENT("Lock"),
}

@Serializable
enum class MangaMemoryProfile(val label: String) {
    ADAPTIVE("Adaptive"),
    LOW("Low RAM"),
    BALANCED("Balanced"),
    HIGH_QUALITY("High Quality"),
}

@Serializable
enum class MangaEInkFlashMode(val label: String) {
    NONE("None"),
    FULL_BLACK_WHITE("Full Flash"),
    FAST_REGAL("Regal"),
}

@Serializable
data class MangaReaderSettings(
    // 1. Reading Modes & Navigation
    val readingMode: MangaReadingMode = MangaReadingMode.RTL,
    val pageTransitionAnimation: MangaPageTransition = MangaPageTransition.SLIDE,
    val swipeSensitivity: Float = 1.0f,
    val preloadCount: Int = 3,
    val doubleTapToZoom: Boolean = true,
    val doubleTapZoomScale: Float = 2.2f,
    val zoomSensitivity: Float = 1.0f,
    val maxZoomScale: Float = 5.0f,
    val zoomStartPosition: MangaZoomStartPosition = MangaZoomStartPosition.AUTO,
    val showZoomControlsOverlay: Boolean = false,
    val showZoomPercentageIndicator: Boolean = true,
    val volumeKeyNavigation: Boolean = false,
    val invertVolumeKeys: Boolean = false,
    val hardwareKeyboardAndWheelNav: Boolean = true,
    val navigationMethod: MangaNavigationMethod = MangaNavigationMethod.TAP_AND_SWIPE,
    val longTapDialogEnabled: Boolean = true,

    // 2. Scaling & Sizing
    val scaleType: MangaScaleType = MangaScaleType.FIT_SCREEN,
    val webtoonHorizontalPaddingDp: Int = 0,
    val webtoonVerticalGapDp: Int = 12,
    val splitWidePages: Boolean = false,
    val widePageSplitOrder: MangaWideSplitOrder = MangaWideSplitOrder.FOLLOW_DIRECTION,
    val sliceTallImages: Boolean = true,
    val tallImageSliceHeightPx: Int = 2400,

    // 3. Double Page & Tablet Layout
    val pageLayout: MangaPageLayout = MangaPageLayout.SINGLE_PAGE,
    val invertDoublePages: Boolean = false,
    val shiftDoublePageOffset: Boolean = false,
    val isolateChapterBoundaryPages: Boolean = true,

    // 4. Cropping & Margins (strictly non-destructive)
    val autoCropBorders: Boolean = false,
    val cropMode: MangaCropMode = MangaCropMode.NONE,
    val manualCropLeftPct: Float = 0f,
    val manualCropTopPct: Float = 0f,
    val manualCropRightPct: Float = 0f,
    val manualCropBottomPct: Float = 0f,
    val pageMarginDp: Int = 0,

    // 5. Tap Zones & Controls
    val tapZonePreset: MangaTapZonePreset = MangaTapZonePreset.DEFAULT,
    val customTapZones: List<MangaTapAction> = defaultGridForPreset(MangaTapZonePreset.DEFAULT),
    val invertTapZoneHorizontal: Boolean = false,
    val invertTapZoneVertical: Boolean = false,
    val showTapZoneOverlayHints: Boolean = false,

    // 6. Appearance & Background
    val backgroundPreset: MangaBackgroundPreset = MangaBackgroundPreset.BLACK,
    val nightDimmingEnabled: Boolean = false,
    val nightDimmingStrength: Float = 0.35f,
    val grayscaleFilter: Boolean = false,
    val invertPageColors: Boolean = false,
    val customBrightnessEnabled: Boolean = false,
    val customBrightnessLevel: Float = 0.7f,

    // 7. Display, Screen & System
    val fullscreenMode: Boolean = true,
    val drawInDisplayCutout: Boolean = true,
    val keepScreenOn: Boolean = true,
    val orientationLock: MangaOrientationLock = MangaOrientationLock.FREE,
    val showPageInfoBar: Boolean = true,
    val pageInfoBarTransparency: Float = 0.85f,
    val showClockInInfoBar: Boolean = true,
    val showBatteryInInfoBar: Boolean = true,

    // 8. Chapters, Preloading & Continuity
    val seamlessChapterTransition: Boolean = true,
    val chapterTransitionPrompt: Boolean = false,
    val skipReadChapters: Boolean = false,
    val skipFilteredChapters: Boolean = true,
    val skipDuplicateChapters: Boolean = true,
    val autoRetryFailedPages: Boolean = true,
    val maxPageRetryAttempts: Int = 2,

    // 9. Memory & Performance
    val memoryProfile: MangaMemoryProfile = MangaMemoryProfile.ADAPTIVE,
    val useRgb565WhenSafe: Boolean = true,
    val diskCacheSizeMb: Int = 256,
    val autoClearCacheOnLowMemory: Boolean = true,

    // 10. E-Ink & Accessibility
    val reducedAnimations: Boolean = false,
    val staticPageRender: Boolean = false,
    val highContrastDisplay: Boolean = false,
    val einkRefreshIntervalPages: Int = 5,
    val einkFlashMode: MangaEInkFlashMode = MangaEInkFlashMode.FAST_REGAL,

    // 11. Extended Wired Runtime Controls & 19-Drawer Catalog Overrides (Single Source of Truth)
    val readerProfileName: String = "Default",
    val showPageSlider: Boolean = true,
    val showChapterTitleInInfoBar: Boolean = true,
    val pageContrastBoost: Float = 1.0f,
    val colorTemperatureShift: Float = 0f,
    val blueLightFilterStrength: Float = 0f,
    val guidedViewEnabled: Boolean = false,
    val tapHoldDurationMs: Int = 450,
    val preloadPrevCount: Int = 1,
    val volumeButtonStepPages: Int = 1,
    val gestureLeftSwipeAction: String = "Next Page",
    val gestureRightSwipeAction: String = "Prev Page",
    val gestureTwoFingerTapAction: String = "Toggle Menu",
    val ocrScriptCode: String = "JAPANESE",
    val autoTranslateOcr: Boolean = true,
    val exportFormat: String = "PNG",
    val exportQuality: Int = 95,
    val customSettingValues: Map<String, String> = emptyMap(),
) {
    fun normalized(): MangaReaderSettings {
        val safeZones = if (customTapZones.size == 9) {
            customTapZones
        } else {
            defaultGridForPreset(tapZonePreset)
        }
        return copy(
            swipeSensitivity = swipeSensitivity.coerceIn(0.5f, 2.0f),
            preloadCount = preloadCount.coerceIn(0, 8),
            doubleTapZoomScale = doubleTapZoomScale.coerceIn(1.5f, 4.0f),
            zoomSensitivity = zoomSensitivity.coerceIn(0.5f, 2.0f),
            maxZoomScale = maxZoomScale.coerceIn(2.0f, 8.0f),
            webtoonHorizontalPaddingDp = webtoonHorizontalPaddingDp.coerceIn(0, 48),
            webtoonVerticalGapDp = webtoonVerticalGapDp.coerceIn(0, 48),
            tallImageSliceHeightPx = tallImageSliceHeightPx.coerceIn(1600, 4096),
            manualCropLeftPct = manualCropLeftPct.coerceIn(0f, 0.25f),
            manualCropTopPct = manualCropTopPct.coerceIn(0f, 0.25f),
            manualCropRightPct = manualCropRightPct.coerceIn(0f, 0.25f),
            manualCropBottomPct = manualCropBottomPct.coerceIn(0f, 0.25f),
            pageMarginDp = pageMarginDp.coerceIn(0, 32),
            customTapZones = safeZones,
            nightDimmingStrength = nightDimmingStrength.coerceIn(0f, 0.85f),
            customBrightnessLevel = customBrightnessLevel.coerceIn(0.05f, 1.0f),
            pageInfoBarTransparency = pageInfoBarTransparency.coerceIn(0.15f, 1.0f),
            maxPageRetryAttempts = maxPageRetryAttempts.coerceIn(0, 5),
            diskCacheSizeMb = diskCacheSizeMb.coerceIn(64, 1024),
            einkRefreshIntervalPages = einkRefreshIntervalPages.coerceIn(1, 20),
            pageContrastBoost = pageContrastBoost.coerceIn(0.8f, 1.6f),
            colorTemperatureShift = colorTemperatureShift.coerceIn(-1.0f, 1.0f),
            blueLightFilterStrength = blueLightFilterStrength.coerceIn(0f, 0.6f),
            tapHoldDurationMs = tapHoldDurationMs.coerceIn(250, 1000),
            preloadPrevCount = preloadPrevCount.coerceIn(0, 4),
            volumeButtonStepPages = volumeButtonStepPages.coerceIn(1, 3),
            exportQuality = exportQuality.coerceIn(70, 100),
        )
    }

    companion object {
        fun defaultGridForPreset(preset: MangaTapZonePreset): List<MangaTapAction> = when (preset) {
            MangaTapZonePreset.DEFAULT -> listOf(
                MangaTapAction.PREV_PAGE, MangaTapAction.TOGGLE_MENU, MangaTapAction.NEXT_PAGE,
                MangaTapAction.PREV_PAGE, MangaTapAction.TOGGLE_MENU, MangaTapAction.NEXT_PAGE,
                MangaTapAction.PREV_PAGE, MangaTapAction.TOGGLE_MENU, MangaTapAction.NEXT_PAGE,
            )
            MangaTapZonePreset.L_SHAPED -> listOf(
                MangaTapAction.PREV_PAGE, MangaTapAction.PREV_PAGE, MangaTapAction.PREV_PAGE,
                MangaTapAction.PREV_PAGE, MangaTapAction.TOGGLE_MENU, MangaTapAction.NEXT_PAGE,
                MangaTapAction.NEXT_PAGE, MangaTapAction.NEXT_PAGE, MangaTapAction.NEXT_PAGE,
            )
            MangaTapZonePreset.KINDLE -> listOf(
                MangaTapAction.TOGGLE_MENU, MangaTapAction.TOGGLE_MENU, MangaTapAction.TOGGLE_MENU,
                MangaTapAction.PREV_PAGE, MangaTapAction.NEXT_PAGE, MangaTapAction.NEXT_PAGE,
                MangaTapAction.PREV_PAGE, MangaTapAction.NEXT_PAGE, MangaTapAction.NEXT_PAGE,
            )
            MangaTapZonePreset.EDGE -> listOf(
                MangaTapAction.NEXT_PAGE, MangaTapAction.NEXT_PAGE, MangaTapAction.NEXT_PAGE,
                MangaTapAction.PREV_PAGE, MangaTapAction.TOGGLE_MENU, MangaTapAction.NEXT_PAGE,
                MangaTapAction.PREV_PAGE, MangaTapAction.PREV_PAGE, MangaTapAction.PREV_PAGE,
            )
            MangaTapZonePreset.RIGHT_AND_LEFT -> listOf(
                MangaTapAction.PREV_PAGE, MangaTapAction.TOGGLE_MENU, MangaTapAction.NEXT_PAGE,
                MangaTapAction.PREV_PAGE, MangaTapAction.TOGGLE_MENU, MangaTapAction.NEXT_PAGE,
                MangaTapAction.PREV_PAGE, MangaTapAction.TOGGLE_MENU, MangaTapAction.NEXT_PAGE,
            )
            MangaTapZonePreset.DISABLED -> List(9) { MangaTapAction.NONE }
        }
    }
}

/**
 * Sparse override layer used for Device Override and Per-Manga Override scopes.
 * Only non-null properties replace lower-precedence scope values.
 */
@Serializable
data class MangaReaderOverride(
    val readingMode: MangaReadingMode? = null,
    val pageTransitionAnimation: MangaPageTransition? = null,
    val swipeSensitivity: Float? = null,
    val preloadCount: Int? = null,
    val doubleTapToZoom: Boolean? = null,
    val doubleTapZoomScale: Float? = null,
    val zoomSensitivity: Float? = null,
    val maxZoomScale: Float? = null,
    val zoomStartPosition: MangaZoomStartPosition? = null,
    val showZoomControlsOverlay: Boolean? = null,
    val showZoomPercentageIndicator: Boolean? = null,
    val volumeKeyNavigation: Boolean? = null,
    val invertVolumeKeys: Boolean? = null,
    val hardwareKeyboardAndWheelNav: Boolean? = null,
    val navigationMethod: MangaNavigationMethod? = null,
    val longTapDialogEnabled: Boolean? = null,

    val scaleType: MangaScaleType? = null,
    val webtoonHorizontalPaddingDp: Int? = null,
    val webtoonVerticalGapDp: Int? = null,
    val splitWidePages: Boolean? = null,
    val widePageSplitOrder: MangaWideSplitOrder? = null,
    val sliceTallImages: Boolean? = null,
    val tallImageSliceHeightPx: Int? = null,

    val pageLayout: MangaPageLayout? = null,
    val invertDoublePages: Boolean? = null,
    val shiftDoublePageOffset: Boolean? = null,
    val isolateChapterBoundaryPages: Boolean? = null,

    val autoCropBorders: Boolean? = null,
    val cropMode: MangaCropMode? = null,
    val manualCropLeftPct: Float? = null,
    val manualCropTopPct: Float? = null,
    val manualCropRightPct: Float? = null,
    val manualCropBottomPct: Float? = null,
    val pageMarginDp: Int? = null,

    val tapZonePreset: MangaTapZonePreset? = null,
    val customTapZones: List<MangaTapAction>? = null,
    val invertTapZoneHorizontal: Boolean? = null,
    val invertTapZoneVertical: Boolean? = null,
    val showTapZoneOverlayHints: Boolean? = null,

    val backgroundPreset: MangaBackgroundPreset? = null,
    val nightDimmingEnabled: Boolean? = null,
    val nightDimmingStrength: Float? = null,
    val grayscaleFilter: Boolean? = null,
    val invertPageColors: Boolean? = null,
    val customBrightnessEnabled: Boolean? = null,
    val customBrightnessLevel: Float? = null,

    val fullscreenMode: Boolean? = null,
    val drawInDisplayCutout: Boolean? = null,
    val keepScreenOn: Boolean? = null,
    val orientationLock: MangaOrientationLock? = null,
    val showPageInfoBar: Boolean? = null,
    val pageInfoBarTransparency: Float? = null,
    val showClockInInfoBar: Boolean? = null,
    val showBatteryInInfoBar: Boolean? = null,

    val seamlessChapterTransition: Boolean? = null,
    val chapterTransitionPrompt: Boolean? = null,
    val skipReadChapters: Boolean? = null,
    val skipFilteredChapters: Boolean? = null,
    val skipDuplicateChapters: Boolean? = null,
    val autoRetryFailedPages: Boolean? = null,
    val maxPageRetryAttempts: Int? = null,

    val memoryProfile: MangaMemoryProfile? = null,
    val useRgb565WhenSafe: Boolean? = null,
    val diskCacheSizeMb: Int? = null,
    val autoClearCacheOnLowMemory: Boolean? = null,

    val reducedAnimations: Boolean? = null,
    val staticPageRender: Boolean? = null,
    val highContrastDisplay: Boolean? = null,
    val einkRefreshIntervalPages: Int? = null,
    val einkFlashMode: MangaEInkFlashMode? = null,

    val readerProfileName: String? = null,
    val showPageSlider: Boolean? = null,
    val showChapterTitleInInfoBar: Boolean? = null,
    val pageContrastBoost: Float? = null,
    val colorTemperatureShift: Float? = null,
    val blueLightFilterStrength: Float? = null,
    val guidedViewEnabled: Boolean? = null,
    val tapHoldDurationMs: Int? = null,
    val preloadPrevCount: Int? = null,
    val volumeButtonStepPages: Int? = null,
    val gestureLeftSwipeAction: String? = null,
    val gestureRightSwipeAction: String? = null,
    val gestureTwoFingerTapAction: String? = null,
    val ocrScriptCode: String? = null,
    val autoTranslateOcr: Boolean? = null,
    val exportFormat: String? = null,
    val exportQuality: Int? = null,
    val customSettingValues: Map<String, String>? = null,
) {
    fun isEmpty(): Boolean = this == MangaReaderOverride()

    fun applyTo(base: MangaReaderSettings): MangaReaderSettings {
        if (isEmpty()) return base
        val mergedCustom = if (customSettingValues.isNullOrEmpty()) {
            base.customSettingValues
        } else {
            base.customSettingValues + customSettingValues
        }
        return base.copy(
            readingMode = readingMode ?: base.readingMode,
            pageTransitionAnimation = pageTransitionAnimation ?: base.pageTransitionAnimation,
            swipeSensitivity = swipeSensitivity ?: base.swipeSensitivity,
            preloadCount = preloadCount ?: base.preloadCount,
            doubleTapToZoom = doubleTapToZoom ?: base.doubleTapToZoom,
            doubleTapZoomScale = doubleTapZoomScale ?: base.doubleTapZoomScale,
            zoomSensitivity = zoomSensitivity ?: base.zoomSensitivity,
            maxZoomScale = maxZoomScale ?: base.maxZoomScale,
            zoomStartPosition = zoomStartPosition ?: base.zoomStartPosition,
            showZoomControlsOverlay = showZoomControlsOverlay ?: base.showZoomControlsOverlay,
            showZoomPercentageIndicator = showZoomPercentageIndicator ?: base.showZoomPercentageIndicator,
            volumeKeyNavigation = volumeKeyNavigation ?: base.volumeKeyNavigation,
            invertVolumeKeys = invertVolumeKeys ?: base.invertVolumeKeys,
            hardwareKeyboardAndWheelNav = hardwareKeyboardAndWheelNav ?: base.hardwareKeyboardAndWheelNav,
            navigationMethod = navigationMethod ?: base.navigationMethod,
            longTapDialogEnabled = longTapDialogEnabled ?: base.longTapDialogEnabled,
            scaleType = scaleType ?: base.scaleType,
            webtoonHorizontalPaddingDp = webtoonHorizontalPaddingDp ?: base.webtoonHorizontalPaddingDp,
            webtoonVerticalGapDp = webtoonVerticalGapDp ?: base.webtoonVerticalGapDp,
            splitWidePages = splitWidePages ?: base.splitWidePages,
            widePageSplitOrder = widePageSplitOrder ?: base.widePageSplitOrder,
            sliceTallImages = sliceTallImages ?: base.sliceTallImages,
            tallImageSliceHeightPx = tallImageSliceHeightPx ?: base.tallImageSliceHeightPx,
            pageLayout = pageLayout ?: base.pageLayout,
            invertDoublePages = invertDoublePages ?: base.invertDoublePages,
            shiftDoublePageOffset = shiftDoublePageOffset ?: base.shiftDoublePageOffset,
            isolateChapterBoundaryPages = isolateChapterBoundaryPages ?: base.isolateChapterBoundaryPages,
            autoCropBorders = autoCropBorders ?: base.autoCropBorders,
            cropMode = cropMode ?: base.cropMode,
            manualCropLeftPct = manualCropLeftPct ?: base.manualCropLeftPct,
            manualCropTopPct = manualCropTopPct ?: base.manualCropTopPct,
            manualCropRightPct = manualCropRightPct ?: base.manualCropRightPct,
            manualCropBottomPct = manualCropBottomPct ?: base.manualCropBottomPct,
            pageMarginDp = pageMarginDp ?: base.pageMarginDp,
            tapZonePreset = tapZonePreset ?: base.tapZonePreset,
            customTapZones = customTapZones ?: base.customTapZones,
            invertTapZoneHorizontal = invertTapZoneHorizontal ?: base.invertTapZoneHorizontal,
            invertTapZoneVertical = invertTapZoneVertical ?: base.invertTapZoneVertical,
            showTapZoneOverlayHints = showTapZoneOverlayHints ?: base.showTapZoneOverlayHints,
            backgroundPreset = backgroundPreset ?: base.backgroundPreset,
            nightDimmingEnabled = nightDimmingEnabled ?: base.nightDimmingEnabled,
            nightDimmingStrength = nightDimmingStrength ?: base.nightDimmingStrength,
            grayscaleFilter = grayscaleFilter ?: base.grayscaleFilter,
            invertPageColors = invertPageColors ?: base.invertPageColors,
            customBrightnessEnabled = customBrightnessEnabled ?: base.customBrightnessEnabled,
            customBrightnessLevel = customBrightnessLevel ?: base.customBrightnessLevel,
            fullscreenMode = fullscreenMode ?: base.fullscreenMode,
            drawInDisplayCutout = drawInDisplayCutout ?: base.drawInDisplayCutout,
            keepScreenOn = keepScreenOn ?: base.keepScreenOn,
            orientationLock = orientationLock ?: base.orientationLock,
            showPageInfoBar = showPageInfoBar ?: base.showPageInfoBar,
            pageInfoBarTransparency = pageInfoBarTransparency ?: base.pageInfoBarTransparency,
            showClockInInfoBar = showClockInInfoBar ?: base.showClockInInfoBar,
            showBatteryInInfoBar = showBatteryInInfoBar ?: base.showBatteryInInfoBar,
            seamlessChapterTransition = seamlessChapterTransition ?: base.seamlessChapterTransition,
            chapterTransitionPrompt = chapterTransitionPrompt ?: base.chapterTransitionPrompt,
            skipReadChapters = skipReadChapters ?: base.skipReadChapters,
            skipFilteredChapters = skipFilteredChapters ?: base.skipFilteredChapters,
            skipDuplicateChapters = skipDuplicateChapters ?: base.skipDuplicateChapters,
            autoRetryFailedPages = autoRetryFailedPages ?: base.autoRetryFailedPages,
            maxPageRetryAttempts = maxPageRetryAttempts ?: base.maxPageRetryAttempts,
            memoryProfile = memoryProfile ?: base.memoryProfile,
            useRgb565WhenSafe = useRgb565WhenSafe ?: base.useRgb565WhenSafe,
            diskCacheSizeMb = diskCacheSizeMb ?: base.diskCacheSizeMb,
            autoClearCacheOnLowMemory = autoClearCacheOnLowMemory ?: base.autoClearCacheOnLowMemory,
            reducedAnimations = reducedAnimations ?: base.reducedAnimations,
            staticPageRender = staticPageRender ?: base.staticPageRender,
            highContrastDisplay = highContrastDisplay ?: base.highContrastDisplay,
            einkRefreshIntervalPages = einkRefreshIntervalPages ?: base.einkRefreshIntervalPages,
            einkFlashMode = einkFlashMode ?: base.einkFlashMode,
            readerProfileName = readerProfileName ?: base.readerProfileName,
            showPageSlider = showPageSlider ?: base.showPageSlider,
            showChapterTitleInInfoBar = showChapterTitleInInfoBar ?: base.showChapterTitleInInfoBar,
            pageContrastBoost = pageContrastBoost ?: base.pageContrastBoost,
            colorTemperatureShift = colorTemperatureShift ?: base.colorTemperatureShift,
            blueLightFilterStrength = blueLightFilterStrength ?: base.blueLightFilterStrength,
            guidedViewEnabled = guidedViewEnabled ?: base.guidedViewEnabled,
            tapHoldDurationMs = tapHoldDurationMs ?: base.tapHoldDurationMs,
            preloadPrevCount = preloadPrevCount ?: base.preloadPrevCount,
            volumeButtonStepPages = volumeButtonStepPages ?: base.volumeButtonStepPages,
            gestureLeftSwipeAction = gestureLeftSwipeAction ?: base.gestureLeftSwipeAction,
            gestureRightSwipeAction = gestureRightSwipeAction ?: base.gestureRightSwipeAction,
            gestureTwoFingerTapAction = gestureTwoFingerTapAction ?: base.gestureTwoFingerTapAction,
            ocrScriptCode = ocrScriptCode ?: base.ocrScriptCode,
            autoTranslateOcr = autoTranslateOcr ?: base.autoTranslateOcr,
            exportFormat = exportFormat ?: base.exportFormat,
            exportQuality = exportQuality ?: base.exportQuality,
            customSettingValues = mergedCustom,
        ).normalized()
    }
}

/**
 * Resolves effective MangaReaderSettings with strict precedence:
 * This Manga Override > Device Override > Global Default.
 */
fun resolveMangaReaderSettings(
    globalDefault: MangaReaderSettings,
    deviceOverride: MangaReaderOverride?,
    mangaOverride: MangaReaderOverride?,
): MangaReaderSettings {
    val withDevice = deviceOverride?.applyTo(globalDefault) ?: globalDefault
    val withManga = mangaOverride?.applyTo(withDevice) ?: withDevice
    return withManga.normalized()
}

data class MangaSettingDescriptor(
    val id: String,
    val category: MangaReaderCategory,
    val label: String,
    val sourceEcosystems: String,
    val supportsGlobal: Boolean = true,
    val supportsDevice: Boolean = true,
    val supportsPerManga: Boolean = true,
    val requiresEInkHardware: Boolean = false,
)

object MangaSettingCatalog {
    val descriptors: List<MangaSettingDescriptor> = listOf(
        MangaSettingDescriptor("manga.reading_mode", MangaReaderCategory.READING_MODES, "Reading Mode", "Mihon/Tachiyomi/Komikku/Kotatsu/Venera/Mangayomi/Aidoku/Paperback"),
        MangaSettingDescriptor("manga.transition_anim", MangaReaderCategory.READING_MODES, "Page Transition", "Mihon/Tachiyomi/Venera/Aidoku"),
        MangaSettingDescriptor("manga.swipe_sensitivity", MangaReaderCategory.READING_MODES, "Swipe Sensitivity", "Venera/Kotatsu"),
        MangaSettingDescriptor("manga.preload_count", MangaReaderCategory.READING_MODES, "Preload Pages", "Mihon/Kotatsu/Venera/Mangayomi"),
        MangaSettingDescriptor("manga.double_tap_zoom", MangaReaderCategory.READING_MODES, "Double-Tap Zoom", "Mihon/Komikku/Kotatsu/Venera/Paperback"),
        MangaSettingDescriptor("manga.zoom_start", MangaReaderCategory.READING_MODES, "Zoom Start", "Mihon/Komikku"),
        MangaSettingDescriptor("manga.zoom_controls", MangaReaderCategory.READING_MODES, "Zoom Controls & %", "Venera/Mangayomi"),
        MangaSettingDescriptor("manga.volume_keys", MangaReaderCategory.READING_MODES, "Volume Keys", "Mihon/Kotatsu/Venera/Mangayomi"),
        MangaSettingDescriptor("manga.keyboard_wheel", MangaReaderCategory.READING_MODES, "Keyboard & Wheel", "Venera/HakuNeko/Houdoku"),
        MangaSettingDescriptor("manga.nav_method", MangaReaderCategory.READING_MODES, "Nav Input", "Mihon/Kotatsu"),
        MangaSettingDescriptor("manga.long_tap_actions", MangaReaderCategory.READING_MODES, "Page Action Sheet", "Mihon/Komikku/Kotatsu"),
        MangaSettingDescriptor("manga.scale_type", MangaReaderCategory.SCALING_SIZING, "Scale Type", "Mihon/Komikku/Kotatsu/Mangayomi/Aidoku"),
        MangaSettingDescriptor("manga.webtoon_padding", MangaReaderCategory.SCALING_SIZING, "Webtoon Padding & Gaps", "Mihon/Komikku/Venera/Paperback"),
        MangaSettingDescriptor("manga.split_wide_pages", MangaReaderCategory.SCALING_SIZING, "Split Wide Pages", "Mihon/Komikku/Kotatsu/Aidoku"),
        MangaSettingDescriptor("manga.slice_tall_images", MangaReaderCategory.SCALING_SIZING, "Slice Tall Strips", "AKARI/VeneraNext"),
        MangaSettingDescriptor("manga.page_layout", MangaReaderCategory.DOUBLE_PAGE, "Page Layout", "Komikku/Aidoku/Paperback"),
        MangaSettingDescriptor("manga.double_page_rules", MangaReaderCategory.DOUBLE_PAGE, "Spread Pairing & Offset", "Komikku/Aidoku"),
        MangaSettingDescriptor("manga.crop_borders", MangaReaderCategory.CROPPING_MARGINS, "Non-Destructive Crop", "Mihon/Komikku/Kotatsu/Mangayomi"),
        MangaSettingDescriptor("manga.page_margin", MangaReaderCategory.CROPPING_MARGINS, "Page Margins", "Kotatsu/Paperback"),
        MangaSettingDescriptor("manga.tap_zones", MangaReaderCategory.TAP_ZONES, "Tap Zone Presets & 3x3 Editor", "Mihon/Komikku/Kotatsu/Venera"),
        MangaSettingDescriptor("manga.tap_inversion", MangaReaderCategory.TAP_ZONES, "Tap Zone Inversion", "Mihon/Kotatsu"),
        MangaSettingDescriptor("manga.background", MangaReaderCategory.APPEARANCE, "Reader Background", "Mihon/Kotatsu/Aidoku/Paperback"),
        MangaSettingDescriptor("manga.night_dimming", MangaReaderCategory.APPEARANCE, "Night Dimming", "Venera/Kotatsu/Mihon"),
        MangaSettingDescriptor("manga.color_filters", MangaReaderCategory.APPEARANCE, "Grayscale & Invert", "Mihon/Komikku/Mangayomi"),
        MangaSettingDescriptor("manga.custom_brightness", MangaReaderCategory.APPEARANCE, "Custom Brightness", "Mihon/Kotatsu/Mangayomi"),
        MangaSettingDescriptor("manga.fullscreen_cutout", MangaReaderCategory.DISPLAY_SYSTEM, "Fullscreen & Cutout", "Mihon/Komikku/Kotatsu"),
        MangaSettingDescriptor("manga.keep_screen_on", MangaReaderCategory.DISPLAY_SYSTEM, "Keep Screen On", "Mihon/Kotatsu/Venera/Aidoku"),
        MangaSettingDescriptor("manga.orientation_lock", MangaReaderCategory.DISPLAY_SYSTEM, "Orientation Lock", "Mihon/Kotatsu/Paperback"),
        MangaSettingDescriptor("manga.info_bar", MangaReaderCategory.DISPLAY_SYSTEM, "Info Bar & Alpha", "Mihon/Kotatsu/Venera"),
        MangaSettingDescriptor("manga.chapter_continuity", MangaReaderCategory.CHAPTERS_LOADING, "Chapter Continuity", "Mihon/Kotatsu/Mangayomi"),
        MangaSettingDescriptor("manga.chapter_skip", MangaReaderCategory.CHAPTERS_LOADING, "Skip Read/Filtered/Dupes", "Mihon/Komikku"),
        MangaSettingDescriptor("manga.page_retry", MangaReaderCategory.CHAPTERS_LOADING, "Auto-Retry Failed Pages", "Mihon/Venera"),
        MangaSettingDescriptor("manga.memory_profile", MangaReaderCategory.MEMORY_PERFORMANCE, "Memory Profile", "AKARI/Kotatsu/VeneraNext"),
        MangaSettingDescriptor("manga.rgb565", MangaReaderCategory.MEMORY_PERFORMANCE, "RGB_565 Safe Decode", "AKARI"),
        MangaSettingDescriptor("manga.disk_cache", MangaReaderCategory.MEMORY_PERFORMANCE, "Disk Cache & Low-RAM Trim", "AKARI/Mihon"),
        MangaSettingDescriptor("manga.accessibility_static", MangaReaderCategory.EINK_ACCESSIBILITY, "Reduced Animations & High Contrast", "Kotatsu/Komikku"),
        MangaSettingDescriptor("manga.eink_hardware", MangaReaderCategory.EINK_ACCESSIBILITY, "E-Ink Refresh & Flash", "Kotatsu/Komikku", requiresEInkHardware = true),
    )
}
