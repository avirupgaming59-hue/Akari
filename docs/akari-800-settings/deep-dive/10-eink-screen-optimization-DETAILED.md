# Deep Functional Specification — E-Ink and Screen Optimization

**Catalog range:** 381-425    
**Detailed entries:** 45

These are implementation contracts, not evidence that the feature already exists. Inspect Akari source and connect to the actual domain owner.

## Shared category rules
- Every setting is reachable through a visible labelled route and global Settings Search.
- Use appropriate controls and action feedback; do not make every item a toggle.
- Preserve media artwork and source files; display transformations are non-destructive.
- Do not invent platform/hardware capabilities, dependencies or test results.
- Reuse existing settings persistence/managers; do not create a second source of truth.

## Detailed setting-by-setting contracts

## 381. E-Ink Display Mode

**Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_display_mode`

**Exact functional meaning:** Controls an E-Ink-specific or E-Ink-inspired behavior. Detect genuine hardware before exposing physical refresh/flash actions; do not simulate hardware waveform refresh on OLED/LCD.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 382. E-Ink Refresh Flash

**Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_refresh_flash`

**Exact functional meaning:** Controls an E-Ink-specific or E-Ink-inspired behavior. Detect genuine hardware before exposing physical refresh/flash actions; do not simulate hardware waveform refresh on OLED/LCD.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 383. E-Ink Refresh Frequency

**Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_refresh_frequency`

**Exact functional meaning:** Controls an E-Ink-specific or E-Ink-inspired behavior. Detect genuine hardware before exposing physical refresh/flash actions; do not simulate hardware waveform refresh on OLED/LCD.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 384. E-Ink Full Refresh

**Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_full_refresh`

**Exact functional meaning:** Controls an E-Ink-specific or E-Ink-inspired behavior. Detect genuine hardware before exposing physical refresh/flash actions; do not simulate hardware waveform refresh on OLED/LCD.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 385. E-Ink Partial Refresh

**Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_partial_refresh`

**Exact functional meaning:** Controls an E-Ink-specific or E-Ink-inspired behavior. Detect genuine hardware before exposing physical refresh/flash actions; do not simulate hardware waveform refresh on OLED/LCD.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 386. E-Ink Ghosting Reduction

**Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_ghosting_reduction`

**Exact functional meaning:** Controls an E-Ink-specific or E-Ink-inspired behavior. Detect genuine hardware before exposing physical refresh/flash actions; do not simulate hardware waveform refresh on OLED/LCD.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 387. E-Ink Grayscale Optimization

**Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_grayscale_optimization`

**Exact functional meaning:** Applies a non-destructive display-time color transform to decoded content. Never overwrite source files or alter unrelated app artwork.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 388. E-Ink Contrast Optimization

**Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_contrast_optimization`

**Exact functional meaning:** Controls an E-Ink-specific or E-Ink-inspired behavior. Detect genuine hardware before exposing physical refresh/flash actions; do not simulate hardware waveform refresh on OLED/LCD.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 389. E-Ink Animation Reduction

**Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_animation_reduction`

**Exact functional meaning:** Controls an E-Ink-specific or E-Ink-inspired behavior. Detect genuine hardware before exposing physical refresh/flash actions; do not simulate hardware waveform refresh on OLED/LCD.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 390. E-Ink Page Transition Optimization

**Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_page_transition_optimization`

**Exact functional meaning:** Controls an E-Ink-specific or E-Ink-inspired behavior. Detect genuine hardware before exposing physical refresh/flash actions; do not simulate hardware waveform refresh on OLED/LCD.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 391. E-Ink Battery Optimization

**Specification ID:** `akari.setting.10-eink-screen-optimization.e_ink_battery_optimization`

**Exact functional meaning:** Controls an E-Ink-specific or E-Ink-inspired behavior. Detect genuine hardware before exposing physical refresh/flash actions; do not simulate hardware waveform refresh on OLED/LCD.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 392. LCD Display Optimization

**Specification ID:** `akari.setting.10-eink-screen-optimization.lcd_display_optimization`

**Exact functional meaning:** Controls lcd display optimization through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 393. OLED Display Optimization

**Specification ID:** `akari.setting.10-eink-screen-optimization.oled_display_optimization`

**Exact functional meaning:** Controls oled display optimization through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 394. AMOLED Black Mode

**Specification ID:** `akari.setting.10-eink-screen-optimization.amoled_black_mode`

**Exact functional meaning:** Applies a true black app/reader surface where requested and supported. Keep content artwork unchanged unless a separate image filter is enabled.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 395. Display Refresh Rate Control

**Specification ID:** `akari.setting.10-eink-screen-optimization.display_refresh_rate_control`

**Exact functional meaning:** Controls display refresh rate control through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 396. Screen Rotation Control

**Specification ID:** `akari.setting.10-eink-screen-optimization.screen_rotation_control`

**Exact functional meaning:** Controls screen rotation control through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 397. Automatic Screen Rotation

**Specification ID:** `akari.setting.10-eink-screen-optimization.automatic_screen_rotation`

**Exact functional meaning:** Controls automatic screen rotation through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 398. Portrait Orientation Lock

**Specification ID:** `akari.setting.10-eink-screen-optimization.portrait_orientation_lock`

**Exact functional meaning:** Controls portrait orientation lock through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 399. Landscape Orientation Lock

**Specification ID:** `akari.setting.10-eink-screen-optimization.landscape_orientation_lock`

