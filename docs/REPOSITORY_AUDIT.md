# NEXUS Technical Audit

**Audit date:** 2026-12-16
**Repository:** `joparoxxx/NEXUS`  
**Branch / commit:** `fix/native-vm-timeout-regression` / CI-validated commit `e4236bb8ac64aed2da8d77942a6842a8aab81371`
**Overall status:** IN PROGRESS — static first-party audit; native/device validation remains outstanding

## Scope and limits

This pass inspected repository instructions and skills, the product README and roadmap, Gradle and CMake configuration, the Android manifest, the Android build workflow, Kotlin/JNI entry points, Android native integration, persistence/input/audio examples, and available tests. It focused on NEXUS-owned integration code and configurations rather than attempting a line-by-line review of the vendored PCSX2 and third-party trees (9,790 tracked files under `app/src/main/cpp/pcsx2/`).

The worktree was clean at the start of the audit. No Android SDK path or `local.properties` was present in the earlier local execution environment. GitHub Actions subsequently completed Android Build Validation run #69 successfully on the commit above. This is not a complete native-core correctness, privacy, licensing, or device audit. No game boot, physical-device, sustained-performance, APK-install/upgrade, or release-signing test was performed. CI run #69 did build and inspect the debug APK packaging.

## Architecture and feature inventory

| Area | Evidence in checkout | Assessment |
|---|---|---|
| Android app and UI | 331 tracked app Kotlin files; Compose, lifecycle/ViewModel, navigation, library, settings, onboarding and in-game screens | Substantial implementation exists; end-to-end UX/accessibility is not comprehensively verified |
| Emulator bridge | `core/EmulatorBridge.kt` serializes core operations and coordinates save-state work and render-surface generations; `core/NativeApp.kt` declares JNI methods and selects a page-size-specific library | Lifecycle safeguards and focused unit tests exist; native ownership/thread correctness still needs full trace and device execution |
| Native integration | `app/src/main/cpp/ARM_ANDROID/src/` contains Android JNI, runtime, platform and PCSX2 integration; `ARM_ANDROID/CMakeLists.txt` builds `emucore` against the PCSX2-derived core | Real core integration is present; this is not a stub emulator. Full upstream and native-memory audit remains open |
| Graphics | Android CMake enables upstream OpenGL and Vulkan; renderer, surface and startup policy code/tests are present | Both paths are compiled/configured; runtime renderer coverage across GPUs is not verified |
| Persistence | Room, DataStore, game/save/memory-card repositories, backup/import code, SAF path handling and storage tests exist | Broad functionality is present; real upgrade, interrupted-write and device storage scenarios remain unverified |
| Input and audio | Controller/touch/input code and tests exist; Android native audio provides AAudio and OpenSL ES implementations | Implemented paths are visible; hot-plug, focus/route changes and long-session behavior need device testing |
| Networking and external services | Firebase, Play services/Billing, Discord, feedback upload, multiplayer/WebRTC and RetroAchievements code/dependencies are present | Optionality, data flows, offline behavior, product policy and third-party licensing need separate review |
| Build and packaging | AGP/Kotlin Gradle build, NDK `29.0.14206865`, CMake `3.22.1`, API 29–37, ARM64-only, and 4 KiB/16 KiB native libraries | Configuration is concrete; local bootstrap and CI gaps are listed below |
| Tests | 162 Kotlin unit-test files and 44 Android instrumentation/device-test files; debug native self-test/oracle code is configured | Good pure-logic coverage exists, but the committed CI does not run instrumentation or a game-boot test |

The install identity is `com.joparoxxx.nexus`, the Kotlin namespace remains `com.sbro.emucorex`, and the checkout reports version `1.0.0 (270)` in `app/build.gradle.kts`. Only `arm64-v8a` is configured. These are compatibility-sensitive and were not changed.

## Runtime and subsystem trace

