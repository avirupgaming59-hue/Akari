# AKARI — GitHub Actions Build Failure: Root-Cause Analysis & Applied Repairs

> **Integrity & Access Notice:** This analysis and repair set were produced against the partial branch snapshots present under `/.branch-imports/`. Neither snapshot contains `.git` metadata, and this environment has no `gh` CLI, credentials, or live network access to private repository `https://github.com/avirupgaming59-hue/Akari`. Consequently, no remote GitHub push, live Actions workflow run, or full multi-module Gradle build (`:app`, `:data`, `:core:*`, `:core-metadata`, `:baseline-profile` are missing from `/.branch-imports/`) could be executed here.

---

## 1. Target Branch Identification & Snapshot Comparison

| Snapshot | Role & Evidence | Version / Metadata | Included Paths | Missing Paths |
|---|---|---|---|---|
| `/.branch-imports/akari-phase-2/` | **Base integration target branch (`akari-phase-2`)**: targeted by `pull_request` in `akari-universal-checks.yml` and `push` in `android-verification.yml`; holds root Gradle/build-logic & pre-integration `:source-api` | `gradle-9.9.2`, AGP `9.5.1`, Kotlin `2.4.21`, `android-sdk-compile = "37.2"`, `android-sdk-target = "36"`, `android-ndk = "29.0.14206865"`, `java = "17"` | `settings.gradle.kts`, `gradle/`, `domain/`, `i18n/`, `icons/`, `presentation-core/`, `presentation-widget/`, `source-api/`, `source-local/`, `telemetry/`, `tools/`, `fastlane/` | `.git/`, `.github/`, `:app`, `:baseline-profile`, `:core-metadata`, `:core/*`, `:data` |
| `/.branch-imports/akari__universal-ecosystem-integration/` | **Active PR / feature branch (`akari/universal-ecosystem-integration`)**: targeted by `push` in `akari-universal-checks.yml`; carries `.github/workflows/*.yml` and `:app` universal ecosystem integration | Mihon base `v0.21.3` (`CHANGELOG.md` dated `2026-10-26`, `versionCode = 39`, `versionName = "0.21.3"`), `.github/.java-version = 21` | `.github/`, `.editorconfig`, `CHANGELOG.md`, `README.md`, `app/` (`build.gradle.kts`, `AndroidManifest.xml`, `src/main/java/`, `baselineProfiles/`) | `.git/`, `settings.gradle.kts`, `gradle/`, `:source-api`, `:telemetry`, `:data`, `:core:*`, `app/src/main/res/` |

- **Overlap check:** Zero overlapping file paths exist between `akari-phase-2` and `akari__universal-ecosystem-integration`.
- **Cross-branch boundary rule:** Files were **not** blindly copied between `akari-phase-2` and `akari__universal-ecosystem-integration`. Each verified repair was applied strictly to its own snapshot file, and `repairs/akari-ci-and-gradle-repairs.patch` packages the exact repo-relative diffs for application on the repository branch.

---

## 2. Verified Java, Gradle, Kotlin & Android SDK Compatibility

Derived directly from project configuration files (not guessed or downgraded):
- **Gradle Wrapper** (`gradle/wrapper/gradle-wrapper.properties`): `gradle-9.9.2-bin.zip`
- **Android Gradle Plugin** (`gradle/libs.versions.toml` line 4): `9.5.1`
- **Kotlin Gradle Plugin** (`gradle/libs.versions.toml` line 49): `2.4.21`
- **CI Runner JDK** (`.github/.java-version` line 1): `21` (required by Gradle 9.x / AGP 9.x)
- **JVM Bytecode Target** (`gradle/mihon.versions.toml` line 7 + `gradle/build-logic/.../Kotlin.kt` line 12): `17`
- **Android SDK & NDK** (`gradle/mihon.versions.toml` lines 3–6 + `CompileSdkSpec.kt` lines 7–12):
  - `minSdk`: `26`
  - `compileSdk`: `37.2` (`release(37) { minorApiLevel = 2 }`)
  - `targetSdk`: `36`
  - `ndkVersion`: `29.0.14206865`
  - `build-tools`: derived in CI from `gradle/mihon.versions.toml` (`${COMPILE_MAJOR}.0.0` if published, else `${TARGET_SDK}.0.0` = `36.0.0`, matching existing `android-verification.yml`).

---

## 3. Applied Repairs (File-by-File)

### Repair 1: Telemetry No-Op Manifest Typo
- **Target file:** `/.branch-imports/akari-phase-2/telemetry/build.gradle.kts` (repo path: `telemetry/build.gradle.kts`, line 17)
- **Before:** `manifest.srcFile("src/noop/AndroidManifext.xml")`
- **After:** `manifest.srcFile("src/noop/AndroidManifest.xml")`
- **Why:** Verified on disk at `telemetry/src/noop/AndroidManifest.xml`. Without `-Pdist=ci` or `-Pdist=github` (`BuildConfig.kt` lines 20–28), `Config.includeTelemetry` defaults to `false` and Gradle fails attempting to read the misspelled manifest path.

