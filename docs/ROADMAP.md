# NEXUS Product & Engineering Roadmap

**Project:** NEXUS — Android PlayStation 2 Emulator  
**Platform:** Android / ARM64  
**Distribution:** Free and open source  
**Roadmap status:** Active — baseline and premium foundation established; validation and product completion remain  
**Last reviewed:** 2026-12-16  
**Authoritative implementation baseline:** `main`  
**Related documents:** [Master Plan](NEXUS_MASTER_PLAN.md) · [Repository Audit](REPOSITORY_AUDIT.md) · [Brand Guidelines](BRAND_GUIDELINES.md)

---

## 1. Product goal

Deliver a dependable, polished Android PS2 emulator that is accurate, stable, configurable, and usable offline. “Premium” means quality and completeness, not a paid gate. Core emulation, local game launching, controls, saves, and essential settings remain free.

The priority order is:

1. Emulation correctness and user-data safety.
2. Build reproducibility and crash-free lifecycle.
3. Compatibility and real-device validation.
4. Performance and frame pacing measured on actual devices.
5. Complete, accessible product experience.
6. Optional integrations and visual polish.

Do not trade correctness or reliability for cosmetic changes or speculative speed hacks.

## 2. Scope boundaries

### In scope
- Android application and Compose UI.
- Existing PCSX2-derived native engine and JNI/Android integration.
- Game library, BIOS/game-folder setup, metadata, covers and per-game settings.
- Graphics/rendering configuration and diagnostics.
- Touch controls, physical controllers, audio, save states and memory cards.
- Texture packs, shader packs, cheats/patches and settings backup where already supported.
- Offline-first behavior, privacy, security, licensing and release engineering.

### Out of scope for this core roadmap
- Game-specific remaster packs, proprietary game assets, ISO modifications or game extraction pipelines.
- Windows-only mod loaders or binaries.
- Guaranteed FPS targets across devices.
- Paid subscriptions for essential emulator functionality.
- Replacing the PCSX2-derived engine during the foundation/reliability work.

Game-specific projects must remain separate from the emulator core and must not block NEXUS release readiness.

## 3. Current verified baseline

The repository already contains a substantial application and native integration. The static audit identified Compose screens, repositories, JNI/native runtime integration, OpenGL/Vulkan build paths, save/input/audio subsystems, and existing unit/instrumentation tests.

| Area | Current state | What is still required |
|---|---|---|
| Repository identity | NEXUS app ID and branding are present on `main` | Finish product-wide visual consistency and accessibility review |
| Build foundation | JDK 21 alignment, wrapper execution fix, Android CI workflow and 4 KiB/16 KiB packaging checks are present | Keep CI green and address any new reproducible failures |
| CI evidence | Android Build Validation run #66 completed successfully for commit `bd1fc86835bd509b594738b7894c4d2365b0a78c` | Ensure future PRs and the integration branch receive the same validation |
| Native VM timeout | Cleanup fix and a focused native oracle regression test are present | Execute the native build/test; code presence alone is not a passing test |
| Local arcade asset containment | Traversal/symlink containment logic and focused JVM tests are present | Confirm the test runs in the regular CI unit-test suite |
| Graphics/renderers | OpenGL/Vulkan configuration and graphics controls exist | Validate on real GPU families and document unsupported combinations |
| Saves and storage | Repositories, SAF handling and focused tests exist | Test real-device migration, interruption, permission revocation and restore |
| Controls/audio | Touch/gamepad/audio paths and tests exist | Test hot-plug, focus changes, latency and long sessions on devices |
| Privacy/licensing/product policy | Integrations and inherited billing gates are present | Complete data-flow, permission, license and purchase-gate review |
| Performance | Profiling-oriented tests/tools exist | Record repeatable sustained gameplay baselines |
| Release | No release candidate is validated | Complete release build, signing, install/update and regression gates |

**Status definitions**
- **Implemented:** code or documentation exists.
- **CI-verified:** relevant automated workflow completed successfully.
- **Device-verified:** exercised on real Android hardware.
- **Release-ready:** all applicable quality gates have evidence.

