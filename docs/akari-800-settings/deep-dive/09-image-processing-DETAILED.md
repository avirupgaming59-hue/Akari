# Deep Functional Specification — Image Processing

**Catalog range:** 328-380    
**Detailed entries:** 53

These are implementation contracts, not evidence that the feature already exists. Inspect Akari source and connect to the actual domain owner.

## Shared category rules
- Every setting is reachable through a visible labelled route and global Settings Search.
- Use appropriate controls and action feedback; do not make every item a toggle.
- Preserve media artwork and source files; display transformations are non-destructive.
- Do not invent platform/hardware capabilities, dependencies or test results.
- Reuse existing settings persistence/managers; do not create a second source of truth.

## Detailed setting-by-setting contracts

## 328. Image Upscaling

**Specification ID:** `akari.setting.09-image-processing.image_upscaling`

**Exact functional meaning:** Runs a real image enhancement provider/model if configured. Show model/provider, memory cost, processing state and failure; do not present ordinary interpolation as AI restoration.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 329. Image Downscaling

**Specification ID:** `akari.setting.09-image-processing.image_downscaling`

**Exact functional meaning:** Controls image downscaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 330. High-Quality Image Scaling

**Specification ID:** `akari.setting.09-image-processing.high_quality_image_scaling`

**Exact functional meaning:** Controls high-quality image scaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 331. Lanczos Image Scaling

**Specification ID:** `akari.setting.09-image-processing.lanczos_image_scaling`

**Exact functional meaning:** Controls lanczos image scaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 332. Bicubic Image Scaling

**Specification ID:** `akari.setting.09-image-processing.bicubic_image_scaling`

**Exact functional meaning:** Controls bicubic image scaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 333. Bilinear Image Scaling

**Specification ID:** `akari.setting.09-image-processing.bilinear_image_scaling`

**Exact functional meaning:** Controls bilinear image scaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 334. Averaging Image Scaling

**Specification ID:** `akari.setting.09-image-processing.averaging_image_scaling`

**Exact functional meaning:** Controls averaging image scaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 335. Nearest Neighbor Scaling

**Specification ID:** `akari.setting.09-image-processing.nearest_neighbor_scaling`

**Exact functional meaning:** Controls nearest neighbor scaling in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 336. AI Image Upscaling

**Specification ID:** `akari.setting.09-image-processing.ai_image_upscaling`

**Exact functional meaning:** Runs a real image enhancement provider/model if configured. Show model/provider, memory cost, processing state and failure; do not present ordinary interpolation as AI restoration.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 337. AI Image Restoration

**Specification ID:** `akari.setting.09-image-processing.ai_image_restoration`

**Exact functional meaning:** Runs a real image enhancement provider/model if configured. Show model/provider, memory cost, processing state and failure; do not present ordinary interpolation as AI restoration.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 338. Image Sharpening

**Specification ID:** `akari.setting.09-image-processing.image_sharpening`

**Exact functional meaning:** Controls image sharpening in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 339. Image Smoothing

**Specification ID:** `akari.setting.09-image-processing.image_smoothing`

**Exact functional meaning:** Controls image smoothing in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 340. Image Denoising

**Specification ID:** `akari.setting.09-image-processing.image_denoising`

**Exact functional meaning:** Controls image denoising in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 341. Image Debanding

**Specification ID:** `akari.setting.09-image-processing.image_debanding`

**Exact functional meaning:** Controls image debanding in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 342. Image Contrast Enhancement

**Specification ID:** `akari.setting.09-image-processing.image_contrast_enhancement`

**Exact functional meaning:** Controls image contrast enhancement in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 343. Image Brightness Adjustment

**Specification ID:** `akari.setting.09-image-processing.image_brightness_adjustment`

**Exact functional meaning:** Controls image brightness adjustment through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 344. Image Gamma Adjustment

**Specification ID:** `akari.setting.09-image-processing.image_gamma_adjustment`

**Exact functional meaning:** Controls image gamma adjustment in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 345. Image Saturation Adjustment

**Specification ID:** `akari.setting.09-image-processing.image_saturation_adjustment`

**Exact functional meaning:** Controls image saturation adjustment in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 346. Image Color Correction

**Specification ID:** `akari.setting.09-image-processing.image_color_correction`

**Exact functional meaning:** Applies image color correction to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 347. Automatic Color Correction

**Specification ID:** `akari.setting.09-image-processing.automatic_color_correction`

**Exact functional meaning:** Applies automatic color correction to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 348. Manual Color Correction

**Specification ID:** `akari.setting.09-image-processing.manual_color_correction`

**Exact functional meaning:** Applies manual color correction to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 349. Color Temperature Adjustment

**Specification ID:** `akari.setting.09-image-processing.color_temperature_adjustment`

**Exact functional meaning:** Applies color temperature adjustment to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 350. RGB Color Adjustment

**Specification ID:** `akari.setting.09-image-processing.rgb_color_adjustment`

**Exact functional meaning:** Applies rgb color adjustment to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 351. Grayscale Reading Mode

**Specification ID:** `akari.setting.09-image-processing.grayscale_reading_mode`

**Exact functional meaning:** Applies a non-destructive display-time color transform to decoded content. Never overwrite source files or alter unrelated app artwork.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 352. Black and White Reading Mode

**Specification ID:** `akari.setting.09-image-processing.black_and_white_reading_mode`

**Exact functional meaning:** Applies a non-destructive display-time color transform to decoded content. Never overwrite source files or alter unrelated app artwork.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 353. Sepia Reading Mode

