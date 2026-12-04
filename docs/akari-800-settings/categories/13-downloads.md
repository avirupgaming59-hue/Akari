# Downloads

**Catalog range:** 494-622  
**Entries:** 129

## Category access

Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 494. Download Location

- **Specification ID:** `akari.setting.13-downloads.download_location`
- **Function:** Controls download location in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 495. Default Download Directory

- **Specification ID:** `akari.setting.13-downloads.default_download_directory`
- **Function:** Controls default download directory in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 496. Custom Download Directory

- **Specification ID:** `akari.setting.13-downloads.custom_download_directory`
- **Function:** Controls custom download directory in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 497. Internal Storage Download

- **Specification ID:** `akari.setting.13-downloads.internal_storage_download`
- **Function:** Controls internal storage download in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 498. External Storage Download

- **Specification ID:** `akari.setting.13-downloads.external_storage_download`
- **Function:** Controls external storage download in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 499. SD Card Download

- **Specification ID:** `akari.setting.13-downloads.sd_card_download`
- **Function:** Controls sd card download in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 500. USB Storage Download

- **Specification ID:** `akari.setting.13-downloads.usb_storage_download`
- **Function:** Controls usb storage download in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 501. Per-Series Download Location

- **Specification ID:** `akari.setting.13-downloads.per_series_download_location`
- **Function:** Controls per-series download location in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 502. Per-Source Download Location

- **Specification ID:** `akari.setting.13-downloads.per_source_download_location`
- **Function:** Controls per-source download location in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 503. Download Folder Organization

- **Specification ID:** `akari.setting.13-downloads.download_folder_organization`
- **Function:** Controls download folder organization in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 504. Download Folder Naming

- **Specification ID:** `akari.setting.13-downloads.download_folder_naming`
- **Function:** Controls download folder naming in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 505. Download Filename Format

- **Specification ID:** `akari.setting.13-downloads.download_filename_format`
- **Function:** Controls download filename format in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 506. Original Filename Preservation

- **Specification ID:** `akari.setting.13-downloads.original_filename_preservation`
- **Function:** Controls original filename preservation in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 507. Custom Filename Pattern

- **Specification ID:** `akari.setting.13-downloads.custom_filename_pattern`
- **Function:** Controls custom filename pattern in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 508. Chapter Filename Format

- **Specification ID:** `akari.setting.13-downloads.chapter_filename_format`
- **Function:** Controls chapter filename format in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 509. Volume Filename Format