Never promote a task to Device-verified or Release-ready based only on static inspection or a successful compile.

## 4. Roadmap phases

### Phase 0 — Repository and build foundation
**Priority:** P0 · **Status:** CI foundation implemented; ongoing maintenance

Deliverables:
- Keep `main` as the stable baseline and use `develop` for integration.
- Use isolated `feature/*`, `fix/*`, and `docs/*` branches.
- Keep the Gradle wrapper, JDK 21 daemon, Android SDK, NDK and CMake requirements aligned.
- Verify bundled PCSX2 patches, Kotlin unit tests, debug APK assembly and both native page-size libraries in CI.
- Preserve upstream notices, third-party licenses and reproducible build instructions.

Acceptance:
- CI passes on every proposed integration change.
- Debug APK contains both `libemucore_4k.so` and `libemucore_16k.so`.
- No secrets, BIOS files, game dumps or signing credentials enter the repository.

### Phase 1 — Product identity and design system
**Priority:** P1 · **Status:** Foundation implemented; consistency review pending

Deliverables:
- Apply NEXUS naming, app identity, launcher mark, splash screen and release metadata consistently.
- Establish shared color, typography, spacing, shape, elevation and motion tokens.
- Standardize library, game details, settings, onboarding, dialogs, empty/loading/error states and in-game overlay.
- Support light/dark themes, dynamic layouts and readable contrast.
- Ensure touch targets, TalkBack semantics, keyboard focus and controller navigation.

Acceptance:
- No visible inherited EmuCoreX branding in user-facing NEXUS flows unless attribution is legally required.
- Screens share a coherent design language.
- Accessibility checks and responsive-layout tests pass on compact and large screens.
- Animations remain purposeful and do not block input or reduce readability.

### Phase 2 — Native lifecycle and application reliability
**Priority:** P0 · **Status:** In progress

Deliverables:
- Trace and validate JNI ownership, threading, VM startup/shutdown, pause/resume and render-surface lifecycle.
- Execute the VM startup-timeout cleanup regression.
- Test repeated launch/exit, interrupted startup, app background/foreground, screen lock and surface recreation.
- Ensure errors are surfaced clearly and the emulator can recover without force-closing.
- Audit crash handling and native resource cleanup.

Acceptance:
- No stale VM worker or active-state flag after failed startup.
- Repeated launch/exit and pause/resume do not leak or deadlock.
- Surface loss/recreation does not crash or leave a frozen render view.
- Native regression tests pass in a configured build environment.
- Real-device lifecycle tests pass on at least one supported ARM64 device.

### Phase 3 — Storage, saves and data integrity
**Priority:** P0 · **Status:** Implemented paths exist; device validation pending

Deliverables:
- Verify BIOS references and SAF game-folder permissions survive restart and app updates.
- Validate save-state create/load/delete/import/export and memory-card read/write flows.
- Test backup/restore and settings migration.
- Handle revoked document permissions, unavailable storage, low disk space and interrupted writes.
- Preserve database schemas, DataStore keys and existing user files.

Acceptance:
- No silent save or memory-card corruption in the test matrix.
- Failed writes report errors and preserve the last valid data.
- Backup/restore and permission recovery are documented and tested.
- Upgrade does not erase user data or change save compatibility unexpectedly.

### Phase 4 — Graphics, renderer and diagnostics
**Priority:** P1 · **Status:** Implemented controls; device validation pending

Deliverables:
- Inventory all existing GS/rendering options and identify which are safe, game-dependent or experimental.
- Validate Vulkan and OpenGL startup, renderer switching and surface recreation.
- Improve labels/help text for resolution scaling, blending, texture filtering, mipmapping, readbacks and hardware fixes.
- Add useful diagnostics for renderer, GPU/driver, resolution, frame pacing and relevant runtime errors.
- Keep safe defaults and per-game overrides.

