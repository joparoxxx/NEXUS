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

## Roadmap

### Phase 0 — Repository and build foundation

**Status: Deferred by user decision.** The remaining native/JNI, persistence, privacy, billing, and licensing audit items are intentionally skipped for now and are not being represented as verified or complete. Revisit them during release-readiness work if needed.
- [x] Preserve the upstream baseline on `main`.
- [x] Establish `develop` and feature/fix branch policy.
- [x] Add Android CI for patch verification, Kotlin unit tests, debug APK build, and 4 KiB/16 KiB library checks.
- [x] Validate successful Android CI, including native VM startup-gate regression tests and Room migration instrumentation-test compilation (run #111).
- [x] Disable Firebase Analytics collection by default; consent and ad-related storage start denied. No opt-in UI exists yet, so collection remains off.
- [x] Disable Play Billing connection, purchase, and restore until NEXUS Play Console products and entitlements are verified; local emulator and local Pro preference remain untouched.
- [x] Accept both `nexus://launch` and legacy `emucorex://launch` deep links with regression coverage.
- [x] Record implementation-derived privacy/data flows and discovered license markers; exact server retention and complete dependency licensing remain unresolved.
- [ ] Complete native/JNI, persistence, privacy, and third-party license audits.
- [ ] Execute Room migration and save-state interrupted-write instrumentation tests on a device/emulator; CI unit tests now cover atomic file-write failure and collision behavior.
- [ ] Audit inherited Play Billing and Pro feature gates; remove upstream-only purchase dependencies or redesign them as clearly optional community support.

### Phase 1 — Product identity and design system

**Status: In progress.** Continue from the approved NEXUS Liquid Glass direction. Phase 0's deferred audit items must not block this phase.
- [x] Establish shared NEXUS Material 3 shape scale, named spacing increments, and 48 dp minimum touch-target token; apply the shared shape scale to standard light, dark, and Pro themes.
- [x] Set the visible app name to NEXUS.
- [x] Set Android application ID to `com.joparoxxx.nexus`.
- [x] Establish NEXUS launcher mark and core color tokens.
- [x] Replace inherited upstream-facing README with independent NEXUS documentation.
- [x] Apply shared styled Surface/Button wrappers to Home library, Game Details, Settings, Emulation, and Theme Manager; continue auditing secondary screens for consistency.
- [x] Adopt the approved NEXUS Liquid Glass direction in the shared theme layer: translucent AERO panels, glass headers, and violet/cyan accents.
- [x] Refine shared glass surfaces with layered specular highlights, subtle violet/cyan edge tint, fine inner outlines, and restrained elevation.
- [x] Refine AERO buttons with a brighter glass gradient, reflective edge treatment, and pressed-state adjustment.
- [x] Confirm Home, Game Details, Settings, and Emulation screens use the shared styled Surface/Button wrappers; their existing layouts and emulator input/rendering paths remain intact.
- [x] Enforce landscape orientation on the main app activity and ignore legacy portrait/auto preference changes for the NEXUS shell.
- [ ] Refine the in-game status/performance HUD into a compact, low-obstruction glass overlay; validate visibility, readability, and touch-control clearance on device.
- [ ] Replace the inherited screen compositions with a purpose-built NEXUS console dashboard: Home, Library, Game Details, Settings, and gameplay overlay; do not treat wrapper styling as a completed redesign.
- [ ] Apply distinct Dark and Light Liquid Glass palettes with violet/cyan gamer accents, accessible contrast, and consistent component states.
- [ ] Rework primary navigation, featured-game presentation, recently played/library browsing, game actions, and settings information hierarchy for landscape layouts.
- [ ] Preserve existing emulator launch, save-state, memory-card, controller, and gameplay rendering paths while replacing presentation layers.
- [ ] Validate layouts at multiple landscape aspect ratios and verify controller/focus navigation.
- [ ] Run a manual build and visual/performance pass on device before considering Liquid Glass polish complete.
- [x] Define explicit display-medium and display-small typography roles; migrate Home library section spacing and Game Details horizontal inset to shared NEXUS spacing tokens.
- [x] Migrate the primary Settings screen inset spacing and in-game menu section spacing to shared NEXUS tokens.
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

### Phase 6 — NEXUS Intelligence (deferred; final roadmap phase)
AI integration is intentionally postponed. Do not continue AI implementation, Firebase AI Logic setup, App Check token work, or AI UI/service development until Phases 0–5 are complete and the core emulator release is stable. Existing Firebase groundwork may remain dormant; it must not change or block emulator functionality.
- [ ] Reassess the AI architecture and provider choice after core release readiness.
- [ ] Complete and validate the optional cloud AI foundation and secure provider configuration.
- [ ] Build the NEXUS AI assistant with clear offline/unavailable states.
- [ ] Add optional game-context intelligence without uploading BIOS, game images, memory cards, or save states.
- [ ] Add performance analysis using user-approved, non-sensitive diagnostics.
- [ ] Add controlled actions that always require explicit user confirmation.
- [ ] Complete privacy, security, cost, quality, and regression testing; verify the emulator remains fully usable offline and unaffected when AI is disabled.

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


### Liquid Glass implementation notes
- Shared AERO styling applies translucent panel fills, layered specular highlights, cool accent edge tint, fine inner/outer glass outlines, and restrained elevation through the existing styled-surface system.
- Shared headers use the GLASS variant; the NEXUS accent palette shifts to violet and cyan.
- Buttons use a layered glass gradient and reflective outline with a pressed-state adjustment.
- This is a lightweight Compose glass treatment, not a guaranteed real-time backdrop blur. Avoid expensive blur on emulator/gameplay surfaces until device performance is measured.
