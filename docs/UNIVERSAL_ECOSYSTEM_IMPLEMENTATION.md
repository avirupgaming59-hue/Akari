# AKARI Universal Ecosystem Implementation Guide

## 1. Architecture Overview

AKARI's Universal Ecosystem subsystem implements a unified **33-ecosystem architecture** governed by `AkariUniversalEcosystemContract` in `app/src/main/java/com/akari/reader/ecosystem/`.

### Core Components

- **`ExtensionEcosystem` (`Models.kt`)**: Authoritative enum registering all 33 third-party ecosystems with stable snake_case IDs (`ExtensionEcosystem.registeredAll`, `fromStableId`).
- **`AkariUniversalEcosystemContract` (`AkariUniversalEcosystemContract.kt`)**: Common contract requiring descriptor metadata, granular `CapabilitySupportState` (`Native`, `Bridged`, `Partial`, `ConfigurationRequired`, `Blocked`, `NotApplicable`, `Unsupported`), repository enumeration & validation, package manifest validation, lifecycle hooks (`initialize`, `cancelActiveRequests`, `dispose`), install/enable/disable/update/uninstall handlers, source enumeration, paginated search, metadata details, chapter/episode units, strictly gated media resolution (`resolveMangaPages`, `resolveNovelText`, `resolveAnimeStreams`), authentication, and `getHealth`.
- **`EcosystemRegistry` (`EcosystemRegistry.kt`)**: Maps all 33 ecosystems to dedicated protocol/format adapter classes across `MihonLineageAdapters.kt`, `CrossPlatformAdapters.kt`, `NovelEcosystemAdapters.kt`, `ArchiveServerAdapters.kt`, and `AnimeAndOpenAdapters.kt`. Descriptors contain zero fabricated `.local` or `.invalid` URLs.
- **`AkariUniversalEcosystemManager` (`AkariUniversalEcosystemManager.kt`)**: Orchestrates `UniversalRuntimeManager` (lazy initialization + cancellation), `EcosystemRepositoryManager` (native repository index parsing for `index.min.json`, `plugins.min.json`, `versioning.json`, `repo.json`, OPDS Atom + `LruCache`), `UniversalExtensionInstaller` (SHA-256 verification, enable/disable state, transactional rollback on failed updates), `EcosystemHealthMonitor`, and multi-layer `verifyEcosystemContract` (`STATIC_CONTRACT`, `RUNTIME_LIFECYCLE`, `PROTOCOL_PARSING`, `LIVE_INTEGRATION`) producing `VerificationEvidence`.
- **Room Persistence (`AkariDatabase` v2)**: `InstalledExtensionEntity` (`installed_extensions`) and `EcosystemVerificationEntity` (`ecosystem_verifications`) persist installed extensions, enabled/disabled flags, SHA-256 digests, and `VerificationEvidence` across app restarts via `MIGRATION_1_2`. Uninstalling an extension preserves user library entries (`MangaEntity`, `ChapterEntity`, `HistoryEntity`).

## 2. Security & Google Play Compliance

