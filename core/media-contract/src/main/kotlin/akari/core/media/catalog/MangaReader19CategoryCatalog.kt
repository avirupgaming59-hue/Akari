package akari.core.media.catalog

import akari.core.media.MangaBackgroundPreset
import akari.core.media.MangaCropMode
import akari.core.media.MangaEInkFlashMode
import akari.core.media.MangaMemoryProfile
import akari.core.media.MangaNavigationMethod
import akari.core.media.MangaOrientationLock
import akari.core.media.MangaPageLayout
import akari.core.media.MangaPageTransition
import akari.core.media.MangaReaderOverride
import akari.core.media.MangaReaderSettings
import akari.core.media.MangaReadingMode
import akari.core.media.MangaScaleType
import akari.core.media.MangaTapAction
import akari.core.media.MangaTapZonePreset
import akari.core.media.MangaWideSplitOrder
import akari.core.media.MangaZoomStartPosition
import kotlin.math.roundToInt

data class CategoryDrawerSummary(
    val category: ReaderDrawerCategory,
    val totalCount: Int,
    val implementedCount: Int,
    val partialOrUiCount: Int,
    val hardwareAvailable: Boolean,
    val hardwareNotice: String,
    val subcategories: List<String>,
)

data class GlobalSettingSearchHit(
    val entry: ReaderSettingEntry,
    val score: Int,
)

/**
 * Single canonical catalog uniting all 800 AKARI Manga Reader settings (001-800)
 * across the mandatory 19 Category Drawers without duplicating storage engines.
 */
object MangaReader19CategoryCatalog {

    val allEntries: List<ReaderSettingEntry> by lazy {
        val combined = CatalogPart1LayoutAndProgression.entries() +
            CatalogPart2ZoomInputAndUi.entries() +
            CatalogPart3ImageEInkAndCache.entries() +
            CatalogPart4DownloadsAndFiles.entries() +
            CatalogPart5OcrThemesTabletConfig.entries()
        combined.sortedBy { it.number }
    }

    private val byNumber: Map<Int, ReaderSettingEntry> by lazy {
        allEntries.associateBy { it.number }
    }

    private val byCategory: Map<ReaderDrawerCategory, List<ReaderSettingEntry>> by lazy {
        ReaderDrawerCategory.entries.associateWith { cat ->
            allEntries.filter { it.drawerCategory == cat }
        }
    }

    fun entriesForCategory(category: ReaderDrawerCategory): List<ReaderSettingEntry> =
        byCategory[category].orEmpty()

    fun subcategoriesForCategory(category: ReaderDrawerCategory): List<String> =
        entriesForCategory(category).map { it.subcategory }.distinct()

    fun entriesForSubcategory(
        category: ReaderDrawerCategory,
        subcategory: String,
    ): List<ReaderSettingEntry> = entriesForCategory(category).filter { it.subcategory == subcategory }

    fun findByNumber(number: Int): ReaderSettingEntry? = byNumber[number]

    fun summarizeCategories(capabilities: DeviceHardwareCapabilities): List<CategoryDrawerSummary> =
        ReaderDrawerCategory.entries.map { cat ->
            val items = entriesForCategory(cat)
            val impl = items.count { it.implementationStatus.countsAsImplemented }
            val (avail, notice) = capabilities.availabilityFor(cat.defaultHardwareRequirement)
            CategoryDrawerSummary(
                category = cat,
                totalCount = items.size,
                implementedCount = impl,
                partialOrUiCount = items.size - impl,
                hardwareAvailable = avail,
                hardwareNotice = notice,
                subcategories = items.map { it.subcategory }.distinct(),
            )
        }

    fun filterCategory(
        category: ReaderDrawerCategory,
        query: String,
    ): List<ReaderSettingEntry> {
        val items = entriesForCategory(category)
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return items
        return items.filter { entry -> scoreMatch(entry, trimmed) > 0 }
    }

    fun searchAll(query: String): List<GlobalSettingSearchHit> {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return emptyList()
        return allEntries.mapNotNull { entry ->
            val score = scoreMatch(entry, trimmed)
            if (score > 0) GlobalSettingSearchHit(entry, score) else null
        }.sortedWith(compareByDescending<GlobalSettingSearchHit> { it.score }.thenBy { it.entry.number })
    }

    private fun scoreMatch(entry: ReaderSettingEntry, q: String): Int {
        val normalizedNum = q.removePrefix("#").removePrefix("set-").trimStart('0').ifEmpty { "0" }
        val numInt = normalizedNum.toIntOrNull()
        if (numInt != null && entry.number == numInt) return 1000
        if (entry.formattedNumber == q || entry.specId.lowercase() == q) return 950

        val nameLower = entry.exactName.lowercase()
        if (nameLower == q) return 900
        if (nameLower.startsWith(q)) return 750
        if (nameLower.contains(q)) return 600

        if (entry.searchSynonyms.any { it.lowercase() == q }) return 580
        if (entry.searchSynonyms.any { it.lowercase().contains(q) }) return 480
        if (entry.subcategory.lowercase().contains(q)) return 400
        if (entry.drawerCategory.exactTitle.lowercase().contains(q)) return 320
        if (entry.shortDescription.lowercase().contains(q)) return 250
        if (entry.backingKey.lowercase().contains(q)) return 150

        val tokens = q.split(Regex("\\s+")).filter { it.length >= 2 }
        if (tokens.size > 1) {
            val corpus = buildString {
                append(nameLower).append(' ')
                append(entry.searchSynonyms.joinToString(" ") { it.lowercase() }).append(' ')
                append(entry.subcategory.lowercase()).append(' ')
                append(entry.drawerCategory.exactTitle.lowercase()).append(' ')
                append(entry.shortDescription.lowercase())
            }
            if (tokens.all { corpus.contains(it) }) {
                return if (tokens.all { nameLower.contains(it) }) 520 else 220
            }
        }
        return 0
    }
}

/**
 * Clean state-binding bridge between any [ReaderSettingEntry] in the 19 Category Drawers
 * and AKARI's canonical [MangaReaderSettings] + [MangaReaderOverride] 3-scope models.
 */
