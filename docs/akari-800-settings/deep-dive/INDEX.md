# Deep Dive Index — All 800 Akari Settings

Every numbered setting has an expanded behavior contract in its matching category file.

| # | Category | Entry count | Detailed specification |
|---:|---|---:|---|
| 1 | Reading System and Page Layout | 50 | [Open](01-reading-system-page-layout-DETAILED.md) |
| 2 | Chapter and Reading Progression | 50 | [Open](02-chapter-reading-progression-DETAILED.md) |
| 3 | Navigation | 26 | [Open](03-navigation-DETAILED.md) |
| 4 | Touch and Gestures | 36 | [Open](04-touch-gestures-DETAILED.md) |
| 5 | Zoom and Magnification | 60 | [Open](05-zoom-magnification-DETAILED.md) |
| 6 | Keyboard, Mouse and Controller | 24 | [Open](06-keyboard-mouse-controller-DETAILED.md) |
| 7 | Reader Interface | 32 | [Open](07-reader-interface-DETAILED.md) |
| 8 | Display and Appearance | 49 | [Open](08-display-appearance-DETAILED.md) |
| 9 | Image Processing | 53 | [Open](09-image-processing-DETAILED.md) |
| 10 | E-Ink and Screen Optimization | 45 | [Open](10-eink-screen-optimization-DETAILED.md) |
| 11 | Page Transitions and Preloading | 20 | [Open](11-transitions-preloading-DETAILED.md) |
| 12 | Cache and Performance | 48 | [Open](12-cache-performance-DETAILED.md) |
| 13 | Downloads | 129 | [Open](13-downloads-DETAILED.md) |
| 14 | Local Files and Library | 38 | [Open](14-local-files-library-DETAILED.md) |
| 15 | Page Export and Annotation | 33 | [Open](15-page-export-annotation-DETAILED.md) |
| 16 | OCR and Translation | 27 | [Open](16-ocr-translation-DETAILED.md) |
| 17 | Fonts, Themes and Profiles | 31 | [Open](17-fonts-themes-profiles-DETAILED.md) |
| 18 | Tablet and Desktop | 31 | [Open](18-tablet-desktop-DETAILED.md) |
| 19 | Configuration and Customization | 18 | [Open](19-configuration-customization-DETAILED.md) |
| | **TOTAL** | **800** | **19 detailed files** |

## What each entry specifies

Each detailed entry defines setting identity, exact function, where the user finds it, how to open and operate it, UI control/feedback, runtime owner, persistence/scope, search/deep-link behavior, dependencies/conflicts, failure handling where relevant and acceptance tests.

This is a functional design specification. It does not claim a setting is implemented until code and tests prove it.
