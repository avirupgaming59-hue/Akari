package akari.core.media.catalog

import akari.core.media.catalog.ReaderDrawerCategory as Cat
import akari.core.media.catalog.ReaderImplementationStatus as Impl
import akari.core.media.catalog.ReaderSettingControlType as Ctrl

internal object CatalogPart1LayoutAndProgression {

    fun entries(): List<ReaderSettingEntry> = cat1Layout() + cat2Progression() + cat3Navigation() + cat4Touch()

    // CATEGORY 01: Reading System and Page Layout (001-050 = 50 Settings)
    private fun cat1Layout(): List<ReaderSettingEntry> = listOf(
        // A. Reading Direction (6)
        entry(1, "Right-to-Left Reading", "Read manga pages from right to left.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Reading Direction", Ctrl.CHOICE, "reading_mode", Impl.IMPLEMENTED_AND_TESTED, listOf("RTL", "LTR", "Vertical", "Webtoon", "Gapped", "Waterfall"), "RTL", synonyms = listOf("ডান থেকে বাম", "manga direction", "rtl")),
        entry(2, "Left-to-Right Reading", "Read Western comics and manhua left to right.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Reading Direction", Ctrl.TOGGLE, "reading_mode_ltr", Impl.IMPLEMENTED_AND_TESTED, default = "false", synonyms = listOf("বাম থেকে ডান", "ltr", "comic")),
        entry(3, "Top-to-Bottom Reading", "Scroll or advance pages vertically downward.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Reading Direction", Ctrl.TOGGLE, "reading_mode_ttb", Impl.IMPLEMENTED_AND_TESTED, default = "false", synonyms = listOf("উপর থেকে নিচ", "vertical")),
        entry(4, "Bottom-to-Top Reading", "Reverse vertical pagination direction.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Reading Direction", Ctrl.TOGGLE, "custom_004", Impl.UI_ONLY, default = "false", synonyms = listOf("নিচ থেকে উপর")),
        entry(5, "Reading Direction Detection", "Infer direction from series metadata tags.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Reading Direction", Ctrl.TOGGLE, "custom_005", Impl.PARTIALLY_IMPLEMENTED, default = "true"),
        entry(6, "Automatic Manga Direction Detection", "Apply RTL automatically for Japanese manga.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Reading Direction", Ctrl.TOGGLE, "custom_006", Impl.PARTIALLY_IMPLEMENTED, default = "true", synonyms = listOf("স্বয়ংক্রিয় দিক")),

        // B. Reading Modes (7)
        entry(7, "Default Reading Mode", "Fallback reading mode for newly opened series.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Reading Modes", Ctrl.CHOICE, "reading_mode", Impl.IMPLEMENTED_AND_TESTED, listOf("RTL", "LTR", "Vertical", "Webtoon", "Gapped", "Waterfall"), "RTL", synonyms = listOf("পড়ার মোড", "reading mode")),
        entry(8, "Vertical Reading Mode", "Paged vertical swipe layout per screen.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Reading Modes", Ctrl.TOGGLE, "reading_mode_vertical", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(9, "Horizontal Reading Mode", "Standard horizontal page-by-page viewer.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Reading Modes", Ctrl.TOGGLE, "custom_009", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(10, "Webtoon Reading Mode", "Zero-gap continuous vertical strip for webtoons.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Reading Modes", Ctrl.TOGGLE, "reading_mode_webtoon", Impl.IMPLEMENTED_AND_TESTED, default = "false", synonyms = listOf("ওয়েবটুন", "webtoon")),
        entry(11, "Long Strip Reading Mode", "Vertical strip mode with configurable gaps.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Reading Modes", Ctrl.TOGGLE, "reading_mode_gapped", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(12, "Paged Reading Mode", "Discrete page snaps rather than continuous scroll.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Reading Modes", Ctrl.TOGGLE, "custom_012", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(13, "Continuous Scrolling", "Load subsequent chapters inline without breaks.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Reading Modes", Ctrl.TOGGLE, "reading_mode_waterfall", Impl.IMPLEMENTED_AND_TESTED, default = "false", synonyms = listOf("waterfall", "ধারাবাহিক স্ক্রল")),

        // C. Page Layout (5)
        entry(14, "Single Page Mode", "Render one page at a time in the viewport.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Layout", Ctrl.TOGGLE, "page_layout_single", Impl.IMPLEMENTED_AND_TESTED, default = "true", editor = ReaderDedicatedEditorType.DOUBLE_PAGE),
        entry(15, "Double Page Mode", "Pair adjacent pages side-by-side in spreads.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Layout", Ctrl.CHOICE, "page_layout", Impl.IMPLEMENTED_AND_TESTED, listOf("Single", "Double", "Auto Split"), "Single", synonyms = listOf("ডাবল পেজ", "spread", "two page"), editor = ReaderDedicatedEditorType.DOUBLE_PAGE),
        entry(16, "Automatic Double Page Mode", "Enable spreads on wide screens (>= 600dp).", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Layout", Ctrl.TOGGLE, "page_layout_auto", Impl.IMPLEMENTED_AND_TESTED, default = "false", editor = ReaderDedicatedEditorType.DOUBLE_PAGE),
        entry(17, "Double Page Manga Mode", "Invert spread order cleanly for RTL manga pairs.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Layout", Ctrl.TOGGLE, "invert_double_pages", Impl.IMPLEMENTED_AND_TESTED, default = "false", editor = ReaderDedicatedEditorType.DOUBLE_PAGE),
        entry(18, "Double Page with Cover", "Keep cover page solo before pairing pages 2-3.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Layout", Ctrl.TOGGLE, "shift_double_page_offset", Impl.IMPLEMENTED_AND_TESTED, default = "false", editor = ReaderDedicatedEditorType.DOUBLE_PAGE),

        // D. Cover and Page Isolation (4)
        entry(19, "Automatic Cover Detection", "Detect cover pages by aspect ratio or title index.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Cover and Page Isolation", Ctrl.TOGGLE, "custom_019", Impl.PARTIALLY_IMPLEMENTED, default = "true"),
        entry(20, "First Page Isolation", "Always render page 1 standalone in spreads.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Cover and Page Isolation", Ctrl.TOGGLE, "shift_double_page_offset", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(21, "Last Page Isolation", "Keep unmatched final page centered.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Cover and Page Isolation", Ctrl.TOGGLE, "custom_021", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(22, "Chapter Cover Isolation", "Never pair pages across chapter boundaries.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Cover and Page Isolation", Ctrl.TOGGLE, "isolate_chapter_boundaries", Impl.IMPLEMENTED_AND_TESTED, default = "true"),

        // E. Automatic Layout Detection (8)
        entry(23, "Automatic Reading Mode Detection", "Suggest webtoon or RTL mode from page dimensions.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Automatic Layout Detection", Ctrl.TOGGLE, "custom_023", Impl.UI_ONLY, default = "false"),
        entry(24, "Automatic Webtoon Detection", "Switch to Webtoon if vertical aspect ratio > 2.4.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Automatic Layout Detection", Ctrl.TOGGLE, "custom_024", Impl.UI_ONLY, default = "false"),
        entry(25, "Automatic Page Layout Detection", "Choose Single vs Spread dynamically per page.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Automatic Layout Detection", Ctrl.TOGGLE, "custom_025", Impl.PARTIALLY_IMPLEMENTED, default = "false"),
        entry(26, "Automatic Page Orientation Detection", "Normalize EXIF orientation tags during decode.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Automatic Layout Detection", Ctrl.TOGGLE, "custom_026", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(27, "Two-Page Spread Detection", "Detect wide stitched spreads automatically.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Automatic Layout Detection", Ctrl.TOGGLE, "custom_027", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(28, "Wide Page Handling", "Choose split, shrink, or pan behavior for wide images.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Automatic Layout Detection", Ctrl.CHOICE, "custom_028", Impl.IMPLEMENTED_AND_TESTED, listOf("Split", "Fit", "Original"), "Split"),
        entry(29, "Split Wide Pages", "Divide double-width scans into two single pages.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Automatic Layout Detection", Ctrl.TOGGLE, "split_wide_pages", Impl.IMPLEMENTED_AND_TESTED, default = "false", synonyms = listOf("বড় পেজ ভাগ")),
        entry(30, "Wide Page Split Direction", "Order halves by Follow Mode, RTL, or LTR.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Automatic Layout Detection", Ctrl.CHOICE, "wide_split_order", Impl.IMPLEMENTED_AND_TESTED, listOf("Follow Mode", "Right First", "Left First"), "Follow Mode"),

        // F. Margins, Spacing and Padding (9)
        entry(31, "Webtoon Padding", "Horizontal inset padding on Webtoon/Long Strip.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Margins, Spacing and Padding", Ctrl.SLIDER, "webtoon_padding_dp", Impl.IMPLEMENTED_AND_TESTED, default = "0", min = 0f, max = 48f, step = 2f, unit = "dp"),
        entry(32, "Webtoon Top Padding", "Extra whitespace above first chapter page.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Margins, Spacing and Padding", Ctrl.SLIDER, "custom_032", Impl.UI_ONLY, default = "0", min = 0f, max = 64f, step = 4f, unit = "dp"),
        entry(33, "Webtoon Bottom Padding", "Extra scroll buffer below last page.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Margins, Spacing and Padding", Ctrl.SLIDER, "custom_033", Impl.UI_ONLY, default = "24", min = 0f, max = 96f, step = 4f, unit = "dp"),
        entry(34, "Webtoon Side Margins", "Symmetric side gutter percentage for vertical strips.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Margins, Spacing and Padding", Ctrl.SLIDER, "custom_034", Impl.UI_ONLY, default = "0", min = 0f, max = 25f, step = 1f, unit = "%"),
        entry(35, "Continuous Mode Spacing", "Vertical gap between panels in Continuous Gapped mode.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Margins, Spacing and Padding", Ctrl.SLIDER, "webtoon_gap_dp", Impl.IMPLEMENTED_AND_TESTED, default = "12", min = 0f, max = 48f, step = 2f, unit = "dp"),
        entry(36, "Long Strip Gap", "Separator space between consecutive long strips.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Margins, Spacing and Padding", Ctrl.SLIDER, "custom_036", Impl.IMPLEMENTED_AND_TESTED, default = "12", min = 0f, max = 48f, step = 2f, unit = "dp"),
        entry(37, "Long Strip Side Margin", "Left/right margin width in Long Strip view.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Margins, Spacing and Padding", Ctrl.SLIDER, "custom_037", Impl.IMPLEMENTED_AND_TESTED, default = "0", min = 0f, max = 48f, step = 2f, unit = "dp"),
        entry(38, "Page Spacing", "Outer margin around single and double pages.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Margins, Spacing and Padding", Ctrl.SLIDER, "page_margin_dp", Impl.IMPLEMENTED_AND_TESTED, default = "0", min = 0f, max = 32f, step = 2f, unit = "dp"),
        entry(39, "Page Border Style", "Optional thin frame border around rendered pages.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Margins, Spacing and Padding", Ctrl.CHOICE, "custom_039", Impl.UI_ONLY, listOf("None", "Hairline Dark", "Hairline Light"), "None"),

        // G. Page Scaling and Alignment (11)
        entry(40, "Image Scale Type", "Master scaling behavior for paged manga.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Scaling and Alignment", Ctrl.CHOICE, "scale_type", Impl.IMPLEMENTED_AND_TESTED, listOf("Fit Screen", "Fit Width", "Fit Height", "Original", "Smart Fit", "Stretch"), "Fit Screen", synonyms = listOf("স্কেল", "fit")),
        entry(41, "Fit Screen", "Scale whole page inside viewport bounds.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Scaling and Alignment", Ctrl.TOGGLE, "custom_041", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(42, "Fit Width", "Stretch/fit horizontally to screen width.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Scaling and Alignment", Ctrl.TOGGLE, "custom_042", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(43, "Fit Height", "Stretch/fit vertically to screen height.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Scaling and Alignment", Ctrl.TOGGLE, "custom_043", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(44, "Original Size", "Render page 1:1 pixel ratio without scaling.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Scaling and Alignment", Ctrl.TOGGLE, "custom_044", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(45, "Smart Fit", "Fit wide spreads and fill width on portrait pages.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Scaling and Alignment", Ctrl.TOGGLE, "custom_045", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(46, "Stretch to Fill", "Stretch image bounds across full viewport.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Scaling and Alignment", Ctrl.TOGGLE, "custom_046", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(47, "Custom Aspect Ratio", "Override display aspect ratio multiplier.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Scaling and Alignment", Ctrl.CHOICE, "custom_047", Impl.UI_ONLY, listOf("Native", "4:3", "16:10"), "Native"),
        entry(48, "Preserve Aspect Ratio", "Lock original proportions unless Stretch is chosen.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Scaling and Alignment", Ctrl.TOGGLE, "custom_048", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(49, "Center Page Alignment", "Center smaller pages horizontally and vertically.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Scaling and Alignment", Ctrl.TOGGLE, "custom_049", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(50, "Page Anchor Position", "Initial alignment point when page exceeds screen.", Cat.READING_SYSTEM_AND_PAGE_LAYOUT, "Page Scaling and Alignment", Ctrl.CHOICE, "zoom_start", Impl.IMPLEMENTED_AND_TESTED, listOf("Auto", "Center", "Left", "Right"), "Auto"),
    )

    // CATEGORY 02: Chapter and Reading Progression (051-100 = 50 Settings)
    private fun cat2Progression(): List<ReaderSettingEntry> = listOf(
        // A. Chapter Navigation (10)
        entry(51, "Seamless Chapter Transition", "Automatically load next chapter when reaching end.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Navigation", Ctrl.TOGGLE, "seamless_chapter_transition", Impl.IMPLEMENTED_AND_TESTED, default = "true", synonyms = listOf("পরবর্তী অধ্যায়")),
        entry(52, "Chapter Transition Confirmation Prompt", "Ask before entering the next or previous chapter.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Navigation", Ctrl.TOGGLE, "chapter_transition_prompt", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(53, "Previous Chapter Jump Behavior", "Whether stepping back opens page 1 or last page.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Navigation", Ctrl.CHOICE, "custom_053", Impl.UI_ONLY, listOf("Last Page", "First Page"), "Last Page"),
        entry(54, "Next Chapter Quick Button", "Show quick jump button on final chapter page.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Navigation", Ctrl.TOGGLE, "custom_054", Impl.UI_ONLY, default = "true"),
        entry(55, "Waterfall Chapter Dividers", "Display chapter break headers in Waterfall scroll.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Navigation", Ctrl.TOGGLE, "custom_055", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(56, "Always Show Chapter Transition Card", "Insert transition card between all chapters.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Navigation", Ctrl.TOGGLE, "custom_056", Impl.PARTIALLY_IMPLEMENTED, default = "false"),
        entry(57, "Continuous Chapter Pre-Append", "Keep previous chapter buffered when scrolling backward.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Navigation", Ctrl.TOGGLE, "custom_057", Impl.UI_ONLY, default = "true"),
        entry(58, "Loop Chapter at End", "Wrap from final page back to page 1 of chapter.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Navigation", Ctrl.TOGGLE, "custom_058", Impl.UI_ONLY, default = "false"),
        entry(59, "Chapter Drawer Quick Switcher", "Open chapter list directly from reader top bar.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Navigation", Ctrl.TOGGLE, "custom_059", Impl.UI_ONLY, default = "true"),
        entry(60, "Restore Last Read Chapter", "Re-open last active chapter instead of chapter 1.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Navigation", Ctrl.TOGGLE, "custom_060", Impl.IMPLEMENTED_AND_TESTED, default = "true"),

        // B. Chapter Filtering & Skipping (10)
        entry(61, "Skip Read Chapters", "Jump over chapters already marked as completed.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Filtering & Skipping", Ctrl.TOGGLE, "skip_read_chapters", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(62, "Skip Filtered Chapters", "Exclude chapters flagged with [filtered] tags.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Filtering & Skipping", Ctrl.TOGGLE, "skip_filtered_chapters", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(63, "Skip Duplicate Chapters", "Skip repeated scanlator uploads of same chapter number.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Filtering & Skipping", Ctrl.TOGGLE, "skip_duplicate_chapters", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(64, "Preferred Scanlator Group Priority", "Prefer matching scanlator group on duplicates.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Filtering & Skipping", Ctrl.CHOICE, "custom_064", Impl.UI_ONLY, listOf("Newest", "Highest Pages", "Saved Group"), "Newest"),
        entry(65, "Skip Filler / Omake Chapters", "Skip bonus extra chapters during continuous play.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Filtering & Skipping", Ctrl.TOGGLE, "custom_065", Impl.UI_ONLY, default = "false"),
        entry(66, "Auto-Skip Translators Credit Page", "Skip standalone credit page at chapter start/end.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Filtering & Skipping", Ctrl.TOGGLE, "custom_066", Impl.UI_ONLY, default = "false"),
        entry(67, "Chapter Sort Order", "Sort chapter progression ascending or descending.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Filtering & Skipping", Ctrl.CHOICE, "custom_067", Impl.IMPLEMENTED_AND_TESTED, listOf("Ascending", "Descending"), "Ascending"),
        entry(68, "Skip Locked / Unpurchased Chapters", "Auto-advance past inaccessible web chapters.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Filtering & Skipping", Ctrl.TOGGLE, "custom_068", Impl.UI_ONLY, default = "false"),
        entry(69, "Volume Grouping in Continuity", "Respect volume boundaries while stepping chapters.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Filtering & Skipping", Ctrl.TOGGLE, "custom_069", Impl.UI_ONLY, default = "false"),
        entry(70, "Skip Unread Gap Warning", "Warn before skipping missing chapter numbers.", Cat.CHAPTER_AND_READING_PROGRESSION, "Chapter Filtering & Skipping", Ctrl.TOGGLE, "custom_070", Impl.UI_ONLY, default = "true"),

        // C. Reading State & Progress Persistence (10)
        entry(71, "Save Reading Progress Automatically", "Persist page index continuously to Room DB.", Cat.CHAPTER_AND_READING_PROGRESSION, "Reading State & Progress", Ctrl.TOGGLE, "custom_071", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(72, "Mark Chapter Read on Final Page", "Set isRead = true as soon as last page opens.", Cat.CHAPTER_AND_READING_PROGRESSION, "Reading State & Progress", Ctrl.TOGGLE, "custom_072", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(73, "Mark Previous Chapters Read", "Optionally mark earlier chapters read on jump.", Cat.CHAPTER_AND_READING_PROGRESSION, "Reading State & Progress", Ctrl.TOGGLE, "custom_073", Impl.UI_ONLY, default = "false"),
        entry(74, "Track Read Progress in Double-Page Spread", "Advance progress by rightmost/final page in spread.", Cat.CHAPTER_AND_READING_PROGRESSION, "Reading State & Progress", Ctrl.TOGGLE, "custom_074", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(75, "Incognito Reading Session", "Pause writing to History & chapter read state.", Cat.CHAPTER_AND_READING_PROGRESSION, "Reading State & Progress", Ctrl.TOGGLE, "custom_075", Impl.UI_ONLY, default = "false", synonyms = listOf("গোপন মোড", "incognito")),
        entry(76, "Reset Chapter Progress Threshold", "Minimum page % before partial progress saves.", Cat.CHAPTER_AND_READING_PROGRESSION, "Reading State & Progress", Ctrl.SLIDER, "custom_076", Impl.UI_ONLY, default = "1", min = 0f, max = 50f, step = 5f, unit = "%"),
        entry(77, "Keep Progress Across Re-Downloads", "Retain page cursor when chapter files refresh.", Cat.CHAPTER_AND_READING_PROGRESSION, "Reading State & Progress", Ctrl.TOGGLE, "custom_077", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(78, "Resume Exact Webtoon Scroll Pixel", "Restore vertical pixel offset instead of page top.", Cat.CHAPTER_AND_READING_PROGRESSION, "Reading State & Progress", Ctrl.TOGGLE, "custom_078", Impl.PARTIALLY_IMPLEMENTED, default = "true"),
        entry(79, "Mark Completed Series Automatically", "Flag series Completed when all chapters are read.", Cat.CHAPTER_AND_READING_PROGRESSION, "Reading State & Progress", Ctrl.TOGGLE, "custom_079", Impl.UI_ONLY, default = "false"),
        entry(80, "Revision Timestamp Conflict Resolution", "Prefer higher revision/progress on sync merge.", Cat.CHAPTER_AND_READING_PROGRESSION, "Reading State & Progress", Ctrl.TOGGLE, "custom_080", Impl.IMPLEMENTED_AND_TESTED, default = "true"),

        // D. Bookmarks & Page Markers (10)
        entry(81, "Quick Page Bookmark Toggle", "Allow instant bookmark toggling from top toolbar.", Cat.CHAPTER_AND_READING_PROGRESSION, "Bookmarks & Markers", Ctrl.TOGGLE, "custom_081", Impl.IMPLEMENTED_AND_TESTED, default = "true", synonyms = listOf("বুকমার্ক", "bookmark")),
        entry(82, "Auto-Bookmark Before Jumping Chapters", "Drop temporary marker before manual jump.", Cat.CHAPTER_AND_READING_PROGRESSION, "Bookmarks & Markers", Ctrl.TOGGLE, "custom_082", Impl.UI_ONLY, default = "false"),
        entry(83, "Bookmark Specific Page Index", "Store exact page number inside chapter bookmark.", Cat.CHAPTER_AND_READING_PROGRESSION, "Bookmarks & Markers", Ctrl.TOGGLE, "custom_083", Impl.PARTIALLY_IMPLEMENTED, default = "true"),
        entry(84, "Show Bookmark Ribbon on Reader Edge", "Highlight bookmarked chapters in top chrome.", Cat.CHAPTER_AND_READING_PROGRESSION, "Bookmarks & Markers", Ctrl.TOGGLE, "custom_084", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(85, "Confirm Before Removing Bookmark", "Show confirmation prompt when un-bookmarking.", Cat.CHAPTER_AND_READING_PROGRESSION, "Bookmarks & Markers", Ctrl.TOGGLE, "custom_085", Impl.UI_ONLY, default = "false"),
        entry(86, "Sync Bookmarks in Encrypted Backup", "Include chapter bookmarks in .akaribk exports.", Cat.CHAPTER_AND_READING_PROGRESSION, "Bookmarks & Markers", Ctrl.TOGGLE, "custom_086", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(87, "Quick Jump Between Bookmarks", "Cycle forward/backward through bookmarked chapters.", Cat.CHAPTER_AND_READING_PROGRESSION, "Bookmarks & Markers", Ctrl.TOGGLE, "custom_087", Impl.UI_ONLY, default = "true"),
        entry(88, "Double-Tap Border to Bookmark", "Optional edge gesture for instant bookmark.", Cat.CHAPTER_AND_READING_PROGRESSION, "Bookmarks & Markers", Ctrl.TOGGLE, "custom_088", Impl.UI_ONLY, default = "false"),
        entry(89, "Highlight Favorite Panels in Summary", "Group bookmarked pages in chapter overview.", Cat.CHAPTER_AND_READING_PROGRESSION, "Bookmarks & Markers", Ctrl.TOGGLE, "custom_089", Impl.NOT_IMPLEMENTED, default = "false"),
        entry(90, "Filter Library by Bookmarked Chapters", "Allow library filter chip for bookmarked entries.", Cat.CHAPTER_AND_READING_PROGRESSION, "Bookmarks & Markers", Ctrl.TOGGLE, "custom_090", Impl.IMPLEMENTED_AND_TESTED, default = "true"),

        // E. History, Tracking & Statistics (10)
        entry(91, "Record Reading History", "Log opened chapters to local Reading History.", Cat.CHAPTER_AND_READING_PROGRESSION, "History & Tracking", Ctrl.TOGGLE, "custom_091", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(92, "Aggregate Series History Entry", "Group multiple chapter reads under latest entry.", Cat.CHAPTER_AND_READING_PROGRESSION, "History & Tracking", Ctrl.TOGGLE, "custom_092", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(93, "Reading Timer Tracking", "Track active minutes spent reading per session.", Cat.CHAPTER_AND_READING_PROGRESSION, "History & Tracking", Ctrl.TOGGLE, "custom_093", Impl.UI_ONLY, default = "true"),
        entry(94, "Show Remaining Pages Count", "Display remaining pages countdown in info bar.", Cat.CHAPTER_AND_READING_PROGRESSION, "History & Tracking", Ctrl.TOGGLE, "custom_094", Impl.UI_ONLY, default = "false"),
        entry(95, "Show Chapter Percentage Completed", "Show percentage beside page fraction.", Cat.CHAPTER_AND_READING_PROGRESSION, "History & Tracking", Ctrl.TOGGLE, "custom_095", Impl.UI_ONLY, default = "false"),
        entry(96, "Local Progress Backup Hook", "Mark progress record dirty for cloud sync job.", Cat.CHAPTER_AND_READING_PROGRESSION, "History & Tracking", Ctrl.TOGGLE, "custom_096", Impl.PARTIALLY_IMPLEMENTED, default = "true"),
        entry(97, "Auto-Update Tracker After Chapter", "Sync progress to configured tracker service.", Cat.CHAPTER_AND_READING_PROGRESSION, "History & Tracking", Ctrl.TOGGLE, "custom_097", Impl.DEPENDENCY_REQUIRED, default = "false"),
        entry(98, "Pause Reading Timer on Idle", "Stop session timer after 60s without input.", Cat.CHAPTER_AND_READING_PROGRESSION, "History & Tracking", Ctrl.TOGGLE, "custom_098", Impl.UI_ONLY, default = "true"),
        entry(99, "Auto-Mark Re-Read Counter", "Increment re-read count on completed series.", Cat.CHAPTER_AND_READING_PROGRESSION, "History & Tracking", Ctrl.TOGGLE, "custom_099", Impl.UI_ONLY, default = "false"),
        entry(100, "Clear Chapter History Entry Action", "Allow removing current series from history inside menu.", Cat.CHAPTER_AND_READING_PROGRESSION, "History & Tracking", Ctrl.TOGGLE, "custom_100", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
    )

    // CATEGORY 03: Navigation (101-126 = 26 Settings)
    private fun cat3Navigation(): List<ReaderSettingEntry> = listOf(
        // A. Navigation Input & Mode (7)
        entry(101, "Navigation Input Method", "Choose Tap & Swipe, Swipe only, or Tap only.", Cat.NAVIGATION, "Input Method", Ctrl.CHOICE, "navigation_method", Impl.IMPLEMENTED_AND_TESTED, listOf("Tap & Swipe", "Swipe", "Tap"), "Tap & Swipe", synonyms = listOf("নেভিগেশন", "navigation")),
        entry(102, "Swipe Page Turn", "Enable horizontal or vertical finger swipe turns.", Cat.NAVIGATION, "Input Method", Ctrl.TOGGLE, "custom_102", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(103, "Tap Zone Page Turn", "Allow tapping screen zones to step pages.", Cat.NAVIGATION, "Input Method", Ctrl.TOGGLE, "custom_103", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(104, "Snap to Page Boundaries", "Always settle pager cleanly onto page edges.", Cat.NAVIGATION, "Input Method", Ctrl.TOGGLE, "custom_104", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(105, "Invert Navigation Direction", "Reverse next/previous page turn directions.", Cat.NAVIGATION, "Input Method", Ctrl.TOGGLE, "custom_105", Impl.UI_ONLY, default = "false"),
        entry(106, "Allow Fling Multi-Page Skip", "Allow fast swipe fling in scroll mode.", Cat.NAVIGATION, "Input Method", Ctrl.TOGGLE, "custom_106", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(107, "Lock Page Turn While Zoomed", "Pan inside zoomed image before turning page.", Cat.NAVIGATION, "Input Method", Ctrl.TOGGLE, "custom_107", Impl.IMPLEMENTED_AND_TESTED, default = "true"),

        // B. Hardware Volume & Physical Keys (7)
        entry(108, "Volume Key Navigation", "Use hardware volume up/down to flip pages.", Cat.NAVIGATION, "Hardware Volume Keys", Ctrl.TOGGLE, "volume_key_nav", Impl.IMPLEMENTED_AND_TESTED, default = "false", synonyms = listOf("ভলিউম বাটন", "volume keys")),
        entry(109, "Invert Volume Keys", "Swap Volume Up and Volume Down directions.", Cat.NAVIGATION, "Hardware Volume Keys", Ctrl.TOGGLE, "invert_volume_keys", Impl.IMPLEMENTED_AND_TESTED, default = "false"),
        entry(110, "Volume Key Page Step Count", "Pages skipped per volume key press (1-3).", Cat.NAVIGATION, "Hardware Volume Keys", Ctrl.STEPPER, "volume_step_pages", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "1", min = 1f, max = 3f, step = 1f, unit = "pg"),
        entry(111, "Long-Hold Volume Key Rapid Scroll", "Repeat page turn while holding volume rocker.", Cat.NAVIGATION, "Hardware Volume Keys", Ctrl.TOGGLE, "custom_111", Impl.UI_ONLY, default = "false"),
        entry(112, "Suppress System Volume HUD", "Consume volume key press silently inside reader.", Cat.NAVIGATION, "Hardware Volume Keys", Ctrl.TOGGLE, "custom_112", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(113, "Scroll Distance per Key in Webtoon", "Viewport fraction scrolled per key step.", Cat.NAVIGATION, "Hardware Volume Keys", Ctrl.SLIDER, "custom_113", Impl.UI_ONLY, default = "65", min = 20f, max = 100f, step = 5f, unit = "%"),
        entry(114, "Auto-Scroll Playback Toggle", "Slowly scroll Webtoon strips hands-free.", Cat.NAVIGATION, "Hardware Volume Keys", Ctrl.TOGGLE, "custom_114", Impl.NOT_IMPLEMENTED, default = "false", synonyms = listOf("অটো স্ক্রল", "auto scroll")),

        // C. Scroll & Paging Mechanics (6)
        entry(115, "Page Turn Animation Style", "Visual transition between paged screens.", Cat.NAVIGATION, "Scroll & Paging Mechanics", Ctrl.CHOICE, "page_transition", Impl.IMPLEMENTED_AND_TESTED, listOf("Slide", "Instant", "Fade"), "Slide"),
        entry(116, "Auto-Scroll Speed", "Pixels per second for hands-free auto scroll.", Cat.NAVIGATION, "Scroll & Paging Mechanics", Ctrl.SLIDER, "custom_116", Impl.NOT_IMPLEMENTED, default = "40", min = 10f, max = 120f, step = 5f, unit = "px/s"),
        entry(117, "Page Slider Seekbar Navigation", "Scrub across pages with bottom slider.", Cat.NAVIGATION, "Scroll & Paging Mechanics", Ctrl.TOGGLE, "show_page_slider", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "true"),
        entry(118, "RTL Slider Reversal", "Orient seekbar right-to-left in RTL manga mode.", Cat.NAVIGATION, "Scroll & Paging Mechanics", Ctrl.TOGGLE, "custom_118", Impl.UI_ONLY, default = "true"),
        entry(119, "Smooth Scroll vs Instant Jump on Seek", "Animate jump when dragging page slider.", Cat.NAVIGATION, "Scroll & Paging Mechanics", Ctrl.TOGGLE, "custom_119", Impl.UI_ONLY, default = "false"),
        entry(120, "Overscroll Edge Bounce Effect", "Show edge glow when pulling past chapter ends.", Cat.NAVIGATION, "Scroll & Paging Mechanics", Ctrl.TOGGLE, "custom_120", Impl.IMPLEMENTED_AND_TESTED, default = "true"),

        // D. Quick Jump & Shortcuts (6)
        entry(121, "Show Quick RTL/LTR/Webtoon Pills", "Display 1-tap mode switcher pills in bottom bar.", Cat.NAVIGATION, "Quick Jump & Shortcuts", Ctrl.TOGGLE, "custom_121", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(122, "Quick Chapter Jump Back Button", "Jump back to page before using seekbar.", Cat.NAVIGATION, "Quick Jump & Shortcuts", Ctrl.TOGGLE, "custom_122", Impl.UI_ONLY, default = "false"),
        entry(123, "Back Gesture Closes Chrome First", "First system Back closes overlay/chrome before exiting.", Cat.NAVIGATION, "Quick Jump & Shortcuts", Ctrl.TOGGLE, "custom_123", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(124, "Back Double-Tap Exit Confirmation", "Require second Back press to leave reader.", Cat.NAVIGATION, "Quick Jump & Shortcuts", Ctrl.TOGGLE, "custom_124", Impl.UI_ONLY, default = "false"),
        entry(125, "Jump to Page Dialog", "Tap page number to type exact target page.", Cat.NAVIGATION, "Quick Jump & Shortcuts", Ctrl.TOGGLE, "custom_125", Impl.UI_ONLY, default = "true"),
        entry(126, "Chapter Boundary Edge Vibration", "Haptic tick at first and last page of chapter.", Cat.NAVIGATION, "Quick Jump & Shortcuts", Ctrl.TOGGLE, "custom_126", Impl.UI_ONLY, default = "false"),
    )

    // CATEGORY 04: Touch and Gestures (127-162 = 36 Settings)
    private fun cat4Touch(): List<ReaderSettingEntry> = listOf(
        // A. Tap Zone Presets (8)
        entry(127, "Tap Zone Layout Preset", "Select predefined 3x3 tap zone mapping.", Cat.TOUCH_AND_GESTURES, "Tap Zone Presets", Ctrl.CHOICE, "tap_zone_preset", Impl.IMPLEMENTED_AND_TESTED, listOf("Default", "L-Shape", "Kindle", "Edge", "Side Split", "Off"), "Default", synonyms = listOf("ট্যাপ জোন", "tap zone"), editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),
        entry(128, "Invert Tap Zone Horizontal", "Mirror left and right tap columns.", Cat.TOUCH_AND_GESTURES, "Tap Zone Presets", Ctrl.TOGGLE, "invert_tap_h", Impl.IMPLEMENTED_AND_TESTED, default = "false", editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),
        entry(129, "Invert Tap Zone Vertical", "Mirror top and bottom tap rows.", Cat.TOUCH_AND_GESTURES, "Tap Zone Presets", Ctrl.TOGGLE, "invert_tap_v", Impl.IMPLEMENTED_AND_TESTED, default = "false", editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),
        entry(130, "Show Tap Zone Overlay Hints", "Draw translucent 3x3 zone guide over pages.", Cat.TOUCH_AND_GESTURES, "Tap Zone Presets", Ctrl.TOGGLE, "show_tap_hints", Impl.IMPLEMENTED_AND_TESTED, default = "false", editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),
        entry(131, "Tap Zone Tint Flash on Press", "Flash subtle feedback box when zone tapped.", Cat.TOUCH_AND_GESTURES, "Tap Zone Presets", Ctrl.TOGGLE, "custom_131", Impl.UI_ONLY, default = "false"),
        entry(132, "Center Zone Action Override", "Customize center tile action directly.", Cat.TOUCH_AND_GESTURES, "Tap Zone Presets", Ctrl.EDITOR_ACTION, "tap_grid_editor", Impl.IMPLEMENTED_AND_TESTED, default = "Open 3x3 Editor", editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),
        entry(133, "Webtoon Tap Zone Mode", "Use top/bottom vertical tap zones in Webtoon mode.", Cat.TOUCH_AND_GESTURES, "Tap Zone Presets", Ctrl.CHOICE, "custom_133", Impl.PARTIALLY_IMPLEMENTED, listOf("Default", "Vertical 3-Row", "Disabled"), "Default"),
        entry(134, "Hide Overlay Hints After First Turn", "Dismiss visual tap guide automatically after 1 tap.", Cat.TOUCH_AND_GESTURES, "Tap Zone Presets", Ctrl.TOGGLE, "custom_134", Impl.UI_ONLY, default = "false"),

        // B. 3x3 Custom Tap Zone Grid (9)
        entry(135, "Top-Left Zone Action", "Assign action to grid cell (0,0).", Cat.TOUCH_AND_GESTURES, "3x3 Custom Tap Zone Grid", Ctrl.CHOICE, "tap_cell_0", Impl.IMPLEMENTED_AND_TESTED, listOf("Next", "Prev", "Menu", "Zoom", "Settings", "None"), "Prev", editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),
        entry(136, "Top-Center Zone Action", "Assign action to grid cell (0,1).", Cat.TOUCH_AND_GESTURES, "3x3 Custom Tap Zone Grid", Ctrl.CHOICE, "tap_cell_1", Impl.IMPLEMENTED_AND_TESTED, listOf("Next", "Prev", "Menu", "Zoom", "Settings", "None"), "Menu", editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),
        entry(137, "Top-Right Zone Action", "Assign action to grid cell (0,2).", Cat.TOUCH_AND_GESTURES, "3x3 Custom Tap Zone Grid", Ctrl.CHOICE, "tap_cell_2", Impl.IMPLEMENTED_AND_TESTED, listOf("Next", "Prev", "Menu", "Zoom", "Settings", "None"), "Next", editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),
        entry(138, "Middle-Left Zone Action", "Assign action to grid cell (1,0).", Cat.TOUCH_AND_GESTURES, "3x3 Custom Tap Zone Grid", Ctrl.CHOICE, "tap_cell_3", Impl.IMPLEMENTED_AND_TESTED, listOf("Next", "Prev", "Menu", "Zoom", "Settings", "None"), "Prev", editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),
        entry(139, "Center Zone Action", "Assign action to grid cell (1,1).", Cat.TOUCH_AND_GESTURES, "3x3 Custom Tap Zone Grid", Ctrl.CHOICE, "tap_cell_4", Impl.IMPLEMENTED_AND_TESTED, listOf("Next", "Prev", "Menu", "Zoom", "Settings", "None"), "Menu", editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),
        entry(140, "Middle-Right Zone Action", "Assign action to grid cell (1,2).", Cat.TOUCH_AND_GESTURES, "3x3 Custom Tap Zone Grid", Ctrl.CHOICE, "tap_cell_5", Impl.IMPLEMENTED_AND_TESTED, listOf("Next", "Prev", "Menu", "Zoom", "Settings", "None"), "Next", editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),
        entry(141, "Bottom-Left Zone Action", "Assign action to grid cell (2,0).", Cat.TOUCH_AND_GESTURES, "3x3 Custom Tap Zone Grid", Ctrl.CHOICE, "tap_cell_6", Impl.IMPLEMENTED_AND_TESTED, listOf("Next", "Prev", "Menu", "Zoom", "Settings", "None"), "Prev", editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),
        entry(142, "Bottom-Center Zone Action", "Assign action to grid cell (2,1).", Cat.TOUCH_AND_GESTURES, "3x3 Custom Tap Zone Grid", Ctrl.CHOICE, "tap_cell_7", Impl.IMPLEMENTED_AND_TESTED, listOf("Next", "Prev", "Menu", "Zoom", "Settings", "None"), "Menu", editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),
        entry(143, "Bottom-Right Zone Action", "Assign action to grid cell (2,2).", Cat.TOUCH_AND_GESTURES, "3x3 Custom Tap Zone Grid", Ctrl.CHOICE, "tap_cell_8", Impl.IMPLEMENTED_AND_TESTED, listOf("Next", "Prev", "Menu", "Zoom", "Settings", "None"), "Next", editor = ReaderDedicatedEditorType.TAP_ZONE_GRID),

        // C. Swipe & Sensitivity Controls (9)
        entry(144, "Swipe Sensitivity Multiplier", "Adjust touch drag distance required to flip pages.", Cat.TOUCH_AND_GESTURES, "Swipe & Sensitivity", Ctrl.SLIDER, "swipe_sensitivity", Impl.IMPLEMENTED_AND_TESTED, default = "1.0", min = 0.5f, max = 2.0f, step = 0.1f, unit = "x", editor = ReaderDedicatedEditorType.GESTURE_MAP),
        entry(145, "Swipe Left Action", "Configure custom action on horizontal left swipe.", Cat.TOUCH_AND_GESTURES, "Swipe & Sensitivity", Ctrl.CHOICE, "gesture_left_swipe", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, listOf("Next Page", "Prev Page", "Toggle Menu", "Open OCR", "None"), "Next Page", editor = ReaderDedicatedEditorType.GESTURE_MAP),
        entry(146, "Swipe Right Action", "Configure custom action on horizontal right swipe.", Cat.TOUCH_AND_GESTURES, "Swipe & Sensitivity", Ctrl.CHOICE, "gesture_right_swipe", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, listOf("Prev Page", "Next Page", "Toggle Menu", "Open Settings", "None"), "Prev Page", editor = ReaderDedicatedEditorType.GESTURE_MAP),
        entry(147, "Two-Finger Tap Action", "Action triggered when tapping with two fingers.", Cat.TOUCH_AND_GESTURES, "Swipe & Sensitivity", Ctrl.CHOICE, "gesture_two_finger_tap", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, listOf("Toggle Menu", "Reset Zoom", "Open OCR", "Bookmark", "None"), "Toggle Menu", editor = ReaderDedicatedEditorType.GESTURE_MAP),
        entry(148, "Edge Brightness Drag Gesture", "Drag along left edge up/down to adjust brightness.", Cat.TOUCH_AND_GESTURES, "Swipe & Sensitivity", Ctrl.TOGGLE, "custom_148", Impl.UI_ONLY, default = "false"),
        entry(149, "Edge Margin Deadzone", "Ignore accidental palm touches near screen edge.", Cat.TOUCH_AND_GESTURES, "Swipe & Sensitivity", Ctrl.SLIDER, "custom_149", Impl.UI_ONLY, default = "0", min = 0f, max = 32f, step = 2f, unit = "dp"),
        entry(150, "Diagonal Swipe Angle Tolerance", "Max angle deviation accepted as horizontal swipe.", Cat.TOUCH_AND_GESTURES, "Swipe & Sensitivity", Ctrl.SLIDER, "custom_150", Impl.UI_ONLY, default = "35", min = 15f, max = 60f, step = 5f, unit = "deg"),
        entry(151, "Pull-Down Header Reveal", "Pull downward from top edge to reveal top bar.", Cat.TOUCH_AND_GESTURES, "Swipe & Sensitivity", Ctrl.TOGGLE, "custom_151", Impl.UI_ONLY, default = "true"),
        entry(152, "Fling Velocity Threshold", "Minimum fling velocity to turn page cleanly.", Cat.TOUCH_AND_GESTURES, "Swipe & Sensitivity", Ctrl.SLIDER, "custom_152", Impl.UI_ONLY, default = "1.0", min = 0.5f, max = 2.0f, step = 0.1f, unit = "x"),

        // D. Long-Press & Multi-Touch Actions (10)
        entry(153, "Long-Press Page Action Sheet", "Open Save, Share, Copy & Set Cover sheet on hold.", Cat.TOUCH_AND_GESTURES, "Long-Press & Multi-Touch", Ctrl.TOGGLE, "long_tap_dialog", Impl.IMPLEMENTED_AND_TESTED, default = "true", synonyms = listOf("লং প্রেস", "long press")),
        entry(154, "Long-Press Trigger Delay", "Hold duration in milliseconds before long-press fires.", Cat.TOUCH_AND_GESTURES, "Long-Press & Multi-Touch", Ctrl.SLIDER, "tap_hold_ms", Impl.IMPLEMENTED_BUT_NOT_FULLY_VERIFIED, default = "450", min = 250f, max = 1000f, step = 50f, unit = "ms", editor = ReaderDedicatedEditorType.GESTURE_MAP),
        entry(155, "Two-Finger Long Press for OCR", "Run bubble OCR scan on two-finger hold.", Cat.TOUCH_AND_GESTURES, "Long-Press & Multi-Touch", Ctrl.TOGGLE, "custom_155", Impl.UI_ONLY, default = "false"),
        entry(156, "Three-Finger Tap for Fullscreen", "Toggle distraction-free immersive mode.", Cat.TOUCH_AND_GESTURES, "Long-Press & Multi-Touch", Ctrl.TOGGLE, "custom_156", Impl.UI_ONLY, default = "false"),
        entry(157, "Long-Press Text Bubble Auto-OCR", "Trigger local OCR directly under held coordinates.", Cat.TOUCH_AND_GESTURES, "Long-Press & Multi-Touch", Ctrl.TOGGLE, "custom_157", Impl.PARTIALLY_IMPLEMENTED, default = "false"),
        entry(158, "Quick Hold-and-Drag Scrubbing", "Hold slider area and slide for fine page selection.", Cat.TOUCH_AND_GESTURES, "Long-Press & Multi-Touch", Ctrl.TOGGLE, "custom_158", Impl.IMPLEMENTED_AND_TESTED, default = "true"),
        entry(159, "Disable Touch While Stylus Near", "Palm rejection when active pen hovers nearby.", Cat.TOUCH_AND_GESTURES, "Long-Press & Multi-Touch", Ctrl.TOGGLE, "custom_159", Impl.NOT_IMPLEMENTED, default = "false", hw = HardwareRequirement.SPEN_STYLUS),
        entry(160, "Tap-to-Wake Chrome Fade Delay", "Short delay to distinguish single vs double tap.", Cat.TOUCH_AND_GESTURES, "Long-Press & Multi-Touch", Ctrl.SLIDER, "custom_160", Impl.UI_ONLY, default = "180", min = 100f, max = 350f, step = 20f, unit = "ms"),
        entry(161, "Haptic Feedback on Tap Action", "Vibrate gently on tap zone page turn.", Cat.TOUCH_AND_GESTURES, "Long-Press & Multi-Touch", Ctrl.TOGGLE, "custom_161", Impl.UI_ONLY, default = "false"),
        entry(162, "Disable All Touch Gestures (Lock Mode)", "Lock screen touches except hardware keys & unlock pill.", Cat.TOUCH_AND_GESTURES, "Long-Press & Multi-Touch", Ctrl.TOGGLE, "custom_162", Impl.UI_ONLY, default = "false"),
    )
}