object ReaderSettingStateAdapter {

    fun isModifiedFromDefault(
        entry: ReaderSettingEntry,
        current: MangaReaderSettings,
        defaults: MangaReaderSettings = MangaReaderSettings(),
    ): Boolean {
        val curVal = readValueString(entry, current)
        val defVal = readValueString(entry, defaults)
        return curVal != defVal
    }

    fun readValueString(entry: ReaderSettingEntry, s: MangaReaderSettings): String {
        val grid = if (s.customTapZones.size == 9) s.customTapZones else MangaReaderSettings.defaultGridForPreset(s.tapZonePreset)
        return when (entry.backingKey) {
            "reading_mode" -> s.readingMode.label
            "reading_mode_ltr" -> (s.readingMode == MangaReadingMode.LTR).toString()
            "reading_mode_ttb" -> (s.readingMode == MangaReadingMode.VERTICAL_PAGED).toString()
            "reading_mode_vertical" -> (s.readingMode == MangaReadingMode.VERTICAL_PAGED).toString()
            "reading_mode_webtoon" -> (s.readingMode == MangaReadingMode.WEBTOON).toString()
            "reading_mode_gapped" -> (s.readingMode == MangaReadingMode.CONTINUOUS_GAPPED).toString()
            "reading_mode_waterfall" -> (s.readingMode == MangaReadingMode.WATERFALL).toString()
            "page_layout" -> s.pageLayout.label
            "page_layout_single" -> (s.pageLayout == MangaPageLayout.SINGLE_PAGE).toString()
            "page_layout_auto" -> (s.pageLayout == MangaPageLayout.AUTO_BY_WIDTH).toString()
            "invert_double_pages" -> s.invertDoublePages.toString()
            "shift_double_page_offset" -> s.shiftDoublePageOffset.toString()
            "isolate_chapter_boundaries" -> s.isolateChapterBoundaryPages.toString()
            "split_wide_pages" -> s.splitWidePages.toString()
            "wide_split_order" -> s.widePageSplitOrder.label
            "webtoon_padding_dp" -> s.webtoonHorizontalPaddingDp.toString()
            "webtoon_gap_dp" -> s.webtoonVerticalGapDp.toString()
            "page_margin_dp" -> s.pageMarginDp.toString()
            "scale_type" -> s.scaleType.label
            "zoom_start" -> s.zoomStartPosition.label
            "seamless_chapter_transition" -> s.seamlessChapterTransition.toString()
            "chapter_transition_prompt" -> s.chapterTransitionPrompt.toString()
            "skip_read_chapters" -> s.skipReadChapters.toString()
            "skip_filtered_chapters" -> s.skipFilteredChapters.toString()
            "skip_duplicate_chapters" -> s.skipDuplicateChapters.toString()
            "navigation_method" -> s.navigationMethod.label
            "volume_key_nav" -> s.volumeKeyNavigation.toString()
            "invert_volume_keys" -> s.invertVolumeKeys.toString()
            "volume_step_pages" -> s.volumeButtonStepPages.toString()
            "page_transition" -> s.pageTransitionAnimation.label
            "show_page_slider" -> s.showPageSlider.toString()
            "tap_zone_preset" -> s.tapZonePreset.label
            "invert_tap_h" -> s.invertTapZoneHorizontal.toString()
            "invert_tap_v" -> s.invertTapZoneVertical.toString()
            "show_tap_hints" -> s.showTapZoneOverlayHints.toString()
            "tap_cell_0" -> grid[0].shortLabel
            "tap_cell_1" -> grid[1].shortLabel
            "tap_cell_2" -> grid[2].shortLabel
            "tap_cell_3" -> grid[3].shortLabel
            "tap_cell_4" -> grid[4].shortLabel
            "tap_cell_5" -> grid[5].shortLabel
            "tap_cell_6" -> grid[6].shortLabel
            "tap_cell_7" -> grid[7].shortLabel
            "tap_cell_8" -> grid[8].shortLabel
            "swipe_sensitivity" -> String.format("%.1f", s.swipeSensitivity)
            "gesture_left_swipe" -> s.gestureLeftSwipeAction
            "gesture_right_swipe" -> s.gestureRightSwipeAction
            "gesture_two_finger_tap" -> s.gestureTwoFingerTapAction
            "long_tap_dialog" -> s.longTapDialogEnabled.toString()
            "tap_hold_ms" -> s.tapHoldDurationMs.toString()
            "double_tap_zoom" -> s.doubleTapToZoom.toString()
            "double_tap_scale" -> String.format("%.1f", s.doubleTapZoomScale)
            "zoom_sensitivity" -> String.format("%.1f", s.zoomSensitivity)
            "max_zoom_scale" -> String.format("%.1f", s.maxZoomScale)
            "show_zoom_controls" -> s.showZoomControlsOverlay.toString()
            "show_zoom_pct" -> s.showZoomPercentageIndicator.toString()
            "guided_view" -> s.guidedViewEnabled.toString()
            "keyboard_wheel" -> s.hardwareKeyboardAndWheelNav.toString()
            "show_page_info_bar" -> s.showPageInfoBar.toString()
            "info_bar_alpha" -> String.format("%.2f", s.pageInfoBarTransparency)
            "show_clock" -> s.showClockInInfoBar.toString()
            "show_battery" -> s.showBatteryInInfoBar.toString()
            "show_chapter_in_bar" -> s.showChapterTitleInInfoBar.toString()
            "background_preset" -> s.backgroundPreset.label
            "fullscreen_mode" -> s.fullscreenMode.toString()
            "draw_cutout" -> s.drawInDisplayCutout.toString()
            "keep_screen_on" -> s.keepScreenOn.toString()
            "orientation_lock" -> s.orientationLock.label
            "night_dimming" -> s.nightDimmingEnabled.toString()
            "night_dim_strength" -> String.format("%.2f", s.nightDimmingStrength)
            "custom_brightness" -> s.customBrightnessEnabled.toString()
            "custom_brightness_level" -> String.format("%.2f", s.customBrightnessLevel)
            "blue_light_filter" -> String.format("%.2f", s.blueLightFilterStrength)
            "high_contrast" -> s.highContrastDisplay.toString()
            "crop_mode" -> s.cropMode.label
            "auto_crop_borders" -> s.autoCropBorders.toString()
            "crop_left_pct" -> String.format("%.2f", s.manualCropLeftPct)
            "crop_top_pct" -> String.format("%.2f", s.manualCropTopPct)
            "crop_right_pct" -> String.format("%.2f", s.manualCropRightPct)
            "crop_bottom_pct" -> String.format("%.2f", s.manualCropBottomPct)
            "grayscale_filter" -> s.grayscaleFilter.toString()
            "invert_colors" -> s.invertPageColors.toString()
            "page_contrast_boost" -> String.format("%.2f", s.pageContrastBoost)
            "color_temperature_shift" -> String.format("%.1f", s.colorTemperatureShift)
            "slice_tall_images" -> s.sliceTallImages.toString()
            "tall_slice_height_px" -> s.tallImageSliceHeightPx.toString()
            "eink_flash_mode" -> s.einkFlashMode.label
            "eink_refresh_pages" -> s.einkRefreshIntervalPages.toString()
            "reduced_animations" -> s.reducedAnimations.toString()
            "static_page_render" -> s.staticPageRender.toString()
            "preload_count" -> s.preloadCount.toString()
            "preload_prev_count" -> s.preloadPrevCount.toString()
            "auto_retry_pages" -> s.autoRetryFailedPages.toString()
            "max_page_retries" -> s.maxPageRetryAttempts.toString()
            "memory_profile" -> s.memoryProfile.label
            "use_rgb565" -> s.useRgb565WhenSafe.toString()
            "disk_cache_mb" -> s.diskCacheSizeMb.toString()
            "auto_clear_low_mem" -> s.autoClearCacheOnLowMemory.toString()
            "export_format" -> s.exportFormat
            "export_quality" -> s.exportQuality.toString()
            "ocr_script" -> s.ocrScriptCode
            "auto_translate_ocr" -> s.autoTranslateOcr.toString()
            "reader_profile_name" -> s.readerProfileName
            else -> s.customSettingValues[entry.specId] ?: entry.defaultValue
        }
    }

