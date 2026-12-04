# Image Processing

**Catalog range:** 328-380  
**Entries:** 53

## Category access

Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 328. Image Upscaling

- **Specification ID:** `akari.setting.09-image-processing.image_upscaling`
- **Function:** Controls image upscaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 329. Image Downscaling

- **Specification ID:** `akari.setting.09-image-processing.image_downscaling`
- **Function:** Controls image downscaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 330. High-Quality Image Scaling

- **Specification ID:** `akari.setting.09-image-processing.high_quality_image_scaling`
- **Function:** Controls high-quality image scaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 331. Lanczos Image Scaling

- **Specification ID:** `akari.setting.09-image-processing.lanczos_image_scaling`
- **Function:** Controls lanczos image scaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 332. Bicubic Image Scaling

- **Specification ID:** `akari.setting.09-image-processing.bicubic_image_scaling`
- **Function:** Controls bicubic image scaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 333. Bilinear Image Scaling

- **Specification ID:** `akari.setting.09-image-processing.bilinear_image_scaling`
- **Function:** Controls bilinear image scaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 334. Averaging Image Scaling

- **Specification ID:** `akari.setting.09-image-processing.averaging_image_scaling`
- **Function:** Controls averaging image scaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 335. Nearest Neighbor Scaling

- **Specification ID:** `akari.setting.09-image-processing.nearest_neighbor_scaling`
- **Function:** Controls nearest neighbor scaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 336. AI Image Upscaling

- **Specification ID:** `akari.setting.09-image-processing.ai_image_upscaling`
- **Function:** Controls ai image upscaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 337. AI Image Restoration

- **Specification ID:** `akari.setting.09-image-processing.ai_image_restoration`
- **Function:** Controls ai image restoration in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 338. Image Sharpening

- **Specification ID:** `akari.setting.09-image-processing.image_sharpening`
- **Function:** Controls image sharpening in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 339. Image Smoothing

- **Specification ID:** `akari.setting.09-image-processing.image_smoothing`
- **Function:** Controls image smoothing in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 340. Image Denoising

- **Specification ID:** `akari.setting.09-image-processing.image_denoising`
- **Function:** Controls image denoising in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 341. Image Debanding

- **Specification ID:** `akari.setting.09-image-processing.image_debanding`
- **Function:** Controls image debanding in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 342. Image Contrast Enhancement

- **Specification ID:** `akari.setting.09-image-processing.image_contrast_enhancement`
- **Function:** Controls image contrast enhancement in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 343. Image Brightness Adjustment

- **Specification ID:** `akari.setting.09-image-processing.image_brightness_adjustment`
- **Function:** Controls image brightness adjustment through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 344. Image Gamma Adjustment

- **Specification ID:** `akari.setting.09-image-processing.image_gamma_adjustment`
- **Function:** Controls image gamma adjustment in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 345. Image Saturation Adjustment

- **Specification ID:** `akari.setting.09-image-processing.image_saturation_adjustment`
- **Function:** Controls image saturation adjustment in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 346. Image Color Correction

- **Specification ID:** `akari.setting.09-image-processing.image_color_correction`
- **Function:** Applies image color correction to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 347. Automatic Color Correction

- **Specification ID:** `akari.setting.09-image-processing.automatic_color_correction`
- **Function:** Applies automatic color correction to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 348. Manual Color Correction

- **Specification ID:** `akari.setting.09-image-processing.manual_color_correction`
- **Function:** Applies manual color correction to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 349. Color Temperature Adjustment

- **Specification ID:** `akari.setting.09-image-processing.color_temperature_adjustment`
- **Function:** Applies color temperature adjustment to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 350. RGB Color Adjustment

- **Specification ID:** `akari.setting.09-image-processing.rgb_color_adjustment`
- **Function:** Applies rgb color adjustment to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 351. Grayscale Reading Mode

- **Specification ID:** `akari.setting.09-image-processing.grayscale_reading_mode`
- **Function:** Controls grayscale reading mode in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 352. Black and White Reading Mode

- **Specification ID:** `akari.setting.09-image-processing.black_and_white_reading_mode`
- **Function:** Controls black and white reading mode in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 353. Sepia Reading Mode

- **Specification ID:** `akari.setting.09-image-processing.sepia_reading_mode`
- **Function:** Controls sepia reading mode in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 354. Invert Image Colors

