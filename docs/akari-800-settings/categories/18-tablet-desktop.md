# Tablet and Desktop

**Catalog range:** 752-782  
**Entries:** 31

## Access and behavior
Open Settings → Devices & Layout → Tablet/Desktop. Layout adaptation should happen automatically when window size, orientation, fold state, keyboard, mouse or external display changes. Hardware-only controls must be shown only when supported. Reader hardware-input settings remain accessible from the active reader's Hardware Input panel.

For every item below, preserve the exact setting label, use the correct control (choice for layout/mode, switch for supported feature availability, action for window open/close, slider or numeric control for dimensions), persist at device/profile scope where appropriate, and verify on the actual supported configuration. Never expose controls that the current Android device cannot use as if they were active.

1. **Tablet Reading Layout** — Choose a tablet-optimized reader layout with wider margins and optional spread presentation. UI: Settings → Devices & Layout; verify on a tablet-sized window.
2. **Foldable Screen Reading Layout** — Select the foldable layout behavior and hinge posture policy. Adapt on posture changes without placing content under the hinge.
3. **Dual-Screen Reading Layout** — Configure content distribution across two displays/panels; show only when dual-display capability is detected.
4. **External Display Reading** — Choose whether and how a reader session can be presented on an external display; handle display connect/disconnect.
5. **Desktop Reading Layout** — Use a pointer/keyboard-oriented wide layout when the app runs in a desktop window.
6. **Large Screen Optimization** — Enable responsive spacing, max content width and navigation changes for large windows.
7. **Split-Screen Reading** — Keep the reader usable in Android multi-window; recompute viewport dimensions when resized.
8. **Multi-Window Reading** — Configure coexistence of reader windows where the platform and app architecture support it.
9. **Picture-in-Picture Reader Controls** — Configure compact PiP reader/player controls only for supported media and Android lifecycle states.
10. **Multiple Reader Windows** — Open a second independent reader window only if the app supports multi-instance/window mode.
11. **Independent Reader Windows** — Keep state, progress and navigation isolated between reader instances.
12. **Independent Chapter Windows** — Allow separate chapter contexts only if the reader/navigation architecture supports them.
13. **Reader Window Position** — Store/restore window placement where the host platform allows it; otherwise report unsupported.
14. **Reader Window Size** — Store/restore window dimensions within supported bounds.
15. **Reader Window Fullscreen** — Toggle the active reader window's fullscreen state without corrupting system bar state.
16. **Reader Window Persistence** — Restore eligible window/session state after process recreation using safe saved state.
17. **Multi-Monitor Support** — Detect available displays and route content only to supported displays.
18. **External Monitor Page Scaling** — Recalculate page scale from the external viewport and density.
19. **Desktop Mouse Navigation** — Map mouse buttons/wheel to the configured reader actions while the reader has focus.
20. **Desktop Keyboard Navigation** — Enable configured keyboard shortcuts and avoid stealing text-entry keys.
21. **Desktop Touch Navigation** — Keep touch interaction available on touch-enabled desktop hardware.
22. **Desktop Gamepad Navigation** — Map gamepad/D-pad actions only when a controller is connected and supported.
23. **Tablet Touch Navigation** — Use touch zones and swipe behavior optimized for tablet viewport dimensions.
24. **Tablet Stylus Navigation** — Map stylus taps/hover/buttons only when the stylus API reports support.
25. **Landscape Tablet Layout** — Select a landscape-specific layout with appropriate page pairing and controls.
26. **Portrait Tablet Layout** — Select a portrait-specific layout while respecting width and hinge constraints.
27. **Foldable Hinge-Aware Layout** — Exclude hinge/fold occlusion regions from content and hit testing.
28. **Automatic Screen Size Adaptation** — Select layout breakpoints from actual window size classes.
29. **Automatic Layout Adaptation** — Recompose the layout when width/height/orientation changes without losing reader state.
30. **Automatic Control Adaptation** — Adjust toolbar and input affordances to available input methods and window size.
31. **Custom Reader Layout** — Provide a validated layout editor with preview, reset and safe fallback.

## Shared editor rules
Each item must appear in Settings Search using exact name, ID, category, explanation and Bengali/English synonyms. Search result opens the exact editor. Show unavailable hardware states explicitly. Test window resize, rotation, configuration change, focus, process recreation and back navigation.