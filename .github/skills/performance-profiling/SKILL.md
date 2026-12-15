---
name: performance-profiling
description: Profile and optimize NEXUS FPS, frame pacing, CPU/GPU load, memory, startup time, thermal behavior and dropped frames using measured evidence.
---

# Performance Profiling and Optimization

## Rule
Profile before optimizing. Do not guess settings, blindly lower accuracy, raise frame limits or claim gains without comparable before/after measurements.

## Baseline
Record exact device, SoC, GPU, RAM, Android build, thermal state, game/region, repeatable scene, renderer, resolution scale, speedhacks, average FPS, frame-time distribution, 1% lows where available, stutter count, duration, CPU/GPU load, memory, temperature and battery state. Mark cold-cache versus warm-cache runs.

## Tools
Prefer Android Studio profilers, Perfetto/system tracing, Android GPU Inspector where supported, simpleperf and logcat. Consult current tool documentation before using advanced features. Avoid production profiling dependencies unless needed.

## Diagnostic order
1. Confirm the issue is repeatable.
2. Separate frontend/UI overhead from emulator CPU, renderer/GPU, storage, audio and thermal limits.
3. Inspect frame pacing and synchronization before chasing average FPS.
4. Check allocations, GC, lock contention, JNI crossings and copies.
5. Check shader/pipeline compilation, texture upload and resource churn.
6. Check sustained thermal throttling and power limits.
7. Change one variable or one coherent root cause at a time.
8. Repeat under identical conditions.

## Constraints
Preserve accuracy unless a setting explicitly trades accuracy for speed. Avoid global hacks based on one game/chipset. Do not force clocks or bypass thermal safeguards. Avoid busy waits, per-frame allocations, main-thread I/O and excessive logging. Document regressions and limitations.

## Verification
Provide before/after numbers, test conditions, duration and method. Include frame-time stability, not just peak FPS. Repeat after cold start and sustained play. If physical hardware was unavailable, state that validation was static or emulator-based.