    fun applyValue(
        entry: ReaderSettingEntry,
        rawValue: String,
    ): Pair<(MangaReaderSettings) -> MangaReaderSettings, (MangaReaderOverride) -> MangaReaderOverride> {
        val boolVal = rawValue.equals("true", ignoreCase = true)
        val floatVal = rawValue.toFloatOrNull()
        val intVal = floatVal?.roundToInt() ?: rawValue.toIntOrNull()

        return when (entry.backingKey) {
            "reading_mode" -> {
                val m = MangaReadingMode.entries.firstOrNull { it.label.equals(rawValue, true) } ?: MangaReadingMode.RTL
                Pair({ it.copy(readingMode = m) }, { it.copy(readingMode = m) })
            }
            "reading_mode_ltr" -> modeToggle(boolVal, MangaReadingMode.LTR)
            "reading_mode_ttb", "reading_mode_vertical" -> modeToggle(boolVal, MangaReadingMode.VERTICAL_PAGED)
            "reading_mode_webtoon" -> modeToggle(boolVal, MangaReadingMode.WEBTOON)
            "reading_mode_gapped" -> modeToggle(boolVal, MangaReadingMode.CONTINUOUS_GAPPED)
            "reading_mode_waterfall" -> modeToggle(boolVal, MangaReadingMode.WATERFALL)
            "page_layout" -> {
                val p = MangaPageLayout.entries.firstOrNull { it.label.equals(rawValue, true) } ?: MangaPageLayout.SINGLE_PAGE
                Pair({ it.copy(pageLayout = p) }, { it.copy(pageLayout = p) })
            }
            "page_layout_single" -> {
                val p = if (boolVal) MangaPageLayout.SINGLE_PAGE else MangaPageLayout.DOUBLE_PAGE
                Pair({ it.copy(pageLayout = p) }, { it.copy(pageLayout = p) })
            }
            "page_layout_auto" -> {
                val p = if (boolVal) MangaPageLayout.AUTO_BY_WIDTH else MangaPageLayout.SINGLE_PAGE
                Pair({ it.copy(pageLayout = p) }, { it.copy(pageLayout = p) })
            }
            "invert_double_pages" -> Pair({ it.copy(invertDoublePages = boolVal) }, { it.copy(invertDoublePages = boolVal) })
            "shift_double_page_offset" -> Pair({ it.copy(shiftDoublePageOffset = boolVal) }, { it.copy(shiftDoublePageOffset = boolVal) })
            "isolate_chapter_boundaries" -> Pair({ it.copy(isolateChapterBoundaryPages = boolVal) }, { it.copy(isolateChapterBoundaryPages = boolVal) })
            "split_wide_pages" -> Pair({ it.copy(splitWidePages = boolVal) }, { it.copy(splitWidePages = boolVal) })
            "wide_split_order" -> {
                val w = MangaWideSplitOrder.entries.firstOrNull { it.label.equals(rawValue, true) } ?: MangaWideSplitOrder.FOLLOW_DIRECTION
                Pair({ it.copy(widePageSplitOrder = w) }, { it.copy(widePageSplitOrder = w) })
            }
            "webtoon_padding_dp" -> {
                val v = (intVal ?: 0).coerceIn(0, 48)
                Pair({ it.copy(webtoonHorizontalPaddingDp = v) }, { it.copy(webtoonHorizontalPaddingDp = v) })
            }
            "webtoon_gap_dp" -> {
                val v = (intVal ?: 12).coerceIn(0, 48)
                Pair({ it.copy(webtoonVerticalGapDp = v) }, { it.copy(webtoonVerticalGapDp = v) })
            }
            "page_margin_dp" -> {
                val v = (intVal ?: 0).coerceIn(0, 32)
                Pair({ it.copy(pageMarginDp = v) }, { it.copy(pageMarginDp = v) })
            }
            "scale_type" -> {
                val sc = MangaScaleType.entries.firstOrNull { it.label.equals(rawValue, true) } ?: MangaScaleType.FIT_SCREEN
                Pair({ it.copy(scaleType = sc) }, { it.copy(scaleType = sc) })
            }
            "zoom_start" -> {
                val zp = MangaZoomStartPosition.entries.firstOrNull { it.label.equals(rawValue, true) } ?: MangaZoomStartPosition.AUTO
                Pair({ it.copy(zoomStartPosition = zp) }, { it.copy(zoomStartPosition = zp) })
            }
            "seamless_chapter_transition" -> Pair({ it.copy(seamlessChapterTransition = boolVal) }, { it.copy(seamlessChapterTransition = boolVal) })
            "chapter_transition_prompt" -> Pair({ it.copy(chapterTransitionPrompt = boolVal) }, { it.copy(chapterTransitionPrompt = boolVal) })
            "skip_read_chapters" -> Pair({ it.copy(skipReadChapters = boolVal) }, { it.copy(skipReadChapters = boolVal) })
            "skip_filtered_chapters" -> Pair({ it.copy(skipFilteredChapters = boolVal) }, { it.copy(skipFilteredChapters = boolVal) })
            "skip_duplicate_chapters" -> Pair({ it.copy(skipDuplicateChapters = boolVal) }, { it.copy(skipDuplicateChapters = boolVal) })
            "navigation_method" -> {
                val nm = MangaNavigationMethod.entries.firstOrNull { it.label.equals(rawValue, true) } ?: MangaNavigationMethod.TAP_AND_SWIPE
                Pair({ it.copy(navigationMethod = nm) }, { it.copy(navigationMethod = nm) })
            }
            "volume_key_nav" -> Pair({ it.copy(volumeKeyNavigation = boolVal) }, { it.copy(volumeKeyNavigation = boolVal) })
            "invert_volume_keys" -> Pair({ it.copy(invertVolumeKeys = boolVal) }, { it.copy(invertVolumeKeys = boolVal) })
            "volume_step_pages" -> {
                val v = (intVal ?: 1).coerceIn(1, 3)
                Pair({ it.copy(volumeButtonStepPages = v) }, { it.copy(volumeButtonStepPages = v) })
            }
            "page_transition" -> {
                val pt = MangaPageTransition.entries.firstOrNull { it.label.equals(rawValue, true) } ?: MangaPageTransition.SLIDE
                Pair({ it.copy(pageTransitionAnimation = pt) }, { it.copy(pageTransitionAnimation = pt) })
            }
            "show_page_slider" -> Pair({ it.copy(showPageSlider = boolVal) }, { it.copy(showPageSlider = boolVal) })
            "tap_zone_preset" -> {
                val preset = MangaTapZonePreset.entries.firstOrNull { it.label.equals(rawValue, true) } ?: MangaTapZonePreset.DEFAULT
                val grid = MangaReaderSettings.defaultGridForPreset(preset)
                Pair({ it.copy(tapZonePreset = preset, customTapZones = grid) }, { it.copy(tapZonePreset = preset, customTapZones = grid) })
            }
            "invert_tap_h" -> Pair({ it.copy(invertTapZoneHorizontal = boolVal) }, { it.copy(invertTapZoneHorizontal = boolVal) })
            "invert_tap_v" -> Pair({ it.copy(invertTapZoneVertical = boolVal) }, { it.copy(invertTapZoneVertical = boolVal) })
            "show_tap_hints" -> Pair({ it.copy(showTapZoneOverlayHints = boolVal) }, { it.copy(showTapZoneOverlayHints = boolVal) })
            "tap_cell_0", "tap_cell_1", "tap_cell_2", "tap_cell_3", "tap_cell_4", "tap_cell_5", "tap_cell_6", "tap_cell_7", "tap_cell_8" -> {
                val idx = entry.backingKey.removePrefix("tap_cell_").toIntOrNull() ?: 4
                val act = MangaTapAction.entries.firstOrNull { it.shortLabel.equals(rawValue, true) } ?: MangaTapAction.NONE
                Pair(
                    { s ->
                        val g = (if (s.customTapZones.size == 9) s.customTapZones else MangaReaderSettings.defaultGridForPreset(s.tapZonePreset)).toMutableList()
                        g[idx] = act
                        s.copy(customTapZones = g)
                    },
                    { o ->
                        val baseGrid = (o.customTapZones ?: MangaReaderSettings.defaultGridForPreset(o.tapZonePreset ?: MangaTapZonePreset.DEFAULT)).toMutableList()
                        baseGrid[idx] = act
                        o.copy(customTapZones = baseGrid)
                    },
                )
            }
            "swipe_sensitivity" -> {
                val f = (floatVal ?: 1f).coerceIn(0.5f, 2.0f)
                Pair({ it.copy(swipeSensitivity = f) }, { it.copy(swipeSensitivity = f) })
            }
            "gesture_left_swipe" -> Pair({ it.copy(gestureLeftSwipeAction = rawValue) }, { it.copy(gestureLeftSwipeAction = rawValue) })
            "gesture_right_swipe" -> Pair({ it.copy(gestureRightSwipeAction = rawValue) }, { it.copy(gestureRightSwipeAction = rawValue) })
            "gesture_two_finger_tap" -> Pair({ it.copy(gestureTwoFingerTapAction = rawValue) }, { it.copy(gestureTwoFingerTapAction = rawValue) })
            "long_tap_dialog" -> Pair({ it.copy(longTapDialogEnabled = boolVal) }, { it.copy(longTapDialogEnabled = boolVal) })
            "tap_hold_ms" -> {
                val v = (intVal ?: 450).coerceIn(250, 1000)
                Pair({ it.copy(tapHoldDurationMs = v) }, { it.copy(tapHoldDurationMs = v) })
            }
            "double_tap_zoom" -> Pair({ it.copy(doubleTapToZoom = boolVal) }, { it.copy(doubleTapToZoom = boolVal) })
            "double_tap_scale" -> {
                val f = (floatVal ?: 2.2f).coerceIn(1.5f, 4.0f)
                Pair({ it.copy(doubleTapZoomScale = f) }, { it.copy(doubleTapZoomScale = f) })
            }
            "zoom_sensitivity" -> {
                val f = (floatVal ?: 1f).coerceIn(0.5f, 2.0f)
                Pair({ it.copy(zoomSensitivity = f) }, { it.copy(zoomSensitivity = f) })
            }
            "max_zoom_scale" -> {
                val f = (floatVal ?: 5f).coerceIn(2.0f, 8.0f)
                Pair({ it.copy(maxZoomScale = f) }, { it.copy(maxZoomScale = f) })
            }
            "show_zoom_controls" -> Pair({ it.copy(showZoomControlsOverlay = boolVal) }, { it.copy(showZoomControlsOverlay = boolVal) })
            "show_zoom_pct" -> Pair({ it.copy(showZoomPercentageIndicator = boolVal) }, { it.copy(showZoomPercentageIndicator = boolVal) })
            "guided_view" -> Pair({ it.copy(guidedViewEnabled = boolVal) }, { it.copy(guidedViewEnabled = boolVal) })
            "keyboard_wheel" -> Pair({ it.copy(hardwareKeyboardAndWheelNav = boolVal) }, { it.copy(hardwareKeyboardAndWheelNav = boolVal) })
            "show_page_info_bar" -> Pair({ it.copy(showPageInfoBar = boolVal) }, { it.copy(showPageInfoBar = boolVal) })
            "info_bar_alpha" -> {
                val f = (floatVal ?: 0.85f).coerceIn(0.15f, 1.0f)
                Pair({ it.copy(pageInfoBarTransparency = f) }, { it.copy(pageInfoBarTransparency = f) })
            }
            "show_clock" -> Pair({ it.copy(showClockInInfoBar = boolVal) }, { it.copy(showClockInInfoBar = boolVal) })
            "show_battery" -> Pair({ it.copy(showBatteryInInfoBar = boolVal) }, { it.copy(showBatteryInInfoBar = boolVal) })
            "show_chapter_in_bar" -> Pair({ it.copy(showChapterTitleInInfoBar = boolVal) }, { it.copy(showChapterTitleInInfoBar = boolVal) })
            "background_preset" -> {
                val bp = MangaBackgroundPreset.entries.firstOrNull { it.label.equals(rawValue, true) } ?: MangaBackgroundPreset.BLACK
                Pair({ it.copy(backgroundPreset = bp) }, { it.copy(backgroundPreset = bp) })
            }
            "fullscreen_mode" -> Pair({ it.copy(fullscreenMode = boolVal) }, { it.copy(fullscreenMode = boolVal) })
            "draw_cutout" -> Pair({ it.copy(drawInDisplayCutout = boolVal) }, { it.copy(drawInDisplayCutout = boolVal) })
            "keep_screen_on" -> Pair({ it.copy(keepScreenOn = boolVal) }, { it.copy(keepScreenOn = boolVal) })
            "orientation_lock" -> {
                val ol = MangaOrientationLock.entries.firstOrNull { it.label.equals(rawValue, true) } ?: MangaOrientationLock.FREE
                Pair({ it.copy(orientationLock = ol) }, { it.copy(orientationLock = ol) })
            }
            "night_dimming" -> Pair({ it.copy(nightDimmingEnabled = boolVal) }, { it.copy(nightDimmingEnabled = boolVal) })
            "night_dim_strength" -> {
                val f = (floatVal ?: 0.35f).coerceIn(0f, 0.85f)
                Pair({ it.copy(nightDimmingStrength = f) }, { it.copy(nightDimmingStrength = f) })
            }
            "custom_brightness" -> Pair({ it.copy(customBrightnessEnabled = boolVal) }, { it.copy(customBrightnessEnabled = boolVal) })
            "custom_brightness_level" -> {
                val f = (floatVal ?: 0.7f).coerceIn(0.05f, 1.0f)
                Pair({ it.copy(customBrightnessLevel = f) }, { it.copy(customBrightnessLevel = f) })
            }
            "blue_light_filter" -> {
                val f = (floatVal ?: 0f).coerceIn(0f, 0.6f)
                Pair({ it.copy(blueLightFilterStrength = f) }, { it.copy(blueLightFilterStrength = f) })
            }
            "high_contrast" -> Pair({ it.copy(highContrastDisplay = boolVal) }, { it.copy(highContrastDisplay = boolVal) })
            "crop_mode" -> {
                val cm = MangaCropMode.entries.firstOrNull { it.label.equals(rawValue, true) } ?: MangaCropMode.NONE
                val auto = cm != MangaCropMode.NONE
                Pair({ it.copy(cropMode = cm, autoCropBorders = auto) }, { it.copy(cropMode = cm, autoCropBorders = auto) })
            }
            "auto_crop_borders" -> {
                val cm = if (boolVal) MangaCropMode.AUTO_LIGHT else MangaCropMode.NONE
                Pair({ it.copy(autoCropBorders = boolVal, cropMode = cm) }, { it.copy(autoCropBorders = boolVal, cropMode = cm) })
            }
            "crop_left_pct" -> {
                val f = (floatVal ?: 0f).coerceIn(0f, 0.25f)
                Pair({ it.copy(manualCropLeftPct = f) }, { it.copy(manualCropLeftPct = f) })
            }
            "crop_top_pct" -> {
                val f = (floatVal ?: 0f).coerceIn(0f, 0.25f)
                Pair({ it.copy(manualCropTopPct = f) }, { it.copy(manualCropTopPct = f) })
            }
            "crop_right_pct" -> {
                val f = (floatVal ?: 0f).coerceIn(0f, 0.25f)
                Pair({ it.copy(manualCropRightPct = f) }, { it.copy(manualCropRightPct = f) })
            }
            "crop_bottom_pct" -> {
                val f = (floatVal ?: 0f).coerceIn(0f, 0.25f)
                Pair({ it.copy(manualCropBottomPct = f) }, { it.copy(manualCropBottomPct = f) })
            }
            "grayscale_filter" -> Pair({ it.copy(grayscaleFilter = boolVal) }, { it.copy(grayscaleFilter = boolVal) })
            "invert_colors" -> Pair({ it.copy(invertPageColors = boolVal) }, { it.copy(invertPageColors = boolVal) })
            "page_contrast_boost" -> {
                val f = (floatVal ?: 1f).coerceIn(0.8f, 1.6f)
                Pair({ it.copy(pageContrastBoost = f) }, { it.copy(pageContrastBoost = f) })
            }
            "color_temperature_shift" -> {
                val f = (floatVal ?: 0f).coerceIn(-1.0f, 1.0f)
                Pair({ it.copy(colorTemperatureShift = f) }, { it.copy(colorTemperatureShift = f) })
            }
            "slice_tall_images" -> Pair({ it.copy(sliceTallImages = boolVal) }, { it.copy(sliceTallImages = boolVal) })
            "tall_slice_height_px" -> {
                val v = (((intVal ?: 2400) + 50) / 100 * 100).coerceIn(1600, 4096)
                Pair({ it.copy(tallImageSliceHeightPx = v) }, { it.copy(tallImageSliceHeightPx = v) })
            }
            "eink_flash_mode" -> {
                val ef = MangaEInkFlashMode.entries.firstOrNull { it.label.equals(rawValue, true) } ?: MangaEInkFlashMode.FAST_REGAL
                Pair({ it.copy(einkFlashMode = ef) }, { it.copy(einkFlashMode = ef) })
            }
            "eink_refresh_pages" -> {
                val v = (intVal ?: 5).coerceIn(1, 20)
                Pair({ it.copy(einkRefreshIntervalPages = v) }, { it.copy(einkRefreshIntervalPages = v) })
            }
            "reduced_animations" -> Pair({ it.copy(reducedAnimations = boolVal) }, { it.copy(reducedAnimations = boolVal) })
            "static_page_render" -> Pair({ it.copy(staticPageRender = boolVal) }, { it.copy(staticPageRender = boolVal) })
            "preload_count" -> {
                val v = (intVal ?: 3).coerceIn(0, 8)
                Pair({ it.copy(preloadCount = v) }, { it.copy(preloadCount = v) })
            }
            "preload_prev_count" -> {
                val v = (intVal ?: 1).coerceIn(0, 4)
                Pair({ it.copy(preloadPrevCount = v) }, { it.copy(preloadPrevCount = v) })
            }
            "auto_retry_pages" -> Pair({ it.copy(autoRetryFailedPages = boolVal) }, { it.copy(autoRetryFailedPages = boolVal) })
            "max_page_retries" -> {
                val v = (intVal ?: 2).coerceIn(0, 5)
                Pair({ it.copy(maxPageRetryAttempts = v) }, { it.copy(maxPageRetryAttempts = v) })
            }
            "memory_profile" -> {
                val mp = MangaMemoryProfile.entries.firstOrNull { it.label.equals(rawValue, true) } ?: MangaMemoryProfile.ADAPTIVE
                Pair({ it.copy(memoryProfile = mp) }, { it.copy(memoryProfile = mp) })
            }
            "use_rgb565" -> Pair({ it.copy(useRgb565WhenSafe = boolVal) }, { it.copy(useRgb565WhenSafe = boolVal) })
            "disk_cache_mb" -> {
                val v = ((intVal ?: 256) / 32 * 32).coerceIn(64, 1024)
                Pair({ it.copy(diskCacheSizeMb = v) }, { it.copy(diskCacheSizeMb = v) })
            }
            "auto_clear_low_mem" -> Pair({ it.copy(autoClearCacheOnLowMemory = boolVal) }, { it.copy(autoClearCacheOnLowMemory = boolVal) })
            "export_format" -> Pair({ it.copy(exportFormat = rawValue) }, { it.copy(exportFormat = rawValue) })
            "export_quality" -> {
                val v = (intVal ?: 95).coerceIn(70, 100)
                Pair({ it.copy(exportQuality = v) }, { it.copy(exportQuality = v) })
            }
            "ocr_script" -> Pair({ it.copy(ocrScriptCode = rawValue) }, { it.copy(ocrScriptCode = rawValue) })
            "auto_translate_ocr" -> Pair({ it.copy(autoTranslateOcr = boolVal) }, { it.copy(autoTranslateOcr = boolVal) })
            "reader_profile_name" -> applyProfilePreset(rawValue)
            else -> Pair(
                { s -> s.copy(customSettingValues = s.customSettingValues + (entry.specId to rawValue)) },
                { o -> o.copy(customSettingValues = (o.customSettingValues.orEmpty()) + (entry.specId to rawValue)) },
            )
        }
    }

