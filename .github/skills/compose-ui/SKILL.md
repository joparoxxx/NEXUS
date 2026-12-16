---
name: compose-ui
description: Build and review NEXUS Jetpack Compose screens, navigation, state, responsive layouts, accessibility, animations and UI performance.
---

# Jetpack Compose UI Engineering

## Inspect first
Review existing theme/design tokens, navigation, state ownership, ViewModels, persistence, previews, UI tests, supported orientations and system insets.

## State and architecture
- Keep composables focused on rendering and user events.
- Hoist state to the lowest common owner that needs it.
- Use lifecycle-aware collection for Flow-based UI state.
- Model loading, empty, success and error states explicitly.
- Separate one-off events from durable screen state.
- Do not put emulator/native work, disk I/O or long tasks directly in composition.
- Use stable keys in lazy lists and avoid unnecessary object recreation.
- Validate navigation arguments and deep links.

## Visual quality
Use the existing NEXUS theme and components; do not create a competing design system. Prioritize readability, hierarchy, consistent spacing, responsive layouts and clear touch feedback. Respect edge-to-edge insets, cutouts, portrait/landscape, small screens, large text and accessibility. Keep motion purposeful, interruptible and lightweight. Provide loading, empty, disabled and error states. Never present unsupported core functionality as a working setting.

## Accessibility
Add meaningful semantics/content descriptions. Use adequate touch targets, contrast, focus order, keyboard/controller navigation and font scaling. Do not communicate meaning by color alone. Verify TalkBack semantics for critical flows.

## Performance
Use Compose tooling/recomposition tracing when UI jank is suspected. Avoid expensive work in composition and unstable parameters that trigger unnecessary recomposition. Use existing image-loading conventions. Keep overlays isolated so UI changes do not destabilize native rendering surfaces.

## Verification
Run relevant unit/UI tests and previews. Test navigation, state restoration, errors, landscape, insets, font scaling and accessibility. Verify animation cancellation/lifecycle behavior and confirm controls trigger real supported behavior.
