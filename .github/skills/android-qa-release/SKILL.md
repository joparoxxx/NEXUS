---
name: android-qa-release
description: Validate NEXUS Gradle builds, Kotlin/native tests, GitHub Actions, APK contents, ABI/page-size compatibility and release readiness.
---

# Android QA, CI and Release Engineering

## Establish build facts
Inspect Gradle wrapper, settings, version catalog, plugin versions, JDK, SDK, NDK, CMake, flavors, build types, ABI filters, native packaging and signing. Discover actual task names with ./gradlew tasks; do not assume commands or tool versions.

## Progressive validation
1. Diff/format/static checks supported by the repository.
2. Focused unit tests.
3. Relevant native/CMake build and tests.
4. Compose/UI/instrumentation tests where applicable.
5. Full CI-equivalent matrix.
6. APK/AAB inspection and install/upgrade smoke tests when available.

Typical commands only when supported:
./gradlew tasks
./gradlew test
./gradlew lint
./gradlew assembleDebug

## CI failure workflow
Identify workflow, run ID, commit SHA, branch, job and failed step. Read actual logs and locate the first causal error. Classify source, test, dependency, infrastructure, signing, native build or packaging failure. Reproduce the narrowest failure locally. Fix root cause, add regression coverage, run focused checks, then rerun affected CI. Never disable tests or weaken assertions to get a green badge. Distinguish external failures from code defects.

## APK verification
Inspect actual output for application ID, versionName/versionCode, supported ABIs, required native libraries, native alignment and 4 KiB/16 KiB page-size checks where supported, manifest permissions, exported components, intent filters, SDK levels, signing certificate and build variant. Check for unexpected assets, secrets, BIOS/game content and debug endpoints.

## Release discipline
Do not change package ID, namespace or version without a planned migration/release decision. Version code must increase monotonically for published upgrades. Keep release notes and metadata consistent. Test clean install and upgrade behavior. Do not publish, tag, sign with production credentials or merge without explicit approval.

## Reporting
Report exact command/workflow, commit/branch, pass/fail and relevant output. Never claim physical-device testing unless installed and exercised on a physical device.
