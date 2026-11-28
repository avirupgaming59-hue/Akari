# AKARI (আকারি)

**AKARI** is a unified Android reading, media discovery, and AI-assisted translation app built with **Kotlin**, **Jetpack Compose**, and **Material Design 3** for Android 11+ (API 30+).

## Features

- **Unified Library & Mihon-Style Reading Workflow**: Primary navigation focused on **Library**, **Updates**, **History**, **Browse**, and **More** (adaptive `NavigationBar` on phones and `NavigationRail` on tablets).
- **Manga Reader**: Vertical Webtoon, Left-to-Right, and Right-to-Left modes with Coil image loading, chapter switching, CBZ local import, and multimodal **AI Page OCR & Translation**.
- **Complete Novel Reader**:
  - Supports **TXT**, **MD**, **EPUB** (OPF `<spine>` ordering + NCX/EPUB3 TOC titles + cover extraction), **FB2**, **HTML/XHTML**, and **Gutendex** public-domain novels.
  - Smart multilingual chapter heading detection (English, Markdown, Bengali `অধ্যায়`/`পর্ব`, Japanese `第...章`).
  - Chapter drawer, persistent Room **Bookmarks** (`BookmarkEntity`), automatic scroll position restoration, horizontal margins (`10dp–44dp`), Left/Justified alignment, and **Newsreader / Jakarta Sans / Noto Sans Bengali / Monospace** fonts with Paper Light, Warm Sepia, Dark Ink, and Pure AMOLED Black surfaces.
- **Complete Anime / Video Viewer**:
  - Powered by **Jetpack Media3 (ExoPlayer)** with lifecycle pause/resume position saving, `-10s` / `+10s` seek, `0.5x–2.0x` playback speed, episode previous/next navigation, and Episode Selector sheet.
  - Embedded **Audio Track** and **Subtitle Track** selection (`TrackSelectionOverride`), plus external **`.srt` / `.vtt` / `.ass`** subtitle loading via SAF with a real-time **`-5.0s` to `+5.0s` sync offset slider**.
  - Landscape **Fullscreen** orientation & system-bar immersion toggle (`WindowInsetsControllerCompat`) and structured `PlaybackException` retry handling.
- **33 Universal Extension Ecosystems**:
  - Unified registry, repository index parsers, live server clients, declarative rule runners, and immersion bridges for all 33 ecosystems: **Mihon, Tachiyomi, Aniyomi, Aidoku, Paperback, Mangayomi, Venera, VeneraNext, Kototoro, Kotatsu, Suwayomi, Nyora, Legado, IReader, LNReader, Shosetsu, Sora, Tsundoku, CloudStream, TVBox, HakuNeko, Komikku, Cimoc, Houdoku, UMA Plugin, Fushi, Anymex, Dantotsu, Dartotsu, Usagi, Moku, Manatan, and Sumidoku**.
  - Play-Policy compliant zero-DCL security architecture: rejects `.dex`/`.jar`/`.so`/`.apk`/script execution, enforces HTTPS (allowing loopback `localhost`/`10.0.2.2` only for user-hosted local servers via `network_security_config.xml`), and requires explicit permission approval.
- **Separate Multi-Provider AKARI AI Workspace**:
  - Built-in keyless **Firebase AI Logic** (`gemini-3.8-flash` & `gemini-3.5-flash-lite` + App Check) alongside user-configured **Custom Gemini / OpenAI-compatible APIs** stored in Android Keystore `EncryptedSharedPreferences`.
  - Translate + Glossary (with Fushi/Manatan Anki TSV export), Streaming Assistant, Guided JSON Extension Authoring, and Provider Testing/Switching.
- **Multi-Language Localization & Theme Studio**:
  - Built-in **English**, **Bengali (বাংলা)**, and **Japanese (日本語)** plus runtime Custom Language Pack authoring.
  - **System Default**, **Light**, **Dark**, and **Pure AMOLED Black (`#000000`)** with custom RGB accent/secondary colors and card corner radius controls.

## Verification

- Build & unit/Robolectric test command: `gradle assembleDebug testDebugUnitTest --console=plain`
- Unit & Robolectric suites: `ExtensionValidatorTest`, `LocalizationAndGlossaryTest`, `EcosystemBridgeTest`, `SubtitleAndNovelParserTest`, and `AkariRobolectricCujTest`.

## License & Attribution

AKARI-specific original code is licensed under the Apache License 2.0 ([LICENSE](LICENSE)). AKARI uses [Mihon](https://github.com/mihonapp/mihon) (Apache-2.0) as its reading-workflow UX reference; see [NOTICE.md](NOTICE.md).
