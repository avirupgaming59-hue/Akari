# Page Transitions and Preloading

**Catalog range:** 426-445  
**Entries:** 20

## Category access

Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 426. Page Transition Animation

- **Specification ID:** `akari.setting.11-transitions-preloading.page_transition_animation`
- **Function:** Controls page transition animation in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 427. Horizontal Page Transition

- **Specification ID:** `akari.setting.11-transitions-preloading.horizontal_page_transition`
- **Function:** Selects horizontal page transition and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 428. Vertical Page Transition

- **Specification ID:** `akari.setting.11-transitions-preloading.vertical_page_transition`
- **Function:** Selects vertical page transition and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 429. Translate Page Transition

- **Specification ID:** `akari.setting.11-transitions-preloading.translate_page_transition`
- **Function:** Controls translate page transition in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 430. Page Overlap Transition

- **Specification ID:** `akari.setting.11-transitions-preloading.page_overlap_transition`
- **Function:** Controls page overlap transition in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 431. In-Place Page Transition

- **Specification ID:** `akari.setting.11-transitions-preloading.in_place_page_transition`
- **Function:** Controls in-place page transition in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 432. Scale Page Transition

- **Specification ID:** `akari.setting.11-transitions-preloading.scale_page_transition`
- **Function:** Controls scale page transition in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 433. Slide Page Transition

- **Specification ID:** `akari.setting.11-transitions-preloading.slide_page_transition`
- **Function:** Controls slide page transition in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 434. Fade Page Transition

- **Specification ID:** `akari.setting.11-transitions-preloading.fade_page_transition`
- **Function:** Controls fade page transition in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 435. Page Transition Duration

- **Specification ID:** `akari.setting.11-transitions-preloading.page_transition_duration`
- **Function:** Controls page transition duration in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 436. Page Transition Speed

- **Specification ID:** `akari.setting.11-transitions-preloading.page_transition_speed`
- **Function:** Controls page transition speed in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 437. Page Transition Direction

- **Specification ID:** `akari.setting.11-transitions-preloading.page_transition_direction`
- **Function:** Controls page transition direction in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 438. Orientation-Specific Transitions

- **Specification ID:** `akari.setting.11-transitions-preloading.orientation_specific_transitions`
- **Function:** Controls orientation-specific transitions through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 439. Automatic Page Preloading

- **Specification ID:** `akari.setting.11-transitions-preloading.automatic_page_preloading`
- **Function:** Controls automatic page preloading in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 440. Next Page Preloading

- **Specification ID:** `akari.setting.11-transitions-preloading.next_page_preloading`
- **Function:** Controls next page preloading in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Action/destination
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 441. Previous Page Preloading

- **Specification ID:** `akari.setting.11-transitions-preloading.previous_page_preloading`
- **Function:** Controls previous page preloading in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Action/destination
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 442. Next Chapter Preloading

- **Specification ID:** `akari.setting.11-transitions-preloading.next_chapter_preloading`
- **Function:** Controls next chapter preloading in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Action/destination
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 443. Chapter Preloading

- **Specification ID:** `akari.setting.11-transitions-preloading.chapter_preloading`
- **Function:** Controls chapter preloading in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 444. Preload Page Count

- **Specification ID:** `akari.setting.11-transitions-preloading.preload_page_count`
- **Function:** Controls preload page count in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 445. Preload Memory Limit

- **Specification ID:** `akari.setting.11-transitions-preloading.preload_memory_limit`
- **Function:** Controls preload memory limit in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget. Also reachable through global Settings Search.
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