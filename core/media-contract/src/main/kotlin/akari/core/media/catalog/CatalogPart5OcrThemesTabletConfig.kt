package akari.core.media.catalog

import akari.core.media.catalog.ReaderDrawerCategory as Cat
import akari.core.media.catalog.ReaderImplementationStatus as Impl
import akari.core.media.catalog.ReaderSettingControlType as Ctrl

internal object CatalogPart5OcrThemesTabletConfig {

    fun entries(): List<ReaderSettingEntry> = cat16Ocr() + cat17Themes() + cat18Tablet() + cat19Config()

    // CATEGORY 16: OCR and Translation (694-720 = 27 Settings)
    private fun cat16Ocr(): List<ReaderSettingEntry> = listOf(
        // A. On-Device OCR Engine & Scripts (9)
        entry(694, "OCR Source Recognition Script", "Select Japanese, Korean, Chinese, or Latin ML Kit recognizer.", Cat.OCR_AND_TRANSLATION, "OCR Engine & Scripts", Ctrl.CHOICE, "ocr_script", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, listOf("JAPANESE", "KOREAN", "CHINESE", "LATIN"), "JAPANESE", synonyms = listOf("ওসিআর", "ocr", "kanji", "translate"), editor = ReaderDedicatedEditorType.OCR_PIPELINE),
        entry(695, "Vertical Bubble Reading Order (RTL)", "Sort Japanese right-to-left vertical text columns first.", Cat.OCR_AND_TRANSLATION, "OCR Engine & Scripts", Ctrl.TOGGLE, "custom_695", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(696, "On-Device ML Kit Language Identification", "Detect script/language offline using ML Kit LangID.", Cat.OCR_AND_TRANSLATION, "OCR Engine & Scripts", Ctrl.TOGGLE, "custom_696", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(697, "Filter Furigana Ruby Small Text", "Attempt to exclude tiny furigana characters beside kanji.", Cat.OCR_AND_TRANSLATION, "OCR Engine & Scripts", Ctrl.TOGGLE, "custom_697", Impl.UI_ONLY, default = "false"),
        entry(698, "Merge Adjacent Lines in Same Speech Bubble", "Group tightly clustered text blocks into single phrase.", Cat.OCR_AND_TRANSLATION, "OCR Engine & Scripts", Ctrl.TOGGLE, "custom_698", Impl.PARTIALLY_IMPLEMENTED, default = "true"),
        entry(699, "Boost Contrast Before Passing Image to OCR", "Sharpen faded bubble text prior to ML Kit recognition.", Cat.OCR_AND_TRANSLATION, "OCR Engine & Scripts", Ctrl.TOGGLE, "custom_699", Impl.UI_ONLY, default = "true"),
        entry(700, "Maximum OCR Regions Per Page", "Cap bubble overlay count to keep screen readable.", Cat.OCR_AND_TRANSLATION, "OCR Engine & Scripts", Ctrl.SLIDER, "custom_700", Impl.UI_ONLY, default = "18", min = 5f, max = 40f, step = 1f),
        entry(701, "Minimum Text Confidence Threshold", "Discard low-confidence texture noise regions.", Cat.OCR_AND_TRANSLATION, "OCR Engine & Scripts", Ctrl.SLIDER, "custom_701", Impl.UI_ONLY, default = "0.60", min = 0.2f, max = 0.9f, step = 0.05f),
        entry(702, "Open OCR & Translation Pipeline Studio", "Configure OCR script, glossary, and Gemini translation.", Cat.OCR_AND_TRANSLATION, "OCR Engine & Scripts", Ctrl.EDITOR_ACTION, "custom_702", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "Open OCR Studio", editor = ReaderDedicatedEditorType.OCR_PIPELINE),

        // B. AI & Glossary Translation (9)
        entry(703, "Auto-Translate Detected OCR Bubbles", "Send recognized speech text automatically to AI/Glossary.", Cat.OCR_AND_TRANSLATION, "AI & Glossary Translation", Ctrl.TOGGLE, "auto_translate_ocr", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "true", synonyms = listOf("অনুবাদ", "translation"), editor = ReaderDedicatedEditorType.OCR_PIPELINE),
        entry(704, "Preferred Translation Target Language", "Target language for rendered speech bubble overlays.", Cat.OCR_AND_TRANSLATION, "AI & Glossary Translation", Ctrl.CHOICE, "custom_704", Impl.UI_ONLY, listOf("English", "Bengali", "Spanish", "Indonesian", "French"), "English", editor = ReaderDedicatedEditorType.OCR_PIPELINE),
        entry(705, "Check Local Series Glossary Before Cloud AI", "Resolve saved character names & terms deterministically first.", Cat.OCR_AND_TRANSLATION, "AI & Glossary Translation", Ctrl.TOGGLE, "custom_705", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(706, "Built-in Gemini AI Translation (App Check)", "Use Firebase AI Logic Gemini model when cloud AI enabled.", Cat.OCR_AND_TRANSLATION, "AI & Glossary Translation", Ctrl.TOGGLE, "custom_706", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(707, "Local Offline Fallback When Internet Off", "Fall back to local glossary & LangID without blocking.", Cat.OCR_AND_TRANSLATION, "AI & Glossary Translation", Ctrl.TOGGLE, "custom_707", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(708, "Honorifics Preservation (-san, -kun, -sama)", "Instruct translator to keep Japanese honorifics intact.", Cat.OCR_AND_TRANSLATION, "AI & Glossary Translation", Ctrl.TOGGLE, "custom_708", Impl.UI_ONLY, default = "true"),
        entry(709, "Tone & Context Style Hint", "Concise dialogue vs literal study translation.", Cat.OCR_AND_TRANSLATION, "AI & Glossary Translation", Ctrl.CHOICE, "custom_709", Impl.UI_ONLY, listOf("Natural Manga Dialogue", "Literal Study", "Casual Webtoon"), "Natural Manga Dialogue"),
        entry(710, "Redact Sensitive Local Paths in AI Prompts", "Ensure only raw manga dialogue text is sent to cloud.", Cat.OCR_AND_TRANSLATION, "AI & Glossary Translation", Ctrl.TOGGLE, "custom_710", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(711, "Save Translated Bubbles Into Glossary Cache", "Store recurring catchphrases for instant offline reuse.", Cat.OCR_AND_TRANSLATION, "AI & Glossary Translation", Ctrl.TOGGLE, "custom_711", Impl.PARTIALLY_IMPLEMENTED, default = "false"),

        // C. Overlay Rendering & Controls (9)
        entry(712, "Overlay Translated Bubbles Inline on Page", "Draw compact translation pills at normalized bubble coords.", Cat.OCR_AND_TRANSLATION, "Overlay Rendering & Controls", Ctrl.TOGGLE, "custom_712", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(713, "Translation Overlay Opacity", "Opacity of translated bubble cards over original artwork.", Cat.OCR_AND_TRANSLATION, "Overlay Rendering & Controls", Ctrl.SLIDER, "custom_713", Impl.UI_ONLY, default = "90", min = 50f, max = 100f, step = 5f, unit = "%"),
        entry(714, "Auto-Re-Run OCR on Page Turn When Active", "Keep OCR live across page turns while toggle is enabled.", Cat.OCR_AND_TRANSLATION, "Overlay Rendering & Controls", Ctrl.TOGGLE, "custom_714", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(715, "Show OCR Region Status Line in Bottom Bar", "Show region count and OCR progress status.", Cat.OCR_AND_TRANSLATION, "Overlay Rendering & Controls", Ctrl.TOGGLE, "custom_715", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(716, "Tap Bubble Pill to Copy Original Text", "Copy Japanese/Korean OCR phrase cleanly to clipboard.", Cat.OCR_AND_TRANSLATION, "Overlay Rendering & Controls", Ctrl.TOGGLE, "custom_716", Impl.UI_ONLY, default = "true"),
        entry(717, "Match Bubble Overlay Typography to Reader Theme", "Switch bubble card palette on Black/White/Sepia canvas.", Cat.OCR_AND_TRANSLATION, "Overlay Rendering & Controls", Ctrl.TOGGLE, "custom_717", Impl.UI_ONLY, default = "true"),
        entry(718, "Include Sound Effect (SFX) Recognition", "Include vertical katakana SFX outside speech balloons.", Cat.OCR_AND_TRANSLATION, "Overlay Rendering & Controls", Ctrl.TOGGLE, "custom_718", Impl.UI_ONLY, default = "false"),
        entry(719, "Maximum Overlay Width Fraction", "Cap bubble overlay box width to 50% of viewport.", Cat.OCR_AND_TRANSLATION, "Overlay Rendering & Controls", Ctrl.TOGGLE, "custom_719", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(720, "Clear Active OCR Overlays on Page Exit", "Reset overlay list immediately when closing OCR mode.", Cat.OCR_AND_TRANSLATION, "Overlay Rendering & Controls", Ctrl.TOGGLE, "custom_720", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
    )

    // CATEGORY 17: Fonts, Themes and Profiles (721-751 = 31 Settings)
    private fun cat17Themes(): List<ReaderSettingEntry> = listOf(
        // A. Quick Reading Profiles (11)
        entry(721, "Active Reader Profile Preset", "Switch between Default, Night OLED, Webtoon, E-Ink & Tablet.", Cat.FONTS_THEMES_AND_PROFILES, "Quick Reading Profiles", Ctrl.CHOICE, "reader_profile_name", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, listOf("Default", "Night OLED", "Webtoon Flow", "E-Ink Crisp", "Tablet Spread"), "Default", synonyms = listOf("প্রোফাইল", "profile", "preset"), editor = ReaderDedicatedEditorType.THEME_EDITOR),
        entry(722, "Open Profiles & Theme Studio", "Preview and apply bundled one-tap reading profiles.", Cat.FONTS_THEMES_AND_PROFILES, "Quick Reading Profiles", Ctrl.EDITOR_ACTION, "custom_722", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "Open Profile Studio", editor = ReaderDedicatedEditorType.THEME_EDITOR),
        entry(723, "Profile: Night Comfort (Dim + Amber + Black)", "Dark background, 35% dim, warm blue-light comfort.", Cat.FONTS_THEMES_AND_PROFILES, "Quick Reading Profiles", Ctrl.TOGGLE, "custom_723", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "false"),
        entry(724, "Profile: Pure Webtoon Strip", "Vertical Webtoon, Fit Width, 12dp side padding.", Cat.FONTS_THEMES_AND_PROFILES, "Quick Reading Profiles", Ctrl.TOGGLE, "custom_724", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "false"),
        entry(725, "Profile: E-Ink Zero-Motion Crisp", "Instant transition, static render, high contrast, Regal.", Cat.FONTS_THEMES_AND_PROFILES, "Quick Reading Profiles", Ctrl.TOGGLE, "custom_725", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "false"),
        entry(726, "Profile: Wide Tablet Spread", "Double-page RTL spreads with cover isolation.", Cat.FONTS_THEMES_AND_PROFILES, "Quick Reading Profiles", Ctrl.TOGGLE, "custom_726", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "false"),
        entry(727, "Auto-Switch Profile on Battery Saver", "Activate reduced motion & Low RAM when battery saver is on.", Cat.FONTS_THEMES_AND_PROFILES, "Quick Reading Profiles", Ctrl.TOGGLE, "custom_727", Impl.UI_ONLY, default = "false"),
        entry(728, "Auto-Switch Profile on External Monitor", "Activate Tablet Spread layout when HDMI connects.", Cat.FONTS_THEMES_AND_PROFILES, "Quick Reading Profiles", Ctrl.TOGGLE, "custom_728", Impl.UI_ONLY, default = "false"),
        entry(729, "Save Current Scope as Custom Profile Slot A", "Snapshot current tuning into quick-load slot A.", Cat.FONTS_THEMES_AND_PROFILES, "Quick Reading Profiles", Ctrl.TOGGLE, "custom_729", Impl.UI_ONLY, default = "false"),
        entry(730, "Save Current Scope as Custom Profile Slot B", "Snapshot current tuning into quick-load slot B.", Cat.FONTS_THEMES_AND_PROFILES, "Quick Reading Profiles", Ctrl.TOGGLE, "custom_730", Impl.UI_ONLY, default = "false"),
        entry(731, "Show Active Profile Name in Header Subtitle", "Display current preset label inside reader drawer.", Cat.FONTS_THEMES_AND_PROFILES, "Quick Reading Profiles", Ctrl.TOGGLE, "custom_731", Impl.IMPLEMENTED_AND_TESTED, default = "true"),

        // B. Reader UI Fonts & Typography (10)
        entry(732, "Reader Overlay Font Family", "Font family for chapter titles, OCR pills, and drawer.", Cat.FONTS_THEMES_AND_PROFILES, "Reader UI Fonts", Ctrl.CHOICE, "custom_732", Impl.UI_ONLY, listOf("System Sans", "Serif Ink", "Monospace Technical"), "System Sans"),
        entry(733, "Reader Drawer Text Scale Multiplier", "Scale setting titles cleanly from 0.9x to 1.25x.", Cat.FONTS_THEMES_AND_PROFILES, "Reader UI Fonts", Ctrl.SLIDER, "custom_733", Impl.UI_ONLY, default = "1.0", min = 0.9f, max = 1.25f, step = 0.05f, unit = "x"),
        entry(734, "Monospace Tabular Page Numbers", "Use fixed-width digits in page counters (001-800).", Cat.FONTS_THEMES_AND_PROFILES, "Reader UI Fonts", Ctrl.TOGGLE, "custom_734", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(735, "Show Setting Number Tags (#001-#800)", "Display official 3-digit catalog number on each row.", Cat.FONTS_THEMES_AND_PROFILES, "Reader UI Fonts", Ctrl.TOGGLE, "custom_735", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(736, "Show Specification ID (SET-XXX)", "Render canonical SET-XXX chip beside setting title.", Cat.FONTS_THEMES_AND_PROFILES, "Reader UI Fonts", Ctrl.TOGGLE, "custom_736", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(737, "OCR Bubble Overlay Font Size", "Font size in sp for translated speech bubble cards.", Cat.FONTS_THEMES_AND_PROFILES, "Reader UI Fonts", Ctrl.SLIDER, "custom_737", Impl.UI_ONLY, default = "12", min = 10f, max = 18f, step = 1f, unit = "sp"),
        entry(738, "Divider Text Font Size", "Title size for Waterfall chapter break cards.", Cat.FONTS_THEMES_AND_PROFILES, "Reader UI Fonts", Ctrl.SLIDER, "custom_738", Impl.UI_ONLY, default = "14", min = 12f, max = 20f, step = 1f, unit = "sp"),
        entry(739, "Show Bengali Synonyms in Catalog Search", "Index Bengali terms alongside English setting names.", Cat.FONTS_THEMES_AND_PROFILES, "Reader UI Fonts", Ctrl.TOGGLE, "custom_739", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(740, "Compact 1-Line Setting Description", "Condense hints to keep maximum settings visible on screen.", Cat.FONTS_THEMES_AND_PROFILES, "Reader UI Fonts", Ctrl.TOGGLE, "custom_740", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(741, "Force High-Legibility Ink Weight", "Use Medium/SemiBold labels on crisp monochrome panels.", Cat.FONTS_THEMES_AND_PROFILES, "Reader UI Fonts", Ctrl.TOGGLE, "custom_741", Impl.IMPLEMENTED_AND_TESTED, default = "true"),

        // C. Monochrome Drawer & App Themes (10)
        entry(742, "Reader Settings Drawer Visual Theme", "Pure Monochrome E-Ink (#FFFFFF / #111111) vs App Dynamic.", Cat.FONTS_THEMES_AND_PROFILES, "Monochrome & Themes", Ctrl.CHOICE, "custom_742", Impl.IMPLEMENTED_AND_TESTED, listOf("E-Ink Monochrome (Default)", "Follow AKARI Theme"), "E-Ink Monochrome (Default)"),
        entry(743, "Global AKARI Theme Color Preservation", "Keep colorful Material 3 / artwork globally outside drawer.", Cat.FONTS_THEMES_AND_PROFILES, "Monochrome & Themes", Ctrl.TOGGLE, "custom_743", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(744, "Drawer Corner Radius Style", "Sharp 2dp-4dp E-Ink borders vs rounded corners.", Cat.FONTS_THEMES_AND_PROFILES, "Monochrome & Themes", Ctrl.CHOICE, "custom_744", Impl.IMPLEMENTED_AND_TESTED, listOf("Crisp Square (2dp-4dp)", "Soft (12dp)"), "Crisp Square (2dp-4dp)"),
        entry(745, "Show Monochrome Hairline Dividers", "Separate drawer subcategories with crisp 1dp lines.", Cat.FONTS_THEMES_AND_PROFILES, "Monochrome & Themes", Ctrl.TOGGLE, "custom_745", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(746, "Active Toggle Contrast Fill", "Solid #111111 ink fill on active switches & scope tabs.", Cat.FONTS_THEMES_AND_PROFILES, "Monochrome & Themes", Ctrl.TOGGLE, "custom_746", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(747, "Highlight Search-Targeted Setting Row", "Temporarily invert/outline row when jumped from search.", Cat.FONTS_THEMES_AND_PROFILES, "Monochrome & Themes", Ctrl.TOGGLE, "custom_747", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(748, "Show Scope Override Dot on Modified Rows", "Indicate whether setting differs from lower scopes.", Cat.FONTS_THEMES_AND_PROFILES, "Monochrome & Themes", Ctrl.TOGGLE, "custom_748", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(749, "Separate Novel Reader Theme Presets", "Keep Novel serif/sepia theme independent from Manga.", Cat.FONTS_THEMES_AND_PROFILES, "Monochrome & Themes", Ctrl.TOGGLE, "custom_749", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(750, "Animate Drawer Open/Close Transitions", "Smooth slide when reducedAnimations is off.", Cat.FONTS_THEMES_AND_PROFILES, "Monochrome & Themes", Ctrl.TOGGLE, "custom_750", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(751, "Reset Profiles & Theme Settings", "Restore Default profile and monochrome UI styling.", Cat.FONTS_THEMES_AND_PROFILES, "Monochrome & Themes", Ctrl.TOGGLE, "custom_751", Impl.UI_ONLY, default = "false"),
    )

    // CATEGORY 18: Tablet and Desktop (752-782 = 31 Settings)
    private fun cat18Tablet(): List<ReaderSettingEntry> = listOf(
        // A. Wide-Screen & Foldable Support (11)
        entry(752, "Auto Double-Page Above 600dp Width", "Automatically switch to side-by-side spreads on tablets.", Cat.TABLET_AND_DESKTOP, "Wide-Screen & Foldables", Ctrl.TOGGLE, "page_layout_auto", Impl.IMPLEMENTED_AND_TESTED, default = "false", synonyms = listOf("ট্যাবলেট", "tablet", "foldable")),
        entry(753, "Foldable Hinge Sensor Support Status", "Reports Android FEATURE_SENSOR_HINGE_ANGLE availability.", Cat.TABLET_AND_DESKTOP, "Wide-Screen & Foldables", Ctrl.READONLY_STATUS, "custom_753", Impl.IMPLEMENTED_AND_TESTED, default = "Checked at runtime", hw = HardwareRequirement.FOLDABLE),
        entry(754, "Respect Foldable Hinge Gutter Gap", "Split spread pages cleanly around vertical hinge crease.", Cat.TABLET_AND_DESKTOP, "Wide-Screen & Foldables", Ctrl.TOGGLE, "custom_754", Impl.UI_ONLY, default = "true", hw = HardwareRequirement.FOLDABLE),
        entry(755, "Tabletop / Tent Posture Reader Layout", "Show page on top screen and controls on bottom fold.", Cat.TABLET_AND_DESKTOP, "Wide-Screen & Foldables", Ctrl.TOGGLE, "custom_755", Impl.NOT_IMPLEMENTED, default = "false", hw = HardwareRequirement.FOLDABLE),
        entry(756, "Constrain Webtoon Column Width on Tablets", "Cap Webtoon strip width cleanly with side margins.", Cat.TABLET_AND_DESKTOP, "Wide-Screen & Foldables", Ctrl.SLIDER, "custom_756", Impl.IMPLEMENTED_AND_TESTED, default = "640", min = 480f, max = 1200f, step = 40f, unit = "dp"),
        entry(757, "Responsive Drawer Width Cap (640dp)", "Keep bottom/side settings drawer compact on tablets.", Cat.TABLET_AND_DESKTOP, "Wide-Screen & Foldables", Ctrl.TOGGLE, "custom_757", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(758, "Dual-Pane Category List + Settings Drawer", "Show 19 categories alongside active drawer on >=840dp.", Cat.TABLET_AND_DESKTOP, "Wide-Screen & Foldables", Ctrl.TOGGLE, "custom_758", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "true"),
        entry(759, "Use Navigation Rail on Expanded Screens", "Switch bottom bar to side NavigationRail on tablets.", Cat.TABLET_AND_DESKTOP, "Wide-Screen & Foldables", Ctrl.TOGGLE, "custom_759", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(760, "Multi-Window Resize Re-Measure (BoxWithConstraints)", "Reflow spreads live when split-screen width resizes.", Cat.TABLET_AND_DESKTOP, "Wide-Screen & Foldables", Ctrl.TOGGLE, "custom_760", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(761, "Adaptive 2-Column Library + Reader Split", "Open details pane beside library grid on tablets.", Cat.TABLET_AND_DESKTOP, "Wide-Screen & Foldables", Ctrl.TOGGLE, "custom_761", Impl.UI_ONLY, default = "true"),
        entry(762, "DeX / Chromebook Stylus Pointer Hover Preview", "Highlight hovered tap zone when cursor passes over.", Cat.TABLET_AND_DESKTOP, "Wide-Screen & Foldables", Ctrl.TOGGLE, "custom_762", Impl.NOT_IMPLEMENTED, default = "false"),

        // B. External Display & Presentation Mode (10)
        entry(763, "External Display / HDMI Status", "Reports DisplayManager secondary display presence.", Cat.TABLET_AND_DESKTOP, "External Display & Output", Ctrl.READONLY_STATUS, "custom_763", Impl.IMPLEMENTED_AND_TESTED, default = "Checked at runtime", hw = HardwareRequirement.EXTERNAL_DISPLAY),
        entry(764, "Mirror Clean Manga Canvas on External Display", "Hide phone HUD chrome when mirroring to external screen.", Cat.TABLET_AND_DESKTOP, "External Display & Output", Ctrl.TOGGLE, "custom_764", Impl.NOT_IMPLEMENTED, default = "false", hw = HardwareRequirement.EXTERNAL_DISPLAY),
        entry(765, "Use Phone as Touch Trackpad for External Screen", "Control external display pan & zoom from handheld.", Cat.TABLET_AND_DESKTOP, "External Display & Output", Ctrl.TOGGLE, "custom_765", Impl.NOT_IMPLEMENTED, default = "false", hw = HardwareRequirement.EXTERNAL_DISPLAY),
        entry(766, "Force 16:9 Overscan Safe Margin on TV", "Pad edges when casting to TV monitors.", Cat.TABLET_AND_DESKTOP, "External Display & Output", Ctrl.SLIDER, "custom_766", Impl.UI_ONLY, default = "0", min = 0f, max = 48f, step = 4f, unit = "dp", hw = HardwareRequirement.EXTERNAL_DISPLAY),
        entry(767, "Auto-Select Double-Page Spread on 4K Monitor", "Enable spreads automatically on external display.", Cat.TABLET_AND_DESKTOP, "External Display & Output", Ctrl.TOGGLE, "custom_767", Impl.UI_ONLY, default = "true", hw = HardwareRequirement.EXTERNAL_DISPLAY),
        entry(768, "Prefer High-Quality Decode Budget on External Power", "Bump bitmap decode ceiling when docked over USB-C.", Cat.TABLET_AND_DESKTOP, "External Display & Output", Ctrl.TOGGLE, "custom_768", Impl.UI_ONLY, default = "true", hw = HardwareRequirement.EXTERNAL_DISPLAY),
        entry(769, "Chromebook / Freeform Window Minimum Size Support", "Handle window resizes down to 320dp safely.", Cat.TABLET_AND_DESKTOP, "External Display & Output", Ctrl.TOGGLE, "custom_769", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(770, "Drag-and-Drop CBZ File Onto Window", "Accept external file drop intents in reader window.", Cat.TABLET_AND_DESKTOP, "External Display & Output", Ctrl.TOGGLE, "custom_770", Impl.NOT_IMPLEMENTED, default = "false"),
        entry(771, "Right-Click Context Menu on Desktop Pointer", "Open Page Actions directly at pointer coordinates.", Cat.TABLET_AND_DESKTOP, "External Display & Output", Ctrl.TOGGLE, "custom_771", Impl.UI_ONLY, default = "true"),
        entry(772, "Disable Haptic Feedback When External Mouse Active", "Silence phone motor ticks while reading at desk.", Cat.TABLET_AND_DESKTOP, "External Display & Output", Ctrl.TOGGLE, "custom_772", Impl.UI_ONLY, default = "true"),

        // C. Desktop & Multi-Window Ergonomics (10)
        entry(773, "Double-Click Header Bar to Maximize Reader", "Toggle immersive fullscreen on desktop window double-click.", Cat.TABLET_AND_DESKTOP, "Desktop Ergonomics", Ctrl.TOGGLE, "custom_773", Impl.UI_ONLY, default = "false"),
        entry(774, "Side Floating Chapter List Panel on Tablets", "Keep chapter drawer docked on >= 900dp screens.", Cat.TABLET_AND_DESKTOP, "Desktop Ergonomics", Ctrl.TOGGLE, "custom_774", Impl.NOT_IMPLEMENTED, default = "false"),
        entry(775, "Device Scope Override Default for Tablets", "Auto-prefer Device Override scope on >= 600dp screens.", Cat.TABLET_AND_DESKTOP, "Desktop Ergonomics", Ctrl.TOGGLE, "custom_775", Impl.UI_ONLY, default = "false"),
        entry(776, "Show Keyboard Shortcut Legend in Tablet Menu", "Display Arrow/Space/M hints inside ChromeOS mode.", Cat.TABLET_AND_DESKTOP, "Desktop Ergonomics", Ctrl.TOGGLE, "custom_776", Impl.UI_ONLY, default = "true"),
        entry(777, "Support Two Separate Reader Windows (Multi-Instance)", "Allow reading two manga side-by-side in split screen.", Cat.TABLET_AND_DESKTOP, "Desktop Ergonomics", Ctrl.TOGGLE, "custom_777", Impl.NOT_IMPLEMENTED, default = "false"),
        entry(778, "Custom Trackpad Two-Finger Swipe Turn", "Treat horizontal trackpad gesture as page flip.", Cat.TABLET_AND_DESKTOP, "Desktop Ergonomics", Ctrl.TOGGLE, "custom_778", Impl.UI_ONLY, default = "true"),
        entry(779, "Smooth Wheel Step Damping on Trackpads", "Debounce high-frequency touchpad scroll events.", Cat.TABLET_AND_DESKTOP, "Desktop Ergonomics", Ctrl.TOGGLE, "custom_779", Impl.UI_ONLY, default = "true"),
        entry(780, "Clamp Maximum Image Width in 1-Page Tablet View", "Avoid stretching narrow strips over 2560px.", Cat.TABLET_AND_DESKTOP, "Desktop Ergonomics", Ctrl.TOGGLE, "custom_780", Impl.UI_ONLY, default = "false"),
        entry(781, "Keep Reader Chrome Compact on Tall Foldables", "Respect 48dp compact height even on large displays.", Cat.TABLET_AND_DESKTOP, "Desktop Ergonomics", Ctrl.TOGGLE, "custom_781", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(782, "Reset All Tablet & Desktop Preferences", "Restore default adaptive layout behavior cleanly.", Cat.TABLET_AND_DESKTOP, "Desktop Ergonomics", Ctrl.TOGGLE, "custom_782", Impl.UI_ONLY, default = "false"),
    )

    // CATEGORY 19: Configuration and Customization (783-800 = 18 Settings)
    private fun cat19Config(): List<ReaderSettingEntry> = listOf(
        // A. 3-Scope Hierarchy & Persistence (6)
        entry(783, "3-Scope Precedence Engine Status", "Strict precedence: This Manga > Device Override > Global Default.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "3-Scope Hierarchy", Ctrl.READONLY_STATUS, "custom_783", Impl.IMPLEMENTED_AND_TESTED, default = "Manga > Device > Global", synonyms = listOf("স্কোপ", "scope", "hierarchy")),
        entry(784, "Default Editing Scope When Opening Drawer", "Start inside This Manga, Device, or Global scope.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "3-Scope Hierarchy", Ctrl.CHOICE, "custom_784", Impl.UI_ONLY, listOf("This Manga", "Device", "Global"), "This Manga"),
        entry(785, "Auto-Clean Empty Manga Overrides", "Delete DB row automatically when all per-manga overrides reset.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "3-Scope Hierarchy", Ctrl.TOGGLE, "custom_785", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(786, "Preserve Custom Overrides in Room + DataStore", "Persist typed + catalog overrides across app updates.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "3-Scope Hierarchy", Ctrl.TOGGLE, "custom_786", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(787, "Show Confirmation Dialog on Category Reset", "Ask confirmation before resetting a category drawer.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "3-Scope Hierarchy", Ctrl.TOGGLE, "custom_787", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(788, "Single-Click Per-Setting Reset Control", "Show individual reset action beside overridden items.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "3-Scope Hierarchy", Ctrl.TOGGLE, "custom_788", Impl.IMPLEMENTED_AND_TESTED, default = "true"),

        // B. Backup, Export & Sharing Config (6)
        entry(789, "Include Reader Settings in Encrypted .akaribk Backup", "Serialize Global & Device configs inside backups.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "Backup & Config Sync", Ctrl.TOGGLE, "custom_789", Impl.IMPLEMENTED_AND_TESTED, default = "true", synonyms = listOf("ব্যাকআপ", "backup", "json")),
        entry(790, "Include Per-Manga Overrides in Encrypted Backup", "Serialize all Room MangaReaderOverride rows into .akaribk.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "Backup & Config Sync", Ctrl.TOGGLE, "custom_790", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(791, "Copy Effective Reader Config JSON Summary", "Copy human-readable JSON of active scope settings.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "Backup & Config Sync", Ctrl.TOGGLE, "custom_791", Impl.UI_ONLY, default = "false"),
        entry(792, "Validate Imported Config Ranges Safely", "Clamp out-of-bounds imported numbers via .normalized().", Cat.CONFIGURATION_AND_CUSTOMIZATION, "Backup & Config Sync", Ctrl.TOGGLE, "custom_792", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(793, "Ignore Unknown JSON Keys on Downgrade", "Use Json { ignoreUnknownKeys = true } cleanly.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "Backup & Config Sync", Ctrl.TOGGLE, "custom_793", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(794, "Show Override Count Badge in Config Hub", "Count active custom overrides per scope.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "Backup & Config Sync", Ctrl.READONLY_STATUS, "custom_794", Impl.IMPLEMENTED_AND_TESTED, default = "Computed Live"),

        // C. Search, Diagnostics & Full Reset (6)
        entry(795, "Global 800-Setting Fuzzy & Bilingual Search", "Search #001-800 by name, SET ID, category & EN/BN synonyms.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "Search & Diagnostics", Ctrl.TOGGLE, "custom_795", Impl.IMPLEMENTED_AND_TESTED, default = "true", synonyms = listOf("সার্চ", "search")),
        entry(796, "Show Implementation Status Badges Honestly", "Never disguise UI-only/planned settings as wired runtime.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "Search & Diagnostics", Ctrl.TOGGLE, "custom_796", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(797, "Catalog Integrity Check (19 Categories / 800 Items)", "Verify unique IDs 001..800 at build & test time.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "Search & Diagnostics", Ctrl.READONLY_STATUS, "custom_797", Impl.IMPLEMENTED_AND_TESTED, default = "800 / 800 Verified"),
        entry(798, "Reset Current Manga Overrides Completely", "Clear all per-manga settings back to Device/Global.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "Search & Diagnostics", Ctrl.EDITOR_ACTION, "reset_manga_scope_now", Impl.IMPLEMENTED_AND_TESTED, default = "Reset Manga"),
        entry(799, "Reset Device Overrides Completely", "Clear all device-level reader overrides cleanly.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "Search & Diagnostics", Ctrl.EDITOR_ACTION, "reset_device_scope_now", Impl.IMPLEMENTED_AND_TESTED, default = "Reset Device"),
        entry(800, "Reset All Global Reader Settings to Factory Defaults", "Restore all Global settings back to clean defaults.", Cat.CONFIGURATION_AND_CUSTOMIZATION, "Search & Diagnostics", Ctrl.EDITOR_ACTION, "reset_global_scope_now", Impl.IMPLEMENTED_AND_TESTED, default = "Factory Reset"),
    )
}
