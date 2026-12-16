package akari.core.media.catalog

import akari.core.media.MangaReaderCategory
import kotlinx.serialization.Serializable

/**
 * Mandatory 19-Category Drawer architecture for AKARI's 800 Manga Reader Settings (001-800).
 * Preserves canonical order, exact category names, and expected setting counts.
 */
@Serializable
enum class ReaderDrawerCategory(
    val categoryNumber: Int,
    val exactTitle: String,
    val shortTitle: String,
    val description: String,
    val expectedCount: Int,
    val rangeStart: Int,
    val rangeEnd: Int,
    val canonicalGroup: MangaReaderCategory,
    val primaryEditorType: ReaderDedicatedEditorType? = null,
    val defaultHardwareRequirement: HardwareRequirement = HardwareRequirement.NONE,
) {
    READING_SYSTEM_AND_PAGE_LAYOUT(
        categoryNumber = 1,
        exactTitle = "Reading System and Page Layout",
        shortTitle = "Layout",
        description = "Reading direction, reading modes, page pairing, wide-page split, padding, and scaling.",
        expectedCount = 50,
        rangeStart = 1,
        rangeEnd = 50,
        canonicalGroup = MangaReaderCategory.READING_MODES,
        primaryEditorType = ReaderDedicatedEditorType.DOUBLE_PAGE,
    ),
    CHAPTER_AND_READING_PROGRESSION(
        categoryNumber = 2,
        exactTitle = "Chapter and Reading Progression",
        shortTitle = "Chapters",
        description = "Chapter transitions, skipping read/filtered/duplicate chapters, tracking, bookmarks, and history.",
        expectedCount = 50,
        rangeStart = 51,
        rangeEnd = 100,
        canonicalGroup = MangaReaderCategory.CHAPTERS_LOADING,
    ),
    NAVIGATION(
        categoryNumber = 3,
        exactTitle = "Navigation",
        shortTitle = "Navigate",
        description = "Page turn animations, boundary navigation, volume key actions, and scroll stepping.",
        expectedCount = 26,
        rangeStart = 101,
        rangeEnd = 126,
        canonicalGroup = MangaReaderCategory.READING_MODES,
    ),
    TOUCH_AND_GESTURES(
        categoryNumber = 4,
        exactTitle = "Touch and Gestures",
        shortTitle = "Gestures",
        description = "Tap zone presets, 3x3 custom tap grid, swipe thresholds, multi-finger, and long-press actions.",
        expectedCount = 36,
        rangeStart = 127,
        rangeEnd = 162,
        canonicalGroup = MangaReaderCategory.TAP_ZONES,
        primaryEditorType = ReaderDedicatedEditorType.TAP_ZONE_GRID,
    ),
    ZOOM_AND_MAGNIFICATION(
        categoryNumber = 5,
        exactTitle = "Zoom and Magnification",
        shortTitle = "Zoom",
        description = "Double-tap zoom, pinch scale limits, zoom start anchor, panning, and Guided View panels.",
        expectedCount = 60,
        rangeStart = 163,
        rangeEnd = 222,
        canonicalGroup = MangaReaderCategory.SCALING_SIZING,
        primaryEditorType = ReaderDedicatedEditorType.GUIDED_VIEW,
    ),
    KEYBOARD_MOUSE_AND_CONTROLLER(
        categoryNumber = 6,
        exactTitle = "Keyboard, Mouse and Controller",
        shortTitle = "Inputs",
        description = "Hardware keyboard shortcuts, mouse wheel/hover navigation, and gamepad/Bluetooth bindings.",
        expectedCount = 24,
        rangeStart = 223,
        rangeEnd = 246,
        canonicalGroup = MangaReaderCategory.TAP_ZONES,
        defaultHardwareRequirement = HardwareRequirement.GAMEPAD,
    ),
    READER_INTERFACE(
        categoryNumber = 7,
        exactTitle = "Reader Interface",
        shortTitle = "Interface",
        description = "Top/bottom reader chrome, floating page info bar, clock, battery, slider, and HUD timers.",
        expectedCount = 32,
        rangeStart = 247,
        rangeEnd = 278,
        canonicalGroup = MangaReaderCategory.DISPLAY_SYSTEM,
    ),
    DISPLAY_AND_APPEARANCE(
        categoryNumber = 8,
        exactTitle = "Display and Appearance",
        shortTitle = "Display",
        description = "Reader backgrounds, fullscreen cutouts, keep-screen-on, orientation lock, dimming, and blue light.",
        expectedCount = 49,
        rangeStart = 279,
        rangeEnd = 327,
        canonicalGroup = MangaReaderCategory.APPEARANCE,
        primaryEditorType = ReaderDedicatedEditorType.IMAGE_PROCESSING,
    ),
    IMAGE_PROCESSING(
        categoryNumber = 9,
        exactTitle = "Image Processing",
        shortTitle = "Image",
        description = "Non-destructive border cropping, grayscale, color inversion, contrast, temperature, and strip slicing.",
        expectedCount = 53,
        rangeStart = 328,
        rangeEnd = 380,
        canonicalGroup = MangaReaderCategory.CROPPING_MARGINS,
        primaryEditorType = ReaderDedicatedEditorType.CROP_MARGIN,
    ),
    EINK_AND_SCREEN_OPTIMIZATION(
        categoryNumber = 10,
        exactTitle = "E-Ink and Screen Optimization",
        shortTitle = "E-Ink",
        description = "Hardware E-Ink refresh & flash modes, ghosting control, static render, reduced motion, and stylus options.",
        expectedCount = 45,
        rangeStart = 381,
        rangeEnd = 425,
        canonicalGroup = MangaReaderCategory.EINK_ACCESSIBILITY,
        defaultHardwareRequirement = HardwareRequirement.EINK,
    ),
    PAGE_TRANSITIONS_AND_PRELOADING(
        categoryNumber = 11,
        exactTitle = "Page Transitions and Preloading",
        shortTitle = "Preload",
        description = "Forward/backward page preload counts, transition timing, easing curves, and failed-page retries.",
        expectedCount = 20,
        rangeStart = 426,
        rangeEnd = 445,
        canonicalGroup = MangaReaderCategory.CHAPTERS_LOADING,
    ),
    CACHE_AND_PERFORMANCE(
        categoryNumber = 12,
        exactTitle = "Cache and Performance",
        shortTitle = "Cache",
        description = "Adaptive RAM profiles, RGB_565 safe decoding, LruCache & disk limits, and low-memory trim.",
        expectedCount = 48,
        rangeStart = 446,
        rangeEnd = 493,
        canonicalGroup = MangaReaderCategory.MEMORY_PERFORMANCE,
    ),
    DOWNLOADS(
        categoryNumber = 13,
        exactTitle = "Downloads",
        shortTitle = "Downloads",
        description = "Download queue concurrency, Wi-Fi/battery rules, archive packaging, naming, retries, and cleanup.",
        expectedCount = 129,
        rangeStart = 494,
        rangeEnd = 622,
        canonicalGroup = MangaReaderCategory.CHAPTERS_LOADING,
        primaryEditorType = ReaderDedicatedEditorType.DOWNLOAD_RULES,
    ),
    LOCAL_FILES_AND_LIBRARY(
        categoryNumber = 14,
        exactTitle = "Local Files and Library",
        shortTitle = "Local Files",
        description = "SAF folder trees, CBZ/CBR/EPUB/PDF archive scanning, ComicInfo metadata, and cover matching.",
        expectedCount = 38,
        rangeStart = 623,
        rangeEnd = 660,
        canonicalGroup = MangaReaderCategory.CHAPTERS_LOADING,
    ),
    PAGE_EXPORT_AND_ANNOTATION(
        categoryNumber = 15,
        exactTitle = "Page Export and Annotation",
        shortTitle = "Export",
        description = "Collision-safe page export, FileProvider sharing, clipboard copy, cover setting, and non-destructive notes.",
        expectedCount = 33,
        rangeStart = 661,
        rangeEnd = 693,
        canonicalGroup = MangaReaderCategory.TAP_ZONES,
    ),
    OCR_AND_TRANSLATION(
        categoryNumber = 16,
        exactTitle = "OCR and Translation",
        shortTitle = "OCR & AI",
        description = "On-device ML Kit text recognition, vertical script order, glossary lookup, and AI translation.",
        expectedCount = 27,
        rangeStart = 694,
        rangeEnd = 720,
        canonicalGroup = MangaReaderCategory.DISPLAY_SYSTEM,
        primaryEditorType = ReaderDedicatedEditorType.OCR_PIPELINE,
    ),
    FONTS_THEMES_AND_PROFILES(
        categoryNumber = 17,
        exactTitle = "Fonts, Themes and Profiles",
        shortTitle = "Profiles",
        description = "Quick-switch reading profiles, reader typography scale, custom theme accents, and preset backups.",
        expectedCount = 31,
        rangeStart = 721,
        rangeEnd = 751,
        canonicalGroup = MangaReaderCategory.APPEARANCE,
        primaryEditorType = ReaderDedicatedEditorType.THEME_EDITOR,
    ),
    TABLET_AND_DESKTOP(
        categoryNumber = 18,
        exactTitle = "Tablet and Desktop",
        shortTitle = "Tablet",
        description = "Foldable hinge gap awareness, multi-window splits, external display mirroring, and desktop windows.",
        expectedCount = 31,
        rangeStart = 752,
        rangeEnd = 782,
        canonicalGroup = MangaReaderCategory.DOUBLE_PAGE,
        defaultHardwareRequirement = HardwareRequirement.FOLDABLE,
    ),
    CONFIGURATION_AND_CUSTOMIZATION(
        categoryNumber = 19,
        exactTitle = "Configuration and Customization",
        shortTitle = "Config",
        description = "3-scope hierarchy (This Manga > Device > Global), JSON export/import, diagnostics, and full resets.",
        expectedCount = 18,
        rangeStart = 783,
        rangeEnd = 800,
        canonicalGroup = MangaReaderCategory.DISPLAY_SYSTEM,
    ),
}