- **Specification ID:** `akari.setting.09-image-processing.invert_image_colors`
- **Function:** Applies invert image colors to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 355. Negative Image Mode

- **Specification ID:** `akari.setting.09-image-processing.negative_image_mode`
- **Function:** Controls negative image mode in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 356. Night Reading Mode

- **Specification ID:** `akari.setting.09-image-processing.night_reading_mode`
- **Function:** Controls night reading mode in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 357. Dark Page Filter

- **Specification ID:** `akari.setting.09-image-processing.dark_page_filter`
- **Function:** Controls dark page filter in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 358. Blue Light Filter

- **Specification ID:** `akari.setting.09-image-processing.blue_light_filter`
- **Function:** Controls blue light filter in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 359. Brightness Override

- **Specification ID:** `akari.setting.09-image-processing.brightness_override`
- **Function:** Controls brightness override through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 360. Automatic Brightness Adjustment

- **Specification ID:** `akari.setting.09-image-processing.automatic_brightness_adjustment`
- **Function:** Controls automatic brightness adjustment through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 361. Manual Brightness Adjustment

- **Specification ID:** `akari.setting.09-image-processing.manual_brightness_adjustment`
- **Function:** Controls manual brightness adjustment through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 362. Screen Brightness Control

- **Specification ID:** `akari.setting.09-image-processing.screen_brightness_control`
- **Function:** Controls screen brightness control through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 363. Fullscreen Brightness Control

- **Specification ID:** `akari.setting.09-image-processing.fullscreen_brightness_control`
- **Function:** Controls fullscreen brightness control through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 364. Per-Book Brightness

- **Specification ID:** `akari.setting.09-image-processing.per_book_brightness`
- **Function:** Controls per-book brightness through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 365. Per-Series Brightness

- **Specification ID:** `akari.setting.09-image-processing.per_series_brightness`
- **Function:** Controls per-series brightness through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 366. Display Contrast Control

- **Specification ID:** `akari.setting.09-image-processing.display_contrast_control`
- **Function:** Controls display contrast control through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Slider/bounded number
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 367. True Color Mode

- **Specification ID:** `akari.setting.09-image-processing.true_color_mode`
- **Function:** Applies true color mode to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 368. 16-Bit Color Mode

- **Specification ID:** `akari.setting.09-image-processing.16_bit_color_mode`
- **Function:** Applies 16-bit color mode to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 369. 32-Bit Color Mode

- **Specification ID:** `akari.setting.09-image-processing.32_bit_color_mode`
- **Function:** Applies 32-bit color mode to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 370. RGB565 Image Mode

- **Specification ID:** `akari.setting.09-image-processing.rgb565_image_mode`
- **Function:** Controls rgb565 image mode in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 371. Automatic Color Depth

- **Specification ID:** `akari.setting.09-image-processing.automatic_color_depth`
- **Function:** Applies automatic color depth to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 372. Image Transparency Handling

- **Specification ID:** `akari.setting.09-image-processing.image_transparency_handling`
- **Function:** Controls image transparency handling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 373. Image Orientation Correction

- **Specification ID:** `akari.setting.09-image-processing.image_orientation_correction`
- **Function:** Controls image orientation correction through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 374. EXIF Orientation Support

- **Specification ID:** `akari.setting.09-image-processing.exif_orientation_support`
- **Function:** Controls exif orientation support through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 375. Automatic Image Rotation

- **Specification ID:** `akari.setting.09-image-processing.automatic_image_rotation`
- **Function:** Controls automatic image rotation in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 376. Manual Image Rotation

- **Specification ID:** `akari.setting.09-image-processing.manual_image_rotation`
- **Function:** Controls manual image rotation in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 377. Rotate Left

- **Specification ID:** `akari.setting.09-image-processing.rotate_left`
- **Function:** Controls rotate left in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 378. Rotate Right

- **Specification ID:** `akari.setting.09-image-processing.rotate_right`
- **Function:** Controls rotate right in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 379. Reverse Image Horizontally

- **Specification ID:** `akari.setting.09-image-processing.reverse_image_horizontally`
- **Function:** Selects reverse image horizontally and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 380. Reverse Image Vertically

- **Specification ID:** `akari.setting.09-image-processing.reverse_image_vertically`
- **Function:** Selects reverse image vertically and changes actual paging/scroll layout, snapping and progress calculation.
- **Control:** Boolean only if truly binary
- **UI location:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files. Also reachable through global Settings Search.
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