- **Launch and lifecycle:** `EmulationViewModel.startEmulation()` dispatches launch work off the UI thread and waits for prior exits. `EmulatorBridge.startEmulation()` serializes native operations and calls `NativeApp.runVMThread()`; JNI forwards to `AndroidRuntime::StartVm()`, which owns a VM thread and invokes the PCSX2 bridge. Pause/resume changes are queued to the CPU thread. `SurfaceLifecycleCoordinator` serializes generation-tagged surface updates/destruction, with tests for stale events, replacement surfaces and in-flight destruction. Device-level lifecycle remains unverified.
- **Startup failure path:** `AndroidRuntime::StartVm()` waits up to 45 seconds for startup notification. The original timeout return left `vm_active_` set and the worker running while Kotlin treated the false result as an inactive launch. The timeout path in this branch now releases both held locks and enters `Shutdown()` so the worker is stopped/joined through the existing lifecycle. A focused native regression hook is now exposed only in Debug builds and invoked by `NativeVmStartupTimeoutTest` through Android instrumentation. The test initializes the runtime in the app's private files directory and asserts cleanup returns false only as expected, leaves no active VM, and joins the worker. The new emulator CI lane has not run yet.
- **Save states and storage:** `EmulatorStorage` prepares app-specific and configurable storage roots; `StorageAccess` retains SAF permissions. `SaveStateCoordinator` serializes snapshots and uses `NonCancellable` to consume native save completion tickets, while file/repository tests cover import, cold-start lookup and atomic replacement. Low-storage, provider revocation, power loss and upgrade migration still need instrumented/device testing.
- **Controllers and audio:** `GamepadManager` observes persisted mappings and connected-device state; native input publishes values atomically for CPU-thread polling. AAudio has explicit pause-transition handling and a recovery thread; OpenSL ES is an alternate backend. Hot-plug across real devices, audio focus/route changes and long-session stability were not exercised.
- **Storage/security boundary:** The manifest uses SAF picker visibility declarations and does not request broad external-storage permissions in the inspected manifest. `MainActivity` is exported for launch/deep links, whose parsing is centralized in `GameLaunchShortcut`; the Discord OAuth callback is also exported when its optional SDK is enabled. Merged-manifest and malicious-intent behavior still need release-variant validation.

## Findings and prioritized backlog

### P1 — build and CI reliability

1. **The wrapper was not executable although the README documents `./gradlew`.** The tracked mode was `100644`, so the documented command failed immediately with `Permission denied`. CI worked around this with `chmod +x gradlew`. **Resolution:** the wrapper executable bit is now enabled in this branch. **Affected files:** `gradlew`, `README.md`, `.github/workflows/android-build.yml`.
2. **The declared Gradle daemon JDK and setup instructions disagreed.** `gradle/gradle-daemon-jvm.properties` pins Java 21, while the README and CI selected Java 17. A local `bash ./gradlew :app:testDebugUnitTest --no-daemon` reached Gradle 9.6 but failed while Foojay attempted to download the required Java 21 toolchain; the endpoint was unreachable. **Resolution:** README and CI now explicitly use JDK 21; app bytecode remains Java 17. **Affected files:** `README.md`, `.github/workflows/android-build.yml`, `gradle/gradle-daemon-jvm.properties`.
3. **Push CI did not include the active `chore/*` branch family.** The workflow only ran on pushes to `develop`, `feature/**`, and `ci/**`; pull requests into `develop` were covered. **Resolution:** push validation now includes `chore/**`. **Affected file:** `.github/workflows/android-build.yml`.
4. **A 45-second native VM startup timeout previously left the runtime active.** `AndroidRuntime::StartVm()` returned false on timeout without stopping or resetting its worker; `EmulatorBridge.startEmulation()` then cleared its Kotlin active flag on the same false result. A delayed native startup could persist behind a failed launch, and another start could be rejected while native state still said active. **Resolution:** the timeout path releases the runtime/startup locks and invokes `Shutdown()`. **Regression coverage:** the debug native oracle now includes `RunVmStartupTimeoutCleanupTest()`, which creates the pending VM state directly and asserts shutdown resets activity, pending startup state and worker lifetime. **Status:** implementation and regression coverage are present. Android Build Validation run #69 passed, including Kotlin unit tests and the dual 4 KiB/16 KiB debug APK build/package checks. The dedicated native timeout self-test is now invoked by a new `connectedDebugAndroidTest` emulator lane; that lane is pending its first run. **Affected files:** `app/src/main/cpp/ARM_ANDROID/include/emucorex/android_runtime.h`, `app/src/main/cpp/ARM_ANDROID/src/runtime/android_runtime.cpp`.
5. **CI does not execute Android instrumentation or native/game boot regression tests.** `.github/workflows/android-build.yml` ran successfully in Android Build Validation #69: Kotlin unit tests passed, the universal debug APK was built with 4 KiB and 16 KiB cores, and both native page-size libraries were verified in the package. A new Android emulator step now invokes `:app:connectedDebugAndroidTest` for the focused native timeout regression; it has not yet produced a result. Game boot and sustained-session checks remain outside this lane. Device-oriented tests exist under `app/src/androidTest/`. **Recommended:** add a documented emulator/device lane where the needed hardware/BIOS/game fixtures can be supplied legally and safely; keep physical-device-only checks explicitly separate.

