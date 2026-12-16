# NEXUS — Android PS2 Emulator

**Status:** Premium foundation implementation  
**Distribution:** Free and open source  
**Platform:** Android only  
**Upstream:** [sashkinbro/EmuCoreX](https://github.com/sashkinbro/EmuCoreX)  
**Baseline:** EmuCoreX v0.6.5, commit `d46e02cdde2868b3ffc2b121b6067268cc6c4514`  
**NEXUS app identity:** `com.joparoxxx.nexus`, version `1.0.0 (270)`

## Product vision

NEXUS is an independently maintained Android PlayStation 2 emulation platform built on the EmuCoreX codebase and its PCSX2-derived native core. “Premium” describes product quality, polish, reliability, and completeness. The full emulator remains free and open source; core functionality is not gated behind payment.

## Product principles

1. Preserve emulation correctness and existing working functionality.
2. Prefer measurable improvements over speculative optimizations.
3. Keep the application usable offline; network integrations are optional.
4. Protect game libraries, BIOS references, memory cards, save states and user settings.
5. Keep native-core changes small, documented and regression-tested.
6. Do not distribute BIOS files, copyrighted game images, or proprietary SDK binaries.
7. Preserve all upstream notices and comply with each inherited component's license.
8. Treat accessibility, readability, responsive layouts, and controller navigation as product requirements.
9. Never advertise unsupported features or promise performance gains without repeatable measurements.

## Premium experience definition

- **Identity:** consistent NEXUS naming, iconography, colors, typography, and release metadata.
- **Interface:** clear hierarchy, purposeful motion, consistent spacing, polished empty/loading/error states, and responsive layouts.
- **Gameplay:** reliable launch/pause/resume/exit, responsive touch and physical controls, safe save/load flows, and per-game configuration.
- **Graphics:** understandable renderer and quality controls, safe defaults, clear compatibility notes, and useful diagnostics.
- **Reliability:** reproducible Android builds, Kotlin tests, native validation, crash diagnostics, and data-preserving migrations.
- **Trust:** offline-first behavior, transparent permissions/network usage, open licensing, and no new paywalls for essential emulation. Audit inherited Pro purchase gates before release; do not assume upstream Play Store products work with the NEXUS application ID.

## Architecture direction

- **Android app:** Kotlin, Jetpack Compose, Android lifecycle and storage APIs.
- **Native boundary:** Existing JNI bridge and C++ Android integration.
- **Emulation:** Retain the PCSX2-derived engine; do not replace it during the foundation phase.
- **Build:** Existing Gradle, Android Gradle Plugin, NDK and CMake configuration until validated changes are justified.
- **Persistence:** Audit existing DataStore, Room/database schemas, save-state paths and memory-card handling before migration.
- **Integrations:** Inventory Firebase, Play services, Discord, multiplayer and achievement integrations. Remove or replace only after their purpose, data flows and licensing are understood.

## Current execution status — 2026-12-16

| Workstream | Status | Evidence / remaining work |
|---|---|---|
| Phase 0 — project foundation | IN PROGRESS | Feature branch selected; build pins and dual page-size packaging exist. Wrapper/JDK/branch-trigger issues were corrected; Android Build Validation #69 passed on `fix/native-vm-timeout-regression` (`e4236bb8ac64aed2da8d77942a6842a8aab81371`), including Kotlin unit tests, universal debug APK build, and 4 KiB/16 KiB native-library packaging checks. |
| Phase 1 — technical audit | IN PROGRESS | Static audit recorded in [REPOSITORY_AUDIT.md](REPOSITORY_AUDIT.md). Native-core, data-flow/license, and device audits remain open. |
| Emulator lifecycle and native integration | IN PROGRESS | JNI bridge and focused lifecycle tests exist; full native/runtime and game-boot validation is outstanding. |
| Graphics, save/input/audio, UI | IN PROGRESS | Real implementations and tests exist; device compatibility, accessibility, and long-session behavior are not verified. |
| Performance baseline | NOT STARTED | No repeatable sustained gameplay result has been recorded. |
| Release readiness | NOT STARTED | No release build/APK, upgrade test, or signing validation was performed. |

### Prioritized technical backlog

| Priority | Task | Status | Implementation / evidence | Next acceptance gate |
|---|---|---|---|---|
| P1 | Make documented Gradle bootstrap match repository requirements | IMPLEMENTED | `gradlew` is executable; README and CI use JDK 21, matching `gradle/gradle-daemon-jvm.properties`; CI push includes `chore/**`. | CI verified in run #69: Kotlin unit tests and universal debug APK packaging with both 4 KiB and 16 KiB native cores passed. |
| P1 | Cancel and clean up native VM startup timeout | IN PROGRESS | The production timeout path and focused native self-test share `CleanupTimedOutVmStartup()`. Added `NativeVmStartupTimeoutTest` plus a Debug-only JNI hook and an Android emulator CI lane. | Run `:app:connectedDebugAndroidTest`; require the timeout cleanup test to pass and verify no active VM remains. |
| P1 | Verify core lifecycle and actual game boot on Android | BLOCKED | Static bridge and test inventory recorded; local environment has no configured Android SDK and no device run was available. | Run surface loss/recreation, pause/resume, repeated launch/exit, save/load and game-boot checks on supported hardware. |
| P1 | Add CI coverage for instrumentation/native runtime behavior | IN PROGRESS | Android Build Validation #69 passed unit tests and APK packaging; a new emulator lane now invokes the focused native timeout instrumentation test. | Verify the emulator lane passes; keep game boot and hardware-only checks separate. |
| P2 | Prevent local arcade manifest path traversal | IMPLEMENTED | `NativeApp` normalizes relative assets, rejects traversal/absolute paths, and resolves local files only beneath the manifest directory. JVM tests cover traversal, nested files and symlink escape. | Run `NativeAppArcadePathTest` in a configured Android/JDK test environment. |
| P2 | Resolve Pro purchase and offline-product policy | NOT STARTED | Billing dependency, permission, and feature gates are present; the master plan already flags inherited purchase behavior for review. | Inventory gated features and confirm NEXUS product IDs, offline behavior, and optional-support policy before changing product behavior. |
| P2 | Complete integrations/privacy/license audit | NOT STARTED | Firebase, Discord, feedback, multiplayer/WebRTC, achievements, Play services and optional SDKs are present. | Record data flows, permissions, exports, dependency/license provenance and offline behavior. |
| P2 | Establish sustained performance baseline | NOT STARTED | Profiling tests exist, but no repeatable device/game/frame-time/thermal result is recorded. | Record a reproducible baseline before tuning and compare under identical conditions. |

No implementation is considered **VERIFIED** until its relevant tests/build/device checks have actually passed. See the audit report for the exact commands attempted and their outcomes.

## Roadmap

### Phase 0 — Repository and build foundation
- [x] Preserve the upstream baseline on `main`.
- [x] Establish `develop` and feature/fix branch policy.
- [x] Add Android CI for patch verification, Kotlin unit tests, debug APK build, and 4 KiB/16 KiB library checks.
- [x] Validate a successful CI build on the Android validation branch.
- [ ] Complete native/JNI, persistence, privacy, and third-party license audits.
- [ ] Audit inherited Play Billing and Pro feature gates; remove upstream-only purchase dependencies or redesign them as clearly optional community support.

### Phase 1 — Product identity and design system
- [x] Set the visible app name to NEXUS.
- [x] Set Android application ID to `com.joparoxxx.nexus`.
- [x] Establish NEXUS launcher mark and core color tokens.
- [x] Replace inherited upstream-facing README with independent NEXUS documentation.
- [ ] Apply and verify a consistent design system across library, game details, settings, and in-game overlays.
- [ ] Verify light/dark theme contrast and accessibility on real devices.

### Phase 2 — Application and native reliability
- [ ] Audit JNI lifecycle, process boundaries, crash handling and resource ownership.
- [ ] Add tests around launch, shutdown, pause/resume and error reporting.
- [ ] Preserve data compatibility and document any unavoidable migration.
- [ ] Add regression coverage for save states, memory cards, and SAF folder permissions.

### Phase 3 — Graphics and diagnostics
- [ ] Inventory existing renderers and GS settings.
- [ ] Add validated configuration profiles and explanatory controls.
- [ ] Improve diagnostics, frame pacing visibility and performance measurement.
- [ ] Do not claim unsupported frame generation, upscaling or performance gains.

### Phase 4 — Gaming experience
- [ ] Improve library management, controller mapping, save management and per-game profiles.
- [ ] Verify each feature end-to-end and test data preservation.
- [ ] Improve onboarding so BIOS, game folders, and controls are easy to configure.

### Phase 5 — Release readiness
- [ ] Run build, native, instrumentation and regression tests.
- [ ] Verify license notices, source distribution and release provenance.
- [ ] Publish reproducible build instructions and a public changelog.
- [ ] Test release signing and install/update behavior on supported Android versions.

## Branch policy

- `main`: stable upstream-derived baseline and reviewed releases.
- `develop`: integration branch for NEXUS work.
- `feature/*`: isolated, reviewable implementation branches.

Never force-push or rewrite upstream history. Do not merge unfinished features into `main`. Keep the original upstream repository untouched.

## Quality gates

A feature is complete only when:
- Its implementation is present (not a visual placeholder).
- Relevant unit, instrumentation or native tests pass.
- Existing game launch, save/load and controller flows are not regressed.
- Build and runtime requirements are documented.
- User data and offline behavior are preserved where applicable.
- Accessibility and controller/focus navigation remain usable.

## Compatibility-sensitive areas

- Android application ID changes app identity and does not migrate private app data from the previous package.
- The Kotlin namespace remains `com.sbro.emucorex` temporarily to avoid a risky broad refactor; internal package migration is separate work.
- Native library names and the 4 KiB/16 KiB page-size variants must remain intact.
- Save states, memory cards, database schemas, and persisted DataStore keys must not be changed casually.
- Optional Firebase, Play services, Discord, multiplayer, WebRTC, and RetroAchievements integrations need individual privacy, dependency, and licensing review.


## CI progress update — 2026-12-16

Android Build Validation [run #79](https://github.com/joparoxxx/NEXUS/actions/runs/49707561185) passed on `fix/native-vm-timeout-regression` at `40a4e58f2a89527762fcc1969f3560e4056b8288`. Verified in that run: Kotlin unit tests; Debug APK builds with both 4 KiB and 16 KiB native cores; packaged-library checks; and the focused `NativeVmStartupTimeoutTest` executed on an Android API 35 emulator. The native VM startup timeout cleanup task and its dedicated emulator regression test are now **VERIFIED in CI**.

This is not a physical-device or gameplay pass. Next roadmap gate: validate Android lifecycle behavior (surface loss/recreation, pause/resume, repeated launch/exit, save/load, controller and audio paths), followed by actual PS2 game boot on ARM64 hardware with user-supplied BIOS/game data. Performance baseline and release readiness remain open.


## Android device lifecycle validation — next gate

The native startup-timeout regression passed Android API 35 emulator CI in run #79. The next gate is real game-session lifecycle validation on an ARM64 Android device. Existing opt-in instrumentation tests already cover renderer pause/resume and repeated launch/shutdown (`RendererLifecycleDeviceTest`), surface detach/reattach and preservation of user pause intent (`SurfaceRecoveryDeviceTest`), and menu pause/resume plus existing save-state integrity and rendered-surface checks (`MenuResumeDeviceTest`). These tests require user-supplied, legally obtained game/BIOS/save-state fixtures and must not be marked passed merely because they compile or are skipped.

See [ANDROID_DEVICE_VALIDATION.md](ANDROID_DEVICE_VALIDATION.md) for fixture staging, exact test commands, cleanup, and acceptance criteria. Until the tests are run on physical ARM64 hardware, Android gameplay lifecycle remains **NOT VERIFIED**.


## CI progress update — 2026-12-16 (run #83)

Android Build Validation [run #83](https://github.com/joparoxxx/NEXUS/actions/runs/49715841335) completed with conclusion **SUCCESS** on `1166852854b6fc54e2cd850ce4f1c6be84aab96c`. The workflow completed Kotlin unit tests, Debug APK assembly for 4 KiB and 16 KiB native cores, native-library packaging checks, and the Android API 35 emulator `connectedDebugAndroidTest` step configured with `NativeVmStartupTimeoutTest`, `EeFpuDivRoundingInstrumentedTest`, `EmulatorDataStorageInstrumentedTest`, and `StorageSelectionInstrumentedTest`. The emulator Gradle task returned `BUILD SUCCESSFUL`. The job log does not expose individual per-test result lines, so record this as a successful CI instrumentation task, not as proof of physical-device behavior or game boot. Physical ARM64 lifecycle and actual game boot remain **NOT VERIFIED**.


## Audit follow-up — integration data-flow inventory

A first-party source inventory is now recorded in [REPOSITORY_AUDIT.md](REPOSITORY_AUDIT.md): feedback uploads, Firestore cloud profiles, Discord OAuth token storage, multiplayer signaling, RetroAchievements account progress, and Play Billing/Pro gates. The review identified concrete data categories and remaining verification work (backend rules, payload redaction/consent, OAuth protections, signaling retention/IP exposure, credential/cache clearing, product-ID validity, and exported-component validation). This is **IN PROGRESS**, not a completed privacy/security clearance. No product gates or network integrations were changed without a verified policy decision.


## CI and privacy follow-up — 2026-12-16 (run #88)

Android Build Validation [run #88](https://github.com/joparoxxx/NEXUS/actions/runs/49721209493) passed on commit `038f7734b5bd7972db6ac4bd8fd37420c4d8150c`. The complete job passed Kotlin unit tests, 4 KiB/16 KiB Debug APK builds and packaging checks, plus the configured Android emulator integration smoke-test step. Maven Central HTTP 429 retry handling is now CI-verified.

The next privacy/product gate is no longer just a generic inventory: source review found that the feedback screen always submits with `includeDiagnostics = true`, without a diagnostics opt-in or an in-screen field disclosure. Add a default-off diagnostics consent control and disclose user-selected attachment/message uploads before treating feedback submission as release-ready. Also review the complete cloud settings export allowlist and obtain the deployed Firebase Firestore rules; repository absence of a rules file does not establish the deployed policy. See the detailed findings in [REPOSITORY_AUDIT.md](REPOSITORY_AUDIT.md). Device-only lifecycle and real-game validation remain **NOT VERIFIED**.
