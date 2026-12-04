# AKARI

AKARI is a Kotlin and Jetpack Compose Android reader for manga, webtoons, and light novels, inspired by the Mihon reading-app experience and enhanced with a Universal Extension Repository trust boundary and optional user-configured AI translation tooling.

## Features

- **Library**: Category tabs, search, tri-state filters (Unread, Downloaded, Completed, Started, Bookmarked), sort modes, Compact/Comfortable Grid and List views, column density slider, multi-select actions, and SAF local CBZ/ZIP/TXT import.
- **Updates & History**: Date-grouped chapter updates feed and searchable chronological reading history with resume support.
- **Browse & Universal Extension Repositories**: Local Source + catalog browsing, Global Search, series migration, and a security-gated Universal Extension Repository manager enforcing HTTPS, explicit trust states (`Unverified`, `User Trusted`, `Signature Verified`, `Revoked`), and manifest validation without dynamic executable loading.
- **Manga Detail & Tracking**: Cover hero header, synopsis, genres, personal notes, category assignment, multi-tracker progress/score editing (AniList, MyAnimeList, Kitsu, MangaUpdates, MangaBaka), chapter filters/sorting, and download queue management.
- **Multi-Mode Reader**: Supports Right-to-Left, Left-to-Right, Vertical Paged, Long Strip (Webtoon), and Light Novel Text reading modes, pinch/double-tap zoom, custom brightness dimming, color tint blend filters, grayscale/invert modes, and in-reader translation.
- **AKARI AI & Translation Workspace**: Optional user-owned OpenAI-compatible HTTPS endpoint configuration, locally stored masked API key, connection testing, customizable glossary, and a draggable dismissible launcher outside the reader.
- **Appearance, Privacy & Backup**: 9 curated Material 3 color schemes with Light/Dark/System and AMOLED pure black modes, Downloaded Only and Incognito toggles, biometric App Lock, reading statistics, and JSON backup export/restore via Android Storage Access Framework.

## Tech Stack

- Kotlin + Jetpack Compose + Material 3
- Room (local SQLite persistence) + Jetpack DataStore (preferences)
- Type-safe Navigation Compose (`kotlinx.serialization`)
- OkHttp + Coil 3 + AndroidX Biometric

## License

Apache License 2.0 — see `LICENSE` and `NOTICE.md`.