### Repair 2: Obsolete Product Flavor Selector in `:app`
- **Target file:** `/.branch-imports/akari__universal-ecosystem-integration/app/build.gradle.kts` (repo path: `app/build.gradle.kts`, lines 450–454)
- **Before:** `onVariants(selector().withFlavor("default" to "standard")) { it.packaging.resources.excludes.add("META-INF/*.version") }`
- **After:** Removed the obsolete `onVariants(selector().withFlavor(...))` block.
- **Why:** `app/build.gradle.kts`, `PluginAndroidApplication.kt`, and `PluginAndroidBase.kt` declare no `flavorDimensions` or `productFlavors`, and `app/build.gradle.kts` line 154 already excludes `"META-INF/*.version"`.

### Repair 3: `akari-universal-checks.yml` JDK, SDK, License Acceptance & Job Separation
- **Target file:** `/.branch-imports/akari__universal-ecosystem-integration/.github/workflows/akari-universal-checks.yml` (repo path: `.github/workflows/akari-universal-checks.yml`)
- **Changes applied:**
  1. Switched `actions/setup-java@v4` from `java-version: '17'` to `java-version-file: .github/.java-version` (`21`).
  2. Added `android-actions/setup-android@v3` (`platform-tools`).
  3. Added strict Android SDK license acceptance (`set +o pipefail; yes | sdkmanager --licenses; license_status=${PIPESTATUS[1]}; set -o pipefail`) that preserves `sdkmanager`'s exit code without masking failures via `|| true`.
  4. Derived `COMPILE_SDK`, `TARGET_SDK`, and `NDK_VERSION` dynamically from `gradle/mihon.versions.toml` and verified `"platforms;android-${COMPILE_SDK}"` exists in `sdkmanager --list` before installing.
  5. Separated the primary `debug-build` job (`:app:assembleDebug` + `upload-artifact` on `success()` only with `if-no-files-found: error`) from `universal-unit-tests` (`:source-api:testDebugUnitTest` and `:app:compileDebugKotlin`).

### Repair 4: `android-verification.yml` Workflow Isolation, Dynamic SDK Derivation & Strict License Checks
- **Target file:** `/.branch-imports/akari__universal-ecosystem-integration/.github/workflows/android-verification.yml` (repo path: `.github/workflows/android-verification.yml`)
- **Changes applied:**
  1. Enabled `concurrency.cancel-in-progress: true`.
  2. Replaced hardcoded `sdkmanager "platforms;android-37.2" ...` and `java-version: 21` with `.github/.java-version` + dynamic `gradle/mihon.versions.toml` parsing and strict `PIPESTATUS[1]` license acceptance.
  3. Split monolithic `build-and-unit-test` into dedicated jobs:
     - `build-debug-apk`: primary clean debug build (`:app:assembleDebug`) uploading `app/build/outputs/apk/debug/*.apk` only on `success()` (`if-no-files-found: error`).
     - `unit-tests`: `:app:testDebugUnitTest :data:testDebugUnitTest` (independent, uploads reports with `if: always()`).
     - `lint-and-release-check`: `:app:assembleRelease :app:lintDebug :app:lintRelease` (independent, does not block debug APK artifact generation).
     - `simulator-browser-test`: preserved.
     - `emulator-regression`: depends on `build-debug-apk` (`needs: build-debug-apk`) with explicit KVM availability failure diagnostics; does not block `build-debug-apk` or `unit-tests`.

---

## 4. `source-api` vs `:app` Symbol Mismatch Analysis (Cross-Branch Finding — No Placeholder Classes Added)

Comparing `akari__universal-ecosystem-integration/app/` (`AkariUniversalPreferences.kt`, `MihonNativeExtensionAdapter.kt`, `UniversalRepositoryIndexClient.kt`) against `akari-phase-2/source-api/src/main/kotlin/eu/kanade/tachiyomi/source/universal/` (`UniversalExtension.kt`, `ExtensionAdapter.kt`):

