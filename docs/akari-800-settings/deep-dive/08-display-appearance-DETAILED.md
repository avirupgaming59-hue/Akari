# Deep Functional Specification — Display and Appearance

**Catalog range:** 279-327    
**Detailed entries:** 49

These are implementation contracts, not evidence that the feature already exists. Inspect Akari source and connect to the actual domain owner.

## Shared category rules
- Every setting is reachable through a visible labelled route and global Settings Search.
- Use appropriate controls and action feedback; do not make every item a toggle.
- Preserve media artwork and source files; display transformations are non-destructive.
- Do not invent platform/hardware capabilities, dependencies or test results.
- Reuse existing settings persistence/managers; do not create a second source of truth.

## Detailed setting-by-setting contracts

## 279. Custom Background Color

**Specification ID:** `akari.setting.08-display-appearance.custom_background_color`

**Exact functional meaning:** Applies custom background color to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 280. Automatic Background Color

**Specification ID:** `akari.setting.08-display-appearance.automatic_background_color`

**Exact functional meaning:** Applies automatic background color to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 281. Black Background

**Specification ID:** `akari.setting.08-display-appearance.black_background`

**Exact functional meaning:** Applies black background to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 282. White Background

**Specification ID:** `akari.setting.08-display-appearance.white_background`

**Exact functional meaning:** Applies white background to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 283. Gray Background

**Specification ID:** `akari.setting.08-display-appearance.gray_background`

**Exact functional meaning:** Applies gray background to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 284. Dark Background

**Specification ID:** `akari.setting.08-display-appearance.dark_background`

**Exact functional meaning:** Applies dark background to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 285. Transparent Background

**Specification ID:** `akari.setting.08-display-appearance.transparent_background`

**Exact functional meaning:** Applies transparent background to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 286. Page Border

**Specification ID:** `akari.setting.08-display-appearance.page_border`

**Exact functional meaning:** Applies page border to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 287. Page Border Thickness

**Specification ID:** `akari.setting.08-display-appearance.page_border_thickness`

**Exact functional meaning:** Applies page border thickness to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 288. Page Border Color

**Specification ID:** `akari.setting.08-display-appearance.page_border_color`

**Exact functional meaning:** Applies page border color to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 289. Page Shadow

**Specification ID:** `akari.setting.08-display-appearance.page_shadow`

**Exact functional meaning:** Applies page shadow to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 290. Page Shadow Intensity

**Specification ID:** `akari.setting.08-display-appearance.page_shadow_intensity`

**Exact functional meaning:** Applies page shadow intensity to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 291. Comic Spine Shadow

**Specification ID:** `akari.setting.08-display-appearance.comic_spine_shadow`

**Exact functional meaning:** Controls comic spine shadow in spread layout rules without altering source page files.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 292. Page Gap

**Specification ID:** `akari.setting.08-display-appearance.page_gap`

**Exact functional meaning:** Applies page gap to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 293. Page Gutter

**Specification ID:** `akari.setting.08-display-appearance.page_gutter`

**Exact functional meaning:** Controls page gutter in spread layout rules without altering source page files.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 294. Horizontal Page Spacing

**Specification ID:** `akari.setting.08-display-appearance.horizontal_page_spacing`

**Exact functional meaning:** Selects horizontal page spacing and changes actual paging/scroll layout, snapping and progress calculation.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 295. Vertical Page Spacing

**Specification ID:** `akari.setting.08-display-appearance.vertical_page_spacing`

**Exact functional meaning:** Selects vertical page spacing and changes actual paging/scroll layout, snapping and progress calculation.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 296. Webtoon Page Spacing

**Specification ID:** `akari.setting.08-display-appearance.webtoon_page_spacing`

**Exact functional meaning:** Selects webtoon page spacing and changes actual paging/scroll layout, snapping and progress calculation.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 297. Reader Side Padding

**Specification ID:** `akari.setting.08-display-appearance.reader_side_padding`

**Exact functional meaning:** Applies reader side padding to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 298. Reader Top Padding

**Specification ID:** `akari.setting.08-display-appearance.reader_top_padding`

**Exact functional meaning:** Applies reader top padding to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 299. Reader Bottom Padding

**Specification ID:** `akari.setting.08-display-appearance.reader_bottom_padding`

**Exact functional meaning:** Applies reader bottom padding to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 300. Reader Left Padding

**Specification ID:** `akari.setting.08-display-appearance.reader_left_padding`

**Exact functional meaning:** Applies reader left padding to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 301. Reader Right Padding

**Specification ID:** `akari.setting.08-display-appearance.reader_right_padding`

**Exact functional meaning:** Applies reader right padding to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 302. Page Margin Customization

**Specification ID:** `akari.setting.08-display-appearance.page_margin_customization`

**Exact functional meaning:** Applies page margin customization to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 303. Automatic Margin Detection

