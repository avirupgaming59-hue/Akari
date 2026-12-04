# AKARI — RUN ALL 800 SETTINGS TOGETHER
## TITAN-10 / Complete Functional Implementation Mission for Google AI Studio

**Repository:** avirupgaming59-hue/Akari  
**Branch:** main  
**Specification root:** docs/akari-800-settings/  
**Deep-dive index:** docs/akari-800-settings/deep-dive/INDEX.md

---

# 0. EXECUTION AUTHORITY — ONE COMPLETE TASK, NO PHASE-BY-PHASE APPROVAL

You are the principal Android architect, Kotlin engineer, Compose UI engineer, reader-engine engineer, persistence engineer, performance engineer, security reviewer and QA lead for the existing Akari application.

The owner authorizes you to inspect and modify the actual existing project, add/update necessary source/resources/tests, install justified compatible dependencies, generate required icons, implement the whole 800-setting catalogue and perform full verification.

**The requested scope is all 800 settings in one complete implementation mission.**

Do not implement only a sample, first category, prototype, settings landing screen, documentation, or a small MVP and then stop. Do not ask the owner to approve every category or internal batch. Do not pause after TITAN-10 Stage 1, Stage 2, or any intermediate stage to request another prompt. Work autonomously through all ten stages in the same task.

You may internally divide coding into safe, reviewable batches to avoid context, memory or build-tool limits, but these are implementation mechanics only. Continue automatically until the complete 800-entry scope has been implemented or until a genuine external blocker prevents a specific part. Do not wait for user confirmation between batches.

Do not claim all 800 are functional unless code, tests and runtime evidence support that claim. For technically unsupported items, implement the available honest state and record the exact dependency/permission/platform restriction. Never use fake switches or placeholder actions to inflate completion.

---

# 1. READ THE COMPLETE SOURCE OF TRUTH FIRST

Read all files in these locations:

1. docs/akari-800-settings/README.md
2. docs/akari-800-settings/UI-SEARCH-GESTURE-ACCESS.md
3. docs/akari-800-settings/TITAN-10-IMPLEMENTATION.md
4. docs/akari-800-settings/categories/ — all 19 category files
5. docs/akari-800-settings/deep-dive/INDEX.md
6. docs/akari-800-settings/deep-dive/ — all 19 detailed category files

The category files define 800 catalogue labels and groupings. The deep-dive files define per-setting behavior, opening path, interaction, control type, runtime owner, persistence, search, dependencies and acceptance tests.

Verify:
- Exactly 19 category groups.
- Exactly 800 setting entries.
- Every entry has one stable specification ID.
- No entry is silently omitted.
- Category totals are 50, 50, 26, 36, 60, 24, 32, 49, 53, 45, 20, 48, 129, 38, 33, 27, 31, 31 and 18.
- IDs, names and category relationships are internally consistent.

**Archive provenance:** The old ZIP archive is not required to begin this specification-driven implementation. Do not claim its PNG/SVG files or manifest were read or integrated if they are unavailable. Original icon assets can be generated from the catalogue. If the original archive later becomes accessible, reconcile its actual manifest and asset names without discarding the specification work.

---

# 2. UNDERSTAND THE EXISTING AKARI APPLICATION — DO NOT REPLACE IT

Akari is a Manga, Novel and Anime/Video reading application. Preserve that identity.

Inspect current main-branch source before coding. Verify actual paths instead of trusting stale snapshots or old reports.

Inspect the existing:
- Gradle root and module structure.
- Android manifest, package/namespace and minimum SDK.
- Main navigation and More/Settings destinations.
- MangaReaderScreen and existing reader engine.
- MangaReaderSettingsModels.kt.
- MangaReaderSettingsRepository.kt.
- ReaderSettingsDrawer.kt.
- Manga gesture, layout, viewport, image/cache and page-action subsystems.
- NovelReaderScreen and text-rendering model.
- AnimePlayerScreen and actual playback engine.
- Download queue/manager and storage abstractions.
- Local-file import and SAF handling.
- OCR and translation provider abstractions.
- Database schemas, DataStore/preferences, migrations and backup.
- Existing icon/resource pipelines.
- Existing tests, Gradle tasks and CI configuration.

