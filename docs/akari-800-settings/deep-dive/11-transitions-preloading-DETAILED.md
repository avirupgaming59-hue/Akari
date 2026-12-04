# Deep Functional Specification — Page Transitions and Preloading

**Catalog range:** 426-445    
**Detailed entries:** 20

These are implementation contracts, not evidence that the feature already exists. Inspect Akari source and connect to the actual domain owner.

## Shared category rules
- Every setting is reachable through a visible labelled route and global Settings Search.
- Use appropriate controls and action feedback; do not make every item a toggle.
- Preserve media artwork and source files; display transformations are non-destructive.
- Do not invent platform/hardware capabilities, dependencies or test results.
- Reuse existing settings persistence/managers; do not create a second source of truth.

## Detailed setting-by-setting contracts

## 426. Page Transition Animation

**Specification ID:** `akari.setting.11-transitions-preloading.page_transition_animation`

**Exact functional meaning:** Controls page transition animation in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 427. Horizontal Page Transition

**Specification ID:** `akari.setting.11-transitions-preloading.horizontal_page_transition`

**Exact functional meaning:** Selects horizontal page transition and changes actual paging/scroll layout, snapping and progress calculation.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 428. Vertical Page Transition

**Specification ID:** `akari.setting.11-transitions-preloading.vertical_page_transition`

**Exact functional meaning:** Selects vertical page transition and changes actual paging/scroll layout, snapping and progress calculation.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 429. Translate Page Transition

**Specification ID:** `akari.setting.11-transitions-preloading.translate_page_transition`

**Exact functional meaning:** Controls translate page transition in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 430. Page Overlap Transition

**Specification ID:** `akari.setting.11-transitions-preloading.page_overlap_transition`

**Exact functional meaning:** Controls page overlap transition in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 431. In-Place Page Transition

**Specification ID:** `akari.setting.11-transitions-preloading.in_place_page_transition`

**Exact functional meaning:** Controls in-place page transition in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 432. Scale Page Transition

**Specification ID:** `akari.setting.11-transitions-preloading.scale_page_transition`

**Exact functional meaning:** Controls scale page transition in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 433. Slide Page Transition

**Specification ID:** `akari.setting.11-transitions-preloading.slide_page_transition`

**Exact functional meaning:** Controls slide page transition in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 434. Fade Page Transition

**Specification ID:** `akari.setting.11-transitions-preloading.fade_page_transition`

**Exact functional meaning:** Controls fade page transition in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 435. Page Transition Duration

**Specification ID:** `akari.setting.11-transitions-preloading.page_transition_duration`

**Exact functional meaning:** Controls page transition duration in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 436. Page Transition Speed

**Specification ID:** `akari.setting.11-transitions-preloading.page_transition_speed`

**Exact functional meaning:** Controls page transition speed in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 437. Page Transition Direction

**Specification ID:** `akari.setting.11-transitions-preloading.page_transition_direction`

**Exact functional meaning:** Controls page transition direction in the page transitions and preloading subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 438. Orientation-Specific Transitions

**Specification ID:** `akari.setting.11-transitions-preloading.orientation_specific_transitions`

**Exact functional meaning:** Controls orientation-specific transitions through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 439. Automatic Page Preloading

**Specification ID:** `akari.setting.11-transitions-preloading.automatic_page_preloading`

**Exact functional meaning:** Controls automatic page preloading in the bounded cache/performance pipeline with memory/concurrency limits and actual status.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 440. Next Page Preloading

**Specification ID:** `akari.setting.11-transitions-preloading.next_page_preloading`

**Exact functional meaning:** Controls next page preloading in the bounded cache/performance pipeline with memory/concurrency limits and actual status.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 441. Previous Page Preloading

**Specification ID:** `akari.setting.11-transitions-preloading.previous_page_preloading`

**Exact functional meaning:** Controls previous page preloading in the bounded cache/performance pipeline with memory/concurrency limits and actual status.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 442. Next Chapter Preloading

**Specification ID:** `akari.setting.11-transitions-preloading.next_chapter_preloading`

**Exact functional meaning:** Controls next chapter preloading in the bounded cache/performance pipeline with memory/concurrency limits and actual status.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 443. Chapter Preloading

**Specification ID:** `akari.setting.11-transitions-preloading.chapter_preloading`

**Exact functional meaning:** Controls chapter preloading in the bounded cache/performance pipeline with memory/concurrency limits and actual status.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 444. Preload Page Count

**Specification ID:** `akari.setting.11-transitions-preloading.preload_page_count`

**Exact functional meaning:** Controls preload page count in the bounded cache/performance pipeline with memory/concurrency limits and actual status.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 445. Preload Memory Limit

**Specification ID:** `akari.setting.11-transitions-preloading.preload_memory_limit`

**Exact functional meaning:** Controls preload memory limit in the bounded cache/performance pipeline with memory/concurrency limits and actual status.

**Where to find it:** Reader Settings drawer → Page Transitions & Loading; animation preview and bounded preload budget.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the pager/scroll transition controller and MangaPageCacheManager preloader with strict memory budgets. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.