### P2 — security, product policy and measurement

6. **Local arcade manifest resolution now normalizes and rejects traversal.** `NativeApp.resolveArcadeAssetUri()` uses `ArcadeDocumentIds.normalizeRelativeAssetPath()` before local or SAF resolution, and local resolution uses `resolveContainedFile()` to require canonical containment and a regular file. Focused JVM tests cover traversal, absolute paths, nested resolution and canonical symlink escape. **Status:** implemented; unit execution remains outstanding in this environment.
7. **Inherited Pro purchase gates remain in the product.** Play Billing is a dependency and permission, and settings code checks `pkg.spec.requiresPro` before enabling options (`app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/src/main/java/com/sbro/emucorex/ui/settings/SettingsScreen.kt`). The master plan already calls for auditing inherited purchase dependencies/gates. **Recommended:** inventory exactly what is gated and verify that core emulation remains free/offline; decide whether purchase flows are supported for the NEXUS application ID or should become optional community support before release.
8. **Privacy and licensing review of external integrations is incomplete.** Firebase Analytics/Auth/Firestore, feedback upload, Discord, multiplayer/WebRTC, RetroAchievements, Play services and optional SDK inputs are configured. The manifest declares network and billing permissions and exposes app/deep-link entry points. **Recommended:** document each data flow, consent/retention behavior, offline fallback, merged manifest/exported-component result, dependency provenance and applicable license; do not infer safety from the README's offline-first statement.
9. **There is no recorded repeatable gameplay performance baseline.** The repository has profiling-oriented device tests and tuning controls, but this pass found no committed benchmark protocol/results covering a named game/scene, device, renderer, sustained frame-time distribution, thermals and memory. **Recommended:** establish a reproducible baseline before performance changes and record raw conditions/results; do not make FPS or compatibility claims without them.

No P0 issue was confirmed in this static pass. This does not establish that the native core is free of P0 defects; runtime crash/data-loss behavior is not verified here.

## Verification record

- **Branch/status/history:** `chore/copilot-nexus-skill-system`, based at `957361b`; audit follow-up commits include `1139f28`, with containment tests and native oracle updates committed after that baseline. No user changes were present before the initial audit.
- **Unit-test attempt:** `bash ./gradlew :app:testDebugUnitTest --no-daemon` — **BLOCKED**, not passed. Gradle 9.6 started, then Java 21 provisioning failed because `api.foojay.io` could not be reached.
- **Containment follow-up unit-test attempt:** `./gradlew :app:testDebugUnitTest --no-daemon` — **BLOCKED**, not passed. The follow-up run reached the same Foojay Java 21 toolchain download failure.
- **Build/CI:** Android Build Validation #69 passed Kotlin unit tests, debug APK assembly, and both native page-size packaging checks. The newly added emulator instrumentation lane is awaiting its first run.
- **Instrumentation/native/game/device:** not run.
- **Performance/release/APK validation:** not run.

## Next recommended work

1. **P1:** Run the new `NativeVmStartupTimeoutTest` through the Android emulator CI lane and retain its instrumentation output. The test invokes the timeout-specific native self-test directly; it does not require the full Vulkan/TFX diagnostic suite.
2. **P1:** Run the corrected Gradle bootstrap and Kotlin tests in a JDK 21 + Android SDK/NDK environment; run the committed CI workflow on this branch and resolve the first reproducible failure.
3. **P1:** Add or document a safe emulator/device validation lane for surface lifecycle, pause/resume, save/load, controllers, audio and actual game boot. Use only legally obtained user-provided BIOS/game data.
4. **P2:** Run and retain the local arcade containment unit tests in the regular Kotlin test suite.
5. **P2:** Complete the privacy, purchase-gate, exported-component and license inventory.
6. **P2:** Capture the first repeatable sustained gameplay performance baseline.

The vendor PCSX2-derived core, physical-device behavior and public-release readiness remain **IN PROGRESS**, not VERIFIED.


## CI follow-up — 2026-12-16 (run #79)