    fun applyProfilePreset(
        profileName: String,
    ): Pair<(MangaReaderSettings) -> MangaReaderSettings, (MangaReaderOverride) -> MangaReaderOverride> {
        return when (profileName) {
            "Night OLED" -> Pair(
                {
                    it.copy(
                        readerProfileName = profileName,
                        backgroundPreset = MangaBackgroundPreset.BLACK,
                        nightDimmingEnabled = true,
                        nightDimmingStrength = 0.35f,
                        blueLightFilterStrength = 0.2f,
                        grayscaleFilter = false,
                        reducedAnimations = false,
                        staticPageRender = false,
                    )
                },
                {
                    it.copy(
                        readerProfileName = profileName,
                        backgroundPreset = MangaBackgroundPreset.BLACK,
                        nightDimmingEnabled = true,
                        nightDimmingStrength = 0.35f,
                        blueLightFilterStrength = 0.2f,
                        grayscaleFilter = false,
                        reducedAnimations = false,
                        staticPageRender = false,
                    )
                },
            )
            "Webtoon Flow" -> Pair(
                {
                    it.copy(
                        readerProfileName = profileName,
                        readingMode = MangaReadingMode.WEBTOON,
                        scaleType = MangaScaleType.FIT_WIDTH,
                        pageLayout = MangaPageLayout.SINGLE_PAGE,
                        webtoonHorizontalPaddingDp = 8,
                        sliceTallImages = true,
                    )
                },
                {
                    it.copy(
                        readerProfileName = profileName,
                        readingMode = MangaReadingMode.WEBTOON,
                        scaleType = MangaScaleType.FIT_WIDTH,
                        pageLayout = MangaPageLayout.SINGLE_PAGE,
                        webtoonHorizontalPaddingDp = 8,
                        sliceTallImages = true,
                    )
                },
            )
            "E-Ink Crisp" -> Pair(
                {
                    it.copy(
                        readerProfileName = profileName,
                        backgroundPreset = MangaBackgroundPreset.WHITE,
                        pageTransitionAnimation = MangaPageTransition.NONE,
                        reducedAnimations = true,
                        staticPageRender = true,
                        highContrastDisplay = true,
                        grayscaleFilter = true,
                        einkFlashMode = MangaEInkFlashMode.FAST_REGAL,
                    )
                },
                {
                    it.copy(
                        readerProfileName = profileName,
                        backgroundPreset = MangaBackgroundPreset.WHITE,
                        pageTransitionAnimation = MangaPageTransition.NONE,
                        reducedAnimations = true,
                        staticPageRender = true,
                        highContrastDisplay = true,
                        grayscaleFilter = true,
                        einkFlashMode = MangaEInkFlashMode.FAST_REGAL,
                    )
                },
            )
            "Tablet Spread" -> Pair(
                {
                    it.copy(
                        readerProfileName = profileName,
                        readingMode = MangaReadingMode.RTL,
                        pageLayout = MangaPageLayout.DOUBLE_PAGE,
                        shiftDoublePageOffset = true,
                        isolateChapterBoundaryPages = true,
                        scaleType = MangaScaleType.FIT_SCREEN,
                    )
                },
                {
                    it.copy(
                        readerProfileName = profileName,
                        readingMode = MangaReadingMode.RTL,
                        pageLayout = MangaPageLayout.DOUBLE_PAGE,
                        shiftDoublePageOffset = true,
                        isolateChapterBoundaryPages = true,
                        scaleType = MangaScaleType.FIT_SCREEN,
                    )
                },
            )
            else -> Pair(
                {
                    MangaReaderSettings().copy(readerProfileName = "Default")
                },
                {
                    it.copy(readerProfileName = "Default")
                },
            )
        }
    }

