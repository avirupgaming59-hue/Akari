# Deep Functional Specification — Zoom and Magnification

**Catalog range:** 163-222    
**Detailed entries:** 60

These are implementation contracts, not claims that all settings already exist in code. The agent must inspect current source and map each setting to the real subsystem.

## Shared rules
- A visible Settings entry point is mandatory; hidden swipes are never the only route.
- Use the correct media domain. Manga, Novel, Anime/Video, Downloads/Storage and hardware settings must not be mixed into the wrong reader.
- UI row, detail editor, stored value and runtime behavior must use one canonical ID/backing value.
- Reuse existing features and persistence; do not create duplicate stores.
- Test actual behavior, persistence, reset, accessibility and conflicts.

## Setting-by-setting detailed contracts

## 163. Zoom In

**Specification ID:** `akari.setting.05-zoom-magnification.zoom_in`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 164. Zoom Out

**Specification ID:** `akari.setting.05-zoom-magnification.zoom_out`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 165. Zoom Level Limit

**Specification ID:** `akari.setting.05-zoom-magnification.zoom_level_limit`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 166. Maximum Zoom Level

**Specification ID:** `akari.setting.05-zoom-magnification.maximum_zoom_level`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 167. Minimum Zoom Level

**Specification ID:** `akari.setting.05-zoom-magnification.minimum_zoom_level`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 168. Zoom Step Size

**Specification ID:** `akari.setting.05-zoom-magnification.zoom_step_size`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 169. Zoom Animation Duration

**Specification ID:** `akari.setting.05-zoom-magnification.zoom_animation_duration`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 170. Zoom Start Position

**Specification ID:** `akari.setting.05-zoom-magnification.zoom_start_position`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 171. Automatic Zoom Position

**Specification ID:** `akari.setting.05-zoom-magnification.automatic_zoom_position`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 172. Center Zoom Position

**Specification ID:** `akari.setting.05-zoom-magnification.center_zoom_position`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 173. Left Zoom Position

**Specification ID:** `akari.setting.05-zoom-magnification.left_zoom_position`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 174. Right Zoom Position

**Specification ID:** `akari.setting.05-zoom-magnification.right_zoom_position`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 175. Zoom to Original Size

**Specification ID:** `akari.setting.05-zoom-magnification.zoom_to_original_size`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 176. Zoom to Actual Size

**Specification ID:** `akari.setting.05-zoom-magnification.zoom_to_actual_size`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 177. Zoom to Fit Screen

**Specification ID:** `akari.setting.05-zoom-magnification.zoom_to_fit_screen`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 178. Zoom to Fit Width

**Specification ID:** `akari.setting.05-zoom-magnification.zoom_to_fit_width`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 179. Zoom to Fit Height

**Specification ID:** `akari.setting.05-zoom-magnification.zoom_to_fit_height`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 180. Zoom to Selected Area

**Specification ID:** `akari.setting.05-zoom-magnification.zoom_to_selected_area`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 181. Automatic Wide Image Zoom

**Specification ID:** `akari.setting.05-zoom-magnification.automatic_wide_image_zoom`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 182. Wide Image Panning

**Specification ID:** `akari.setting.05-zoom-magnification.wide_image_panning`

**What it means and what must change:** Controls wide image panning in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 183. Wide Image Navigation

**Specification ID:** `akari.setting.05-zoom-magnification.wide_image_navigation`

**What it means and what must change:** Controls wide image navigation in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 184. Wide Image Splitting

**Specification ID:** `akari.setting.05-zoom-magnification.wide_image_splitting`

**What it means and what must change:** Controls wide image splitting in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 185. Automatic Wide Image Splitting

**Specification ID:** `akari.setting.05-zoom-magnification.automatic_wide_image_splitting`

**What it means and what must change:** Controls automatic wide image splitting in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 186. Manual Wide Image Splitting

**Specification ID:** `akari.setting.05-zoom-magnification.manual_wide_image_splitting`

**What it means and what must change:** Controls manual wide image splitting in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 187. Right-to-Left Wide Image Splitting

**Specification ID:** `akari.setting.05-zoom-magnification.right_to_left_wide_image_splitting`

**What it means and what must change:** Sets page progression to right-to-left. Physical Next/Previous controls, horizontal swipe interpretation, spread order and saved position must all use one direction resolver.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 188. Left-to-Right Wide Image Splitting

**Specification ID:** `akari.setting.05-zoom-magnification.left_to_right_wide_image_splitting`

**What it means and what must change:** Sets page progression to left-to-right. Physical Next/Previous controls, horizontal swipe interpretation, spread order and saved position must all use one direction resolver.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 189. Wide Image Rotation

**Specification ID:** `akari.setting.05-zoom-magnification.wide_image_rotation`

**What it means and what must change:** Controls wide image rotation in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 190. Automatic Wide Image Rotation

**Specification ID:** `akari.setting.05-zoom-magnification.automatic_wide_image_rotation`

**What it means and what must change:** Controls automatic wide image rotation in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 191. Wide Image Orientation Correction

**Specification ID:** `akari.setting.05-zoom-magnification.wide_image_orientation_correction`

**What it means and what must change:** Controls wide image orientation correction in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 192. Wide Image Scaling

**Specification ID:** `akari.setting.05-zoom-magnification.wide_image_scaling`

**What it means and what must change:** Controls wide image scaling in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 193. Wide Image Crop

**Specification ID:** `akari.setting.05-zoom-magnification.wide_image_crop`

**What it means and what must change:** Controls wide image crop in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 194. Wide Image Detection

**Specification ID:** `akari.setting.05-zoom-magnification.wide_image_detection`

**What it means and what must change:** Controls wide image detection in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 195. Wide Image Recognition