**Update:** Android Build Validation run [#79](https://github.com/joparoxxx/NEXUS/actions/runs/49707561185) completed with conclusion **SUCCESS** on commit `40a4e58f2a89527762fcc1969f3560e4056b8288`. All workflow steps passed, including Kotlin unit tests, Debug APK builds for 4 KiB and 16 KiB native cores, package verification, and `NativeVmStartupTimeoutTest` on the Android API 35 emulator. The focused native VM startup timeout regression is therefore **CI-VERIFIED**. This does not verify physical-device behavior, real game boot, sustained performance, or release readiness.

**Next:** proceed to Android lifecycle validation (surface destruction/recreation, pause/resume, repeated launch/exit, save/load, controller and audio behavior), then test an actual legally supplied PS2 game/BIOS on physical ARM64 hardware. Keep those results separate from emulator CI evidence.


## CI follow-up — 2026-12-16 (run #83)

Android Build Validation [run #83](https://github.com/joparoxxx/NEXUS/actions/runs/49715841335) completed successfully on commit `1166852854b6fc54e2cd850ce4f1c6be84aab96c`. The workflow's Android API 35 emulator step invoked `connectedDebugAndroidTest` with the configured classes `NativeVmStartupTimeoutTest`, `EeFpuDivRoundingInstrumentedTest`, `EmulatorDataStorageInstrumentedTest`, and `StorageSelectionInstrumentedTest`; the task returned `BUILD SUCCESSFUL`. The job log does not surface per-test result lines, so the evidence is the successful instrumentation task/runner exit, not a separately audited test-result report. It does not cover physical ARM64 hardware, actual PS2 game boot, controller/audio hot-plug, or sustained gameplay.

## Follow-up static review — product/security boundaries

A targeted read of the current branch's Android manifest, Gradle dependencies, and settings screen confirms several items still require explicit policy and runtime review:

- The manifest requests `INTERNET`, `ACCESS_NETWORK_STATE`, and `com.android.vending.BILLING`; it removes inherited microphone and Bluetooth permissions. Billing remains a declared dependency and the settings UI still exposes Pro purchase/restore flows. Do not treat core emulation as paywalled or optional until the actual product-gate matrix and purchase identity have been reviewed.
- Firebase Analytics, Firestore and Auth, WebRTC, Play Billing, and an optional Discord SDK are declared in the app build. The presence of dependencies alone does not prove which events/data are transmitted or whether each integration is disabled/offline-safe. Trace initialization and call sites, then document collected data, destinations, consent, retention, and opt-out behavior.
- The manifest contains exported launcher/deep-link entry points and conditionally enabled Discord OAuth activities. Validate the merged Debug and Release manifests, intent filters, URI validation, and external-caller behavior. The FileProvider is explicitly non-exported with URI grants.
- README states GPL-3.0-or-later and references `LICENSE`, `LICENSE.SGSR`, and third-party notices. A complete license/SBOM audit has not been performed; preserve upstream and vendored notices and verify all redistributed SDK/native binaries before release.

These are audit observations, not confirmed vulnerabilities. No purchase, analytics, OAuth, or manifest behavior was changed in this documentation pass. Next implementation-independent gate is a call-site/data-flow inventory for Firebase, feedback upload, Discord, achievements, multiplayer/WebRTC and billing, followed by a release-variant merged-manifest check. Device-dependent validation remains separate.

### Data-flow inventory — first-party integration call sites

The following call-site inspection narrows the open privacy review. It is still a source-code inventory, not a packet capture, backend rules audit, or proof of production configuration:

| Integration | Observed behavior in source | Privacy/security review still needed |
|---|---|---|
| Feedback upload | `FeedbackUploadWorker` sends multipart HTTPS POST to the configured `BuildConfig.FEEDBACK_ENDPOINT`, adds a configured API-key header, and includes core version, device manufacturer/model, SoC label, locale, and Firebase account UID when available. | Confirm user disclosure/consent at submission, inspect exact attachment/log fields and redaction, retention/deletion policy, backend access controls, and ensure endpoint/key are absent or safely configured in public builds. |
| Cloud emulator profiles | `CloudEmulatorSettingsRepository` requires Firebase Auth and reads/writes/deletes Firestore documents scoped under the authenticated UID. Stored fields include profile metadata, source device ID, app/core version, portable settings, and per-game settings. | Inspect Firebase security rules, sign-in UX, export/delete semantics, settings payload allowlist (ensure no local paths, credentials, or private content), and account deletion behavior. |
| Discord OAuth | `DiscordTokenStore` encrypts the OAuth token at rest using AES/GCM with an app-owned Android Keystore key. | Verify OAuth scopes, redirect-state/PKCE protections, token revocation/logout, exported callback validation, and SDK/network behavior. Encryption at rest does not by itself validate the OAuth flow. |
| Multiplayer signaling | `MultiplayerSignalingClient` requires an HTTPS base URL, uses bearer tokens for room operations, sets `Cache-Control: no-store`, and exchanges room offers/answers/ICE candidates. | Document signaling provider, token issuance/expiry, room retention, abuse controls, IP exposure via ICE, and consent before peer connectivity. |
| RetroAchievements | Repository uses the configured username/account progress and remote account-progress fetch path, with local account-scoped cache. | Trace the native rc_client authentication and all remote endpoints; document credentials, game identifiers, achievement/session metadata, cache lifetime, logout clearing, and hardcore policy. |
| Google Play Billing | `ProPurchaseManager` initializes Play Billing, queries product details and owned purchases, launches a purchase flow, and restores ownership. Settings routes users to Pro purchase/restore UI; theme package selection checks `requiresPro`. | Decide whether the NEXUS package/application ID has valid Play product configuration, inventory every gated capability, and verify offline behavior and ownership restoration. No billing gate was removed. |

This inventory confirms network-backed features are optional user-facing workflows in several areas, but it does not establish that the entire app is network-free or that all integrations are disabled when unused. Next review: inspect Firebase rules/configuration and feedback payload construction/redaction, then validate merged manifests and release build configuration. Keep these findings as open review items until those checks are completed.


## CI follow-up — 2026-12-16 (run #88)

Android Build Validation [run #88](https://github.com/joparoxxx/NEXUS/actions/runs/49721209493) completed with conclusion **SUCCESS** on commit `038f7734b5bd7972db6ac4bd8fd37420c4d8150c`. Every job step passed: JDK 21 and Android SDK setup, Rust Android target setup, bundled PCSX2 patch verification, Kotlin unit tests, Debug APK builds for 4 KiB and 16 KiB native cores, packaged native-library checks, artifact upload, and the Android emulator integration smoke-test step. The Maven Central HTTP 429 retry wrapper did not mask a test failure; the Kotlin test step and the complete job succeeded. This is CI evidence only, not physical-device lifecycle or real-game validation.

## Follow-up privacy review — feedback and cloud profile behavior

A direct call-site review of `FeedbackScreen`, `FeedbackUploadScheduler`, `FeedbackUploadWorker`, `FeedbackModels`, and `CloudEmulatorSettingsRepository` establishes the following:

- Feedback submission queues the user's selected category, game title/serial, message, and any explicitly selected attachments under the app's `noBackupFilesDir`. Attachments are copied into the queue with per-file/total size limits and sanitized display names; the worker checks that each stored attachment remains inside the submission directory before upload.
- The UI currently calls `FeedbackUploadScheduler.enqueue(... includeDiagnostics = true ...)` unconditionally. There is no diagnostics opt-in control or clear in-screen inventory of the diagnostics fields in the inspected `FeedbackScreen`. This is a concrete consent/transparency gap to resolve before release, not evidence of unauthorized transmission.
- When diagnostics are included, the worker sends app/core versions, Android version/API, manufacturer/model, SoC label, hardware, supported ABIs, locale, and Firebase Auth UID when available. The request uses HTTPS, a configured API-key header, and multipart form data. Successful uploads delete the queued directory; retryable failures are retried up to the configured attempt limit and then the queue is deleted. Exact attachment contents are user-selected and can contain arbitrary personal data; the UI should explain this before submission.
- The cloud profile repository requires a signed-in Firebase user and scopes reads/writes/deletes beneath `users/{uid}/emulatorProfiles`. It serializes portable settings and sanitized per-game settings; the current sanitizer removes `customDriverPath` and forces the GPU driver type to the default. This is a narrow explicit sanitizer, so the full exported settings schema still needs review for other device-local or sensitive values.
- The tracked repository tree contains no Firebase rules/config file matching the usual `firestore.rules`, `firebase.json`, or `.firebaserc` names. This does not prove that deployed rules are absent; deployed Firebase security rules cannot be verified from this repository checkout. Obtain and review the actual deployed rules before claiming UID-scoped access is enforced server-side.
- The feedback endpoint/API key are supplied through Gradle build configuration. A source-level HTTPS check exists in the worker and scheduler, but public-build endpoint ownership, server retention/deletion, access controls, and whether secrets are safe to embed in a client APK remain unverified. A client-side API key must not be treated as a secret boundary.

**Required follow-up:** add a default-off diagnostics opt-in and plain-language disclosure covering the exact diagnostics fields; explain that user-selected attachments and message contents are uploaded; review the complete portable/per-game settings export allowlist; obtain deployed Firebase rules and feedback backend retention/access policy; and validate the merged Release manifest. No runtime behavior was changed in this audit update.
