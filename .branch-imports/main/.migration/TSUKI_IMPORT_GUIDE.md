# Tsuki upstream import staging for Akari

## What is staged

The complete upstream repository is attached as a pinned Git submodule at `third_party/tsuki-for-akari`.

- Upstream: https://github.com/avirupgaming59-hue/Tsuki-for-Akari
- Branch at import: `devel`
- Pinned commit: `60423b9f18697c74795007255ddb7030bd7c01b8`
- Upstream license: GNU GPL-3.0
- Full tracked-file inventory and blob SHAs: [TSUKI_IMPORT_MANIFEST.json](TSUKI_IMPORT_MANIFEST.json)

Inventory at the pinned commit:
- 2,450 tracked files
- 1,460 Kotlin files
- 812 XML files
- 2,265 files under `app/src/main/`
- 214 Android XML layout resources

## Important: this is a source staging import, not a completed merge

The submodule preserves the complete upstream source and exact commit without overwriting Akari files. Do not copy the Tsuki app module wholesale over Akari. Audit and selectively integrate features into Akari's existing architecture.

## Mandatory audit before integration

1. Read the upstream `LICENSE`, `README.md`, `AGENTS.md`, `app/build.gradle`, `settings.gradle`, version catalog, manifest, and module boundaries.
2. Produce a source-to-Akari mapping for every selected module, Kotlin package, resource, manifest entry, Gradle dependency, permission, provider, service, receiver, database migration, and navigation destination.
3. Inspect all 214 XML layouts and their referenced drawables, styles, dimensions, strings, themes, custom views, adapters, and view-binding IDs. Do not import orphaned layouts.
4. Audit the AI-assisted Gemini selector analyzer, QuickJS and JSON extension runners, Dart runner and its dependency resolution, Mihon/Tachiyomi APK bridge, browser/WebView, passive source learning, universal selector detection, ad blocking, Cloudflare user-verification flow, manga reader, novel reader, backup, and tracking integrations.
5. Preserve Akari's existing app identity, Compose UI, API 30+ compatibility, navigation, database schema, security model, and working features. Convert UI concepts to Compose where appropriate; XML layouts may be retained only where a justified Android View interop boundary is designed.
6. Resolve licensing before copying or modifying upstream code. The upstream is GPL-3.0 while Akari is Apache-2.0. Apache-2.0 code can be combined with GPL-3.0, but distributing a combined derivative requires GPL-3.0 compliance for the combined work and preservation of notices. Do not silently relabel upstream code as Apache-2.0.
7. Treat the known review findings as blockers to verify, not assumptions: the Gemini model endpoint may be stale; the Dart runtime dependency may be missing; blank extension fingerprints may pass trust; cookie clearing may not clear Android CookieManager state; JS execution timeout enforcement needs verification; selector matching does not prove semantic correctness.
8. Create tests and a migration report. Integrate in small, reviewable commits. Do not claim successful build/runtime verification until CI and device/emulator tests actually pass.

## Deliverables required from the AI integration pass

- A complete feature inventory with source file paths.
- A dependency/license/security compatibility matrix.
- A UI layout disposition table for all 214 XML layouts: port to Compose, keep with View interop, replace with existing Akari UI, or reject as obsolete.
- A module-by-module implementation plan and actual code changes.
- Tests for migrated behavior and a final build report.

## Source inventory

See `TSUKI_IMPORT_MANIFEST.json` for the exact pinned path, blob SHA, byte size, and file mode of every upstream tracked file.
