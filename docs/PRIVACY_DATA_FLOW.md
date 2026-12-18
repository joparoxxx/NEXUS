# NEXUS Privacy and Data-Flow Register

**Review date:** 2026-12-18  
**Branch:** `feature/nexus-premium-foundation`  
**Purpose:** Implementation-derived inventory for release review. This is not a privacy notice or a statement of third-party retention guarantees.

## Consent and default behavior

- Firebase Analytics collection is now disabled by default in `AppAnalytics.initialize()`; Analytics Storage, Ad Storage, Ad User Data, and Ad Personalization consent are initialized as denied.
- `AppAnalytics.setUserConsent(true)` is the only code path in this helper that enables collection. No user-facing consent screen or settings control was located during this review. Therefore the release behavior remains analytics-off; do not call the opt-in method until a clear disclosure and affirmative consent UI are implemented.
- Age Signals handling keeps analytics denied for users identified as minors.
- Discord is an optional integration and its connection starts disabled until enabled in the app's Discord settings.
- Essential emulator launch, local gameplay, memory cards, and save-state functionality must remain usable offline and free.

## Data-flow inventory

| Feature | Data observed in source | Destination / transport | User control / local handling | Retention status |
|---|---|---|---|---|
| Firebase Analytics | Bounded technical events: launch category, renderer, audio backend, upscale bucket, performance profile, session duration bucket, save-state action, and Pro promo/purchase event dimensions. The main emulation dimensions are bounded; Pro promo/purchase helper methods also accept caller-provided placement/action/source/result strings and need callsite whitelist review before analytics is ever enabled. Game titles, serials, file paths and account IDs must never be passed to Analytics. | Firebase Analytics SDK. | Collection disabled by default; ad-related consent denied. No consent UI currently located. | Firebase retention/configuration is not declared in repository; owner must set and document it in Firebase Console. |
| Firebase Auth / Firestore | Firebase SDKs are included. Exact collection/document fields and callsites require a separate complete data-map review. | Firebase services configured by app's Firebase project. | Auth flows and data access need individual user-facing disclosure. | Not established from repository. |
| Feedback submission | Category, user message, optional game title/serial, submission timestamp, attachment display names/content; when diagnostics are selected: app/core version, Android release/API, device manufacturer/model, SoC/hardware, supported ABIs, locale, and Firebase Auth UID. | HTTPS multipart POST to `BuildConfig.FEEDBACK_ENDPOINT`; configured through local Gradle properties. Request includes `X-EmuCoreX-Key`. | User-initiated feedback; diagnostics are conditional on `includeDiagnostics`. Local queued submission is deleted after success or final non-retryable/exhausted failure. | Local retry policy is bounded; remote endpoint owner retention/deletion policy is unknown and must be documented before release. |
| Multiplayer / WebRTC | Room mode, room code, bearer room token, SDP offer/answer, ICE candidates, ICE server URLs/credentials, and room state. | HTTPS signaling worker at `https://emucorex-multiplayer.kyivstar19971502.workers.dev`, paths under `/v1/rooms`; media/data may then flow peer-to-peer through WebRTC. | Feature is user-initiated; local room can be deleted via signaling API. | Signaling response exposes `expiresAt`; server retention and logs are not specified in this repository. Verify server-side TTL, logs, and deletion behavior. |
| Discord | OAuth bearer token; optional presence fields include game title and optionally game serial; friend display names, activity and avatar URLs. | Optional Discord Social SDK / Discord service. | Integration defaults disabled. Game title sharing defaults on when enabled; serial sharing defaults off. Token is encrypted with Android Keystore AES-GCM. | Token is removed on sign-out; Discord-side retention is governed by Discord. Verify SDK OAuth callback/state handling with the real SDK configuration. |
| RetroAchievements | Account credential/token and achievement-related service requests. | RetroAchievements service. | User-configured integration; credentials use Android Keystore AES-GCM storage. | Service-side retention governed by provider; app-side lifecycle and deletion should be rechecked in release review. |
| Play Billing | Product IDs and purchase entitlement status. | Google Play Billing. | Billing client, product query, purchase and restore paths are disabled until NEXUS product catalog and entitlement mapping are verified. Existing local Pro preference is not overwritten by this gate. | Google Play purchase records are governed by Google Play. |

## Security controls observed

- Feedback endpoint is required to use HTTPS before a request is sent.
- Multiplayer signaling client requires an HTTPS base URL and sends `Cache-Control: no-store`.
- Discord OAuth token and RetroAchievements credentials use Android Keystore AES-GCM stores.
- Analytics helper restricts event dimensions to bounded technical values.
- No broad external-storage permission was found in the manifest during the static review.

## Release blockers / required owner verification

1. Add a clear analytics disclosure and explicit opt-in/out control before enabling collection. Keep the current default disabled.
2. Record Firebase Analytics, Auth, and Firestore exact fields, project settings, region, retention, deletion and opt-out behavior from Firebase Console and source callsites.
3. Audit Pro promo/purchase Analytics callsites and replace free-form strings with explicit allow-listed categories before any opt-in UI can enable collection.\n4. Confirm the feedback endpoint owner, exact host, server retention/deletion, access controls, and whether account UID is necessary. Publish the retention period; do not infer one from local queue cleanup.
5. Confirm signaling worker TTL, logs, data deletion, and ICE/STUN/TURN providers; document network/IP exposure.
6. Validate Discord SDK OAuth callback, redirect allow-list, state/nonce verification, and sign-out token clearing using the actual SDK application configuration.
7. Review merged release manifest, exported components, backup/data-extraction rules, and network security config.
8. Keep Billing disabled until the NEXUS Play Console product IDs, entitlement behavior, and all UI gates are verified.

**No retention period is asserted in this register unless the repository implementation establishes local behavior. Server-side retention remains an owner/provider verification item.**
