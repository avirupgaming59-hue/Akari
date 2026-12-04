# Display and Appearance

**Catalog range:** 279-327  
**Entries:** 49

## Category access

Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 279. Custom Background Color

- **Specification ID:** `akari.setting.08-display-appearance.custom_background_color`
- **Function:** Applies custom background color to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 280. Automatic Background Color

- **Specification ID:** `akari.setting.08-display-appearance.automatic_background_color`
- **Function:** Applies automatic background color to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 281. Black Background

- **Specification ID:** `akari.setting.08-display-appearance.black_background`
- **Function:** Applies black background to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 282. White Background

- **Specification ID:** `akari.setting.08-display-appearance.white_background`
- **Function:** Applies white background to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 283. Gray Background

- **Specification ID:** `akari.setting.08-display-appearance.gray_background`
- **Function:** Applies gray background to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 284. Dark Background

- **Specification ID:** `akari.setting.08-display-appearance.dark_background`
- **Function:** Applies dark background to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 285. Transparent Background

- **Specification ID:** `akari.setting.08-display-appearance.transparent_background`
- **Function:** Applies transparent background to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 286. Page Border

- **Specification ID:** `akari.setting.08-display-appearance.page_border`
- **Function:** Applies page border to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 287. Page Border Thickness

- **Specification ID:** `akari.setting.08-display-appearance.page_border_thickness`
- **Function:** Applies page border thickness to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 288. Page Border Color

- **Specification ID:** `akari.setting.08-display-appearance.page_border_color`
- **Function:** Applies page border color to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 289. Page Shadow

- **Specification ID:** `akari.setting.08-display-appearance.page_shadow`
- **Function:** Applies page shadow to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 290. Page Shadow Intensity

- **Specification ID:** `akari.setting.08-display-appearance.page_shadow_intensity`
- **Function:** Applies page shadow intensity to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 291. Comic Spine Shadow

- **Specification ID:** `akari.setting.08-display-appearance.comic_spine_shadow`
- **Function:** Controls comic spine shadow in spread layout rules without altering source page files.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 292. Page Gap

- **Specification ID:** `akari.setting.08-display-appearance.page_gap`
- **Function:** Applies page gap to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 293. Page Gutter

- **Specification ID:** `akari.setting.08-display-appearance.page_gutter`
- **Function:** Controls page gutter in spread layout rules without altering source page files.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 294. Horizontal Page Spacing

- **Specification ID:** `akari.setting.08-display-appearance.horizontal_page_spacing`
- **Function:** Selects horizontal page spacing and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 295. Vertical Page Spacing

- **Specification ID:** `akari.setting.08-display-appearance.vertical_page_spacing`
- **Function:** Selects vertical page spacing and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 296. Webtoon Page Spacing

- **Specification ID:** `akari.setting.08-display-appearance.webtoon_page_spacing`
- **Function:** Selects webtoon page spacing and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 297. Reader Side Padding

- **Specification ID:** `akari.setting.08-display-appearance.reader_side_padding`
- **Function:** Applies reader side padding to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 298. Reader Top Padding

- **Specification ID:** `akari.setting.08-display-appearance.reader_top_padding`
- **Function:** Applies reader top padding to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 299. Reader Bottom Padding

- **Specification ID:** `akari.setting.08-display-appearance.reader_bottom_padding`
- **Function:** Applies reader bottom padding to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 300. Reader Left Padding

- **Specification ID:** `akari.setting.08-display-appearance.reader_left_padding`
- **Function:** Applies reader left padding to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 301. Reader Right Padding

- **Specification ID:** `akari.setting.08-display-appearance.reader_right_padding`
- **Function:** Applies reader right padding to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 302. Page Margin Customization

- **Specification ID:** `akari.setting.08-display-appearance.page_margin_customization`
- **Function:** Applies page margin customization to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 303. Automatic Margin Detection

- **Specification ID:** `akari.setting.08-display-appearance.automatic_margin_detection`
- **Function:** Applies automatic margin detection to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 304. Automatic Border Cropping

