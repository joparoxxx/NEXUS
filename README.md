# NEXUS — Android PS2 Emulator

[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-blue.svg)](LICENSE)
[![Platform: Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://www.android.com/)
[![Architecture: ARM64](https://img.shields.io/badge/Architecture-ARM64-2867D8)](#requirements)

**NEXUS** is a free, open-source PlayStation 2 emulator for Android, built on an Android-adapted PCSX2-derived core. It combines a modern game library, configurable controls, per-game settings, save management, graphics options, and an in-game control center.

NEXUS is an independent community fork. It is not an official EmuCoreX or PCSX2 release and is not affiliated with their maintainers.

## Product principles

- **Emulation first:** accuracy, compatibility, stable frame pacing, and predictable behavior take priority over cosmetic features.
- **Premium experience, open access:** the complete emulator remains free and open source. No paid tier is required for core emulation.
- **Device-aware defaults:** performance options should be based on hardware capabilities and measured behavior, not universal “maximum” presets.
- **Respect player data:** preserve game-folder permissions, BIOS references, memory cards, save states, and settings.
- **Offline capable:** local game launching and core emulator features must not depend on an account or network connection.
- **Transparent engineering:** document limitations, keep upstream notices, and validate changes before release.

## Current product identity

| Item | Value |
| --- | --- |
| App name | NEXUS |
| Android application ID | `com.joparoxxx.nexus` |
| Version | `1.0.0` |
| Version code | `270` |
| Minimum Android | Android 10 (API 29) |
| Target Android | API 37 |
| Supported ABI | ARM64 / `arm64-v8a` |
| Native page-size variants | 4 KiB and 16 KiB |
| Distribution | Free and open source |

The Kotlin source namespace remains `com.sbro.emucorex` for now to avoid a broad package refactor. The installable Android application ID is already NEXUS. A package rename is an app identity change; installing NEXUS does not automatically migrate private data from an existing EmuCoreX installation.

## Highlights

- PCSX2-derived PlayStation 2 emulation core adapted for Android
- Game library with cover art, metadata, search, sorting, and recent games
- BIOS and game-folder setup using Android's document picker
- In-game overlay for graphics, speed, cheats, FPS, and quick actions
- Save-state manager and automatic save options
- Per-game settings and controller mapping
- RetroAchievements integration
- Vulkan/OpenGL renderer options and device-aware graphics settings
- Touch controls and physical gamepad support
- Optional online integrations; local emulation remains the core experience

Feature availability can vary by device, game, Android version, and optional build dependencies. No performance or compatibility guarantee is implied.

## Requirements

- Android 10 (API 29) or newer
- ARM64 Android device
- Your own legally obtained PS2 BIOS
- Your own legally obtained game dumps

Performance depends heavily on the device CPU/GPU, thermals, renderer, game, and graphics settings. A higher resolution or speedhack setting is not automatically faster or more accurate.

## Building

### Toolchain

- Android Studio / Android SDK
- JDK 21 for the Gradle daemon (the Android app targets Java 17 bytecode)
- Android NDK `29.0.14206865`
- CMake `3.22.1`
- Rust toolchain with `aarch64-linux-android` target
- Gradle wrapper included in this repository

### Debug APK

Linux/macOS:
```bash
./gradlew :app:assembleDebug
```

Windows:
```powershell
.\gradlew :app:assembleDebug
```

### Release APK

Configure release signing values locally (never commit signing keys or passwords), then run:

```bash
./gradlew :app:assembleRelease
```

The app build includes separate 4 KiB and 16 KiB native core packaging. Keep both variants intact unless a replacement has been validated on devices with the corresponding memory page size.

## Repository layout

- `app/` — Android application, Compose UI, persistence, JNI bridge, and native integration
- `native-ui/` — shared native UI module
- `docs/` — product plan, audit, design system, and contribution guidance
- `app/src/main/cpp/pcsx2/` — PCSX2-derived native source and third-party components

## Legal and attribution

NEXUS does not distribute BIOS files, copyrighted game images, or proprietary SDK credentials. Users must provide their own legally obtained BIOS and game dumps.

This project contains and derives from GPL-licensed PCSX2 code and is distributed under GPL-3.0-or-later, alongside applicable third-party licenses. Preserve all copyright notices and license files when redistributing.

- PCSX2: https://github.com/PCSX2/pcsx2
- Original EmuCoreX project: https://github.com/sashkinbro/EmuCoreX

See [LICENSE](LICENSE), [LICENSE.SGSR](LICENSE.SGSR), and third-party notices in the source tree.

## Contributing

Read [Branching and Contributing](docs/BRANCHING_AND_CONTRIBUTING.md) before opening a pull request. The execution sequence and acceptance gates are tracked in [NEXUS Roadmap](docs/ROADMAP.md) and the [NEXUS Master Plan](docs/NEXUS_MASTER_PLAN.md). The visual system is documented in [Brand Guidelines](docs/BRAND_GUIDELINES.md).

Do not submit BIOS files, game dumps, signing credentials, proprietary SDK binaries, or personal data.
