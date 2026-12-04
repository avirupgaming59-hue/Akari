# Zoom and Magnification

**Catalog range:** 163-222  
**Entries:** 60

## Category access

Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 163. Zoom In

- **Specification ID:** `akari.setting.05-zoom-magnification.zoom_in`
- **Function:** Controls zoom in in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 164. Zoom Out

- **Specification ID:** `akari.setting.05-zoom-magnification.zoom_out`
- **Function:** Controls zoom out in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 165. Zoom Level Limit

- **Specification ID:** `akari.setting.05-zoom-magnification.zoom_level_limit`
- **Function:** Controls zoom level limit in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 166. Maximum Zoom Level

- **Specification ID:** `akari.setting.05-zoom-magnification.maximum_zoom_level`
- **Function:** Controls maximum zoom level in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 167. Minimum Zoom Level

- **Specification ID:** `akari.setting.05-zoom-magnification.minimum_zoom_level`
- **Function:** Controls minimum zoom level in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 168. Zoom Step Size

- **Specification ID:** `akari.setting.05-zoom-magnification.zoom_step_size`
- **Function:** Controls zoom step size in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 169. Zoom Animation Duration

- **Specification ID:** `akari.setting.05-zoom-magnification.zoom_animation_duration`
- **Function:** Controls zoom animation duration in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 170. Zoom Start Position

- **Specification ID:** `akari.setting.05-zoom-magnification.zoom_start_position`
- **Function:** Controls zoom start position in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 171. Automatic Zoom Position

- **Specification ID:** `akari.setting.05-zoom-magnification.automatic_zoom_position`
- **Function:** Controls automatic zoom position in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 172. Center Zoom Position

- **Specification ID:** `akari.setting.05-zoom-magnification.center_zoom_position`
- **Function:** Controls center zoom position in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 173. Left Zoom Position

- **Specification ID:** `akari.setting.05-zoom-magnification.left_zoom_position`
- **Function:** Controls left zoom position in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 174. Right Zoom Position

- **Specification ID:** `akari.setting.05-zoom-magnification.right_zoom_position`
- **Function:** Controls right zoom position in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 175. Zoom to Original Size

- **Specification ID:** `akari.setting.05-zoom-magnification.zoom_to_original_size`
- **Function:** Controls zoom to original size in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 176. Zoom to Actual Size

- **Specification ID:** `akari.setting.05-zoom-magnification.zoom_to_actual_size`
- **Function:** Controls zoom to actual size in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 177. Zoom to Fit Screen

- **Specification ID:** `akari.setting.05-zoom-magnification.zoom_to_fit_screen`
- **Function:** Controls zoom to fit screen in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 178. Zoom to Fit Width

- **Specification ID:** `akari.setting.05-zoom-magnification.zoom_to_fit_width`
- **Function:** Controls zoom to fit width in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 179. Zoom to Fit Height

- **Specification ID:** `akari.setting.05-zoom-magnification.zoom_to_fit_height`
- **Function:** Controls zoom to fit height in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 180. Zoom to Selected Area

- **Specification ID:** `akari.setting.05-zoom-magnification.zoom_to_selected_area`
- **Function:** Controls zoom to selected area in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 181. Automatic Wide Image Zoom

- **Specification ID:** `akari.setting.05-zoom-magnification.automatic_wide_image_zoom`
- **Function:** Controls automatic wide image zoom in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 182. Wide Image Panning

- **Specification ID:** `akari.setting.05-zoom-magnification.wide_image_panning`
- **Function:** Controls wide image panning in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 183. Wide Image Navigation

- **Specification ID:** `akari.setting.05-zoom-magnification.wide_image_navigation`
- **Function:** Controls wide image navigation in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 184. Wide Image Splitting

- **Specification ID:** `akari.setting.05-zoom-magnification.wide_image_splitting`
- **Function:** Controls wide image splitting in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 185. Automatic Wide Image Splitting

- **Specification ID:** `akari.setting.05-zoom-magnification.automatic_wide_image_splitting`
- **Function:** Controls automatic wide image splitting in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 186. Manual Wide Image Splitting

- **Specification ID:** `akari.setting.05-zoom-magnification.manual_wide_image_splitting`
- **Function:** Controls manual wide image splitting in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 187. Right-to-Left Wide Image Splitting

- **Specification ID:** `akari.setting.05-zoom-magnification.right_to_left_wide_image_splitting`
- **Function:** Sets RTL page progression; Next/Previous and horizontal swipes follow reading direction.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 188. Left-to-Right Wide Image Splitting

- **Specification ID:** `akari.setting.05-zoom-magnification.left_to_right_wide_image_splitting`
- **Function:** Sets LTR page progression; Next/Previous and horizontal swipes follow reading direction.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 189. Wide Image Rotation

- **Specification ID:** `akari.setting.05-zoom-magnification.wide_image_rotation`
- **Function:** Controls wide image rotation in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 190. Automatic Wide Image Rotation

- **Specification ID:** `akari.setting.05-zoom-magnification.automatic_wide_image_rotation`
- **Function:** Controls automatic wide image rotation in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 191. Wide Image Orientation Correction

- **Specification ID:** `akari.setting.05-zoom-magnification.wide_image_orientation_correction`
- **Function:** Controls wide image orientation correction in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 192. Wide Image Scaling

- **Specification ID:** `akari.setting.05-zoom-magnification.wide_image_scaling`
- **Function:** Controls wide image scaling in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 193. Wide Image Crop

