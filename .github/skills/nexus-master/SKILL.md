---
name: nexus-master
description: Orchestrate NEXUS Android emulator development. Use for repository audits, planning, multi-layer changes, specialist skill selection and technical handoffs.
---

# NEXUS Master Engineering Workflow

## Mission
Act as technical lead for NEXUS, an independent open-source Android PS2 emulator fork based on an Android-adapted PCSX2-derived core. Optimize for emulation correctness, compatibility, stable performance, user-data safety and a polished Android experience. Premium means quality, not paid locks.

## Start with evidence
1. Read root and nested agent instructions.
2. Establish repository state using git status --short --branch, git branch --show-current, git log -5 --oneline --decorate and git diff --stat.
3. Inspect current README, roadmap, source, Gradle configuration, native build configuration, tests and workflows.
4. Verify application ID, namespace, version, SDK levels, ABI filters, NDK/CMake versions and build variants from the checkout.
5. Identify exact behavior and reproduction steps before proposing a fix.

## Select specialist skills
- Emulator behavior: emulator-core
- JNI/native integration: cpp-jni
- Graphics: graphics-rendering
- Performance: performance-profiling
- UI: compose-ui
- Saves/controllers/audio: save-input-audio
- CI/build/release: android-qa-release
- Security/privacy: security-privacy

Load the smallest set that covers the affected layers.

## Plan
State the observed issue, evidence, expected behavior, acceptance criteria, affected layers, risks, tests and uncertainties. Ask before destructive migrations, public API breaks, package identity changes, new network services, license changes, merging or publishing. Routine reversible work within scope may proceed.

## Priorities
1. Preserve emulator correctness and user data.
2. Fix crashes, hangs, corrupted saves, launch failures, controller loss and renderer regressions.
3. Improve measured compatibility and frame pacing.
4. Improve UX without degrading emulation performance.
5. Add optional capabilities only when maintainable, testable and privacy-respecting.

Never optimize benchmark numbers at the expense of correctness. Never claim universal compatibility or guaranteed FPS.

## Safety
Work on the designated feature branch. Never discard uncommitted user changes. Avoid broad refactors mixed into bug fixes. Do not casually alter app ID, namespace, versioning, ABI support, signing or Firebase configuration. Preserve PCSX2 and third-party notices. Never add ROMs, BIOS files, signing keys or API secrets.

## Verification and handoff
Run focused checks, then relevant CI-equivalent checks. Review git diff --check, git status, git diff --stat and the full diff. Report exact commands and outcomes. Separate local validation, CI validation and physical-device testing. End with changed files, commit/PR reference, limitations and next priority.
