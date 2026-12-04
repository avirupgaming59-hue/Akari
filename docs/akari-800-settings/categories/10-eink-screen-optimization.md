# E-Ink and Screen Optimization

**Catalog range:** 381-425  
**Entries:** 45

## Category access

Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 381. E-Ink Display Mode

- **Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_display_mode`
- **Function:** Controls e-ink display mode through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 382. E-Ink Refresh Flash

- **Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_refresh_flash`
- **Function:** Controls e-ink refresh flash through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Action/destination
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 383. E-Ink Refresh Frequency

- **Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_refresh_frequency`
- **Function:** Controls e-ink refresh frequency through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Action/destination
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 384. E-Ink Full Refresh

- **Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_full_refresh`
- **Function:** Controls e-ink full refresh through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Action/destination
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 385. E-Ink Partial Refresh

- **Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_partial_refresh`
- **Function:** Controls e-ink partial refresh through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Action/destination
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 386. E-Ink Ghosting Reduction

- **Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_ghosting_reduction`
- **Function:** Controls e-ink ghosting reduction through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 387. E-Ink Grayscale Optimization

- **Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_grayscale_optimization`
- **Function:** Controls e-ink grayscale optimization through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 388. E-Ink Contrast Optimization

- **Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_contrast_optimization`
- **Function:** Controls e-ink contrast optimization through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Slider/bounded number
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 389. E-Ink Animation Reduction

- **Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_animation_reduction`
- **Function:** Controls e-ink animation reduction through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 390. E-Ink Page Transition Optimization

- **Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_page_transition_optimization`
- **Function:** Controls e-ink page transition optimization through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 391. E-Ink Battery Optimization

