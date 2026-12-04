# Deep Functional Specification — Fonts, Themes and Profiles

**Catalog range:** 721-751    
**Detailed entries:** 31

These specifications define expected behavior, not proof that all capabilities currently exist. The agent must audit the actual Akari source before implementation.

## Shared safety rules
- Keep Manga, Novel, Video, Local Library and OS/device features in their proper domains.
- Every setting/action has a visible entry point and is searchable by name and aliases.
- Ask for Android permissions only when a user performs the related operation.
- Never claim hardware, OCR, translation, archive or sync support without a working implementation.
- Keep source media/files unmodified unless the user explicitly exports or edits a copy.

## Detailed setting-by-setting contracts

## 721. Reader Font Selection

**Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_font_selection`

**Meaning and actual result:** Changes the Novel Reader text renderer's font attributes; for Manga images, font settings apply only to UI/translation overlays and must not pretend to alter artwork text.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Slider/bounded number. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 722. Reader Font Size

**Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_font_size`

**Meaning and actual result:** Changes the Novel Reader text renderer's font attributes; for Manga images, font settings apply only to UI/translation overlays and must not pretend to alter artwork text.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Slider/bounded number. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 723. Reader Font Weight

**Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_font_weight`

**Meaning and actual result:** Changes the Novel Reader text renderer's font attributes; for Manga images, font settings apply only to UI/translation overlays and must not pretend to alter artwork text.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Slider/bounded number. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 724. Reader Font Scaling

**Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_font_scaling`

**Meaning and actual result:** Changes the Novel Reader text renderer's font attributes; for Manga images, font settings apply only to UI/translation overlays and must not pretend to alter artwork text.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Slider/bounded number. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 725. Reader Language Selection

**Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_language_selection`

**Meaning and actual result:** Controls reader language selection in the fonts, themes and profiles subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Validated text/path/language input. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 726. Reader Interface Language

**Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_interface_language`

**Meaning and actual result:** Controls reader interface language in the fonts, themes and profiles subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Validated text/path/language input. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 727. Reader Theme Selection

**Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_theme_selection`

**Meaning and actual result:** Applies theme tokens to Akari UI or the selected reader surface. Preserve original Manga/Anime artwork colors unless a separate optional image filter is active.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 728. Custom Reader Themes

**Specification ID:** `akari.setting.17-fonts-themes-profiles.custom_reader_themes`

**Meaning and actual result:** Applies theme tokens to Akari UI or the selected reader surface. Preserve original Manga/Anime artwork colors unless a separate optional image filter is active.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 729. Light Reader Theme

**Specification ID:** `akari.setting.17-fonts-themes-profiles.light_reader_theme`

**Meaning and actual result:** Applies theme tokens to Akari UI or the selected reader surface. Preserve original Manga/Anime artwork colors unless a separate optional image filter is active.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 730. Dark Reader Theme

**Specification ID:** `akari.setting.17-fonts-themes-profiles.dark_reader_theme`

**Meaning and actual result:** Applies theme tokens to Akari UI or the selected reader surface. Preserve original Manga/Anime artwork colors unless a separate optional image filter is active.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 731. AMOLED Reader Theme

**Specification ID:** `akari.setting.17-fonts-themes-profiles.amoled_reader_theme`

**Meaning and actual result:** Applies theme tokens to Akari UI or the selected reader surface. Preserve original Manga/Anime artwork colors unless a separate optional image filter is active.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 732. High Contrast Theme

**Specification ID:** `akari.setting.17-fonts-themes-profiles.high_contrast_theme`

**Meaning and actual result:** Applies theme tokens to Akari UI or the selected reader surface. Preserve original Manga/Anime artwork colors unless a separate optional image filter is active.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Slider/bounded number. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 733. Custom Theme Editor

**Specification ID:** `akari.setting.17-fonts-themes-profiles.custom_theme_editor`

**Meaning and actual result:** Applies theme tokens to Akari UI or the selected reader surface. Preserve original Manga/Anime artwork colors unless a separate optional image filter is active.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 734. Custom Theme Import

**Specification ID:** `akari.setting.17-fonts-themes-profiles.custom_theme_import`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 735. Custom Theme Export

**Specification ID:** `akari.setting.17-fonts-themes-profiles.custom_theme_export`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 736. System Theme Synchronization

**Specification ID:** `akari.setting.17-fonts-themes-profiles.system_theme_synchronization`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 737. Per-Series Reader Theme

**Specification ID:** `akari.setting.17-fonts-themes-profiles.per_series_reader_theme`

**Meaning and actual result:** Applies theme tokens to Akari UI or the selected reader surface. Preserve original Manga/Anime artwork colors unless a separate optional image filter is active.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 738. Per-Book Reader Theme

**Specification ID:** `akari.setting.17-fonts-themes-profiles.per_book_reader_theme`

**Meaning and actual result:** Applies theme tokens to Akari UI or the selected reader surface. Preserve original Manga/Anime artwork colors unless a separate optional image filter is active.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 739. Per-Device Reader Theme

**Specification ID:** `akari.setting.17-fonts-themes-profiles.per_device_reader_theme`

**Meaning and actual result:** Applies theme tokens to Akari UI or the selected reader surface. Preserve original Manga/Anime artwork colors unless a separate optional image filter is active.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 740. Reading Profile Selection

**Specification ID:** `akari.setting.17-fonts-themes-profiles.reading_profile_selection`

**Meaning and actual result:** Controls reading profile selection in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 741. Custom Reading Profiles

**Specification ID:** `akari.setting.17-fonts-themes-profiles.custom_reading_profiles`

**Meaning and actual result:** Controls custom reading profiles in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 742. Automatic Reading Profile Switching

**Specification ID:** `akari.setting.17-fonts-themes-profiles.automatic_reading_profile_switching`

**Meaning and actual result:** Controls automatic reading profile switching in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Boolean only if truly binary. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 743. Profile Based on Screen Size

**Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_based_on_screen_size`