**Specification ID:** `akari.setting.05-zoom-magnification.wide_image_recognition`

**What it means and what must change:** Controls wide image recognition in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 196. Panel-by-Panel Reading

**Specification ID:** `akari.setting.05-zoom-magnification.panel_by_panel_reading`

**What it means and what must change:** Controls panel-by-panel reading in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 197. Guided View

**Specification ID:** `akari.setting.05-zoom-magnification.guided_view`

**What it means and what must change:** Controls guided view in the zoom and magnification subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 198. Automatic Panel Detection

**Specification ID:** `akari.setting.05-zoom-magnification.automatic_panel_detection`

**What it means and what must change:** Controls automatic panel detection in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 199. Manual Panel Detection

**Specification ID:** `akari.setting.05-zoom-magnification.manual_panel_detection`

**What it means and what must change:** Controls manual panel detection in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 200. Panel Navigation

**Specification ID:** `akari.setting.05-zoom-magnification.panel_navigation`

**What it means and what must change:** Controls panel navigation in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 201. Panel Navigation Direction

**Specification ID:** `akari.setting.05-zoom-magnification.panel_navigation_direction`

**What it means and what must change:** Controls panel navigation direction in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 202. Panel Zoom

**Specification ID:** `akari.setting.05-zoom-magnification.panel_zoom`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 203. Panel Transition Animation

**Specification ID:** `akari.setting.05-zoom-magnification.panel_transition_animation`

**What it means and what must change:** Controls panel transition animation in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 204. Panel Reading Sequence

**Specification ID:** `akari.setting.05-zoom-magnification.panel_reading_sequence`

**What it means and what must change:** Controls panel reading sequence in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 205. Panel Boundary Detection

**Specification ID:** `akari.setting.05-zoom-magnification.panel_boundary_detection`

**What it means and what must change:** Controls panel boundary detection in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 206. Panel Focus Position

**Specification ID:** `akari.setting.05-zoom-magnification.panel_focus_position`

**What it means and what must change:** Controls panel focus position in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 207. Panel-to-Panel Transition Speed

**Specification ID:** `akari.setting.05-zoom-magnification.panel_to_panel_transition_speed`

**What it means and what must change:** Controls panel-to-panel transition speed in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 208. Full Page Preview Before Panel Zoom

**Specification ID:** `akari.setting.05-zoom-magnification.full_page_preview_before_panel_zoom`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 209. Guided Reading Exit Control

**Specification ID:** `akari.setting.05-zoom-magnification.guided_reading_exit_control`

**What it means and what must change:** Controls guided reading exit control in the zoom and magnification subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 210. Magnifying Glass

**Specification ID:** `akari.setting.05-zoom-magnification.magnifying_glass`

**What it means and what must change:** Controls magnifying glass in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 211. Circular Magnifier

**Specification ID:** `akari.setting.05-zoom-magnification.circular_magnifier`

**What it means and what must change:** Controls circular magnifier in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 212. Rectangular Magnifier

**Specification ID:** `akari.setting.05-zoom-magnification.rectangular_magnifier`

**What it means and what must change:** Controls rectangular magnifier in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 213. Magnifier Size

**Specification ID:** `akari.setting.05-zoom-magnification.magnifier_size`

**What it means and what must change:** Controls magnifier size in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 214. Magnifier Magnification

**Specification ID:** `akari.setting.05-zoom-magnification.magnifier_magnification`

**What it means and what must change:** Controls magnifier magnification in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 215. Magnifier Edge Smoothing

**Specification ID:** `akari.setting.05-zoom-magnification.magnifier_edge_smoothing`

**What it means and what must change:** Controls magnifier edge smoothing in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 216. Magnifier Position

**Specification ID:** `akari.setting.05-zoom-magnification.magnifier_position`

**What it means and what must change:** Controls magnifier position in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the reader's visible More/gear → Reader Settings → Zoom & Magnification. Show a preview; optional Zoom In/Out and percentage badge shortcuts may appear on the reader overlay.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 217. Mouse Hover Magnification

**Specification ID:** `akari.setting.05-zoom-magnification.mouse_hover_magnification`

**What it means and what must change:** Controls mouse hover magnification in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 218. Mouse Wheel Magnification

**Specification ID:** `akari.setting.05-zoom-magnification.mouse_wheel_magnification`

**What it means and what must change:** Maps wheel delta to the selected action (scroll, page turn or zoom) based on active reader mode. Do not run wheel zoom and page-turn simultaneously.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 219. Mouse Wheel Zoom Mode

**Specification ID:** `akari.setting.05-zoom-magnification.mouse_wheel_zoom_mode`

**What it means and what must change:** Maps wheel delta to the selected action (scroll, page turn or zoom) based on active reader mode. Do not run wheel zoom and page-turn simultaneously.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 220. Mouse Wheel Page Navigation

**Specification ID:** `akari.setting.05-zoom-magnification.mouse_wheel_page_navigation`

**What it means and what must change:** Maps wheel delta to the selected action (scroll, page turn or zoom) based on active reader mode. Do not run wheel zoom and page-turn simultaneously.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 221. Mouse Wheel Scroll Speed

**Specification ID:** `akari.setting.05-zoom-magnification.mouse_wheel_scroll_speed`

**What it means and what must change:** Maps wheel delta to the selected action (scroll, page turn or zoom) based on active reader mode. Do not run wheel zoom and page-turn simultaneously.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 222. Mouse Pointer Zoom Position

**Specification ID:** `akari.setting.05-zoom-magnification.mouse_pointer_zoom_position`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaPageViewport / InteractiveMangaPageHost transform state, zoom/pan bounds, panel navigator and optional magnifier overlay. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.