**Exact functional meaning:** Controls landscape orientation lock through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 400. Reverse Portrait Orientation

**Specification ID:** `akari.setting.10-eink-screen-optimization.reverse_portrait_orientation`

**Exact functional meaning:** Controls reverse portrait orientation through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 401. Reverse Landscape Orientation

**Specification ID:** `akari.setting.10-eink-screen-optimization.reverse_landscape_orientation`

**Exact functional meaning:** Controls reverse landscape orientation through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 402. Sensor-Based Rotation

**Specification ID:** `akari.setting.10-eink-screen-optimization.sensor_based_rotation`

**Exact functional meaning:** Controls sensor-based rotation in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 403. Orientation-Based Page Layout

**Specification ID:** `akari.setting.10-eink-screen-optimization.orientation_based_page_layout`

**Exact functional meaning:** Controls orientation-based page layout through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 404. Orientation-Based Page Scaling

**Specification ID:** `akari.setting.10-eink-screen-optimization.orientation_based_page_scaling`

**Exact functional meaning:** Controls orientation-based page scaling through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 405. Orientation-Based Zoom

**Specification ID:** `akari.setting.10-eink-screen-optimization.orientation_based_zoom`

**Exact functional meaning:** Controls orientation-based zoom in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 406. Orientation-Based Reading Profile

**Specification ID:** `akari.setting.10-eink-screen-optimization.orientation_based_reading_profile`

**Exact functional meaning:** Controls orientation-based reading profile through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 407. Edge-to-Edge Reading

**Specification ID:** `akari.setting.10-eink-screen-optimization.edge_to_edge_reading`

**Exact functional meaning:** Configures edge-to-edge reading in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 408. Camera Cutout Reading

**Specification ID:** `akari.setting.10-eink-screen-optimization.camera_cutout_reading`

**Exact functional meaning:** Controls camera cutout reading through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 409. Notch Area Display

**Specification ID:** `akari.setting.10-eink-screen-optimization.notch_area_display`

**Exact functional meaning:** Controls notch area display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 410. Safe Area Management

**Specification ID:** `akari.setting.10-eink-screen-optimization.safe_area_management`

**Exact functional meaning:** Controls safe area management in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 411. Keep Screen Awake

**Specification ID:** `akari.setting.10-eink-screen-optimization.keep_screen_awake`

**Exact functional meaning:** Controls keep screen awake through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 412. Automatic Screen Sleep

**Specification ID:** `akari.setting.10-eink-screen-optimization.automatic_screen_sleep`

**Exact functional meaning:** Controls automatic screen sleep through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 413. Screen Timeout Control

**Specification ID:** `akari.setting.10-eink-screen-optimization.screen_timeout_control`

**Exact functional meaning:** Controls screen timeout control through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 414. Screen Wake Lock

**Specification ID:** `akari.setting.10-eink-screen-optimization.screen_wake_lock`

**Exact functional meaning:** Controls screen wake lock through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 415. Prevent Accidental Screen Touches

**Specification ID:** `akari.setting.10-eink-screen-optimization.prevent_accidental_screen_touches`

**Exact functional meaning:** Controls prevent accidental screen touches through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 416. Prevent Accidental Page Turns

**Specification ID:** `akari.setting.10-eink-screen-optimization.prevent_accidental_page_turns`

**Exact functional meaning:** Controls prevent accidental page turns in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 417. Disable Zoom-Out

**Specification ID:** `akari.setting.10-eink-screen-optimization.disable_zoom_out`

**Exact functional meaning:** Controls disable zoom-out in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 418. Disable Page Animations

**Specification ID:** `akari.setting.10-eink-screen-optimization.disable_page_animations`

**Exact functional meaning:** Controls disable page animations in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 419. Disable Scroll Animations

**Specification ID:** `akari.setting.10-eink-screen-optimization.disable_scroll_animations`

**Exact functional meaning:** Controls disable scroll animations in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 420. Disable Reader Gestures

**Specification ID:** `akari.setting.10-eink-screen-optimization.disable_reader_gestures`

**Exact functional meaning:** Configures disable reader gestures in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 421. Disable Touch Navigation

**Specification ID:** `akari.setting.10-eink-screen-optimization.disable_touch_navigation`

**Exact functional meaning:** Controls disable touch navigation in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 422. Disable Swipe Navigation

**Specification ID:** `akari.setting.10-eink-screen-optimization.disable_swipe_navigation`

**Exact functional meaning:** Configures disable swipe navigation in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 423. Disable Double Tap

**Specification ID:** `akari.setting.10-eink-screen-optimization.disable_double_tap`

**Exact functional meaning:** Configures disable double tap in the gesture resolver without conflicts with scroll, zoom-pan or Android Back.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 424. Disable Pinch Zoom

**Specification ID:** `akari.setting.10-eink-screen-optimization.disable_pinch_zoom`

**Exact functional meaning:** Controls disable pinch zoom in viewport transforms/panel navigation; clamp pan bounds and preserve focal point.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 425. Disable Page Transitions

**Specification ID:** `akari.setting.10-eink-screen-optimization.disable_page_transitions`

**Exact functional meaning:** Controls disable page transitions in the e-ink and screen optimization subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Display → E-Ink & Screen Optimization; physical refresh options only on genuine E-Ink hardware.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Page Transitions & Loading. Select an animation and use the preview; change preload count/budget and show the estimated memory impact before applying.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to EInkHardwareDetector, display/window capability adapters, system-bar controller and reduced-motion renderer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.
