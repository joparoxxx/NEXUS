# NEXUS Brand Guidelines

## Brand position

NEXUS is a premium-quality, free and open-source Android PS2 emulator. “Premium” means deliberate design, reliable behavior, clear communication, and a polished player experience. It does not imply that emulation or essential player features require payment.

## Visual direction

- **Character:** precise, technical, confident, calm.
- **Primary surfaces:** obsidian/navy rather than pure black.
- **Primary action:** cobalt blue.
- **Secondary accent:** restrained cyan/teal for focus, live state, and supporting emphasis.
- **Success:** accessible green; reserve red for destructive/error states.
- **Avoid:** excessive glow, constant gradients, ornamental borders, and unrelated accent colors.

## Core color tokens

| Token | Hex | Usage |
| --- | --- | --- |
| Obsidian background | `#080D16` | Main dark canvas |
| Dark surface | `#101A28` | Cards and sheets |
| Dark surface variant | `#1A293C` | Nested surfaces |
| Primary cobalt | `#2867D8` | Primary actions |
| Deep cobalt | `#1B4FAD` | Light-theme primary |
| Cyan/teal | `#0D718D` | Secondary actions |
| Success green | `#167A5C` | Positive status |
| Light canvas | `#F4F7FC` | Light theme |
| Main text | `#EAF1FC` | Dark-theme primary text |

The primary action colors were selected to maintain readable white foreground text at WCAG AA contrast for normal text. Recheck contrast whenever tokens or component foreground colors change.

## Typography and hierarchy

- Use the existing Material 3 typography system and current font-scale preference.
- Screen title: one clear, prominent heading.
- Section title: concise and visually subordinate to the screen title.
- Supporting copy: short, readable, and lower emphasis.
- Numeric performance values should use tabular figures where available.
- Do not use all-caps for long labels or paragraphs.

## Shape, spacing, and motion

- Keep the existing shared Compose shape system; do not introduce screen-specific corner radii without a reason.
- Use consistent 4 dp spacing increments.
- Use motion to communicate state changes, selection, and navigation—not as decoration.
- Respect Android animator duration scale and reduced-motion expectations.
- Keep touch targets at least 48 dp and preserve D-pad/gamepad focus indicators.

## Product behavior

- Essential emulation stays free and offline-capable.
- Do not label unsupported capabilities as available.
- Never apply a performance preset without explaining the trade-off.
- Preserve BIOS references, game-folder grants, memory cards, save states, and per-game settings.
- Network/account features must remain optional and disclose what they share.

## Icon

The launcher mark is an interlocking X: two precise diagonal ribbons with cobalt/cyan contrast and a restrained central highlight. Keep the mark centered within the adaptive icon safe area. Do not add small text to the launcher mark.

## Implementation rules

- Use tokens from `ui/theme/Color.kt`; avoid hard-coded screen-level colors for common UI.
- Prefer shared components in `ui/theme/style` and Material 3 components.
- Keep light and dark themes legible.
- Test phone, tablet, Android TV, touch, and physical-controller navigation.
- Treat this document as a living specification; update it alongside visual-system changes.
