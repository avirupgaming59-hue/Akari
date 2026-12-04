# Global UI, Search, Gestures and Access Contract

## Existing design to preserve
Akari already documents one canonical 10-category Manga Reader settings system using MangaReaderSettings/MangaReaderOverride and a bottom-anchored ReaderSettingsDrawer in MangaReaderScreen. Novel typography and Anime/Video controls must remain in their respective screens.

## Global Settings
- Preserve the existing More/Settings navigation.
- Show all 19 catalog categories, descriptions, icons, counts and global search.
- Index exact setting label, ID, category, description, aliases and Bengali/English synonyms.
- Results show icon, exact label, category, current value/status and explanation.
- Tapping a result opens the exact editor directly and preserves the back stack.

## Reader routes
- Manga: visible More/gear/settings affordance opens the existing bottom ReaderSettingsDrawer; preserve This Manga → Device → Global scope.
- Novel: NovelReaderScreen → Aa/Typography and More/Settings; values affect prose renderer only.
- Video: AnimePlayerScreen → Player Settings for playback/subtitle/audio/scaling/orientation.
- Downloads/Storage: Library → Downloads/Queue or Settings → Downloads & Storage.
- OCR: Manga Reader → More → Manga OCR Studio/page-region select; Novel Reader → select paragraph → Translate.

## Gestures and swipes
Never make a hidden swipe the only way to access settings. Keep a visible labelled entry point.
1. Paged Manga: horizontal swipes turn pages according to RTL/LTR.
2. Webtoon/long strip: vertical scroll moves content and must not be intercepted as page-turn.
3. Tap zones: editable 3×3 grid with presets/custom actions; optional overlay appears in editor only.
4. Double tap: configured zoom/reset; no conflict with single-tap toolbar visibility.
5. Pinch: focal-point zoom; one-finger drag pans within image bounds while zoomed.
6. Long press page: Page Actions sheet for bookmark/save/export/share/copy/set cover/OCR where supported.
7. Reader drawer: tap visible More/gear to open; swipe up on handle may expand; swipe down collapses/dismisses; horizontal swipe on category strip changes category; vertical scroll in body scrolls options. Do not capture canvas swipes to open settings by default.
8. Preserve Android system Back/edge gestures.
9. Hardware mappings only register while the relevant reader is active and the hardware is supported.
10. Detect gesture conflicts and let the user choose precedence.

## Setting editor
Show exact label, explanation, effective value, scope source, proper control/units/range, preview when possible, dependency/permission notice, Reset and accessibility text. Use Apply/Cancel only for unsafe/destructive changes.

## Monochrome UI
App chrome, navigation, settings, cards, dialogs, toolbars and controls use white #FFFFFF, black #000000, ink #111111 and neutral grays. Thin borders, mostly square geometry, compact spacing, minimal motion. Preserve original Manga/video media colors by default. Grayscale is optional and non-destructive. Physical E-Ink refresh controls require actual E-Ink hardware; LCD/OLED devices receive software E-Ink-inspired UI only.

## Icons if ZIP remains unavailable
Generate original SVG masters from verified specs using category-qualified IDs, category icons, 256×256 canvas, white background and black line art. Convert with supported Android tooling; raw SVG is not automatically an Android Drawable. Keep labels as UI text, not tiny raster artwork. Create category contact sheets and missing/duplicate/resource-name checks.
