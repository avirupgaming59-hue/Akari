# AKARI Manga Reader — 19-Category Drawer & 800-Setting Architecture

## 1. Architectural Overview

AKARI's Manga Reader Settings UI (`feature/readers`) organizes **800 numbered Manga Reader settings (`001–800` / `SET-001`..`SET-800`)** into **19 dedicated Category Drawers**, backed by AKARI's single canonical persistence engine in `core/media-contract` + `core/database`:

- **Single Canonical Storage Engine**:
  - Typed schema & enums: `MangaReaderSettings` and `MangaReaderOverride`
  - Repository & 3-scope resolution: `MangaReaderSettingsRepository` (`This Manga > Device Override > Global Default`)
  - Adapter bridge: `ReaderSettingStateAdapter` (reads/writes/resets both strongly typed fields and extended `customSettingValues` map without duplicating DataStore keys or breaking Room schema v5)
- **Strict Visual Separation**:
  - **Reader Settings Chrome**: Monochrome E-Ink–inspired high-contrast paper theme (`ReaderSettingsMonochromeTheme.kt`: `#FFFFFF` paper, `#111111` ink/borders, `3.dp` corner radius) confined solely to the Reader Settings overlay, drawers, and dedicated visual editors.
  - **Main App & Manga Artwork**: Preserves AKARI's global Material 3 themes and untouched full-color manga pages.

---

## 2. The 19 Mandatory Category Drawers (Total = 800 Settings)

| # | Exact Drawer Category Name | Range | Count | Hardware Gate | Dedicated Visual Editor |
|---:|---|---:|---:|---|---|
| 1 | **Reading System and Page Layout** | `001–050` | 50 | Standard Device | Double-Page Spread Preview |
| 2 | **Chapter and Reading Progression** | `051–100` | 50 | Standard Device | — |
| 3 | **Navigation** | `101–126` | 26 | Standard Device | — |
| 4 | **Touch and Gestures** | `127–162` | 36 | Standard Device | 3x3 Tap Zone Grid + Gesture Mapping |
| 5 | **Zoom and Magnification** | `163–222` | 60 | Standard Device | Zoom & Guided Panel View |
| 6 | **Keyboard, Mouse and Controller** | `223–246` | 24 | Hardware Gamepad (for controller items) | — |
| 7 | **Reader Interface** | `247–278` | 32 | Standard Device | — |
| 8 | **Display and Appearance** | `279–327` | 49 | Standard Device | Image Filter & Color Matrix |
| 9 | **Image Processing** | `328–380` | 53 | Standard Device | Crop & Margin Visualizer + Color Matrix |
| 10 | **E-Ink and Screen Optimization** | `381–425` | 45 | Real E-Ink / EPD Hardware | — |
| 11 | **Page Transitions and Preloading** | `426–445` | 20 | Standard Device | — |
| 12 | **Cache and Performance** | `446–493` | 48 | Standard Device | — |
| 13 | **Downloads** | `494–622` | 129 | Standard Device | Download Queue & Naming Rules |
| 14 | **Local Files and Library** | `623–660` | 38 | Standard Device | — |
| 15 | **Page Export and Annotation** | `661–693` | 33 | Standard Device / Stylus (for pen items) | — |
| 16 | **OCR and Translation** | `694–720` | 27 | Standard Device (ML Kit / AI Logic) | OCR & Translation Pipeline |
| 17 | **Fonts, Themes and Profiles** | `721–751` | 31 | Standard Device | Profiles & Theme Studio |
| 18 | **Tablet and Desktop** | `752–782` | 31 | Foldable Hinge / External Monitor | — |
| 19 | **Configuration and Customization** | `783–800` | 18 | Standard Device | — |
| | **TOTAL** | **`001–800`** | **800** | | |

---

## 3. Navigation, Subcategories & Global Search

### 3.1 Main Reader Settings Home (`Reader19CategoryHomeView`)
- Scope selector tabs (`Global` | `Device` | `This Manga`) with active override indicators and quick **Reset Scope** / **Quick Profiles**.
- **Global 800-Setting Search bar**: Searches across all 800 items simultaneously by:
  - Setting number (`001`, `#494`, `721`)
  - Spec ID (`SET-334`, `SET-694`)
  - Exact English setting title
  - Bilingual English + Bengali synonyms (e.g., `ট্যাপ জোন`, `ওসিআর`, `জুম`, `ডাউনলোড`)
  - Category and Subcategory names
