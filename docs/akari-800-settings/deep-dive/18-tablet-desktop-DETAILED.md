# Deep Functional Specification — Tablet and Desktop

**Catalog range:** 752-782    
**Detailed entries:** 31

These contracts define expected behavior. They are not evidence that every capability already exists. Inspect current Akari source, OS support and hardware before implementation.

## Shared rules
- Keep device/form-factor features separate from Manga content settings unless a reader-specific override is genuinely required.
- Provide visible navigation and global Settings Search deep links.
- Do not expose unsupported hardware capabilities as active.
- Reuse the existing settings schema/repositories; avoid a parallel preference system.
- Show a preview/diff before settings imports, restores, reset or overwrites.

## Detailed setting-by-setting contracts

### 752. Tablet Reading Layout

- **Specification ID:** `akari.setting.18-tablet-desktop.tablet_reading_layout`
- **What it does:** Choose a tablet-optimized reader layout with wider margins and optional spread presentation. UI: Settings → Devices & Layout; verify on a tablet-sized window.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 753. Foldable Screen Reading Layout

- **Specification ID:** `akari.setting.18-tablet-desktop.foldable_screen_reading_layout`
- **What it does:** Select the foldable layout behavior and hinge posture policy. Adapt on posture changes without placing content under the hinge.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 754. Dual-Screen Reading Layout

- **Specification ID:** `akari.setting.18-tablet-desktop.dual_screen_reading_layout`
- **What it does:** Configure content distribution across two displays/panels; show only when dual-display capability is detected.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 755. External Display Reading

- **Specification ID:** `akari.setting.18-tablet-desktop.external_display_reading`
- **What it does:** Choose whether and how a reader session can be presented on an external display; handle display connect/disconnect.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 756. Desktop Reading Layout

- **Specification ID:** `akari.setting.18-tablet-desktop.desktop_reading_layout`
- **What it does:** Use a pointer/keyboard-oriented wide layout when the app runs in a desktop window.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 757. Large Screen Optimization

- **Specification ID:** `akari.setting.18-tablet-desktop.large_screen_optimization`
- **What it does:** Enable responsive spacing, max content width and navigation changes for large windows.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 758. Split-Screen Reading

- **Specification ID:** `akari.setting.18-tablet-desktop.split_screen_reading`
- **What it does:** Keep the reader usable in Android multi-window; recompute viewport dimensions when resized.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 759. Multi-Window Reading

- **Specification ID:** `akari.setting.18-tablet-desktop.multi_window_reading`
- **What it does:** Configure coexistence of reader windows where the platform and app architecture support it.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 760. Picture-in-Picture Reader Controls

- **Specification ID:** `akari.setting.18-tablet-desktop.picture_in_picture_reader_controls`
- **What it does:** Configure compact PiP reader/player controls only for supported media and Android lifecycle states.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 761. Multiple Reader Windows

- **Specification ID:** `akari.setting.18-tablet-desktop.multiple_reader_windows`
- **What it does:** Open a second independent reader window only if the app supports multi-instance/window mode.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 762. Independent Reader Windows

- **Specification ID:** `akari.setting.18-tablet-desktop.independent_reader_windows`
- **What it does:** Keep state, progress and navigation isolated between reader instances.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 763. Independent Chapter Windows

- **Specification ID:** `akari.setting.18-tablet-desktop.independent_chapter_windows`
- **What it does:** Allow separate chapter contexts only if the reader/navigation architecture supports them.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 764. Reader Window Position

- **Specification ID:** `akari.setting.18-tablet-desktop.reader_window_position`
- **What it does:** Store/restore window placement where the host platform allows it; otherwise report unsupported.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 765. Reader Window Size

- **Specification ID:** `akari.setting.18-tablet-desktop.reader_window_size`
- **What it does:** Store/restore window dimensions within supported bounds.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 766. Reader Window Fullscreen

- **Specification ID:** `akari.setting.18-tablet-desktop.reader_window_fullscreen`
- **What it does:** Toggle the active reader window's fullscreen state without corrupting system bar state.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 767. Reader Window Persistence

- **Specification ID:** `akari.setting.18-tablet-desktop.reader_window_persistence`
- **What it does:** Restore eligible window/session state after process recreation using safe saved state.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 768. Multi-Monitor Support

- **Specification ID:** `akari.setting.18-tablet-desktop.multi_monitor_support`
- **What it does:** Detect available displays and route content only to supported displays.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 769. External Monitor Page Scaling