Acceptance:
- Each exposed option maps to a real supported setting.
- Unsupported features are hidden or clearly marked.
- Renderer switching and settings persistence work after app restart.
- No graphics preset is marketed as universally fastest or universally compatible.

### Phase 5 — Controls, audio and gameplay session experience
**Priority:** P1 · **Status:** Implemented paths; device validation pending

Deliverables:
- Verify touch layout editing, resizing, opacity, placement and persistence.
- Verify physical controller mapping, analog axes, triggers, hot-plug and reconnect.
- Validate keyboard/mouse where supported.
- Test audio backend selection, pause/resume, focus loss, route changes and recovery.
- Polish in-game overlay responsiveness and safe quick actions.

Acceptance:
- Touch and physical controls remain responsive during gameplay.
- Controller reconnect does not require restarting the emulator.
- Audio resumes correctly after interruptions and does not remain stuck.
- Controls are usable across phone and tablet aspect ratios.

### Phase 6 — Game library and core product workflows
**Priority:** P1 · **Status:** Substantial implementation exists; end-to-end review pending

Deliverables:
- Complete first-run setup for BIOS, game folders and controller preferences.
- Verify scanning, duplicate handling, metadata, covers, search, sorting and recent games.
- Validate game detail pages and per-game settings.
- Ensure launching, returning to library and relaunching are predictable.
- Improve missing-artwork, invalid-image, unsupported-file and permission error states.

Acceptance:
- A new user can complete setup and launch a legally obtained game without network access.
- Library operations do not lose document permissions or game entries.
- Per-game settings do not unexpectedly overwrite global settings.
- All primary flows work with touch and controller/keyboard navigation where supported.

### Phase 7 — Packs, patches and customization
**Priority:** P2 · **Status:** Existing repositories/importers require end-to-end verification

Deliverables:
- Validate texture-pack import, game matching, replacement naming, rollback and recovery.
- Validate shader-pack import, activation, reset and renderer compatibility.
- Validate cheat/PNACH import, serial matching, enable/disable and persistence.
- Validate per-game settings profiles and backup/restore.
- Clearly separate safe defaults from experimental options.

Acceptance:
- Invalid archives and mismatched game packs fail safely.
- Import/replace operations are atomic or recoverable.
- Users can disable/remove a pack and return to the original state.
- No pack or patch is advertised as compatible without a tested game/revision.

### Phase 8 — Privacy, security, licensing and product policy
**Priority:** P0 before public release · **Status:** Not started

Deliverables:
- Inventory Firebase, analytics, authentication, Discord, feedback upload, multiplayer/WebRTC, achievements, Play services and billing.
- Document data collected, purpose, network destinations, consent, retention and offline behavior.
- Review exported activities, deep links, OAuth callbacks, merged manifests and untrusted intent input.
- Review dependency provenance and third-party license obligations.
- Audit inherited Pro purchase gates and upstream-only product IDs. Confirm core emulation remains free and offline; disable or redesign unsupported purchase flows.
- Provide clear privacy and legal documentation.

Acceptance:
- Every network integration has a documented purpose and opt-in/disable behavior where appropriate.
- No upstream credentials or purchase product IDs are assumed to work for NEXUS.
- Exported components validate inputs and expose no unintended data.
- License notices and source-distribution obligations are satisfied.

### Phase 9 — Performance and compatibility program
**Priority:** P1 · **Status:** Not started; tools exist but baseline is missing

Deliverables:
- Establish a repeatable benchmark protocol before changing performance defaults.
- Record device model, SoC/GPU, Android version, driver, renderer, game/scene, resolution, settings and thermal state.
- Measure average FPS, frame-time distribution, stutter, CPU/GPU load, memory and thermals over short and sustained sessions.
- Test representative game categories and renderer combinations.
- Change one variable at a time; retain before/after results and rollback criteria.
- Build a compatibility matrix with known issues and tested settings.

Acceptance:
- Every performance claim has reproducible before/after evidence.
- No default is changed based only on one game or one device.
- Sustained tests account for thermal throttling.
- Known incompatibilities and workarounds are documented.
- No universal 60/120 FPS promise is made.