- **Specification ID:** `akari.setting.05-zoom-magnification.wide_image_crop`
- **Function:** Controls wide image crop in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 194. Wide Image Detection

- **Specification ID:** `akari.setting.05-zoom-magnification.wide_image_detection`
- **Function:** Controls wide image detection in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 195. Wide Image Recognition

- **Specification ID:** `akari.setting.05-zoom-magnification.wide_image_recognition`
- **Function:** Controls wide image recognition in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 196. Panel-by-Panel Reading

- **Specification ID:** `akari.setting.05-zoom-magnification.panel_by_panel_reading`
- **Function:** Controls panel-by-panel reading in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 197. Guided View

- **Specification ID:** `akari.setting.05-zoom-magnification.guided_view`
- **Function:** Controls guided view in the zoom and magnification subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 198. Automatic Panel Detection

- **Specification ID:** `akari.setting.05-zoom-magnification.automatic_panel_detection`
- **Function:** Controls automatic panel detection in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 199. Manual Panel Detection

- **Specification ID:** `akari.setting.05-zoom-magnification.manual_panel_detection`
- **Function:** Controls manual panel detection in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 200. Panel Navigation

- **Specification ID:** `akari.setting.05-zoom-magnification.panel_navigation`
- **Function:** Controls panel navigation in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 201. Panel Navigation Direction

- **Specification ID:** `akari.setting.05-zoom-magnification.panel_navigation_direction`
- **Function:** Controls panel navigation direction in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 202. Panel Zoom

- **Specification ID:** `akari.setting.05-zoom-magnification.panel_zoom`
- **Function:** Controls panel zoom in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 203. Panel Transition Animation

- **Specification ID:** `akari.setting.05-zoom-magnification.panel_transition_animation`
- **Function:** Controls panel transition animation in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 204. Panel Reading Sequence

- **Specification ID:** `akari.setting.05-zoom-magnification.panel_reading_sequence`
- **Function:** Controls panel reading sequence in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 205. Panel Boundary Detection

- **Specification ID:** `akari.setting.05-zoom-magnification.panel_boundary_detection`
- **Function:** Controls panel boundary detection in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 206. Panel Focus Position

- **Specification ID:** `akari.setting.05-zoom-magnification.panel_focus_position`
- **Function:** Controls panel focus position in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 207. Panel-to-Panel Transition Speed

- **Specification ID:** `akari.setting.05-zoom-magnification.panel_to_panel_transition_speed`
- **Function:** Controls panel-to-panel transition speed in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 208. Full Page Preview Before Panel Zoom

- **Specification ID:** `akari.setting.05-zoom-magnification.full_page_preview_before_panel_zoom`
- **Function:** Controls full page preview before panel zoom in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 209. Guided Reading Exit Control

- **Specification ID:** `akari.setting.05-zoom-magnification.guided_reading_exit_control`
- **Function:** Controls guided reading exit control in the zoom and magnification subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 210. Magnifying Glass

- **Specification ID:** `akari.setting.05-zoom-magnification.magnifying_glass`
- **Function:** Controls magnifying glass in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 211. Circular Magnifier

- **Specification ID:** `akari.setting.05-zoom-magnification.circular_magnifier`
- **Function:** Controls circular magnifier in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 212. Rectangular Magnifier

- **Specification ID:** `akari.setting.05-zoom-magnification.rectangular_magnifier`
- **Function:** Controls rectangular magnifier in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 213. Magnifier Size

- **Specification ID:** `akari.setting.05-zoom-magnification.magnifier_size`
- **Function:** Controls magnifier size in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 214. Magnifier Magnification

- **Specification ID:** `akari.setting.05-zoom-magnification.magnifier_magnification`
- **Function:** Controls magnifier magnification in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 215. Magnifier Edge Smoothing

- **Specification ID:** `akari.setting.05-zoom-magnification.magnifier_edge_smoothing`
- **Function:** Controls magnifier edge smoothing in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 216. Magnifier Position

- **Specification ID:** `akari.setting.05-zoom-magnification.magnifier_position`
- **Function:** Controls magnifier position in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 217. Mouse Hover Magnification

- **Specification ID:** `akari.setting.05-zoom-magnification.mouse_hover_magnification`
- **Function:** Controls mouse hover magnification in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 218. Mouse Wheel Magnification

- **Specification ID:** `akari.setting.05-zoom-magnification.mouse_wheel_magnification`
- **Function:** Controls mouse wheel magnification in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 219. Mouse Wheel Zoom Mode

- **Specification ID:** `akari.setting.05-zoom-magnification.mouse_wheel_zoom_mode`
- **Function:** Controls mouse wheel zoom mode in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 220. Mouse Wheel Page Navigation

- **Specification ID:** `akari.setting.05-zoom-magnification.mouse_wheel_page_navigation`
- **Function:** Maps mouse wheel page navigation to supported hardware input; expose only actions available on the device.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 221. Mouse Wheel Scroll Speed

- **Specification ID:** `akari.setting.05-zoom-magnification.mouse_wheel_scroll_speed`
- **Function:** Maps mouse wheel scroll speed to supported hardware input; expose only actions available on the device.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 222. Mouse Pointer Zoom Position

- **Specification ID:** `akari.setting.05-zoom-magnification.mouse_pointer_zoom_position`
- **Function:** Controls mouse pointer zoom position in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Zoom & Magnification; optional zoom buttons/percentage badge live in the reader overlay. Also reachable through global Settings Search.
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