# AKARI Universal Extension Ecosystem — Architecture Contract

Branch: `akari-phase-2`
Status: architecture contract; implementation is not complete.

## Product goals

- Keep Mihon/Tachiyomi Android extension compatibility as the native Android path.
- Allow other extension ecosystems to be integrated through explicit adapters where their formats, licenses, runtimes and APIs permit.
- Add a distinct iOS compatibility layer only for ecosystems that need platform-specific packaging/runtime/network access. Do not add an unnecessary Android wrapper layer.
- Support user-added repositories and user-created extensions.
- Keep extension discovery, extension execution, installation and AI generation as separate trust boundaries.

## Capability-based model

Every ecosystem adapter must declare capabilities instead of claiming universal binary compatibility:

- catalogue discovery
- metadata and search
- manga/detail/chapter listing
- page/image resolution
- configurable filters
- authentication/session support
- download support
- reader hand-off
- install/update/uninstall
- platform and runtime requirements

An adapter must return an explicit unsupported-capability result instead of silently approximating missing behavior.

## Platform routing

| Ecosystem / format | Android strategy | iOS strategy |
|---|---|---|
| Mihon/Tachiyomi Android APK extensions | Native existing Android extension runtime and signature/trust checks | No direct APK execution; compatible sources must be ported or exposed through a safe remote/API adapter |
| JavaScript/TypeScript source adapters | Sandboxed, capability-limited JS runtime only after security design and API review | Separate JS runtime adapter if supported by the chosen iOS runtime and App Store constraints |
| Web/API source adapters | Shared declarative HTTP/HTML adapter where permitted | Reuse protocol definitions with iOS networking adapter |
| Other native Android extensions | Native adapter only if ABI/runtime/signature contract is compatible | Not binary-compatible; port or remote adapter required |
| iOS-native extension packages | Not executable as iOS binaries on Android | Dedicated iOS adapter/host required |

## AI Extension Builder modes

1. **One website → one extension**: inspect a public website, identify catalog/search/detail/chapter/page flows, generate one source adapter, run validation, show preview and require approval.
2. **Multiple websites → one extension bundle**: let the user select any number of discovered websites; generate one extension package with separately named sources. No arbitrary product-level website-count cap; enforce transparent resource, request-rate and timeout limits.
3. **Manga intent → source discovery → selected bundle**:
   - Ask for genres/tags/language/status/content preferences and other non-sensitive catalogue filters.
   - Search installed extensions and configured repositories first.
   - If no suitable results are found, search public websites.
   - Show discovered site names, language, available catalogue features, access limitations and trust warnings.
   - User selects the sites.
   - Generate and validate the selected sources as one extension bundle.

## Trust and security requirements

- AI output and fetched website content are untrusted input.
- Do not execute generated code during discovery or preview.
- Use static validation, dependency allowlists, strict network host permissions, resource/time limits and an isolated runtime.
- No arbitrary filesystem, shell, reflection, accessibility-service or cross-app access from an extension.
- Require explicit user review and approval before installation or enabling.
- Verify package signatures and repository trust; never bypass Mihon signing/trust checks.
- Keep AI provider credentials on a controlled backend; never embed provider secrets in the APK or extension package.
- Respect website terms, robots/access restrictions, copyright and privacy. Do not bypass logins, CAPTCHAs, paywalls or access controls.
- Store user-created source code and generated artifacts with provenance, source URLs, version, permissions and audit log.
- Provide disable, uninstall, revoke permissions and rollback.

## Implementation sequence

1. Finish and record the UI/UX audit gates in `AKARI-UI-UX-AUDIT.md`.
2. Define stable cross-platform extension contracts and capability negotiation.
3. Implement Android adapters first without destabilizing Mihon APK compatibility.
4. Add repository/catalogue federation and source metadata.
5. Add the AI Builder workflow and server-side orchestration.
6. Add the three builder modes and source-selection review.
7. Add safe runtime, signing, permissions and approval flow.
8. Add platform-specific iOS adapter only for formats requiring it; document unsupported binaries.
9. Add unit, integration, security, API 30 emulator and regression tests.
10. Update user-facing documentation and release notes only after tests pass.

## Non-goals / honesty rules

- "All ecosystems" means a pluggable adapter architecture and a growing set of tested adapters, not a promise that every third-party binary can run on every OS.
- A website is not automatically convertible if it depends on private APIs, inaccessible content, complex client-side execution, login, CAPTCHA or prohibited scraping.
- A generated extension is not trusted merely because an AI produced it.
- Do not advertise the builder as finished until generation, validation, approval, install, update, disable and uninstall work end to end.
