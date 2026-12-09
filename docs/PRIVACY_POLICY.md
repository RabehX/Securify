# Privacy Policy

**Last updated:** December 9, 2026

This Privacy Policy explains how Securify ("the App") handles data across its two editions: **FOSS** (GitHub Releases) and **Google Play**.

## On-Device Security Checks & Hardware Key Attestation

All on-device checks (root, memory injection, hooking frameworks, emulators, and system integrity) and offline Hardware Key Attestation (`TEE` / `StrongBox` X.509 certificate verification) run locally on your device. Ephemeral attestation keys are created and deleted inside Android Keystore immediately after inspection. No scan findings, hardware certificates, or device artifacts are uploaded to our servers.

## Google Play Integrity Verification

When you run a Play Integrity check (Google Play edition), the App requests an integrity token from Google Play and sends that token with your app package name and a random single-use request hash over HTTPS to the configured verification server to decode the verdict. Neither the App nor the verification request includes personal account identifiers.

## Edition Differences

### FOSS Edition (GitHub Releases)

The `foss` build contains **no advertisements, no analytics, and no crash reporting SDKs**. Google Play Integrity, Google Mobile Ads, UMP, Firebase Analytics, and Firebase Crashlytics are excluded at compile time.

### Google Play Edition

The `play` build includes the following Google services:

- **Google Mobile Ads (AdMob):** Displays ads in the Google Play edition. Where required by law (including the EEA, UK, and US states), Google's User Messaging Platform (UMP) asks for your consent before requesting ads, and you can update your choice anytime in **Settings > Legal > Ad Privacy Options**. See [Google Privacy Policy](https://policies.google.com/privacy) and [AdMob Data Disclosure](https://support.google.com/admob/answer/6128543).
- **Firebase Crashlytics (Opt-In):** Disabled by default. Only sends crash diagnostics if you explicitly enable Crashlytics in Settings. See [Firebase Privacy](https://firebase.google.com/support/privacy).
- **Firebase Analytics (Opt-In):** Disabled by default. Only collects anonymized usage metrics if you explicitly enable Analytics in Settings. See [Firebase Analytics Policy](https://firebase.google.com/policies/analytics).

## External Links

The App includes links to external websites (such as GitHub and Telegram). We do not control those third-party sites and encourage you to review their privacy policies.

## Children's Privacy

Securify is not directed to children under 13 and does not knowingly collect personal information from children.

## Changes and Contact

We may update this policy as the App evolves. Questions or privacy requests can be sent to **rabehxofficial@gmail.com**.
