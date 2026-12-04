# Reading System and Page Layout

**Catalog range:** 1-50  
**Entries:** 50

## Category access

Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 001. Default Reading Mode

- **Specification ID:** `akari.setting.01-reading-system-page-layout.default_reading_mode`
- **Function:** Controls default reading mode in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 002. Right-to-Left Reading

- **Specification ID:** `akari.setting.01-reading-system-page-layout.right_to_left_reading`
- **Function:** Sets RTL page progression; Next/Previous and horizontal swipes follow reading direction.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 003. Left-to-Right Reading

- **Specification ID:** `akari.setting.01-reading-system-page-layout.left_to_right_reading`
- **Function:** Sets LTR page progression; Next/Previous and horizontal swipes follow reading direction.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 004. Top-to-Bottom Reading

- **Specification ID:** `akari.setting.01-reading-system-page-layout.top_to_bottom_reading`
- **Function:** Controls top-to-bottom reading in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 005. Bottom-to-Top Reading

- **Specification ID:** `akari.setting.01-reading-system-page-layout.bottom_to_top_reading`
- **Function:** Controls bottom-to-top reading in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 006. Vertical Reading Mode

- **Specification ID:** `akari.setting.01-reading-system-page-layout.vertical_reading_mode`
- **Function:** Selects vertical reading mode and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 007. Horizontal Reading Mode

- **Specification ID:** `akari.setting.01-reading-system-page-layout.horizontal_reading_mode`
- **Function:** Selects horizontal reading mode and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 008. Webtoon Reading Mode

- **Specification ID:** `akari.setting.01-reading-system-page-layout.webtoon_reading_mode`
- **Function:** Selects webtoon reading mode and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 009. Long Strip Reading Mode

- **Specification ID:** `akari.setting.01-reading-system-page-layout.long_strip_reading_mode`
- **Function:** Controls long strip reading mode in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 010. Long Strip with Gaps

- **Specification ID:** `akari.setting.01-reading-system-page-layout.long_strip_with_gaps`
- **Function:** Controls long strip with gaps in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 011. Paged Reading Mode

- **Specification ID:** `akari.setting.01-reading-system-page-layout.paged_reading_mode`
- **Function:** Selects paged reading mode and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 012. Continuous Scrolling

- **Specification ID:** `akari.setting.01-reading-system-page-layout.continuous_scrolling`
- **Function:** Selects continuous scrolling and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 013. Continuous Horizontal Scrolling

- **Specification ID:** `akari.setting.01-reading-system-page-layout.continuous_horizontal_scrolling`
- **Function:** Selects continuous horizontal scrolling and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 014. Continuous Vertical Scrolling

- **Specification ID:** `akari.setting.01-reading-system-page-layout.continuous_vertical_scrolling`
- **Function:** Selects continuous vertical scrolling and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 015. Single Page Mode

- **Specification ID:** `akari.setting.01-reading-system-page-layout.single_page_mode`
- **Function:** Controls single page mode in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 016. Double Page Mode

- **Specification ID:** `akari.setting.01-reading-system-page-layout.double_page_mode`
- **Function:** Controls double page mode in spread layout rules without altering source page files.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 017. Automatic Double Page Mode

- **Specification ID:** `akari.setting.01-reading-system-page-layout.automatic_double_page_mode`
- **Function:** Controls automatic double page mode in spread layout rules without altering source page files.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 018. Double Page Manga Mode

- **Specification ID:** `akari.setting.01-reading-system-page-layout.double_page_manga_mode`
- **Function:** Controls double page manga mode in spread layout rules without altering source page files.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 019. Double Page with Cover

- **Specification ID:** `akari.setting.01-reading-system-page-layout.double_page_with_cover`
- **Function:** Controls double page with cover in spread layout rules without altering source page files.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 020. Automatic Cover Detection

- **Specification ID:** `akari.setting.01-reading-system-page-layout.automatic_cover_detection`
- **Function:** Controls automatic cover detection in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 021. First Page Isolation

- **Specification ID:** `akari.setting.01-reading-system-page-layout.first_page_isolation`
- **Function:** Controls first page isolation in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 022. Last Page Isolation

- **Specification ID:** `akari.setting.01-reading-system-page-layout.last_page_isolation`
- **Function:** Controls last page isolation in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 023. Chapter Cover Isolation

- **Specification ID:** `akari.setting.01-reading-system-page-layout.chapter_cover_isolation`
- **Function:** Controls chapter cover isolation in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 024. Chapter Transition Isolation

- **Specification ID:** `akari.setting.01-reading-system-page-layout.chapter_transition_isolation`
- **Function:** Controls chapter transition isolation in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 025. Automatic Reading Mode Detection

- **Specification ID:** `akari.setting.01-reading-system-page-layout.automatic_reading_mode_detection`
- **Function:** Controls automatic reading mode detection in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 026. Per-Series Reading Mode