| Unresolved Symbol in `:app` | Status in `akari-phase-2/source-api` | Observed Contract Required by `:app` | Cause Classification |
|---|---|---|---|
| `ExtensionEcosystem.MIHON` | Absent (`UniversalExtension.kt` line 5 excludes Mihon/Tachiyomi) | Enum entry `MIHON` | Present on `akari/universal-ecosystem-integration`, not merged into `akari-phase-2` |
| `ExtensionCapability.MANGA_CATALOGUE`, `COMIC_CATALOGUE` | Absent (`UniversalExtension.kt` lines 33–38) | Enum entries on `ExtensionCapability` | Never merged into `akari-phase-2` |
| `UniversalExtensionAdapter` | `ExtensionAdapter` exists in `ExtensionAdapter.kt` | Interface declaring `id`, `ecosystems`, `packageFormats`, `platforms`, `contentTypes`, `capabilities`, `compatibilityLevel` | Renamed/evolved on `akari/universal-ecosystem-integration` |
| `UniversalExtensionAdapterRegistry` | `ExtensionAdapterRegistry` exists in `ExtensionAdapter.kt` | Class with `register(adapter): Boolean` | Renamed/evolved on `akari/universal-ecosystem-integration` |
| `AkariUniversalSettings`, `AkariSettingsValidator` | Absent | `@Serializable data class AkariUniversalSettings()`, `AkariSettingsValidator.normalize(...)` | Never merged into `akari-phase-2` |
| `RepositoryIssue`, `RepositoryTrust` | Absent (`ManifestIssue` exists in `UniversalExtension.kt`) | `RepositoryIssue(field, message)`; `RepositoryTrust { UNVERIFIED, USER_TRUSTED, SIGNATURE_VERIFIED, REVOKED }` | Never merged into `akari-phase-2` |
| `UniversalRepositoryManifest`, `UniversalRepository` | Absent | Manifest fields + `validate(): List<RepositoryIssue>`; repository state + `id` | Never merged into `akari-phase-2` |
| `RepositoryAddResult`, `RepositoryDocumentResult`, `RepositoryIndexResult`, `ExtensionCatalogueResult` | Absent | Sealed hierarchies (`Invalid`, `Valid`, `Added`, `DuplicateId`, `DuplicateUrl`) | Never merged into `akari-phase-2` |
| `UniversalRepositoryDocumentVerifier`, `UniversalRepositoryIndexParser`, `UniversalExtensionCatalogueParser` | Absent | `MAX_SIGNED_DOCUMENT_BYTES`, `verify(ByteArray, String?)`, `parse(...)` | Never merged into `akari-phase-2`; **requires actual implementation from `akari/universal-ecosystem-integration` `source-api/` (not stubbed)** |

**Required action on GitHub:** Ensure `akari/universal-ecosystem-integration`'s own `source-api/` changes are present when building `akari/universal-ecosystem-integration` and merged together with `app/` when targeting `akari-phase-2`.

---

## 5. Build Dependency Chain

```text
GitHub Actions Runner (ubuntu-latest / ubuntu-22.04)
  └── Java / JDK (.github/.java-version -> Temurin 21 for Gradle 9.9.2 / AGP 9.5.1)
        └── Android SDK + Verified License Acceptance (PIPESTATUS[1] strict check)
              │ (derived from gradle/mihon.versions.toml: platforms;android-37.2, build-tools;36.0.0, ndk;29.0.14206865)
              └── Gradle Wrapper (gradle-9.9.2-bin.zip) + build-logic (Kotlin bytecode target 17)
                    └── Kotlin (2.4.21) + AGP (9.5.1) + Compose / Metro / Apollo / SQLDelight
                          └── Modules (:source-api, :telemetry [AndroidManifest.xml fixed], :core:*, :data, :app)
                                ├── Primary Job: :app:assembleDebug -> upload app/build/outputs/apk/debug/*.apk (on success)
                                ├── Unit Test Jobs: :source-api:testDebugUnitTest, :app:testDebugUnitTest, :data:testDebugUnitTest
                                ├── Lint/Release Job: :app:lintDebug :app:lintRelease :app:assembleRelease
                                └── Optional Instrumentation Job: emulator-regression (needs: build-debug-apk)
```

---

## 6. Verification Results & Patch Artifact

- **Static checks executed & passed:**
  - Verified `gradle/mihon.versions.toml` `sed` extraction parses `compile=37.2`, `target=36`, `ndk=29.0.14206865`.
  - Validated all embedded `run: |` shell scripts in both workflow YAMLs with `bash -n` (no syntax errors, zero tabs).
  - Generated `repairs/akari-ci-and-gradle-repairs.patch` and verified clean patch application (`git apply --check` exited `0`) against copies of the original files.
- **Not executed here (environment limitations):**
  - `./gradlew :app:assembleDebug` / `:source-api:testDebugUnitTest` / `:app:lintDebug` could not run because `/.branch-imports/` lacks `:data`, `:core:*`, `:core-metadata`, `:baseline-profile`, `app/src/main/res/`, and `sdkmanager` platform `37.2`.
  - No GitHub Actions workflow was triggered and no debug APK was produced.

---

## 7. Applying the Patch to the Real GitHub Repository

```bash
# 1. Check out the target branch in your full Akari clone
git checkout akari/universal-ecosystem-integration   # or your unified integration branch

# 2. Preview and apply the patch generated in this workspace
git apply --check repairs/akari-ci-and-gradle-repairs.patch
git apply repairs/akari-ci-and-gradle-repairs.patch

# 3. Verify locally before pushing
./gradlew :source-api:testDebugUnitTest :app:assembleDebug --no-daemon --stacktrace --console=plain
```
