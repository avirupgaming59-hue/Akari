# AI Studio execution prompt — Tsuki upstream integration into Akari

You are working in the private repository `avirupgaming59-hue/Akari`, on branch `main`.

## 0. Load the staged upstream source first

This repository contains a pinned Git submodule:

- Path: `third_party/tsuki-for-akari`
- Remote: `https://github.com/avirupgaming59-hue/Tsuki-for-Akari.git`
- Branch reference: `devel`
- Pinned commit: `60423b9f18697c74795007255ddb7030bd7c01b8`

Initialize it before auditing:

```bash
git submodule update --init --recursive
```

Read these files before changing code:

- `.migration/TSUKI_IMPORT_GUIDE.md`
- `.migration/TSUKI_IMPORT_MANIFEST.json`
- `third_party/tsuki-for-akari/LICENSE`
- `third_party/tsuki-for-akari/README.md`
- `third_party/tsuki-for-akari/AGENTS.md`
- `third_party/tsuki-for-akari/app/build.gradle`
- `third_party/tsuki-for-akari/settings.gradle`

The manifest records every upstream tracked file path, blob SHA, byte size, and mode. The pinned upstream snapshot contains 2,450 tracked files, 1,460 Kotlin files, 812 XML files, 2,265 app main-source files, and 214 Android XML layout resources.

## 1. Mission

Perform a full source audit of the staged Tsuki repository and integrate every technically valuable, compatible feature into Akari. Do not merely write a plan: after the audit, implement the integration in Akari's existing architecture, with tests and documentation.

The user wants the useful UI, AI, extension, WebView/browser, reader, backup, and tracking capabilities available in Akari. The user's instruction is not permission to break existing Akari functionality, overwrite its app identity, or bypass security and licensing requirements.

## 2. Akari constraints — preserve these

- Keep Akari's application identity, package/namespace, signing configuration, app branding, and existing Gradle project.
- Akari is a Kotlin + Jetpack Compose + Material 3 Android app targeting Android 11 / API 30+.
- Preserve existing navigation, data models, Room schema and migrations, reader workflows, extension ecosystem registry, AI Workspace, security controls, and tests.
- Do not replace Akari's root `settings.gradle.kts`, root Gradle build, app module, manifest, or dependency catalog with Tsuki's versions.
- Do not import Tsuki's complete app module wholesale or rename Akari to Futon/Tsuki.
- Avoid duplicate implementations: inspect the current Akari implementation before porting each capability. Reuse, adapt, or improve existing Akari code where it already covers the requirement.

## 3. Required audit and migration work

### A. UI and all 214 XML layouts

Audit all 214 XML files under the upstream app's `app/src/main/res/layout/` (also inspect any layout-qualified folders), and trace every referenced resource and class:

- drawable/mipmap assets, colors, dimens, strings, styles, themes, menus, navigation XML;
- custom Views, adapters, fragments, ViewBinding IDs, event handlers, and activity/fragment owners;
- resource qualifiers and API-specific behavior.

For every layout, record one disposition in a machine-readable report:

1. Port to Jetpack Compose;
2. Keep as XML behind a justified Android View interop boundary;
3. Replace with an existing Akari screen/component;
4. Reject as obsolete/duplicate/unreferenced, with reason.

Do not bulk-copy XML files into Akari's resources without their dependencies and owning code. Convert the visual system and interactions into Akari's existing Material 3 / Compose design language. Keep settings in the appropriate existing settings destinations; do not add a new bottom-navigation destination just because Tsuki has a screen for it.

### B. AI-assisted source creation

Audit and migrate the useful workflow from:

- `GeminiSelectorAnalyzer`;
- list/detail/chapter/page selector inference;
- search and pagination selector inference;
- HTML/DOM normalization and selector validation;
- confidence reporting and user review/confirmation.

Use Akari's existing AI Workspace/provider abstraction. Never hard-code API keys or require the user to paste a secret into source code. Keep provider selection and key management in the existing secure settings model. Add clear privacy disclosure before sending site HTML to a remote model; minimize and redact submitted content. Verify current model IDs and endpoint availability rather than copying a stale endpoint. AI-generated selectors must be treated as untrusted suggestions and require validation and user approval.

### C. Extension runtime and source ecosystems

Audit:

- QuickJS JavaScript runner and Kotlin network bridge;
- JSON/template runner;
- Dart runner and actual dependency availability;
- Mihon/Tachiyomi extension compatibility bridge;
- repository index parsing, extension metadata, import/update/enable/disable flows;
- source adapters and category separation for manga, anime/video, and novels.

Integrate only compatible capabilities into Akari's existing universal extension architecture. Do not weaken Akari's zero-dynamic-code-loading security model. In particular, do not enable arbitrary APK/DEX/JAR/SO/script execution merely to reproduce an upstream bridge. Prefer safe metadata/protocol compatibility and sandboxed declarative/network adapters. Enforce explicit permissions, HTTPS policy, host allowlists where appropriate, resource quotas, cancellation, and execution timeouts. Resolve every runtime dependency explicitly and add tests. Do not claim Dart support if its runtime cannot actually be built and tested.

### D. Browser, WebView, and passive source learning

Audit and adapt:

