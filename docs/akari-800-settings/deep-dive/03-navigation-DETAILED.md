# Deep Functional Specification — Navigation

**Catalog range:** 101-126    
**Detailed entries:** 26

These are implementation contracts, not claims that all settings already exist in code. The agent must inspect current source and map each setting to the real subsystem.

## Shared rules
- A visible Settings entry point is mandatory; hidden swipes are never the only route.
- Use the correct media domain. Manga, Novel, Anime/Video, Downloads/Storage and hardware settings must not be mixed into the wrong reader.
- UI row, detail editor, stored value and runtime behavior must use one canonical ID/backing value.
- Reuse existing features and persistence; do not create duplicate stores.
- Test actual behavior, persistence, reset, accessibility and conflicts.

## Setting-by-setting detailed contracts

## 101. Pages Read Statistics

**Specification ID:** `akari.setting.03-navigation.pages_read_statistics`

**What it means and what must change:** Records or presents pages read statistics from actual reading-session events and durable progress data.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 102. Session Reading Statistics

**Specification ID:** `akari.setting.03-navigation.session_reading_statistics`

**What it means and what must change:** Records or presents session reading statistics from actual reading-session events and durable progress data.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 103. Page Jump

**Specification ID:** `akari.setting.03-navigation.page_jump`

**What it means and what must change:** Controls page jump in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 104. Chapter Jump

**Specification ID:** `akari.setting.03-navigation.chapter_jump`

**What it means and what must change:** Controls chapter jump in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 105. Volume Jump

**Specification ID:** `akari.setting.03-navigation.volume_jump`

**What it means and what must change:** Controls volume jump in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 106. First Page Navigation

**Specification ID:** `akari.setting.03-navigation.first_page_navigation`

**What it means and what must change:** Controls first page navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 107. Last Page Navigation

**Specification ID:** `akari.setting.03-navigation.last_page_navigation`

**What it means and what must change:** Controls last page navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 108. Previous Page Navigation

**Specification ID:** `akari.setting.03-navigation.previous_page_navigation`

**What it means and what must change:** Controls previous page navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 109. Next Page Navigation

**Specification ID:** `akari.setting.03-navigation.next_page_navigation`

**What it means and what must change:** Controls next page navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 110. Previous Chapter Navigation

**Specification ID:** `akari.setting.03-navigation.previous_chapter_navigation`

**What it means and what must change:** Controls previous chapter navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 111. Next Chapter Navigation

**Specification ID:** `akari.setting.03-navigation.next_chapter_navigation`

**What it means and what must change:** Controls next chapter navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 112. Previous Volume Navigation

**Specification ID:** `akari.setting.03-navigation.previous_volume_navigation`

**What it means and what must change:** Controls previous volume navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 113. Next Volume Navigation

**Specification ID:** `akari.setting.03-navigation.next_volume_navigation`

**What it means and what must change:** Controls next volume navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 114. Page Number Input

**Specification ID:** `akari.setting.03-navigation.page_number_input`

**What it means and what must change:** Controls page number input in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 115. Page Slider Navigation

**Specification ID:** `akari.setting.03-navigation.page_slider_navigation`

**What it means and what must change:** Controls page slider navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 116. Thumbnail Navigation

**Specification ID:** `akari.setting.03-navigation.thumbnail_navigation`

**What it means and what must change:** Controls thumbnail navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 117. Page Overview Navigator

**Specification ID:** `akari.setting.03-navigation.page_overview_navigator`

**What it means and what must change:** Controls page overview navigator in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 118. Page Preview Strip

**Specification ID:** `akari.setting.03-navigation.page_preview_strip`

**What it means and what must change:** Controls page preview strip in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 119. Page Grid Navigator

**Specification ID:** `akari.setting.03-navigation.page_grid_navigator`

**What it means and what must change:** Controls page grid navigator in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 120. Page Bookmark Navigation

**Specification ID:** `akari.setting.03-navigation.page_bookmark_navigation`

**What it means and what must change:** Records or presents page bookmark navigation from actual reading-session events and durable progress data.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 121. Previous Bookmark Navigation

**Specification ID:** `akari.setting.03-navigation.previous_bookmark_navigation`

**What it means and what must change:** Records or presents previous bookmark navigation from actual reading-session events and durable progress data.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 122. Next Bookmark Navigation

**Specification ID:** `akari.setting.03-navigation.next_bookmark_navigation`

**What it means and what must change:** Records or presents next bookmark navigation from actual reading-session events and durable progress data.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 123. Quick Page Navigation

**Specification ID:** `akari.setting.03-navigation.quick_page_navigation`

**What it means and what must change:** Controls quick page navigation in the navigation subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 124. Navigation History

**Specification ID:** `akari.setting.03-navigation.navigation_history`

**What it means and what must change:** Records or presents navigation history from actual reading-session events and durable progress data.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 125. Backward Navigation History

**Specification ID:** `akari.setting.03-navigation.backward_navigation_history`

**What it means and what must change:** Records or presents backward navigation history from actual reading-session events and durable progress data.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 126. Forward Navigation History

**Specification ID:** `akari.setting.03-navigation.forward_navigation_history`

**What it means and what must change:** Records or presents forward navigation history from actual reading-session events and durable progress data.

**Where the user finds it:** Reader → visible Navigation button → Page Navigator; global Settings → Readers → Navigation.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the Page Navigator, page/chapter index, thumbnail provider, bookmark/history repository and current progress state. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.
