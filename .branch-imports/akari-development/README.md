# AKARI

**AKARI** is an Android reading and media discovery app project. The project aims to preserve the familiar Mihon-style reading experience while adding a separate, modular workspace for AI-assisted translation, extension management, and customization.

> Status: early project bootstrap. This repository is not yet a working app or APK.

## Project principles

- Keep the core reading experience familiar and uncluttered.
- Put advanced features in a dedicated **More** area rather than crowding primary navigation.
- Keep AI features optional and separately configurable.
- Treat third-party extensions as untrusted: validate metadata, request explicit permission, and require confirmation before installation.
- Optimize for Android 11+ devices, including lower-memory hardware.
- Preserve required upstream licenses and attribution whenever upstream code or assets are reused.

## Planned capabilities

- Library, browse/search, reader, downloads, and settings.
- A draggable floating AI entry point that opens a separate AI workspace.
- Optional user-configured cloud AI endpoints and a narrowly scoped local AKARI Skills assistant.
- Extension Store and guided extension authoring workflow.
- Manga OCR/translation and novel text translation, with glossary and style controls.
- Bengali localization, dark/AMOLED themes, and accessible responsive layouts.

## Repository status

The repository is currently being bootstrapped. The initial work is project documentation and architecture. The Mihon source repository is the UI and feature reference; its full source tree has not yet been imported into this repository.

## License

AKARI-specific original code will be licensed as declared in this repository. Any reused Mihon code remains subject to the upstream Apache License 2.0 and its notices. See [NOTICE.md](NOTICE.md) and [LICENSE](LICENSE).
