# Deep Functional Specification — Touch and Gestures

**Catalog range:** 127-162    
**Detailed entries:** 36

These are implementation contracts, not claims that all settings already exist in code. The agent must inspect current source and map each setting to the real subsystem.

## Shared rules
- A visible Settings entry point is mandatory; hidden swipes are never the only route.
- Use the correct media domain. Manga, Novel, Anime/Video, Downloads/Storage and hardware settings must not be mixed into the wrong reader.
- UI row, detail editor, stored value and runtime behavior must use one canonical ID/backing value.
- Reuse existing features and persistence; do not create duplicate stores.
- Test actual behavior, persistence, reset, accessibility and conflicts.

## Setting-by-setting detailed contracts

## 127. Tap Zone Customization

**Specification ID:** `akari.setting.04-touch-gestures.tap_zone_customization`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 128. Custom Tap Zone Layout

**Specification ID:** `akari.setting.04-touch-gestures.custom_tap_zone_layout`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 129. Default Tap Zone Presets

**Specification ID:** `akari.setting.04-touch-gestures.default_tap_zone_presets`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 130. L-Shaped Tap Zones

**Specification ID:** `akari.setting.04-touch-gestures.l_shaped_tap_zones`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 131. Kindle-Style Tap Zones

**Specification ID:** `akari.setting.04-touch-gestures.kindle_style_tap_zones`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 132. Edge Tap Zones

**Specification ID:** `akari.setting.04-touch-gestures.edge_tap_zones`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 133. Left and Right Tap Zones

**Specification ID:** `akari.setting.04-touch-gestures.left_and_right_tap_zones`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 134. Disabled Tap Zones

**Specification ID:** `akari.setting.04-touch-gestures.disabled_tap_zones`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 135. Tap Zone Inversion

**Specification ID:** `akari.setting.04-touch-gestures.tap_zone_inversion`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 136. Horizontal Tap Zone Inversion

**Specification ID:** `akari.setting.04-touch-gestures.horizontal_tap_zone_inversion`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 137. Vertical Tap Zone Inversion

**Specification ID:** `akari.setting.04-touch-gestures.vertical_tap_zone_inversion`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 138. Custom Tap Zone Actions

**Specification ID:** `akari.setting.04-touch-gestures.custom_tap_zone_actions`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 139. Single Tap Actions

**Specification ID:** `akari.setting.04-touch-gestures.single_tap_actions`

**What it means and what must change:** Configures single tap actions in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 140. Double Tap Actions

**Specification ID:** `akari.setting.04-touch-gestures.double_tap_actions`

**What it means and what must change:** Maps a double tap to the configured zoom/reset or reader action. Use a deterministic timeout and cancel the single-tap action when a valid double tap is recognized.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. In the preview, perform two taps within the configured time/distance threshold; show the mapped action and allow a safe test.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 141. Long Press Actions

**Specification ID:** `akari.setting.04-touch-gestures.long_press_actions`

**What it means and what must change:** Configures long press actions in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 142. Triple Tap Actions

**Specification ID:** `akari.setting.04-touch-gestures.triple_tap_actions`

**What it means and what must change:** Configures triple tap actions in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 143. Tap Zone Overlay

**Specification ID:** `akari.setting.04-touch-gestures.tap_zone_overlay`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 144. Tap Zone Size

**Specification ID:** `akari.setting.04-touch-gestures.tap_zone_size`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 145. Tap Zone Position

**Specification ID:** `akari.setting.04-touch-gestures.tap_zone_position`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 146. Tap Zone Sensitivity

**Specification ID:** `akari.setting.04-touch-gestures.tap_zone_sensitivity`

**What it means and what must change:** Defines a hit-test region and action mapping for the 3×3 reader surface. Resolve touch coordinates to a cell and run its mapped command; ignore tap actions while scroll or zoom gestures are active.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible More/gear button → Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Tap a grid cell, choose its action, then preview by tapping that cell in the preview area. Save the layout; do not require a hidden gesture.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 147. Gesture Sensitivity

**Specification ID:** `akari.setting.04-touch-gestures.gesture_sensitivity`

**What it means and what must change:** Configures gesture sensitivity in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 148. Swipe Sensitivity

**Specification ID:** `akari.setting.04-touch-gestures.swipe_sensitivity`

**What it means and what must change:** Tunes the minimum movement/distance/velocity needed to classify a swipe. Distinguish vertical Webtoon scroll from paged turns and ignore accidental small movements.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. Show a preview of swipe direction and threshold. Actual page swipes follow RTL/LTR or Webtoon direction and must never open Settings by accident.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 149. Swipe Navigation

**Specification ID:** `akari.setting.04-touch-gestures.swipe_navigation`