- **Specification ID:** `akari.setting.18-tablet-desktop.external_monitor_page_scaling`
- **What it does:** Recalculate page scale from the external viewport and density.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 770. Desktop Mouse Navigation

- **Specification ID:** `akari.setting.18-tablet-desktop.desktop_mouse_navigation`
- **What it does:** Map mouse buttons/wheel to the configured reader actions while the reader has focus.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 771. Desktop Keyboard Navigation

- **Specification ID:** `akari.setting.18-tablet-desktop.desktop_keyboard_navigation`
- **What it does:** Enable configured keyboard shortcuts and avoid stealing text-entry keys.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 772. Desktop Touch Navigation

- **Specification ID:** `akari.setting.18-tablet-desktop.desktop_touch_navigation`
- **What it does:** Keep touch interaction available on touch-enabled desktop hardware.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 773. Desktop Gamepad Navigation

- **Specification ID:** `akari.setting.18-tablet-desktop.desktop_gamepad_navigation`
- **What it does:** Map gamepad/D-pad actions only when a controller is connected and supported.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 774. Tablet Touch Navigation

- **Specification ID:** `akari.setting.18-tablet-desktop.tablet_touch_navigation`
- **What it does:** Use touch zones and swipe behavior optimized for tablet viewport dimensions.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 775. Tablet Stylus Navigation

- **Specification ID:** `akari.setting.18-tablet-desktop.tablet_stylus_navigation`
- **What it does:** Map stylus taps/hover/buttons only when the stylus API reports support.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 776. Landscape Tablet Layout

- **Specification ID:** `akari.setting.18-tablet-desktop.landscape_tablet_layout`
- **What it does:** Select a landscape-specific layout with appropriate page pairing and controls.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 777. Portrait Tablet Layout

- **Specification ID:** `akari.setting.18-tablet-desktop.portrait_tablet_layout`
- **What it does:** Select a portrait-specific layout while respecting width and hinge constraints.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 778. Foldable Hinge-Aware Layout

- **Specification ID:** `akari.setting.18-tablet-desktop.foldable_hinge_aware_layout`
- **What it does:** Exclude hinge/fold occlusion regions from content and hit testing.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Detect the current form factor/input/display and show capability state before allowing the user to choose a mode.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Check platform API and actual device capability. If unavailable, render a disabled row with a concise reason and do not claim support.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 779. Automatic Screen Size Adaptation

- **Specification ID:** `akari.setting.18-tablet-desktop.automatic_screen_size_adaptation`
- **What it does:** Select layout breakpoints from actual window size classes.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 780. Automatic Layout Adaptation

- **Specification ID:** `akari.setting.18-tablet-desktop.automatic_layout_adaptation`
- **What it does:** Recompose the layout when width/height/orientation changes without losing reader state.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 781. Automatic Control Adaptation

- **Specification ID:** `akari.setting.18-tablet-desktop.automatic_control_adaptation`
- **What it does:** Adjust toolbar and input affordances to available input methods and window size.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

### 782. Custom Reader Layout

- **Specification ID:** `akari.setting.18-tablet-desktop.custom_reader_layout`
- **What it does:** Provide a validated layout editor with preview, reset and safe fallback.
- **Where to open:** Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.. The exact row must also be reachable from global Settings Search. Selecting a result opens this editor directly.
- **How the user interacts:** Open Settings → Devices & Layout → Tablet/Desktop. Select a supported mode or adjust the bounded layout value; preview the responsive result before applying.
- **Runtime owner:** Connect to Compose adaptive/window-size layout layer, device capability detector, multi-window/display lifecycle and hardware input adapters. Apply to the real window/layout/input/profile layer; do not create a decorative toggle.
- **Availability:** Show only options that make sense for the current device/window. Keep the last compatible profile for devices where the feature is not available.
- **State and persistence:** Persist a validated device/profile preference at device scope where appropriate; preserve global defaults and narrower reader overrides without overwriting them.
- **Search:** Index exact label, ID, category, description and relevant Bengali/English synonyms. The result must deep-link to this setting and preserve Back navigation.
- **Verification:** Test the stated form factor/capability, configuration changes, resize/rotation/focus, save/reopen, unsupported state and process recreation. For import/restore/reset/migration, also test corrupt/old schema, conflict preview, cancellation and rollback. Record exact evidence.

## Category-wide acceptance
Verify all 31 entries are searchable, have a visible route, correct availability and a real runtime connection. No simulated multi-window, foldable or device feature is allowed.