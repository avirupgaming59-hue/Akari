# AKARI — Local-First Universal Media, Web Intelligence & Hybrid AI Android Ecosystem

AKARI is a modular, local-first Android application built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, Storage Access Framework (SAF), Media3 ExoPlayer, ML Kit, and Firebase AI Logic.

## Gradle Modules

- `:app` — Single Android application entry point (`app.mihon`), Navigation Compose + adaptive `NavigationSuiteScaffold`, draggable Floating Feature Hub, App Check wiring, and optional biometric lock.
- `:core:common` — Coroutine dispatchers, Android Keystore AES-256-GCM vault + secret redactor, SSRF-safe HTTPS validator, and streaming SAF document helpers.
- `:core:media-contract` — Shared domain models (`MediaType`, `LibraryEntry`, `ChapterOrEpisode`, `ExtensionManifest`, `StreamSource`, theme/auth enums).
- `:core:database` — Room database (`AkariDatabase` with `MIGRATION_1_2` scaffold), DAOs, DataStore `SettingsRepository`, and domain repositories.
- `:core:designsystem` — Material 3 theme presets (`TokyoNight`, `AkariDefault`, `Catppuccin`, `Nord`, `Monochrome`), AMOLED mode, custom typography (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`), and reusable UI components.
- `:feature:ai-core` — Provider-agnostic AI runtime (`LocalOnDeviceAIProvider`, `FirebaseGeminiAIProvider` via `Firebase.ai`, `OpenAiCompatibleAIProvider` using Keystore credentials) with privacy consent gates and usage tracking.
- `:feature:ai-workspace` — Multi-turn AI Workspace with library context attachment and Markdown transcript export.
- `:feature:web-intelligence` — WebView browser with HTTPS/SSRF guard, Jsoup DOM analyzer, Smart Reader extraction, selector probing, and CAPTCHA/auth boundary detection.
- `:feature:extension-builder` — Declarative sandboxed extension generator, static security validator, and dry-run tester requiring explicit user approval.
- `:feature:manga-ocr` — On-device ML Kit text recognition (Japanese, Latin, Devanagari), bounded bitmap scaling, reading-order sorting, and local translation glossary.
- `:feature:readers` — Paged/Webtoon Manga reader with live OCR overlay, EPUB/TXT Novel reader with TOC & typography controls, and Media3 ExoPlayer Anime player.
- `:feature:cloud-backup` — Streaming AES-256-GCM `.akaribk` encrypted backup/restore, WorkManager rolling retention, optional OAuth 2.0 PKCE sync helpers, and Cloud Runtime monitor.

## Verification

Run local JVM + Robolectric tests:
```bash
gradle :app:testDebugUnitTest
```
