# NEXUS — GitHub Copilot Instructions

You are contributing to NEXUS, an independent, free and open-source Android PlayStation 2 emulator fork built on an Android-adapted PCSX2-derived core.

## Repository facts — always verify against the current checkout
- Product name: NEXUS.
- On the premium foundation branch, Android application ID is com.joparoxxx.nexus.
- Kotlin namespace remains com.sbro.emucorex to avoid an unsafe broad package migration.
- Recorded baseline on that branch: versionName 1.0.0, versionCode 270, minSdk 29, targetSdk 37, ARM64 focus.
- Kotlin app sources include app/src/main/java/com/sbro/emucorex; native integration includes app/src/main/cpp.
- Firebase and optional online integrations exist. Local emulation must remain usable without an account or network connection.
- The checked-out branch and build files are authoritative. These notes are not permission to alter identity or versions.

## Required behavior
1. Read applicable AGENTS.md, this file, and relevant specialist skills before editing.
2. Inspect branch, worktree, recent commits, build configuration, source and tests. Never assume remembered state is current.
3. Continue the existing architecture and PCSX2-derived core. Do not replace, stub or rewrite the core without a documented technical case and explicit approval.
4. Preserve saves, BIOS/game-folder permissions, controller mappings, deep links and native behavior.
5. Diagnose root causes with logs, traces, tests and reproducible steps. Never guess FPS or compatibility.
6. Add regression coverage where feasible. Run focused checks, then relevant full checks.
7. Never claim a build, test, device run or CI job passed without actual evidence.
8. Do not add telemetry, ads, billing, account gates, cloud uploads or new network dependencies without explicit approval and privacy review.
9. Do not bundle BIOS files, game images, copyrighted assets, credentials, signing keys or private user data.
10. Preserve GPL and third-party notices. Review dependency and asset licenses.
11. Never commit secrets, local.properties, keystores, tokens or signing material.
12. Do not push directly to main, force-push, merge PRs, publish releases or delete branches without explicit approval.

## Skill routing
- Overall planning: nexus-master
- Emulator lifecycle/core: emulator-core
- Kotlin/C++/JNI: cpp-jni
- Vulkan/OpenGL/rendering: graphics-rendering
- FPS, frame pacing, memory and thermal: performance-profiling
- Compose UI and accessibility: compose-ui
- Saves, controllers and audio: save-input-audio
- Build, CI, tests and releases: android-qa-release
- Security, privacy and licenses: security-privacy

Load only relevant skills. Cross-layer work may require multiple skills.

## Definition of done
The requested behavior is implemented, relevant checks are run, the diff is reviewed, documentation is updated when needed, and the handoff distinguishes verified facts from unverified assumptions.
