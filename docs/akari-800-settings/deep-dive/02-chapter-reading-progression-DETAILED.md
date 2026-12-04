# Deep Functional Specification — Chapter and Reading Progression

**Catalog range:** 51-100    
**Detailed entries:** 50

These are implementation contracts, not claims that all settings already exist in code. The agent must inspect current source and map each setting to the real subsystem.

## Shared rules
- A visible Settings entry point is mandatory; hidden swipes are never the only route.
- Use the correct media domain. Manga, Novel, Anime/Video, Downloads/Storage and hardware settings must not be mixed into the wrong reader.
- UI row, detail editor, stored value and runtime behavior must use one canonical ID/backing value.
- Reuse existing features and persistence; do not create duplicate stores.
- Test actual behavior, persistence, reset, accessibility and conflicts.

## Setting-by-setting detailed contracts

## 051. Automatic Next Book

**Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_next_book`

**What it means and what must change:** Controls automatic next book in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 052. Automatic Next Volume

**Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_next_volume`

**What it means and what must change:** Controls automatic next volume in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 053. Automatic Next Series

**Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_next_series`

**What it means and what must change:** Controls automatic next series in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 054. Automatic Chapter Transition

**Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_chapter_transition`

**What it means and what must change:** Controls automatic chapter transition in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 055. Always Show Chapter Transition

**Specification ID:** `akari.setting.02-chapter-reading-progression.always_show_chapter_transition`

**What it means and what must change:** Controls always show chapter transition in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 056. Chapter Transition Delay

**Specification ID:** `akari.setting.02-chapter-reading-progression.chapter_transition_delay`

**What it means and what must change:** Controls chapter transition delay in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 057. Chapter Transition Animation

**Specification ID:** `akari.setting.02-chapter-reading-progression.chapter_transition_animation`

**What it means and what must change:** Controls chapter transition animation in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 058. Chapter Transition Preview

**Specification ID:** `akari.setting.02-chapter-reading-progression.chapter_transition_preview`

**What it means and what must change:** Controls chapter transition preview in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 059. Skip Read Chapters

**Specification ID:** `akari.setting.02-chapter-reading-progression.skip_read_chapters`

**What it means and what must change:** Controls skip read chapters in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 060. Skip Unread Chapters

**Specification ID:** `akari.setting.02-chapter-reading-progression.skip_unread_chapters`

**What it means and what must change:** Controls skip unread chapters in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 061. Skip Filtered Chapters

**Specification ID:** `akari.setting.02-chapter-reading-progression.skip_filtered_chapters`

**What it means and what must change:** Controls skip filtered chapters in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 062. Skip Duplicate Chapters

**Specification ID:** `akari.setting.02-chapter-reading-progression.skip_duplicate_chapters`

**What it means and what must change:** Controls skip duplicate chapters in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 063. Skip Empty Chapters

**Specification ID:** `akari.setting.02-chapter-reading-progression.skip_empty_chapters`

**What it means and what must change:** Controls skip empty chapters in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 064. Skip Missing Pages

**Specification ID:** `akari.setting.02-chapter-reading-progression.skip_missing_pages`

**What it means and what must change:** Controls skip missing pages in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 065. Skip Previously Completed Chapters

**Specification ID:** `akari.setting.02-chapter-reading-progression.skip_previously_completed_chapters`

**What it means and what must change:** Controls skip previously completed chapters in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 066. Automatic Reading Resume

**Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_reading_resume`

**What it means and what must change:** Controls automatic reading resume in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 067. Resume from Last Page

**Specification ID:** `akari.setting.02-chapter-reading-progression.resume_from_last_page`

**What it means and what must change:** Controls resume from last page in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 068. Resume from Last Position

**Specification ID:** `akari.setting.02-chapter-reading-progression.resume_from_last_position`

**What it means and what must change:** Controls resume from last position in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 069. Remember Individual Chapter Position

**Specification ID:** `akari.setting.02-chapter-reading-progression.remember_individual_chapter_position`

**What it means and what must change:** Controls remember individual chapter position in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 070. Remember Individual Series Position

**Specification ID:** `akari.setting.02-chapter-reading-progression.remember_individual_series_position`

**What it means and what must change:** Controls remember individual series position in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 071. Remember Individual Book Position

**Specification ID:** `akari.setting.02-chapter-reading-progression.remember_individual_book_position`

**What it means and what must change:** Controls remember individual book position in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 072. Remember Reading Mode Per Series

**Specification ID:** `akari.setting.02-chapter-reading-progression.remember_reading_mode_per_series`

**What it means and what must change:** Controls remember reading mode per series in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 073. Remember Zoom Level

**Specification ID:** `akari.setting.02-chapter-reading-progression.remember_zoom_level`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 074. Remember Scroll Position

**Specification ID:** `akari.setting.02-chapter-reading-progression.remember_scroll_position`

**What it means and what must change:** Controls remember scroll position in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 075. Remember Page Orientation

**Specification ID:** `akari.setting.02-chapter-reading-progression.remember_page_orientation`

**What it means and what must change:** Controls remember page orientation through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 076. Remember Page Scaling

**Specification ID:** `akari.setting.02-chapter-reading-progression.remember_page_scaling`

**What it means and what must change:** Controls remember page scaling in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 077. Reading Progress Tracking

**Specification ID:** `akari.setting.02-chapter-reading-progression.reading_progress_tracking`

**What it means and what must change:** Records or presents reading progress tracking from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 078. Automatic Read Status

**Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_read_status`