### Phase 10 — Release candidate and public release
**Priority:** P0 · **Status:** Not started

Deliverables:
- Run all Kotlin unit tests, native tests, patch checks and applicable instrumentation tests.
- Run the real-device regression matrix: first launch, BIOS/game setup, launch/exit, pause/resume, surface recreation, controller, audio, save/load, memory card and renderer.
- Build and install release APKs; validate signing, versioning, update/install behavior and 4 KiB/16 KiB packaging.
- Review privacy policy, license notices, attribution, changelog and compatibility notes.
- Publish reproducible build steps, known limitations and rollback guidance.
- Keep release artifacts free of BIOS and copyrighted game files.

Acceptance:
- All release-blocking CI and device tests pass with recorded evidence.
- Release APK installs and upgrades correctly on supported Android versions.
- Save data remains intact through upgrade.
- Signing and provenance are verified.
- Public documentation accurately describes tested compatibility and limitations.

## 5. Execution order and release blockers

Work must proceed in this order unless a confirmed blocker requires a change:

1. Close Phase 0 build/CI gaps and run the pending native VM timeout test.
2. Complete Phase 2 lifecycle validation.
3. Complete Phase 3 save/storage validation.
4. Complete Phase 8 privacy, security, license and billing review in parallel with device QA.
5. Validate Phases 4–6 on real devices.
6. Complete Phase 7 import/rollback tests.
7. Establish Phase 9 performance baseline and compatibility matrix.
8. Run Phase 10 release candidate checks.

**Release blockers:** native lifecycle failure, data loss/corruption, unverified release signing, unresolved licensing obligations, unsafe exported components, broken core offline launch, or a failing release CI workflow.

Cosmetic polish and optional online integrations must not delay fixing a release blocker.

## 6. Test matrix

| Test group | Minimum coverage | Evidence |
|---|---|---|
| Build | Debug build, release build, 4 KiB/16 KiB packaging | CI logs and artifact inspection |
| Native | VM startup timeout, shutdown, JNI error paths | Native test output |
| Lifecycle | Launch, pause, resume, surface loss/recreation, repeated exit | Device test report |
| Storage | SAF permission persistence, backup/restore, interrupted writes | Instrumentation report |
| Gameplay | Several legally obtained games from different workload categories | Device/game/scene notes |
| Graphics | Vulkan and OpenGL where supported; renderer switch | Screenshots and logs |
| Input | Touch, physical controller, hot-plug, remapping | Device test report |
| Audio | Pause/resume, focus loss, route changes, long session | Device test report |
| Performance | Sustained frame-time, thermals, memory and CPU/GPU load | Raw benchmark record |
| Security/privacy | Deep links, exported components, permissions, network flows | Review checklist |
| Release | Install, upgrade, signing, app data preservation | Release QA report |

Hardware-dependent tests must be labeled separately from host-only unit tests. A test that cannot run in CI must still have a documented manual procedure and a recorded result before release.

## 7. Definition of done

A roadmap item is complete only when:
- Implementation is present and wired into the actual product.
- Relevant automated tests pass, or a manual verification procedure and result are recorded.
- Existing functionality and user data are preserved.
- UI states, errors, accessibility and offline behavior are handled.
- Documentation and changelog are updated where user-visible behavior changes.
- The change is reviewed on a non-`main` branch before integration.

## 8. Work tracking template

For each task, record:

- **Task / phase:**
- **Priority:** P0 / P1 / P2
- **Status:** Not started / In progress / Implemented / CI-verified / Device-verified / Blocked
- **Branch / commit:**
- **Files or subsystems:**
- **Tests run and exact result:**
- **Device / Android / GPU / renderer:** (if applicable)
- **Known limitations:**
- **Next acceptance gate:**

Update this roadmap when implementation or test evidence changes. Do not mark work complete because a prompt was written, a code path was inspected, or a build was merely attempted.
