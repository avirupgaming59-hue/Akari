# Deep Functional Specification — Keyboard, Mouse and Controller

**Catalog range:** 223-246    
**Detailed entries:** 24

These are implementation contracts, not claims that all settings already exist in code. The agent must inspect current source and map each setting to the real subsystem.

## Shared rules
- A visible Settings entry point is mandatory; hidden swipes are never the only route.
- Use the correct media domain. Manga, Novel, Anime/Video, Downloads/Storage and hardware settings must not be mixed into the wrong reader.
- UI row, detail editor, stored value and runtime behavior must use one canonical ID/backing value.
- Reuse existing features and persistence; do not create duplicate stores.
- Test actual behavior, persistence, reset, accessibility and conflicts.

## Setting-by-setting detailed contracts

## 223. Touchpad Gesture Navigation

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.touchpad_gesture_navigation`

**What it means and what must change:** Configures touchpad gesture navigation in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 224. Touchpad Pinch Zoom

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.touchpad_pinch_zoom`

**What it means and what must change:** Changes viewport zoom behavior or the selected zoom command. Apply scale/focal point to the displayed page, clamp min/max values and preserve reading position.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open More/gear → Reader Settings → Touch & Gestures. Use two fingers on the page preview to test zoom; while zoomed, one-finger drag pans. Keep page-turn gestures inactive during multi-touch zoom.

**UI control and feedback:** Slider/bounded number. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 225. Touchpad Scroll Navigation

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.touchpad_scroll_navigation`

**What it means and what must change:** Maps touchpad scroll navigation to supported hardware input; expose only actions available on the device.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 226. Keyboard Navigation

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.keyboard_navigation`

**What it means and what must change:** Maps a physical key event to one reader command only while the reader has focus. Preserve normal text entry in search fields and show shortcut collisions.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 227. Custom Keyboard Shortcuts

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.custom_keyboard_shortcuts`

**What it means and what must change:** Maps a physical key event to one reader command only while the reader has focus. Preserve normal text entry in search fields and show shortcut collisions.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 228. Keyboard Shortcut Profiles

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.keyboard_shortcut_profiles`

**What it means and what must change:** Maps a physical key event to one reader command only while the reader has focus. Preserve normal text entry in search fields and show shortcut collisions.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 229. Arrow Key Navigation

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.arrow_key_navigation`

**What it means and what must change:** Maps a physical key event to one reader command only while the reader has focus. Preserve normal text entry in search fields and show shortcut collisions.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 230. Spacebar Navigation

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.spacebar_navigation`

**What it means and what must change:** Maps a physical key event to one reader command only while the reader has focus. Preserve normal text entry in search fields and show shortcut collisions.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 231. Page Up and Page Down Navigation

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.page_up_and_page_down_navigation`

**What it means and what must change:** Maps a physical key event to one reader command only while the reader has focus. Preserve normal text entry in search fields and show shortcut collisions.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 232. Home and End Navigation

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.home_and_end_navigation`

**What it means and what must change:** Maps a physical key event to one reader command only while the reader has focus. Preserve normal text entry in search fields and show shortcut collisions.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open the visible Navigation/Page Navigator button. Choose page/chapter/volume, use the slider or thumbnail grid, and return to the prior reading position if the panel is dismissed without selecting a destination.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 233. Enter Key Reader Controls

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.enter_key_reader_controls`

**What it means and what must change:** Controls enter key reader controls in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 234. Escape Key Reader Controls

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.escape_key_reader_controls`

**What it means and what must change:** Controls escape key reader controls in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 235. Volume Button Navigation

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.volume_button_navigation`

**What it means and what must change:** Maps volume button navigation to supported hardware input; expose only actions available on the device.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 236. Invert Volume Button Actions

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.invert_volume_button_actions`

**What it means and what must change:** Maps invert volume button actions to supported hardware input; expose only actions available on the device.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 237. Hardware Button Mapping

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.hardware_button_mapping`

**What it means and what must change:** Controls hardware button mapping in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 238. Gamepad Navigation

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.gamepad_navigation`

**What it means and what must change:** Maps gamepad navigation to supported hardware input; expose only actions available on the device.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 239. Controller Button Mapping

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.controller_button_mapping`

**What it means and what must change:** Maps controller button mapping to supported hardware input; expose only actions available on the device.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 240. D-Pad Navigation

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.d_pad_navigation`

**What it means and what must change:** Maps d-pad navigation to supported hardware input; expose only actions available on the device.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 241. Stylus Navigation

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.stylus_navigation`

**What it means and what must change:** Maps stylus navigation to supported hardware input; expose only actions available on the device.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 242. S-Pen Support

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.s_pen_support`

**What it means and what must change:** Controls s-pen support in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 243. S-Pen Gesture Mapping

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.s_pen_gesture_mapping`

**What it means and what must change:** Configures s-pen gesture mapping in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 244. Air Actions Support

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.air_actions_support`

**What it means and what must change:** Controls air actions support in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Boolean only if truly binary. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 245. Mouse Button Mapping

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.mouse_button_mapping`

**What it means and what must change:** Maps mouse button mapping to supported hardware input; expose only actions available on the device.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Open Settings → Devices → Keyboard & Mouse or reader More/gear → Hardware Input. Select a command, press a physical key/button to bind it, show conflicts before saving, and test only while the reader has focus.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.

## 246. Right-Click Actions

**Specification ID:** `akari.setting.06-keyboard-mouse-controller.right_click_actions`

**What it means and what must change:** Controls right-click actions in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where the user finds it:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.. Also index it in the app-wide Settings Search. Search result must open this exact editor, not merely the category landing page.

**How the user opens/uses it:** Tap the visible setting row to open its compact detail editor. Change the selected option/value, review the effective state and use Reset for the current scope.

**UI control and feedback:** Enum/multi-choice selector; refine against semantics. Display the effective current value, allowed options/range and units. Use a live preview for visual settings; use a clear action button and success/error feedback for commands. Never convert an enum or action into a meaningless Boolean.

**Runtime integration:** Connect it to the reader hardware-input dispatcher, key-event mapper, mouse wheel/button mapping, controller/stylus adapters and focus lifecycle. The UI state is not the feature: the owning controller/pipeline must consume the persisted value and change actual reader output or behavior. If the catalog row aliases an existing capability, retain the row but point it to the same canonical backing property and document the alias rather than creating competing state.

**Persistence and precedence:** Inspect the existing code and persist at the narrowest meaningful scope. Reading/layout/zoom/gesture may support Global, Device and This Manga overrides; hardware mappings are device-local; one-time commands are session-only. Preserve the existing This Manga → Device → Global precedence where applicable. Do not invent a default; retain Akari's current default unless a migration is explicitly justified.

**Search terms:** Index exact English name, specification ID, category, description, functional synonyms and Bengali/English equivalents. Examples when relevant: “পেজ”, “ডান থেকে বামে”, “সোয়াইপ”, “জুম”, “কিবোর্ড”. A result opens the exact editor and retains a back path to the previous screen.

**Dependencies and conflicts:** Coordinate with adjacent settings. Never let page-turn gestures intercept Webtoon scrolling, zoom panning, Android Back edge gestures or multi-touch. Detect conflicts and explain precedence before saving.

**Acceptance test:** (1) Open through the visible route. (2) Change value/action and confirm the real reader behavior changes. (3) Reopen the reader or recreate the process and confirm scoped persistence. (4) Reset only this scope and confirm inheritance resumes. (5) Test invalid values and conflicts with neighboring settings. Record actual evidence; UI presence alone is not a pass.