## Critical existing Manga Reader architecture

The repository already documents one canonical 10-category Manga Reader settings system using MangaReaderSettings / MangaReaderOverride and a bottom-anchored ReaderSettingsDrawer inside MangaReaderScreen.

Preserve and extend that implementation.

The 19 catalogue categories are a complete discovery/documentation taxonomy. They must not become a second competing Manga settings engine. Map the 19 groups into the appropriate existing 10 canonical Manga Reader categories where the setting belongs to Manga Reader.

Do not duplicate persistence, duplicate controls or conflicting state for aliases. Preserve all 800 catalogue entries and IDs while mapping semantically equivalent entries to one canonical underlying behavior when appropriate.

Novel typography belongs in NovelReaderScreen. Anime/Video playback controls belong in AnimePlayerScreen. Download and local-storage controls belong in their dedicated screens/managers. Device/window settings belong in the device/layout settings domain.

---

# 3. THE 800-SETTING UI — EXACTLY HOW USERS FIND AND OPEN OPTIONS

## 3.1 Global settings home

Preserve the existing navigation structure. Use the existing More/Settings destination or the correct current equivalent.

The global Settings screen must show:
- Search field at the top.
- All 19 catalogue categories with category icons.
- Category name, short description and entry count.
- A compact readable list/grid of settings.
- Current value/status on each setting row.
- An obvious affordance showing that a row can be opened.
- Search results and recent/favourite entries only if they fit the existing architecture.

A setting row is not just a decorative label. Tapping it must open the correct detail editor or invoke the real action.

## 3.2 Global Settings Search

Search must index:
- Exact English setting name.
- Stable specification ID.
- Category name.
- Short and full description.
- Synonyms and common alternative terms.
- Bengali and English search phrases.
- Existing aliases from older setting names where applicable.

Examples of Bengali search intent include “পেজ”, “পৃষ্ঠা”, “ডান থেকে বামে”, “বাম থেকে ডানে”, “সোয়াইপ”, “ট্যাপ”, “জুম”, “ডাউনলোড”, “ক্যাশ”, “ফন্ট”, “অনুবাদ”, “OCR”, “ব্যাকআপ” and “স্ক্রিন”, mapped to matching catalogue terms.

A result must show the setting icon, exact label, category, short explanation and effective current value/status.

**When the user taps a search result, open that exact setting editor directly and focus/highlight its control. Do not merely open the category list.** Preserve Back stack so Back returns to the search results and previous query.

## 3.3 Manga Reader — opening its settings drawer

Inside MangaReaderScreen:
1. Keep a visible More/gear/Settings affordance in the reader chrome.
2. Tapping it opens the existing bottom-anchored ReaderSettingsDrawer.
3. The drawer presents the canonical Manga Reader categories as horizontally scrollable category tabs.
4. Tapping a category tab changes the category content.
5. Vertical scrolling inside the drawer scrolls the option list.
6. Tapping a setting row opens its detail editor.
7. The drawer can expand by swiping upward on its handle/content if the existing sheet behavior supports it.
8. Swiping downward on the handle/content collapses/dismisses it.
9. Horizontal swipes on the category strip switch categories.
10. Do not capture a normal manga-page swipe as a command to open Settings.
11. Preserve the current scope precedence: This Manga → Device → Global.

Never make a hidden swipe the only way to open the Reader Settings drawer.

## 3.4 Touch and Tap Zone editor

The Tap Zone editor must include:
- An interactive 3×3 grid preview.
- A visible label for each cell: top-left, top-center, top-right, center-left, center, center-right, bottom-left, bottom-center, bottom-right.
- A per-cell action picker.
- Presets such as Default, L-Shaped, Kindle-style, Edge and Disabled when supported.
- Horizontal/vertical inversion controls where meaningful.
- A preview/test mode.
- Reset to preset/default.
- Conflict detection for overlapping actions.

User flow: visible More/gear → Reader Settings → Touch & Gestures → Tap Zone Editor → tap one of 9 cells → choose a real command → preview the cell → save.

