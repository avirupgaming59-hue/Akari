# AKARI — Universal Manga, Comic, Novel, Anime & Video Reader

AKARI is an Android 11+ (minSdk 26 / targetSdk 36) Kotlin & Jetpack Compose universal reader and media hub designed around a **Permanent Square E-book UI** (`#FFFFFF` background, `#111111` borders, unified sharp `0.dp` square geometry, and full-color artwork preservation) with optional Light, Dark, System, and E-Ink themes.

## Core Capabilities

- **Multi-Media Library & Readers**:
  - **Manga & Comic Reader**: RTL/LTR/Vertical/Webtoon modes, double-page spread, border crop, contrast/brightness controls, page bookmarks, and volume-key navigation.
  - **Novel & Light Novel Reader**: EPUB, TXT, HTML, and PDF parsing, custom typography/margins/alignment, scrollable & paged modes, Android `TextToSpeech` voice narration, word definition, and translation.
  - **Anime & Video Player**: Media3 `ExoPlayer` with HLS/DASH/MP4 support, speed controls, aspect ratio toggles, Picture-in-Picture (PiP), skip intro/outro, and subtitle styling.
- **33 Extension Ecosystems & Sandboxed Builder**:
  - Integrated registry spanning 33 ecosystems (Mihon, Tachiyomi, Aniyomi, Fushi, SCANCORE, Tsuki, Legado, LNReader, IReader, and more) with RSA-SHA256 repository verification, permission gating, crash circuit-breaker recovery, compatibility self-tests, and a Google Play-compliant declarative HTTPS/JSON Extension Builder.
- **5-Column Universal Settings Grid Hub**:
  - Searchable 5-column control grid covering Theme & Appearance, Library, Manga, Novel, Video, Universal Hub, Storage/SAF, Google Drive 15 GB Backup, Account Sync, Security & App Lock (PIN + Biometric + `FLAG_SECURE`), Interface, Network/DoH/Proxy, AI & OCR, Diagnostics, and Developer tools.
- **Cloud Sync, Google Drive 15 GB & Living Master Backup**:
  - Google Sign-In via Jetpack Credential Manager, Google Drive v3 `appDataFolder` quota tracking and backup uploads, Firestore metadata sync with strict owner-only security rules, WorkManager hourly Living Master backups, AES-256-GCM / passphrase encryption, and local SAF export/import.
- **AI, Manga OCR & Translation**:
  - Firebase AI Logic (`gemini-4-hydrogen` -> `gemini-3.5-flash-lite` failover) with App Check attestation, on-device ML Kit Text Recognition, and optional Keystore-encrypted custom OpenAI-compatible API endpoint support.

## Building & Testing

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug :app:assembleRelease
```

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) and [NOTICE.md](NOTICE.md).