- Displays each of the **19 Category Drawers** with icon, exact title, concise description, total settings count, honest implemented count, hardware/availability status badge, and open chevron.

### 3.2 Dedicated Category Drawer (`CategoryDrawerDetailView`)
- Back navigation (top button + Android `BackHandler`) back to the 19-category directory.
- Header with icon, exact category title, description, implemented/total count summary, and **Reset Category** action (protected by confirmation dialog).
- In-drawer **Category Search** filtering only settings within the active drawer.
- **Subcategory Collapsible Sections**: Prevents overwhelming long flat lists; auto-expands the target subcategory and highlights + scrolls to any setting selected from Global Search.
- **Individual Setting Rows**: Displays `SPEC-ID` (`#001 · SET-001`), exact setting name, concise description, current resolved value, honest implementation badge, hardware availability warning when gated, inline control (Switch, Choice chips, Slider, Stepper, Text Input, or Visual Editor launch), and single-setting **Reset**.

### 3.3 Responsive Adaptive Behavior
- **Compact Phones (`< 840.dp`)**: Opens full-height drawer screen (`Home` -> `Category Drawer` -> `Visual Editor`) with full `BackHandler` stack support.
- **Expanded Tablets / Desktop (`>= 840.dp`)**: Two-pane side-by-side layout displaying the 19-category rail on the left and the active Category Drawer on the right.

---

## 4. Dedicated Visual Setting Editors (`ReaderDedicatedEditors.kt`)

All 9 interactive visual editors operate in draft mode with **Live Preview**, **Apply**, **Cancel**, and **Reset**, preserving `>= 48.dp` touch targets:
1. `TAP_ZONE_GRID` — Interactive 3x3 Tap Grid editor with preset switching, H/V inversion, and per-cell action cycling.
2. `GESTURE_MAP` — Left/Right swipe, two-finger tap, swipe sensitivity, and long-press hold tuning.
3. `IMAGE_PROCESSING` — Grayscale, Color Inversion, High Contrast, Contrast Boost, Warm/Cool Color Temperature, and Blue Light scrim live preview.
4. `CROP_MARGIN` — Crop mode selector + live margin overlay box over a page frame (`Left / Top / Right / Bottom %`).
5. `DOUBLE_PAGE` — Interactive spread layout visualizer showing Single / Double / Auto spread pairing, cover offset, boundary isolation, and RTL/LTR order.
6. `GUIDED_VIEW` — Zoom start anchor, double-tap zoom scale, max zoom bound, and Guided Panel zoom controls preview.
7. `THEME_EDITOR` — 1-tap reading profile presets (`Default`, `Night OLED`, `Webtoon Flow`, `E-Ink Crisp`, `Tablet Spread`), background paper preset, and info-bar HUD toggles.
8. `DOWNLOAD_RULES` — Concurrent downloads, storage paths, archive packaging, retry rules, and Wi-Fi/battery conditions (`Downloads` settings `SET-494`..`SET-622`).
9. `OCR_PIPELINE` — Recognition script (`Japanese`, `Korean`, `Chinese`, `Latin`, `Devanagari`), auto-translate toggle, and live ML Kit + Gemini translation pipeline options (`OCR and Translation` settings `SET-694`..`SET-720`).

---

## 5. Honest Implementation & Hardware Gating

`DeviceHardwareDetector.detect(context)` inspects real Android capabilities at runtime (`EInkHardwareDetector`, `InputDevice.SOURCE_STYLUS`, `InputDevice.SOURCE_GAMEPAD`/`JOYSTICK`, `PackageManager.FEATURE_SENSOR_HINGE_ANGLE`, and `DisplayManager` external displays) without fabricated hardware results. Each `ReaderSettingEntry` declares an explicit `ReaderImplementationStatus` (`Implemented`, `Wired`, `Partial`, `Preference Only`, `Engine Ready`, `Needs External`, `Needs Permission`, or `Planned`) so users always know which settings run live in the viewport versus hardware-gated or extended configuration items.