A tap action must not trigger while pinch, zoom-pan or active scrolling is underway.

## 3.5 Other media-specific screens

**Novel Reader**
- Provide visible Aa/Typography control.
- Provide visible More/Settings entry.
- Font, line spacing, paragraph, page/scroll, reading progress and novel-specific controls must change actual text-rendering/novel behavior.
- Do not expose manga image transformations as novel typography.

**Anime/Video Player**
- Provide visible Player Settings control.
- Playback, seek, audio/subtitle track, scaling, orientation and progression must connect to the actual player.
- Do not pretend unsupported tracks/codecs/features are available.

**Downloads and Storage**
- Open from Library → Downloads/Download Queue or Settings → Downloads & Storage.
- Manga/Novel detail screens may expose Download Chapter/Volume actions.
- Do not put download-manager controls inside the manga-page settings drawer.
- Use Android Storage Access Framework for user-selected locations and preserve URI permissions correctly.

**OCR and Translation**
- Manga: Reader → visible More → Manga OCR Studio or select a page region → Recognize Text / Translate.
- Novel: select paragraph → Translate.
- Provider, language and privacy settings live in Reading Intelligence settings.
- Do not add Voice AI.
- Show real provider/model requirements, progress, errors and editable results. No fake OCR/translation output.

---

# 4. COMPLETE MONOCHROME / E-INK-INSPIRED UI

The Akari application interface must be restrained black-and-white / E-Ink-inspired throughout:
- Background white #FFFFFF or black #000000 depending on selected monochrome theme.
- Ink/border #111111.
- Neutral grayscale only.
- Thin borders.
- Compact typography and spacing.
- Mostly square components with very low corner radius.
- Minimal animation and reduced motion.
- No gradients, neon, decorative color or bulky rounded cards.
- Compact category navigation and setting rows.

This design applies to app chrome, navigation, settings screens, dialogs, buttons, controls, toolbars, drawers and lists.

**Do not globally desaturate actual Manga artwork, Novel illustrations, covers or Anime/Video frames.** Preserve original content colors by default. Grayscale or invert filters are separate optional display-time settings and must not alter original files.

Physical E-Ink refresh/flash/waveform settings must be exposed only when genuine compatible hardware is detected. On ordinary OLED/LCD Android devices, provide software E-Ink-inspired UI, reduced motion and high-contrast rendering only. Clearly mark physical refresh controls unavailable instead of simulating hardware.

---

# 5. ICON SYSTEM — GENERATE ALL 800 ORIGINAL ICONS IF THE ZIP IS UNAVAILABLE

The UI must have one matching monochrome icon for each catalogue setting and one icon for each of the 19 categories.

If original ZIP assets are not accessible:
1. Generate original vector icon artwork based on the exact meaning of each setting.
2. Do not use one generic icon repeatedly for unrelated settings.
3. Keep a consistent visual family: black minimalist line art, white background, thin dark outline/frame, simple recognizable metaphor, consistent stroke weight and centered composition.
4. Use a 256×256 design canvas/viewBox for master SVGs.
5. Render the setting name/category label as UI text, not as tiny unreadable lettering in the icon.
6. Use deterministic asset names derived from category-qualified setting IDs, for example ic_akari_setting_04_touch_gestures_tap_zone_customization.
7. Generate category icons using deterministic category asset names.
8. Keep original SVG masters in a dedicated asset directory chosen after inspecting project resource architecture.
9. Convert to Android-supported resources with the current build/resource pipeline. Do not assume Android can load raw SVG directly as a Drawable.
10. Use vector drawables or optimized raster variants as appropriate.
11. Generate contact sheets per category to inspect consistency and duplicates.
12. Check missing icons, duplicate resource names, mismatched mappings, invalid SVG and missing Android drawable outputs.
13. Load icons lazily; do not decode all 800 high-resolution assets into RAM at once.

No generated icon should map to the wrong setting. Preserve deterministic IDs.

---

# 6. REAL FUNCTIONAL IMPLEMENTATION — NO DECORATIVE SETTINGS

For every one of the 800 catalogue records:

