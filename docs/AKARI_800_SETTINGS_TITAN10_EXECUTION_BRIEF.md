# AKARI — 800-Setting Functional Specification & TITAN-10 Execution Brief

**Target repository:** `avirupgaming59-hue/Akari`  
**Target branch:** `main`  
**Product identity:** Akari is a Manga + Novel/Light Novel + Anime/Video reading application. It is not a coding app.  
**Compatibility baseline:** Android 11 / API 30 and newer, subject to the project's actual min/target SDK configuration.  
**Design baseline:** compact, square/minimally rounded, monochrome/E-Ink-inspired application chrome; preserve original manga/anime artwork colors unless the user explicitly enables a reader filter. No Voice AI feature.

---

## 0. Mission and non-negotiable rules

Implement and deeply verify a coherent catalog of **800 genuinely distinct, useful settings** across Akari's Manga, Novel, Anime/Video, Library, Downloads, Sources/Extensions, Storage/Backup, Accessibility, Privacy/Security, Notifications, Appearance, and application behavior.

Do not use, recreate, require, or wait for the deleted ZIP archive. The specification and implementation must be generated from the checked-out Akari source tree, current architecture, existing documentation, and verified upstream feature references already present in the repository.

Do not invent 800 arbitrary toggles to hit a number. First inventory all existing settings and all distinct candidate capabilities. Deduplicate semantically equivalent controls. If the repository and verified upstream references do not justify 800 meaningful settings, report the evidence and the honest count; do not pad the catalog. The requested target remains 800, and the task is not complete until the catalog has 800 distinct, individually documented entries or a clear evidence-based blocker is recorded.

Never replace or redesign the main Akari UI wholesale. Preserve existing navigation, reader behavior, source ecosystem integration, and working features. Add settings in their proper existing screens and contextual surfaces. Do not create 33 duplicate settings menus for 33 ecosystems: ecosystem adapters should map to canonical Akari controls.

Every setting must be real. No decorative switches, fake sliders, placeholder rows, dead search results, or controls that only update temporary UI state. A setting is complete only when its value is validated, persisted, restored, applied to the correct runtime behavior, and covered by tests.

---

## 1. First inspect the actual repository — do not assume

Before editing, inspect the live `main` branch and record the exact current commit. Inspect at minimum:

- `settings.gradle.kts`, root and module Gradle files, app manifest, min/target SDK, Compose/navigation architecture.
- `core/media-contract/src/main/kotlin/akari/core/media/MangaReaderSettingsModels.kt`
- `core/database/src/main/kotlin/akari/core/database/MangaReaderSettingsRepository.kt`
- `feature/readers/src/main/kotlin/akari/feature/readers/ReaderSettingsDrawer.kt`
- `feature/readers/src/main/kotlin/akari/feature/readers/MangaReaderScreen.kt`
- `docs/MANGA_READER_FEATURE_AUDIT.md`
- `source-api/src/main/kotlin/eu/kanade/tachiyomi/source/universal/AkariUniversalSettings.kt`
- Existing Novel reader, Anime/Video player, Settings, Library, Downloads, Extension Manager, backup, privacy, accessibility, and navigation modules.
- Existing tests, migrations, preference/DataStore/Room repositories, design system, icon resources, and UI test tags.

Some paths may differ or be stale. Search the current branch and use the actual source of truth. Do not assume a class exists just because it is named here. Do not edit files under `.branch-imports/` as if they were the active app unless the build configuration proves that they are active source sets.

Create a repository inventory showing each existing setting, its model/property, screen, persistence layer, runtime consumer, and test. Identify duplicate settings, settings that are defined but not wired, and controls that are currently only partially implemented.

---

## 2. Setting discovery and user interaction contract

The user must be able to discover settings without guessing hidden gestures. Inspect the actual UI and implement a consistent, discoverable interaction model.

### 2.1 Manga reader contextual settings

The repository already documents a unified, bottom-anchored Reader Settings Drawer in the Manga reader. Preserve and verify this interaction.

- While a manga chapter is open, expose a clearly identifiable **Reader Settings** control in the reader's visible controls/toolbar or overflow menu.
- Activating it opens the bottom-anchored settings drawer. Do not require an undocumented swipe to find it.
- The drawer has a compact header, close action, category tabs that can be horizontally scrolled, and a vertically scrollable category body.
- The drawer must consume its own touch events so a tap or drag inside it does not accidentally turn a manga page.
- A visible drag handle may support dragging upward to expand and downward to collapse/dismiss. Keep the gesture threshold predictable and provide a close button and Android Back handling as alternatives.
- Tapping a category tab opens that category. Preserve selected category while the drawer remains open.
- Each setting row has a concise title, one-line explanation, current value/control, and optional info/help affordance. More detailed explanation opens on demand rather than filling the compact drawer with paragraphs.
- Provide an explicit scope selector where supported: **This Manga → Device → Global**. Explain which scope is being edited. Do not silently write a per-manga value into global settings.
- Include reset for the current scope and a clear confirmation when reset would discard customized values.
- Search must be reachable from the drawer. Search by setting name, synonym, category, description, and stable ID. A result opens the owning category and focuses/highlights the setting.
- Do not make horizontal category tabs the only way to discover settings; provide search and an accessible category list/index.

