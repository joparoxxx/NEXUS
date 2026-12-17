# NEXUS Foundation Audit

**Review date:** 2026-12-17  
**Branch:** `feature/nexus-premium-foundation`  
**Scope:** Static review of Android build configuration, manifest, Kotlin persistence/security entry points, integrations, and repository license markers. This is not a device, legal, or complete line-by-line audit.

## Executive result

**Phase 0 remains IN PROGRESS.** The Android CI acceptance gate now passes on run #102, including Kotlin unit tests and debug APK packaging for both native page-size variants. Product-policy, security-validation, native-runtime, device, and exhaustive license tasks remain open; they are not being marked complete based on static inspection alone.

## Build and CI

- The Gradle daemon JVM pin is Java 21 (`gradle/gradle-daemon-jvm.properties`).
- Corrected `.github/workflows/android-build.yml` from JDK 17 to Temurin JDK 21 to match the repository's toolchain requirement.
- Run #100 was cancelled after later commits superseded its branch head; it is not counted as a passing run.
- Android Build Validation run #102 completed successfully: JDK 21 setup, Android SDK/build packages, Rust Android target, bundled PCSX2 patch verification, Kotlin unit tests, debug APK build for 4 KiB and 16 KiB native cores, package verification of both native libraries, and APK artifact upload all passed.
- [Run #102](https://github.com/joparoxxx/NEXUS/actions/runs/50070715475) is the verified CI evidence for this audit.
- This is a debug build acceptance result, not a release-signing, Play Console, or on-device gameplay validation.

## Persistence and user data

Static review confirmed:
- Room database `HubDatabase` is schema version 2, exports schemas, and declares an automatic migration from version 1 to 2.
- Save-state repository includes compatibility detection for current and legacy save-state formats, import preview, bounded candidate counts, and import size limits.
- Memory-card repository explicitly avoids rewriting existing cards and only creates a default card on a pristine install.
- Settings backup and SAF-based storage paths exist in the app architecture.
- RetroAchievements credentials are stored encrypted with Android Keystore AES-GCM; the store handles lost keys by clearing unrecoverable secrets.

Still required:
- Run migration tests against real version-1 user data.
- Exercise interrupted save/import/backup writes, SAF permission revocation, and memory-card preservation on Android devices.
- Confirm all persisted keys and native save-state paths remain compatible across app upgrades.

## Privacy, security, and integrations

Static review found these integrations/dependencies in the app configuration and source tree:
- Firebase Analytics, Firestore, and Authentication.
- Google Play Billing, in-app review, and Age Signals.
- Optional Discord SDK integration and OAuth callback activity.
- WebRTC-based multiplayer/network features.
- Feedback upload worker and configured endpoint/key inputs.
- RetroAchievements account integration.

Positive controls observed:
- Analytics helper documents bounded technical event dimensions and prohibits game titles, serials, file paths, account identifiers, and user-provided strings.
- Ad storage, ad user data, and ad personalization are explicitly denied in the analytics helper.
- Age Signals handling denies analytics storage for users identified as minors.
- Discord SDK components are conditionally enabled when the optional SDK is present.
- RetroAchievements secrets use Android Keystore-backed AES-GCM storage.
- The inspected manifest does not declare broad external-storage permissions.

Open security/privacy gates:
- Analytics collection is enabled by default and analytics storage is initially granted. Decide and document the NEXUS consent/disclosure policy before release; minor handling alone does not settle the general consent requirement.
- Validate all incoming `nexus://launch` and legacy `emucorex://launch` intents, including malformed/untrusted URIs and file/document references.
- Validate the exported Discord OAuth callback and its state/redirect checks with the real optional SDK configuration.
- Document exact data fields, endpoints, retention, and opt-out behavior for Firebase, feedback, multiplayer/WebRTC, Discord, and RetroAchievements.
- Review merged release manifest, exported components, backup/data-extraction rules, and network security configuration.
- Review Play Billing and Pro gates before enabling purchases. The inspected purchase manager still uses inherited product IDs `emucorex_pro`, `emucorex_pro_supporter`, and `emucorex_pro_patron`; no evidence was found that these products are configured for NEXUS's application ID. Keep purchase availability unverified until the Play Console catalog and all gated features are confirmed. Essential emulator functionality must remain free and usable offline.

## Native/JNI boundary

- The app retains the existing PCSX2-derived native core and JNI boundary as required by the product architecture.
- `AndroidRuntime::StartVm()` waits up to 45 seconds for the upstream startup callback. On timeout it returns failure while the VM worker remains owned by the runtime; `Shutdown()` marks a pending startup failed, requests stop, and joins the worker. This path still needs a deterministic regression test for timeout, late startup callback, and cleanup ordering.
- The current native self-test entry point in `AndroidRuntime` exercises shader-preparation lifecycle behavior; it is not evidence that the VM startup-timeout regression was executed.
- `OracleProcessGuardTests.h` tests the oracle process guard's exit, timeout, memory, descriptor, and signal behavior; it is not the VM startup-timeout test.
- The default Android CI run does not build and execute the debug-only native oracle. Native test configuration and execution therefore remain a separate gate.
- Full native-core source review and real Android game boot remain separate acceptance gates.

## License and provenance inventory

Repository markers include the root project license, `LICENSE.SGSR`, bundled font OFL notices, and third-party notices/licenses in native dependencies (including ASTC encoder and Capstone). The native tree is large and contains many vendored dependencies. This review did not establish a complete per-dependency license/provenance matrix or confirm every bundled binary's redistribution terms.

Before release:
1. Generate and review a complete dependency and vendored-source license inventory.
2. Confirm all required copyright, attribution, source-offer, and license texts ship with the app/source distribution.
3. Verify optional Discord SDK and all binary artifacts are legally redistributable under their actual agreements.
4. Record upstream source revisions and all local modifications.

## Phase 0 exit criteria

| Gate | Current result |
|---|---|
| Repository identity, branch policy, app ID, README and CI foundation | Implemented |
| JDK/Gradle alignment | Corrected and verified by run #102 |
| Kotlin tests and dual page-size debug APK packaging | Passed in run #102 |
| Native VM startup-timeout regression test | Not yet implemented/executed as a dedicated test |
| JNI/native lifecycle and Android game-boot validation | Pending device/native lane |
| Persistence migration and interrupted-write validation | Static implementation present; device validation pending |
| Privacy/data-flow and exported-component review | Static findings recorded; policy and runtime checks pending |
| Play Billing/Pro product mapping and free/offline policy | Unresolved |
| Complete third-party license/provenance inventory | Unresolved |

**Exit rule:** Do not close Phase 0 until the build workflow passes, the VM startup-timeout regression is deterministically tested, product/privacy decisions are documented, the license inventory is complete, and device-dependent validation has an explicit verified result or a separately approved tracked hardware gate.
