# Deep Functional Specification — Downloads

**Catalog range:** 494-622    
**Detailed entries:** 129

These are implementation contracts, not evidence that the feature already exists. Inspect Akari source and connect to the actual domain owner.

## Shared category rules
- Every setting is reachable through a visible labelled route and global Settings Search.
- Use appropriate controls and action feedback; do not make every item a toggle.
- Preserve media artwork and source files; display transformations are non-destructive.
- Do not invent platform/hardware capabilities, dependencies or test results.
- Reuse existing settings persistence/managers; do not create a second source of truth.

## Detailed setting-by-setting contracts

## 494. Download Location

**Specification ID:** `akari.setting.13-downloads.download_location`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 495. Default Download Directory

**Specification ID:** `akari.setting.13-downloads.default_download_directory`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 496. Custom Download Directory

**Specification ID:** `akari.setting.13-downloads.custom_download_directory`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 497. Internal Storage Download

**Specification ID:** `akari.setting.13-downloads.internal_storage_download`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 498. External Storage Download

**Specification ID:** `akari.setting.13-downloads.external_storage_download`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 499. SD Card Download

**Specification ID:** `akari.setting.13-downloads.sd_card_download`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 500. USB Storage Download

**Specification ID:** `akari.setting.13-downloads.usb_storage_download`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 501. Per-Series Download Location

**Specification ID:** `akari.setting.13-downloads.per_series_download_location`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 502. Per-Source Download Location

**Specification ID:** `akari.setting.13-downloads.per_source_download_location`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 503. Download Folder Organization

**Specification ID:** `akari.setting.13-downloads.download_folder_organization`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 504. Download Folder Naming

**Specification ID:** `akari.setting.13-downloads.download_folder_naming`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 505. Download Filename Format

**Specification ID:** `akari.setting.13-downloads.download_filename_format`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 506. Original Filename Preservation

**Specification ID:** `akari.setting.13-downloads.original_filename_preservation`

**Exact functional meaning:** Controls original filename preservation in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 507. Custom Filename Pattern

**Specification ID:** `akari.setting.13-downloads.custom_filename_pattern`

**Exact functional meaning:** Controls custom filename pattern in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 508. Chapter Filename Format

**Specification ID:** `akari.setting.13-downloads.chapter_filename_format`

**Exact functional meaning:** Controls chapter filename format in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 509. Volume Filename Format

**Specification ID:** `akari.setting.13-downloads.volume_filename_format`

