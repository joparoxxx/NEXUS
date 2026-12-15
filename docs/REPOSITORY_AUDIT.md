# NEXUS Repository Audit

**Audit status:** Initial inventory; not a complete line-by-line audit  
**Repository:** `joparoxxx/NEXUS`  
**Default branch:** `main`  
**Baseline commit:** `d46e02cdde2868b3ffc2b121b6067268cc6c4514`  
**Upstream tag:** `v0.6.5`

## Verified repository facts

- The fork's `main` points to the exact v0.6.5 baseline commit.
- The repository is public and the connected GitHub account has push/admin permissions.
- The root includes `app/`, `native-ui/`, Gradle wrapper/configuration, `LICENSE`, `LICENSE.SGSR`, and a README.
- Android app uses Kotlin and Jetpack Compose.
- Native integration is C++ through JNI.
- The app module configures Android NDK `29.0.14206865` and CMake `3.22.1`.
- The app currently uses namespace and application ID `com.sbro.emucorex`.
- The app Gradle configuration reports versionName `0.6.5` and versionCode `269`.
- ABI filter is currently `arm64-v8a`.
- Native packaging builds separate 4 KiB and 16 KiB page-size variants.
- The app depends on the `:native-ui:android` module.
- The manifest includes Android TV support, document-picker visibility declarations, Discord components and a FileProvider.
- Dependencies include AndroidX/Compose, Room, DataStore, Firebase, Play services, WebRTC and optional Discord SDK integration.
- The README still describes current app scope as version `0.6.1`, so documentation is stale relative to the Gradle version.
- The app build script contains required patch archive validation and secondary 16 KiB native-core build tasks.

## High-risk compatibility areas

1. **Native core:** JNI contracts, native library names, CMake options, core initialization and shutdown.
2. **Page-size variants:** Both 4 KiB and 16 KiB native libraries are part of packaging; do not simplify without device/API validation.
3. **Persistence:** Room schemas, DataStore keys, memory cards, save states and user-selected SAF folder grants.
4. **Package identity:** Changing `applicationId` creates a separate Android app identity and does not automatically migrate private app data.
5. **External integrations:** Firebase, Play Billing/Review, Discord, multiplayer, WebRTC and RetroAchievements require individual dependency, privacy and licensing review.
6. **Build prerequisites:** Android SDK, pinned NDK/CMake, bundled patch archive and optional Discord SDK inputs may be needed for a reproducible build.
7. **Licensing:** Root GPL license and `LICENSE.SGSR` are not a substitute for a complete third-party license inventory.

## Findings requiring deeper inspection

- Exact Kotlin package and screen/navigation structure.
- Complete native source boundaries and upstream modifications.
- JNI method inventory and thread/lifecycle assumptions.
- Database entities, schema versions and migration coverage.
- Save-state and memory-card storage behavior.
- Full list of bundled native libraries and their licenses.
- Existing unit, instrumentation and native test coverage.
- GitHub Actions workflows and whether they build the full Android/native targets.
- Release signing, secrets and reproducible release process.
- Actual runtime behavior on supported Android versions and devices.

## Baseline verification status

No Android build or emulator/device runtime test has been executed by this audit. Build success, performance, stability and game compatibility are therefore **not yet verified**.

## Next audit actions

1. Inspect Gradle version catalog, root/app/module build scripts and all workflows.
2. Enumerate Kotlin source packages and Compose entry points.
3. Map native CMake targets, JNI exports and core initialization.
4. Inspect persistence models and migration tests.
5. Inventory licenses and optional SDK binaries.
6. Run a clean baseline build in an Android SDK/NDK-capable environment.
7. Record exact commands, tool versions, logs and unresolved failures.
