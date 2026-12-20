# NEXUS Phase 1 — Complete UI/UX Overhaul

## Product direction

NEXUS is presented as a landscape-first gaming console interface. The redesign is a complete presentation-layer overhaul, not a theme-only conversion. The visual language is Liquid Glass with a restrained gamer/console identity.

## Locked constraints

- Main app remains landscape-only.
- Provide coherent Dark and Light appearances.
- Preserve emulator core, native bridge, game launching, save states, memory cards, pause/resume, input handling, and existing integrations.
- Preserve existing user data and settings unless a deliberate migration is added and tested.
- Keep AI integration deferred to Phase 6.
- Work only on `feature/nexus-premium-foundation`; do not merge to `main`.
- GitHub Actions must remain manual-only. Do not trigger workflows automatically or as part of UI commits.

## Redesign scope

1. **Design system:** color roles, typography, spacing, radii, glass surfaces, borders, elevation, icon sizing, motion and interaction states.
2. **Application shell:** navigation model, persistent navigation, screen transitions, focus/gamepad behavior, and responsive landscape layout.
3. **Home and library:** hierarchy, game discovery, search/filter/sort, library cards, empty/loading/error states, and quick actions.
4. **Game detail:** artwork, metadata, launch/resume actions, per-game entry points, and clear secondary actions.
5. **Player and in-game overlay:** non-obstructive capsule, readable at a glance, independently configurable metrics including FPS, battery percentage, and device temperature.
6. **Settings:** reorganized categories, consistent controls, theme selection, and clear descriptions.
7. **System surfaces:** dialogs, sheets, menus, toasts, onboarding and permission/error states.
8. **Polish:** animation timing, transitions, haptics where appropriate, accessibility, contrast, touch targets and gamepad navigation.

## Implementation sequence

- **P1.0 — Foundation:** reusable visual tokens and presentation-only components. No emulator behavior changes.
- **P1.1 — Home/library:** redesign the main landing experience and game library while retaining existing ViewModel actions and state.
- **P1.2 — App shell/navigation:** unify navigation and screen-level layout.
- **P1.3 — Game detail and launch surfaces.**
- **P1.4 — Player, pause menu and status capsule.**
- **P1.5 — Settings information architecture and control styling.**
- **P1.6 — Dialogs, sheets, onboarding and remaining screens.**
- **P1.7 — Regression, accessibility and device verification.**

## Acceptance checks

- Dark and Light themes remain legible and visually consistent.
- Landscape layout is stable across supported phone/tablet aspect ratios.
- Existing emulator and persistence flows continue to work.
- Gamepad navigation and keyboard/mouse input remain usable.
- Capsule never blocks critical gameplay content and respects per-metric visibility settings.
- No workflow is triggered by a push; validation runs only by explicit manual dispatch.
- No merge to `main` without explicit approval.

## Implementation log

### Completed in the current foundation pass
- Added `ui/theme/NexusDesignSystem.kt` with shared glass panel, section heading, metric pill, primary action surface and visual tokens.
- Applied the glass panel to the Home library header.
- Applied the glass panel to the Settings compact top bar.
- Applied the glass panel to the Game Detail hero artwork container.
- Added this phase plan to the repository.

### Completion pass — 2026-12-20
- Updated the shared SettingsSection container to use the NEXUS Liquid Glass panel, so settings groups inherit the same visual language across categories without changing setting values or callbacks.
- Updated the shared dialog scaffold with a layered glass gradient and rim treatment. This is presentation-only and keeps the existing dialog API, sizing, scrolling, and action callbacks.
- Confirmed the player status capsule already reads Android battery broadcasts and independently gates Battery percentage and Temperature using the existing metric preferences. The settings metric choices already expose both options; no duplicate preferences were added.
- Added unit regression coverage for independent battery/temperature metric availability, opt-in defaults, and mask sanitization.
- Confirmed the Android build workflow remains manual-only (`workflow_dispatch`). No workflow was started.