**Specification ID:** `akari.setting.09-image-processing.sepia_reading_mode`

**Exact functional meaning:** Applies a non-destructive display-time color transform to decoded content. Never overwrite source files or alter unrelated app artwork.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 354. Invert Image Colors

**Specification ID:** `akari.setting.09-image-processing.invert_image_colors`

**Exact functional meaning:** Applies a non-destructive display-time color transform to decoded content. Never overwrite source files or alter unrelated app artwork.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 355. Negative Image Mode

**Specification ID:** `akari.setting.09-image-processing.negative_image_mode`

**Exact functional meaning:** Applies a non-destructive display-time color transform to decoded content. Never overwrite source files or alter unrelated app artwork.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 356. Night Reading Mode

**Specification ID:** `akari.setting.09-image-processing.night_reading_mode`

**Exact functional meaning:** Controls night reading mode in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 357. Dark Page Filter

**Specification ID:** `akari.setting.09-image-processing.dark_page_filter`

**Exact functional meaning:** Controls dark page filter in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 358. Blue Light Filter

**Specification ID:** `akari.setting.09-image-processing.blue_light_filter`

**Exact functional meaning:** Controls blue light filter in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 359. Brightness Override

**Specification ID:** `akari.setting.09-image-processing.brightness_override`

**Exact functional meaning:** Controls brightness override through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 360. Automatic Brightness Adjustment

**Specification ID:** `akari.setting.09-image-processing.automatic_brightness_adjustment`

**Exact functional meaning:** Controls automatic brightness adjustment through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 361. Manual Brightness Adjustment

**Specification ID:** `akari.setting.09-image-processing.manual_brightness_adjustment`

**Exact functional meaning:** Controls manual brightness adjustment through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 362. Screen Brightness Control

**Specification ID:** `akari.setting.09-image-processing.screen_brightness_control`

**Exact functional meaning:** Controls screen brightness control through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 363. Fullscreen Brightness Control

**Specification ID:** `akari.setting.09-image-processing.fullscreen_brightness_control`

**Exact functional meaning:** Changes reader chrome visibility/immersive state. Preserve window/system-bar state and restore it when leaving the reader, including on lifecycle interruption.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 364. Per-Book Brightness

**Specification ID:** `akari.setting.09-image-processing.per_book_brightness`

**Exact functional meaning:** Controls per-book brightness through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 365. Per-Series Brightness

**Specification ID:** `akari.setting.09-image-processing.per_series_brightness`

**Exact functional meaning:** Controls per-series brightness through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 366. Display Contrast Control

**Specification ID:** `akari.setting.09-image-processing.display_contrast_control`

**Exact functional meaning:** Controls display contrast control through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 367. True Color Mode

**Specification ID:** `akari.setting.09-image-processing.true_color_mode`

**Exact functional meaning:** Applies true color mode to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 368. 16-Bit Color Mode

**Specification ID:** `akari.setting.09-image-processing.16_bit_color_mode`

**Exact functional meaning:** Applies 16-bit color mode to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 369. 32-Bit Color Mode

**Specification ID:** `akari.setting.09-image-processing.32_bit_color_mode`

**Exact functional meaning:** Applies 32-bit color mode to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 370. RGB565 Image Mode

**Specification ID:** `akari.setting.09-image-processing.rgb565_image_mode`

**Exact functional meaning:** Controls rgb565 image mode in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 371. Automatic Color Depth

**Specification ID:** `akari.setting.09-image-processing.automatic_color_depth`

**Exact functional meaning:** Applies automatic color depth to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 372. Image Transparency Handling

**Specification ID:** `akari.setting.09-image-processing.image_transparency_handling`

**Exact functional meaning:** Sets the alpha of the selected reader chrome/overlay surface only; ensure text and controls remain accessible at the chosen value.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 373. Image Orientation Correction

**Specification ID:** `akari.setting.09-image-processing.image_orientation_correction`

**Exact functional meaning:** Controls image orientation correction through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 374. EXIF Orientation Support

**Specification ID:** `akari.setting.09-image-processing.exif_orientation_support`

**Exact functional meaning:** Controls exif orientation support through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 375. Automatic Image Rotation

**Specification ID:** `akari.setting.09-image-processing.automatic_image_rotation`

**Exact functional meaning:** Controls automatic image rotation in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 376. Manual Image Rotation

**Specification ID:** `akari.setting.09-image-processing.manual_image_rotation`

**Exact functional meaning:** Controls manual image rotation in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 377. Rotate Left

**Specification ID:** `akari.setting.09-image-processing.rotate_left`

**Exact functional meaning:** Controls rotate left in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 378. Rotate Right

**Specification ID:** `akari.setting.09-image-processing.rotate_right`

**Exact functional meaning:** Controls rotate right in the image processing subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 379. Reverse Image Horizontally

**Specification ID:** `akari.setting.09-image-processing.reverse_image_horizontally`

**Exact functional meaning:** Selects reverse image horizontally and changes actual paging/scroll layout, snapping and progress calculation.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 380. Reverse Image Vertically

**Specification ID:** `akari.setting.09-image-processing.reverse_image_vertically`

**Exact functional meaning:** Selects reverse image vertically and changes actual paging/scroll layout, snapping and progress calculation.

**Where to find it:** Reader Settings drawer → Image Processing; preview/before-after supported where possible; do not alter source files.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the image decode/render pipeline, MangaPageViewport and supported ColorMatrix/bitmap/GPU processing stage; preserve source bytes. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.
