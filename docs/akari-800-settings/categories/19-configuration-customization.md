# Configuration and Customization

**Catalog range:** 783-800  
**Entries:** 18

## Access and behavior
Open Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.

1. **Reader Layout Presets** — Save/select a named combination of supported reader layout options. UI: Settings → Advanced Reader Configuration; preview before apply.
2. **Reader Control Customization** — Choose which supported controls appear and their order; keep essential access paths available.
3. **Reader Toolbar Customization** — Reorder/add/remove supported toolbar actions; prevent duplicate or inaccessible actions.
4. **Reader Action Button Customization** — Map available action buttons to supported reader commands and validate conflicts.
5. **Reader Quick Settings** — Choose a small set of frequently used options for the reader's quick panel; each shortcut opens the real setting editor.
6. **Reader Settings Shortcut** — Configure a visible shortcut location/action; do not hide the only settings entry behind an undocumented gesture.
7. **Reader Settings Reset** — Reset current scope or selected category; show scope, preview affected values and require confirmation.
8. **Reader Settings Backup** — Export settings and metadata to a versioned, validated backup; exclude secrets and unrelated private data.
9. **Reader Settings Restore** — Validate schema/version, show a diff and allow merge/replace before importing; retain rollback on failure.
10. **Reader Settings Synchronization** — Sync supported preferences with conflict resolution and user consent; do not sync secrets or device-only values blindly.
11. **Per-Source Reader Defaults** — Save defaults for a content source and apply only when a series has no narrower override.
12. **Per-Series Reader Overrides** — Store series-specific settings; priority must be above source/global defaults and below chapter-specific overrides when applicable.
13. **Per-Chapter Reader Overrides** — Store chapter-specific settings only when there is a real use case; avoid unbounded duplicate records.
14. **Per-Book Reader Overrides** — Apply book-specific preferences to the correct Manga or Novel domain without leaking into unrelated books.
15. **Per-Device Reader Overrides** — Store device-local settings separately from synced/global preferences.
16. **Automatic Reader Settings Migration** — Migrate old keys/types to the current schema with backups, idempotency and rollback/error reporting.
17. **Reader Configuration Import** — Import supported JSON/backup configuration after schema validation, size limits and conflict preview.
18. **Reader Configuration Export** — Export selected categories/scopes with a versioned manifest and verify the resulting file.

## Precedence and safety
Resolve preferences by explicit precedence: chapter/book-specific → series-specific → source-specific → device override (where intended) → global default. Do not use a single universal precedence for unrelated system or security settings. Reset must affect only the selected scope. Every operation needs tests for invalid files, schema migration, partial import, conflict resolution, rollback and process restart.

## Shared search rules
Global Settings Search indexes exact label, ID, category, aliases and bilingual keywords. Selecting a result opens the exact control, never just the category page.