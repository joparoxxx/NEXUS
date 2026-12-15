---
name: cpp-jni
description: Implement and debug NEXUS Kotlin-to-C++ JNI integration, native lifecycle, CMake/NDK builds, threading, memory ownership and ABI boundaries.
---

# C++ and JNI Engineering

## Before editing
Trace Kotlin declarations to JNI registration/symbols and native implementations. Confirm signatures, static/instance semantics, argument order, nullability and return types. Inspect CMake targets, source inclusion, compile definitions, dependencies, ABI filters and packaging. Read upstream notices before modifying imported code.

## JNI safety
- Match Kotlin and JNI signatures exactly; follow existing registration conventions.
- Manage local/global references deliberately. Never retain a local reference across calls or threads.
- Never cache JNIEnv across threads. Attach/detach native threads according to JVM lifecycle.
- Check pending Java exceptions at boundaries.
- Validate array lengths, direct-buffer capacity, string encoding, handles and nullable inputs.
- Avoid holding native locks while invoking Kotlin callbacks unless reentrancy is guaranteed safe.
- Ensure callbacks cannot outlive the owning Activity, ViewModel, surface or emulator session.
- Define ownership for every pointer/handle; prevent double-free, use-after-free, leaks and stale-handle reuse.
- Never allow C++ exceptions to cross JNI. Translate failures into the established error mechanism.

## Threading and lifecycle
Document which thread owns emulator operations, rendering, audio and callbacks. Avoid blocking the main thread. Use explicit shutdown/join semantics. Make shutdown idempotent and safe during partial initialization. Prevent surface destruction racing rendering or teardown. Avoid detached threads for session-owned work.

## Native build discipline
Use repository-pinned NDK/CMake versions unless a tested upgrade is planned. Build configured ABIs and variants relevant to the change. Check symbol visibility, STL/runtime compatibility, linker flags and packaged native libraries. Preserve native dependency notices and 4 KiB/16 KiB page-size checks where supported.

## Verification
Run relevant native Gradle/CMake tasks and inspect outputs. Add boundary/lifecycle tests where feasible. For native crashes, collect tombstones/logcat/backtraces and symbolicate with the exact matching unstripped library. A Kotlin compile alone does not validate native integration.