    fun resetEntry(
        entry: ReaderSettingEntry,
    ): Pair<(MangaReaderSettings) -> MangaReaderSettings, (MangaReaderOverride) -> MangaReaderOverride> {
        val defaults = MangaReaderSettings()
        val defaultStr = readValueString(entry, defaults)
        val (globalResetter, _) = applyValue(entry, defaultStr)
        val overrideResetter: (MangaReaderOverride) -> MangaReaderOverride = { o ->
            if (entry.backingKey.startsWith("custom_")) {
                val pruned = (o.customSettingValues.orEmpty()) - entry.specId
                o.copy(customSettingValues = pruned.ifEmpty { null })
            } else {
                clearTypedFieldOnOverride(entry.backingKey, o)
            }
        }
        return globalResetter to overrideResetter
    }

    fun resetCategory(
        category: ReaderDrawerCategory,
    ): Pair<(MangaReaderSettings) -> MangaReaderSettings, (MangaReaderOverride) -> MangaReaderOverride> {
        val entries = MangaReader19CategoryCatalog.entriesForCategory(category)
        val specIds = entries.map { it.specId }.toSet()
        val defaults = MangaReaderSettings()
        val typedKeys = entries.map { it.backingKey }.filterNot { it.startsWith("custom_") }

        val globalReset: (MangaReaderSettings) -> MangaReaderSettings = { cur ->
            var next = cur.copy(customSettingValues = cur.customSettingValues - specIds)
            for (k in typedKeys) {
                val e = entries.first { it.backingKey == k }
                val defStr = readValueString(e, defaults)
                next = applyValue(e, defStr).first(next)
            }
            next.normalized()
        }

        val overrideReset: (MangaReaderOverride) -> MangaReaderOverride = { o ->
            var next = o.copy(
                customSettingValues = (o.customSettingValues.orEmpty() - specIds).ifEmpty { null },
            )
            for (k in typedKeys) {
                next = clearTypedFieldOnOverride(k, next)
            }
            next
        }
        return globalReset to overrideReset
    }