@Serializable
enum class ReaderImplementationStatus(
    val shortLabel: String,
    val countsAsImplemented: Boolean,
) {
    IMPLEMENTED_AND_TESTED("Implemented", true),
    IMPLEMENTED_BUT_NOT_FULLY_VERIFIED("Wired", true),
    PARTIALLY_IMPLEMENTED("Partial", false),
    UI_ONLY("Preference Only", false),
    BACKEND_ONLY("Engine Ready", false),
    DEPENDENCY_REQUIRED("Needs External", false),
    PERMISSION_REQUIRED("Needs Permission", false),
    NOT_IMPLEMENTED("Planned", false),
}

@Serializable
enum class ReaderSettingControlType {
    TOGGLE,
    CHOICE,
    SLIDER,
    STEPPER,
    TEXT_INPUT,
    EDITOR_ACTION,
    READONLY_STATUS,
}

@Serializable
enum class HardwareRequirement(val label: String) {
    NONE("Standard Device"),
    EINK("E-Ink Display"),
    SPEN_STYLUS("Active Stylus / S-Pen"),
    GAMEPAD("Hardware Gamepad / Controller"),
    FOLDABLE("Foldable Hinge Sensor"),
    EXTERNAL_DISPLAY("External Monitor / HDMI"),
}

@Serializable
enum class ReaderDedicatedEditorType(val title: String) {
    TAP_ZONE_GRID("3x3 Tap Zone Grid Editor"),
    GESTURE_MAP("Gesture Mapping Editor"),
    IMAGE_PROCESSING("Image Filter & Color Matrix"),
    CROP_MARGIN("Crop & Margin Visualizer"),
    DOUBLE_PAGE("Double-Page Spread Preview"),
    GUIDED_VIEW("Zoom & Guided Panel View"),
    THEME_EDITOR("Profiles & Theme Studio"),
    DOWNLOAD_RULES("Download Queue & Naming Rules"),
    OCR_PIPELINE("OCR & Translation Pipeline"),
}