**Exact functional meaning:** Controls volume filename format in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 510. Downloaded Chapter Naming

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_naming`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 511. Automatic Download Naming

**Specification ID:** `akari.setting.13-downloads.automatic_download_naming`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 512. Download Archive Format

**Specification ID:** `akari.setting.13-downloads.download_archive_format`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 513. CBZ Download Format

**Specification ID:** `akari.setting.13-downloads.cbz_download_format`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 514. ZIP Download Format

**Specification ID:** `akari.setting.13-downloads.zip_download_format`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 515. Image Folder Download

**Specification ID:** `akari.setting.13-downloads.image_folder_download`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 516. Archive Extraction

**Specification ID:** `akari.setting.13-downloads.archive_extraction`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. This operation can affect files, settings or cached data: show the target and impact, require explicit confirmation, and provide rollback/recovery where technically possible.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 517. Automatic Archive Extraction

**Specification ID:** `akari.setting.13-downloads.automatic_archive_extraction`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. This operation can affect files, settings or cached data: show the target and impact, require explicit confirmation, and provide rollback/recovery where technically possible.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 518. Archive Compression

**Specification ID:** `akari.setting.13-downloads.archive_compression`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 519. Archive Integrity Verification

**Specification ID:** `akari.setting.13-downloads.archive_integrity_verification`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 520. Archive Password Support

**Specification ID:** `akari.setting.13-downloads.archive_password_support`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 521. Archive Format Selection

**Specification ID:** `akari.setting.13-downloads.archive_format_selection`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 522. CBZ Support

**Specification ID:** `akari.setting.13-downloads.cbz_support`

**Exact functional meaning:** Controls cbz support in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 523. CBR Support

**Specification ID:** `akari.setting.13-downloads.cbr_support`

**Exact functional meaning:** Controls cbr support in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 524. CB7 Support

**Specification ID:** `akari.setting.13-downloads.cb7_support`

**Exact functional meaning:** Controls cb7 support in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 525. CBT Support

**Specification ID:** `akari.setting.13-downloads.cbt_support`

**Exact functional meaning:** Controls cbt support in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 526. ZIP Support

**Specification ID:** `akari.setting.13-downloads.zip_support`

**Exact functional meaning:** Controls zip support in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 527. RAR Support

**Specification ID:** `akari.setting.13-downloads.rar_support`

**Exact functional meaning:** Controls rar support in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 528. 7Z Support

**Specification ID:** `akari.setting.13-downloads.7z_support`

**Exact functional meaning:** Controls 7z support in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 529. TAR Support

**Specification ID:** `akari.setting.13-downloads.tar_support`

**Exact functional meaning:** Controls tar support in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 530. PDF Support

**Specification ID:** `akari.setting.13-downloads.pdf_support`

**Exact functional meaning:** Controls pdf support in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 531. Image Folder Support

**Specification ID:** `akari.setting.13-downloads.image_folder_support`

**Exact functional meaning:** Controls image folder support in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 532. Download Chapter Range

**Specification ID:** `akari.setting.13-downloads.download_chapter_range`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 533. Download Selected Chapters

**Specification ID:** `akari.setting.13-downloads.download_selected_chapters`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 534. Download All Chapters

**Specification ID:** `akari.setting.13-downloads.download_all_chapters`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 535. Download Unread Chapters

**Specification ID:** `akari.setting.13-downloads.download_unread_chapters`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 536. Download Read Chapters

**Specification ID:** `akari.setting.13-downloads.download_read_chapters`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 537. Download Latest Chapters

**Specification ID:** `akari.setting.13-downloads.download_latest_chapters`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 538. Download New Chapters

**Specification ID:** `akari.setting.13-downloads.download_new_chapters`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 539. Download by Volume

**Specification ID:** `akari.setting.13-downloads.download_by_volume`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 540. Download by Chapter Number

**Specification ID:** `akari.setting.13-downloads.download_by_chapter_number`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 541. Download by Date Range

**Specification ID:** `akari.setting.13-downloads.download_by_date_range`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 542. Download by Custom Filter

**Specification ID:** `akari.setting.13-downloads.download_by_custom_filter`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 543. Automatic Chapter Download

**Specification ID:** `akari.setting.13-downloads.automatic_chapter_download`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 544. Automatic New Chapter Download

**Specification ID:** `akari.setting.13-downloads.automatic_new_chapter_download`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 545. Scheduled Chapter Download

**Specification ID:** `akari.setting.13-downloads.scheduled_chapter_download`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 546. Background Chapter Download

**Specification ID:** `akari.setting.13-downloads.background_chapter_download`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 547. Download on Wi-Fi Only

**Specification ID:** `akari.setting.13-downloads.download_on_wi_fi_only`

**Exact functional meaning:** Sets a network/power constraint for queued background work. The scheduler must evaluate current connectivity/power state before starting and pause/resume safely when conditions change.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 548. Download on Mobile Data

**Specification ID:** `akari.setting.13-downloads.download_on_mobile_data`

**Exact functional meaning:** Sets a network/power constraint for queued background work. The scheduler must evaluate current connectivity/power state before starting and pause/resume safely when conditions change.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 549. Download on Unmetered Network

**Specification ID:** `akari.setting.13-downloads.download_on_unmetered_network`

**Exact functional meaning:** Sets a network/power constraint for queued background work. The scheduler must evaluate current connectivity/power state before starting and pause/resume safely when conditions change.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 550. Download While Charging

**Specification ID:** `akari.setting.13-downloads.download_while_charging`

**Exact functional meaning:** Sets a network/power constraint for queued background work. The scheduler must evaluate current connectivity/power state before starting and pause/resume safely when conditions change.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 551. Download Battery Threshold

**Specification ID:** `akari.setting.13-downloads.download_battery_threshold`

**Exact functional meaning:** Sets a network/power constraint for queued background work. The scheduler must evaluate current connectivity/power state before starting and pause/resume safely when conditions change.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 552. Download Network Restriction

**Specification ID:** `akari.setting.13-downloads.download_network_restriction`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 553. Download Data Usage Limit

**Specification ID:** `akari.setting.13-downloads.download_data_usage_limit`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 554. Download Speed Limit

**Specification ID:** `akari.setting.13-downloads.download_speed_limit`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 555. Download Bandwidth Limit

**Specification ID:** `akari.setting.13-downloads.download_bandwidth_limit`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 556. Download Concurrency Limit

**Specification ID:** `akari.setting.13-downloads.download_concurrency_limit`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 557. Concurrent Chapter Downloads

**Specification ID:** `akari.setting.13-downloads.concurrent_chapter_downloads`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 558. Concurrent Source Downloads

**Specification ID:** `akari.setting.13-downloads.concurrent_source_downloads`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 559. Concurrent Page Downloads

**Specification ID:** `akari.setting.13-downloads.concurrent_page_downloads`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 560. Download Queue Management

**Specification ID:** `akari.setting.13-downloads.download_queue_management`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 561. Download Queue Priority

**Specification ID:** `akari.setting.13-downloads.download_queue_priority`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 562. Download Queue Reordering

**Specification ID:** `akari.setting.13-downloads.download_queue_reordering`

**Exact functional meaning:** Changes the ordering comparator used by the actual page/chapter/file list. Apply a stable sort, preserve item identity and keep progress/bookmark references attached to their content IDs.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 563. Download Queue Pause

**Specification ID:** `akari.setting.13-downloads.download_queue_pause`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 564. Download Queue Resume

**Specification ID:** `akari.setting.13-downloads.download_queue_resume`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 565. Download Queue Cancellation

**Specification ID:** `akari.setting.13-downloads.download_queue_cancellation`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 566. Download Queue Clear

**Specification ID:** `akari.setting.13-downloads.download_queue_clear`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. This operation can affect files, settings or cached data: show the target and impact, require explicit confirmation, and provide rollback/recovery where technically possible.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 567. Download Queue Persistence

**Specification ID:** `akari.setting.13-downloads.download_queue_persistence`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 568. Download Progress Persistence

**Specification ID:** `akari.setting.13-downloads.download_progress_persistence`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 569. Download Progress Notifications

**Specification ID:** `akari.setting.13-downloads.download_progress_notifications`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 570. Download Completion Notifications

**Specification ID:** `akari.setting.13-downloads.download_completion_notifications`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 571. Download Failure Notifications

**Specification ID:** `akari.setting.13-downloads.download_failure_notifications`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 572. Download Retry Count

**Specification ID:** `akari.setting.13-downloads.download_retry_count`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 573. Automatic Download Retry

**Specification ID:** `akari.setting.13-downloads.automatic_download_retry`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 574. Download Retry Delay

**Specification ID:** `akari.setting.13-downloads.download_retry_delay`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 575. Download Timeout

**Specification ID:** `akari.setting.13-downloads.download_timeout`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 576. Download Failure Recovery

**Specification ID:** `akari.setting.13-downloads.download_failure_recovery`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 577. Failed Download Management

**Specification ID:** `akari.setting.13-downloads.failed_download_management`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 578. Duplicate Download Detection

**Specification ID:** `akari.setting.13-downloads.duplicate_download_detection`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 579. Duplicate Chapter Download Prevention

**Specification ID:** `akari.setting.13-downloads.duplicate_chapter_download_prevention`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 580. Download Integrity Check

**Specification ID:** `akari.setting.13-downloads.download_integrity_check`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 581. Download Verification

**Specification ID:** `akari.setting.13-downloads.download_verification`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 582. Download Checksum Validation

**Specification ID:** `akari.setting.13-downloads.download_checksum_validation`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 583. Downloaded Chapter Validation

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_validation`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 584. Downloaded Chapter Refresh

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_refresh`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 585. Downloaded Chapter Update

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_update`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 586. Downloaded Chapter Replacement

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_replacement`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. This operation can affect files, settings or cached data: show the target and impact, require explicit confirmation, and provide rollback/recovery where technically possible.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 587. Downloaded Chapter Removal

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_removal`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 588. Automatic Download Cleanup

