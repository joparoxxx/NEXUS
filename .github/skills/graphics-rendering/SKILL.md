---
name: graphics-rendering
description: Diagnose and improve NEXUS Vulkan/OpenGL rendering, graphics settings, shader paths, surfaces, GPU compatibility and renderer fallback.
---

# Graphics and Renderer Engineering

## Use when
Changing Vulkan/OpenGL initialization, swapchains, Android surfaces, shaders, frame presentation, renderer selection, graphics options, GS hacks, GPU driver issues or visual artifacts.

## Record the test environment
Capture device model and SoC, GPU/driver version, Android version, ABI, renderer/backend, game title/region, reproducible scene, resolution scale, aspect ratio, relevant hacks and logs. Determine whether the fault is UI, core renderer, driver, shader compilation, synchronization, thermal throttling or GPU saturation.

## Renderer correctness
- Query capabilities; do not assume extensions, formats or features.
- Validate Vulkan instance/device/queue selection, required extensions/features, surface formats, present modes and swapchain recreation.
- Handle Android surface loss/recreation and lifecycle transitions safely.
- Destroy GPU resources in valid dependency order; handle device loss.
- Keep OpenGL context ownership and thread affinity explicit.
- Make fallback deterministic and observable. Never report Vulkan active if OpenGL fallback was selected.
- Preserve color, depth, blending, texture formats, synchronization and presentation semantics.
- Do not apply a device-specific workaround globally without evidence.

## Performance
Measure CPU and GPU frame time separately when possible. Avoid unnecessary synchronization, readbacks, pipeline rebuilds and shader recompilation. Cache only resources with correct invalidation/ownership. Do not trade accuracy for FPS without an explicit setting and description. Average FPS alone is insufficient; assess frame pacing.

## Settings
Explain compatibility risks of advanced hacks. Scope experimental options and use safe defaults. Validate imported settings and handle unknown keys safely. Prefer capability detection over brittle device-name matching.

## Verification
Reproduce on target and fallback renderers where possible. Test surface recreation, pause/resume, resolution changes, shader/cache cold start and sustained gameplay. Record hardware, driver and settings. One device test does not prove a universal GPU-family fix.
