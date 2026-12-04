# Deep Functional Specification — Local Files and Library

**Catalog range:** 623-660    
**Detailed entries:** 38

These specifications define expected behavior, not proof that all capabilities currently exist. The agent must audit the actual Akari source before implementation.

## Shared safety rules
- Keep Manga, Novel, Video, Local Library and OS/device features in their proper domains.
- Every setting/action has a visible entry point and is searchable by name and aliases.
- Ask for Android permissions only when a user performs the related operation.
- Never claim hardware, OCR, translation, archive or sync support without a working implementation.
- Keep source media/files unmodified unless the user explicitly exports or edits a copy.

## Detailed setting-by-setting contracts

## 623. Local File Reading

**Specification ID:** `akari.setting.14-local-files-library.local_file_reading`

**Meaning and actual result:** Controls local file reading in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 624. Local Folder Reading

**Specification ID:** `akari.setting.14-local-files-library.local_folder_reading`

**Meaning and actual result:** Select and persist a user-granted folder through Android Storage Access Framework. Re-check persisted URI permission after process restart; show a Re-authorize action if permission is revoked.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Validated text/path/language input. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 625. Local Archive Reading

**Specification ID:** `akari.setting.14-local-files-library.local_archive_reading`

**Meaning and actual result:** Controls local archive reading in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 626. Local Image Import

**Specification ID:** `akari.setting.14-local-files-library.local_image_import`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 627. Local Manga Import

**Specification ID:** `akari.setting.14-local-files-library.local_manga_import`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 628. Local CBZ Import

**Specification ID:** `akari.setting.14-local-files-library.local_cbz_import`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 629. Local CBR Import

**Specification ID:** `akari.setting.14-local-files-library.local_cbr_import`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 630. Local PDF Import

**Specification ID:** `akari.setting.14-local-files-library.local_pdf_import`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 631. Automatic Folder Monitoring

**Specification ID:** `akari.setting.14-local-files-library.automatic_folder_monitoring`

**Meaning and actual result:** Adapts to reported window size class, posture, display and input capabilities. If the hardware/API is unavailable, mark it unavailable rather than showing a fake active control.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Devices & Layout → Tablet/Desktop. The current layout may adapt automatically; expose detailed overrides only when the related form factor or input hardware is detected.

**Control and feedback:** Boolean only if truly binary. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 632. Folder Watch

**Specification ID:** `akari.setting.14-local-files-library.folder_watch`

**Meaning and actual result:** Schedule or invoke a real local-library scan, compare document IDs/metadata, update the index idempotently, and avoid duplicate series/chapter entries. Respect Android background execution limits.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Validated text/path/language input. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 633. Automatic New File Detection

**Specification ID:** `akari.setting.14-local-files-library.automatic_new_file_detection`

**Meaning and actual result:** Schedule or invoke a real local-library scan, compare document IDs/metadata, update the index idempotently, and avoid duplicate series/chapter entries. Respect Android background execution limits.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Boolean only if truly binary. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 634. Automatic Library Scanning

**Specification ID:** `akari.setting.14-local-files-library.automatic_library_scanning`

**Meaning and actual result:** Schedule or invoke a real local-library scan, compare document IDs/metadata, update the index idempotently, and avoid duplicate series/chapter entries. Respect Android background execution limits.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Boolean only if truly binary. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 635. Manual Library Scanning

**Specification ID:** `akari.setting.14-local-files-library.manual_library_scanning`

**Meaning and actual result:** Schedule or invoke a real local-library scan, compare document IDs/metadata, update the index idempotently, and avoid duplicate series/chapter entries. Respect Android background execution limits.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 636. Scan Interval

**Specification ID:** `akari.setting.14-local-files-library.scan_interval`

**Meaning and actual result:** Schedule or invoke a real local-library scan, compare document IDs/metadata, update the index idempotently, and avoid duplicate series/chapter entries. Respect Android background execution limits.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 637. Scan on App Startup

**Specification ID:** `akari.setting.14-local-files-library.scan_on_app_startup`

**Meaning and actual result:** Schedule or invoke a real local-library scan, compare document IDs/metadata, update the index idempotently, and avoid duplicate series/chapter entries. Respect Android background execution limits.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 638. Scan on Storage Change

**Specification ID:** `akari.setting.14-local-files-library.scan_on_storage_change`

**Meaning and actual result:** Schedule or invoke a real local-library scan, compare document IDs/metadata, update the index idempotently, and avoid duplicate series/chapter entries. Respect Android background execution limits.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 639. Scan on Folder Change

**Specification ID:** `akari.setting.14-local-files-library.scan_on_folder_change`

**Meaning and actual result:** Schedule or invoke a real local-library scan, compare document IDs/metadata, update the index idempotently, and avoid duplicate series/chapter entries. Respect Android background execution limits.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 640. Scan Hidden Folders

**Specification ID:** `akari.setting.14-local-files-library.scan_hidden_folders`

**Meaning and actual result:** Schedule or invoke a real local-library scan, compare document IDs/metadata, update the index idempotently, and avoid duplicate series/chapter entries. Respect Android background execution limits.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 641. Hidden File Visibility

**Specification ID:** `akari.setting.14-local-files-library.hidden_file_visibility`

**Meaning and actual result:** Controls hidden file visibility in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 642. File Extension Filtering

