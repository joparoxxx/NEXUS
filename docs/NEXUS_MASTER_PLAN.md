# NEXUS — Android PS2 Emulator

**Status:** Foundation / audit phase  
**Distribution:** Free and open source  
**Platform:** Android  
**Upstream:** [sashkinbro/EmuCoreX](https://github.com/sashkinbro/EmuCoreX)  
**Baseline:** EmuCoreX v0.6.5, commit `d46e02cdde2868b3ffc2b121b6067268cc6c4514`

## Product vision

NEXUS is an independently maintained Android PlayStation 2 emulation platform built on the EmuCoreX codebase and its PCSX2-derived native core. “Premium” describes product quality and completeness; core emulator functionality remains free and open source.

## Product principles

1. Preserve emulation correctness and existing working functionality.
2. Prefer measurable improvements over speculative optimizations.
3. Keep the application usable offline; network integrations are optional.
4. Protect game libraries, BIOS references, memory cards, save states and user settings.
5. Keep native-core changes small, documented and regression-tested.
6. Do not distribute BIOS files, copyrighted game images, or proprietary SDK binaries.
7. Preserve all upstream notices and comply with each inherited component's license.

## Architecture direction

- **Android app:** Kotlin, Jetpack Compose, Android lifecycle and storage APIs.
- **Native boundary:** Existing JNI bridge and C++ Android integration.
- **Emulation:** Retain the PCSX2-derived engine; do not replace it during the foundation phase.
- **Build:** Existing Gradle, Android Gradle Plugin, NDK and CMake configuration until validated changes are justified.
- **Persistence:** Audit existing DataStore, Room/database schemas, save-state paths and memory-card handling before migration.
- **Integrations:** Inventory Firebase, Play services, Discord, multiplayer and achievement integrations. Remove or replace only after their purpose, data flows and licensing are understood.

## Roadmap

### Phase 0 — Foundation
- Verify upstream baseline and complete source inventory.
- Document module boundaries, build requirements and third-party licenses.
- Establish baseline build/test commands and known limitations.
- Create architecture, feature and risk registers.

### Phase 1 — Product identity and design system
- Define NEXUS visual identity and Compose design tokens.
- Build reusable navigation, typography, color, spacing and component foundations.
- Redesign screens incrementally without changing emulator behavior.

### Phase 2 — Application and native reliability
- Audit JNI lifecycle, process boundaries, crash handling and resource ownership.
- Add tests around launch, shutdown, pause/resume and error reporting.
- Preserve data compatibility and document any unavoidable migration.

### Phase 3 — Graphics and diagnostics
- Inventory existing renderers and GS settings.
- Add validated configuration profiles and explanatory controls.
- Improve diagnostics, frame pacing visibility and performance measurement.
- Do not claim unsupported frame generation, upscaling or performance gains.

### Phase 4 — Gaming experience
- Improve library management, controller mapping, save management and per-game profiles.
- Verify each feature end-to-end and test data preservation.

### Phase 5 — Release readiness
- Run build, native, instrumentation and regression tests.
- Verify license notices, source distribution and release provenance.
- Publish reproducible build instructions and a public changelog.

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

## Initial constraints

The initial fork commit is the exact v0.6.5 baseline. The existing application identity, native library names, 4 KiB/16 KiB page-size build variants, dependency graph and release signing flow must be treated as compatibility-sensitive. Package renaming and broad refactoring are explicitly deferred until the audit is complete.