    private fun modeToggle(enabled: Boolean, target: MangaReadingMode):
        Pair<(MangaReaderSettings) -> MangaReaderSettings, (MangaReaderOverride) -> MangaReaderOverride> {
        val mode = if (enabled) target else MangaReadingMode.RTL
        return Pair({ it.copy(readingMode = mode) }, { it.copy(readingMode = mode) })
    }

    private fun clearTypedFieldOnOverride(key: String, o: MangaReaderOverride): MangaReaderOverride = when (key) {
        "reading_mode", "reading_mode_ltr", "reading_mode_ttb", "reading_mode_vertical",
        "reading_mode_webtoon", "reading_mode_gapped", "reading_mode_waterfall",
        -> o.copy(readingMode = null)
        "page_layout", "page_layout_single", "page_layout_auto" -> o.copy(pageLayout = null)
        "invert_double_pages" -> o.copy(invertDoublePages = null)
        "shift_double_page_offset" -> o.copy(shiftDoublePageOffset = null)
        "isolate_chapter_boundaries" -> o.copy(isolateChapterBoundaryPages = null)
        "split_wide_pages" -> o.copy(splitWidePages = null)
        "wide_split_order" -> o.copy(widePageSplitOrder = null)
        "webtoon_padding_dp" -> o.copy(webtoonHorizontalPaddingDp = null)
        "webtoon_gap_dp" -> o.copy(webtoonVerticalGapDp = null)
        "page_margin_dp" -> o.copy(pageMarginDp = null)
        "scale_type" -> o.copy(scaleType = null)
        "zoom_start" -> o.copy(zoomStartPosition = null)
        "seamless_chapter_transition" -> o.copy(seamlessChapterTransition = null)
        "chapter_transition_prompt" -> o.copy(chapterTransitionPrompt = null)
        "skip_read_chapters" -> o.copy(skipReadChapters = null)
        "skip_filtered_chapters" -> o.copy(skipFilteredChapters = null)
        "skip_duplicate_chapters" -> o.copy(skipDuplicateChapters = null)
        "navigation_method" -> o.copy(navigationMethod = null)
        "volume_key_nav" -> o.copy(volumeKeyNavigation = null)
        "invert_volume_keys" -> o.copy(invertVolumeKeys = null)
        "volume_step_pages" -> o.copy(volumeButtonStepPages = null)
        "page_transition" -> o.copy(pageTransitionAnimation = null)
        "show_page_slider" -> o.copy(showPageSlider = null)
        "tap_zone_preset" -> o.copy(tapZonePreset = null, customTapZones = null)
        "invert_tap_h" -> o.copy(invertTapZoneHorizontal = null)
        "invert_tap_v" -> o.copy(invertTapZoneVertical = null)
        "show_tap_hints" -> o.copy(showTapZoneOverlayHints = null)
        "tap_cell_0", "tap_cell_1", "tap_cell_2", "tap_cell_3", "tap_cell_4",
        "tap_cell_5", "tap_cell_6", "tap_cell_7", "tap_cell_8",
        -> o.copy(customTapZones = null)
        "swipe_sensitivity" -> o.copy(swipeSensitivity = null)
        "gesture_left_swipe" -> o.copy(gestureLeftSwipeAction = null)
        "gesture_right_swipe" -> o.copy(gestureRightSwipeAction = null)
        "gesture_two_finger_tap" -> o.copy(gestureTwoFingerTapAction = null)
        "long_tap_dialog" -> o.copy(longTapDialogEnabled = null)
        "tap_hold_ms" -> o.copy(tapHoldDurationMs = null)
        "double_tap_zoom" -> o.copy(doubleTapToZoom = null)
        "double_tap_scale" -> o.copy(doubleTapZoomScale = null)
        "zoom_sensitivity" -> o.copy(zoomSensitivity = null)
        "max_zoom_scale" -> o.copy(maxZoomScale = null)
        "show_zoom_controls" -> o.copy(showZoomControlsOverlay = null)
        "show_zoom_pct" -> o.copy(showZoomPercentageIndicator = null)
        "guided_view" -> o.copy(guidedViewEnabled = null)
        "keyboard_wheel" -> o.copy(hardwareKeyboardAndWheelNav = null)
        "show_page_info_bar" -> o.copy(showPageInfoBar = null)
        "info_bar_alpha" -> o.copy(pageInfoBarTransparency = null)
        "show_clock" -> o.copy(showClockInInfoBar = null)
        "show_battery" -> o.copy(showBatteryInInfoBar = null)
        "show_chapter_in_bar" -> o.copy(showChapterTitleInInfoBar = null)
        "background_preset" -> o.copy(backgroundPreset = null)
        "fullscreen_mode" -> o.copy(fullscreenMode = null)
        "draw_cutout" -> o.copy(drawInDisplayCutout = null)
        "keep_screen_on" -> o.copy(keepScreenOn = null)
        "orientation_lock" -> o.copy(orientationLock = null)
        "night_dimming" -> o.copy(nightDimmingEnabled = null)
        "night_dim_strength" -> o.copy(nightDimmingStrength = null)
        "custom_brightness" -> o.copy(customBrightnessEnabled = null)
        "custom_brightness_level" -> o.copy(customBrightnessLevel = null)
        "blue_light_filter" -> o.copy(blueLightFilterStrength = null)
        "high_contrast" -> o.copy(highContrastDisplay = null)
        "crop_mode", "auto_crop_borders" -> o.copy(cropMode = null, autoCropBorders = null)
        "crop_left_pct" -> o.copy(manualCropLeftPct = null)
        "crop_top_pct" -> o.copy(manualCropTopPct = null)
        "crop_right_pct" -> o.copy(manualCropRightPct = null)
        "crop_bottom_pct" -> o.copy(manualCropBottomPct = null)
        "grayscale_filter" -> o.copy(grayscaleFilter = null)
        "invert_colors" -> o.copy(invertPageColors = null)
        "page_contrast_boost" -> o.copy(pageContrastBoost = null)
        "color_temperature_shift" -> o.copy(colorTemperatureShift = null)
        "slice_tall_images" -> o.copy(sliceTallImages = null)
        "tall_slice_height_px" -> o.copy(tallImageSliceHeightPx = null)
        "eink_flash_mode" -> o.copy(einkFlashMode = null)
        "eink_refresh_pages" -> o.copy(einkRefreshIntervalPages = null)
        "reduced_animations" -> o.copy(reducedAnimations = null)
        "static_page_render" -> o.copy(staticPageRender = null)
        "preload_count" -> o.copy(preloadCount = null)
        "preload_prev_count" -> o.copy(preloadPrevCount = null)
        "auto_retry_pages" -> o.copy(autoRetryFailedPages = null)
        "max_page_retries" -> o.copy(maxPageRetryAttempts = null)
        "memory_profile" -> o.copy(memoryProfile = null)
        "use_rgb565" -> o.copy(useRgb565WhenSafe = null)
        "disk_cache_mb" -> o.copy(diskCacheSizeMb = null)
        "auto_clear_low_mem" -> o.copy(autoClearCacheOnLowMemory = null)
        "export_format" -> o.copy(exportFormat = null)
        "export_quality" -> o.copy(exportQuality = null)
        "ocr_script" -> o.copy(ocrScriptCode = null)
        "auto_translate_ocr" -> o.copy(autoTranslateOcr = null)
        "reader_profile_name" -> o.copy(readerProfileName = null)
        else -> o
    }
}