data class ReaderSettingEntry(
    val number: Int,
    val exactName: String,
    val shortDescription: String,
    val drawerCategory: ReaderDrawerCategory,
    val subcategory: String,
    val controlType: ReaderSettingControlType,
    val backingKey: String,
    val implementationStatus: ReaderImplementationStatus,
    val options: List<String> = emptyList(),
    val defaultValue: String = "",
    val rangeMin: Float = 0f,
    val rangeMax: Float = 100f,
    val rangeStep: Float = 1f,
    val unitSuffix: String = "",
    val hardwareRequirement: HardwareRequirement = HardwareRequirement.NONE,
    val searchSynonyms: List<String> = emptyList(),
    val editorType: ReaderDedicatedEditorType? = null,
) {
    val formattedNumber: String get() = number.toString().padStart(3, '0')
    val specId: String get() = "SET-$formattedNumber"
    val canonicalGroup: MangaReaderCategory get() = drawerCategory.canonicalGroup
}

data class DeviceHardwareCapabilities(
    val isEInkDisplay: Boolean = false,
    val einkReason: String = "E-Ink display not detected",
    val hasStylusInput: Boolean = false,
    val hasGamepadConnected: Boolean = false,
    val isFoldableDevice: Boolean = false,
    val hasExternalDisplay: Boolean = false,
) {
    fun availabilityFor(req: HardwareRequirement): Pair<Boolean, String> = when (req) {
        HardwareRequirement.NONE -> true to "Available"
        HardwareRequirement.EINK -> isEInkDisplay to if (isEInkDisplay) einkReason else "Unavailable: E-Ink hardware not detected"
        HardwareRequirement.SPEN_STYLUS -> hasStylusInput to if (hasStylusInput) "Stylus input detected" else "Unavailable: Active stylus not detected"
        HardwareRequirement.GAMEPAD -> hasGamepadConnected to if (hasGamepadConnected) "Controller connected" else "Unavailable: Connect a gamepad"
        HardwareRequirement.FOLDABLE -> isFoldableDevice to if (isFoldableDevice) "Foldable hinge supported" else "Unavailable: Single rigid screen"
        HardwareRequirement.EXTERNAL_DISPLAY -> hasExternalDisplay to if (hasExternalDisplay) "External display connected" else "Unavailable: No external monitor"
    }
}
