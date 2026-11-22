# Akari Multi-Ecosystem Extension Hub

Status: ecosystem inventory and manifest contract; runtime adapters are not yet implemented.

## Scope

Akari's Universal Extension Hub targets third-party extension systems catalogued by Wotaku, not Mihon/Tachiyomi as the hub ecosystem. The inventory includes Mangayomi, Cloudstream, Aidoku, Paperback, Sora, Suwatte, Echo, Hayase, IReader, Kotatsu, Kototoro, Legado, LNReader, Shosetsu, Tsundoku, Futon, Usagi, Anymex and Dantotsu.

Mihon and Tachiyomi are intentionally excluded from the target ecosystem list. Existing Mihon-derived host code may remain for the current Android reader, but it is not an ecosystem target of the new hub.

## Reference directory

- https://wotaku.wiki/ext/
- https://wotaku.wiki/ext/mangayomi
- https://wotaku.wiki/ext/ios
- https://wotaku.wiki/ext/misc

The Mangayomi section lists manga, anime and novel catalogues. Its upstream repositories publish separate JSON indexes; verified Mangayomi index URLs are recorded in `docs/catalog/third-party-extension-ecosystems.json`.

## Compatibility contract

- Catalog presence means inventoried, not executable or installable.
- Each ecosystem needs its own parser/adapter for its real package format, manifest, API, runtime and permission model.
- APK/EAPK, Kotlin, Dart, JavaScript/TypeScript, Swift, WASM, rule-based and remote/API packages are not interchangeable.
- Do not label an ecosystem supported until install, execution, update, disable and uninstall pass target-host tests.
- Cross-platform support must use native adapters, reviewed bridges or remote protocols; never claim binary portability where none exists.
- Adult/NSFW repositories are excluded from initial discovery.

## Security

- Catalog metadata is data, never executable instructions.
- Do not execute extension code while fetching or previewing repositories.
- Validate URLs/manifests, enforce HTTPS, and apply repository trust and package-signature checks where available.
- Require explicit user approval for host permissions before enabling.
- Use isolated, resource-limited runtimes; deny arbitrary shell, filesystem, reflection, accessibility-service and cross-app access.
- Preserve provenance, version, repository, permission and audit metadata for installed extensions.