- **Specification ID:** `akari.setting.01-reading-system-page-layout.per_series_reading_mode`
- **Function:** Controls per-series reading mode in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 027. Per-Chapter Reading Mode

- **Specification ID:** `akari.setting.01-reading-system-page-layout.per_chapter_reading_mode`
- **Function:** Controls per-chapter reading mode in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 028. Per-Source Reading Mode

- **Specification ID:** `akari.setting.01-reading-system-page-layout.per_source_reading_mode`
- **Function:** Controls per-source reading mode in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 029. Per-Book Reading Profile

- **Specification ID:** `akari.setting.01-reading-system-page-layout.per_book_reading_profile`
- **Function:** Controls per-book reading profile in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 030. Reading Direction Detection

- **Specification ID:** `akari.setting.01-reading-system-page-layout.reading_direction_detection`
- **Function:** Controls reading direction detection in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 031. Automatic Manga Direction Detection

- **Specification ID:** `akari.setting.01-reading-system-page-layout.automatic_manga_direction_detection`
- **Function:** Controls automatic manga direction detection in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 032. Automatic Webtoon Detection

- **Specification ID:** `akari.setting.01-reading-system-page-layout.automatic_webtoon_detection`
- **Function:** Selects automatic webtoon detection and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 033. Automatic Page Layout Detection

- **Specification ID:** `akari.setting.01-reading-system-page-layout.automatic_page_layout_detection`
- **Function:** Controls automatic page layout detection in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 034. Automatic Page Orientation Detection

- **Specification ID:** `akari.setting.01-reading-system-page-layout.automatic_page_orientation_detection`
- **Function:** Controls automatic page orientation detection through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 035. Automatic Page Pairing

- **Specification ID:** `akari.setting.01-reading-system-page-layout.automatic_page_pairing`
- **Function:** Controls automatic page pairing in spread layout rules without altering source page files.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 036. Manual Page Pairing

- **Specification ID:** `akari.setting.01-reading-system-page-layout.manual_page_pairing`
- **Function:** Controls manual page pairing in spread layout rules without altering source page files.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 037. Page Pairing Rules

- **Specification ID:** `akari.setting.01-reading-system-page-layout.page_pairing_rules`
- **Function:** Controls page pairing rules in spread layout rules without altering source page files.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 038. Double Page Offset

- **Specification ID:** `akari.setting.01-reading-system-page-layout.double_page_offset`
- **Function:** Controls double page offset in spread layout rules without altering source page files.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 039. Double Page Gutter

- **Specification ID:** `akari.setting.01-reading-system-page-layout.double_page_gutter`
- **Function:** Controls double page gutter in spread layout rules without altering source page files.
- **Control:** Slider/bounded number
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 040. Comic Spine Simulation

- **Specification ID:** `akari.setting.01-reading-system-page-layout.comic_spine_simulation`
- **Function:** Controls comic spine simulation in spread layout rules without altering source page files.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 041. Page Binding Direction

- **Specification ID:** `akari.setting.01-reading-system-page-layout.page_binding_direction`
- **Function:** Controls page binding direction in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 042. Page Order Reversal

- **Specification ID:** `akari.setting.01-reading-system-page-layout.page_order_reversal`
- **Function:** Controls page order reversal in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 043. Reverse Page Navigation

- **Specification ID:** `akari.setting.01-reading-system-page-layout.reverse_page_navigation`
- **Function:** Controls reverse page navigation in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 044. Reverse Scrolling Direction

- **Specification ID:** `akari.setting.01-reading-system-page-layout.reverse_scrolling_direction`
- **Function:** Controls reverse scrolling direction in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 045. Reading Flow Customization

- **Specification ID:** `akari.setting.01-reading-system-page-layout.reading_flow_customization`
- **Function:** Controls reading flow customization in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 046. Page Sequence Customization

- **Specification ID:** `akari.setting.01-reading-system-page-layout.page_sequence_customization`
- **Function:** Controls page sequence customization in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 047. Chapter Sequence Customization

- **Specification ID:** `akari.setting.01-reading-system-page-layout.chapter_sequence_customization`
- **Function:** Controls chapter sequence customization in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 048. Automatic Chapter Progression

- **Specification ID:** `akari.setting.01-reading-system-page-layout.automatic_chapter_progression`
- **Function:** Records or presents automatic chapter progression from actual reading-session events and durable progress data.
- **Control:** Boolean only if truly binary
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 049. Automatic Next Chapter

- **Specification ID:** `akari.setting.01-reading-system-page-layout.automatic_next_chapter`
- **Function:** Controls automatic next chapter in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 050. Automatic Previous Chapter

- **Specification ID:** `akari.setting.01-reading-system-page-layout.automatic_previous_chapter`
- **Function:** Controls automatic previous chapter in the reading system and page layout subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Library → Manga Reader → visible Settings button → Reader Settings drawer → Reading Modes/Layout. Also reachable through global Settings Search.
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