1. Understand the setting's purpose and detailed contract.
2. Identify media domain and owning subsystem.
3. Search current Akari source for existing equivalent behavior.
4. Reuse existing implementation if it already performs the task.
5. If missing, design and implement the smallest correct integration.
6. Choose correct control: switch, enum, slider, numeric field, text field, action, picker, grid editor or dedicated screen.
7. Define or reuse one canonical backing property.
8. Connect UI to real runtime controller/engine.
9. Persist at correct scope.
10. Define validation and dependency state.
11. Implement reset/migration safely.
12. Add tests proving actual behavior changes.

A preference changing on screen is not proof of functional implementation.

## Required owner mapping

- Reading mode/layout → actual pager/vertical scroll/page display layout.
- Chapter progression → actual chapter coordinator, filters, next/previous logic and progress repository.
- Navigation → actual page index, navigator, thumbnail, bookmark and history state.
- Touch/gestures → touch hit-testing, swipe resolver, tap-zone engine and multi-touch arbitration.
- Zoom/magnification → page viewport transform, focal point, scale bounds and pan clamp.
- Keyboard/mouse/controller → event dispatcher and device capability/focus lifecycle.
- Reader interface → toolbar, overlays, WindowInsets and reader chrome.
- Display/appearance → reader page background, padding, margins and viewport.
- Image processing → image decode/render pipeline with non-destructive color transforms.
- E-Ink/display → hardware detector, display/window APIs and reduced-motion pipeline.
- Transitions/preloading → pager animation and bounded page/chapter preloader.
- Cache/performance → memory cache, disk cache, decoder concurrency and eviction manager.
- Downloads → source adapter, queue, scheduler/worker, archive validator, progress and cancellation.
- Local files/library → SAF grants, importer, file/metadata scanner and library index.
- Page actions/annotations → bookmark, annotation, export, MediaStore/SAF and Android Sharesheet.
- OCR/translation → configured OCR/model/provider, language selection, translation provider and overlay renderer.
- Fonts/themes/profiles → Novel text renderer, Akari theme tokens, Manga reader appearance and profile repository.
- Tablet/desktop → window size classes, posture, display/input capability and adaptive Compose layout.
- Configuration → canonical preferences, scope resolver, backup/import/export and migration system.

These are responsibilities, not permission to create duplicate engines. Inspect actual source/class names before editing and reuse current implementations.

---

# 7. PERSISTENCE, SCOPE AND CONFLICTS

Preserve established Akari storage architecture.

Where applicable, use precedence:
1. Chapter-specific override.
2. Book/series-specific override.
3. Source-specific default.
4. Device override, where device-bound.
5. Global default.

Do not apply this precedence blindly to system/security settings or ephemeral commands.

Requirements:
- Strongly typed values.
- Stable IDs.
- Safe default values derived from existing Akari behavior or carefully justified.
- Input validation and bounded numeric ranges.
- Reset one setting, one category or one scope without destroying unrelated values.
- Versioned migration.
- Process restart/reopen persistence.
- Import/export schema validation.
- Conflict resolution.
- Transaction/rollback for destructive restores.
- No secrets in plaintext preferences or exported settings backups.

If two catalogue labels mean the same behavior, preserve both catalogue entries and make their alias/backing-property relationship explicit. There must be one source of truth, not two conflicting switches.

---

# 8. PERFORMANCE, ANDROID 11 AND LOW-RAM REQUIREMENTS

Akari must remain usable on Android 11/API 30+ and lower-end hardware.

- Inspect minSdk and existing SDK/Gradle/JDK before modifying.
- Do not upgrade Gradle/JDK/AGP unnecessarily.
- Install only justified, license-checked, compatible dependencies.
- Avoid unnecessary network/background work.
- Lazy-load setting rows and icons.
- Avoid giant in-memory icon maps or high-resolution bitmap loading.
- Bound image caches and page preloading.
- Avoid main-thread archive, image and database processing.
- Use coroutines/dispatchers according to existing architecture.
- Respect Android 11 scoped storage and background execution restrictions.
- Provide useful errors for permission denial, unsupported hardware, provider failure, low storage and low memory.
- Do not silently raise the minimum Android version.

---

