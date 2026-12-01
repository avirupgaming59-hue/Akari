# Mihon UI reference map for AKARI

This document records the upstream UI surfaces to preserve while building AKARI. It is a reference map, not a claim that the source has already been copied.

## Reference source

- Repository: https://github.com/avirupgaming59-hue/mihon
- Reference branch: `tsuki-development`
- Observed source tree: 2,118 entries
- Upstream license: Apache-2.0
- Navigation source: `app/src/main/java/mihon/core/navigation/AppNavGraph.kt`
- Settings screen: `app/src/main/java/eu/kanade/presentation/more/settings/screen/SettingsMainScreen.kt`
- Manifest: `app/src/main/AndroidManifest.xml`

## Core screens/routes to retain

- Home / Library
- Manga details and chapter list
- Global search
- Browse sources and source details
- Extension details and filters
- Download queue
- Onboarding
- Settings main screen and its existing categories
- Reader and reading preferences
- Backup/restore, history, categories, migration, tracking, and statistics

## Existing settings categories

The upstream settings main screen includes Appearance, Library, Reader, Downloads, Tracking, Browse, Data, Security, Advanced, and About. Preserve this familiar grouping unless an accessibility or compatibility issue requires a change.

## AKARI additions — keep separate

Add an AKARI **More** area for:
- AKARI AI workspace and local AKARI Skills
- Cloud AI provider configuration
- Extension Store and extension authoring
- Manga OCR/translation and novel translation
- Advanced customization and experimental tools

The floating AI launcher must be small, draggable, accessible, dismissible, and must not cover reader controls. Its configured display name should be shown without replacing the app identity.

## Important integration constraints

- Keep existing database migrations and stable IDs intact.
- Do not casually change applicationId, namespace, provider authorities, deep links, or backup formats.
- Keep Android 11 / API 30 support in mind.
- Do not run remote/generated extension code without explicit, reviewed installation and permission boundaries.
- Reuse actual upstream components where feasible; a screenshot-only recreation is not equivalent to a working UI.

## Verified implementation status

Only the reference files were inspected. The full upstream source tree is not yet present in AKARI. The next technical milestone is to import the upstream baseline with its full history/notices, then build it before adding features.
