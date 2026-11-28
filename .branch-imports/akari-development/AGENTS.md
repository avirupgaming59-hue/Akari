# AKARI repository guidance

- Product name: AKARI (আকারি).
- Android app; preserve Android 11 / API 30 compatibility unless a feature has a documented reason not to.
- Prioritize correctness, maintainability, accessibility, and low-memory performance.
- Keep primary navigation focused on the reading workflow. Put advanced and experimental features under More.
- Keep the AI workspace separate from the core Mihon-style settings.
- Never store API keys in source control or logs. Use Android secure storage for user credentials.
- Treat extension packages, manifests, scripts, and remote metadata as untrusted input. Validate and require explicit user consent before installation or permissions.
- Preserve all upstream licenses and notices for any reused code/assets.
- Add tests for new logic and document manual test steps.
- Never claim a build or test passed unless a real run confirms it.
