# AKARI implementation roadmap

## Phase 0 — Repository bootstrap
- [x] Create project identity and initial documentation.
- [x] Record licensing and upstream attribution requirements.
- [ ] Import or integrate the Mihon baseline in a traceable way.
- [ ] Confirm Gradle/JDK/Android SDK compatibility and build the untouched baseline.

## Phase 1 — Baseline app and branding
- [ ] Preserve the Mihon-style core navigation and reading workflow.
- [ ] Apply AKARI app branding without breaking package IDs, providers, migrations, or deep links.
- [ ] Build a debug APK and run unit/static checks.

## Phase 2 — Product shell
- [ ] Add a dedicated More destination for additional systems.
- [ ] Add AKARI AI entry point and a separate AI workspace shell.
- [ ] Add feature flags and settings/data boundaries.

## Phase 3 — AI and translation
- [ ] Provider abstraction for compatible user-supplied endpoints.
- [ ] Secure API-key storage, connection test, timeout, and privacy controls.
- [ ] OCR/translation pipeline for manga and paragraph translation for novels.
- [ ] Glossary, language detection, and translation style settings.

## Phase 4 — Extension ecosystem
- [ ] Extension catalog metadata model and source adapters.
- [ ] AI-assisted extension authoring workflow with validation and preview.
- [ ] Explicit permission review and installation confirmation.
- [ ] No automatic execution of untrusted generated code.

## Phase 5 — Quality and release
- [ ] Bengali localization, dark/AMOLED themes, accessibility, and tablet layouts.
- [ ] Low-memory profiling on Android 11 hardware.
- [ ] Automated tests, manual QA, and reproducible debug APK workflow.
- [ ] Release checklist and complete license audit.

## Current milestone

Phase 0 documentation bootstrap. No app code has been imported and no APK has been built yet.