# 9. TITAN-10 — ALL TEN STAGES IN THIS SINGLE MISSION

## Stage 1 — Complete Repository and Specification Audit
Read all 800 detailed setting contracts, all 19 category files and relevant Akari source. Record architecture, dependencies, actual paths, feature coverage and pre-existing errors.

## Stage 2 — Full 800-Entry Requirement Mapping
Build a complete mapping for every record: stable ID, exact label, category, media domain, UI location/route, search terms, gesture/access method, control type, runtime owner, canonical backing property/alias, persistence scope/default, validation, dependency/permission, icon resource, test case and honest status.

Validate exactly 800 records and 19 categories.

## Stage 3 — Architecture and Implementation Plan
Produce a concrete file-level plan and dependency graph. Reuse existing systems. Identify code/resources/tests to create or modify. Decide implementation order internally; do not ask for approval for each batch.

## Stage 4 — Baseline Build/Error Audit
Run compilation, tests, lint and resource checks before major changes. Separate pre-existing errors from new errors. Never delete or disable tests to hide failures.

## Stage 5 — Full 800-Setting Implementation
Implement the complete registry, settings UI, per-domain controls, search/deep links, persistence, validation, reset/migration, icons and runtime integrations. All 800 catalogue entries must be represented. Implement every feasible unique behavior. Aliases share one real backing behavior. Do not stop after one category or only the UI.

## Stage 6 — First Deep Audit
Inspect every setting-to-engine connection, icon mapping, search route, gesture, persistence scope, resource file, permission, provider requirement, performance risk and UI state. Find hidden failures and conflicts.

## Stage 7 — First Correction Pass
Fix root causes. After each repair run the narrow relevant test and inspect neighboring behavior. Do not merely document repairable defects.

## Stage 8 — Independent Second Audit and Correction
Repeat audit as a separate review. Check duplicate preference stores, incorrect defaults, alias conflicts, resource-name collisions, navigation bugs, lifecycle leaks, storage issues, unsupported device features and regressions. Repair and retest.

## Stage 9 — Whole Application Verification
Run supported project-wide Gradle compile, relevant unit/integration/UI tests, lint, resource validation and build tasks. Where possible build a debug APK and run Android 11-compatible emulator/device checks. If device execution is unavailable, state that fact explicitly. Re-test Manga, Novel, Video, Downloads, Local Library, OCR/Translation, Search and navigation.

## Stage 10 — Final Delivery Report
Provide:
1. 19 category counts and exact 800-entry reconciliation.
2. Per-setting implementation status.
3. Per-setting ID → UI route → runtime owner → backing property mapping.
4. Icon generation and resource validation report.
5. Search and deep-link verification.
6. Gesture/tap-zone verification.
7. Persistence/migration/reset verification.
8. Permissions/platform limitations.
9. Files created and modified.
10. Dependencies installed and license notes.
11. Build, test, lint and APK results actually observed.
12. Existing errors vs newly introduced errors.
13. Remaining blockers and exact next action.

Do not claim 100% completion if any item remains incomplete.

---

# 10. EXECUTION CONTROL — DO NOT STOP EARLY

- Start Stage 1 now.
- Read every specification file.
- Run all ten TITAN-10 stages in order.
- Implement all 800 entries in this single task without asking for category-by-category approval.
- Use internal checkpoints and safe code batches, but continue autonomously.
- Preserve all working Akari functionality.
- Do not create a new app or replace Akari's identity.
- Do not publish the repository or make it public.
- Do not release an APK publicly.
- Do not expose secrets or credentials.
- Do not claim code was modified when only documentation was read.
- Do not claim a test/build passed unless it actually ran and returned success.
- If runtime/repository connection is interrupted, preserve work and report last verified checkpoint; do not fabricate completion.

**FINAL OBJECTIVE:** All 800 specified settings must be catalogued, discoverable, correctly routed, icon-mapped, persisted and connected to genuine Akari functionality wherever technically feasible, with every incomplete item honestly recorded.

**BEGIN TITAN-10 STAGE 1 AND EXECUTE THE COMPLETE 800-SETTING IMPLEMENTATION AS ONE CONTINUOUS MISSION.**
