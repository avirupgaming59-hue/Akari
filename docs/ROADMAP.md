# AKARI implementation roadmap

## Phase 0 — Repository bootstrap
- [x] Create project identity and initial documentation.
- [x] Record licensing and upstream attribution requirements (`LICENSE`, `NOTICE.md`).
- [x] Confirm Gradle 9.3.1 / JDK 21 / Android SDK 36 (minSdk 30) compatibility.

## Phase 1 — Baseline app and branding
- [x] Preserve Mihon-style core navigation (`Library`, `Updates`, `History`, `Browse`, `More`) and reading workflow.
- [x] Apply AKARI (`আকারি`) branding, custom adaptive launcher icon, and local bundled typography.
- [x] Build debug APK and run unit + Robolectric checks.

## Phase 2 — Product shell
- [x] Add dedicated `More` hub for Downloads, Extensions, AI Workspace, Theme Studio, Language Manager, and Core Settings.
- [x] Add draggable floating AKARI AI entry orb with feature flag toggle and separate AI Workspace shell.
- [x] Separate AI Workspace provider controls from Core Settings.

## Phase 3 — AI and translation
- [x] Multi-provider AI router supporting built-in keyless **Firebase AI Logic** (`gemini-3.8-flash` / `gemini-3.5-flash-lite` + App Check) and user-configured **Custom AI APIs**.
- [x] Android Keystore (`EncryptedSharedPreferences`) API-key storage, connection test, coroutine timeouts, and transparent error states.
- [x] Multimodal Manga page OCR/translation and Novel paragraph translation.
- [x] Glossary management, auto language detection, and translation style presets.

## Phase 4 — Extension ecosystem
- [x] Declarative HTTPS extension manifest model (`ExtensionManifest`), Room persistence, and repository manager.
- [x] AI-assisted structured JSON extension authoring workflow with validation and preview.
- [x] Explicit permission review and installation confirmation dialog (`ExtensionReviewDialog`).
- [x] Anti-DCL validation blocking external `.dex`/`.jar`/`.so`/script payloads.

## Phase 5 — Quality and release
- [x] Multi-language localization (**English**, **Bengali / বাংলা**, **Japanese / 日本語**) plus runtime Custom Language Pack editor.
- [x] **Light**, **Dark**, **Pure AMOLED Black (`#000000`)**, **System Default** themes, and live custom Accent/UI color customization.
- [x] Real MangaDex, Gutendex, AniList discovery + SAF local `.cbz`/`.epub`/`.txt`/video import + Jetpack Media3 ExoPlayer playback.
- [x] Automated JVM unit & Robolectric tests (`ExtensionValidatorTest`, `LocalizationAndGlossaryTest`, `AkariRobolectricCujTest`).
- [ ] Re-verify against private GitHub branches (`akari-development`, `akari-phase-2`, `akari__universal-ecosystem-integration`, `mihon-baseline`) if repository access or `.branch-imports/` snapshots are provided later.

## Current status

Implemented as a unified Kotlin + Jetpack Compose Android application on `main` (`com.akari.reader`). Note: the four private GitHub branches on `avirupgaming59-hue/Akari` were unreachable (`HTTP 404`) and `.branch-imports/` was absent in the workspace, so the consolidated codebase was built from the repository specifications and approved plan.
