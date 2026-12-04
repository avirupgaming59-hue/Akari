# Chapter and Reading Progression

**Catalog range:** 51-100  
**Entries:** 50

## Category access

Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 051. Automatic Next Book

- **Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_next_book`
- **Function:** Controls automatic next book in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 052. Automatic Next Volume

- **Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_next_volume`
- **Function:** Controls automatic next volume in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 053. Automatic Next Series

- **Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_next_series`
- **Function:** Controls automatic next series in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 054. Automatic Chapter Transition

- **Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_chapter_transition`
- **Function:** Controls automatic chapter transition in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 055. Always Show Chapter Transition

- **Specification ID:** `akari.setting.02-chapter-reading-progression.always_show_chapter_transition`
- **Function:** Controls always show chapter transition in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 056. Chapter Transition Delay

- **Specification ID:** `akari.setting.02-chapter-reading-progression.chapter_transition_delay`
- **Function:** Controls chapter transition delay in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 057. Chapter Transition Animation

- **Specification ID:** `akari.setting.02-chapter-reading-progression.chapter_transition_animation`
- **Function:** Controls chapter transition animation in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 058. Chapter Transition Preview

- **Specification ID:** `akari.setting.02-chapter-reading-progression.chapter_transition_preview`
- **Function:** Controls chapter transition preview in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 059. Skip Read Chapters

- **Specification ID:** `akari.setting.02-chapter-reading-progression.skip_read_chapters`
- **Function:** Controls skip read chapters in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 060. Skip Unread Chapters

- **Specification ID:** `akari.setting.02-chapter-reading-progression.skip_unread_chapters`
- **Function:** Controls skip unread chapters in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 061. Skip Filtered Chapters

- **Specification ID:** `akari.setting.02-chapter-reading-progression.skip_filtered_chapters`
- **Function:** Controls skip filtered chapters in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 062. Skip Duplicate Chapters

- **Specification ID:** `akari.setting.02-chapter-reading-progression.skip_duplicate_chapters`
- **Function:** Controls skip duplicate chapters in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 063. Skip Empty Chapters

- **Specification ID:** `akari.setting.02-chapter-reading-progression.skip_empty_chapters`
- **Function:** Controls skip empty chapters in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 064. Skip Missing Pages

- **Specification ID:** `akari.setting.02-chapter-reading-progression.skip_missing_pages`
- **Function:** Controls skip missing pages in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 065. Skip Previously Completed Chapters

- **Specification ID:** `akari.setting.02-chapter-reading-progression.skip_previously_completed_chapters`
- **Function:** Controls skip previously completed chapters in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 066. Automatic Reading Resume

- **Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_reading_resume`
- **Function:** Controls automatic reading resume in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 067. Resume from Last Page

- **Specification ID:** `akari.setting.02-chapter-reading-progression.resume_from_last_page`
- **Function:** Controls resume from last page in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 068. Resume from Last Position

- **Specification ID:** `akari.setting.02-chapter-reading-progression.resume_from_last_position`
- **Function:** Controls resume from last position in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 069. Remember Individual Chapter Position

- **Specification ID:** `akari.setting.02-chapter-reading-progression.remember_individual_chapter_position`
- **Function:** Controls remember individual chapter position in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 070. Remember Individual Series Position

- **Specification ID:** `akari.setting.02-chapter-reading-progression.remember_individual_series_position`
- **Function:** Controls remember individual series position in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 071. Remember Individual Book Position

- **Specification ID:** `akari.setting.02-chapter-reading-progression.remember_individual_book_position`
- **Function:** Controls remember individual book position in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 072. Remember Reading Mode Per Series

- **Specification ID:** `akari.setting.02-chapter-reading-progression.remember_reading_mode_per_series`
- **Function:** Controls remember reading mode per series in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 073. Remember Zoom Level

- **Specification ID:** `akari.setting.02-chapter-reading-progression.remember_zoom_level`
- **Function:** Controls remember zoom level in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 074. Remember Scroll Position

- **Specification ID:** `akari.setting.02-chapter-reading-progression.remember_scroll_position`
- **Function:** Controls remember scroll position in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 075. Remember Page Orientation

- **Specification ID:** `akari.setting.02-chapter-reading-progression.remember_page_orientation`
- **Function:** Controls remember page orientation through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 076. Remember Page Scaling

- **Specification ID:** `akari.setting.02-chapter-reading-progression.remember_page_scaling`
- **Function:** Controls remember page scaling in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 077. Reading Progress Tracking

- **Specification ID:** `akari.setting.02-chapter-reading-progression.reading_progress_tracking`
- **Function:** Records or presents reading progress tracking from actual reading-session events and durable progress data.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 078. Automatic Read Status

- **Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_read_status`
- **Function:** Records or presents automatic read status from actual reading-session events and durable progress data.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 079. Manual Read Status