- browser navigation, address/search, history, cookies, session persistence;
- JS-rendered page retrieval using WebView;
- page classification (list/detail/chapter);
- passive browsing observation and user-consented source learning;
- universal pattern and selector detection (including CMS/theme patterns);
- visual selector/rule builder with preview and validation;
- EasyList/EasyPrivacy network and cosmetic filtering;
- Cloudflare/manual human verification workflow.

All browsing observation must be transparent, opt-in, and controllable. Do not bypass CAPTCHAs, authentication, paywalls, or access controls. Correctly clear both app-managed cookie state and Android WebView CookieManager state when the user requests cookie deletion. Keep WebView isolated and validate navigation origins, downloads, file access, JavaScript bridges, and URL schemes.

### E. Manga reader

Audit and integrate useful reader controls and behaviors:

- page mode, vertical/webtoon mode, double-page, RTL/LTR;
- tap zones, page grid, chapter navigation, orientation;
- zoom, color filters, overlays, reader toolbar transparency/opacity;
- page position persistence and restoration.

Keep Akari's current reader and accessibility behavior. Add parity only where it improves the current implementation.

### F. Novel reader

Audit local and online novel support, including EPUB parsing and reading order, TXT/Markdown/HTML/FB2/PDF where supported, chapter detection, TOC, cover, bookmarks, progress, fonts, margins, alignment, themes, and continuous/horizontal reading. Preserve Akari's existing multilingual and Bengali chapter detection and reader support. Reuse existing parsing where stronger; do not regress it.

### G. Backup and external integrations

Audit backup/restore, scheduled backups, external storage, backup indexing, Telegram uploader, and coverage of history/favorites/bookmarks/categories/source metadata. Keep secrets out of logs and backups unless explicitly encrypted and user-approved.

Audit AniList, MyAnimeList, Kitsu, Shikimori, and Discord integrations. Reuse Akari's existing tracking interfaces and OAuth/session handling; never embed client secrets or weaken token storage.

## 4. Mandatory security and correctness checks

Verify these upstream findings directly in code and tests; do not assume they are fixed:

- Gemini endpoint/model identifier may be stale.
- Dart runtime dependency may be absent or unresolved.
- Blank expected extension fingerprints may be accepted as trusted.
- Cookie deletion may clear only preferences and not actual Android WebView cookies.
- JavaScript execution may lack a hard timeout/cancellation path.
- A selector matching DOM nodes does not establish that the extracted values are semantically correct.

Fix issues in the migrated implementation. Fail closed on missing/invalid fingerprints where trust is required. Add timeouts, memory/stack/network limits, cancellation, safe error handling, and tests. Do not expose API keys, cookies, OAuth tokens, personal reading history, or private site data in logs.

## 5. Licensing — mandatory gate

The staged Tsuki source is GNU GPL-3.0. Akari currently declares Apache-2.0. Apache-2.0 and GPL-3.0 are compatible for combination, but distributing a combined derivative requires GPL-3.0 compliance for the combined work and preservation of applicable notices and source availability obligations.

Before copying or modifying GPL-covered code into Akari's main source tree:

1. Produce a file-level license and provenance report.
2. Separate upstream GPL code from independently authored Akari code and third-party dependencies.
3. Explain the distribution/relicensing consequences.
4. Do not silently relicense upstream code as Apache-2.0 or remove copyright/license notices.
5. If the project's chosen distribution terms cannot comply with GPL-3.0, do not copy the GPL implementation. Instead implement an independently designed compatible feature from requirements and public behavior without copying protected expression.

Do not stop the entire audit because of this gate: complete the source inventory, layout disposition, compatibility analysis, and independently implementable work. But do not merge GPL-derived code until the license decision is documented.

## 6. Execution sequence

1. Confirm the working branch and clean/dirty status. Do not discard existing changes.
2. Initialize the submodule and verify its HEAD equals the pinned commit.
3. Inventory Akari's current implementation and map each upstream capability to an existing Akari module.
4. Produce:
   - `.migration/TSUKI_FILE_AUDIT.md`
   - `.migration/TSUKI_LAYOUT_DISPOSITION.csv`
   - `.migration/TSUKI_LICENSE_AND_DEPENDENCY_REPORT.md`
   - `.migration/TSUKI_SECURITY_FINDINGS.md`
5. Implement the highest-value compatible migrations in small, reviewable commits. Avoid giant unreviewable rewrites.
6. Add unit/integration/UI tests for each migrated capability.
7. Run formatting, static analysis, unit tests, lint, and the Android API 30+ debug build. Report actual command outputs and failures.
8. Verify navigation and core reader flows with screenshots/emulator or device testing if available. Do not fabricate screenshots or test success.
9. Update Akari documentation and implementation status with exact completed/deferred items.
10. Summarize every changed path, feature, test result, unresolved issue, and license decision.

## 7. Acceptance criteria

- All 214 upstream XML layouts have an explicit disposition and dependency analysis.
- Every valuable feature family listed above has a source-to-Akari mapping and a clear implemented/deferred decision.
- Akari's existing application identity, Compose architecture, API 30+ baseline, data, security, and existing functionality remain intact.
- No secrets, unsafe dynamic code loading, access-control bypasses, or unverified claims are introduced.
- GPL-derived code is not merged without a documented licensing decision.
- Tests and build results are real, reproducible, and accurately reported.

Start by initializing the submodule and auditing the repository. Then proceed to implementation; do not respond with a plan alone.
