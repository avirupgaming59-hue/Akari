# AKARI UI and Mihon parity audit

Date: 2026-11-21
Branch: `akari-phase-2`
Baseline: `mihon-baseline`

## Scope

This audit checks whether the current phase-2 branch has modified the imported Mihon application source before new AKARI features are introduced.

## Automated repository-tree comparison

A recursive Git tree comparison was performed between `akari-phase-2` and `mihon-baseline`.

- Baseline tracked files: 1,481
- Phase-2 tracked files: 1,483
- Shared file paths: 1,481
- Shared files with different Git blob hashes: 0
- Phase-2-only files: `.github/workflows/android-verification.yml`, `docs/PHASE-2-IMPLEMENTATION.md`

This confirms that every file shared with the baseline is byte-identical at the Git blob level. No Mihon app source, navigation, screen, settings, reader, library, or resource file has been changed on the phase-2 branch at this point.

## Important limitation

A matching source tree is not proof of visual or behavioral parity at runtime. API 30 emulator verification has not passed yet: the first attempt built the app and passed unit tests and lint, but the emulator device never appeared and the runner timed out waiting for boot. The emulator job has been moved to Ubuntu 22.04 with software-rendering and extended boot options for the next attempt.

## Acceptance gates

- [x] Preserve imported Mihon source files without modifications.
- [x] Verify navigation and key settings source files are identical to baseline.
- [ ] Successfully boot an API 30 emulator.
- [ ] Install and launch the debug APK in the emulator.
- [ ] Run connected instrumentation tests.
- [ ] Manually/visually inspect Library, Browse, Reader, More, Settings, themes, and navigation.
- [ ] Confirm behavior on an Android 11 physical device where available.

Do not mark UI/runtime parity complete until the remaining gates pass.