**Specification ID:** `akari.setting.08-display-appearance.automatic_margin_detection`

**Exact functional meaning:** Applies automatic margin detection to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 304. Automatic Border Cropping

**Specification ID:** `akari.setting.08-display-appearance.automatic_border_cropping`

**Exact functional meaning:** Applies automatic border cropping to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 305. Manual Border Cropping

**Specification ID:** `akari.setting.08-display-appearance.manual_border_cropping`

**Exact functional meaning:** Applies manual border cropping to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 306. Crop Border

**Specification ID:** `akari.setting.08-display-appearance.crop_border`

**Exact functional meaning:** Applies crop border to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 307. Crop Border Per Page

**Specification ID:** `akari.setting.08-display-appearance.crop_border_per_page`

**Exact functional meaning:** Applies crop border per page to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 308. Crop Border Per Series

**Specification ID:** `akari.setting.08-display-appearance.crop_border_per_series`

**Exact functional meaning:** Applies crop border per series to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 309. Crop Border Sensitivity

**Specification ID:** `akari.setting.08-display-appearance.crop_border_sensitivity`

**Exact functional meaning:** Applies crop border sensitivity to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 310. Crop Border Detection Threshold

**Specification ID:** `akari.setting.08-display-appearance.crop_border_detection_threshold`

**Exact functional meaning:** Applies crop border detection threshold to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 311. Automatic Page Trimming

**Specification ID:** `akari.setting.08-display-appearance.automatic_page_trimming`

**Exact functional meaning:** Controls automatic page trimming in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. This operation can affect files, settings or cached data: show the target and impact, require explicit confirmation, and provide rollback/recovery where technically possible.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 312. Manual Page Trimming

**Specification ID:** `akari.setting.08-display-appearance.manual_page_trimming`

**Exact functional meaning:** Controls manual page trimming in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. This operation can affect files, settings or cached data: show the target and impact, require explicit confirmation, and provide rollback/recovery where technically possible.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 313. Page Aspect Ratio Preservation

**Specification ID:** `akari.setting.08-display-appearance.page_aspect_ratio_preservation`

**Exact functional meaning:** Controls page aspect ratio preservation in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 314. Stretch Image to Screen

**Specification ID:** `akari.setting.08-display-appearance.stretch_image_to_screen`

**Exact functional meaning:** Controls stretch image to screen through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 315. Fit Image to Screen

**Specification ID:** `akari.setting.08-display-appearance.fit_image_to_screen`

**Exact functional meaning:** Controls fit image to screen through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 316. Fit Image to Width

**Specification ID:** `akari.setting.08-display-appearance.fit_image_to_width`

**Exact functional meaning:** Controls fit image to width in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 317. Fit Image to Height

**Specification ID:** `akari.setting.08-display-appearance.fit_image_to_height`

**Exact functional meaning:** Controls fit image to height in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 318. Original Image Size

**Specification ID:** `akari.setting.08-display-appearance.original_image_size`

**Exact functional meaning:** Controls original image size in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 319. Smart Image Scaling

**Specification ID:** `akari.setting.08-display-appearance.smart_image_scaling`

**Exact functional meaning:** Controls smart image scaling in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 320. Image Scaling Mode

**Specification ID:** `akari.setting.08-display-appearance.image_scaling_mode`

**Exact functional meaning:** Controls image scaling mode in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 321. Image Scaling Multiplier

**Specification ID:** `akari.setting.08-display-appearance.image_scaling_multiplier`

**Exact functional meaning:** Controls image scaling multiplier in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 322. Width Override

**Specification ID:** `akari.setting.08-display-appearance.width_override`

**Exact functional meaning:** Manages width override through validated profile data with scope precedence and backup/restore rules.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 323. Height Override

**Specification ID:** `akari.setting.08-display-appearance.height_override`

**Exact functional meaning:** Manages height override through validated profile data with scope precedence and backup/restore rules.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the reader's visible More/gear → Reader Settings drawer → Display & Appearance. Change the control and inspect the live page preview; use Apply only if the pipeline requires a rebuild.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 324. Maximum Image Width

**Specification ID:** `akari.setting.08-display-appearance.maximum_image_width`

**Exact functional meaning:** Controls maximum image width in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 325. Maximum Image Height

**Specification ID:** `akari.setting.08-display-appearance.maximum_image_height`

**Exact functional meaning:** Controls maximum image height in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 326. Minimum Image Width

**Specification ID:** `akari.setting.08-display-appearance.minimum_image_width`

**Exact functional meaning:** Controls minimum image width in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 327. Minimum Image Height

**Specification ID:** `akari.setting.08-display-appearance.minimum_image_height`

**Exact functional meaning:** Controls minimum image height in the display and appearance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Appearance & Display; Manga Reader drawer → Appearance with live previews.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the reader surface/page viewport, AkariTheme tokens and the non-destructive page-rendering style pipeline. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.
