# Reader Interface

**Catalog range:** 247-278  
**Entries:** 32

## Category access

Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 247. Configurable Action Bar

- **Specification ID:** `akari.setting.07-reader-interface.configurable_action_bar`
- **Function:** Controls configurable action bar in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 248. Custom Reader Toolbar

- **Specification ID:** `akari.setting.07-reader-interface.custom_reader_toolbar`
- **Function:** Controls custom reader toolbar in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 249. Reader Toolbar Position

- **Specification ID:** `akari.setting.07-reader-interface.reader_toolbar_position`
- **Function:** Controls reader toolbar position in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 250. Reader Toolbar Visibility

- **Specification ID:** `akari.setting.07-reader-interface.reader_toolbar_visibility`
- **Function:** Controls reader toolbar visibility in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 251. Reader Toolbar Auto-Hide

- **Specification ID:** `akari.setting.07-reader-interface.reader_toolbar_auto_hide`
- **Function:** Controls reader toolbar auto-hide in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 252. Reader Menu Auto-Close

- **Specification ID:** `akari.setting.07-reader-interface.reader_menu_auto_close`
- **Function:** Controls reader menu auto-close in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 253. Reader Menu Hide Sensitivity

- **Specification ID:** `akari.setting.07-reader-interface.reader_menu_hide_sensitivity`
- **Function:** Controls reader menu hide sensitivity in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 254. Reader Menu Transparency

- **Specification ID:** `akari.setting.07-reader-interface.reader_menu_transparency`
- **Function:** Controls reader menu transparency in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 255. Reader Menu Animation

- **Specification ID:** `akari.setting.07-reader-interface.reader_menu_animation`
- **Function:** Controls reader menu animation in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 256. Reader Overlay Position

- **Specification ID:** `akari.setting.07-reader-interface.reader_overlay_position`
- **Function:** Controls reader overlay position in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 257. Reader Overlay Customization

- **Specification ID:** `akari.setting.07-reader-interface.reader_overlay_customization`
- **Function:** Controls reader overlay customization in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 258. Reader Fullscreen Mode

- **Specification ID:** `akari.setting.07-reader-interface.reader_fullscreen_mode`
- **Function:** Controls reader fullscreen mode through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Boolean only if truly binary
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 259. Immersive Reading Mode

- **Specification ID:** `akari.setting.07-reader-interface.immersive_reading_mode`
- **Function:** Controls immersive reading mode in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 260. Hide Status Bar

- **Specification ID:** `akari.setting.07-reader-interface.hide_status_bar`
- **Function:** Controls hide status bar in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 261. Hide Navigation Bar

- **Specification ID:** `akari.setting.07-reader-interface.hide_navigation_bar`
- **Function:** Controls hide navigation bar in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 262. Hide Reader Controls

- **Specification ID:** `akari.setting.07-reader-interface.hide_reader_controls`
- **Function:** Controls hide reader controls in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 263. Hide Page Information

- **Specification ID:** `akari.setting.07-reader-interface.hide_page_information`
- **Function:** Controls hide page information in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 264. Hide Page Number

- **Specification ID:** `akari.setting.07-reader-interface.hide_page_number`
- **Function:** Controls hide page number in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 265. Hide Reading Progress

- **Specification ID:** `akari.setting.07-reader-interface.hide_reading_progress`
- **Function:** Records or presents hide reading progress from actual reading-session events and durable progress data.
- **Control:** Boolean only if truly binary
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 266. Hide Chapter Information

- **Specification ID:** `akari.setting.07-reader-interface.hide_chapter_information`
- **Function:** Controls hide chapter information in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 267. Hide Thumbnails

- **Specification ID:** `akari.setting.07-reader-interface.hide_thumbnails`
- **Function:** Controls hide thumbnails in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 268. Show Thumbnails

- **Specification ID:** `akari.setting.07-reader-interface.show_thumbnails`
- **Function:** Controls show thumbnails in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 269. Thumbnail Size

- **Specification ID:** `akari.setting.07-reader-interface.thumbnail_size`
- **Function:** Controls thumbnail size in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 270. Thumbnail Position

- **Specification ID:** `akari.setting.07-reader-interface.thumbnail_position`
- **Function:** Controls thumbnail position in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 271. Thumbnail Preview

- **Specification ID:** `akari.setting.07-reader-interface.thumbnail_preview`
- **Function:** Controls thumbnail preview in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 272. Thumbnail Navigation

- **Specification ID:** `akari.setting.07-reader-interface.thumbnail_navigation`
- **Function:** Controls thumbnail navigation in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 273. Page Information Overlay

- **Specification ID:** `akari.setting.07-reader-interface.page_information_overlay`
- **Function:** Controls page information overlay in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 274. Page Dimensions Display

- **Specification ID:** `akari.setting.07-reader-interface.page_dimensions_display`
- **Function:** Controls page dimensions display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 275. Image Resolution Display

- **Specification ID:** `akari.setting.07-reader-interface.image_resolution_display`
- **Function:** Controls image resolution display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Slider/bounded number
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 276. Image File Information

- **Specification ID:** `akari.setting.07-reader-interface.image_file_information`
- **Function:** Controls image file information in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 277. Image Format Display

- **Specification ID:** `akari.setting.07-reader-interface.image_format_display`
- **Function:** Controls image format display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 278. Image Metadata Display

- **Specification ID:** `akari.setting.07-reader-interface.image_metadata_display`
- **Function:** Controls image metadata display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer. Also reachable through global Settings Search.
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