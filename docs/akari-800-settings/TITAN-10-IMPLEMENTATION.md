# TITAN-10 — Archive-Independent 800-Setting Implementation

## Objective
Implement the 800 settings defined in the 19 category specification files inside existing Akari. The ZIP lookup at the previously claimed main-branch root path returned HTTP 404. Do not claim it was read or extracted. Use these specs as current source and generate original icons if the archive cannot be restored.

## Stage 1 — Repository audit
Inspect current main/workspace. Read this directory, docs/MANGA_READER_FEATURE_AUDIT.md, MangaReaderSettingsModels.kt, MangaReaderSettingsRepository.kt, ReaderSettingsDrawer.kt, MangaReaderScreen.kt, Novel Reader, AnimePlayerScreen, storage/download/cache managers, Gradle and tests. Verify paths and record pre-existing errors. Establish a recoverable baseline.

## Stage 2 — Catalogue analysis
Validate 19 category files and exactly 800 labels. Generate category-qualified stable specification IDs if original IDs cannot be retrieved; mark them derived, not archive-original. For each record map media domain, canonical backing behavior, owner subsystem, value/control type, UI route, gestures, search tokens, scope, validation, dependencies and tests. Document aliases; avoid duplicate preference state.

## Stage 3 — Architecture and dependencies
Create a file-level plan. Reuse existing code and persistence. Install only necessary Android 11-compatible, license-reviewed dependencies. Avoid gratuitous JDK/Gradle/AGP upgrades.

## Stage 4 — Baseline defect detection
Run compile, unit, lint and resource checks before editing. Separate pre-existing failures from new regressions. Never weaken tests.

## Stage 5 — Actual integration
Build a typed searchable registry for all 800. Route Manga, Novel, Anime/Video, Downloads/Storage, Display/System and OCR/Translation to their real subsystems. Map Manga settings into the existing canonical 10-group system and ReaderSettingsDrawer, not a second engine. Keep Novel controls in Novel Reader and video controls in AnimePlayerScreen. Generate original icons if binary assets are unavailable and convert to Android-supported formats. Add direct-search deep links. Persist correct scopes; implement validation/reset/migration. Connect controls to real behavior; UI-only switches are incomplete.

## Stage 6 — Full monochrome UI
Apply E-Ink-inspired black/white/neutral-gray design across the app. Preserve original media colors. Follow UI-SEARCH-GESTURE-ACCESS.md for visible settings entry, contextual reader drawer, category tabs, vertical options, 3×3 tap editor, direction-aware swipes, Webtoon scrolling, double tap, pinch/pan, long-press actions and Android Back safety.

## Stage 7 — Deep audit and first repairs
Audit all mappings, icons, persistence, media-domain boundaries, gesture conflicts, unsupported hardware/providers, memory, lifecycle, permissions and regressions. Fix root causes and retest.

## Stage 8 — Independent second correction
Repeat audit independently; check duplicate state stores, missing resources, invalid names, migrations, navigation and reader regressions. Repair and retest.

## Stage 9 — Full verification
Run supported Gradle compilation, tests, lint and resource checks. If SDK/emulator/device is unavailable, state the blocker and do not claim APK/device verification. Record evidence per feature group and Android 11+ constraints.

## Stage 10 — Final delivery
Provide all 800 per-setting statuses, category totals, stable-ID mappings, icon report, screen audit, search/gesture tests, persistence/migration tests, dependency/license report, build/test results and blockers.

## Required routes
- Global: existing More/Settings → categories + global search.
- Manga: visible More/gear → existing ReaderSettingsDrawer; preserve This Manga → Device → Global.
- Novel: NovelReaderScreen → Aa/Typography and More/Settings.
- Video: AnimePlayerScreen → Player Settings.
- Downloads: Library → Downloads/Queue or Settings → Downloads & Storage.
- OCR: Manga Reader → Manga OCR Studio/page region; Novel Reader → selected paragraph → Translate.
- Search: exact label, ID, category, description and bilingual synonyms; result opens exact editor.
- Gestures: follow UI-SEARCH-GESTURE-ACCESS.md; no undocumented gesture-only entry points.

## Status vocabulary
IMPLEMENTED_AND_TESTED; IMPLEMENTED_BUT_NOT_FULLY_VERIFIED; DEPENDENCY_REQUIRED; PERMISSION_REQUIRED; NOT_IMPLEMENTED.

## Protected constraints
Preserve Akari package identity, navigation, Room schema/migrations, reader workflows, extension ecosystem, AI Workspace and security controls. Do not replace the project with unrelated templates. Do not publish, change visibility or expose credentials. Keep changes reviewable and checkpointed.