**Specification ID:** `akari.setting.13-downloads.automatic_download_cleanup`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. This operation can affect files, settings or cached data: show the target and impact, require explicit confirmation, and provide rollback/recovery where technically possible.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 589. Automatic Read Chapter Removal

**Specification ID:** `akari.setting.13-downloads.automatic_read_chapter_removal`

**Exact functional meaning:** Controls automatic read chapter removal in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 590. Download Retention Limit

**Specification ID:** `akari.setting.13-downloads.download_retention_limit`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 591. Maximum Download Storage

**Specification ID:** `akari.setting.13-downloads.maximum_download_storage`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 592. Download Storage Warning

**Specification ID:** `akari.setting.13-downloads.download_storage_warning`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 593. Download Storage Statistics

**Specification ID:** `akari.setting.13-downloads.download_storage_statistics`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 594. Downloaded Chapter Count

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_count`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 595. Downloaded Manga Management

**Specification ID:** `akari.setting.13-downloads.downloaded_manga_management`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 596. Downloaded-Only Reading Mode

**Specification ID:** `akari.setting.13-downloads.downloaded_only_reading_mode`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 597. Offline Reading Mode

**Specification ID:** `akari.setting.13-downloads.offline_reading_mode`

**Exact functional meaning:** Controls offline reading mode in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 598. Offline Library Access

**Specification ID:** `akari.setting.13-downloads.offline_library_access`

**Exact functional meaning:** Controls offline library access in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 599. Offline Chapter Availability

**Specification ID:** `akari.setting.13-downloads.offline_chapter_availability`

**Exact functional meaning:** Controls offline chapter availability in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 600. Offline Reading Progress

**Specification ID:** `akari.setting.13-downloads.offline_reading_progress`

**Exact functional meaning:** Records or presents offline reading progress from actual reading-session events and durable progress data.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 601. Offline Thumbnail Access

**Specification ID:** `akari.setting.13-downloads.offline_thumbnail_access`

**Exact functional meaning:** Controls offline thumbnail access in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 602. Offline Metadata Access

**Specification ID:** `akari.setting.13-downloads.offline_metadata_access`

**Exact functional meaning:** Controls offline metadata access in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 603. Offline Search

**Specification ID:** `akari.setting.13-downloads.offline_search`

**Exact functional meaning:** Controls offline search in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 604. Offline Chapter Filtering

**Specification ID:** `akari.setting.13-downloads.offline_chapter_filtering`

**Exact functional meaning:** Controls offline chapter filtering in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 605. Offline Library Synchronization

**Specification ID:** `akari.setting.13-downloads.offline_library_synchronization`

**Exact functional meaning:** Controls offline library synchronization in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 606. Automatic Download Status Detection

**Specification ID:** `akari.setting.13-downloads.automatic_download_status_detection`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 607. Downloaded Chapter Sorting

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_sorting`

