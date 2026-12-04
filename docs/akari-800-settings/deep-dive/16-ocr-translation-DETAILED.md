# Deep Functional Specification — OCR and Translation

**Catalog range:** 694-720    
**Detailed entries:** 27

These specifications define expected behavior, not proof that all capabilities currently exist. The agent must audit the actual Akari source before implementation.

## Shared safety rules
- Keep Manga, Novel, Video, Local Library and OS/device features in their proper domains.
- Every setting/action has a visible entry point and is searchable by name and aliases.
- Ask for Android permissions only when a user performs the related operation.
- Never claim hardware, OCR, translation, archive or sync support without a working implementation.
- Keep source media/files unmodified unless the user explicitly exports or edits a copy.

## Detailed setting-by-setting contracts

## 694. Image Text Recognition

**Specification ID:** `akari.setting.16-ocr-translation.image_text_recognition`

**Meaning and actual result:** Runs actual OCR on the selected page or region using a configured local/remote engine. Show supported languages, region, progress, confidence when available, editable recognized text and explicit failure if no model/provider is configured.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 695. OCR Language Selection

**Specification ID:** `akari.setting.16-ocr-translation.ocr_language_selection`

**Meaning and actual result:** Runs actual OCR on the selected page or region using a configured local/remote engine. Show supported languages, region, progress, confidence when available, editable recognized text and explicit failure if no model/provider is configured.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Validated text/path/language input. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 696. OCR Text Extraction

**Specification ID:** `akari.setting.16-ocr-translation.ocr_text_extraction`

**Meaning and actual result:** Writes the selected page/output to the user-selected destination through MediaStore or SAF, uses collision-safe filenames, verifies the write and reports completion/failure. Source content remains unchanged.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 697. OCR Text Search

**Specification ID:** `akari.setting.16-ocr-translation.ocr_text_search`

**Meaning and actual result:** Runs actual OCR on the selected page or region using a configured local/remote engine. Show supported languages, region, progress, confidence when available, editable recognized text and explicit failure if no model/provider is configured.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 698. OCR Text Copy

**Specification ID:** `akari.setting.16-ocr-translation.ocr_text_copy`

**Meaning and actual result:** Runs actual OCR on the selected page or region using a configured local/remote engine. Show supported languages, region, progress, confidence when available, editable recognized text and explicit failure if no model/provider is configured.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 699. OCR Text Export

**Specification ID:** `akari.setting.16-ocr-translation.ocr_text_export`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 700. OCR Region Selection

**Specification ID:** `akari.setting.16-ocr-translation.ocr_region_selection`

**Meaning and actual result:** Runs actual OCR on the selected page or region using a configured local/remote engine. Show supported languages, region, progress, confidence when available, editable recognized text and explicit failure if no model/provider is configured.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 701. OCR Page Recognition

**Specification ID:** `akari.setting.16-ocr-translation.ocr_page_recognition`

**Meaning and actual result:** Runs actual OCR on the selected page or region using a configured local/remote engine. Show supported languages, region, progress, confidence when available, editable recognized text and explicit failure if no model/provider is configured.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 702. Manga Text Detection

**Specification ID:** `akari.setting.16-ocr-translation.manga_text_detection`

**Meaning and actual result:** Controls manga text detection in the ocr and translation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open the stated visible category, tap the setting row and review the specific editor. Apply or confirm the action only after the target and effect are clear.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 703. Speech Bubble Detection

**Specification ID:** `akari.setting.16-ocr-translation.speech_bubble_detection`

**Meaning and actual result:** Runs actual OCR on the selected page or region using a configured local/remote engine. Show supported languages, region, progress, confidence when available, editable recognized text and explicit failure if no model/provider is configured.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 704. Speech Bubble Recognition

**Specification ID:** `akari.setting.16-ocr-translation.speech_bubble_recognition`

**Meaning and actual result:** Runs actual OCR on the selected page or region using a configured local/remote engine. Show supported languages, region, progress, confidence when available, editable recognized text and explicit failure if no model/provider is configured.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 705. Vertical Text Recognition

**Specification ID:** `akari.setting.16-ocr-translation.vertical_text_recognition`

**Meaning and actual result:** Runs actual OCR on the selected page or region using a configured local/remote engine. Show supported languages, region, progress, confidence when available, editable recognized text and explicit failure if no model/provider is configured.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 706. Horizontal Text Recognition

**Specification ID:** `akari.setting.16-ocr-translation.horizontal_text_recognition`