### 2.2 Novel reader settings

Open the Novel reader's own settings from its reader toolbar/overflow or a clearly labeled reader-settings action. Do not route prose typography controls into Manga settings.

Inspect and document the actual gestures and navigation. If the novel reader uses a bottom sheet, keep it consistent with the Manga reader's compact design while retaining Novel-specific controls. Typography settings should preview safely and apply to the rendered text: font family, size, line height, paragraph spacing, margins, alignment, reading/scroll mode, paging controls, and any other verified feature. Bengali and other Unicode text must remain readable and must not be clipped.

### 2.3 Anime/Video player settings

Open video settings from the player's visible settings/overflow control. Keep playback controls separate from Manga and Novel settings. Any resize, subtitle, decoder, playback speed, screen, or episode-continuity option must affect the actual player pipeline. Do not show decoder choices that are unsupported by the current device/player implementation.

### 2.4 Global Settings and contextual settings

Global app settings belong in the existing Settings destinations. Context-specific controls belong in the relevant reader/player/source screen. Avoid putting all 800 controls into one enormous page.

Use a shared settings registry/search index so a global search can find settings across domains. Search results must show the domain and destination, then navigate to the real owning screen. A setting may appear as a contextual shortcut in more than one place, but it must have one canonical ID, one source of truth, and clearly defined scope.

### 2.5 Gesture and navigation discoverability

Create a **Settings Discovery & Gesture Map** in the repository. For every settings surface, document:
- Starting screen and exact navigation route.
- Visible button/icon/label used to open it.
- Tap sequence.
- Supported swipe/drag gestures, direction, and result.
- Whether Android Back, keyboard, mouse, DPAD, or accessibility actions can perform the same operation.
- How to close/collapse the surface.
- How to reach the same option through global search.
- What happens when the user is in a chapter, novel page, video playback, library, downloads, or extension screen.

Do not invent gestures. Verify each gesture against actual code and UI tests. Every hidden/advanced action must also have a visible alternative.

### 2.6 Search behavior

Implement real settings search:
- Match canonical ID, displayed title, aliases/synonyms, category, domain, and explanatory text.
- Case-insensitive; normalize whitespace and punctuation.
- Support English names and useful aliases where the app supports them. Do not claim Bengali full-text search unless it is actually implemented and tested.
- Show a useful empty state and clear-query action.
- Selecting a result navigates to the owning screen/category and highlights the exact setting.
- Search must not expose settings that are unavailable for the current device/context as if they were active. Explain unavailable/unsupported states.

---

## 3. Canonical 800-setting catalog — required fields for every entry

Create a typed, stable catalog. Each entry must include:

1. Stable unique ID, namespaced by domain, e.g. `manga.reading_mode`.
2. Display title.
3. Short summary (what it changes).
4. Full explanation (what happens internally and what the user sees).
5. Domain and category.
6. Owning screen and exact navigation route.
7. Entry point: toolbar button, overflow item, global Settings section, contextual drawer, or search result.
8. Gesture/navigation instructions: exact tap/swipe/drag sequence and alternatives.
9. Search keywords and aliases.
10. Control type: switch, slider, segmented choice, dropdown, action, text input, color choice, or advanced dialog.
11. Default value and allowed values/range, grounded in the model.
12. Scope: global, device, per-manga/per-series, per-novel, per-source, per-player, or other justified scope.
13. Persistence key/model/repository and migration behavior.
14. Runtime consumer: exact class/function/pipeline that applies the value.
15. Dependencies/conflicts and capability checks.
16. Permission/hardware/network requirements, if any.
17. Performance/RAM/storage impact and safe defaults.
18. Accessibility behavior and keyboard/mouse/DPAD support where relevant.
19. Reset behavior.
20. Test references: unit, repository, migration, UI, and runtime test.
21. Status: implemented & tested, implemented but not fully verified, partially implemented, planned, or unsupported. Never label planned as implemented.

The catalog must reject duplicate IDs, duplicate semantic controls, missing routes, missing persistence, missing runtime consumers, invalid ranges, and settings with no test plan. Use stable IDs; do not use display text as a persistence key.