- **Specification ID:** `akari.setting.13-downloads.volume_filename_format`
- **Function:** Controls volume filename format in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 510. Downloaded Chapter Naming

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_naming`
- **Function:** Controls downloaded chapter naming in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 511. Automatic Download Naming

- **Specification ID:** `akari.setting.13-downloads.automatic_download_naming`
- **Function:** Controls automatic download naming in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 512. Download Archive Format

- **Specification ID:** `akari.setting.13-downloads.download_archive_format`
- **Function:** Controls download archive format in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 513. CBZ Download Format

- **Specification ID:** `akari.setting.13-downloads.cbz_download_format`
- **Function:** Controls cbz download format in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 514. ZIP Download Format

- **Specification ID:** `akari.setting.13-downloads.zip_download_format`
- **Function:** Controls zip download format in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 515. Image Folder Download

- **Specification ID:** `akari.setting.13-downloads.image_folder_download`
- **Function:** Controls image folder download in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 516. Archive Extraction

- **Specification ID:** `akari.setting.13-downloads.archive_extraction`
- **Function:** Controls archive extraction in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 517. Automatic Archive Extraction

- **Specification ID:** `akari.setting.13-downloads.automatic_archive_extraction`
- **Function:** Controls automatic archive extraction in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 518. Archive Compression

- **Specification ID:** `akari.setting.13-downloads.archive_compression`
- **Function:** Controls archive compression in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Slider/bounded number
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 519. Archive Integrity Verification

- **Specification ID:** `akari.setting.13-downloads.archive_integrity_verification`
- **Function:** Controls archive integrity verification in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 520. Archive Password Support

- **Specification ID:** `akari.setting.13-downloads.archive_password_support`
- **Function:** Controls archive password support in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 521. Archive Format Selection

- **Specification ID:** `akari.setting.13-downloads.archive_format_selection`
- **Function:** Controls archive format selection in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 522. CBZ Support

- **Specification ID:** `akari.setting.13-downloads.cbz_support`
- **Function:** Controls cbz support in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 523. CBR Support

- **Specification ID:** `akari.setting.13-downloads.cbr_support`
- **Function:** Controls cbr support in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 524. CB7 Support

- **Specification ID:** `akari.setting.13-downloads.cb7_support`
- **Function:** Controls cb7 support in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 525. CBT Support

- **Specification ID:** `akari.setting.13-downloads.cbt_support`
- **Function:** Controls cbt support in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 526. ZIP Support

- **Specification ID:** `akari.setting.13-downloads.zip_support`
- **Function:** Controls zip support in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 527. RAR Support

- **Specification ID:** `akari.setting.13-downloads.rar_support`
- **Function:** Controls rar support in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 528. 7Z Support

- **Specification ID:** `akari.setting.13-downloads.7z_support`
- **Function:** Controls 7z support in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 529. TAR Support

- **Specification ID:** `akari.setting.13-downloads.tar_support`
- **Function:** Controls tar support in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 530. PDF Support

- **Specification ID:** `akari.setting.13-downloads.pdf_support`
- **Function:** Controls pdf support in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 531. Image Folder Support

- **Specification ID:** `akari.setting.13-downloads.image_folder_support`
- **Function:** Controls image folder support in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 532. Download Chapter Range

- **Specification ID:** `akari.setting.13-downloads.download_chapter_range`
- **Function:** Controls download chapter range in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 533. Download Selected Chapters

- **Specification ID:** `akari.setting.13-downloads.download_selected_chapters`
- **Function:** Controls download selected chapters in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 534. Download All Chapters

- **Specification ID:** `akari.setting.13-downloads.download_all_chapters`
- **Function:** Controls download all chapters in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 535. Download Unread Chapters

- **Specification ID:** `akari.setting.13-downloads.download_unread_chapters`
- **Function:** Controls download unread chapters in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 536. Download Read Chapters

- **Specification ID:** `akari.setting.13-downloads.download_read_chapters`
- **Function:** Controls download read chapters in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 537. Download Latest Chapters

- **Specification ID:** `akari.setting.13-downloads.download_latest_chapters`
- **Function:** Controls download latest chapters in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 538. Download New Chapters

- **Specification ID:** `akari.setting.13-downloads.download_new_chapters`
- **Function:** Controls download new chapters in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 539. Download by Volume

- **Specification ID:** `akari.setting.13-downloads.download_by_volume`
- **Function:** Controls download by volume in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 540. Download by Chapter Number

- **Specification ID:** `akari.setting.13-downloads.download_by_chapter_number`
- **Function:** Controls download by chapter number in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 541. Download by Date Range

- **Specification ID:** `akari.setting.13-downloads.download_by_date_range`
- **Function:** Controls download by date range in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 542. Download by Custom Filter

- **Specification ID:** `akari.setting.13-downloads.download_by_custom_filter`
- **Function:** Controls download by custom filter in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 543. Automatic Chapter Download

- **Specification ID:** `akari.setting.13-downloads.automatic_chapter_download`
- **Function:** Controls automatic chapter download in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 544. Automatic New Chapter Download

- **Specification ID:** `akari.setting.13-downloads.automatic_new_chapter_download`
- **Function:** Controls automatic new chapter download in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 545. Scheduled Chapter Download

- **Specification ID:** `akari.setting.13-downloads.scheduled_chapter_download`
- **Function:** Controls scheduled chapter download in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 546. Background Chapter Download

- **Specification ID:** `akari.setting.13-downloads.background_chapter_download`
- **Function:** Controls background chapter download in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 547. Download on Wi-Fi Only

- **Specification ID:** `akari.setting.13-downloads.download_on_wi_fi_only`
- **Function:** Controls download on wi-fi only in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 548. Download on Mobile Data

- **Specification ID:** `akari.setting.13-downloads.download_on_mobile_data`
- **Function:** Controls download on mobile data in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 549. Download on Unmetered Network

- **Specification ID:** `akari.setting.13-downloads.download_on_unmetered_network`
- **Function:** Controls download on unmetered network in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 550. Download While Charging

- **Specification ID:** `akari.setting.13-downloads.download_while_charging`
- **Function:** Controls download while charging in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 551. Download Battery Threshold

- **Specification ID:** `akari.setting.13-downloads.download_battery_threshold`
- **Function:** Controls download battery threshold in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Slider/bounded number
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 552. Download Network Restriction

- **Specification ID:** `akari.setting.13-downloads.download_network_restriction`
- **Function:** Controls download network restriction in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 553. Download Data Usage Limit

- **Specification ID:** `akari.setting.13-downloads.download_data_usage_limit`
- **Function:** Controls download data usage limit in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Slider/bounded number
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 554. Download Speed Limit

- **Specification ID:** `akari.setting.13-downloads.download_speed_limit`
- **Function:** Controls download speed limit in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Slider/bounded number
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 555. Download Bandwidth Limit

- **Specification ID:** `akari.setting.13-downloads.download_bandwidth_limit`
- **Function:** Controls download bandwidth limit in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Slider/bounded number
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 556. Download Concurrency Limit

- **Specification ID:** `akari.setting.13-downloads.download_concurrency_limit`
- **Function:** Controls download concurrency limit in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Slider/bounded number
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 557. Concurrent Chapter Downloads

- **Specification ID:** `akari.setting.13-downloads.concurrent_chapter_downloads`
- **Function:** Controls concurrent chapter downloads in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 558. Concurrent Source Downloads

- **Specification ID:** `akari.setting.13-downloads.concurrent_source_downloads`
- **Function:** Controls concurrent source downloads in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 559. Concurrent Page Downloads

- **Specification ID:** `akari.setting.13-downloads.concurrent_page_downloads`
- **Function:** Controls concurrent page downloads in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 560. Download Queue Management

- **Specification ID:** `akari.setting.13-downloads.download_queue_management`
- **Function:** Controls download queue management in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 561. Download Queue Priority

- **Specification ID:** `akari.setting.13-downloads.download_queue_priority`
- **Function:** Controls download queue priority in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 562. Download Queue Reordering

- **Specification ID:** `akari.setting.13-downloads.download_queue_reordering`
- **Function:** Controls download queue reordering in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 563. Download Queue Pause

- **Specification ID:** `akari.setting.13-downloads.download_queue_pause`
- **Function:** Controls download queue pause in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 564. Download Queue Resume

- **Specification ID:** `akari.setting.13-downloads.download_queue_resume`
- **Function:** Controls download queue resume in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 565. Download Queue Cancellation

- **Specification ID:** `akari.setting.13-downloads.download_queue_cancellation`
- **Function:** Controls download queue cancellation in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 566. Download Queue Clear

- **Specification ID:** `akari.setting.13-downloads.download_queue_clear`
- **Function:** Controls download queue clear in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 567. Download Queue Persistence

- **Specification ID:** `akari.setting.13-downloads.download_queue_persistence`
- **Function:** Controls download queue persistence in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 568. Download Progress Persistence

- **Specification ID:** `akari.setting.13-downloads.download_progress_persistence`
- **Function:** Controls download progress persistence in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Slider/bounded number
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 569. Download Progress Notifications

- **Specification ID:** `akari.setting.13-downloads.download_progress_notifications`
- **Function:** Controls download progress notifications in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Slider/bounded number
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 570. Download Completion Notifications

- **Specification ID:** `akari.setting.13-downloads.download_completion_notifications`
- **Function:** Controls download completion notifications in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 571. Download Failure Notifications

- **Specification ID:** `akari.setting.13-downloads.download_failure_notifications`
- **Function:** Controls download failure notifications in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 572. Download Retry Count

- **Specification ID:** `akari.setting.13-downloads.download_retry_count`
- **Function:** Controls download retry count in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 573. Automatic Download Retry

- **Specification ID:** `akari.setting.13-downloads.automatic_download_retry`
- **Function:** Controls automatic download retry in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 574. Download Retry Delay

- **Specification ID:** `akari.setting.13-downloads.download_retry_delay`
- **Function:** Controls download retry delay in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 575. Download Timeout

- **Specification ID:** `akari.setting.13-downloads.download_timeout`
- **Function:** Controls download timeout in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Slider/bounded number
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 576. Download Failure Recovery

- **Specification ID:** `akari.setting.13-downloads.download_failure_recovery`
- **Function:** Controls download failure recovery in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 577. Failed Download Management

- **Specification ID:** `akari.setting.13-downloads.failed_download_management`
- **Function:** Controls failed download management in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 578. Duplicate Download Detection

- **Specification ID:** `akari.setting.13-downloads.duplicate_download_detection`
- **Function:** Controls duplicate download detection in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 579. Duplicate Chapter Download Prevention

- **Specification ID:** `akari.setting.13-downloads.duplicate_chapter_download_prevention`
- **Function:** Controls duplicate chapter download prevention in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 580. Download Integrity Check

- **Specification ID:** `akari.setting.13-downloads.download_integrity_check`
- **Function:** Controls download integrity check in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 581. Download Verification

- **Specification ID:** `akari.setting.13-downloads.download_verification`
- **Function:** Controls download verification in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 582. Download Checksum Validation

- **Specification ID:** `akari.setting.13-downloads.download_checksum_validation`
- **Function:** Controls download checksum validation in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 583. Downloaded Chapter Validation

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_validation`
- **Function:** Controls downloaded chapter validation in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 584. Downloaded Chapter Refresh

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_refresh`
- **Function:** Controls downloaded chapter refresh in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 585. Downloaded Chapter Update

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_update`
- **Function:** Controls downloaded chapter update in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 586. Downloaded Chapter Replacement

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_replacement`
- **Function:** Controls downloaded chapter replacement in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 587. Downloaded Chapter Removal

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_removal`
- **Function:** Controls downloaded chapter removal in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 588. Automatic Download Cleanup