**Specification ID:** `akari.setting.14-local-files-library.file_extension_filtering`

**Meaning and actual result:** Controls file extension filtering in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 643. Custom File Extension Support

**Specification ID:** `akari.setting.14-local-files-library.custom_file_extension_support`

**Meaning and actual result:** Controls custom file extension support in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Boolean only if truly binary. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 644. File Sorting Rules

**Specification ID:** `akari.setting.14-local-files-library.file_sorting_rules`

**Meaning and actual result:** Controls file sorting rules in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 645. Folder Sorting Rules

**Specification ID:** `akari.setting.14-local-files-library.folder_sorting_rules`

**Meaning and actual result:** Select and persist a user-granted folder through Android Storage Access Framework. Re-check persisted URI permission after process restart; show a Re-authorize action if permission is revoked.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Validated text/path/language input. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 646. Series Folder Detection

**Specification ID:** `akari.setting.14-local-files-library.series_folder_detection`

**Meaning and actual result:** Select and persist a user-granted folder through Android Storage Access Framework. Re-check persisted URI permission after process restart; show a Re-authorize action if permission is revoked.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Validated text/path/language input. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 647. Chapter Folder Detection

**Specification ID:** `akari.setting.14-local-files-library.chapter_folder_detection`

**Meaning and actual result:** Select and persist a user-granted folder through Android Storage Access Framework. Re-check persisted URI permission after process restart; show a Re-authorize action if permission is revoked.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Validated text/path/language input. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 648. Volume Folder Detection

**Specification ID:** `akari.setting.14-local-files-library.volume_folder_detection`

**Meaning and actual result:** Select and persist a user-granted folder through Android Storage Access Framework. Re-check persisted URI permission after process restart; show a Re-authorize action if permission is revoked.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Validated text/path/language input. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 649. Nested Folder Support

**Specification ID:** `akari.setting.14-local-files-library.nested_folder_support`

**Meaning and actual result:** Select and persist a user-granted folder through Android Storage Access Framework. Re-check persisted URI permission after process restart; show a Re-authorize action if permission is revoked.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Boolean only if truly binary. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 650. Recursive Folder Scanning

**Specification ID:** `akari.setting.14-local-files-library.recursive_folder_scanning`

**Meaning and actual result:** Schedule or invoke a real local-library scan, compare document IDs/metadata, update the index idempotently, and avoid duplicate series/chapter entries. Respect Android background execution limits.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Validated text/path/language input. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 651. Image Dimension Analysis

**Specification ID:** `akari.setting.14-local-files-library.image_dimension_analysis`

**Meaning and actual result:** Controls image dimension analysis in the local files and library subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open the stated visible category, tap the setting row and review the specific editor. Apply or confirm the action only after the target and effect are clear.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 652. Image Metadata Analysis

**Specification ID:** `akari.setting.14-local-files-library.image_metadata_analysis`

**Meaning and actual result:** Controls image metadata analysis in the local files and library subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open the stated visible category, tap the setting row and review the specific editor. Apply or confirm the action only after the target and effect are clear.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 653. Archive Metadata Analysis

**Specification ID:** `akari.setting.14-local-files-library.archive_metadata_analysis`

**Meaning and actual result:** Controls archive metadata analysis in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Library → Local Sources/Local Manga → Add Folder or Import Files. For settings, use Settings → Local Library. A folder selection launches ACTION_OPEN_DOCUMENT_TREE/SAF; user selects the folder, grants access, and Akari persists the granted URI permission. Never ask for an absolute Android path.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 654. Page Dimension Detection

**Specification ID:** `akari.setting.14-local-files-library.page_dimension_detection`

**Meaning and actual result:** Controls page dimension detection in the local files and library subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open the stated visible category, tap the setting row and review the specific editor. Apply or confirm the action only after the target and effect are clear.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 655. Page Orientation Detection

**Specification ID:** `akari.setting.14-local-files-library.page_orientation_detection`

**Meaning and actual result:** Controls page orientation detection through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open the stated visible category, tap the setting row and review the specific editor. Apply or confirm the action only after the target and effect are clear.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 656. Page Aspect Ratio Detection

**Specification ID:** `akari.setting.14-local-files-library.page_aspect_ratio_detection`

**Meaning and actual result:** Controls page aspect ratio detection in the local files and library subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open the stated visible category, tap the setting row and review the specific editor. Apply or confirm the action only after the target and effect are clear.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 657. Automatic Cover Extraction

**Specification ID:** `akari.setting.14-local-files-library.automatic_cover_extraction`

**Meaning and actual result:** Writes the selected page/output to the user-selected destination through MediaStore or SAF, uses collision-safe filenames, verifies the write and reports completion/failure. Source content remains unchanged.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Boolean only if truly binary. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 658. Cover Image Selection

**Specification ID:** `akari.setting.14-local-files-library.cover_image_selection`

**Meaning and actual result:** Controls cover image selection in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 659. Cover Image Replacement

**Specification ID:** `akari.setting.14-local-files-library.cover_image_replacement`

**Meaning and actual result:** Controls cover image replacement in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 660. Custom Manga Cover

**Specification ID:** `akari.setting.14-local-files-library.custom_manga_cover`

**Meaning and actual result:** Controls custom manga cover in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to the local-library repository/indexer, import pipeline, SAF document provider grants and existing archive/image readers. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.
