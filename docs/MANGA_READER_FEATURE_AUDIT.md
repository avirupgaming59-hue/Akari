# AKARI Unified Manga Reader Feature Audit & Deduplication Matrix

## Overview

AKARI consolidates genuinely distinct Manga Reader capabilities across the 33 registered ecosystems into **one canonical 10-category reader configuration system** (`MangaReaderSettings` / `MangaReaderOverride`) and one unified bottom-anchored **Reader Settings Drawer** inside `MangaReaderScreen`.

No 33-way duplicated menus exist. Anime video controls, Novel prose typography, and companion-server settings remain strictly separated in their respective screens.

---

## Upstream Ecosystem Applicability Across All 33 Registered Ecosystems

| # | Ecosystem | Primary Domain | Manga Reader Contribution to AKARI | Upstream Verification Note |
|---|---|---|---|---|
| 1 | **Mihon** | Manga (Android) | RTL/LTR/Vertical/Webtoon/Gapped, Tap Zones & Inversion, Preload, Double-Tap Zoom, Crop Borders, Color Filters, Cutout, Volume Keys, Chapter Skip & Auto-Retry | `ReaderPreferences.kt`, `ReaderActivity.kt`, `ReaderPreferencesScreen.kt` |
| 2 | **Tachiyomi** | Manga (Android) | Baseline pager modes, Scale types (`FIT_SCREEN`, `FIT_WIDTH`, `FIT_HEIGHT`, `ORIGINAL`, `SMART_FIT`), Transition animations, Custom Brightness, Orientation Lock | Upstream Tachiyomi reader package |
| 3 | **Komikku** | Manga (Android) | Auto Double-Page Spreads, Invert Double Pages, Shift Cover Page (`shiftDoublePageOffset`), Chapter Boundary Spread Isolation, Webtoon Padding, Wide-Page Split | `ReaderPreferences.kt`, `PagerViewer.kt` |
| 4 | **Kotatsu** | Manga (Android) | Double-page on wide screens, Info bar transparency/clock/battery, Page margins, Reduced animations / Static render (E-Ink), Save/Share/Cover actions | `ReaderSettings.kt`, `ReaderActivity.kt`, `TapGridConfig.kt` |
| 5 | **Venera** | Manga/Comics (Flutter) | Swipe sensitivity, Keyboard/Mouse wheel nav, Night dimming overlay, Zoom controls & % badge, Retry/Reload chapter | `reader_settings.dart`, `comic_reading_page.dart` |
| 6 | **VeneraNext** | Manga/Comics (Flutter) | Adaptive memory profile, Tall-strip bounding/slicing | Derived Venera reader pipeline |
| 7 | **Mangayomi** | Manga/Anime (Flutter) | Fit/Scale presets, Crop borders, Grayscale/Invert, Volume key nav, Seamless chapter continuity | `reader_view.dart`, `reader_settings.dart` |
| 8 | **Aidoku** | Manga (iOS/Swift) | Double-page spreads, Reader background presets, Scale modes, Vertical/Paged switches | `ReaderSettingsViewModel.swift` |
| 9 | **Paperback** | Manga (iOS/Swift) | Page margins, Background presets, Orientation lock, Double-page tablet layout | `ReaderSettings.swift` |
| 10 | **Kototoro** | Manga (Android) | Fork of Kotatsu — deduplicated into Kotatsu canonical controls | `ReaderSettings` |
| 11 | **Suwayomi** | Manga Server (JVM) | N/A (Companion web/API client; opens chapters in AKARI's unified Manga Reader) | Server catalog bridge only |
| 12 | **Nyora** | Manga/Light Reader | Deduplicated into canonical Scale/Mode controls | Web/JSON reader feed |
| 13 | **HakuNeko** | Desktop Downloader | Hardware keyboard/wheel inspiration merged into `hardwareKeyboardAndWheelNav` | Desktop downloader |
| 14 | **Cimoc** | Legacy Manga (Android) | Deduplicated into canonical RTL/LTR/Webtoon modes | Legacy catalog adapter |
| 15 | **Houdoku** | Desktop Manga Reader | Keyboard/wheel navigation merged into canonical controls | Desktop reader |
| 16–18 | **Aniyomi, Dantotsu, Dartotsu** | Anime / Multi (Android) | Manga parts deduplicated via Mihon; Anime uses `AnimePlayerScreen` (Media3 ExoPlayer) | Multi-media fork |
| 19–20 | **CloudStream, TVBox, Anymex, Sora, Tsundoku** | Video / Streaming | N/A for Manga Reader (`AnimePlayerScreen` handles playback) | Video player domain |
| 21–24 | **Legado, IReader, LNReader, Shosetsu** | Light Novels (Text/EPUB) | N/A for Manga Reader (`NovelReaderScreen` handles prose & typography) | Novel reader domain |
| 25–33 | **UMA Plugin, Fushi, Usagi, Moku, Manatan, Sumidoku** | Specialized / Companion / Plugin Catalogs | All Manga content opened via these adapters uses AKARI's single unified Manga Reader | Catalog/runtime adapters only |

---

## Canonical 10-Category Deduplication & Verification Matrix

| Canonical Feature ID | Akari Existing Implementation | Source Application | Original Setting Name | Actual Source File / Class | New Feature / Extra Option | Implementation Target | Verification Status |
|---|---|---|---|---|---|---|---|
| `manga.reading_mode` | Basic `RTL`/`LTR`/`WEBTOON` chips | Mihon, Komikku, Kotatsu, Venera | `ReaderMode` (`RTL`, `LTR`, `VERTICAL`, `WEBTOON`, `CONTINUOUS_VERTICAL`) | `MangaReaderSettingsModels.kt` / `MangaReaderScreen.kt` | Adds `VERTICAL_PAGED`, `CONTINUOUS_GAPPED`, `WATERFALL` multi-chapter continuous loading | `MangaReadingMode`, `HorizontalPager`, `VerticalPager`, `LazyColumn` | Implemented & Tested |
| `manga.transition_anim` | Immediate jump | Mihon, Tachiyomi, Venera, Aidoku | `pageTransitions` | `MangaReaderSettingsModels.kt` / `MangaReaderScreen.kt` | `SLIDE`, `NONE` (instant), `CURL_FADE` | `animateScrollToPage` vs `scrollToPage` | Implemented & Tested |
| `manga.swipe_sensitivity` | Default touch | Venera, Kotatsu | `swipeSensitivity` | `MangaReaderSettingsModels.kt` | Configurable `0.5x–2.0x` gesture tuning | `MangaReaderSettings` | Implemented |
| `manga.preload_count` | None | Mihon, Kotatsu, Venera, Mangayomi | `preloadSize` | `MangaReaderScreen.kt` / `MangaHardwareAndCache.kt` | `0–8` pages capped cleanly by `AdaptiveDecodePolicy` | `MangaPageCacheManager` prefetch | Implemented & Tested |
| `manga.double_tap_zoom` | None | Mihon, Komikku, Kotatsu, Paperback | `doubleTapAnimSpeed` / `doubleTapZoom` | `MangaPageViewport.kt` | Double-tap animated zoom (`1.5x–4.0x`), pinch-to-zoom (`maxZoomScale`), pan clamp, `zoomStartPosition` (`AUTO`, `CENTER`, `LEFT`, `RIGHT`), zoom buttons & `%` badge | `InteractiveMangaPageHost` | Implemented |
| `manga.volume_keys` | None | Mihon, Kotatsu, Venera, Mangayomi | `readWithVolumeKeys`, `readWithVolumeKeysInverted` | `MangaGestureAndLayoutEngine.kt` | `volumeKeyNavigation`, `invertVolumeKeys`, plus `hardwareKeyboardAndWheelNav` (DPAD/PageUp/PageDown/Space/Enter) | `MangaHardwareInputHandler` | Implemented & Tested |
| `manga.nav_method` | Tap anywhere toggled chrome | Mihon, Kotatsu | `readWithTappingInverted` / Nav mode | `MangaGestureAndLayoutEngine.kt` | `TAP_AND_SWIPE`, `SWIPE_ONLY`, `TAP_ONLY`, `longTapDialogEnabled` | `MangaNavigationMethod` | Implemented & Tested |
| `manga.scale_type` | Fixed `ContentScale.Fit` | Mihon, Komikku, Kotatsu, Aidoku | `imageScaleType` | `MangaPageViewport.kt` | `FIT_SCREEN`, `FIT_WIDTH`, `FIT_HEIGHT`, `ORIGINAL_SIZE`, `SMART_FIT`, `STRETCH`, plus `webtoonHorizontalPaddingDp`, `webtoonVerticalGapDp` | `MangaScaleType` | Implemented |
| `manga.split_wide_pages` | None | Mihon, Komikku, Kotatsu, Aidoku | `dualPageSplitPaged`, `dualPageSplitWebtoon` | `MangaHardwareAndCache.kt` | Splits wide scans >1.15 aspect ratio respecting `FOLLOW_DIRECTION`, `RTL_RIGHT_FIRST`, `LTR_LEFT_FIRST` | `MangaImagePipeline.splitWidePageIfNeeded` | Implemented & Tested |
| `manga.slice_tall_images` | None | AKARI / VeneraNext | Tall strip texture tiling | `MangaHardwareAndCache.kt` | Safe vertical slicing (`1600px–4096px`) preventing GL texture limit failures | `MangaImagePipeline.sliceTallBitmapIfNeeded` | Implemented & Tested |
| `manga.page_layout` | Single page only | Komikku, Aidoku, Paperback | `dualPageMode`, `dualPageRotateToFit`, `dualPageInvert` | `MangaGestureAndLayoutEngine.kt` | `SINGLE_PAGE`, `DOUBLE_PAGE`, `AUTO_BY_WIDTH`, `invertDoublePages`, `shiftDoublePageOffset` (cover solo), `isolateChapterBoundaryPages` | `MangaDisplayLayoutBuilder.buildDisplayItems` | Implemented & Tested |
| `manga.crop_borders` | None | Mihon, Komikku, Kotatsu, Mangayomi | `cropBorders`, `cropBordersWebtoon` | `MangaHardwareAndCache.kt` | Strictly non-destructive `NONE`, `AUTO_LIGHT`, `AUTO_AGGRESSIVE`, `MANUAL` (`L/T/R/B %`) + `pageMarginDp` | `MangaImagePipeline.computeNonDestructiveCropRect` | Implemented & Tested |
| `manga.tap_zones` | Full-box toggle only | Mihon, Komikku, Kotatsu, Venera | `navigationModePager`, `tapZones` | `MangaGestureAndLayoutEngine.kt` / `ReaderSettingsCategoryPanels.kt` | Presets (`DEFAULT`, `L_SHAPED`, `KINDLE`, `EDGE`, `RIGHT_AND_LEFT`, `DISABLED`), interactive 3x3 custom editor, H/V inversion, `showTapZoneOverlayHints` | `MangaTapZoneEngine.resolveAction` | Implemented & Tested |
| `manga.background` | Surface theme only | Mihon, Kotatsu, Aidoku, Paperback | `readerTheme` | `MangaPageViewport.kt` | `BLACK`, `DARK_GRAY`, `WHITE`, `WARM_SEPIA`, `SYSTEM_DYNAMIC` | `rememberReaderBackgroundColor` | Implemented |
| `manga.night_dimming` | None | Venera, Kotatsu, Mihon | Night dim / dark filter | `MangaReaderScreen.kt` | In-app black/warm alpha scrim (`0–85%`), never alters system `Settings.System` | `ReaderScreen` overlay scrim | Implemented |
| `manga.color_filters` | None | Mihon, Komikku, Mangayomi | `grayscale`, `invertedColors` | `MangaHardwareAndCache.kt` | Non-destructive GPU `ColorMatrix` filter for `grayscaleFilter`, `invertPageColors`, `highContrastDisplay` | `MangaImagePipeline.buildPageColorFilter` | Implemented |
| `manga.custom_brightness` | None | Mihon, Kotatsu, Mangayomi | `customBrightness`, `customBrightnessValue` | `MangaReaderScreen.kt` | Window `screenBrightness` attribute override scoped cleanly to active reader lifecycle | `WindowManager.LayoutParams` | Implemented |
| `manga.fullscreen_cutout` | Standard Scaffold | Mihon, Komikku, Kotatsu | `fullscreen`, `cutoutShort`, `keepScreenOn`, `orientationType` | `MangaReaderScreen.kt` | Transient immersive system bars, display cutout `SHORT_EDGES`, `FLAG_KEEP_SCREEN_ON`, `FREE`/`PORTRAIT`/`LANDSCAPE`/`LOCKED_CURRENT`, floating `ReaderPageInfoBar` (alpha, clock, battery) | `WindowInsetsControllerCompat`, `ReaderPageInfoBar` | Implemented |
| `manga.chapter_continuity` | Single chapter only | Mihon, Komikku, Mangayomi | `skipRead`, `skipFiltered`, `skipDupe`, `alwaysShowChapterTransition` | `MangaGestureAndLayoutEngine.kt` / `MangaReaderScreen.kt` | Multi-chapter Waterfall bundles, `seamlessChapterTransition`, `chapterTransitionPrompt`, skip filters, `autoRetryFailedPages` | `MangaDisplayLayoutBuilder.filterChaptersForContinuity` | Implemented & Tested |
| `manga.memory_profile` | Direct `ARGB_8888` decode | AKARI, Kotatsu, VeneraNext | Memory budget & RGB565 | `MangaHardwareAndCache.kt` / `AkariApplication.kt` | **Adaptive** default (`ADAPTIVE`, `LOW`, `BALANCED`, `HIGH_QUALITY`), `inSampleSize` downsampling, alpha-safe `RGB_565`, bounded `LruCache`, `ComponentCallbacks2` (`onTrimMemory`) | `AdaptiveMemoryBudget`, `MangaPageCacheManager` | Implemented & Tested |
| `manga.eink_hardware` | None | Kotatsu, Komikku | `eInkMode` / `eInkRefresh` | `MangaHardwareAndCache.kt` / `ReaderSettingsCategoryPanels.kt` | Genuine hardware detector (`EInkHardwareDetector`); hides/disables E-Ink refresh interval & flash controls on standard OLED/LCD with `"E-Ink display not detected"` while keeping `reducedAnimations`, `staticPageRender`, `highContrastDisplay` active | `EInkHardwareDetector` | Implemented & Tested |
| `manga.page_actions` | None | Mihon, Komikku, Kotatsu | `Set as cover`, `Save`, `Share`, `Copy` | `MangaPageActions.kt` / `MangaPageViewport.kt` | Long-press Page Actions sheet: collision-safe `MediaStore` / SAF PNG export (`buildUniqueFileName`), `FileProvider` Share & Clipboard Copy, Set as Cover (`filesDir/covers/`), Refresh/Retry | `MangaPageActions` | Implemented & Tested |
| `manga.scopes` | Global `defaultMangaDirection` only | Mihon, Kotatsu | Global + Per-series overrides | `MangaReaderSettingsRepository.kt` / `AkariDatabase.kt` (v4) | 3-scope hierarchy (`This Manga > Device Override > Global Default`), Room `manga_reader_overrides` (`MIGRATION_3_4`), DataStore JSON prefs, `"Reset"` for Manga/Device | `resolveMangaReaderSettings` | Implemented & Tested |
