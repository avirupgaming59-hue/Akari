# Akari Performance Engineering

## Mission

Improve the existing Akari Android manga reader through measurement-led optimization. Preserve the current reader UI, navigation, Mihon-derived behavior, extension/source features, licensing notices, and Android 11 (API 30) compatibility. This work is isolated on `akari/performance-engineering`, based on `akari-phase-2`. Do not modify `main`, merge automatically, or perform a blanket rewrite.

## Confirmed repository baseline

Inspected on the feature branch:

- Android application module uses Kotlin and Jetpack Compose, with a dedicated `:baseline-profile` module.
- `app/build.gradle.kts` applies the AndroidX Baseline Profile plugin, includes `projects.baselineProfile`, and defines a `benchmark` build type.
- `baseline-profile/build.gradle.kts` uses Macrobenchmark JUnit, AndroidX test/JUnit/UIAutomator, and a Gradle managed Pixel 6 API 34 device. API 30 compatibility therefore needs a separate validation path; the existing managed profile device is not API 30.
- `gradle/libs.versions.toml` already declares AndroidX Benchmark 1.5.0, Baseline Profile 1.5.0, Coil 3.6.3, OkHttp 5.5.1, Paging 3.5.3, and Coroutines 1.11.0. Do not add replacements without evidence.
- The app module already uses Coil 3, OkHttp, Paging, Coroutines, LeakCanary Plumber, and a custom image decoder/subsampling image view.

## Initial reader-path audit

### Page image pipeline

Files inspected:

- `app/src/main/java/eu/kanade/tachiyomi/ui/reader/viewer/pager/PagerPageHolder.kt`
- `app/src/main/java/eu/kanade/tachiyomi/ui/reader/viewer/webtoon/WebtoonPageHolder.kt`
- `app/src/main/java/eu/kanade/tachiyomi/ui/reader/viewer/ReaderPageImageView.kt`
- `app/src/main/java/eu/kanade/tachiyomi/ui/reader/loader/HttpPageLoader.kt`
- `app/src/main/java/eu/kanade/tachiyomi/ui/reader/loader/PageLoader.kt`

Observed facts:

1. Both paged and webtoon holders open the ready page stream, copy it into an Okio `Buffer` on `Dispatchers.IO`, then process the image on `Dispatchers.Default`.
2. Paged image processing calls `processPagedImage`; webtoon processing calls `processStripImage`. The resulting source is passed to the existing image view / subsampling pipeline.
3. The online page loader has a rolling chunk loader, a per-page in-flight job map, and a limited-ahead window when loading ahead is disabled. Its chunk sizing starts at 3 and grows to 5 for page loads.
4. Holder jobs are cancelled when pager views detach or webtoon holders recycle. The HTTP loader owns a cancellable IO scope and clears its download jobs when recycled.
5. These mechanisms already provide some concurrency and lifecycle control. Do not replace them without profiling and regression tests.

Performance hypotheses to validate (not confirmed defects):

- Whole-image buffering plus decode/transform may create a high transient heap peak when several large pages become ready close together.
- Concurrent network page loading and image transformation may compete for CPU, memory bandwidth, and IO on low-end devices.
- Long-strip image processing may have different peak-memory and frame-time behavior from paged reading.
- Image decode, disk-cache access, and view/subsampling work need separate timing so optimization targets the actual bottleneck.

## Measurement plan

Capture reproducible baseline and after-change results for:

| Area | Measurements |
|---|---|
| Startup | cold and warm startup time; time to first usable library screen |
| Reader entry | time from chapter tap to first visible page |
| Page pipeline | download, cache read, buffer, transform/decode, and first draw durations |
| Scrolling | frame time, janky frames, missed deadlines, dropped frames |
| Memory | Java/Kotlin heap, native heap, PSS, allocation rate, GC pauses, peak memory, OOM events |
| Cache | memory/disk cache hit rate, bytes read/written, eviction behavior |
| Network | chapter page-list latency, image transfer time, retries, cancellation |
| Database | Room query duration, paging latency, main-thread database violations |
| Background | active jobs, wakeups, unnecessary work after leaving the reader |
| Device health | battery impact and thermal throttling under a repeatable reading session |

Do not set absolute RAM/FPS/startup promises before recording the baseline on representative devices. Report device, Android version, build variant, test dataset, warm/cold state, and measurement method.

## Prioritized implementation sequence

1. **Baseline and trace:** establish Macrobenchmark/Perfetto/Android Studio profiling workflows; verify the existing benchmark and baseline-profile tasks; record current results.
2. **Reader image pipeline:** inspect decoder and transformation allocations; test bounded decode concurrency, stream/file-backed processing where supported, image sampling, and cancellation. Preserve image quality, animated formats, crop behavior, split/merge behavior, and zoom.
3. **Prefetch and cache:** measure current rolling prefetch and chapter cache behavior; tune only with evidence. Keep memory cache bounded and adapt to available memory; do not preload unbounded pages.
4. **UI and data:** profile Compose recompositions, reader frame timing, Room/Paging queries, and dispatcher usage; fix measured main-thread work and redundant state updates.
5. **Regression protection:** add unit/integration tests for cancellation, recycled holders, cache eviction, image variants, and low-memory paths; add benchmark scenarios for paged and webtoon reading.
6. **Verification:** run local formatting/static checks and focused tests first. Run one consolidated CI workflow only after the configuration is checked. Validate Android API 30 separately from the API 34 managed benchmark device.

## Language and native-code policy

- Kotlin remains the primary implementation language for Android lifecycle, UI, orchestration, networking, storage, cache policy, and reader logic.
- Use existing Android/Coil/subsampling facilities before introducing new image stacks.
- C++/NDK or Rust are optional, not default. Introduce native code only when profiling proves a material hotspot that cannot be addressed appropriately in Kotlin or an existing library. Document expected speed/memory gains and APK size, ABI, build, security, and maintenance costs first.

## Acceptance criteria

- Existing app behavior and UI remain intact.
- Every claimed improvement has comparable before/after measurements.
- No regression in page order, RTL/LTR, paged/webtoon modes, zoom, image filters, animation, downloads, offline reading, or cancellation.
- No unbounded prefetch/cache growth; low-memory handling is tested.
- Android API 30 compatibility is checked explicitly.
- No claim of physical-device/emulator testing unless the run actually occurred and results are recorded.
- Changes remain on the feature branch until reviewed; no automatic merge.

## Current status

- Feature branch created from `akari-phase-2`.
- Repository build and dependency configuration inspected.
- Initial reader image/loading path inspected.
- No runtime benchmark has been run yet; no performance gain is claimed.


## Work log — 2026-12-07

- Extended the existing Macrobenchmark startup suite to collect `FrameTimingMetric` alongside `StartupTimingMetric` for cold, warm, and hot startup modes across the existing compilation modes.
- This is instrumentation coverage only; it is not an app runtime optimization.
- The change was committed on `akari/performance-engineering` as `bf9830533520edece4d152a42d2fd88d1ebb6419`.
- The updated Kotlin source was fetched back from GitHub to verify the committed content.
- Compilation and benchmark execution have not yet been run. Do not treat the new metric as compile-verified or claim measured performance results until the benchmark task runs successfully on a supported device.
- Existing startup benchmark tests still do not explicitly wait for the app's fully-drawn signal; this remains a known measurement-quality follow-up before trusting startup numbers.