**Exact functional meaning:** Changes the ordering comparator used by the actual page/chapter/file list. Apply a stable sort, preserve item identity and keep progress/bookmark references attached to their content IDs.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 608. Downloaded Chapter Filtering

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_filtering`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 609. Downloaded Chapter Search

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_search`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 610. Downloaded Chapter Export

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_export`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 611. Downloaded Chapter Import

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_import`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. This operation can affect files, settings or cached data: show the target and impact, require explicit confirmation, and provide rollback/recovery where technically possible.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 612. Downloaded Chapter Backup

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_backup`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 613. Downloaded Chapter Restore

**Specification ID:** `akari.setting.13-downloads.downloaded_chapter_restore`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. This operation can affect files, settings or cached data: show the target and impact, require explicit confirmation, and provide rollback/recovery where technically possible.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 614. Download Folder Migration

**Specification ID:** `akari.setting.13-downloads.download_folder_migration`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 615. Download Storage Migration

**Specification ID:** `akari.setting.13-downloads.download_storage_migration`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 616. Download Location Permission Management

**Specification ID:** `akari.setting.13-downloads.download_location_permission_management`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 617. Download Storage Access Framework

**Specification ID:** `akari.setting.13-downloads.download_storage_access_framework`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 618. Remote File Streaming

**Specification ID:** `akari.setting.13-downloads.remote_file_streaming`

**Exact functional meaning:** Controls remote file streaming in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 619. Remote Archive Streaming

**Specification ID:** `akari.setting.13-downloads.remote_archive_streaming`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 620. Remote Image Streaming

**Specification ID:** `akari.setting.13-downloads.remote_image_streaming`

**Exact functional meaning:** Controls remote image streaming in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 621. Remote Chapter Loading

**Specification ID:** `akari.setting.13-downloads.remote_chapter_loading`

**Exact functional meaning:** Controls remote chapter loading in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 622. Remote Download Management

**Specification ID:** `akari.setting.13-downloads.remote_download_management`

**Exact functional meaning:** Changes or invokes a real download/archive operation. Respect source capability, queue state, cancellation, retries, integrity validation and storage permissions; show progress and actionable errors.

**Where to find it:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the existing download manager/queue, source adapter, WorkManager or existing scheduler, archive validator and Android Storage Access Framework. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.
