# AKARI Phase 2 — Feature Implementation and Verification

This document is the execution contract for the second development phase. The Mihon baseline remains the reference implementation; do not replace its navigation, visual language, reader, library, downloads, backups, source APIs, or existing settings.

## Required product scope

### 1. Preserve the Mihon baseline
- Keep existing screens, navigation routes, reading modes, library behavior, source browsing, extension installation, downloads, categories, tracking, migration, backup/restore, and accessibility behavior.
- Any new entry point must fit the existing More/settings navigation rather than replacing it.
- Preserve Apache-2.0 notices and Mihon attribution.

### 2. AKARI AI Workspace
- A first-party AI workspace owned by AKARI, separate from third-party integrations and extension code.
- Chat history, new conversation, streaming responses, model/provider selection, prompt presets, clear/export controls, and visible usage/error states.
- Provider configuration supports compatible API endpoints and model IDs.
- Never ship provider secrets in source code, BuildConfig, logs, crash reports, or repository files. Store credentials using Android Keystore-backed encryption; redact them from diagnostics.
- Add request timeouts, cancellation, bounded context, rate/usage controls, and explicit user consent before network requests.

### 3. AI Extension Builder
- Describe an extension in natural language, select target ecosystem/API, and generate a project scaffold.
- Show generated files and diffs before accepting them.
- Validate package metadata, manifest, permissions, dependencies, API compatibility, and signatures.
- Build/test in an isolated CI job; never execute generated extension code inside the app during authoring.
- Require explicit user confirmation before installing/importing a generated package.
- Display provenance, permissions, and trust warnings.

### 4. Extension Store and repositories
- Retain Mihon's supported extension repositories and installation system.
- Add a distinct AKARI store catalogue layer with repository management, search, filters, update state, source provenance, and safety metadata.
- Do not claim support for an ecosystem unless its package format/runtime is implemented and tested.
- Do not bypass signature/trust checks.

### 5. Manga OCR and translation
- OCR page regions with selectable source/target languages.
- Translation preview and reader overlay; preserve original page and allow overlay off/on.
- Handle RTL/Bengali text, vertical Japanese text, image rotation, retries, and offline OCR where supported.
- Send page content to external AI/OCR providers only after user opt-in; provide privacy notice and avoid uploading whole libraries automatically.

### 6. Complete settings
- AI provider/endpoint/model and credential management.
- Extension repositories/store and trust controls.
- OCR/translation languages and overlay behavior.
- Existing appearance, themes, app language, reader, library, downloads, tracking, security, network, storage, backup, and about settings remain intact.
- Add Bengali localization for new user-facing strings.

### 7. Device and performance target
- Android 11 / API 30 compatibility.
- Low-memory behavior appropriate for entry-level Android devices: bounded image/OCR work, cancellation, paging, no unnecessary background services, and graceful fallback when model/network is unavailable.

## Required engineering gates

1. Design and implement one vertical slice at a time; do not add empty placeholder controls as completed features.
2. Unit tests for provider configuration, credential redaction, request parsing, OCR/translation state, repository metadata, and extension validation.
3. Instrumentation tests for navigation, settings persistence, reader overlay, and extension-store flows.
4. Static analysis, formatting, dependency/license review, and secret scanning.
5. Build debug and release variants with a real Android SDK.
6. Run emulator smoke/regression tests at API 30 and a current Android API; capture test reports and logs.
7. Test on the user's target device only when an actual device session is available.
8. Publish APK artifacts only after build and test gates pass.

## Acceptance rule

A feature is complete only when its implementation, persistence/network behavior, error states, accessibility, tests, and verification evidence are present. A screen mock-up or successful source upload is not completion.