---

## 4. Domain boundaries and existing implementation anchors

### 4.1 Manga

The current source already defines a canonical 10-category model. Preserve and extend it instead of replacing it:

1. Reading Modes & Navigation
2. Scaling & Sizing
3. Double Page
4. Cropping & Margins
5. Tap Zones & Controls
6. Appearance & Background
7. Display & System
8. Chapters & Loading
9. Memory & Cache
10. E-Ink & Accessibility

Existing model concepts include reading mode (RTL/LTR/vertical/webtoon/gapped/waterfall), transitions, swipe sensitivity, preload, double-tap zoom, pinch zoom, keyboard/volume navigation, scale type, webtoon spacing, wide-page splitting, tall-image slicing, single/double-page layout, cover-page offset, chapter-boundary isolation, non-destructive crop modes, custom 3x3 tap zones, background presets, night dimming, grayscale/invert filters, brightness, fullscreen/cutout/orientation, page info bar, chapter continuity/retry, adaptive memory profile, RGB565 safety, disk cache, reduced motion, static render, high contrast, and E-Ink capability/refresh controls.

Do not simply clone the same settings under different names. Add only genuinely distinct controls supported by a clear implementation and user benefit. Cropping must remain non-destructive. E-Ink hardware-only controls must be unavailable with an accurate explanation on normal OLED/LCD devices; generic reduced motion/high contrast can remain available. Never force grayscale on manga artwork by default.

