# Akari Multi-Ecosystem Extension Hub

Status: ecosystem inventory and manifest contract; runtime adapters are not yet implemented.

## Scope

Akari's Universal Extension Hub inventories independent third-party extension systems. The current directory-derived inventory includes Mangayomi, Cloudstream, Aidoku, Paperback, Sora, Suwatte, Echo, Hayase, IReader, Kotatsu, Kototoro, Legado, LNReader, Shosetsu, Tsundoku, Futon, Usagi, Anymex and Dantotsu.

Additional independently verified ecosystems:
- **Grimoire** — Android novel reader; each source is a separately installed APK discovered by Android's package manager. The app, extension API and first-party extension repository are separate upstream projects.
- **MiruTime** — Android manga, novel and video reader; source providers are Lua plugins installed from a repository or local file. The upstream project links a separate external-sources repository.
- **Seanime** — web/desktop anime and manga media server; supports JavaScript providers and plugins distributed through extension manifests/marketplaces.

The exact upstream project references and extension-model notes are recorded in `docs/catalog/third-party-extension-ecosystems.json`. Repository references are not enabled as installable catalogues until their entries pass content-safety and provenance review.

Mihon and Tachiyomi are intentionally excluded from the target ecosystem list. Existing Mihon-derived host code may remain for the current Android reader, but it is not an ecosystem target of the new hub.

## Reference directory

- https://wotaku.wiki/ext/
- https://wotaku.wiki/ext/mangayomi
- https://wotaku.wiki/ext/ios
- https://wotaku.wiki/ext/misc

The Mangayomi section lists manga, anime and novel catalogues. Its upstream repositories publish separate JSON indexes; their URLs are recorded in the catalog as disabled pending content filtering.

## Compatibility contract

- Catalog presence means inventoried, not executable or installable.
- Each ecosystem needs its own parser/adapter for its real package format, manifest, API, runtime and permission model.
- APK, Lua, Kotlin, Dart, JavaScript/TypeScript, Swift, WASM, rule-based and remote/API packages are not interchangeable.
- Do not label an ecosystem supported until install, execution, update, disable and uninstall pass target-host tests.
- Cross-platform support must use native adapters, reviewed bridges or remote protocols; never claim binary portability where none exists.
- Repository metadata and package indexes remain disabled until source-level safety review and provenance checks pass.
- Adult/NSFW repositories and entries are excluded. Mixed catalogues must be filtered before any entry is displayed or made installable.

## Security

- Catalog metadata is data, never executable instructions.
- Do not execute extension code while fetching or previewing repositories.
- Validate URLs/manifests, enforce HTTPS, and apply repository trust and package-signature checks where available.
- Require explicit user approval for host permissions before enabling.
- Use isolated, resource-limited runtimes; deny arbitrary shell, filesystem, reflection, accessibility-service and cross-app access.
- Preserve provenance, version, repository, permission and audit metadata for installed extensions.
