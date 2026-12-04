# Touch and Gestures

**Catalog range:** 127-162  
**Entries:** 36

## Category access

Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 127. Tap Zone Customization

- **Specification ID:** `akari.setting.04-touch-gestures.tap_zone_customization`
- **Function:** Configures tap zone customization in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 128. Custom Tap Zone Layout

- **Specification ID:** `akari.setting.04-touch-gestures.custom_tap_zone_layout`
- **Function:** Configures custom tap zone layout in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 129. Default Tap Zone Presets

- **Specification ID:** `akari.setting.04-touch-gestures.default_tap_zone_presets`
- **Function:** Configures default tap zone presets in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 130. L-Shaped Tap Zones

- **Specification ID:** `akari.setting.04-touch-gestures.l_shaped_tap_zones`
- **Function:** Configures l-shaped tap zones in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 131. Kindle-Style Tap Zones

- **Specification ID:** `akari.setting.04-touch-gestures.kindle_style_tap_zones`
- **Function:** Configures kindle-style tap zones in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 132. Edge Tap Zones

- **Specification ID:** `akari.setting.04-touch-gestures.edge_tap_zones`
- **Function:** Configures edge tap zones in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 133. Left and Right Tap Zones

- **Specification ID:** `akari.setting.04-touch-gestures.left_and_right_tap_zones`
- **Function:** Configures left and right tap zones in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 134. Disabled Tap Zones

- **Specification ID:** `akari.setting.04-touch-gestures.disabled_tap_zones`
- **Function:** Configures disabled tap zones in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 135. Tap Zone Inversion

- **Specification ID:** `akari.setting.04-touch-gestures.tap_zone_inversion`
- **Function:** Configures tap zone inversion in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 136. Horizontal Tap Zone Inversion

- **Specification ID:** `akari.setting.04-touch-gestures.horizontal_tap_zone_inversion`
- **Function:** Selects horizontal tap zone inversion and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 137. Vertical Tap Zone Inversion

- **Specification ID:** `akari.setting.04-touch-gestures.vertical_tap_zone_inversion`
- **Function:** Selects vertical tap zone inversion and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 138. Custom Tap Zone Actions

- **Specification ID:** `akari.setting.04-touch-gestures.custom_tap_zone_actions`
- **Function:** Configures custom tap zone actions in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 139. Single Tap Actions

- **Specification ID:** `akari.setting.04-touch-gestures.single_tap_actions`
- **Function:** Configures single tap actions in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 140. Double Tap Actions

- **Specification ID:** `akari.setting.04-touch-gestures.double_tap_actions`
- **Function:** Configures double tap actions in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 141. Long Press Actions

- **Specification ID:** `akari.setting.04-touch-gestures.long_press_actions`
- **Function:** Configures long press actions in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 142. Triple Tap Actions

- **Specification ID:** `akari.setting.04-touch-gestures.triple_tap_actions`
- **Function:** Configures triple tap actions in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 143. Tap Zone Overlay

- **Specification ID:** `akari.setting.04-touch-gestures.tap_zone_overlay`
- **Function:** Configures tap zone overlay in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 144. Tap Zone Size

- **Specification ID:** `akari.setting.04-touch-gestures.tap_zone_size`
- **Function:** Configures tap zone size in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 145. Tap Zone Position

- **Specification ID:** `akari.setting.04-touch-gestures.tap_zone_position`
- **Function:** Configures tap zone position in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 146. Tap Zone Sensitivity

- **Specification ID:** `akari.setting.04-touch-gestures.tap_zone_sensitivity`
- **Function:** Configures tap zone sensitivity in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 147. Gesture Sensitivity

- **Specification ID:** `akari.setting.04-touch-gestures.gesture_sensitivity`
- **Function:** Configures gesture sensitivity in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 148. Swipe Sensitivity

- **Specification ID:** `akari.setting.04-touch-gestures.swipe_sensitivity`
- **Function:** Configures swipe sensitivity in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 149. Swipe Navigation

- **Specification ID:** `akari.setting.04-touch-gestures.swipe_navigation`
- **Function:** Configures swipe navigation in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 150. Swipe Direction Customization

- **Specification ID:** `akari.setting.04-touch-gestures.swipe_direction_customization`
- **Function:** Configures swipe direction customization in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 151. Swipe Distance

- **Specification ID:** `akari.setting.04-touch-gestures.swipe_distance`
- **Function:** Configures swipe distance in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 152. Swipe Threshold

- **Specification ID:** `akari.setting.04-touch-gestures.swipe_threshold`
- **Function:** Configures swipe threshold in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 153. Swipe Velocity

- **Specification ID:** `akari.setting.04-touch-gestures.swipe_velocity`
- **Function:** Configures swipe velocity in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 154. Edge Swipe Navigation

- **Specification ID:** `akari.setting.04-touch-gestures.edge_swipe_navigation`
- **Function:** Configures edge swipe navigation in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 155. Horizontal Swipe Navigation

- **Specification ID:** `akari.setting.04-touch-gestures.horizontal_swipe_navigation`
- **Function:** Selects horizontal swipe navigation and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 156. Vertical Swipe Navigation

- **Specification ID:** `akari.setting.04-touch-gestures.vertical_swipe_navigation`
- **Function:** Selects vertical swipe navigation and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 157. Double Tap to Zoom

- **Specification ID:** `akari.setting.04-touch-gestures.double_tap_to_zoom`
- **Function:** Controls double tap to zoom in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 158. Double Tap to Reset Zoom

- **Specification ID:** `akari.setting.04-touch-gestures.double_tap_to_reset_zoom`
- **Function:** Controls double tap to reset zoom in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Action/destination
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 159. Double Tap Animation Speed

- **Specification ID:** `akari.setting.04-touch-gestures.double_tap_animation_speed`
- **Function:** Configures double tap animation speed in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 160. Pinch to Zoom

- **Specification ID:** `akari.setting.04-touch-gestures.pinch_to_zoom`
- **Function:** Controls pinch to zoom in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 161. Pinch Zoom Sensitivity

- **Specification ID:** `akari.setting.04-touch-gestures.pinch_zoom_sensitivity`
- **Function:** Controls pinch zoom sensitivity in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 162. Pinch Zoom Speed

- **Specification ID:** `akari.setting.04-touch-gestures.pinch_zoom_speed`
- **Function:** Controls pinch zoom speed in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Manga Reader → visible More/gear → bottom Reader Settings drawer → Touch & Gestures → 3×3 Tap Zone Editor. Also reachable through global Settings Search.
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