**What it means and what must change:** Configures swipe navigation in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. Show a preview of swipe direction and threshold. Actual page swipes follow RTL/LTR or Webtoon direction and must never open Settings by accident.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 150. Swipe Direction Customization

**Specification ID:** `akari.setting.04-touch-gestures.swipe_direction_customization`

**What it means and what must change:** Configures swipe direction customization in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. Show a preview of swipe direction and threshold. Actual page swipes follow RTL/LTR or Webtoon direction and must never open Settings by accident.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 151. Swipe Distance

**Specification ID:** `akari.setting.04-touch-gestures.swipe_distance`

**What it means and what must change:** Tunes the minimum movement/distance/velocity needed to classify a swipe. Distinguish vertical Webtoon scroll from paged turns and ignore accidental small movements.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. Show a preview of swipe direction and threshold. Actual page swipes follow RTL/LTR or Webtoon direction and must never open Settings by accident.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 152. Swipe Threshold

**Specification ID:** `akari.setting.04-touch-gestures.swipe_threshold`

**What it means and what must change:** Tunes the minimum movement/distance/velocity needed to classify a swipe. Distinguish vertical Webtoon scroll from paged turns and ignore accidental small movements.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. Show a preview of swipe direction and threshold. Actual page swipes follow RTL/LTR or Webtoon direction and must never open Settings by accident.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 153. Swipe Velocity

**Specification ID:** `akari.setting.04-touch-gestures.swipe_velocity`

**What it means and what must change:** Tunes the minimum movement/distance/velocity needed to classify a swipe. Distinguish vertical Webtoon scroll from paged turns and ignore accidental small movements.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. Show a preview of swipe direction and threshold. Actual page swipes follow RTL/LTR or Webtoon direction and must never open Settings by accident.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 154. Edge Swipe Navigation

**Specification ID:** `akari.setting.04-touch-gestures.edge_swipe_navigation`

**What it means and what must change:** Configures edge swipe navigation in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. Show a preview of swipe direction and threshold. Actual page swipes follow RTL/LTR or Webtoon direction and must never open Settings by accident.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 155. Horizontal Swipe Navigation

**Specification ID:** `akari.setting.04-touch-gestures.horizontal_swipe_navigation`

**What it means and what must change:** Selects horizontal swipe navigation and changes actual paging/scroll layout, snapping and progress calculation.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. Show a preview of swipe direction and threshold. Actual page swipes follow RTL/LTR or Webtoon direction and must never open Settings by accident.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 156. Vertical Swipe Navigation

**Specification ID:** `akari.setting.04-touch-gestures.vertical_swipe_navigation`

**What it means and what must change:** Selects vertical swipe navigation and changes actual paging/scroll layout, snapping and progress calculation.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. Show a preview of swipe direction and threshold. Actual page swipes follow RTL/LTR or Webtoon direction and must never open Settings by accident.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 157. Double Tap to Zoom

**Specification ID:** `akari.setting.04-touch-gestures.double_tap_to_zoom`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. In the preview, perform two taps within the configured time/distance threshold; show the mapped action and allow a safe test.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 158. Double Tap to Reset Zoom

**Specification ID:** `akari.setting.04-touch-gestures.double_tap_to_reset_zoom`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. In the preview, perform two taps within the configured time/distance threshold; show the mapped action and allow a safe test.

**UI control and feedback:** Action/destination. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 159. Double Tap Animation Speed

**Specification ID:** `akari.setting.04-touch-gestures.double_tap_animation_speed`

**What it means and what must change:** Maps a double tap to the configured zoom/reset or reader action. Use a deterministic timeout and cancel the single-tap action when a valid double tap is recognized.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. In the preview, perform two taps within the configured time/distance threshold; show the mapped action and allow a safe test.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 160. Pinch to Zoom

**Specification ID:** `akari.setting.04-touch-gestures.pinch_to_zoom`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. Use two fingers on the page preview to test zoom; while zoomed, one-finger drag pans. Keep page-turn gestures inactive during multi-touch zoom.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 161. Pinch Zoom Sensitivity

**Specification ID:** `akari.setting.04-touch-gestures.pinch_zoom_sensitivity`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. Use two fingers on the page preview to test zoom; while zoomed, one-finger drag pans. Keep page-turn gestures inactive during multi-touch zoom.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 162. Pinch Zoom Speed

**Specification ID:** `akari.setting.04-touch-gestures.pinch_zoom_speed`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. Use two fingers on the page preview to test zoom; while zoomed, one-finger drag pans. Keep page-turn gestures inactive during multi-touch zoom.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to MangaGestureAndLayoutEngine, MangaTapZoneEngine, the input dispatcher and the ReaderSettingsDrawer tap-zone editor. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.