- **Specification ID:** `akari.setting.13-downloads.automatic_download_cleanup`
- **Function:** Controls automatic download cleanup in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 589. Automatic Read Chapter Removal

- **Specification ID:** `akari.setting.13-downloads.automatic_read_chapter_removal`
- **Function:** Controls automatic read chapter removal in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 590. Download Retention Limit

- **Specification ID:** `akari.setting.13-downloads.download_retention_limit`
- **Function:** Controls download retention limit in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Slider/bounded number
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 591. Maximum Download Storage

- **Specification ID:** `akari.setting.13-downloads.maximum_download_storage`
- **Function:** Controls maximum download storage in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 592. Download Storage Warning

- **Specification ID:** `akari.setting.13-downloads.download_storage_warning`
- **Function:** Controls download storage warning in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 593. Download Storage Statistics

- **Specification ID:** `akari.setting.13-downloads.download_storage_statistics`
- **Function:** Controls download storage statistics in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 594. Downloaded Chapter Count

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_count`
- **Function:** Controls downloaded chapter count in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Slider/bounded number
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 595. Downloaded Manga Management

- **Specification ID:** `akari.setting.13-downloads.downloaded_manga_management`
- **Function:** Controls downloaded manga management in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 596. Downloaded-Only Reading Mode

- **Specification ID:** `akari.setting.13-downloads.downloaded_only_reading_mode`
- **Function:** Controls downloaded-only reading mode in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 597. Offline Reading Mode

- **Specification ID:** `akari.setting.13-downloads.offline_reading_mode`
- **Function:** Controls offline reading mode in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 598. Offline Library Access

- **Specification ID:** `akari.setting.13-downloads.offline_library_access`
- **Function:** Controls offline library access in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 599. Offline Chapter Availability

- **Specification ID:** `akari.setting.13-downloads.offline_chapter_availability`
- **Function:** Controls offline chapter availability in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 600. Offline Reading Progress

- **Specification ID:** `akari.setting.13-downloads.offline_reading_progress`
- **Function:** Records or presents offline reading progress from actual reading-session events and durable progress data.
- **Control:** Slider/bounded number
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 601. Offline Thumbnail Access

- **Specification ID:** `akari.setting.13-downloads.offline_thumbnail_access`
- **Function:** Controls offline thumbnail access in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 602. Offline Metadata Access

- **Specification ID:** `akari.setting.13-downloads.offline_metadata_access`
- **Function:** Controls offline metadata access in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 603. Offline Search

- **Specification ID:** `akari.setting.13-downloads.offline_search`
- **Function:** Controls offline search in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 604. Offline Chapter Filtering

- **Specification ID:** `akari.setting.13-downloads.offline_chapter_filtering`
- **Function:** Controls offline chapter filtering in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 605. Offline Library Synchronization

- **Specification ID:** `akari.setting.13-downloads.offline_library_synchronization`
- **Function:** Controls offline library synchronization in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 606. Automatic Download Status Detection

- **Specification ID:** `akari.setting.13-downloads.automatic_download_status_detection`
- **Function:** Controls automatic download status detection in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 607. Downloaded Chapter Sorting

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_sorting`
- **Function:** Controls downloaded chapter sorting in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 608. Downloaded Chapter Filtering

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_filtering`
- **Function:** Controls downloaded chapter filtering in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 609. Downloaded Chapter Search

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_search`
- **Function:** Controls downloaded chapter search in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 610. Downloaded Chapter Export

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_export`
- **Function:** Controls downloaded chapter export in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 611. Downloaded Chapter Import

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_import`
- **Function:** Controls downloaded chapter import in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 612. Downloaded Chapter Backup

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_backup`
- **Function:** Controls downloaded chapter backup in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 613. Downloaded Chapter Restore

- **Specification ID:** `akari.setting.13-downloads.downloaded_chapter_restore`
- **Function:** Controls downloaded chapter restore in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Action/destination
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 614. Download Folder Migration

- **Specification ID:** `akari.setting.13-downloads.download_folder_migration`
- **Function:** Controls download folder migration in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 615. Download Storage Migration

- **Specification ID:** `akari.setting.13-downloads.download_storage_migration`
- **Function:** Controls download storage migration in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 616. Download Location Permission Management

- **Specification ID:** `akari.setting.13-downloads.download_location_permission_management`
- **Function:** Controls download location permission management in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Validated text/path/language input
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 617. Download Storage Access Framework

- **Specification ID:** `akari.setting.13-downloads.download_storage_access_framework`
- **Function:** Controls download storage access framework in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 618. Remote File Streaming

- **Specification ID:** `akari.setting.13-downloads.remote_file_streaming`
- **Function:** Controls remote file streaming in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 619. Remote Archive Streaming

- **Specification ID:** `akari.setting.13-downloads.remote_archive_streaming`
- **Function:** Controls remote archive streaming in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 620. Remote Image Streaming

- **Specification ID:** `akari.setting.13-downloads.remote_image_streaming`
- **Function:** Controls remote image streaming in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 621. Remote Chapter Loading

- **Specification ID:** `akari.setting.13-downloads.remote_chapter_loading`
- **Function:** Controls remote chapter loading in the downloads subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 622. Remote Download Management

- **Specification ID:** `akari.setting.13-downloads.remote_download_management`
- **Function:** Controls remote download management in the real download/archive pipeline, validating source support, permission, integrity, queue, cancel and retry.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Downloads/Download Queue; Settings → Downloads & Network; Manga/Novel details expose chapter/volume download actions. Also reachable through global Settings Search.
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