**What it means and what must change:** Records or presents automatic read status from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 079. Manual Read Status

**Specification ID:** `akari.setting.02-chapter-reading-progression.manual_read_status`

**What it means and what must change:** Records or presents manual read status from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 080. Reading Completion Threshold

**Specification ID:** `akari.setting.02-chapter-reading-progression.reading_completion_threshold`

**What it means and what must change:** Controls reading completion threshold in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 081. Reading History

**Specification ID:** `akari.setting.02-chapter-reading-progression.reading_history`

**What it means and what must change:** Records or presents reading history from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 082. Reading History Limit

**Specification ID:** `akari.setting.02-chapter-reading-progression.reading_history_limit`

**What it means and what must change:** Records or presents reading history limit from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 083. Incognito Reading Mode

**Specification ID:** `akari.setting.02-chapter-reading-progression.incognito_reading_mode`

**What it means and what must change:** Controls incognito reading mode in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 084. Pause Reading History

**Specification ID:** `akari.setting.02-chapter-reading-progression.pause_reading_history`

**What it means and what must change:** Records or presents pause reading history from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 085. Reading Progress Synchronization

**Specification ID:** `akari.setting.02-chapter-reading-progression.reading_progress_synchronization`

**What it means and what must change:** Records or presents reading progress synchronization from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 086. Cross-Device Reading Resume

**Specification ID:** `akari.setting.02-chapter-reading-progression.cross_device_reading_resume`

**What it means and what must change:** Controls cross-device reading resume in the chapter and reading progression subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 087. Reading Position Synchronization

**Specification ID:** `akari.setting.02-chapter-reading-progression.reading_position_synchronization`

**What it means and what must change:** Manages reading position synchronization through validated profile data with scope precedence and backup/restore rules.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 088. Reading Profile Synchronization

**Specification ID:** `akari.setting.02-chapter-reading-progression.reading_profile_synchronization`

**What it means and what must change:** Controls reading profile synchronization in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 089. Reading Progress Backup

**Specification ID:** `akari.setting.02-chapter-reading-progression.reading_progress_backup`

**What it means and what must change:** Records or presents reading progress backup from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 090. Reading Progress Restoration

**Specification ID:** `akari.setting.02-chapter-reading-progression.reading_progress_restoration`

**What it means and what must change:** Records or presents reading progress restoration from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 091. Automatic Progress Saving

**Specification ID:** `akari.setting.02-chapter-reading-progression.automatic_progress_saving`

**What it means and what must change:** Records or presents automatic progress saving from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 092. Progress Save Interval

**Specification ID:** `akari.setting.02-chapter-reading-progression.progress_save_interval`

**What it means and what must change:** Records or presents progress save interval from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 093. Page Number Display

**Specification ID:** `akari.setting.02-chapter-reading-progression.page_number_display`

**What it means and what must change:** Controls page number display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 094. Total Page Count Display

**Specification ID:** `akari.setting.02-chapter-reading-progression.total_page_count_display`

**What it means and what must change:** Controls total page count display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 095. Reading Progress Percentage

**Specification ID:** `akari.setting.02-chapter-reading-progression.reading_progress_percentage`

**What it means and what must change:** Records or presents reading progress percentage from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 096. Chapter Progress Indicator

**Specification ID:** `akari.setting.02-chapter-reading-progression.chapter_progress_indicator`

**What it means and what must change:** Records or presents chapter progress indicator from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 097. Reading Progress Bar

**Specification ID:** `akari.setting.02-chapter-reading-progression.reading_progress_bar`

**What it means and what must change:** Records or presents reading progress bar from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Reader Settings → Chapters & Progress, or the reading-progress detail panel. Select a value/action and verify the displayed progress and next/previous chapter behavior.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 098. Reading Time Display

**Specification ID:** `akari.setting.02-chapter-reading-progression.reading_time_display`

**What it means and what must change:** Controls reading time display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 099. Estimated Reading Time

**Specification ID:** `akari.setting.02-chapter-reading-progression.estimated_reading_time`

**What it means and what must change:** Records or presents estimated reading time from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 100. Reading Speed Statistics

**Specification ID:** `akari.setting.02-chapter-reading-progression.reading_speed_statistics`

**What it means and what must change:** Records or presents reading speed statistics from actual reading-session events and durable progress data.

**Where the user finds it:** Manga Reader → Reader Settings drawer → Chapters & Progress; Novel Reader → Progress; AnimePlayerScreen → Playback/Episodes.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the chapter coordinator, chapter list/filtering, progress repository, resume-state persistence and media-specific progression controller. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.