**Meaning and actual result:** Runs actual OCR on the selected page or region using a configured local/remote engine. Show supported languages, region, progress, confidence when available, editable recognized text and explicit failure if no model/provider is configured.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 707. Right-to-Left Text Recognition

**Specification ID:** `akari.setting.16-ocr-translation.right_to_left_text_recognition`

**Meaning and actual result:** Runs actual OCR on the selected page or region using a configured local/remote engine. Show supported languages, region, progress, confidence when available, editable recognized text and explicit failure if no model/provider is configured.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 708. Image Text Translation

**Specification ID:** `akari.setting.16-ocr-translation.image_text_translation`

**Meaning and actual result:** Sends recognized/selected text to a configured translation provider and displays returned text in a non-destructive overlay. Preserve source text, indicate provider/language and never invent a translated result when the provider fails.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 709. Manga Translation Overlay

**Specification ID:** `akari.setting.16-ocr-translation.manga_translation_overlay`

**Meaning and actual result:** Sends recognized/selected text to a configured translation provider and displays returned text in a non-destructive overlay. Preserve source text, indicate provider/language and never invent a translated result when the provider fails.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 710. Translation Text Position

**Specification ID:** `akari.setting.16-ocr-translation.translation_text_position`

**Meaning and actual result:** Sends recognized/selected text to a configured translation provider and displays returned text in a non-destructive overlay. Preserve source text, indicate provider/language and never invent a translated result when the provider fails.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 711. Translation Font Size

**Specification ID:** `akari.setting.16-ocr-translation.translation_font_size`

**Meaning and actual result:** Changes the Novel Reader text renderer's font attributes; for Manga images, font settings apply only to UI/translation overlays and must not pretend to alter artwork text.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Slider/bounded number. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 712. Translation Font Selection

**Specification ID:** `akari.setting.16-ocr-translation.translation_font_selection`

**Meaning and actual result:** Changes the Novel Reader text renderer's font attributes; for Manga images, font settings apply only to UI/translation overlays and must not pretend to alter artwork text.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Slider/bounded number. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 713. Translation Background

**Specification ID:** `akari.setting.16-ocr-translation.translation_background`

**Meaning and actual result:** Applies theme tokens to Akari UI or the selected reader surface. Preserve original Manga/Anime artwork colors unless a separate optional image filter is active.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 714. Translation Opacity

**Specification ID:** `akari.setting.16-ocr-translation.translation_opacity`

**Meaning and actual result:** Sends recognized/selected text to a configured translation provider and displays returned text in a non-destructive overlay. Preserve source text, indicate provider/language and never invent a translated result when the provider fails.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Slider/bounded number. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 715. Translation Alignment

**Specification ID:** `akari.setting.16-ocr-translation.translation_alignment`

**Meaning and actual result:** Sends recognized/selected text to a configured translation provider and displays returned text in a non-destructive overlay. Preserve source text, indicate provider/language and never invent a translated result when the provider fails.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 716. Translation Language Selection

**Specification ID:** `akari.setting.16-ocr-translation.translation_language_selection`

**Meaning and actual result:** Sends recognized/selected text to a configured translation provider and displays returned text in a non-destructive overlay. Preserve source text, indicate provider/language and never invent a translated result when the provider fails.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Validated text/path/language input. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 717. Original Text Visibility

**Specification ID:** `akari.setting.16-ocr-translation.original_text_visibility`

**Meaning and actual result:** Controls original text visibility in the ocr and translation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open the stated visible category, tap the setting row and review the specific editor. Apply or confirm the action only after the target and effect are clear.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 718. Translation Toggle

**Specification ID:** `akari.setting.16-ocr-translation.translation_toggle`

**Meaning and actual result:** Sends recognized/selected text to a configured translation provider and displays returned text in a non-destructive overlay. Preserve source text, indicate provider/language and never invent a translated result when the provider fails.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 719. Text Overlay Customization

**Specification ID:** `akari.setting.16-ocr-translation.text_overlay_customization`

**Meaning and actual result:** Controls text overlay customization in the ocr and translation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 720. Page Text Selection

**Specification ID:** `akari.setting.16-ocr-translation.page_text_selection`

**Meaning and actual result:** Controls page text selection in the ocr and translation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Manga: Reader → visible More → Manga OCR Studio, or select a page region and choose Recognize/Translate. Novel: select a paragraph and choose Translate. Provider/language defaults are in Settings → Reading Intelligence. No Voice AI.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to Manga OCR Studio/OCR engine, language models, translation provider abstraction, text overlay renderer and Novel paragraph selection flow. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.
