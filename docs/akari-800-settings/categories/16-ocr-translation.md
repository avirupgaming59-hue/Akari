# OCR and Translation

**Catalog range:** 694-720  
**Entries:** 27

## Category access

Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 694. Image Text Recognition

- **Specification ID:** `akari.setting.16-ocr-translation.image_text_recognition`
- **Function:** Controls image text recognition in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 695. OCR Language Selection

- **Specification ID:** `akari.setting.16-ocr-translation.ocr_language_selection`
- **Function:** Controls ocr language selection in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Validated text/path/language input
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 696. OCR Text Extraction

- **Specification ID:** `akari.setting.16-ocr-translation.ocr_text_extraction`
- **Function:** Controls ocr text extraction in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 697. OCR Text Search

- **Specification ID:** `akari.setting.16-ocr-translation.ocr_text_search`
- **Function:** Controls ocr text search in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Action/destination
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 698. OCR Text Copy

- **Specification ID:** `akari.setting.16-ocr-translation.ocr_text_copy`
- **Function:** Controls ocr text copy in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Action/destination
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 699. OCR Text Export

- **Specification ID:** `akari.setting.16-ocr-translation.ocr_text_export`
- **Function:** Controls ocr text export in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Action/destination
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 700. OCR Region Selection

- **Specification ID:** `akari.setting.16-ocr-translation.ocr_region_selection`
- **Function:** Controls ocr region selection in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 701. OCR Page Recognition

- **Specification ID:** `akari.setting.16-ocr-translation.ocr_page_recognition`
- **Function:** Controls ocr page recognition in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 702. Manga Text Detection

- **Specification ID:** `akari.setting.16-ocr-translation.manga_text_detection`
- **Function:** Controls manga text detection in the ocr and translation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 703. Speech Bubble Detection

- **Specification ID:** `akari.setting.16-ocr-translation.speech_bubble_detection`
- **Function:** Controls speech bubble detection in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 704. Speech Bubble Recognition

- **Specification ID:** `akari.setting.16-ocr-translation.speech_bubble_recognition`
- **Function:** Controls speech bubble recognition in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 705. Vertical Text Recognition

- **Specification ID:** `akari.setting.16-ocr-translation.vertical_text_recognition`
- **Function:** Selects vertical text recognition and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 706. Horizontal Text Recognition

- **Specification ID:** `akari.setting.16-ocr-translation.horizontal_text_recognition`
- **Function:** Selects horizontal text recognition and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 707. Right-to-Left Text Recognition

- **Specification ID:** `akari.setting.16-ocr-translation.right_to_left_text_recognition`
- **Function:** Sets RTL page progression; Next/Previous and horizontal swipes follow reading direction.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 708. Image Text Translation

- **Specification ID:** `akari.setting.16-ocr-translation.image_text_translation`
- **Function:** Controls image text translation in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 709. Manga Translation Overlay

- **Specification ID:** `akari.setting.16-ocr-translation.manga_translation_overlay`
- **Function:** Controls manga translation overlay in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 710. Translation Text Position

- **Specification ID:** `akari.setting.16-ocr-translation.translation_text_position`
- **Function:** Controls translation text position in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 711. Translation Font Size

- **Specification ID:** `akari.setting.16-ocr-translation.translation_font_size`
- **Function:** Controls translation font size in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 712. Translation Font Selection

- **Specification ID:** `akari.setting.16-ocr-translation.translation_font_selection`
- **Function:** Controls translation font selection in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 713. Translation Background

- **Specification ID:** `akari.setting.16-ocr-translation.translation_background`
- **Function:** Controls translation background in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 714. Translation Opacity

- **Specification ID:** `akari.setting.16-ocr-translation.translation_opacity`
- **Function:** Controls translation opacity in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 715. Translation Alignment

- **Specification ID:** `akari.setting.16-ocr-translation.translation_alignment`
- **Function:** Controls translation alignment in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 716. Translation Language Selection

- **Specification ID:** `akari.setting.16-ocr-translation.translation_language_selection`
- **Function:** Controls translation language selection in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Validated text/path/language input
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 717. Original Text Visibility

- **Specification ID:** `akari.setting.16-ocr-translation.original_text_visibility`
- **Function:** Controls original text visibility in the ocr and translation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 718. Translation Toggle

- **Specification ID:** `akari.setting.16-ocr-translation.translation_toggle`
- **Function:** Controls translation toggle in the real OCR/translation pipeline; show provider/language requirements, progress, errors and editable output.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 719. Text Overlay Customization

- **Specification ID:** `akari.setting.16-ocr-translation.text_overlay_customization`
- **Function:** Controls text overlay customization in the ocr and translation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 720. Page Text Selection

- **Specification ID:** `akari.setting.16-ocr-translation.page_text_selection`
- **Function:** Controls page text selection in the ocr and translation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → More → Manga OCR Studio or page-region selection; Novel Reader → select paragraph → Translate; providers in Settings → Reading Intelligence. Also reachable through global Settings Search.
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