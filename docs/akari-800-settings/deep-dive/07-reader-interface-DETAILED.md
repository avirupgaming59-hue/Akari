# Deep Functional Specification — Reader Interface

**Catalog range:** 247-278    
**Detailed entries:** 32

These are implementation contracts, not evidence that the feature already exists. Inspect Akari source and connect to the actual domain owner.

## Shared category rules
- Every setting is reachable through a visible labelled route and global Settings Search.
- Use appropriate controls and action feedback; do not make every item a toggle.
- Preserve media artwork and source files; display transformations are non-destructive.
- Do not invent platform/hardware capabilities, dependencies or test results.
- Reuse existing settings persistence/managers; do not create a second source of truth.

## Detailed setting-by-setting contracts

## 247. Configurable Action Bar

**Specification ID:** `akari.setting.07-reader-interface.configurable_action_bar`

**Exact functional meaning:** Controls configurable action bar in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 248. Custom Reader Toolbar

**Specification ID:** `akari.setting.07-reader-interface.custom_reader_toolbar`

**Exact functional meaning:** Controls custom reader toolbar in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 249. Reader Toolbar Position

**Specification ID:** `akari.setting.07-reader-interface.reader_toolbar_position`

**Exact functional meaning:** Controls reader toolbar position in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 250. Reader Toolbar Visibility

**Specification ID:** `akari.setting.07-reader-interface.reader_toolbar_visibility`

**Exact functional meaning:** Controls reader toolbar visibility in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 251. Reader Toolbar Auto-Hide

**Specification ID:** `akari.setting.07-reader-interface.reader_toolbar_auto_hide`

**Exact functional meaning:** Changes reader chrome visibility/immersive state. Preserve window/system-bar state and restore it when leaving the reader, including on lifecycle interruption.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 252. Reader Menu Auto-Close

**Specification ID:** `akari.setting.07-reader-interface.reader_menu_auto_close`

**Exact functional meaning:** Controls reader menu auto-close in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 253. Reader Menu Hide Sensitivity

**Specification ID:** `akari.setting.07-reader-interface.reader_menu_hide_sensitivity`

**Exact functional meaning:** Controls reader menu hide sensitivity in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 254. Reader Menu Transparency

**Specification ID:** `akari.setting.07-reader-interface.reader_menu_transparency`

**Exact functional meaning:** Sets the alpha of the selected reader chrome/overlay surface only; ensure text and controls remain accessible at the chosen value.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 255. Reader Menu Animation

**Specification ID:** `akari.setting.07-reader-interface.reader_menu_animation`

**Exact functional meaning:** Controls reader menu animation in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 256. Reader Overlay Position

**Specification ID:** `akari.setting.07-reader-interface.reader_overlay_position`

**Exact functional meaning:** Controls reader overlay position in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 257. Reader Overlay Customization

**Specification ID:** `akari.setting.07-reader-interface.reader_overlay_customization`

**Exact functional meaning:** Controls reader overlay customization in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 258. Reader Fullscreen Mode

**Specification ID:** `akari.setting.07-reader-interface.reader_fullscreen_mode`

**Exact functional meaning:** Changes reader chrome visibility/immersive state. Preserve window/system-bar state and restore it when leaving the reader, including on lifecycle interruption.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Display → E-Ink & Screen Optimization. Show capability detection first; hardware-specific actions appear only when supported. Use a preview for software rendering options.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 259. Immersive Reading Mode

**Specification ID:** `akari.setting.07-reader-interface.immersive_reading_mode`

**Exact functional meaning:** Changes reader chrome visibility/immersive state. Preserve window/system-bar state and restore it when leaving the reader, including on lifecycle interruption.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 260. Hide Status Bar

**Specification ID:** `akari.setting.07-reader-interface.hide_status_bar`

**Exact functional meaning:** Changes reader chrome visibility/immersive state. Preserve window/system-bar state and restore it when leaving the reader, including on lifecycle interruption.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 261. Hide Navigation Bar

**Specification ID:** `akari.setting.07-reader-interface.hide_navigation_bar`

**Exact functional meaning:** Changes reader chrome visibility/immersive state. Preserve window/system-bar state and restore it when leaving the reader, including on lifecycle interruption.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 262. Hide Reader Controls

**Specification ID:** `akari.setting.07-reader-interface.hide_reader_controls`

**Exact functional meaning:** Controls hide reader controls in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 263. Hide Page Information

**Specification ID:** `akari.setting.07-reader-interface.hide_page_information`

**Exact functional meaning:** Controls hide page information in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 264. Hide Page Number

**Specification ID:** `akari.setting.07-reader-interface.hide_page_number`

**Exact functional meaning:** Controls hide page number in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 265. Hide Reading Progress

**Specification ID:** `akari.setting.07-reader-interface.hide_reading_progress`

**Exact functional meaning:** Records or presents hide reading progress from actual reading-session events and durable progress data.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 266. Hide Chapter Information

**Specification ID:** `akari.setting.07-reader-interface.hide_chapter_information`

**Exact functional meaning:** Controls hide chapter information in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 267. Hide Thumbnails

**Specification ID:** `akari.setting.07-reader-interface.hide_thumbnails`

**Exact functional meaning:** Controls hide thumbnails in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 268. Show Thumbnails

**Specification ID:** `akari.setting.07-reader-interface.show_thumbnails`

**Exact functional meaning:** Controls show thumbnails in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 269. Thumbnail Size

**Specification ID:** `akari.setting.07-reader-interface.thumbnail_size`

**Exact functional meaning:** Controls thumbnail size in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 270. Thumbnail Position

**Specification ID:** `akari.setting.07-reader-interface.thumbnail_position`

**Exact functional meaning:** Controls thumbnail position in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 271. Thumbnail Preview

**Specification ID:** `akari.setting.07-reader-interface.thumbnail_preview`

**Exact functional meaning:** Controls thumbnail preview in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 272. Thumbnail Navigation

**Specification ID:** `akari.setting.07-reader-interface.thumbnail_navigation`

**Exact functional meaning:** Controls thumbnail navigation in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 273. Page Information Overlay

**Specification ID:** `akari.setting.07-reader-interface.page_information_overlay`

**Exact functional meaning:** Controls page information overlay in the reader interface subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open the active reader's visible More/overflow → Reader Interface. Select the toolbar/overlay element in the live preview, change visibility/position/order, and confirm the result on the reader canvas.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 274. Page Dimensions Display

**Specification ID:** `akari.setting.07-reader-interface.page_dimensions_display`

**Exact functional meaning:** Controls page dimensions display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 275. Image Resolution Display

**Specification ID:** `akari.setting.07-reader-interface.image_resolution_display`

**Exact functional meaning:** Controls image resolution display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 276. Image File Information

**Specification ID:** `akari.setting.07-reader-interface.image_file_information`

**Exact functional meaning:** Controls image file information in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 277. Image Format Display

**Specification ID:** `akari.setting.07-reader-interface.image_format_display`

**Exact functional meaning:** Controls image format display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 278. Image Metadata Display

**Specification ID:** `akari.setting.07-reader-interface.image_metadata_display`

**Exact functional meaning:** Controls image metadata display through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.

**Where to find it:** Inside each reader → More/overflow → Reader Interface; Manga also uses the existing bottom Reader Settings drawer.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to the Compose reader chrome/toolbar state, WindowInsetsControllerCompat where appropriate, the reader overlay and ReaderSettingsDrawer. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.