- **Specification ID:** `akari.setting.08-display-appearance.automatic_border_cropping`
- **Function:** Applies automatic border cropping to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 305. Manual Border Cropping

- **Specification ID:** `akari.setting.08-display-appearance.manual_border_cropping`
- **Function:** Applies manual border cropping to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 306. Crop Border

- **Specification ID:** `akari.setting.08-display-appearance.crop_border`
- **Function:** Applies crop border to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 307. Crop Border Per Page

- **Specification ID:** `akari.setting.08-display-appearance.crop_border_per_page`
- **Function:** Applies crop border per page to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 308. Crop Border Per Series

- **Specification ID:** `akari.setting.08-display-appearance.crop_border_per_series`
- **Function:** Applies crop border per series to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 309. Crop Border Sensitivity

- **Specification ID:** `akari.setting.08-display-appearance.crop_border_sensitivity`
- **Function:** Applies crop border sensitivity to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 310. Crop Border Detection Threshold

- **Specification ID:** `akari.setting.08-display-appearance.crop_border_detection_threshold`
- **Function:** Applies crop border detection threshold to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 311. Automatic Page Trimming

- **Specification ID:** `akari.setting.08-display-appearance.automatic_page_trimming`
- **Function:** Controls automatic page trimming in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 312. Manual Page Trimming

- **Specification ID:** `akari.setting.08-display-appearance.manual_page_trimming`
- **Function:** Controls manual page trimming in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 313. Page Aspect Ratio Preservation

- **Specification ID:** `akari.setting.08-display-appearance.page_aspect_ratio_preservation`
- **Function:** Controls page aspect ratio preservation in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 314. Stretch Image to Screen

- **Specification ID:** `akari.setting.08-display-appearance.stretch_image_to_screen`
- **Function:** Controls stretch image to screen through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 315. Fit Image to Screen

- **Specification ID:** `akari.setting.08-display-appearance.fit_image_to_screen`
- **Function:** Controls fit image to screen through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 316. Fit Image to Width

- **Specification ID:** `akari.setting.08-display-appearance.fit_image_to_width`
- **Function:** Controls fit image to width in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 317. Fit Image to Height

- **Specification ID:** `akari.setting.08-display-appearance.fit_image_to_height`
- **Function:** Controls fit image to height in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 318. Original Image Size

- **Specification ID:** `akari.setting.08-display-appearance.original_image_size`
- **Function:** Controls original image size in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 319. Smart Image Scaling

- **Specification ID:** `akari.setting.08-display-appearance.smart_image_scaling`
- **Function:** Controls smart image scaling in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 320. Image Scaling Mode

- **Specification ID:** `akari.setting.08-display-appearance.image_scaling_mode`
- **Function:** Controls image scaling mode in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 321. Image Scaling Multiplier

- **Specification ID:** `akari.setting.08-display-appearance.image_scaling_multiplier`
- **Function:** Controls image scaling multiplier in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 322. Width Override

- **Specification ID:** `akari.setting.08-display-appearance.width_override`
- **Function:** Manages width override through validated profile data with scope precedence and backup/restore rules.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 323. Height Override

- **Specification ID:** `akari.setting.08-display-appearance.height_override`
- **Function:** Manages height override through validated profile data with scope precedence and backup/restore rules.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 324. Maximum Image Width

- **Specification ID:** `akari.setting.08-display-appearance.maximum_image_width`
- **Function:** Controls maximum image width in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 325. Maximum Image Height

- **Specification ID:** `akari.setting.08-display-appearance.maximum_image_height`
- **Function:** Controls maximum image height in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 326. Minimum Image Width

- **Specification ID:** `akari.setting.08-display-appearance.minimum_image_width`
- **Function:** Controls minimum image width in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 327. Minimum Image Height

- **Specification ID:** `akari.setting.08-display-appearance.minimum_image_height`
- **Function:** Controls minimum image height in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews. Also reachable through global Settings Search.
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