### P1.5–P1.7 continuation — 2026-12-20
- P1.5: migrated the shared settings category container to `NexusGlassPanel`; existing settings categories, values, and callbacks remain in place. The existing settings metric selector exposes Battery percentage and Battery temperature independently.
- P1.6: migrated the shared dialog scaffold, memory-card item cards, save-state item cards, catalog search input, onboarding completion state, and profile feature dialogs to the shared glass treatment. These changes are presentation-only and retain their existing actions and state owners.
- P1.7 static checks: confirmed the main Activity declarations remain landscape; both Android validation workflows are manual-only (`workflow_dispatch`); no workflow was triggered. Added unit tests for battery/temperature metric bitmasks and default opt-in behavior.
- P1.7 is **not passed**: this session has no GitHub Actions dispatch capability and no successful Gradle build/test/APK result is available. Device-level dark/light, aspect-ratio, touch, keyboard and gamepad regression still requires validation.

### P1.4 continuation — 2026-12-20
- Updated the in-game performance status capsule with a layered Liquid Glass gradient, restrained cool-toned rim, and soft elevation; retained the existing compact pill geometry, corner placement, scaling, animation visibility, and independent metric toggles.
- The capsule continues to source battery percentage and battery temperature from Android battery broadcasts and displays them only when their individual metric bits are enabled. Existing FPS/VPS/speed and optional diagnostic metrics remain preference-driven.
- Replaced the pause-menu game identity header surface with the shared emphasized `NexusGlassPanel`, retaining cover art, title, play-time badge, menu navigation, save/load actions, and all existing callbacks.
- Migrated the Session tab's save-state and auto-save panels to the shared glass surface without changing slot selection, preview, restore, or autosave callbacks.
- Rebuilt the pause-menu container surfaces for Sidebar, Dashboard, Command Center, and Compact layouts with the shared glass panel. Added a configurable internal inset so full-bleed layouts retain their original dimensions and scroll padding.
- Refined vertical and horizontal tab navigation selection/focus treatments and converted the reusable in-game setting toggle cards to translucent gradient glass while retaining click, long-press reset, switch, and gamepad focus behavior.
- Updated HUD visibility logic so explicitly enabled Battery or Temperature metrics can keep the capsule visible in Advanced mode even when the emulator diagnostic text is temporarily blank.
- P1.4 visual implementation is complete across the player capsule, pause-menu shells, navigation, session save surfaces and reusable setting controls. Acceptance remains pending until build, dark/light rendering, gameplay obstruction, touch, keyboard and gamepad behavior are verified; no build, device test, or APK validation is claimed.

### P1.0–P1.3 continuation — 2026-12-20
- P1.0: refined shared glass tokens and added an adaptive top-edge sheen with contrast tuned against the active light/dark color scheme.
- P1.1: redesigned the library search control as an integrated glass input and refined list-card surfaces; existing search, sorting, refresh, view-mode and game actions remain owned by the existing ViewModel/callbacks.
- P1.2: applied the shared glass panel to the permanent GLASS navigation rail and strengthened selected-destination indication. Existing adaptive/modal navigation, drawer state, keyboard and gamepad focus flow were retained.
- P1.3: grouped game title and metadata into a coherent detail panel; migrated compatibility, overview, comments and source-note surfaces to the shared glass system. Game launch/navigation and media/comment callbacks were not changed.
- This is a visual implementation pass, not acceptance: the complete home/library information architecture and detail page still need review at device aspect ratios, and all P1.0–P1.3 changes require build and interaction regression testing.

### Not yet accepted / still pending
- Complete home/library information architecture, discovery/filter/sort states and app-shell navigation/focus redesign.
- Complete game-detail metadata, launch/resume hierarchy and media/secondary-action redesign.
- Finish Settings information architecture and migrate remaining nested settings/control screens; the existing 15 categories and Light/Dark modes are present, but visual and interaction parity is not yet accepted.
- P1.4 implementation is complete; capsule obstruction, metric visibility, pause-menu layout variants and player interaction behavior still require device verification.
- Migrate remaining secondary screens (including achievements, cheats, controls editor, hub/store, texture manager, game database, supported formats, feedback and project screens) to the shared visual system.
- Dark/Light visual QA across supported landscape aspect ratios, touch, keyboard/mouse and gamepad navigation.
- Build, unit-test and APK validation. No successful validation is claimed for these commits.

The current work is a first integrated design-system pass, not Phase 1 completion. Phase 1 remains open until all remaining screen groups are migrated and the manual validation workflow passes.
