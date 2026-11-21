# AKARI Full Application Audit

**Repository:** `avirupgaming59-hue/Akari`  
**Branch:** `akari-phase-2`  
**Audit type:** Static source and repository-configuration audit  
**Status:** In progress — not a release sign-off

This audit separates code that exists from behavior that has actually been exercised. A source file or passing browser mock does not prove a feature works in the Android application.

## Executive findings

| Area | Static finding | Verification status |
|---|---|---|
| Mihon UI/navigation | Existing Mihon screens and navigation remain in the codebase | Source presence checked; complete native UI traversal not yet tested |
| Manga reader | Existing Mihon reader, page loaders and viewer modes are present | Runtime reading workflows not yet tested |
| Extension stores | Store index parsing, repository persistence, listing retrieval and refresh are present | Dedicated end-to-end store tests not found |
| APK extensions | Package installer, private extension loading, signature trust and Shizuku installer paths are present | Device-level install/update/uninstall matrix not yet tested |
| Anime playback | No Media3/ExoPlayer/VLC playback implementation or anime playback screens/dependencies found in the inspected app source/build configuration | Not implemented in this branch |
| Novel reading | EPUB loader and parser exist, but the reader extracts images from EPUB XHTML pages; it does not render EPUB text as a full prose reader | Full novel reading not implemented |
| Extension API scope | `source-api` models manga, chapters, manga pages and image pages | Not sufficient for anime episodes/streams/subtitles or text-novel chapters |
| Automated coverage | 11 Kotlin/Java test source files found in the repository tree; instrumentation coverage includes launcher foreground and deep-link sanitizer tests | Insufficient for the requested full-app audit |

## Verified code issues fixed on this branch

1. **Extension loading swallowed coroutine cancellation.**  
   `ExtensionLoader.loadExtensionCatching` and the source-class construction block caught `Throwable` without rethrowing `CancellationException`. Cancellation is now rethrown so canceled loading jobs do not get converted into ordinary extension failures.

2. **PackageInstaller session size was set after session creation.**  
   The installer now obtains the APK size and sets it on `SessionParams` before calling `createSession`, so the session receives the intended size metadata.

3. **Shizuku disconnection could silently skip an install.**  
   The installer now marks itself not ready and stops its service on shell disconnection; the install path also fails explicitly if the shell interface is unavailable instead of silently continuing and deleting the temporary APK.

These are targeted source fixes. Their compile/runtime verification is pending the CI runs triggered by the commits.

## High-priority implementation gaps

### P0 — Anime playback
No actual video playback implementation was found in the app's source/dependency scan. MyAnimeList-related classes are tracking integration, not video playback. A real feature needs a playback model, stream resolver contract, Media3 player integration, subtitle/audio/quality selection, lifecycle handling, and tests. The design must respect source-site permissions and must not bypass access controls.

### P0 — Full novel reading
The current EPUB path extracts image assets from XHTML spine pages. That is not equivalent to rendering chapter text, preserving paragraphs/formatting, handling navigation/TOC, bookmarks, typography, or text selection. A separate text-document reader and a novel-capable source contract are needed.

### P0 — Unified media extension contract
The existing Mihon source API is manga-oriented: manga catalogue/search, chapters, and image pages. It cannot directly express anime episodes, stream variants, subtitles, or text-novel chapters. These require a capability-based media contract and adapters; pretending existing APK extensions already support these media types would be incorrect.

### P1 — Extension store and installer regression suite
Add tests for legacy and modern index formats, JSON/ProtoBuf/gzip responses, redirect chains/cycles/limits, malformed records, duplicate repositories, refresh failures, signing-key trust, APK signature mismatch, update/downgrade rules, cancellation, package-installer results, Shizuku disconnect, and Android API 30 behavior.

### P1 — Native UI and reader regression coverage
The current instrumentation tests do not navigate through the full app. Add deterministic tests for onboarding, all five primary destinations, repository management, extension installation states, source browsing, manga details, reader modes/settings, history, backup/restore, and relevant dialogs/error/empty states.

## CI interpretation

The Playwright browser simulator is a separate mock/simulator test. It is not a native Compose UI test and does not prove Android screens or extension runtime behavior. Release confidence requires successful debug/release builds, lint, unit tests, API 30 emulator instrumentation, and targeted install/reader tests. A physical Android 11 low-memory device check is still required before claiming device compatibility.

## Release gate

Do not mark AKARI complete until:
- all P0 gaps are implemented or explicitly excluded from the release scope;
- P1 regression suites pass;
- debug and release APK builds and lint pass;
- API 30 emulator instrumentation passes;
- extension install/update/trust workflows are exercised;
- manga and EPUB reader workflows are exercised;
- native UI traversal is recorded;
- limitations and source compatibility are documented.
