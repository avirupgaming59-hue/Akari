# Page Export and Annotation

**Catalog range:** 661-693  
**Entries:** 33

## Category access

Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 661. Set Current Page as Cover

- **Specification ID:** `akari.setting.15-page-export-annotation.set_current_page_as_cover`
- **Function:** Controls set current page as cover in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 662. Save Current Page

- **Specification ID:** `akari.setting.15-page-export-annotation.save_current_page`
- **Function:** Controls save current page in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 663. Export Current Page

- **Specification ID:** `akari.setting.15-page-export-annotation.export_current_page`
- **Function:** Controls export current page in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 664. Extract Individual Page

- **Specification ID:** `akari.setting.15-page-export-annotation.extract_individual_page`
- **Function:** Controls extract individual page in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 665. Copy Page to Clipboard

- **Specification ID:** `akari.setting.15-page-export-annotation.copy_page_to_clipboard`
- **Function:** Controls copy page to clipboard in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 666. Share Individual Page

- **Specification ID:** `akari.setting.15-page-export-annotation.share_individual_page`
- **Function:** Controls share individual page in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 667. Share Multiple Pages

- **Specification ID:** `akari.setting.15-page-export-annotation.share_multiple_pages`
- **Function:** Controls share multiple pages in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 668. Save Page as Image

- **Specification ID:** `akari.setting.15-page-export-annotation.save_page_as_image`
- **Function:** Controls save page as image in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 669. Page Export Format

- **Specification ID:** `akari.setting.15-page-export-annotation.page_export_format`
- **Function:** Controls page export format in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 670. Page Export Quality

- **Specification ID:** `akari.setting.15-page-export-annotation.page_export_quality`
- **Function:** Controls page export quality in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 671. Page Export Resolution

- **Specification ID:** `akari.setting.15-page-export-annotation.page_export_resolution`
- **Function:** Controls page export resolution in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 672. Page Export Naming

- **Specification ID:** `akari.setting.15-page-export-annotation.page_export_naming`
- **Function:** Controls page export naming in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 673. Page Export Location

- **Specification ID:** `akari.setting.15-page-export-annotation.page_export_location`
- **Function:** Controls page export location in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 674. Page Screenshot

- **Specification ID:** `akari.setting.15-page-export-annotation.page_screenshot`
- **Function:** Controls page screenshot through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 675. Page Bookmark

- **Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark`
- **Function:** Records or presents page bookmark from actual reading-session events and durable progress data.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 676. Page Bookmark Notes

- **Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark_notes`
- **Function:** Records or presents page bookmark notes from actual reading-session events and durable progress data.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 677. Page Bookmark Labels

- **Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark_labels`
- **Function:** Records or presents page bookmark labels from actual reading-session events and durable progress data.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 678. Page Bookmark Organization

- **Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark_organization`
- **Function:** Records or presents page bookmark organization from actual reading-session events and durable progress data.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 679. Page Bookmark Synchronization

- **Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark_synchronization`
- **Function:** Records or presents page bookmark synchronization from actual reading-session events and durable progress data.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 680. Page Bookmark Export

- **Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark_export`
- **Function:** Records or presents page bookmark export from actual reading-session events and durable progress data.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 681. Page Bookmark Import

- **Specification ID:** `akari.setting.15-page-export-annotation.page_bookmark_import`
- **Function:** Records or presents page bookmark import from actual reading-session events and durable progress data.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 682. Page Annotation

- **Specification ID:** `akari.setting.15-page-export-annotation.page_annotation`
- **Function:** Controls page annotation in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 683. Page Drawing

- **Specification ID:** `akari.setting.15-page-export-annotation.page_drawing`
- **Function:** Controls page drawing in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 684. Page Highlighting

- **Specification ID:** `akari.setting.15-page-export-annotation.page_highlighting`
- **Function:** Controls page highlighting in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 685. Page Notes

- **Specification ID:** `akari.setting.15-page-export-annotation.page_notes`
- **Function:** Controls page notes in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Validated text/path/language input
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 686. Page Comments

- **Specification ID:** `akari.setting.15-page-export-annotation.page_comments`
- **Function:** Controls page comments in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Validated text/path/language input
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 687. Page Markers

- **Specification ID:** `akari.setting.15-page-export-annotation.page_markers`
- **Function:** Controls page markers in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 688. Page Labeling

- **Specification ID:** `akari.setting.15-page-export-annotation.page_labeling`
- **Function:** Controls page labeling in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 689. Page Rating

- **Specification ID:** `akari.setting.15-page-export-annotation.page_rating`
- **Function:** Controls page rating in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 690. Page Favorites

- **Specification ID:** `akari.setting.15-page-export-annotation.page_favorites`
- **Function:** Controls page favorites in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 691. Page Comparison

- **Specification ID:** `akari.setting.15-page-export-annotation.page_comparison`
- **Function:** Controls page comparison in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 692. Page History

- **Specification ID:** `akari.setting.15-page-export-annotation.page_history`
- **Function:** Records or presents page history from actual reading-session events and durable progress data.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 693. Page Search

- **Specification ID:** `akari.setting.15-page-export-annotation.page_search`
- **Function:** Controls page search in the page export and annotation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → long-press page → Page Actions; toolbar More → Bookmarks/Annotations; use Android Sharesheet/MediaStore/SAF. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

## Acceptance rules

1. Do not make every entry a Boolean. Choose a control based on the real meaning.
2. Preserve all catalog identities; document aliases and share backing state only when semantics are identical.
3. Do not apply Manga bitmap settings to Novel text or Video playback.
4. Hardware/provider limitations must be explicit, never simulated.
5. OCR/translation needs real providers and visible progress/errors.
6. A setting is complete only after actual behavior and persistence are tested.