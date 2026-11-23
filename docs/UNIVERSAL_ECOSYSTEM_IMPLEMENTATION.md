# Akari Universal Ecosystem Integration

## Scope of this implementation

This branch adds the first code layer for a single Akari-facing model of manga/comic,
novel/light-novel, anime/video, and third-party extension repositories.

### Added in this branch

- ExtensionEcosystem now catalogues Mihon, Tachiyomi, Aniyomi, Fushi, SCANCORE,
  Tsuki, Mangayomi, CloudStream, Aidoku, Paperback, Sora, Suwatte, Kotatsu,
  Kototoro, Legado, LNReader, Shosetsu, Futon, and other previously listed ecosystems.
- UniversalRepositoryManifest validates repository IDs, HTTPS index URLs, declared
  ecosystems/content types, and optional SHA-256 signing-key fingerprints.
- UniversalRepositoryRegistry provides duplicate detection, explicit user trust,
  enable/disable, revocation, and removal. It is in-memory; persistence is not yet wired
  to the app's database/preferences layer.
- UniversalExtensionAdapterRegistry reports compatibility only when a reviewed adapter
  has been registered. Listing an ecosystem does not imply its binaries can run in Akari.
- AkariUniversalSettings unifies manga/comic, novel/light-novel, video-player, and
  extension settings models, with normalization for imported values.
- UniversalSettingsScreen provides the initial Compose settings surface. It still needs
  an entry in the app's existing navigation/settings graph and persistent storage.

## Compatibility and safety boundary

Different reader apps use different extension APIs, package formats, runtimes, and
licensing terms. An APK from another app is not automatically a compatible extension.
Akari must not install or execute arbitrary APK/DEX/JavaScript/WASM packages merely
because a repository lists them. Each supported ecosystem needs a reviewed adapter
that translates catalogue metadata and content operations into Akari's own interfaces.

Repositories are untrusted until the user explicitly trusts them. Revoked repositories
cannot be re-enabled by the normal trust action. Imported settings cannot enable
third-party code execution or adult content; the safe-content filter remains enabled.

## Remaining integration work

1. Wire UniversalSettingsScreen into the actual settings navigation graph.
2. Persist AkariUniversalSettings using the project's existing preferences/DataStore pattern.
3. Add repository add/edit/remove UI and fetch/parse repository indexes over HTTPS.
4. Implement adapters one ecosystem at a time, starting with the native Mihon/Tachiyomi
   source API already used by the app, then add bridges only where upstream APIs are understood.
5. Add unit tests for manifest validation, duplicate repository handling, trust/revocation,
   adapter matching, and settings normalization.
6. Run the project's full Gradle checks and Android build in Codespaces; this branch has
   not yet been build-verified.

## Attribution

The Akari repository is Mihon-derived. Preserve the upstream Apache-2.0 license and
required notices for all reused or adapted Mihon code. New Akari files in this branch
are original integration scaffolding.