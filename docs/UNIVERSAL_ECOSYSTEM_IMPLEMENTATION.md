# Akari Universal Ecosystem Integration

## Implemented in this branch

- Unified serializable settings models for manga/comic, novel/light-novel, anime/video, and extension preferences.
- Persistent settings storage using the app's existing PreferenceStore abstraction, with bounded-value normalization and safe defaults.
- Universal Settings is connected to the app's Navigation 3 graph and exposed from the main Settings list.
- Unsupported reader/player preference controls are not exposed as functional settings: manga uses Mihon's existing settings, while novel and video runtime settings await those runtimes.
- Repository management UI supports adding HTTPS repository metadata and catalogue URLs, optional pinned key fingerprints, explicit trust, enable/disable, revocation, removal, and manual sync.
- Repository metadata and discovered catalogue entries are persisted locally. New repositories and discovered repositories start unverified and disabled.
- Repository index and extension catalogue have separate parsers and schemas. Catalogue records are validated against the repository's declared ecosystems/content types and matched against reviewed compatibility declarations; this does not make catalogue records installable.
- Signed documents use an RSA-SHA256 signature over the exact UTF-8 payload bytes. The public-key SHA-256 fingerprint must match a user-supplied pin; a pinned repository rejects unsigned documents. Unpinned unsigned metadata is accepted only after explicit repository trust.
- The HTTPS client bounds documents, manually follows at most five HTTPS-only redirects, rejects redirect cycles and credential-bearing URLs, and preserves coroutine cancellation.
- The native Mihon APK compatibility declaration is backed by the existing Mihon-derived ExtensionManager/ExtensionLoader path. Existing APK signature and user-trust checks remain authoritative.
- An explicitly trusted repository can add its declared Mihon store through the existing `ExtensionStoreRepository`; catalogue metadata never bypasses the existing installer or APK-signature checks.
- Repository sync re-checks repository identity, pin, trust, and enablement after network access before persisting metadata.
- The compatibility registry reports a match only when a reviewed compatibility profile is registered.
- Duplicate adapter registries were consolidated into one universal compatibility registry. Resolution now rejects invalid manifests, missing content declarations, and unsupported declared host platforms.
- ExtensionManager rethrows coroutine cancellation during extension loading, store discovery, and update checks.
- Focused test source now covers repository document signatures, catalogue validation, adapter compatibility, repository validation, and settings normalization. Tests were not executed during this implementation phase.

## Compatibility boundary

The native compatibility profile covers the Mihon Android APK extension API only. The presence of an ecosystem name in the catalogue does not make its package format or API compatible. Aniyomi, Fushi, SCANCORE, Tsuki, Mangayomi, CloudStream, Aidoku, Paperback, Sora, Suwatte, Kotatsu/Kototoro, Legado, LNReader, Shosetsu, Futon, and other ecosystems still require separate reviewed integrations.

Akari does not execute arbitrary APK/DEX/JavaScript/WASM packages because a repository lists them. Imported settings cannot enable third-party code execution or adult content. Repositories remain disabled until the user explicitly trusts them.

The signing fingerprint is an out-of-band pin entered by the user. There is no automatic key rotation or network key-revocation service: replacing a pin requires removing and re-adding the repository with the new fingerprint. This metadata signature is separate from the existing Mihon APK certificate trust check.

An extension catalogue is metadata discovery only; its entries do not contain an installable artifact contract. Only a declared native Mihon store can be handed to the existing Mihon extension store and installer pipeline.

## Remaining work before a release

1. Implement a reviewed adapter/runtime for any additional ecosystem before claiming it compatible. The ecosystem enum alone is descriptive, not support.
2. Provide an installable artefact schema and an explicit, reviewed bridge to the native Mihon extension catalogue for any additional package ecosystem. Arbitrary APK/DEX/JavaScript/WASM execution remains prohibited.
3. Implement real novel/light-novel ingestion and reading (local EPUB/HTML/TXT import, text rendering, navigation, bookmarks/progress, and reader UI). Current novel preferences do not power a novel reader.
4. Implement real anime/video catalogue and playback infrastructure (source contract, supported media engine, subtitles, playback progress, and episode navigation). Current video preferences do not power a player.
5. Add in-app signing-key rotation and a key-revocation policy if repositories require unattended key changes.
6. Run full Gradle checks, lint, unit tests, device tests, and a signed Android build after the JDK/Android SDK environment is available. The latest recorded Actions run failed before jobs started, so no successful build or APK artifact has been verified for the current branch.

## Attribution

The Akari repository is Mihon-derived. Preserve the upstream Apache-2.0 license and required notices for all reused or adapted Mihon code. New Akari integration files remain subject to the repository's licensing policy.