- **Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_battery_optimization`
- **Function:** Controls e-ink battery optimization through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Slider/bounded number
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 392. LCD Display Optimization

- **Specification ID:** `akari.setting.10-eink-screen-optimization.lcd_display_optimization`
- **Function:** Controls lcd display optimization through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 393. OLED Display Optimization

- **Specification ID:** `akari.setting.10-eink-screen-optimization.oled_display_optimization`
- **Function:** Controls oled display optimization through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 394. AMOLED Black Mode

- **Specification ID:** `akari.setting.10-eink-screen-optimization.amoled_black_mode`
- **Function:** Controls amoled black mode through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 395. Display Refresh Rate Control

- **Specification ID:** `akari.setting.10-eink-screen-optimization.display_refresh_rate_control`
- **Function:** Controls display refresh rate control through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Action/destination
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 396. Screen Rotation Control

- **Specification ID:** `akari.setting.10-eink-screen-optimization.screen_rotation_control`
- **Function:** Controls screen rotation control through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 397. Automatic Screen Rotation

- **Specification ID:** `akari.setting.10-eink-screen-optimization.automatic_screen_rotation`
- **Function:** Controls automatic screen rotation through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 398. Portrait Orientation Lock

- **Specification ID:** `akari.setting.10-eink-screen-optimization.portrait_orientation_lock`
- **Function:** Controls portrait orientation lock through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 399. Landscape Orientation Lock

- **Specification ID:** `akari.setting.10-eink-screen-optimization.landscape_orientation_lock`
- **Function:** Controls landscape orientation lock through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 400. Reverse Portrait Orientation

- **Specification ID:** `akari.setting.10-eink-screen-optimization.reverse_portrait_orientation`
- **Function:** Controls reverse portrait orientation through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 401. Reverse Landscape Orientation

- **Specification ID:** `akari.setting.10-eink-screen-optimization.reverse_landscape_orientation`
- **Function:** Controls reverse landscape orientation through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 402. Sensor-Based Rotation

- **Specification ID:** `akari.setting.10-eink-screen-optimization.sensor_based_rotation`
- **Function:** Controls sensor-based rotation in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 403. Orientation-Based Page Layout

- **Specification ID:** `akari.setting.10-eink-screen-optimization.orientation_based_page_layout`
- **Function:** Controls orientation-based page layout through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 404. Orientation-Based Page Scaling

- **Specification ID:** `akari.setting.10-eink-screen-optimization.orientation_based_page_scaling`
- **Function:** Controls orientation-based page scaling through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 405. Orientation-Based Zoom

- **Specification ID:** `akari.setting.10-eink-screen-optimization.orientation_based_zoom`
- **Function:** Controls orientation-based zoom in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 406. Orientation-Based Reading Profile

- **Specification ID:** `akari.setting.10-eink-screen-optimization.orientation_based_reading_profile`
- **Function:** Controls orientation-based reading profile through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 407. Edge-to-Edge Reading

- **Specification ID:** `akari.setting.10-eink-screen-optimization.edge_to_edge_reading`
- **Function:** Configures edge-to-edge reading in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 408. Camera Cutout Reading

- **Specification ID:** `akari.setting.10-eink-screen-optimization.camera_cutout_reading`
- **Function:** Controls camera cutout reading through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 409. Notch Area Display

- **Specification ID:** `akari.setting.10-eink-screen-optimization.notch_area_display`
- **Function:** Controls notch area display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 410. Safe Area Management

- **Specification ID:** `akari.setting.10-eink-screen-optimization.safe_area_management`
- **Function:** Controls safe area management in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 411. Keep Screen Awake

- **Specification ID:** `akari.setting.10-eink-screen-optimization.keep_screen_awake`
- **Function:** Controls keep screen awake through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 412. Automatic Screen Sleep

- **Specification ID:** `akari.setting.10-eink-screen-optimization.automatic_screen_sleep`
- **Function:** Controls automatic screen sleep through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 413. Screen Timeout Control

- **Specification ID:** `akari.setting.10-eink-screen-optimization.screen_timeout_control`
- **Function:** Controls screen timeout control through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Slider/bounded number
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 414. Screen Wake Lock

- **Specification ID:** `akari.setting.10-eink-screen-optimization.screen_wake_lock`
- **Function:** Controls screen wake lock through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 415. Prevent Accidental Screen Touches

- **Specification ID:** `akari.setting.10-eink-screen-optimization.prevent_accidental_screen_touches`
- **Function:** Controls prevent accidental screen touches through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 416. Prevent Accidental Page Turns

- **Specification ID:** `akari.setting.10-eink-screen-optimization.prevent_accidental_page_turns`
- **Function:** Controls prevent accidental page turns in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 417. Disable Zoom-Out

- **Specification ID:** `akari.setting.10-eink-screen-optimization.disable_zoom_out`
- **Function:** Controls disable zoom-out in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 418. Disable Page Animations

- **Specification ID:** `akari.setting.10-eink-screen-optimization.disable_page_animations`
- **Function:** Controls disable page animations in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 419. Disable Scroll Animations

- **Specification ID:** `akari.setting.10-eink-screen-optimization.disable_scroll_animations`
- **Function:** Controls disable scroll animations in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 420. Disable Reader Gestures

- **Specification ID:** `akari.setting.10-eink-screen-optimization.disable_reader_gestures`
- **Function:** Configures disable reader gestures in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 421. Disable Touch Navigation

- **Specification ID:** `akari.setting.10-eink-screen-optimization.disable_touch_navigation`
- **Function:** Controls disable touch navigation in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 422. Disable Swipe Navigation

- **Specification ID:** `akari.setting.10-eink-screen-optimization.disable_swipe_navigation`
- **Function:** Configures disable swipe navigation in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 423. Disable Double Tap

- **Specification ID:** `akari.setting.10-eink-screen-optimization.disable_double_tap`
- **Function:** Configures disable double tap in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 424. Disable Pinch Zoom

- **Specification ID:** `akari.setting.10-eink-screen-optimization.disable_pinch_zoom`
- **Function:** Controls disable pinch zoom in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 425. Disable Page Transitions

- **Specification ID:** `akari.setting.10-eink-screen-optimization.disable_page_transitions`
- **Function:** Controls disable page transitions in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware. Also reachable through global Settings Search.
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