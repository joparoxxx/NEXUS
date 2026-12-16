# NEXUS Branching and Contribution Policy

## Branches

- `main`: protected stable branch; no direct feature work.
- `develop`: integration branch.
- `feature/<short-name>`: feature implementation.
- `fix/<short-name>`: focused bug fixes.
- `docs/<short-name>`: documentation-only changes.

## Change requirements

- Keep commits focused and explain why a change is needed.
- Avoid broad formatting or package renames mixed with functional changes.
- Include tests or a documented manual verification plan.
- Call out native-core, save-state, database, package-ID and permission changes explicitly.
- Never commit BIOS images, game dumps, signing keys, SDK credentials or personal data.
- Do not claim a build or test passed unless its result is available.

## Review checklist

- [ ] Scope and rationale are documented.
- [ ] Existing behavior and user data are preserved.
- [ ] Kotlin/Compose tests pass where applicable.
- [ ] Native tests/build pass where applicable.
- [ ] Offline use remains functional.
- [ ] License and attribution requirements are met.
- [ ] README/changelog are updated when user-visible behavior changes.
- [ ] No secrets or copyrighted game assets are included.
