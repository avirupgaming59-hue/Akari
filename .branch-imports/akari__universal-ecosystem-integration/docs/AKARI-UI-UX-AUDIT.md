# AKARI UI/UX Audit

Branch: `akari-phase-2`
Baseline commit inspected: `c4e9b74b42cc9274b4b4d8c6c87fd8b4ca32c515`
Audit type: source/navigation inventory + existing CI evidence. This is not yet a completed visual/runtime audit.

## Scope and execution order

The UI audit must be completed before extension ecosystem implementation is treated as the next release gate.

| Area | Screens / states to inspect | Current evidence | Status |
|---|---|---|---|
| Cold launch | Splash, database/migration wait, first frame, crash/recovery | MainActivity and splash readiness code inspected; API 30 CI launch test exists | Source reviewed; visual pass pending |
| First run | Onboarding theme, storage, permission, guide/restore, back/next/finish | OnboardingScreen and step components exist | Source inventory; device pass pending |
| Main navigation | Library, Updates, History, Browse, More; bottom bar/rail; tab reselection; back stack | HomeScreen uses NavigationSuiteScaffold and five top-level tabs | Source reviewed; every route traversal pending |
| Library | Empty/populated, search, filters, sort, category, selection, context actions | Existing Mihon screens retained | Pending |
| Updates | Empty/populated, refresh, download and chapter actions | Existing Mihon screens retained | Pending |
| History | Empty/populated, search/filter, continue reading, clear history dialogs | Existing Mihon screens retained | Pending |
| Browse | Sources, extensions, source catalogue, global search, filters, migration | Existing Mihon screens retained | Pending |
| Extension stores | Empty/list, add, validation/error, duplicate, refresh, delete, deep link | Existing repository management UI and ViewModel found | Pending |
| Manga details | Header, metadata, chapter list, filters, notes, tracking, download, migration | Existing Mihon screens retained | Pending |
| Reader | All reading modes, vertical/horizontal, RTL, page transitions, overlays, menus, settings, errors | Existing reader UI files retained | Pending |
| More/settings | All settings categories, search, theme/language, data/backup, security, advanced, about | Existing settings routes and screens retained | Pending |
| Dialogs/sheets | Every dialog, adaptive sheet, overflow menu, confirmation and failure state | Shared dialog/sheet components exist | Pending |
| System/accessibility | API 30 edge-to-edge, keyboard, back, rotation, font scale, screen reader, contrast, touch targets | API 30 emulator workflow exists | Pending |
| Performance | Cold/warm launch, scrolling, image loading, memory pressure, low-end Android profile | No physical OPPO benchmark evidence in this branch | Pending |

## Findings from source inspection

1. The current main shell is the Mihon-style five-tab navigation: Library, Updates, History, Browse, More.
2. Onboarding contains Theme, Storage, Permission, and Guides/Restore steps.
3. Extension repository management already has add, duplicate confirmation, delete, refresh, deep-link handling, and error state plumbing.
4. The inspected core navigation, More screen and onboarding source files still match the previously verified Mihon baseline hashes. This preserves baseline behavior, but it also means an AKARI-specific visual redesign has not been demonstrated in those files.
5. Existing API 30 instrumentation currently proves that MainActivity launches and owns the foreground window, plus focused deep-link sanitizer tests. It does not traverse every screen or assert every dialog, reader mode, settings route, or visual state.
6. The HTML device simulator is a browser mock. It is useful for responsive layout smoke checks but cannot prove native Compose rendering, Android lifecycle behavior, actual device performance, or reader correctness.

## Required acceptance gates

- [ ] Capture and inspect screenshots for every route at phone size and API 30.
- [ ] Exercise all primary tabs and nested navigation, including back and process recreation.
- [ ] Exercise onboarding first-run and returning-user paths.
- [ ] Exercise all loading, empty, success, error, offline and permission-denied states.
- [ ] Exercise all reader modes and reader settings.
- [ ] Exercise every extension-store dialog and malformed/duplicate/unreachable repository input.
- [ ] Exercise settings search and every settings destination.
- [ ] Check light/dark themes, dynamic colors, large font scale, RTL and accessibility labels.
- [ ] Check API 30 status/navigation bars, keyboard, rotation and edge-to-edge in emulator.
- [ ] Run release/R8 build, lint, unit tests and instrumentation regression.
- [ ] Run on a physical low-memory Android 11 device before claiming OPPO performance compatibility.

## Release rule

Do not mark UI audit complete based only on a successful APK build, a launch test, source parity, or the HTML simulator. Every acceptance gate above needs recorded evidence. Preserve Mihon UI behavior unless a verified defect or explicit AKARI design decision justifies a change.
