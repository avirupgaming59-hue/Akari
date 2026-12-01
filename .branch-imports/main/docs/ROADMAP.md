# AKARI implementation roadmap

## Phase 0 — Repository bootstrap
- [x] Create project identity and initial documentation.
- [x] Record licensing and upstream attribution requirements (`LICENSE`, `NOTICE.md`).
- [x] Confirm Gradle 9.3.1 / JDK 21 / Android SDK 36 (minSdk 30) compatibility.

## Phase 1 — Baseline app and branding
- [x] Preserve Mihon-style core navigation (`Library`, `Updates`, `History`, `Browse`, `More`) and reading workflow.
- [x] Apply AKARI (`আকারি`) branding, custom adaptive launcher icon, and local bundled typography (`Outfit`, `Plus Jakarta Sans`, `Newsreader`, `Noto Sans Bengali`).
- [x] Build debug APK and run unit + Robolectric checks.

## Phase 2 — Product shell & media readers
- [x] Complete Novel Reader: SAF import for TXT/MD/EPUB(OPF+NCX)/FB2/HTML, multilingual chapter detection, TOC drawer, Room `BookmarkEntity`, position restoration, margins/justify/fonts.
- [x] Complete Anime/Video Viewer: Media3 ExoPlayer with lifecycle position resume, embedded Audio & Subtitle track switching, external `.srt`/`.vtt`/`.ass` loading + sync offset slider, fullscreen landscape mode, episode navigation, error retry.
- [x] Add dedicated `More` hub and draggable floating AKARI AI orb separated from core settings.

## Phase 3 — AI and translation
- [x] Multi-provider AI router supporting built-in keyless **Firebase AI Logic** (`gemini-3.8-flash` / `gemini-3.5-flash-lite` + App Check) and user-configured **Custom AI APIs**.
- [x] Android Keystore (`EncryptedSharedPreferences`) API-key storage, connection test, coroutine timeouts, and transparent error states.
- [x] Multimodal Manga page OCR/translation, Novel paragraph translation, Glossary management, and Fushi/Manatan Anki TSV export.

## Phase 4 — 33 Universal Extension Ecosystems
- [x] Implement `EcosystemRegistry` & `EcosystemBridgeClient` covering all 33 ecosystems (Mihon, Tachiyomi, Aniyomi, Aidoku, Paperback, Mangayomi, Venera, VeneraNext, Kototoro, Kotatsu, Suwayomi, Nyora, Legado, IReader, LNReader, Shosetsu, Sora, Tsundoku, CloudStream, TVBox, HakuNeko, Komikku, Cimoc, Houdoku, UMA Plugin, Fushi, Anymex, Dantotsu, Dartotsu, Usagi, Moku, Manatan, Sumidoku).
- [x] Live Suwayomi GraphQL/OPDS client, live Sumidoku/Moku OPDS XML client, live Legado BookSource search runner, live TVBox `box.json`/M3U stream extractor, and Play-Policy compliant zero-DCL repo index parsers.
- [x] Explicit permission review dialog (`ExtensionReviewDialog`) and Room persistence (`EcosystemSourceEntity`, `ExtensionManifestEntity`, `ExtensionRepoEntity`).

## Phase 5 — Quality and release
- [x] Multi-language localization (**English**, **Bengali / বাংলা**, **Japanese / 日本語**) plus runtime Custom Language Pack editor.
- [x] **Light**, **Dark**, **Pure AMOLED Black (`#000000`)**, **System Default** themes, and live custom Accent/UI color customization.
- [x] Automated JVM unit & Robolectric tests (`ExtensionValidatorTest`, `LocalizationAndGlossaryTest`, `EcosystemBridgeTest`, `SubtitleAndNovelParserTest`, `AkariRobolectricCujTest`).
- [ ] Re-verify against private GitHub branches (`akari-development`, `akari-phase-2`, `akari__universal-ecosystem-integration`, `mihon-baseline`) if repository access or `.branch-imports/` snapshots are provided later.
