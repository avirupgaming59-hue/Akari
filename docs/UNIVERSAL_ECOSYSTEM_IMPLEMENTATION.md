# Akari Universal Ecosystem Integration

## Implemented in this branch

- Unified serializable settings models for manga/comic, novel/light-novel, anime/video, and extension preferences.
- Persistent settings storage using the app's existing PreferenceStore abstraction, with bounded-value normalization and safe defaults.
- Universal Settings is connected to the app's Navigation 3 graph and exposed from the main Settings list.
- Repository management UI supports adding HTTPS repository metadata URLs, duplicate detection, explicit trust, revocation, and removal.
- Repository metadata is persisted locally. New entries start unverified and disabled.
- A bounded JSON repository-index parser validates schema, manifests, duplicate IDs/URLs, and a 1 MB input limit.
- A reviewed native Mihon APK adapter is registered against the existing Mihon-derived ExtensionManager/ExtensionLoader path. Existing APK signature and user-trust checks remain authoritative.
- Adapter registry rejects compatibility claims unless an actual adapter is registered.
- Unit tests cover settings normalization, repository validation/trust lifecycle, index parsing, and adapter matching.

## Compatibility boundary

The native adapter currently covers the Mihon Android APK extension API only. The presence of an ecosystem name in the catalogue does not make its package format or API compatible. Aniyomi, Fushi, SCANCORE, Tsuki, Mangayomi, CloudStream, Aidoku, Paperback, Sora, Suwatte, Kotatsu/Kototoro, Legado, LNReader, Shosetsu, Futon, and other ecosystems still require separate reviewed adapters.

Akari does not execute arbitrary APK/DEX/JavaScript/WASM packages because a repository lists them. Imported settings cannot enable third-party code execution or adult content. Repositories remain disabled until the user explicitly trusts them.

## Remaining work before a release

1. Implement repository index network fetching and a full extension-catalogue index format; current repository UI stores and manages source metadata but does not sync remote catalogue contents.
2. Add cryptographic repository index signature verification and key rotation/revocation policy.
3. Implement and test adapters for additional ecosystems one at a time.
4. Connect novel and video settings to actual reader/player implementations as those modules are added.
5. Run full Gradle checks, lint, unit tests, and a signed Android build; no successful build or APK artifact has been verified for this branch.

## Attribution

The Akari repository is Mihon-derived. Preserve the upstream Apache-2.0 license and required notices for all reused or adapted Mihon code. New Akari integration files remain subject to the repository's licensing policy.
