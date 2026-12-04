# AKARI Universal Ecosystem Implementation Guide

## 1. Architecture Overview

AKARI's Universal Ecosystem subsystem implements a unified **33-ecosystem architecture** governed by a single formal contract (`AkariUniversalEcosystemContract`) in `app/src/main/java/com/akari/reader/ecosystem/`.

### Core Components

- **`ExtensionEcosystem` (`Models.kt`)**: Authoritative enum registering all 33 third-party ecosystems with stable snake_case IDs (`ExtensionEcosystem.registeredAll`, `fromStableId`).
- **`AkariUniversalEcosystemContract` (`AkariUniversalEcosystemContract.kt`)**: Common contract requiring descriptor metadata, capability matrix (`CapabilitySupportState`), repository index validation, package manifest validation, lifecycle hooks (`initialize`, `cancelActiveRequests`, `dispose`), install/update/uninstall handlers, source enumeration, search, metadata details, chapter/episode units, and strictly gated media resolution (`resolveMangaPages`, `resolveNovelText`, `resolveAnimeStreams`).
- **`EcosystemRegistry` (`EcosystemRegistry.kt`)**: Maps all 33 ecosystems to dedicated protocol/format adapter classes across `MihonLineageAdapters.kt`, `CrossPlatformAdapters.kt`, `NovelEcosystemAdapters.kt`, `ArchiveServerAdapters.kt`, and `AnimeAndOpenAdapters.kt`. Exports the authoritative catalog JSON matching `app/src/main/assets/third-party-extension-ecosystems.json`.
- **`AkariUniversalEcosystemManager` (`AkariUniversalEcosystemManager.kt`)**: Orchestrates `UniversalRuntimeManager` (lazy per-ecosystem initialization + cancellation), `EcosystemRepositoryManager` (LruCache metadata caching + trust gating), `UniversalExtensionInstaller` (SHA-256 integrity digests, semver update checks, duplicate prevention, safe uninstall), `EcosystemHealthMonitor`, and `verifyEcosystemContract` / `verifyAllEcosystems`.

## 2. Security & Google Play Compliance

- **No Arbitrary Binary / Code Execution**: Third-party `.apk`, `.dex`, `.jar`, `.so`, `.cs3`, WASM, QuickJS, or native Lua binaries are never loaded or executed dynamically. Package formats such as Mihon `index.min.json`, Aidoku `.aix` (`Payload/source.json`), CloudStream `repo.json`/`plugins.json`, Shosetsu `index.json`, LNReader `plugins.min.json`, and Paperback `versioning.json` are inspected as data manifests and served through safe HTTPS/LAN protocol bridges.
- **Transport Security (`EcosystemHttpClient.kt`)**: Enforces `HTTPS` on all external endpoints; permits `HTTP` only for explicit local/LAN/loopback endpoints (`localhost`, `127.0.0.1`, `10.0.2.2`, `192.168.x`, `.local`) when `allowLocalLanHttp = true`. Rejects embedded URL credentials (`user:pass@host`) and enforces bounded payloads and timeouts.
- **Secret Redaction**: Bearer tokens and API keys (`apiToken`, `X-API-Key`, `X-Emby-Token`) are stored in DataStore (`AkariPreferences`), never hardcoded, and redacted from all health summaries and error diagnostics via `EcosystemRuntimeConfig.redactedSummary()`.
- **Repository Trust (`RepositoryTrust`)**: Newly added repositories default to `UNVERIFIED` and disabled until explicitly reviewed/trusted (`USER_TRUSTED` or `SIGNATURE_VERIFIED`).
- **XML Hardening (`EcosystemProtocolParsers.kt`)**: OPDS 1.2 Atom and RSS 2.0 / Atom XML feeds are parsed with `DocumentBuilderFactory` configured with `disallow-doctype-decl` and external entity resolution disabled to prevent XXE attacks.

## 3. Unified Content Pipelines

- **Manga / Comic / Webtoon -> Akari Reader (`ReaderScreen.kt`)**: `AkariRepository.openEcosystemMangaOrNovelUnitInAkari` resolves `EcosystemPage` URLs, caches them per unit in `filesDir/ecosystem_pages/*.json`, persists the `MangaEntity` and `ChapterEntity` in Room, and opens `ReaderScreen` where Coil renders remote images cleanly.
- **Novel / Light Novel -> Akari Novel Reader (`ReaderScreen.kt`)**: `resolveNovelText` extracts structured paragraphs from HTML/JSON/OPDS responses, stores plain text in `ChapterEntity.textContent`, and opens Akari's `NOVEL_TEXT` reader with glossary/AI translation support.
- **Anime / Video -> Media3 ExoPlayer (`AnimePlayerScreen.kt`)**: `resolveAnimeStreams` resolves HLS (`application/x-mpegURL`) and MP4 streams plus optional WebVTT/SRT subtitle tracks and quality variants, launching `AnimePlayerRoute` backed by AndroidX Media3 `ExoPlayer` and `PlayerView` with lifecycle pause/release and Room watch history recording.

## 4. Verification Strategy

Automated tests in `app/src/test/java/com/akari/reader/` validate:
1. **`EcosystemContractAndInventoryTest`**: 33 unique descriptors, asset JSON parity, zero `Unsupported` blockers, Play permission enforcement, strict cross-content negative gating, install/duplicate/upgrade/uninstall lifecycle, `verifyAllEcosystems()` reaching 33/33 `FULLY_COMPATIBLE`, and format-specific parsers across Mihon, Mangayomi, Aidoku `.aix`, Paperback, LNReader, Shosetsu, CloudStream, Miru, Stremio, OPDS, and semver.
2. **`EcosystemProtocolMockServerTest`**: OkHttp `MockWebServer` integration covering Komga, Kavita, LANraragi, YACReaderLibrary, OPDS, LNReader, Jellyfin, Stremio Addon, Seanime, MangaDex API v5, Suwayomi, HTTPS/credential/redaction rules, authentication, and 404 -> `TEMPORARILY_UNAVAILABLE` error recovery.
3. **`AkariUniversalEcosystemRobolectricTest`**: Robolectric + Compose UI tests verifying lazy runtime startup, Room persistence across Manga/Novel/Anime bridges, `UniversalExtensionsScreen` rendering and verifying all 33 ecosystem contracts interactively, and filtered search scrolling.
