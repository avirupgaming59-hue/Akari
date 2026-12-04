# Deep Functional Specification — Configuration and Customization

**Catalog range:** 783-800    
**Detailed entries:** 18

These contracts define expected behavior. They are not evidence that every capability already exists. Inspect current Akari source, OS support and hardware before implementation.

## Shared rules
- Keep device/form-factor features separate from Manga content settings unless a reader-specific override is genuinely required.
- Provide visible navigation and global Settings Search deep links.
- Do not expose unsupported hardware capabilities as active.
- Reuse the existing settings schema/repositories; avoid a parallel preference system.
- Show a preview/diff before settings imports, restores, reset or overwrites.

## Detailed setting-by-setting contracts

### 783. Reader Layout Presets

- **Specification ID:** `akari.setting.19-configuration-customization.reader_layout_presets`
- **What it does:** Save/select a named combination of supported reader layout options. UI: Settings → Advanced Reader Configuration; preview before apply.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Tap the action row. Show scope/target and a validation preview, then use a clearly labelled Confirm/Cancel control.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Treat this as an operation, not a sticky Boolean. Persist only resulting preferences or validated backup metadata.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 784. Reader Control Customization

- **Specification ID:** `akari.setting.19-configuration-customization.reader_control_customization`
- **What it does:** Choose which supported controls appear and their order; keep essential access paths available.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 785. Reader Toolbar Customization

- **Specification ID:** `akari.setting.19-configuration-customization.reader_toolbar_customization`
- **What it does:** Reorder/add/remove supported toolbar actions; prevent duplicate or inaccessible actions.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 786. Reader Action Button Customization

- **Specification ID:** `akari.setting.19-configuration-customization.reader_action_button_customization`
- **What it does:** Map available action buttons to supported reader commands and validate conflicts.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 787. Reader Quick Settings

- **Specification ID:** `akari.setting.19-configuration-customization.reader_quick_settings`
- **What it does:** Choose a small set of frequently used options for the reader's quick panel; each shortcut opens the real setting editor.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 788. Reader Settings Shortcut

- **Specification ID:** `akari.setting.19-configuration-customization.reader_settings_shortcut`
- **What it does:** Configure a visible shortcut location/action; do not hide the only settings entry behind an undocumented gesture.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 789. Reader Settings Reset

- **Specification ID:** `akari.setting.19-configuration-customization.reader_settings_reset`
- **What it does:** Reset current scope or selected category; show scope, preview affected values and require confirmation.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Tap the action row. Show scope/target and a validation preview, then use a clearly labelled Confirm/Cancel control.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Treat this as an operation, not a sticky Boolean. Persist only resulting preferences or validated backup metadata.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 790. Reader Settings Backup

- **Specification ID:** `akari.setting.19-configuration-customization.reader_settings_backup`
- **What it does:** Export settings and metadata to a versioned, validated backup; exclude secrets and unrelated private data.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Tap the action row. Show scope/target and a validation preview, then use a clearly labelled Confirm/Cancel control.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Treat this as an operation, not a sticky Boolean. Persist only resulting preferences or validated backup metadata.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 791. Reader Settings Restore

- **Specification ID:** `akari.setting.19-configuration-customization.reader_settings_restore`
- **What it does:** Validate schema/version, show a diff and allow merge/replace before importing; retain rollback on failure.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Tap the action row. Show scope/target and a validation preview, then use a clearly labelled Confirm/Cancel control.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Treat this as an operation, not a sticky Boolean. Persist only resulting preferences or validated backup metadata.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 792. Reader Settings Synchronization

- **Specification ID:** `akari.setting.19-configuration-customization.reader_settings_synchronization`
- **What it does:** Sync supported preferences with conflict resolution and user consent; do not sync secrets or device-only values blindly.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Tap the action row. Show scope/target and a validation preview, then use a clearly labelled Confirm/Cancel control.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Treat this as an operation, not a sticky Boolean. Persist only resulting preferences or validated backup metadata.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 793. Per-Source Reader Defaults

- **Specification ID:** `akari.setting.19-configuration-customization.per_source_reader_defaults`
- **What it does:** Save defaults for a content source and apply only when a series has no narrower override.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 794. Per-Series Reader Overrides

- **Specification ID:** `akari.setting.19-configuration-customization.per_series_reader_overrides`
- **What it does:** Store series-specific settings; priority must be above source/global defaults and below chapter-specific overrides when applicable.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 795. Per-Chapter Reader Overrides

- **Specification ID:** `akari.setting.19-configuration-customization.per_chapter_reader_overrides`
- **What it does:** Store chapter-specific settings only when there is a real use case; avoid unbounded duplicate records.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 796. Per-Book Reader Overrides

- **Specification ID:** `akari.setting.19-configuration-customization.per_book_reader_overrides`
- **What it does:** Apply book-specific preferences to the correct Manga or Novel domain without leaking into unrelated books.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 797. Per-Device Reader Overrides

- **Specification ID:** `akari.setting.19-configuration-customization.per_device_reader_overrides`
- **What it does:** Store device-local settings separately from synced/global preferences.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 798. Automatic Reader Settings Migration

- **Specification ID:** `akari.setting.19-configuration-customization.automatic_reader_settings_migration`
- **What it does:** Migrate old keys/types to the current schema with backups, idempotency and rollback/error reporting.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Tap the action row. Show scope/target and a validation preview, then use a clearly labelled Confirm/Cancel control.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Treat this as an operation, not a sticky Boolean. Persist only resulting preferences or validated backup metadata.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 799. Reader Configuration Import

- **Specification ID:** `akari.setting.19-configuration-customization.reader_configuration_import`
- **What it does:** Import supported JSON/backup configuration after schema validation, size limits and conflict preview.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Tap the action row. Show scope/target and a validation preview, then use a clearly labelled Confirm/Cancel control.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Treat this as an operation, not a sticky Boolean. Persist only resulting preferences or validated backup metadata.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 800. Reader Configuration Export

- **Specification ID:** `akari.setting.19-configuration-customization.reader_configuration_export`
- **What it does:** Export selected categories/scopes with a versioned manifest and verify the resulting file.
- **Where to open:** Settings → Advanced Reader Settings / Configuration. A reader-specific override is also available from the current reader's More menu. Import/export, backup, restore and reset actions must validate data and request confirmation before overwriting existing preferences.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Tap the action row. Show scope/target and a validation preview, then use a clearly labelled Confirm/Cancel control.
- **Runtime owner:** Connect to settings repositories, profile serializer, scope resolver, versioned backup/restore and migration validator. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Treat this as an operation, not a sticky Boolean. Persist only resulting preferences or validated backup metadata.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

## Category-wide acceptance
Verify all 18 entries are searchable, have a visible route, correct availability and a real runtime connection. No simulated multi-window, foldable or device feature is allowed.