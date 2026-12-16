# NEXUS Android Device Lifecycle Validation

**Purpose:** Execute the existing opt-in instrumentation tests that need real PS2 assets. These checks are separate from Android emulator CI and must be run on a physical ARM64 Android device.

## Safety and fixture requirements

- Use only BIOS, game images, and save states that you are legally entitled to use.
- Never commit, upload to CI, or attach BIOS/game/save-state files to GitHub.
- Use a dedicated test copy of any save state. `MenuResumeDeviceTest` checks that its supplied state file is unchanged, but keep a backup regardless.
- The app must be able to read the supplied paths. Stage fixtures in app-accessible storage, or use the app's existing SAF permissions where the test explicitly expects a game URI.
- Run Debug instrumentation. The timeout JNI self-test is Debug-only.

## 1. Prepare the device

Connect an ARM64 Android device with USB debugging enabled, accept the debugging prompt, then verify:

```bash
adb devices
adb shell getprop ro.product.cpu.abi
adb shell getprop ro.build.version.sdk
```

Build and install the Debug APK and instrumentation APK:

```bash
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

If the APK output name differs, use the APK produced by the Gradle task. Install the matching `app-debug-androidTest.apk` as well:

```bash
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
```

Confirm the instrumentation component registered on the device:

```bash
adb shell pm list instrumentation | grep com.joparoxxx.nexus
```

## 2. Stage test fixtures privately

Example paths (replace with paths to your own files):

- Game image: `/sdcard/Android/data/com.joparoxxx.nexus/files/nexus-test/game.iso`
- BIOS directory: `/sdcard/Android/data/com.joparoxxx.nexus/files/nexus-test/bios/`
- Existing save-state copy: `/sdcard/Android/data/com.joparoxxx.nexus/files/nexus-test/slot1.p2s`

Create the folder and push only your own test fixtures:

```bash
adb shell mkdir -p /sdcard/Android/data/com.joparoxxx.nexus/files/nexus-test/bios
adb push /path/to/your/game.iso /sdcard/Android/data/com.joparoxxx.nexus/files/nexus-test/game.iso
adb push /path/to/your/bios/ /sdcard/Android/data/com.joparoxxx.nexus/files/nexus-test/bios/
adb push /path/to/your/save-state-copy.p2s /sdcard/Android/data/com.joparoxxx.nexus/files/nexus-test/slot1.p2s
```

Check that the app can read each file. Do not assume a path is accessible just because `adb push` succeeded.

## 3. Renderer lifecycle: repeated launch, pause/resume, shutdown

Run once per renderer. The test repeats launch/shutdown twice, performs five pause/resume cycles per launch, checks fresh rendered frames, and asserts the native VM is released after shutdown.

```bash
./gradlew :app:connectedDebugAndroidTest --no-daemon \
  -Pandroid.testInstrumentationRunnerArguments.class=com.sbro.emucorex.core.RendererLifecycleDeviceTest \
  -Pandroid.testInstrumentationRunnerArguments.gamePath=/sdcard/Android/data/com.joparoxxx.nexus/files/nexus-test/game.iso \
  -Pandroid.testInstrumentationRunnerArguments.biosPath=/sdcard/Android/data/com.joparoxxx.nexus/files/nexus-test/bios \
  -Pandroid.testInstrumentationRunnerArguments.renderer=12
```

Use the renderer constants from `RendererDefaults` in the checked-out source; do not assume the example numeric value if those constants differ. Run the same test separately for OpenGL and Vulkan when the device supports both. Record device model, Android version, GPU/driver, renderer, test result, and logcat.

## 4. Surface recovery and pause-intent preservation

This test launches a game through the app's existing launch action and expects an existing game URI/SAF grant. It hides and restores the SurfaceView, checks rendering recovers, then verifies a user-paused VM stays paused through surface recreation.

Run with the exact URI/path form already granted to NEXUS:

```bash
./gradlew :app:connectedDebugAndroidTest --no-daemon \
  -Pandroid.testInstrumentationRunnerArguments.class=com.sbro.emucorex.core.SurfaceRecoveryDeviceTest \
  -Pandroid.testInstrumentationRunnerArguments.gameUri='content://YOUR_GRANTED_GAME_URI'
```

Do not substitute an arbitrary URI. Grant access through NEXUS's normal game-folder/file picker first.

## 5. Menu resume and save-state integrity

This test requires a game and an existing slot-1 save state. It loads the supplied state, exercises repeated menu pause/resume cycles, checks that the same surface is not needlessly recreated, verifies PixelCopy sees rendered output, and hashes the save-state file before/after to ensure it was not modified.

```bash
./gradlew :app:connectedDebugAndroidTest --no-daemon \
  -Pandroid.testInstrumentationRunnerArguments.class=com.sbro.emucorex.core.MenuResumeDeviceTest \
  -Pandroid.testInstrumentationRunnerArguments.gamePath=/sdcard/Android/data/com.joparoxxx.nexus/files/nexus-test/game.iso \
  -Pandroid.testInstrumentationRunnerArguments.stateFile=/sdcard/Android/data/com.joparoxxx.nexus/files/nexus-test/slot1.p2s
```

The test does not create a save state. Supply an existing disposable copy and verify the file hash remains unchanged.

## 6. Collect evidence

For each test, preserve the Gradle test result and relevant device logs:

```bash
adb logcat -c
# Run one test command.
adb logcat -d -v threadtime > nexus-device-lifecycle-logcat.txt
```

Record:
- Device model, SoC/GPU, Android API, and page size if known.
- Renderer and driver version.
- Exact test class and command.
- PASS / FAIL / SKIPPED (a skipped test is not a pass).
- First fatal exception, native crash, ANR, or failed assertion if any.
- Whether the app returned to the library and whether the VM/native worker was released.

## Acceptance criteria

- Both OpenGL and Vulkan pass on a supported device, or unsupported renderer paths are explicitly recorded as unavailable.
- Repeated launch/exit does not leave a VM worker or stale active state.
- Pause/resume produces fresh frames without stale cached metrics.
- Surface detach/reattach restores rendering and does not override an intentional user pause.
- Existing save-state file hash is identical before and after the menu-resume test.
- No native crash, ANR, stuck audio session, or lost controller state during the tested sequence.

A successful emulator CI build is not a substitute for these physical-device results. Until evidence is captured, keep gameplay lifecycle, compatibility, and performance claims marked **NOT VERIFIED**.