Manga scope precedence must be explicit and tested: per-Manga override, then Device override, then Global default (or the actual repository's documented precedence). Reset one scope without erasing others.

### 4.2 Novel / Light Novel

Keep prose reading separate from Manga page controls. Current universal settings model includes scroll mode, font family, font size, line spacing, paragraph spacing, horizontal/vertical margins, justified alignment, keep-screen-on, and volume-key paging. Inspect the real NovelReaderScreen and add only verified, distinct capabilities such as chapter navigation, text rendering, encoding/decoder behavior, reading progress, bookmarks, table of contents, and import format handling when supported by the codebase.

### 4.3 Anime / Video

Current universal model includes resize mode, decoder preference, playback speed, remembered position, auto-next, opening/ending skip, subtitle language/enabled, and keep-screen-on. Verify each against the actual Media3/player implementation. Do not offer software/hardware decoder modes if the underlying player does not expose or honor them.

### 4.4 App-wide domains

Inspect existing implementations before adding anything in:
- Library and collection organization.
- Download queue, concurrency, retries, storage location, and SD/SAF access.
- Source/extension repository trust, compatibility, installation, updates, and permissions.
- Backup/restore, encryption, retention, and recovery.
- Privacy, app lock, biometric capability, and data handling.
- Notifications and background work.
- Appearance, compact layout, AMOLED/E-Ink-inspired chrome, and accessibility.
- Network/cache behavior and offline reading.
- Reading history, progress, bookmarks, and statistics.

Security-sensitive defaults must remain safe. Imported settings must never silently enable untrusted repositories or third-party code execution. Keep any age/content safeguards and platform restrictions intact.

---

## 5. 800 entries: how to reach the target honestly

Build a candidate matrix from:
- Existing Akari models and UI.
- Existing repository audit documents and tests.
- Distinct, verifiable upstream reader/player/app capabilities already cited in the repository.
- Real app-level capabilities supported by current architecture.

Then:
1. Normalize names and meanings.
2. Deduplicate controls that produce the same runtime effect.
3. Separate genuinely different scopes only where user behavior requires it.
4. Split compound controls only when each sub-control has an independently meaningful effect.
5. Exclude source-specific implementation details that should be handled by an adapter rather than exposed as a user setting.
6. Exclude meaningless toggles, duplicate aliases, unsupported hardware controls, developer-only flags, and fake options.
7. Record the origin/evidence for each imported capability.
8. Count unique canonical IDs programmatically and assert exactly 800 before calling the catalog complete.

Do not inflate the count by creating 800 icon variants, 800 ecosystem duplicates, or separate entries for every possible value of one slider. The count refers to 800 distinct setting controls, not enum values, labels, icons, or aliases.

If 800 legitimate settings are not supported by the available evidence, stop and report the actual count with a gap analysis rather than fabricating controls. Ask for additional scope only if required; do not silently pad.

---

## 6. UI and visual requirements

- Compact, dense but readable settings rows; small typography hierarchy and minimal wasted vertical space.
- Square or nearly square surfaces; avoid oversized rounded cards and giant headers.
- Monochrome app chrome using black, white, and neutral grays. Preserve the original colors of manga/anime images and video artwork.
- Use consistent icons from existing project resources/design system. Do not generate hundreds of unrelated decorative icons as a substitute for clear labels.
- Show an icon, title, short description, and actual current value. Use a help/details affordance for long explanations.
- Use lazy lists and category-level loading; never instantiate/render all 800 rows at once.
- Keep the reader usable while settings load. Avoid decoding hundreds of PNGs/bitmaps into RAM.
- Respect font scaling, screen readers, contrast, touch target minimums, keyboard/mouse, and Android Back.
- On small screens, category navigation must remain usable and searchable.

---

## 7. Architecture and runtime wiring

Follow existing architecture; do not create a parallel settings system if the repository already has a canonical repository.

Expected responsibilities:
- Canonical typed registry/catalog with stable IDs and metadata.
- Domain-specific models and validators.
- Persistence through the existing DataStore/Room/repository mechanisms.
- Explicit scope resolution and override precedence.
- UI renderer selected by setting control type.
- Runtime adapters/consumers that apply changes to the actual reader/player/app behavior.
- Capability/permission checks and unavailable-state explanation.
- Migration from existing preferences without losing user values.
- Search index and route resolver.
- Reset, import/export, and restore validation where supported.
- Instrumentation and unit tests.

Avoid a single giant Kotlin file or a single giant composable. Keep domain ownership clear. Use lazy UI. Do not add dependencies without checking version compatibility and Android 11 support.

---

## 8. TITAN-10 — mandatory development and deep-verification workflow

Execute all ten stages in order. Maintain a status log in the repository and update it after each stage.

### TITAN-01 — Repository and baseline audit
Record commit, branch, module graph, SDK/JDK/Gradle/AGP versions, build commands, current tests, existing settings, current UI routes, known failures. Make no feature edits before baseline inspection.

### TITAN-02 — Archive-free evidence and settings inventory
Confirm the deleted ZIP is not needed. Inspect active source files and docs. Build a complete inventory of existing settings and candidate features. Record origin and duplicate analysis.

### TITAN-03 — UX route and gesture specification
Map every settings domain to its real screen, entry point, route, tap/swipe/drag behavior, search route, close/back behavior, and accessibility alternatives. Verify with source and UI tests.

### TITAN-04 — Canonical 800 catalog and validation
Create stable IDs and complete metadata for every entry. Run duplicate, missing-field, unsupported-control, invalid-range, route, persistence, runtime-consumer, and count checks. Do not mark 800 complete unless exactly 800 valid unique entries exist.

### TITAN-05 — Architecture and persistence
Implement/extend models, repositories, scopes, validation, migrations, search index, and capability checks. Preserve current user settings. Add migration and serialization tests.

### TITAN-06 — UI implementation
Implement compact contextual settings surfaces and global search. Ensure each result navigates to the correct screen/category/setting. Keep Manga, Novel, and Video domains separate.

### TITAN-07 — Runtime integration
Wire every setting to real behavior. Verify changes apply immediately or at the documented lifecycle point. Ensure settings survive app restart and restore.

### TITAN-08 — Test and compatibility pass
Run unit tests, repository tests, migration tests, Compose/UI tests, lint/static analysis, and debug compilation. Verify Android 11/API 30 behavior and current project SDK range. Test low-memory behavior and unavailable hardware states.

### TITAN-09 — Defect repair and regression audit
Fix failures at root cause. Re-run the failing test and the relevant full suite. Check that original navigation, manga page rendering, novel typography, video playback, extension loading, and settings persistence have not regressed.

### TITAN-10 — Final independent verification and report
Run a clean build and full relevant test suite. Produce:
- Exact 800-setting count and unique-ID proof (or honest blocker).
- Domain/category counts.
- A per-setting status report.
- Settings Discovery & Gesture Map.
- Route/search verification.
- Persistence/migration proof.
- Runtime consumer and test mapping.
- Android 11 compatibility evidence.
- Known limitations and unverified items.
- Changed-file list and commit SHA.

Do not claim success from source edits alone. Build/test output is required. Do not publish the app or make the repository public. Do not create a new branch unless explicitly instructed.

---

## 9. Completion gate

The task is complete only when:
- ZIP is not required anywhere in the workflow.
- All settings have stable IDs and complete explanations.
- Every setting can be found through its documented screen or search.
- Every gesture/route is documented and tested.
- Every implemented control persists and changes real runtime behavior.
- Unsupported controls are disabled/hidden with a reason.
- No duplicate or fake settings remain.
- Manga, Novel, and Video settings are correctly separated.
- Existing Akari UI and core reading behavior are preserved.
- TITAN-10 final evidence is available.

Start with TITAN-01 now. Do not jump to mass UI generation before repository inspection.
