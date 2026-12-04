# Local Files and Library

**Catalog range:** 623-660  
**Entries:** 38

## Category access

Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 623. Local File Reading

- **Specification ID:** `akari.setting.14-local-files-library.local_file_reading`
- **Function:** Controls local file reading in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 624. Local Folder Reading

- **Specification ID:** `akari.setting.14-local-files-library.local_folder_reading`
- **Function:** Controls local folder reading in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 625. Local Archive Reading

- **Specification ID:** `akari.setting.14-local-files-library.local_archive_reading`
- **Function:** Controls local archive reading in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 626. Local Image Import

- **Specification ID:** `akari.setting.14-local-files-library.local_image_import`
- **Function:** Controls local image import in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Action/destination
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 627. Local Manga Import

- **Specification ID:** `akari.setting.14-local-files-library.local_manga_import`
- **Function:** Controls local manga import in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Action/destination
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 628. Local CBZ Import

- **Specification ID:** `akari.setting.14-local-files-library.local_cbz_import`
- **Function:** Controls local cbz import in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 629. Local CBR Import

- **Specification ID:** `akari.setting.14-local-files-library.local_cbr_import`
- **Function:** Controls local cbr import in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 630. Local PDF Import

- **Specification ID:** `akari.setting.14-local-files-library.local_pdf_import`
- **Function:** Controls local pdf import in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 631. Automatic Folder Monitoring

- **Specification ID:** `akari.setting.14-local-files-library.automatic_folder_monitoring`
- **Function:** Controls automatic folder monitoring in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 632. Folder Watch

- **Specification ID:** `akari.setting.14-local-files-library.folder_watch`
- **Function:** Controls folder watch in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 633. Automatic New File Detection

- **Specification ID:** `akari.setting.14-local-files-library.automatic_new_file_detection`
- **Function:** Controls automatic new file detection in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 634. Automatic Library Scanning

- **Specification ID:** `akari.setting.14-local-files-library.automatic_library_scanning`
- **Function:** Controls automatic library scanning in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 635. Manual Library Scanning

- **Specification ID:** `akari.setting.14-local-files-library.manual_library_scanning`
- **Function:** Controls manual library scanning in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 636. Scan Interval

- **Specification ID:** `akari.setting.14-local-files-library.scan_interval`
- **Function:** Controls scan interval in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Action/destination
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 637. Scan on App Startup

- **Specification ID:** `akari.setting.14-local-files-library.scan_on_app_startup`
- **Function:** Controls scan on app startup in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 638. Scan on Storage Change

- **Specification ID:** `akari.setting.14-local-files-library.scan_on_storage_change`
- **Function:** Controls scan on storage change in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Action/destination
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 639. Scan on Folder Change

- **Specification ID:** `akari.setting.14-local-files-library.scan_on_folder_change`
- **Function:** Controls scan on folder change in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Action/destination
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 640. Scan Hidden Folders

- **Specification ID:** `akari.setting.14-local-files-library.scan_hidden_folders`
- **Function:** Controls scan hidden folders in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Action/destination
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 641. Hidden File Visibility

- **Specification ID:** `akari.setting.14-local-files-library.hidden_file_visibility`
- **Function:** Controls hidden file visibility in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 642. File Extension Filtering

- **Specification ID:** `akari.setting.14-local-files-library.file_extension_filtering`
- **Function:** Controls file extension filtering in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 643. Custom File Extension Support

- **Specification ID:** `akari.setting.14-local-files-library.custom_file_extension_support`
- **Function:** Controls custom file extension support in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 644. File Sorting Rules

- **Specification ID:** `akari.setting.14-local-files-library.file_sorting_rules`
- **Function:** Controls file sorting rules in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 645. Folder Sorting Rules

- **Specification ID:** `akari.setting.14-local-files-library.folder_sorting_rules`
- **Function:** Controls folder sorting rules in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 646. Series Folder Detection

- **Specification ID:** `akari.setting.14-local-files-library.series_folder_detection`
- **Function:** Controls series folder detection in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 647. Chapter Folder Detection

- **Specification ID:** `akari.setting.14-local-files-library.chapter_folder_detection`
- **Function:** Controls chapter folder detection in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 648. Volume Folder Detection

- **Specification ID:** `akari.setting.14-local-files-library.volume_folder_detection`
- **Function:** Controls volume folder detection in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 649. Nested Folder Support

- **Specification ID:** `akari.setting.14-local-files-library.nested_folder_support`
- **Function:** Controls nested folder support in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 650. Recursive Folder Scanning

- **Specification ID:** `akari.setting.14-local-files-library.recursive_folder_scanning`
- **Function:** Controls recursive folder scanning in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 651. Image Dimension Analysis

- **Specification ID:** `akari.setting.14-local-files-library.image_dimension_analysis`
- **Function:** Controls image dimension analysis in the local files and library subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 652. Image Metadata Analysis

- **Specification ID:** `akari.setting.14-local-files-library.image_metadata_analysis`
- **Function:** Controls image metadata analysis in the local files and library subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 653. Archive Metadata Analysis

- **Specification ID:** `akari.setting.14-local-files-library.archive_metadata_analysis`
- **Function:** Controls archive metadata analysis in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 654. Page Dimension Detection

- **Specification ID:** `akari.setting.14-local-files-library.page_dimension_detection`
- **Function:** Controls page dimension detection in the local files and library subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 655. Page Orientation Detection

- **Specification ID:** `akari.setting.14-local-files-library.page_orientation_detection`
- **Function:** Controls page orientation detection through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 656. Page Aspect Ratio Detection

- **Specification ID:** `akari.setting.14-local-files-library.page_aspect_ratio_detection`
- **Function:** Controls page aspect ratio detection in the local files and library subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 657. Automatic Cover Extraction

- **Specification ID:** `akari.setting.14-local-files-library.automatic_cover_extraction`
- **Function:** Controls automatic cover extraction in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 658. Cover Image Selection

- **Specification ID:** `akari.setting.14-local-files-library.cover_image_selection`
- **Function:** Controls cover image selection in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 659. Cover Image Replacement

- **Specification ID:** `akari.setting.14-local-files-library.cover_image_replacement`
- **Function:** Controls cover image replacement in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Action/destination
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 660. Custom Manga Cover

- **Specification ID:** `akari.setting.14-local-files-library.custom_manga_cover`
- **Function:** Controls custom manga cover in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Local Sources/Local Manga → Add Folder or Import Files; Settings → Local Library; SAF grants persist. Also reachable through global Settings Search.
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