- **Specification ID:** `akari.setting.02-chapter-reading-progression.manual_read_status`
- **Function:** Records or presents manual read status from actual reading-session events and durable progress data.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 080. Reading Completion Threshold

- **Specification ID:** `akari.setting.02-chapter-reading-progression.reading_completion_threshold`
- **Function:** Controls reading completion threshold in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 081. Reading History

- **Specification ID:** `akari.setting.02-chapter-reading-progression.reading_history`
- **Function:** Records or presents reading history from actual reading-session events and durable progress data.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 082. Reading History Limit

- **Specification ID:** `akari.setting.02-chapter-reading-progression.reading_history_limit`
- **Function:** Records or presents reading history limit from actual reading-session events and durable progress data.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 083. Incognito Reading Mode

- **Specification ID:** `akari.setting.02-chapter-reading-progression.incognito_reading_mode`
- **Function:** Controls incognito reading mode in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 084. Pause Reading History

- **Specification ID:** `akari.setting.02-chapter-reading-progression.pause_reading_history`
- **Function:** Records or presents pause reading history from actual reading-session events and durable progress data.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 085. Reading Progress Synchronization

- **Specification ID:** `akari.setting.02-chapter-reading-progression.reading_progress_synchronization`
- **Function:** Records or presents reading progress synchronization from actual reading-session events and durable progress data.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 086. Cross-Device Reading Resume

- **Specification ID:** `akari.setting.02-chapter-reading-progression.cross_device_reading_resume`
- **Function:** Controls cross-device reading resume in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 087. Reading Position Synchronization

- **Specification ID:** `akari.setting.02-chapter-reading-progression.reading_position_synchronization`
- **Function:** Manages reading position synchronization through validated profile data with scope precedence and backup/restore rules.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 088. Reading Profile Synchronization

- **Specification ID:** `akari.setting.02-chapter-reading-progression.reading_profile_synchronization`
- **Function:** Controls reading profile synchronization in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 089. Reading Progress Backup

- **Specification ID:** `akari.setting.02-chapter-reading-progression.reading_progress_backup`
- **Function:** Records or presents reading progress backup from actual reading-session events and durable progress data.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 090. Reading Progress Restoration

- **Specification ID:** `akari.setting.02-chapter-reading-progression.reading_progress_restoration`
- **Function:** Records or presents reading progress restoration from actual reading-session events and durable progress data.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 091. Automatic Progress Saving

- **Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_progress_saving`
- **Function:** Records or presents automatic progress saving from actual reading-session events and durable progress data.
- **Control:** Boolean only if truly binary
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 092. Progress Save Interval

- **Specification ID:** `akari.setting.02-chapter-reading-progression.progress_save_interval`
- **Function:** Records or presents progress save interval from actual reading-session events and durable progress data.
- **Control:** Action/destination
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 093. Page Number Display

- **Specification ID:** `akari.setting.02-chapter-reading-progression.page_number_display`
- **Function:** Controls page number display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 094. Total Page Count Display

- **Specification ID:** `akari.setting.02-chapter-reading-progression.total_page_count_display`
- **Function:** Controls total page count display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 095. Reading Progress Percentage

- **Specification ID:** `akari.setting.02-chapter-reading-progression.reading_progress_percentage`
- **Function:** Records or presents reading progress percentage from actual reading-session events and durable progress data.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 096. Chapter Progress Indicator

- **Specification ID:** `akari.setting.02-chapter-reading-progression.chapter_progress_indicator`
- **Function:** Records or presents chapter progress indicator from actual reading-session events and durable progress data.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 097. Reading Progress Bar

- **Specification ID:** `akari.setting.02-chapter-reading-progression.reading_progress_bar`
- **Function:** Records or presents reading progress bar from actual reading-session events and durable progress data.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 098. Reading Time Display

- **Specification ID:** `akari.setting.02-chapter-reading-progression.reading_time_display`
- **Function:** Controls reading time display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 099. Estimated Reading Time

- **Specification ID:** `akari.setting.02-chapter-reading-progression.estimated_reading_time`
- **Function:** Records or presents estimated reading time from actual reading-session events and durable progress data.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 100. Reading Speed Statistics

- **Specification ID:** `akari.setting.02-chapter-reading-progression.reading_speed_statistics`
- **Function:** Records or presents reading speed statistics from actual reading-session events and durable progress data.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes. Also reachable through global Settings Search.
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