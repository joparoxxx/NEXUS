---
name: security-privacy
description: Review NEXUS Android security, permissions, exported components, SAF access, secrets, Firebase/network integrations, dependencies and privacy.
---

# Security and Privacy Engineering

## Privacy baseline
Keep local game launching and core emulation usable without account/network access. Do not add analytics, ads, billing, telemetry, cloud sync, remote log upload or account gates without explicit approval. Never upload BIOS files, game images, save states, memory cards, controller profiles or device identifiers. Explain new network requests and their data. Never include secrets in source, logs, issues or docs.

## Android security
- Inspect manifest permissions and justify each one against a real feature.
- Review exported Activities, Services, Receivers and Providers; protect components where required.
- Validate incoming intents, deep links and untrusted extras.
- Use Storage Access Framework grants correctly; avoid broad storage access without a demonstrated need.
- Validate imported file names, paths, archives, sizes and content types; prevent traversal and unsafe extraction.
- Constrain WebView use, JavaScript bridges and external URL handling.
- Avoid insecure TLS settings, hard-coded credentials and custom cryptography.
- Use platform cryptography and secure storage only when genuinely needed.
- Redact personal paths, tokens, BIOS paths and game filenames from diagnostics where appropriate.

## Dependencies and licenses
Check provenance, maintenance, transitive dependencies and vulnerabilities. Review licenses for dependencies, native libraries, SDKs, fonts, icons and visual assets. Preserve GPLv3-or-later obligations and all PCSX2/third-party notices. Do not copy third-party skill content without license and attribution review. Keep notices synchronized.

## Verification
Review merged manifest, dependency reports, secret scanning, network permissions, exported components, deep links and import/export flows. Test with network unavailable. Report residual risks and policy decisions requiring owner approval.
