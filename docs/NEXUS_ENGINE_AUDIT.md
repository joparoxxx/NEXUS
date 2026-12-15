# NEXUS Engine Reliability Audit

Audit baseline: `develop` at the EmuCoreX v0.6.5 fork baseline.
Scope: source-tree inspection of the Android app, Kotlin runtime bridge, JNI exports, native CMake integration, test inventory, and build configuration.
Status: static inspection only. No Gradle build, NDK build, emulator run, or physical-device test has been executed as part of this audit.

## Executive summary

NEXUS already contains a substantial Android emulator implementation. It is not a blank frontend: the repository includes a PCSX2-derived native core, Kotlin/Compose application, JNI bridge, 4 KiB and 16 KiB native-core packaging, renderer and GPU-driver management, save-state coordination, input systems, and broad automated test coverage.

The safest strategy is to harden and validate this implementation before large architectural rewrites. Do not rename the Android application ID, Kotlin package, JNI symbols, native library names, or persisted-data locations as part of a cosmetic branding change.

## Confirmed architecture

- Android app: Kotlin, Jetpack Compose, Android Gradle Plugin, DataStore, Room and related AndroidX libraries.
- Native runtime: C++ through JNI, with PCSX2-derived core sources under `app/src/main/cpp/PCSX2`.
- Android native adaptation: `app/src/main/cpp/ARM_ANDROID`, including runtime, platform, input, diagnostics, and JNI code.
- Native bridge: `EmulatorBridge.kt` serializes native operations on a single-thread IO dispatcher; `NativeApp.kt` loads the selected native core and declares JNI entry points.
- Surface lifecycle: `SurfaceLifecycleCoordinator.kt` tracks surface generations and serializes create/change/destroy/rebind operations.
- Save states: `SaveStateCoordinator.kt` serializes snapshot tickets and waits for native completion on IO while protecting in-flight writes from coroutine cancellation.
- Page-size support: Gradle builds the standard 4 KiB core and separately configures/stages a 16 KiB core. `AndroidNativeCoreSelector.kt` selects the matching library from the runtime page size.
- ABI: currently `arm64-v8a` only.
- Toolchain declared in `app/build.gradle.kts`: NDK `29.0.14206865`, CMake `3.22.1`, Java compatibility 17, min SDK 29, target SDK 37, version 0.6.5 / code 269.

## Existing automated tests

The tracked tree contains:
- 162 Kotlin unit-test files under `app/src/test`.
- 45 Android instrumentation/device-test files under `app/src/androidTest`.

Coverage includes native-core selection, renderer lifecycle, Vulkan startup guards, surface recovery, save-state and memory-card persistence, gamepad behavior, GPU-driver compatibility, shader preparation, storage access, and UI behavior.

These counts are source-file counts, not a statement that the tests currently pass.

## Findings and risks

### P0 — Build reproducibility is not yet demonstrated

- No GitHub Actions workflow exists under `.github/workflows/` in the audited tree.
- The Android build expects a local Android SDK and the exact NDK/CMake versions.
- `preBuild` depends on `verifyBundledPatches`, which validates a pinned `patches.zip` SHA-256 and requires at least 1,000 PNACH entries.
- The native CMake configuration requires the PCSX2 source tree and Oaknut headers.
- Discord SDK integration is optional and conditionally included when its AAR, header, and arm64 library are available.
- A reproducible CI job must document/provision required inputs without checking secrets, BIOS files, or game images into the repository.

Action: establish a documented, repeatable CI build path before claiming build health.

### P0 — JNI and package identity are tightly coupled

- Kotlin JNI declarations use the `com.sbro.emucorex` package.
- Native exported symbols include names such as `Java_com_sbro_emucorex_core_NativeApp_initialize`.
- The Android namespace and application ID are both `com.sbro.emucorex`.
- Manifest deep links and actions still use the EmuCoreX scheme/action identifiers.
- Firebase, Discord OAuth, analytics, and multiplayer configuration may also depend on upstream identity.

Action: treat package/application identity migration as a dedicated compatibility project. Inventory every consumer, define data migration and update behavior, and add JNI smoke checks before changing any identifiers.

### P1 — Native runtime and surface lifecycle are critical paths

- `EmulatorBridge` uses a single-thread dispatcher for ordered native operations and maintains VM/shutdown state.
- Surface callbacks are generation-aware to prevent stale queued callbacks from overriding a newer surface.
- Native shutdown, surface destruction, VM boot, and renderer recreation must remain correctly ordered.

Action: preserve the existing serialization model. Extend tests around rapid surface replacement, activity recreation, background/foreground transitions, repeated shutdown, failed VM boot, and renderer restart. Do not move native calls to arbitrary coroutine dispatchers without a lifecycle review.

### P1 — 4 KiB / 16 KiB packaging is release-critical

- The runtime selector supports 4,096-byte and 16,384-byte page sizes.
- The Gradle build has a separate 16 KiB CMake output and generated JNI library staging path.
- CMake bakes the selected host page size into the native core configuration.

Action: verify both native variants exist in every release artifact and run on corresponding Android page-size environments. Add artifact inspection to CI; a successful Kotlin compilation alone is insufficient.

### P1 — External services and upstream identity need isolation

The build and manifest contain inherited integrations/configuration for Firebase, Google Play billing/review, Discord, RetroAchievements, and a multiplayer signaling endpoint. The manifest also declares the upstream Discord application identifier and OAuth scheme.

Action: create a service inventory identifying owner, credentials/config source, endpoint, user-data implications, and whether NEXUS will retain, replace, or remove each integration. Do not silently reuse upstream service identities for an independent product.

### P1 — License and asset compliance must be continuously checked

The repository contains the GPLv3 PCSX2 license and many third-party license files (including LGPL/GPL components and other permissive licenses). A root-level license file alone is not a complete inventory of every bundled component's obligations.

Action: generate a machine-readable third-party inventory from the actual linked/bundled components, preserve copyright notices, and review source/binary distribution obligations before publishing NEXUS builds. Do not bundle BIOS files or copyrighted game images.

## Recommended next implementation sequence

1. Add CI that can at minimum validate Gradle configuration and Kotlin/unit tests; then add native build and artifact inspection once all required source/assets are available in CI.
2. Add explicit checks for 4 KiB and 16 KiB native libraries in generated APK/AAB artifacts.
3. Add JNI declaration/export parity validation and smoke tests for required native entry points.
4. Add lifecycle regression tests for surface churn, activity recreation, shutdown races, and save-state cancellation.
5. Build an integration inventory for Firebase, billing, Discord, multiplayer, and RetroAchievements before replacing upstream identities.
6. Complete the per-component license and asset audit before first public NEXUS release.

## Validation record

- Repository tree and selected Kotlin, C++, manifest, CMake, and Gradle sources inspected through GitHub.
- Test inventory counted from tracked source paths.
- No source code behavior changed by this audit.
- No Gradle, CMake, APK, AAB, emulator, or device test executed.
