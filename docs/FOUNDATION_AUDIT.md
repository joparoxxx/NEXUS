# NEXUS Foundation Audit

**Review date:** 2026-12-18  
**Branch:** `feature/nexus-premium-foundation`  
**Scope:** Static review of Android build configuration, manifest, Kotlin persistence/security entry points, integrations, and repository license markers. This is not a device, legal, or complete line-by-line audit.

## Executive result

**Phase 0 remains IN PROGRESS.** CI run #111 passed the native VM startup-gate tests, Kotlin unit tests, Android instrumentation-test compilation, and debug APK packaging for both native page-size variants. Atomic save-state writer coverage and the latest privacy/Billing/deep-link changes were committed after that run and still require a fresh successful CI result. Workflow run #117 remains queued against an older commit (`65f7e4b`), so it does not validate the current branch head. Analytics now defaults off with consent denied; Billing is disabled pending NEXUS product verification; both NEXUS and legacy launch schemes are accepted with tests. Native runtime/device, server-side privacy retention, OAuth callback verification, and exhaustive license tasks remain open.

## Build and CI

- The Gradle daemon JVM pin is Java 21 (`gradle/gradle-daemon-jvm.properties`).
- Corrected `.github/workflows/android-build.yml` from JDK 17 to Temurin JDK 21 to match the repository's toolchain requirement.
- Run #100 was cancelled after later commits superseded its branch head; it is not counted as a passing run.
- Android Build Validation run #111 completed successfully: JDK 21 setup, Android SDK/build packages, Rust Android target, bundled PCSX2 patch verification, native VM startup-gate regression tests, Kotlin unit tests, Room migration instrumentation-test compilation, debug APK build for 4 KiB and 16 KiB native cores, package verification of both native libraries, and APK artifact upload all passed.
- [Run #111](https://github.com/joparoxxx/NEXUS/actions/runs/50091148127) is the latest verified CI evidence for this audit. Instrumentation tests were compiled, not executed on a physical device/emulator.
- This is a debug build acceptance result, not a release-signing, Play Console, or on-device gameplay validation.

## Persistence and user data

Static review confirmed:
- Room database `HubDatabase` is schema version 2, exports schemas, and declares an automatic migration from version 1 to 2.
- Save-state repository includes compatibility detection for current and legacy save-state formats, import preview, bounded candidate counts, and import size limits.
- Memory-card repository explicitly avoids rewriting existing cards and only creates a default card on a pristine install.
- Settings backup and SAF-based storage paths exist in the app architecture.
- RetroAchievements credentials are stored encrypted with Android Keystore AES-GCM; the store handles lost keys by clearing unrecoverable secrets.

Still required:
- Execute the Room v1→v2 migration instrumentation test against a device/emulator and real version-1 user data; CI currently compiles this test only.
- Execute the new atomic save-state writer regression tests in CI, then exercise interrupted save/import/backup writes, SAF permission revocation, and memory-card preservation on Android devices.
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
- Analytics collection now defaults to disabled and Analytics Storage is initially denied. No user-facing opt-in UI was located, so do not enable collection until disclosure and affirmative consent are implemented. See `PRIVACY_DATA_FLOW.md`.
- Both `nexus://launch` and legacy `emucorex://launch` schemes are now parsed and regression-tested. Malformed/untrusted URI, content/file reference, and permission boundary testing remains a device/instrumentation gate.
- Validate the exported Discord OAuth callback and its state/redirect checks with the real optional SDK configuration.
- `PRIVACY_DATA_FLOW.md` now records source-observed fields, destinations, controls, and known local handling. Firebase Console retention, feedback-server retention/deletion, multiplayer worker logs/TTL, and provider-side retention remain unverified; do not publish a retention promise until owners confirm it.
- Review merged release manifest, exported components, backup/data-extraction rules, and network security configuration.
- Play Billing connection, product query, purchase and restore are now disabled by default until the inherited IDs `emucorex_pro`, `emucorex_pro_supporter`, and `emucorex_pro_patron` are verified in NEXUS's Play Console catalog and entitlement behavior is audited. Existing local Pro preference is not overwritten by this gate. Essential emulator functionality remains free and usable offline.

## Native/JNI boundary

- The app retains the existing PCSX2-derived native core and JNI boundary as required by the product architecture.
- `AndroidRuntime::StartVm()` waits up to 45 seconds for the upstream startup callback. The native VM startup-gate helper and regression tests now cover timeout/late callback rejection, successful wakeup, and shutdown waking a pending startup as failure; these tests passed in CI run #111.
- This validates the extracted startup gate behavior, not full Android VM worker cleanup ordering or real game boot. Full native-core source review and real Android game boot remain separate acceptance gates.
- Full native-core source review and real Android game boot remain separate acceptance gates.

## License and provenance inventory

Repository markers include the root GPLv3 license, `LICENSE.SGSR`, four bundled font OFL notices, and numerous native third-party license files. See `THIRD_PARTY_LICENSE_INVENTORY.md` for the discovered marker paths and known examples. This is still a partial inventory: the per-dependency SPDX/provenance matrix, exact compiled subsets, optional SDK binary terms, and packaged notice audit are not complete.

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
| Native VM startup-timeout gate regression test | Passed in CI run #111; full Android lifecycle/device validation pending |
| JNI/native lifecycle and Android game-boot validation | Pending device/native lane |
| Persistence migration and interrupted-write validation | Room migration test compiles in run #111; atomic save-state writer tests added, latest CI validation pending; device validation pending |
| Privacy/data-flow and exported-component review | Analytics off by default; data-flow register added; server retention, consent UI, OAuth callback and release manifest review pending |
| Play Billing/Pro product mapping and free/offline policy | Billing disabled; NEXUS Play Console product mapping still unverified |
| Complete third-party license/provenance inventory | Partial marker inventory documented; per-dependency review and packaged notices pending |

**Exit rule:** Do not close Phase 0 until the latest commit passes the full build workflow, the VM startup-timeout regression is deterministically tested, privacy/Billing decisions are implemented and documented, the complete license/provenance and packaged-notice audit is reviewed, OAuth/runtime security checks pass, and device-dependent persistence/native lifecycle validation has a verified result or a separately approved tracked hardware gate.

## CI queue incident — 2026-12-18

- Android Build Validation run #117 (run ID 50096876100) is still queued for commit `65f7e4b4632373005c3a8ecfd4e0572b11e7ea75`; GitHub reports zero assigned jobs. This is not a test failure because no runner has started a job.
- The current feature branch head is `c6ee2b8b13fcbbfc03628431bc2b47d4c2f82100`. Run #117 is stale and cannot validate the current head.
- The workflow already declares `workflow_dispatch` and push triggers for `feature/**`. The connected GitHub actions available to this maintenance session expose run/job reads and failed-job reruns, but not workflow dispatch or cancellation. A queued run with no jobs cannot be repaired by retrying failed jobs.
- Do not mark CI green or Phase 0 complete until a fresh run for the current branch head completes successfully. If the push-triggered run is not created, use GitHub Actions → Android Build Validation → Run workflow, selecting `feature/nexus-premium-foundation`; cancel the stale queued run from the Actions UI if GitHub continues to hold it.
