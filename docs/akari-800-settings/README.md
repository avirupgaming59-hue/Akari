# Akari — 800 Setting Engineering Specifications

This directory replaces dependence on a single large ZIP. Each of 19 categories has its own specification file. Every setting entry includes purpose, control type, UI route, search behavior, persistence and verification rules.

## Archive state
The GitHub Contents API lookup for `Akari_Universal_Manga_800_Settings_Icons_v2.zip` at the repository root on `main` returned HTTP 404 during this work. The file was already absent at that path, so no deletion commit was made. Do not claim the ZIP was extracted or its binary icons integrated. These docs reproduce the 800 numbered labels previously supplied in this conversation; they are specifications, not proof of existing functionality or archive contents.

## Validated catalogue
- Categories: 19
- Settings: 800
- Category counts: 50, 50, 26, 36, 60, 24, 32, 49, 53, 45, 20, 48, 129, 38, 33, 27, 31, 31, 18

## Category files
- [Reading System and Page Layout](categories/01-reading-system-page-layout.md) — 1-50 (50)
- [Chapter and Reading Progression](categories/02-chapter-reading-progression.md) — 51-100 (50)
- [Navigation](categories/03-navigation.md) — 101-126 (26)
- [Touch and Gestures](categories/04-touch-gestures.md) — 127-162 (36)
- [Zoom and Magnification](categories/05-zoom-magnification.md) — 163-222 (60)
- [Keyboard, Mouse and Controller](categories/06-keyboard-mouse-controller.md) — 223-246 (24)
- [Reader Interface](categories/07-reader-interface.md) — 247-278 (32)
- [Display and Appearance](categories/08-display-appearance.md) — 279-327 (49)
- [Image Processing](categories/09-image-processing.md) — 328-380 (53)
- [E-Ink and Screen Optimization](categories/10-eink-screen-optimization.md) — 381-425 (45)
- [Page Transitions and Preloading](categories/11-transitions-preloading.md) — 426-445 (20)
- [Cache and Performance](categories/12-cache-performance.md) — 446-493 (48)
- [Downloads](categories/13-downloads.md) — 494-622 (129)
- [Local Files and Library](categories/14-local-files-library.md) — 623-660 (38)
- [Page Export and Annotation](categories/15-page-export-annotation.md) — 661-693 (33)
- [OCR and Translation](categories/16-ocr-translation.md) — 694-720 (27)
- [Fonts, Themes and Profiles](categories/17-fonts-themes-profiles.md) — 721-751 (31)
- [Tablet and Desktop](categories/18-tablet-desktop.md) — 752-782 (31)
- [Configuration and Customization](categories/19-configuration-customization.md) — 783-800 (18)

## Additional guidance
- [UI, search, gestures and access](UI-SEARCH-GESTURE-ACCESS.md)
- [TITAN-10 implementation](TITAN-10-IMPLEMENTATION.md)

## Existing architecture to preserve
The repository documents one canonical 10-category Manga Reader settings system using MangaReaderSettings/MangaReaderOverride and a bottom-anchored ReaderSettingsDrawer in MangaReaderScreen. Novel typography and Anime/Video controls remain in their own screens. Inspect current docs/MANGA_READER_FEATURE_AUDIT.md and current source files including MangaReaderSettingsModels.kt, MangaReaderSettingsRepository.kt, ReaderSettingsDrawer.kt and MangaReaderScreen.kt. Do not create a competing second Manga settings engine.
