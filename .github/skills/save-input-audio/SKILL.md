---
name: save-input-audio
description: Maintain NEXUS save states, memory cards, save integrity, controller mapping, touch controls, hot-plugging, audio output and latency.
---

# Save, Input and Audio Engineering

## Save data safety
- Identify authoritative location and format of every save type.
- Distinguish emulator save states, guest memory cards and app preferences.
- Preserve paths and formats unless a migration is explicitly designed.
- Use atomic writes or temp-file-plus-rename where appropriate.
- Never overwrite a known-good save after partial failure.
- Validate imports, sizes, checksums where available, file ownership and permissions.
- Handle low storage, interrupted writes, process death and corruption with recovery guidance.
- Never silently delete, relocate or upload user saves.
- Add migration and backup/restore tests for format changes.

## Controller/input
Trace Android device discovery through mapping and JNI/core delivery. Handle connect/disconnect/reconnect, orientation, multiple controllers and resume. Keep physical mappings distinct from touch layouts and per-game profiles where supported. Validate axis ranges, dead zones, triggers, button identity and controller order. Avoid blocking dispatch and unnecessary per-event allocations. Provide visible reversible mapping and reset behavior. Test touch and physical devices independently.

## Audio
Trace core callbacks/buffers to Android output. Measure underruns, callback timing, buffering latency, sample-rate conversion and synchronization. Avoid blocking, I/O or unpredictable allocation in real-time callbacks. Handle audio focus, route changes, Bluetooth latency, pause/resume and teardown. Coordinate audio lifecycle with emulator lifecycle. Do not conceal underruns by silently changing playback speed or timing.

## Verification
Test save/load cycles, autosave, interrupted writes, import/export, low-storage errors, controller hot-plugging, multiple controllers, touch mapping, audio focus changes, Bluetooth route changes and long sessions. Never use a user's only save as a destructive test fixture.
