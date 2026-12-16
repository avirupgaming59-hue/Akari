package akari.core.media.catalog

import akari.core.media.catalog.ReaderDrawerCategory as Cat
import akari.core.media.catalog.ReaderImplementationStatus as Impl
import akari.core.media.catalog.ReaderSettingControlType as Ctrl

internal object CatalogPart2ZoomInputAndUi {

    fun entries(): List<ReaderSettingEntry> = cat5Zoom() + cat6Inputs() + cat7Interface() + cat8Display()

    // CATEGORY 05: Zoom and Magnification (163-222 = 60 Settings)
    private fun cat5Zoom(): List<ReaderSettingEntry> = listOf(
        // A. Double-Tap & Pinch Zoom (15)
        entry(163, "Double-Tap to Zoom", "Quickly zoom in or reset scale on double tap.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.TOGGLE, "double_tap_zoom", Impl.IMPLEMENTED_AND_TESTED, default = "true", synonyms = listOf("ডাবল ট্যাপ জুম", "zoom"), editor = ReaderDedicatedEditorType.GUIDED_VIEW),
        entry(164, "Double-Tap Target Zoom Scale", "Scale multiplier reached on double tap.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.SLIDER, "double_tap_scale", Impl.IMPLEMENTED_AND_TESTED, default = "2.2", min = 1.5f, max = 4.0f, step = 0.1f, unit = "x", editor = ReaderDedicatedEditorType.GUIDED_VIEW),
        entry(165, "Pinch-to-Zoom Sensitivity", "Responsiveness multiplier for two-finger pinch.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.SLIDER, "zoom_sensitivity", Impl.IMPLEMENTED_AND_TESTED, default = "1.0", min = 0.5f, max = 2.0f, step = 0.1f, unit = "x", editor = ReaderDedicatedEditorType.GUIDED_VIEW),
        entry(166, "Maximum Zoom Scale Limit", "Upper pinch zoom magnification ceiling.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.SLIDER, "max_zoom_scale", Impl.IMPLEMENTED_AND_TESTED, default = "5.0", min = 2.0f, max = 8.0f, step = 0.5f, unit = "x", editor = ReaderDedicatedEditorType.GUIDED_VIEW),
        entry(167, "Minimum Zoom Scale Floor", "Minimum zoom out scale before snap back.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.SLIDER, "custom_167", Impl.IMPLEMENTED_AND_TESTED, default = "1.0", min = 0.5f, max = 1.0f, step = 0.1f, unit = "x"),
        entry(168, "Double-Tap Zoom Behavior Mode", "Toggle 1x/2.2x, 3-step cycle, or Smart Panel zoom.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.CHOICE, "custom_168", Impl.PARTIALLY_IMPLEMENTED, listOf("Toggle", "2-Step Cycle", "Smart Focus"), "Toggle"),
        entry(169, "Double-Tap Zoom Animation Speed", "Duration of animated double-tap transition.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.CHOICE, "custom_169", Impl.IMPLEMENTED_AND_TESTED, listOf("Fast", "Normal", "Slow", "Instant"), "Normal"),
        entry(170, "Quick Zoom (Double-Tap and Drag)", "Double-tap then hold and slide vertically to zoom.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.TOGGLE, "custom_170", Impl.UI_ONLY, default = "false"),
        entry(171, "Pinch Center Anchor Mode", "Keep focal point steady under pinch midpoint.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.TOGGLE, "custom_171", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(172, "Enable Pinch Zoom in Webtoon Mode", "Allow zooming inside continuous Webtoon strips.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.TOGGLE, "custom_172", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(173, "Sync Pinch Zoom Across Webtoon Strips", "Maintain zoom factor across stacked pages.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.TOGGLE, "custom_173", Impl.UI_ONLY, default = "false"),
        entry(174, "Snap Back When Zoom < 1.05x", "Cleanly snap tiny pinch residue back to 1.0x.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.TOGGLE, "custom_174", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(175, "Hold-to-Magnify Loupe Window", "Show circular 3x loupe under held fingertip.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.TOGGLE, "custom_175", Impl.NOT_IMPLEMENTED, default = "false"),
        entry(176, "Reset Zoom on Page Turn", "Return zoom scale to 1.0x when advancing page.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.TOGGLE, "custom_176", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(177, "Preserve Custom Zoom Across Pages", "Carry zoom multiplier forward while reading.", Cat.ZOOM_AND_MAGNIFICATION, "Double-Tap & Pinch Zoom", Ctrl.TOGGLE, "custom_177", Impl.UI_ONLY, default = "false"),

        // B. Zoom Anchor & Panning (15)
        entry(178, "Zoom Start Position", "Initial horizontal anchor when opening/zooming.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.CHOICE, "zoom_start", Impl.IMPLEMENTED_AND_TESTED, listOf("Auto", "Center", "Left", "Right"), "Auto"),
        entry(179, "Show Floating Zoom Controls Overlay", "Display +/- zoom buttons on canvas corner.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.TOGGLE, "show_zoom_controls", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(180, "Show Zoom Percentage Indicator", "Show current zoom % pill when zoomed above 105%.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.TOGGLE, "show_zoom_pct", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(181, "Pan Boundary Clamping Mode", "Prevent dragging page off-screen beyond edge.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.TOGGLE, "custom_181", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(182, "Pan Momentum & Friction", "Enable inertial glide after releasing pan drag.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.TOGGLE, "custom_182", Impl.UI_ONLY, default = "false"),
        entry(183, "Horizontal Pan Resistance", "Damping before panning triggers next page turn.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.SLIDER, "custom_183", Impl.UI_ONLY, default = "50", min = 0f, max = 100f, step = 5f, unit = "%"),
        entry(184, "Vertical Pan Lock on Single Axis", "Lock diagonal jitter while panning zoomed scans.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.TOGGLE, "custom_184", Impl.UI_ONLY, default = "false"),
        entry(185, "RTL Auto-Start at Top Right Corner", "Start wide zoomed spreads at top-right panel.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.TOGGLE, "custom_185", Impl.PARTIALLY_IMPLEMENTED, default = "true"),
        entry(186, "LTR Auto-Start at Top Left Corner", "Start wide zoomed spreads at top-left panel.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.TOGGLE, "custom_186", Impl.PARTIALLY_IMPLEMENTED, default = "true"),
        entry(187, "Show Mini-Map Navigator While Zoomed", "Display viewport rectangle thumbnail in corner.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.TOGGLE, "custom_187", Impl.NOT_IMPLEMENTED, default = "false"),
        entry(188, "Auto-Reset Pan on Double-Tap Reset", "Clear translation offset cleanly back to Origin.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.TOGGLE, "custom_188", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(189, "Hide Zoom Badge While Idle", "Fade out % badge 1.5s after zoom stops.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.TOGGLE, "custom_189", Impl.UI_ONLY, default = "false"),
        entry(190, "Overlay Zoom Step Increment", "Zoom step per tap on +/- overlay buttons.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.SLIDER, "custom_190", Impl.IMPLEMENTED_AND_TESTED, default = "0.5", min = 0.2f, max = 1.5f, step = 0.1f, unit = "x"),
        entry(191, "Overlay Zoom Buttons Corner", "Anchor corner for +/- overlay controls.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.CHOICE, "custom_191", Impl.UI_ONLY, listOf("Bottom Right", "Bottom Left", "Top Right"), "Bottom Right"),
        entry(192, "Zoom Control Accessibility Labels", "Verbose TalkBack labels for zoom % updates.", Cat.ZOOM_AND_MAGNIFICATION, "Zoom Anchor & Panning", Ctrl.TOGGLE, "custom_192", Impl.IMPLEMENTED_AND_TESTED, default = "true"),

        // C. Guided View & Panel Focus (15)
        entry(193, "Enable Guided Panel View Mode", "Step panel-by-panel with smooth focus framing.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.TOGGLE, "guided_view", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "false", synonyms = listOf("গাইডেড ভিউ", "panel view"), editor = ReaderDedicatedEditorType.GUIDED_VIEW),
        entry(194, "Guided View Grid Division Mode", "Split page panels into 2x2 or 3-row comic cells.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.CHOICE, "custom_194", Impl.UI_ONLY, listOf("2x2 Quadrants", "2-Half Split", "Top-Mid-Bot"), "2x2 Quadrants"),
        entry(195, "Show Full Page Before Guided Panels", "Pause on full-page overview before stepping panels.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.TOGGLE, "custom_195", Impl.UI_ONLY, default = "true"),
        entry(196, "Show Full Page After Guided Panels", "Show full page summary before advancing page.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.TOGGLE, "custom_196", Impl.UI_ONLY, default = "false"),
        entry(197, "Guided Panel Transition Speed", "Animation milliseconds between panels.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.SLIDER, "custom_197", Impl.UI_ONLY, default = "240", min = 0f, max = 500f, step = 40f, unit = "ms"),
        entry(198, "Dim Surrounding Area in Guided View", "Apply subtle backdrop dim outside active panel.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.TOGGLE, "custom_198", Impl.UI_ONLY, default = "true"),
        entry(199, "Guided View Margin Breathing Room", "Extra padding kept around detected panel crop.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.SLIDER, "custom_199", Impl.UI_ONLY, default = "12", min = 0f, max = 32f, step = 4f, unit = "dp"),
        entry(200, "Guided View Traversal Order", "Order panel steps RTL manga or LTR comic.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.CHOICE, "custom_200", Impl.PARTIALLY_IMPLEMENTED, listOf("Follow Reading Mode", "RTL", "LTR"), "Follow Reading Mode"),
        entry(201, "Gutter White Threshold for Panel Split", "Brightness threshold to detect comic gutters.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.SLIDER, "custom_201", Impl.UI_ONLY, default = "235", min = 180f, max = 252f, step = 4f),
        entry(202, "Detect Dark-Background Gutters", "Support black comic gutters in horror/webtoon.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.TOGGLE, "custom_202", Impl.UI_ONLY, default = "true"),
        entry(203, "Include Bleed Panels Without Borders", "Preserve edge-to-edge full-bleed comic panels.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.TOGGLE, "custom_203", Impl.UI_ONLY, default = "true"),
        entry(204, "Minimum Guided Panel Size Filter", "Ignore tiny artifacts smaller than % of page.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.SLIDER, "custom_204", Impl.UI_ONLY, default = "8", min = 3f, max = 25f, step = 1f, unit = "%"),
        entry(205, "Exit Guided View on Pinch Out", "Drop cleanly back to full page when pinching out.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.TOGGLE, "custom_205", Impl.UI_ONLY, default = "true"),
        entry(206, "Guided View Bubble Priority Boost", "Expand panel bounds if speech tail overflows.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.TOGGLE, "custom_206", Impl.NOT_IMPLEMENTED, default = "false"),
        entry(207, "Open Guided View Configuration Editor", "Preview Guided View framing and zoom stops.", Cat.ZOOM_AND_MAGNIFICATION, "Guided View & Panel Focus", Ctrl.EDITOR_ACTION, "custom_207", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "Launch Editor", editor = ReaderDedicatedEditorType.GUIDED_VIEW),

        // D. Magnification Presets & Rendering Quality (15)
        entry(208, "Preset Zoom Level 1 (Quick Text)", "Target scale for first quick magnification preset.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.SLIDER, "custom_208", Impl.UI_ONLY, default = "1.75", min = 1.25f, max = 3.0f, step = 0.25f, unit = "x"),
        entry(209, "Preset Zoom Level 2 (Fine Detail)", "Target scale for second quick magnification preset.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.SLIDER, "custom_209", Impl.UI_ONLY, default = "3.0", min = 2.0f, max = 5.0f, step = 0.25f, unit = "x"),
        entry(210, "Subsampling Scale Filter Mode", "Bilinear vs crisp nearest filtering when zoomed.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.CHOICE, "custom_210", Impl.UI_ONLY, listOf("Smooth Bilinear", "Crisp Sharp"), "Smooth Bilinear"),
        entry(211, "Re-Decode High-Res Tile on Deep Zoom", "Bypass inSampleSize downsample above 2.5x zoom.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.TOGGLE, "custom_211", Impl.UI_ONLY, default = "false"),
        entry(212, "Deep Zoom Tile Budget Limit", "Maximum decoded tile buffer in MB.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.SLIDER, "custom_212", Impl.UI_ONLY, default = "24", min = 8f, max = 64f, step = 4f, unit = "MB"),
        entry(213, "Suppress Zoom Animation on Low RAM", "Use instant snap zoom when device RAM is low.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.TOGGLE, "custom_213", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(214, "Disable Double-Tap Zoom in Webtoon", "Avoid accidental zooms while fast-tapping webtoon.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.TOGGLE, "custom_214", Impl.UI_ONLY, default = "false"),
        entry(215, "Clamp Pan Against Cutout Safe Area", "Keep zoomed text clear of display notches.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.TOGGLE, "custom_215", Impl.UI_ONLY, default = "false"),
        entry(216, "Double-Tap Pan Focus Strength", "How aggressively double-tap centers tapped point.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.SLIDER, "custom_216", Impl.IMPLEMENTED_AND_TESTED, default = "0.45", min = 0.1f, max = 1.0f, step = 0.05f),
        entry(217, "Allow Over-Zoom Elastic Bounce", "Allow brief stretch past maxZoomScale on pinch.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.TOGGLE, "custom_217", Impl.UI_ONLY, default = "false"),
        entry(218, "Zoom Lock Toggle Across Session", "Pin zoom scale until manually toggled off.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.TOGGLE, "custom_218", Impl.UI_ONLY, default = "false"),
        entry(219, "Show Magnification Level in Info Bar", "Append zoom % inside bottom floating pill.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.TOGGLE, "custom_219", Impl.UI_ONLY, default = "false"),
        entry(220, "Two-Finger Scroll Pan Multiplier", "Speed of two-finger pan inside Spread view.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.SLIDER, "custom_220", Impl.UI_ONLY, default = "1.0", min = 0.5f, max = 2.0f, step = 0.1f, unit = "x"),
        entry(221, "Pinch Threshold Deadzone", "Minimum finger delta before pinch activates.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.SLIDER, "custom_221", Impl.UI_ONLY, default = "6", min = 2f, max = 20f, step = 2f, unit = "dp"),
        entry(222, "Zoom Reset via Long-Press Corner", "Reset zoom to 1.0x when holding % indicator.", Cat.ZOOM_AND_MAGNIFICATION, "Presets & Render Quality", Ctrl.TOGGLE, "custom_222", Impl.UI_ONLY, default = "true"),
    )

    // CATEGORY 06: Keyboard, Mouse and Controller (223-246 = 24 Settings)
    private fun cat6Inputs(): List<ReaderSettingEntry> = listOf(
        // A. Keyboard Shortcuts & Hardware Keys (10)
        entry(223, "Hardware Keyboard & Wheel Navigation", "Navigate with Arrow keys, Space, PageUp/Down & wheel.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Keyboard Shortcuts", Ctrl.TOGGLE, "keyboard_wheel", Impl.IMPLEMENTED_AND_TESTED, default = "true", synonyms = listOf("কীবোর্ড", "keyboard")),
        entry(224, "Spacebar Next Page Advance", "Turn forward one page when pressing Space.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Keyboard Shortcuts", Ctrl.TOGGLE, "custom_224", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(225, "Enter / M Key Toggle Reader Chrome", "Show or hide top/bottom menus via Enter or M.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Keyboard Shortcuts", Ctrl.TOGGLE, "custom_225", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(226, "RTL-Aware D-Pad Left/Right Inversion", "Flip Left/Right arrow meanings in RTL manga mode.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Keyboard Shortcuts", Ctrl.TOGGLE, "custom_226", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(227, "WASD Navigation Support", "Allow W/A/S/D keys for reading and panning.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Keyboard Shortcuts", Ctrl.TOGGLE, "custom_227", Impl.UI_ONLY, default = "false"),
        entry(228, "Keyboard Zoom In/Out (+/- Keys)", "Zoom canvas with hardware + and - keys.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Keyboard Shortcuts", Ctrl.TOGGLE, "custom_228", Impl.UI_ONLY, default = "true"),
        entry(229, "Ctrl+B Shortcut Toggle Bookmark", "Bookmark current chapter with keyboard chord.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Keyboard Shortcuts", Ctrl.TOGGLE, "custom_229", Impl.UI_ONLY, default = "true"),
        entry(230, "Escape Key Exits Reader", "Close settings drawer or reader via Esc.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Keyboard Shortcuts", Ctrl.TOGGLE, "custom_230", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(231, "Bracket Keys [/] Chapter Switch", "Jump previous/next chapter using [ and ].", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Keyboard Shortcuts", Ctrl.TOGGLE, "custom_231", Impl.UI_ONLY, default = "true"),
        entry(232, "Repeat Delay on Held Key", "Interval between auto-repeated key page turns.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Keyboard Shortcuts", Ctrl.SLIDER, "custom_232", Impl.UI_ONLY, default = "250", min = 100f, max = 600f, step = 50f, unit = "ms"),

        // B. Mouse Wheel & Pointer Controls (7)
        entry(233, "Mouse Wheel Scroll Step", "Distance or page turn on scroll wheel notch.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Mouse & Pointer Controls", Ctrl.CHOICE, "custom_233", Impl.PARTIALLY_IMPLEMENTED, listOf("1 Page", "Smooth Scroll", "3 Lines"), "1 Page"),
        entry(234, "Invert Mouse Wheel Direction", "Reverse wheel up/down direction.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Mouse & Pointer Controls", Ctrl.TOGGLE, "custom_234", Impl.UI_ONLY, default = "false"),
        entry(235, "Ctrl + Mouse Wheel Zoom", "Magnify page smoothly with Ctrl + Scroll.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Mouse & Pointer Controls", Ctrl.TOGGLE, "custom_235", Impl.UI_ONLY, default = "true"),
        entry(236, "Right-Click Opens Page Actions", "Open Save/Share/Copy menu on secondary click.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Mouse & Pointer Controls", Ctrl.TOGGLE, "custom_236", Impl.UI_ONLY, default = "true"),
        entry(237, "Middle-Click Auto-Scroll Toggle", "Toggle continuous hand-free scroll with middle button.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Mouse & Pointer Controls", Ctrl.TOGGLE, "custom_237", Impl.NOT_IMPLEMENTED, default = "false"),
        entry(238, "Mouse Hover Auto-Hide Cursor Delay", "Hide mouse pointer during fullscreen inactivity.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Mouse & Pointer Controls", Ctrl.SLIDER, "custom_238", Impl.UI_ONLY, default = "3", min = 0f, max = 10f, step = 1f, unit = "s"),
        entry(239, "Click-and-Drag Panning When Zoomed", "Pan zoomed pages with primary mouse drag.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Mouse & Pointer Controls", Ctrl.TOGGLE, "custom_239", Impl.IMPLEMENTED_AND_TESTED, default = "true"),

        // C. Gamepad & Bluetooth Remotes (7)
        entry(240, "Gamepad D-Pad & Shoulder Navigation", "Flip pages using connected controller bumpers.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Gamepad & Bluetooth", Ctrl.TOGGLE, "custom_240", Impl.PARTIALLY_IMPLEMENTED, default = "false", hw = HardwareRequirement.GAMEPAD, synonyms = listOf("গেমপ্যাড", "controller")),
        entry(241, "Analog Stick Continuous Pan & Scroll", "Pan zoomed image smoothly with left analog stick.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Gamepad & Bluetooth", Ctrl.TOGGLE, "custom_241", Impl.NOT_IMPLEMENTED, default = "false", hw = HardwareRequirement.GAMEPAD),
        entry(242, "Gamepad Deadzone Threshold", "Ignore analog drift below normalized radius.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Gamepad & Bluetooth", Ctrl.SLIDER, "custom_242", Impl.UI_ONLY, default = "18", min = 5f, max = 40f, step = 1f, unit = "%", hw = HardwareRequirement.GAMEPAD),
        entry(243, "Trigger Zoom Control (LT/RT)", "Zoom out/in smoothly with analog triggers.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Gamepad & Bluetooth", Ctrl.TOGGLE, "custom_243", Impl.NOT_IMPLEMENTED, default = "false", hw = HardwareRequirement.GAMEPAD),
        entry(244, "Gamepad Button Preset Scheme", "Choose Xbox, PlayStation, or Nintendo button labels.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Gamepad & Bluetooth", Ctrl.CHOICE, "custom_244", Impl.UI_ONLY, listOf("Xbox", "PlayStation", "Nintendo"), "Xbox", hw = HardwareRequirement.GAMEPAD),
        entry(245, "Bluetooth Page-Turner Pedal Bindings", "Map Bluetooth clicker / foot pedal next/prev.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Gamepad & Bluetooth", Ctrl.CHOICE, "custom_245", Impl.PARTIALLY_IMPLEMENTED, listOf("Standard Media/Keys", "PageUp/Down", "Volume"), "Standard Media/Keys", hw = HardwareRequirement.GAMEPAD),
        entry(246, "Allow Controller Input While HUD Closed", "Ensure hardware input stays active without chrome.", Cat.KEYBOARD_MOUSE_AND_CONTROLLER, "Gamepad & Bluetooth", Ctrl.TOGGLE, "custom_246", Impl.IMPLEMENTED_AND_TESTED, default = "true", hw = HardwareRequirement.GAMEPAD),
    )

    // CATEGORY 07: Reader Interface (247-278 = 32 Settings)
    private fun cat7Interface(): List<ReaderSettingEntry> = listOf(
        // A. Floating Page Info Bar (10)
        entry(247, "Show Floating Page Info Bar", "Show bottom status pill with chapter & page.", Cat.READER_INTERFACE, "Floating Page Info Bar", Ctrl.TOGGLE, "show_page_info_bar", Impl.IMPLEMENTED_AND_TESTED, default = "true", synonyms = listOf("ইনফো বার", "info bar")),
        entry(248, "Page Info Bar Opacity", "Adjust transparency of floating info pill.", Cat.READER_INTERFACE, "Floating Page Info Bar", Ctrl.SLIDER, "info_bar_alpha", Impl.IMPLEMENTED_AND_TESTED, default = "0.85", min = 0.15f, max = 1.0f, step = 0.05f),
        entry(249, "Show Clock in Info Bar", "Include current HH:mm device clock.", Cat.READER_INTERFACE, "Floating Page Info Bar", Ctrl.TOGGLE, "show_clock", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(250, "Show Battery % in Info Bar", "Include current device battery percentage.", Cat.READER_INTERFACE, "Floating Page Info Bar", Ctrl.TOGGLE, "show_battery", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(251, "Show Chapter Title in Info Bar", "Include truncated active chapter name in pill.", Cat.READER_INTERFACE, "Floating Page Info Bar", Ctrl.TOGGLE, "show_chapter_in_bar", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "true"),
        entry(252, "Info Bar Text Size", "Typography scale for floating info pill.", Cat.READER_INTERFACE, "Floating Page Info Bar", Ctrl.CHOICE, "custom_252", Impl.UI_ONLY, listOf("Compact", "Standard", "Large"), "Compact"),
        entry(253, "Info Bar Alignment", "Anchor pill to bottom-center, left, or right.", Cat.READER_INTERFACE, "Floating Page Info Bar", Ctrl.CHOICE, "custom_253", Impl.UI_ONLY, listOf("Center", "Left", "Right"), "Center"),
        entry(254, "Use 24-Hour Clock Format", "Format time in 24h vs 12h AM/PM.", Cat.READER_INTERFACE, "Floating Page Info Bar", Ctrl.TOGGLE, "custom_254", Impl.UI_ONLY, default = "true"),
        entry(255, "Hide Info Bar When Settings Open", "Avoid overlapping info pill with settings sheet.", Cat.READER_INTERFACE, "Floating Page Info Bar", Ctrl.TOGGLE, "custom_255", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(256, "Info Bar Battery Warning Highlight", "Highlight percentage in amber below 15%.", Cat.READER_INTERFACE, "Floating Page Info Bar", Ctrl.TOGGLE, "custom_256", Impl.UI_ONLY, default = "true"),

        // B. Reader Top Bar & Chrome (11)
        entry(257, "Start Reader With Chrome Visible", "Show top & bottom bars initially on chapter open.", Cat.READER_INTERFACE, "Reader Top Bar & Chrome", Ctrl.TOGGLE, "custom_257", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(258, "Auto-Hide Reader Chrome Timeout", "Auto-collapse bars after idle seconds (0 = manual).", Cat.READER_INTERFACE, "Reader Top Bar & Chrome", Ctrl.SLIDER, "custom_258", Impl.UI_ONLY, default = "0", min = 0f, max = 15f, step = 1f, unit = "s"),
        entry(259, "Show Bookmark Button in Top Bar", "Pin bookmark icon inside top reader app bar.", Cat.READER_INTERFACE, "Reader Top Bar & Chrome", Ctrl.TOGGLE, "custom_259", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(260, "Show OCR Translate Icon in Top Bar", "Pin quick bubble OCR toggle in top reader bar.", Cat.READER_INTERFACE, "Reader Top Bar & Chrome", Ctrl.TOGGLE, "custom_260", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(261, "Show Settings Tune Icon in Top Bar", "Pin 19-category reader settings trigger in bar.", Cat.READER_INTERFACE, "Reader Top Bar & Chrome", Ctrl.TOGGLE, "custom_261", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(262, "Compact Reader Top Bar Height", "Use compact 48dp top app bar height.", Cat.READER_INTERFACE, "Reader Top Bar & Chrome", Ctrl.TOGGLE, "custom_262", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(263, "Show Series & Chapter Subtitle", "Display chapter + page index below series title.", Cat.READER_INTERFACE, "Reader Top Bar & Chrome", Ctrl.TOGGLE, "custom_263", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(264, "Top & Bottom Chrome Opacity", "Surface transparency for floating chrome toolbars.", Cat.READER_INTERFACE, "Reader Top Bar & Chrome", Ctrl.SLIDER, "custom_264", Impl.UI_ONLY, default = "92", min = 60f, max = 100f, step = 2f, unit = "%"),
        entry(265, "Hide Floating Feature Hub in Reader", "Suppress floating hub orb during manga reading.", Cat.READER_INTERFACE, "Reader Top Bar & Chrome", Ctrl.TOGGLE, "custom_265", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(266, "Show Remaining Chapter Count Chip", "Display unread chapters left beside title.", Cat.READER_INTERFACE, "Reader Top Bar & Chrome", Ctrl.TOGGLE, "custom_266", Impl.UI_ONLY, default = "false"),
        entry(267, "Use E-Ink Monochrome Reader Chrome", "Style reader bars in high-contrast monochrome.", Cat.READER_INTERFACE, "Reader Top Bar & Chrome", Ctrl.TOGGLE, "custom_267", Impl.UI_ONLY, default = "false"),

        // C. Seekbar & Page Previews (11)
        entry(268, "Show Bottom Page Seekbar", "Render interactive page slider inside bottom bar.", Cat.READER_INTERFACE, "Seekbar & Page Previews", Ctrl.TOGGLE, "show_page_slider", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "true"),
        entry(269, "Live Page Thumbnail Scrub Preview", "Show floating thumbnail bubble while scrubbing.", Cat.READER_INTERFACE, "Seekbar & Page Previews", Ctrl.TOGGLE, "custom_269", Impl.NOT_IMPLEMENTED, default = "false"),
        entry(270, "Show Bookmark Ticks on Seekbar", "Mark bookmarked pages along slider track.", Cat.READER_INTERFACE, "Seekbar & Page Previews", Ctrl.TOGGLE, "custom_270", Impl.UI_ONLY, default = "false"),
        entry(271, "Show Chapter Split Marks on Waterfall Bar", "Draw ticks where Waterfall chapters change.", Cat.READER_INTERFACE, "Seekbar & Page Previews", Ctrl.TOGGLE, "custom_271", Impl.UI_ONLY, default = "true"),
        entry(272, "Show Quick Mode Pills in Bottom Bar", "Render RTL / LTR / Webtoon toggle chips.", Cat.READER_INTERFACE, "Seekbar & Page Previews", Ctrl.TOGGLE, "custom_272", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(273, "Show Quick Settings Shortcut Label", "Render 'Settings' text button in bottom bar.", Cat.READER_INTERFACE, "Seekbar & Page Previews", Ctrl.TOGGLE, "custom_273", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(274, "Loading Linear Progress Indicator", "Show top progress line while chapter bundle decodes.", Cat.READER_INTERFACE, "Seekbar & Page Previews", Ctrl.TOGGLE, "custom_274", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(275, "Display Toast / Snackbar Confirmations", "Show snackbar feedback on save, copy, or reset.", Cat.READER_INTERFACE, "Seekbar & Page Previews", Ctrl.TOGGLE, "custom_275", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(276, "Show Current Scope Badge in Chrome", "Indicate Manga/Device override state subtly.", Cat.READER_INTERFACE, "Seekbar & Page Previews", Ctrl.TOGGLE, "custom_276", Impl.UI_ONLY, default = "false"),
        entry(277, "Bottom Slider Thumb Thickness", "Compact vs thick touch thumb on seekbar.", Cat.READER_INTERFACE, "Seekbar & Page Previews", Ctrl.CHOICE, "custom_277", Impl.UI_ONLY, listOf("Compact", "Standard", "Wide"), "Compact"),
        entry(278, "Hide Seekbar for Single-Page Chapters", "Omit slider automatically if chapter has 1 page.", Cat.READER_INTERFACE, "Seekbar & Page Previews", Ctrl.TOGGLE, "custom_278", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
    )

    // CATEGORY 08: Display and Appearance (279-327 = 49 Settings)
    private fun cat8Display(): List<ReaderSettingEntry> = listOf(
        // A. Reader Background & Canvas Themes (12)
        entry(279, "Reader Background Theme", "Canvas color behind and around manga pages.", Cat.DISPLAY_AND_APPEARANCE, "Background & Canvas", Ctrl.CHOICE, "background_preset", Impl.IMPLEMENTED_AND_TESTED, listOf("Black", "Dark Gray", "White", "Warm", "System"), "Black", synonyms = listOf("ব্যাকগ্রাউন্ড", "থিম", "background")),
        entry(280, "Pure OLED Black Canvas", "True #000000 pixel-off canvas around panels.", Cat.DISPLAY_AND_APPEARANCE, "Background & Canvas", Ctrl.TOGGLE, "custom_280", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(281, "Warm Paper Sepia Canvas", "Soft #F3EAD8 cream paper canvas for eye comfort.", Cat.DISPLAY_AND_APPEARANCE, "Background & Canvas", Ctrl.TOGGLE, "custom_281", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(282, "Adaptive Dominant Page Background", "Sample page edge color for surrounding canvas.", Cat.DISPLAY_AND_APPEARANCE, "Background & Canvas", Ctrl.TOGGLE, "custom_282", Impl.NOT_IMPLEMENTED, default = "false"),
        entry(283, "Custom Canvas Hex Override", "Specify custom background tint when enabled.", Cat.DISPLAY_AND_APPEARANCE, "Background & Canvas", Ctrl.TEXT_INPUT, "custom_283", Impl.UI_ONLY, default = "#000000"),
        entry(284, "Follow App Night/Day Mode for Reader", "Switch Black/White canvas automatically by theme.", Cat.DISPLAY_AND_APPEARANCE, "Background & Canvas", Ctrl.TOGGLE, "custom_284", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(285, "Double-Page Gutter Shadow", "Draw subtle spine shadow between paired pages.", Cat.DISPLAY_AND_APPEARANCE, "Background & Canvas", Ctrl.TOGGLE, "custom_285", Impl.UI_ONLY, default = "false"),
        entry(286, "Spread Center Divider Width", "Gap in dp between left and right spread pages.", Cat.DISPLAY_AND_APPEARANCE, "Background & Canvas", Ctrl.SLIDER, "custom_286", Impl.IMPLEMENTED_AND_TESTED, default = "2", min = 0f, max = 16f, step = 1f, unit = "dp"),
        entry(287, "Matte Backdrop Texture", "Subtle paper grain texture behind transparent PNGs.", Cat.DISPLAY_AND_APPEARANCE, "Background & Canvas", Ctrl.TOGGLE, "custom_287", Impl.UI_ONLY, default = "false"),
        entry(288, "Round Page Canvas Corners", "Optional soft corner radius on single pages.", Cat.DISPLAY_AND_APPEARANCE, "Background & Canvas", Ctrl.SLIDER, "custom_288", Impl.UI_ONLY, default = "0", min = 0f, max = 16f, step = 2f, unit = "dp"),
        entry(289, "Page Background Fill for Transparent PNG", "Composite transparent PNG alpha over white paper.", Cat.DISPLAY_AND_APPEARANCE, "Background & Canvas", Ctrl.TOGGLE, "custom_289", Impl.UI_ONLY, default = "true"),
        entry(290, "Invert Background With Page Inversion", "Sync background brightness when Invert Colors is active.", Cat.DISPLAY_AND_APPEARANCE, "Background & Canvas", Ctrl.TOGGLE, "custom_290", Impl.UI_ONLY, default = "false"),

        // B. Fullscreen, Cutouts & Windowing (12)
        entry(291, "Fullscreen Immersive Mode", "Hide system status and navigation bars while reading.", Cat.DISPLAY_AND_APPEARANCE, "Fullscreen & Cutouts", Ctrl.TOGGLE, "fullscreen_mode", Impl.IMPLEMENTED_AND_TESTED, default = "true", synonyms = listOf("ফুলস্ক্রিন", "fullscreen")),
        entry(292, "Draw Inside Display Cutout Area", "Extend manga canvas behind camera notch/cutout.", Cat.DISPLAY_AND_APPEARANCE, "Fullscreen & Cutouts", Ctrl.TOGGLE, "draw_cutout", Impl.IMPLEMENTED_AND_TESTED, default = "true", synonyms = listOf("notch", "cutout")),
        entry(293, "Keep Screen Awake While Reading", "Hold FLAG_KEEP_SCREEN_ON while viewer is open.", Cat.DISPLAY_AND_APPEARANCE, "Fullscreen & Cutouts", Ctrl.TOGGLE, "keep_screen_on", Impl.IMPLEMENTED_AND_TESTED, default = "true", synonyms = listOf("স্ক্রিন অন", "wake lock")),
        entry(294, "Screen Orientation Lock", "Set Auto, Portrait, Landscape, or Lock Current.", Cat.DISPLAY_AND_APPEARANCE, "Fullscreen & Cutouts", Ctrl.CHOICE, "orientation_lock", Impl.IMPLEMENTED_AND_TESTED, listOf("Auto", "Portrait", "Landscape", "Lock"), "Auto", synonyms = listOf("অরিয়েন্টেশন", "rotation")),
        entry(295, "Transient System Bar Swipe Behavior", "Allow swiping screen edge to peek system bars.", Cat.DISPLAY_AND_APPEARANCE, "Fullscreen & Cutouts", Ctrl.TOGGLE, "custom_295", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(296, "Show Status Bar Only in Portrait", "Hide status bar only when rotated landscape.", Cat.DISPLAY_AND_APPEARANCE, "Fullscreen & Cutouts", Ctrl.TOGGLE, "custom_296", Impl.UI_ONLY, default = "false"),
        entry(297, "Nav Bar Scrim Contrast", "Apply subtle translucent pill behind nav bar.", Cat.DISPLAY_AND_APPEARANCE, "Fullscreen & Cutouts", Ctrl.TOGGLE, "custom_297", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(298, "Respect Gestural Navigation Insets", "Pad bottom controls cleanly above Android gesture bar.", Cat.DISPLAY_AND_APPEARANCE, "Fullscreen & Cutouts", Ctrl.TOGGLE, "custom_298", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(299, "Auto-Rotate Spreads to Landscape", "Hint landscape orientation in Double-Page mode.", Cat.DISPLAY_AND_APPEARANCE, "Fullscreen & Cutouts", Ctrl.TOGGLE, "custom_299", Impl.UI_ONLY, default = "false"),
        entry(300, "Edge-to-Edge Window Composition", "Keep root reader container edge-to-edge on API 30+.", Cat.DISPLAY_AND_APPEARANCE, "Fullscreen & Cutouts", Ctrl.TOGGLE, "custom_300", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(301, "Dim Navigation Bar Buttons", "Lower system nav button luminance in reader.", Cat.READER_INTERFACE.let { Cat.DISPLAY_AND_APPEARANCE }, "Fullscreen & Cutouts", Ctrl.TOGGLE, "custom_301", Impl.UI_ONLY, default = "true"),
        entry(302, "Prevent Screenshot / FLAG_SECURE", "Block screen capture while viewing private library.", Cat.DISPLAY_AND_APPEARANCE, "Fullscreen & Cutouts", Ctrl.TOGGLE, "custom_302", Impl.UI_ONLY, default = "false"),

        // C. Brightness, Dimming & Night Comfort (13)
        entry(303, "Enable In-App Night Dimming Scrim", "Apply non-system darkening overlay for night reading.", Cat.DISPLAY_AND_APPEARANCE, "Brightness & Night Comfort", Ctrl.TOGGLE, "night_dimming", Impl.IMPLEMENTED_AND_TESTED, default = "false", synonyms = listOf("নাইট ডিম", "dimming")),
        entry(304, "Night Dimming Scrim Opacity", "Dark overlay opacity from 5% to 85%.", Cat.DISPLAY_AND_APPEARANCE, "Brightness & Night Comfort", Ctrl.SLIDER, "night_dim_strength", Impl.IMPLEMENTED_AND_TESTED, default = "0.35", min = 0.05f, max = 0.85f, step = 0.05f),
        entry(305, "Enable Custom Window Brightness", "Override brightness solely inside reader window.", Cat.DISPLAY_AND_APPEARANCE, "Brightness & Night Comfort", Ctrl.TOGGLE, "custom_brightness", Impl.IMPLEMENTED_AND_TESTED, default = "false", synonyms = listOf("উজ্জ্বলতা", "brightness")),
        entry(306, "Custom Window Brightness Level", "Brightness intensity from 5% to 100%.", Cat.DISPLAY_AND_APPEARANCE, "Brightness & Night Comfort", Ctrl.SLIDER, "custom_brightness_level", Impl.IMPLEMENTED_AND_TESTED, default = "0.70", min = 0.05f, max = 1.0f, step = 0.05f),
        entry(307, "Blue Light Amber Filter Strength", "Warm amber overlay strength for late-night reading.", Cat.DISPLAY_AND_APPEARANCE, "Brightness & Night Comfort", Ctrl.SLIDER, "blue_light_filter", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "0.0", min = 0.0f, max = 0.6f, step = 0.05f, synonyms = listOf("ব্লু লাইট ফিল্টার")),
        entry(308, "Restore System Brightness on Exit", "Reset WindowManager screenBrightness to -1f on leave.", Cat.DISPLAY_AND_APPEARANCE, "Brightness & Night Comfort", Ctrl.TOGGLE, "custom_308", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(309, "Minimum Sub-Zero Brightness Floor", "Combine minimum hardware level with 40% scrim.", Cat.DISPLAY_AND_APPEARANCE, "Brightness & Night Comfort", Ctrl.TOGGLE, "custom_309", Impl.UI_ONLY, default = "false"),
        entry(310, "Schedule Night Dimming Automatically", "Enable night dimming between 22:00 and 06:00.", Cat.DISPLAY_AND_APPEARANCE, "Brightness & Night Comfort", Ctrl.TOGGLE, "custom_310", Impl.UI_ONLY, default = "false"),
        entry(311, "Dimming Overlay Tint Color", "Choose Pure Black, Warm Sepia, or Cool Slate dim.", Cat.DISPLAY_AND_APPEARANCE, "Brightness & Night Comfort", Ctrl.CHOICE, "custom_311", Impl.UI_ONLY, listOf("Warm Black", "Pure Black", "Sepia Tint"), "Warm Black"),
        entry(312, "Smooth Brightness Ramp on Open", "Fade brightness smoothly instead of sudden jump.", Cat.DISPLAY_AND_APPEARANCE, "Brightness & Night Comfort", Ctrl.TOGGLE, "custom_312", Impl.UI_ONLY, default = "false"),
        entry(313, "Match Dimming on Chrome Toolbars", "Apply night scrim across top/bottom bars too.", Cat.DISPLAY_AND_APPEARANCE, "Brightness & Night Comfort", Ctrl.TOGGLE, "custom_313", Impl.UI_ONLY, default = "false"),
        entry(314, "Ambient Lux Threshold Trigger", "Use light sensor lux threshold for auto night mode.", Cat.DISPLAY_AND_APPEARANCE, "Brightness & Night Comfort", Ctrl.SLIDER, "custom_314", Impl.NOT_IMPLEMENTED, default = "25", min = 5f, max = 100f, step = 5f, unit = "lx"),
        entry(315, "Open Live Color & Dimming Preview", "Preview filters, brightness & dim live on sample panel.", Cat.DISPLAY_AND_APPEARANCE, "Brightness & Night Comfort", Ctrl.EDITOR_ACTION, "custom_315", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "Open Preview", editor = ReaderDedicatedEditorType.IMAGE_PROCESSING),

        // D. Screen Color Gamut, Refresh & High-DPI (12)
        entry(316, "True 10-Bit / Wide Color Gamut Window", "Request COLOR_MODE_WIDE_COLOR_GAMUT for color art.", Cat.DISPLAY_AND_APPEARANCE, "Color Gamut & Refresh", Ctrl.TOGGLE, "custom_316", Impl.UI_ONLY, default = "true"),
        entry(317, "Force High Contrast Display Mode", "Boost tonal contrast for faded raw scans.", Cat.DISPLAY_AND_APPEARANCE, "Color Gamut & Refresh", Ctrl.TOGGLE, "high_contrast", Impl.IMPLEMENTED_AND_TESTED, default = "false", editor = ReaderDedicatedEditorType.IMAGE_PROCESSING),
        entry(318, "Preferred Refresh Rate Cap", "Cap display Hz while reading static manga pages.", Cat.DISPLAY_AND_APPEARANCE, "Color Gamut & Refresh", Ctrl.CHOICE, "custom_318", Impl.UI_ONLY, listOf("Auto", "60 Hz", "90 Hz", "120 Hz"), "Auto"),
        entry(319, "Force sRGB Profile for Oversaturated OLED", "Tone down neon webtoon colors on wide-gamut OLED.", Cat.DISPLAY_AND_APPEARANCE, "Color Gamut & Refresh", Ctrl.TOGGLE, "custom_319", Impl.UI_ONLY, default = "false"),
        entry(320, "Smooth Scroll Anti-Aliasing", "Keep crisp vector AA on borders during pan/zoom.", Cat.DISPLAY_AND_APPEARANCE, "Color Gamut & Refresh", Ctrl.TOGGLE, "custom_320", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(321, "OLED Burn-In Pixel Shift", "Shift static info bar by 2dp every 5 minutes.", Cat.DISPLAY_AND_APPEARANCE, "Color Gamut & Refresh", Ctrl.TOGGLE, "custom_321", Impl.UI_ONLY, default = "false"),
        entry(322, "HDR Tone Mapping Guard", "Clamp extreme highlights on HDR Gainmap JPEGs.", Cat.DISPLAY_AND_APPEARANCE, "Color Gamut & Refresh", Ctrl.TOGGLE, "custom_322", Impl.UI_ONLY, default = "true"),
        entry(323, "Screen Timeout Idle Pause Duration", "Suspend Keep-Screen-On after N idle minutes.", Cat.DISPLAY_AND_APPEARANCE, "Color Gamut & Refresh", Ctrl.SLIDER, "custom_323", Impl.UI_ONLY, default = "15", min = 0f, max = 60f, step = 5f, unit = "min"),
        entry(324, "Dim Screen Before Idle Sleep", "Lower brightness 15s before releasing wake lock.", Cat.DISPLAY_AND_APPEARANCE, "Color Gamut & Refresh", Ctrl.TOGGLE, "custom_324", Impl.UI_ONLY, default = "false"),
        entry(325, "Show Screen DPI & Viewport Metrics", "Inspect window widthDp and density in config.", Cat.DISPLAY_AND_APPEARANCE, "Color Gamut & Refresh", Ctrl.TOGGLE, "custom_325", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(326, "Night Comfort White Point Warmth", "Shift white point warmer by Kelvin preset.", Cat.DISPLAY_AND_APPEARANCE, "Color Gamut & Refresh", Ctrl.CHOICE, "custom_326", Impl.PARTIALLY_IMPLEMENTED, listOf("Neutral", "Warm 4500K", "Amber 3200K"), "Neutral"),
        entry(327, "Hardware Display Mode Readout", "Show active OLED/LCD/E-Ink classification.", Cat.DISPLAY_AND_APPEARANCE, "Color Gamut & Refresh", Ctrl.READONLY_STATUS, "custom_327", Impl.IMPLEMENTED_AND_TESTED, default = "Auto-Detected"),
    )
}
