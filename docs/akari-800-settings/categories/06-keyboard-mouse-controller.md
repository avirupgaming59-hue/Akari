# Keyboard, Mouse and Controller

**Catalog range:** 223-246  
**Entries:** 24

## Category access

Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 223. Touchpad Gesture Navigation

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.touchpad_gesture_navigation`
- **Function:** Configures touchpad gesture navigation in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 224. Touchpad Pinch Zoom

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.touchpad_pinch_zoom`
- **Function:** Controls touchpad pinch zoom in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 225. Touchpad Scroll Navigation

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.touchpad_scroll_navigation`
- **Function:** Maps touchpad scroll navigation to supported hardware input; expose only actions available on the device.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 226. Keyboard Navigation

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.keyboard_navigation`
- **Function:** Maps keyboard navigation to supported hardware input; expose only actions available on the device.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 227. Custom Keyboard Shortcuts

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.custom_keyboard_shortcuts`
- **Function:** Maps custom keyboard shortcuts to supported hardware input; expose only actions available on the device.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 228. Keyboard Shortcut Profiles

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.keyboard_shortcut_profiles`
- **Function:** Controls keyboard shortcut profiles in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 229. Arrow Key Navigation

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.arrow_key_navigation`
- **Function:** Controls arrow key navigation in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 230. Spacebar Navigation

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.spacebar_navigation`
- **Function:** Controls spacebar navigation in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 231. Page Up and Page Down Navigation

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.page_up_and_page_down_navigation`
- **Function:** Controls page up and page down navigation in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 232. Home and End Navigation

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.home_and_end_navigation`
- **Function:** Controls home and end navigation in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 233. Enter Key Reader Controls

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.enter_key_reader_controls`
- **Function:** Controls enter key reader controls in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 234. Escape Key Reader Controls

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.escape_key_reader_controls`
- **Function:** Controls escape key reader controls in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 235. Volume Button Navigation

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.volume_button_navigation`
- **Function:** Maps volume button navigation to supported hardware input; expose only actions available on the device.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 236. Invert Volume Button Actions

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.invert_volume_button_actions`
- **Function:** Maps invert volume button actions to supported hardware input; expose only actions available on the device.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 237. Hardware Button Mapping

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.hardware_button_mapping`
- **Function:** Controls hardware button mapping in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 238. Gamepad Navigation

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.gamepad_navigation`
- **Function:** Maps gamepad navigation to supported hardware input; expose only actions available on the device.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 239. Controller Button Mapping

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.controller_button_mapping`
- **Function:** Maps controller button mapping to supported hardware input; expose only actions available on the device.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 240. D-Pad Navigation

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.d_pad_navigation`
- **Function:** Maps d-pad navigation to supported hardware input; expose only actions available on the device.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 241. Stylus Navigation

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.stylus_navigation`
- **Function:** Maps stylus navigation to supported hardware input; expose only actions available on the device.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 242. S-Pen Support

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.s_pen_support`
- **Function:** Controls s-pen support in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 243. S-Pen Gesture Mapping

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.s_pen_gesture_mapping`
- **Function:** Configures s-pen gesture mapping in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 244. Air Actions Support

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.air_actions_support`
- **Function:** Controls air actions support in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 245. Mouse Button Mapping

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.mouse_button_mapping`
- **Function:** Maps mouse button mapping to supported hardware input; expose only actions available on the device.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 246. Right-Click Actions

- **Specification ID:** `akari.setting.06-keyboard-mouse-controller.right_click_actions`
- **Function:** Controls right-click actions in the keyboard, mouse and controller subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Hardware Input; global Settings → Devices → Keyboard & Mouse. Also reachable through global Settings Search.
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