- **No Arbitrary Binary / Code Execution**: Third-party `.apk`, `.dex`, `.jar`, `.so`, `.cs3`, WASM, QuickJS, or native Lua binaries are never loaded or executed dynamically. Package formats such as Mihon `index.min.json`, Aidoku `.aix` (`Payload/source.json`), CloudStream `repo.json`/`plugins.json`, Shosetsu `index.json`, LNReader `plugins.min.json`, and Paperback `versioning.json` are inspected as data manifests and served through safe HTTPS/LAN protocol bridges.
- **SSRF, Redirect & Transport Security (`EcosystemHttpClient.kt`, `UniversalRepositoryClient.kt`)**: Enforces `HTTPS` on external endpoints; unconditionally blocks metadata/unspecified/link-local targets (`169.254.0.0/16`, `0.0.0.0`, `::`, `fe80:*`); gates RFC1918/ULA private LAN & `.local` HTTP behind `allowLocalLanHttp = true`; rejects embedded URL credentials (`user:pass@host`); uses bounded redirects (max 5 hops) while stripping `Authorization`, `X-API-Key`, and `X-Emby-Token` on cross-origin redirects; and retries transient GET failures once.
- **ZIP Slip & Archive Bounds (`EcosystemProtocolParsers.kt`, `AkariRepository.kt`)**: Rejects `..`, leading `/`, and `\` path traversal entries in both Aidoku `.aix` inspection (256 entries / 16 MB max) and SAF local CBZ/ZIP imports (50 MB extracted cap).
- **Secret Redaction**: Bearer tokens and API keys (`apiToken`, `X-API-Key`, `X-Emby-Token`, Basic auth) are stored in DataStore (`AkariPreferences`), never hardcoded, and redacted from health summaries and HTTP error diagnostics.
- **Repository Trust (`RepositoryTrust`)**: Newly added repositories default to `UNVERIFIED` and disabled until explicitly reviewed/trusted (`USER_TRUSTED` or `SIGNATURE_VERIFIED`).
- **XML Hardening (`EcosystemProtocolParsers.kt`)**: OPDS 1.2 Atom and RSS 2.0 / Atom XML feeds are parsed with `DocumentBuilderFactory` configured with `disallow-doctype-decl` and external entity resolution disabled to prevent XXE attacks.

## 3. Unified Content Pipelines

- **Manga / Comic / Webtoon -> Akari Reader (`ReaderScreen.kt`)**: `AkariRepository.openEcosystemMangaOrNovelUnitInAkari` resolves `EcosystemPage` URLs, caches them per unit in `filesDir/ecosystem_pages/*.json`, persists the `MangaEntity` and `ChapterEntity` in Room, and opens `ReaderScreen` where Coil renders remote images cleanly.
- **Novel / Light Novel -> Akari Novel Reader (`ReaderScreen.kt`)**: `resolveNovelText` extracts structured paragraphs from HTML/JSON/OPDS responses, stores plain text in `ChapterEntity.textContent`, and opens Akari's `NOVEL_TEXT` reader with glossary/AI translation support.
- **Anime / Video -> Media3 ExoPlayer (`AnimePlayerScreen.kt`)**: `resolveAnimeStreams` resolves HLS (`application/x-mpegURL`) and MP4 streams plus optional WebVTT/SRT subtitle tracks and quality variants, launching `AnimePlayerRoute` backed by AndroidX Media3 `ExoPlayer` and `PlayerView` with lifecycle pause/release and Room watch history recording.

## 4. Verification Strategy

Automated tests in `app/src/test/java/com/akari/reader/` validate:
1. **`EcosystemContractAndInventoryTest`**: 33 unique descriptors with zero `.akari.local`/`.invalid` URLs, explicit `requiredConfiguration`, Play permission enforcement, strict cross-content negative gating, install/enable/disable/duplicate/upgrade/uninstall lifecycle, failed-update SHA-256 & corrupted `.aix` transactional rollback, ZIP slip rejection, honest unconfigured `verifyAllEcosystems` (`CONFIGURATION_REQUIRED` / `PARTIAL`, zero false promotions), and format-specific parsers.
2. **`EcosystemProtocolMockServerTest`**: OkHttp `MockWebServer` integration covering Komga (`X-API-Key`), Kavita (JWT login + search/chapters/pages), LANraragi (Base64 Bearer), YACReaderLibrary, OPDS, Calibre (Basic auth), LNReader, Jellyfin (`X-Emby-Token`), Stremio Addon, Seanime, MangaDex API v5 (pagination), Suwayomi/Mihon bridge (`NATIVE_FULL` / `BRIDGED_FULL`), native repository index sync (`index.min.json`, `plugins.json`), SSRF & cross-origin redirect header stripping, and 404 -> `NETWORK_UNAVAILABLE` error recovery.
3. **`AkariUniversalEcosystemRobolectricTest`**: Robolectric + Compose UI + file-backed Room persistence tests verifying lazy runtime startup, Room restart persistence (`InstalledExtensionEntity`, `EcosystemVerificationEntity`, `MIGRATION_1_2`), library preservation on uninstall, `UniversalExtensionsScreen` honest counters/evidence UI, and bundled catalog asset parity.
