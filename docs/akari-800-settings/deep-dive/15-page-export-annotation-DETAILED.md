# Deep Functional Specification — Page Export and Annotation

**Catalog range:** 661-693    
**Detailed entries:** 33

These specifications define expected behavior, not proof that all capabilities currently exist. The agent must audit the actual Akari source before implementation.

## Shared safety rules
- Keep Manga, Novel, Video, Local Library and OS/device features in their proper domains.
- Every setting/action has a visible entry point and is searchable by name and aliases.
- Ask for Android permissions only when a user performs the related operation.
- Never claim hardware, OCR, translation, archive or sync support without a working implementation.
- Keep source media/files unmodified unless the user explicitly exports or edits a copy.

## Detailed setting-by-setting contracts

## 661. Set Current Page as Cover

**Specification ID:** `akari.setting.15-page-export-annotation.set_current_page_as_cover`

**Meaning and actual result:** Controls set current page as cover in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 662. Save Current Page

**Specification ID:** `akari.setting.15-page-export-annotation.save_current_page`

**Meaning and actual result:** Controls save current page in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 663. Export Current Page

**Specification ID:** `akari.setting.15-page-export-annotation.export_current_page`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 664. Extract Individual Page

**Specification ID:** `akari.setting.15-page-export-annotation.extract_individual_page`

**Meaning and actual result:** Writes the selected page/output to the user-selected destination through MediaStore or SAF, uses collision-safe filenames, verifies the write and reports completion/failure. Source content remains unchanged.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 665. Copy Page to Clipboard

**Specification ID:** `akari.setting.15-page-export-annotation.copy_page_to_clipboard`

**Meaning and actual result:** Controls copy page to clipboard in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 666. Share Individual Page

**Specification ID:** `akari.setting.15-page-export-annotation.share_individual_page`

**Meaning and actual result:** Creates a temporary content URI through FileProvider/MediaStore and opens the Android Sharesheet; do not expose raw private filesystem paths.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 667. Share Multiple Pages

**Specification ID:** `akari.setting.15-page-export-annotation.share_multiple_pages`

**Meaning and actual result:** Creates a temporary content URI through FileProvider/MediaStore and opens the Android Sharesheet; do not expose raw private filesystem paths.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 668. Save Page as Image

**Specification ID:** `akari.setting.15-page-export-annotation.save_page_as_image`

**Meaning and actual result:** Writes the selected page/output to the user-selected destination through MediaStore or SAF, uses collision-safe filenames, verifies the write and reports completion/failure. Source content remains unchanged.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 669. Page Export Format

**Specification ID:** `akari.setting.15-page-export-annotation.page_export_format`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 670. Page Export Quality

**Specification ID:** `akari.setting.15-page-export-annotation.page_export_quality`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 671. Page Export Resolution

**Specification ID:** `akari.setting.15-page-export-annotation.page_export_resolution`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 672. Page Export Naming

**Specification ID:** `akari.setting.15-page-export-annotation.page_export_naming`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 673. Page Export Location

**Specification ID:** `akari.setting.15-page-export-annotation.page_export_location`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 674. Page Screenshot

**Specification ID:** `akari.setting.15-page-export-annotation.page_screenshot`

**Meaning and actual result:** Writes the selected page/output to the user-selected destination through MediaStore or SAF, uses collision-safe filenames, verifies the write and reports completion/failure. Source content remains unchanged.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 675. Page Bookmark

**Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark`

**Meaning and actual result:** Stores a stable content/page identity plus optional note/label, not a transient list index. Restore the bookmark after sorting, source refresh and chapter update where identity can be resolved.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 676. Page Bookmark Notes

**Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark_notes`

**Meaning and actual result:** Stores a stable content/page identity plus optional note/label, not a transient list index. Restore the bookmark after sorting, source refresh and chapter update where identity can be resolved.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 677. Page Bookmark Labels

**Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark_labels`

**Meaning and actual result:** Stores a stable content/page identity plus optional note/label, not a transient list index. Restore the bookmark after sorting, source refresh and chapter update where identity can be resolved.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 678. Page Bookmark Organization

**Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark_organization`

**Meaning and actual result:** Stores a stable content/page identity plus optional note/label, not a transient list index. Restore the bookmark after sorting, source refresh and chapter update where identity can be resolved.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 679. Page Bookmark Synchronization

**Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark_synchronization`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 680. Page Bookmark Export

**Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark_export`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 681. Page Bookmark Import

**Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark_import`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 682. Page Annotation

**Specification ID:** `akari.setting.15-page-export-annotation.page_annotation`

**Meaning and actual result:** Controls page annotation in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 683. Page Drawing

**Specification ID:** `akari.setting.15-page-export-annotation.page_drawing`

**Meaning and actual result:** Controls page drawing in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 684. Page Highlighting

**Specification ID:** `akari.setting.15-page-export-annotation.page_highlighting`

**Meaning and actual result:** Controls page highlighting in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 685. Page Notes

**Specification ID:** `akari.setting.15-page-export-annotation.page_notes`

**Meaning and actual result:** Controls page notes in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Validated text/path/language input. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 686. Page Comments

**Specification ID:** `akari.setting.15-page-export-annotation.page_comments`

**Meaning and actual result:** Controls page comments in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Validated text/path/language input. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 687. Page Markers

**Specification ID:** `akari.setting.15-page-export-annotation.page_markers`

**Meaning and actual result:** Controls page markers in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 688. Page Labeling

**Specification ID:** `akari.setting.15-page-export-annotation.page_labeling`

**Meaning and actual result:** Controls page labeling in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open the stated visible category, tap the setting row and review the specific editor. Apply or confirm the action only after the target and effect are clear.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 689. Page Rating

**Specification ID:** `akari.setting.15-page-export-annotation.page_rating`

**Meaning and actual result:** Controls page rating in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 690. Page Favorites

**Specification ID:** `akari.setting.15-page-export-annotation.page_favorites`

**Meaning and actual result:** Controls page favorites in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 691. Page Comparison

**Specification ID:** `akari.setting.15-page-export-annotation.page_comparison`

**Meaning and actual result:** Controls page comparison in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** While reading, long-press the page or tap the visible More menu → Page Actions. Select the requested action, review destination/format, then confirm. For Share use Android Sharesheet; for export use MediaStore/SAF; for copy use ClipboardManager.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 692. Page History

**Specification ID:** `akari.setting.15-page-export-annotation.page_history`

**Meaning and actual result:** Records or presents page history from actual reading-session events and durable progress data.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open the stated visible category, tap the setting row and review the specific editor. Apply or confirm the action only after the target and effect are clear.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 693. Page Search

**Specification ID:** `akari.setting.15-page-export-annotation.page_search`

**Meaning and actual result:** Controls page search in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open the stated visible category, tap the setting row and review the specific editor. Apply or confirm the action only after the target and effect are clear.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to MangaPageActions, page bookmark/annotation repository, MediaStore/SAF export and Android Sharesheet/FileProvider. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.
