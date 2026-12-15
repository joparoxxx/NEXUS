---
name: emulator-core
description: Work on NEXUS emulator lifecycle, PCSX2-derived core integration, game boot, compatibility and emulation correctness.
---

# Emulator Core Engineering

## Use when
Changing emulator startup/shutdown, game boot, BIOS handling, core configuration, per-game settings, runtime state or Kotlin-to-core orchestration.

## Principles
- Treat the existing PCSX2-derived core and Android adaptation as critical upstream technology. Read local integration docs, patches, notices and build scripts first.
- Separate frontend behavior from emulation-core behavior. Do not implement emulator semantics in UI code.
- Preserve upstream patch intent. Keep local patches minimal, documented and reproducible.
- Do not substitute mock output or placeholder behavior for actual emulation.
- Do not assume desktop PCSX2 behavior maps directly to Android.

## Investigation
1. Trace the user action from UI through ViewModel/repository/service, JNI, native bridge and core entry point.
2. Record lifecycle states: idle, validating, initializing, booting, running, paused, stopping, stopped and failed.
3. Identify ownership of emulator instance, render surface, audio output, input devices, threads and native resources.
4. Determine whether the issue is deterministic, game-specific, renderer-specific, device-specific or lifecycle-related.
5. Inspect logs around the first failure, not only the final crash.
6. Assess upstream fixes for Android adaptation and license compatibility before porting.

## Correctness
- Validate required BIOS and game inputs before boot; explain missing/inaccessible files without crashing.
- Preserve Storage Access Framework permissions and persisted URI access.
- Handle repeated launch/exit, pause/resume, surface recreation, backgrounding, audio focus and process death.
- Ensure one clear owner controls each emulator runtime instance.
- Prevent stale callbacks from an earlier session mutating a new session.
- Keep game-specific settings correctly scoped.
- Do not silently ignore unsupported settings; expose a diagnostic or fallback.
- Never store saves/configuration in temporary paths unless explicitly designed.

## Compatibility
Reproduce with game title/region, device SoC/GPU, Android version, ABI, renderer and settings. Separate compatibility bugs from performance limits, bad dumps, BIOS issues, renderer defects and driver faults. Do not publish compatibility claims without repeatable evidence.

## Verification
Test cold boot, warm boot, exit/relaunch, pause/resume, background/resume, save/load, renderer change, controller connect/disconnect and error recovery. Add regression tests at the highest practical layer.