**Meaning and actual result:** Controls profile based on screen size through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Slider/bounded number. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 744. Profile Based on Orientation

**Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_based_on_orientation`

**Meaning and actual result:** Controls profile based on orientation through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 745. Profile Based on Device Type

**Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_based_on_device_type`

**Meaning and actual result:** Controls profile based on device type in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 746. Profile Based on Content Type

**Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_based_on_content_type`

**Meaning and actual result:** Controls profile based on content type in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 747. Profile Based on Reading Mode

**Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_based_on_reading_mode`

**Meaning and actual result:** Controls profile based on reading mode in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Global: Settings → Appearance → Fonts/Themes/Profiles. Manga: Reader Settings drawer → Appearance. Novel: Novel Reader → Aa/Typography. Profile switch: active reader → More → Reading Profile. Show a preview before applying fonts/themes.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 748. Profile Import

**Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_import`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 749. Profile Export

**Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_export`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 750. Profile Reset

**Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_reset`

**Meaning and actual result:** Controls profile reset in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Action/destination. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. This can change files or persistent data: display target/scope and expected impact, require confirmation, validate the destination and provide rollback/recovery when possible.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.

## 751. Profile Synchronization

**Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_synchronization`

**Meaning and actual result:** Uses a versioned schema, strict validation, conflict preview and rollback-safe transaction. Exclude secrets and credentials. Do not apply a partial import silently.

**Where it appears:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.. Also index in global Settings Search; selecting the result opens this exact editor or action, not merely the category page.

**How to open/use:** Open Settings → Advanced Reader Settings → Configuration. For reader-specific values, open the reader's More menu → Reader Configuration. Show a preview/diff, scope and confirmation before applying any import/reset/restore.

**Control and feedback:** Enum/multi-choice selector; refine against semantics. Show current value, format, target and allowed choices/ranges. For actions, show progress and final success/failure. For visual changes, show a preview; use Apply/Cancel only when immediate application is unsafe.

**Runtime integration:** Connect to AkariTheme/theme repository, Novel Reader text renderer, Manga reader visual settings and scoped reading-profile repository. Use actual data sources and domain controllers. Do not simulate filesystem access, OCR, translation, multi-window or hardware features with decorative controls. Reuse existing code and document alias mappings when two labels share a true capability.

**Persistence, security and permissions:** Choose scope based on semantics. Persist only non-secret preferences in the established repository. Use SAF content URIs and takePersistableUriPermission for user-selected folders. Never store credentials in plain settings or export secrets in backups. Ask only for permissions required by the requested action and handle denial gracefully.

**Search and discoverability:** Index the exact label, ID, category, explanation, synonyms and Bengali/English phrases. Search must deep-link to this exact editor, retain back navigation and show an unavailable reason if its provider/device requirement is not met.

**Failure modes:** Handle revoked URI grants, unsupported file/archive formats, corrupt files, insufficient storage, network/provider errors, missing OCR models, lifecycle changes and cancellation. Give a useful error and a retry/re-authorize path; do not report false success.

**Acceptance test:** Open from the specified route; run the action on a test item; verify real output and metadata; verify source content is not destructively altered; test cancel/permission denial/unsupported format; leave and reopen; test restore/migration rollback if relevant; record evidence.
