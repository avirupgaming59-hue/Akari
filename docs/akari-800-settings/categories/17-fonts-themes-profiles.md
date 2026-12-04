# Fonts, Themes and Profiles

**Catalog range:** 721-751  
**Entries:** 31

## Category access

Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 721. Reader Font Selection

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_font_selection`
- **Function:** Applies reader font selection to the Novel Reader text renderer at the selected scope; never applies prose typography to Manga bitmaps.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 722. Reader Font Size

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_font_size`
- **Function:** Applies reader font size to the Novel Reader text renderer at the selected scope; never applies prose typography to Manga bitmaps.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 723. Reader Font Weight

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_font_weight`
- **Function:** Applies reader font weight to the Novel Reader text renderer at the selected scope; never applies prose typography to Manga bitmaps.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 724. Reader Font Scaling

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_font_scaling`
- **Function:** Applies reader font scaling to the Novel Reader text renderer at the selected scope; never applies prose typography to Manga bitmaps.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 725. Reader Language Selection

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_language_selection`
- **Function:** Controls reader language selection in the fonts, themes and profiles subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Validated text/path/language input
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 726. Reader Interface Language

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_interface_language`
- **Function:** Controls reader interface language in the fonts, themes and profiles subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Validated text/path/language input
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 727. Reader Theme Selection

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.reader_theme_selection`
- **Function:** Applies reader theme selection to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 728. Custom Reader Themes

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.custom_reader_themes`
- **Function:** Applies custom reader themes to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 729. Light Reader Theme

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.light_reader_theme`
- **Function:** Applies light reader theme to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 730. Dark Reader Theme

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.dark_reader_theme`
- **Function:** Applies dark reader theme to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 731. AMOLED Reader Theme

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.amoled_reader_theme`
- **Function:** Controls amoled reader theme through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 732. High Contrast Theme

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.high_contrast_theme`
- **Function:** Applies high contrast theme to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 733. Custom Theme Editor

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.custom_theme_editor`
- **Function:** Applies custom theme editor to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 734. Custom Theme Import

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.custom_theme_import`
- **Function:** Applies custom theme import to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Action/destination
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 735. Custom Theme Export

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.custom_theme_export`
- **Function:** Applies custom theme export to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Action/destination
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 736. System Theme Synchronization

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.system_theme_synchronization`
- **Function:** Applies system theme synchronization to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 737. Per-Series Reader Theme

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.per_series_reader_theme`
- **Function:** Applies per-series reader theme to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 738. Per-Book Reader Theme

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.per_book_reader_theme`
- **Function:** Applies per-book reader theme to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 739. Per-Device Reader Theme

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.per_device_reader_theme`
- **Function:** Applies per-device reader theme to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 740. Reading Profile Selection

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.reading_profile_selection`
- **Function:** Controls reading profile selection in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 741. Custom Reading Profiles

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.custom_reading_profiles`
- **Function:** Controls custom reading profiles in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 742. Automatic Reading Profile Switching

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.automatic_reading_profile_switching`
- **Function:** Controls automatic reading profile switching in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 743. Profile Based on Screen Size

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_based_on_screen_size`
- **Function:** Controls profile based on screen size through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Slider/bounded number
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 744. Profile Based on Orientation

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_based_on_orientation`
- **Function:** Controls profile based on orientation through supported display/window APIs, distinguishing software E-Ink styling from physical hardware.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 745. Profile Based on Device Type

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_based_on_device_type`
- **Function:** Controls profile based on device type in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 746. Profile Based on Content Type

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_based_on_content_type`
- **Function:** Controls profile based on content type in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 747. Profile Based on Reading Mode

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_based_on_reading_mode`
- **Function:** Controls profile based on reading mode in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 748. Profile Import

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_import`
- **Function:** Controls profile import in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Action/destination
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 749. Profile Export

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_export`
- **Function:** Controls profile export in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Action/destination
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 750. Profile Reset

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_reset`
- **Function:** Controls profile reset in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Action/destination
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 751. Profile Synchronization

- **Specification ID:** `akari.setting.17-fonts-themes-profiles.profile_synchronization`
- **Function:** Controls profile synchronization in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Appearance → Fonts/Themes/Profiles; Manga in reader drawer; Novel Reader → Aa/Typography; profiles from reader More. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

## Acceptance rules

1. Do not make every entry a Boolean. Choose a control based on the real meaning.
2. Preserve all catalog identities; document aliases and share backing state only when semantics are identical.
3. Do not apply Manga bitmap settings to Novel text or Video playback.
4. Hardware/provider limitations must be explicit, never simulated.
5. OCR/translation needs real providers and visible progress/errors.
6. A setting is complete only after actual behavior and persistence are tested.