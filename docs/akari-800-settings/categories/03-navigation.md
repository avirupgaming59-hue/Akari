# Navigation

**Catalog range:** 101-126  
**Entries:** 26

## Category access

Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 101. Pages Read Statistics

- **Specification ID:** `akari.setting.03-navigation.pages_read_statistics`
- **Function:** Records or presents pages read statistics from actual reading-session events and durable progress data.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 102. Session Reading Statistics

- **Specification ID:** `akari.setting.03-navigation.session_reading_statistics`
- **Function:** Records or presents session reading statistics from actual reading-session events and durable progress data.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 103. Page Jump

- **Specification ID:** `akari.setting.03-navigation.page_jump`
- **Function:** Controls page jump in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 104. Chapter Jump

- **Specification ID:** `akari.setting.03-navigation.chapter_jump`
- **Function:** Controls chapter jump in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 105. Volume Jump

- **Specification ID:** `akari.setting.03-navigation.volume_jump`
- **Function:** Controls volume jump in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 106. First Page Navigation

- **Specification ID:** `akari.setting.03-navigation.first_page_navigation`
- **Function:** Controls first page navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 107. Last Page Navigation

- **Specification ID:** `akari.setting.03-navigation.last_page_navigation`
- **Function:** Controls last page navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 108. Previous Page Navigation

- **Specification ID:** `akari.setting.03-navigation.previous_page_navigation`
- **Function:** Controls previous page navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 109. Next Page Navigation

- **Specification ID:** `akari.setting.03-navigation.next_page_navigation`
- **Function:** Controls next page navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 110. Previous Chapter Navigation

- **Specification ID:** `akari.setting.03-navigation.previous_chapter_navigation`
- **Function:** Controls previous chapter navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 111. Next Chapter Navigation

- **Specification ID:** `akari.setting.03-navigation.next_chapter_navigation`
- **Function:** Controls next chapter navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 112. Previous Volume Navigation

- **Specification ID:** `akari.setting.03-navigation.previous_volume_navigation`
- **Function:** Controls previous volume navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 113. Next Volume Navigation

- **Specification ID:** `akari.setting.03-navigation.next_volume_navigation`
- **Function:** Controls next volume navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 114. Page Number Input

- **Specification ID:** `akari.setting.03-navigation.page_number_input`
- **Function:** Controls page number input in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 115. Page Slider Navigation

- **Specification ID:** `akari.setting.03-navigation.page_slider_navigation`
- **Function:** Controls page slider navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 116. Thumbnail Navigation

- **Specification ID:** `akari.setting.03-navigation.thumbnail_navigation`
- **Function:** Controls thumbnail navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 117. Page Overview Navigator

- **Specification ID:** `akari.setting.03-navigation.page_overview_navigator`
- **Function:** Controls page overview navigator in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 118. Page Preview Strip

- **Specification ID:** `akari.setting.03-navigation.page_preview_strip`
- **Function:** Controls page preview strip in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 119. Page Grid Navigator

- **Specification ID:** `akari.setting.03-navigation.page_grid_navigator`
- **Function:** Controls page grid navigator in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 120. Page Bookmark Navigation

- **Specification ID:** `akari.setting.03-navigation.page_bookmark_navigation`
- **Function:** Records or presents page bookmark navigation from actual reading-session events and durable progress data.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 121. Previous Bookmark Navigation

- **Specification ID:** `akari.setting.03-navigation.previous_bookmark_navigation`
- **Function:** Records or presents previous bookmark navigation from actual reading-session events and durable progress data.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 122. Next Bookmark Navigation

- **Specification ID:** `akari.setting.03-navigation.next_bookmark_navigation`
- **Function:** Records or presents next bookmark navigation from actual reading-session events and durable progress data.
- **Control:** Action/destination
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 123. Quick Page Navigation

- **Specification ID:** `akari.setting.03-navigation.quick_page_navigation`
- **Function:** Controls quick page navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 124. Navigation History

- **Specification ID:** `akari.setting.03-navigation.navigation_history`
- **Function:** Records or presents navigation history from actual reading-session events and durable progress data.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 125. Backward Navigation History

- **Specification ID:** `akari.setting.03-navigation.backward_navigation_history`
- **Function:** Records or presents backward navigation history from actual reading-session events and durable progress data.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 126. Forward Navigation History

- **Specification ID:** `akari.setting.03-navigation.forward_navigation_history`
- **Function:** Records or presents forward navigation history from actual reading-session events and durable progress data.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation. Also reachable through global Settings Search.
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