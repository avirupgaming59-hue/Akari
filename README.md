# AKARI (আকারি)

**AKARI** is a unified Android reading, media discovery, and AI-assisted translation app built with **Kotlin**, **Jetpack Compose**, and **Material Design 3** for Android 11+ (API 30+).

## Features

- **Unified Library & Mihon-Style Reading Workflow**: Primary navigation focused on **Library**, **Updates**, **History**, **Browse**, and **More** (switching seamlessly between `NavigationBar` on phones and `NavigationRail` on tablets).
- **Manga, Novel & Anime Support**:
  - **Manga Reader**: Vertical Webtoon, Left-to-Right, and Right-to-Left modes with Coil image loading, chapter switching, and multimodal **AI Page OCR & Translation**.
  - **Novel Reader**: Editorial serif typography (`Newsreader`), font/line-spacing sliders, Paper Light / Warm Sepia / Dark Ink / Pure AMOLED Black surfaces, and **AI Paragraph Translation** with Glossary saving.
  - **Anime Player**: Powered by **Jetpack Media3 (ExoPlayer)** with playback speed control, local Storage Access Framework (SAF) video playback, and HTTPS stream URL binding.
- **Real Catalog Discovery & Zero-Permission Local Import**:
  - Live search across **MangaDex**, **Gutendex** (public-domain novels), and **AniList**.
  - Import local `.cbz`, `.epub`, `.txt`, `.md`, `.mp4`/`.mkv`/`.webm`, and `.json` extension manifests using Android SAF (`OpenDocument`) without broad storage permissions.
- **Safe Declarative Extension Ecosystem**:
  - Supports validated HTTPS-only JSON extension manifests (`ExtensionValidator`), rejecting dynamic executable payloads (`.dex`/`.jar`/`.so`/scripts) and requiring explicit user permission review and approval before installation.
- **Separate Multi-Provider AKARI AI Workspace**:
  - Accessible via **More** or the toggleable **Draggable Floating AI Orb**.
  - **Built-in Gemini** via **Firebase AI Logic** (`gemini-3.8-flash` and `gemini-3.5-flash-lite`) protected by Firebase App Check—ready out of the box with no client-side API key.
  - **User Custom AI APIs** (Custom Gemini or OpenAI-compatible HTTPS endpoints) with API keys stored securely in Android Keystore `EncryptedSharedPreferences`.
  - Four studio tabs: **Translate** (with Glossary & Style presets), **Assistant** (streaming AKARI Skills chat), **Author** (structured JSON extension manifest drafting), and **Providers** (switch/test/configure all AI providers).
- **Multi-Language Localization & Theme Studio**:
  - Instant switching between **English**, **Bengali (বাংলা)**, and **Japanese (日本語)**, plus a **Custom Language Pack** manager to add and activate new languages at runtime.
  - **System Default**, **Light**, **Dark**, and **Pure AMOLED Black (`#000000`)** themes with curated presets, custom RGB accent/UI color sliders, and adjustable card corner radius.

## Manual Verification Steps

1. Open **Library** -> tap **Import File** to import a local `.txt`, `.epub`, `.cbz`, or `.mp4` file via SAF, or open **Browse** to search MangaDex, Gutendex, or AniList and add titles to Library.
2. Open a manga chapter -> tap the translate icon in the reader top bar to trigger **AI Manga OCR & Translation**; open a novel chapter -> tap any paragraph to translate and save terms to **Glossary**.
3. Open **More -> AKARI AI Workspace** (or tap the draggable floating AI orb) -> test **Translate**, **Assistant**, **Author**, and **Providers** (including adding and testing a Custom AI API endpoint).
4. Open **More -> Extension Ecosystem** -> paste or import a `.json` manifest and verify the **Extension Permission Review** dialog blocks activation until explicitly approved.
5. Open **More -> Theme & Color Studio** to toggle **Pure AMOLED Black** and custom accent colors, and **More -> Language & Localization** to switch between `English`, `বাংলা`, `日本語`, or add a custom language pack.

## License & Attribution

AKARI-specific original code is licensed under the Apache License 2.0 ([LICENSE](LICENSE)). AKARI uses [Mihon](https://github.com/mihonapp/mihon) (Apache-2.0) as its reading-workflow UX reference; see [NOTICE.md](NOTICE.md).
