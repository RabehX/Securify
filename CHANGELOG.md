# Changelog

All notable changes to Securify. The format follows [Keep a Changelog](https://keepachangelog.com/en/2.0.0/), and versions follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [2.1.0] - 2026-12-09

### Removed

- Hardware info and logcat export screens.
- Duplicate UI components, unused resources, and old documentation configs.

### Changed

- Android 8.0 (API 26) or newer and a 64-bit device (`arm64-v8a` or `x86_64`) are required.
- The app targets Android 17 and supports 16 KB pages.
- The code is split into `:app`, `:baselineprofile`, `:core:*` modules, and `build-logic`.
- Navigation uses Navigation 3, settings use ProtoBuf DataStore, and languages use AppCompat per-app locales.
- Startup is optimized with Baseline and Startup Profiles, and release builds use R8 full mode.
- CI and release workflows check flavor isolation and 16 KB alignment.

### Added

#### Checks

- Offline hardware key attestation for `TEE` and `StrongBox`, without Google Play services. It covers:
  - Certificate chain, Google RSA-4096 and EC P-384 roots, bundled revocation list, and proof of possession
  - Bootloader lock and Verified Boot, including custom AVB keys
  - `vbmeta` and APEX digests, RKP or factory provisioning, and patch levels
- More on-device checks for root, injection, hooking frameworks, emulators, and system integrity.
- Policy and environment notices, shown separately from threats.

#### App

- Scan reports you can share as Markdown.
- Two-pane layout on large screens.
- Brazilian Portuguese, alongside English and Arabic.
- Dynamic color, color palettes, and AMOLED dark mode.
- Solid, Frosted Blur, and Liquid Glass backdrops.
- Material 3 Expressive components, new fonts, and an animated splash screen.

#### Editions

- `foss`, for GitHub: no Play Integrity, AdMob, UMP, or Firebase. Releases include SLSA build provenance.
- `play`, for Google Play: Play Integrity, AdMob, UMP consent, and opt-in Crashlytics and Analytics.

## [1.4.0] - 2026-05-30

First open-source release, built with Kotlin and Jetpack Compose.

### Added

- Google Play Integrity checks, decoded on a server.
- On-device root and KernelSU detection.

[Unreleased]: https://github.com/RabehX/Securify/compare/v2.1.0...HEAD
[2.1.0]: https://github.com/RabehX/Securify/compare/v1.4.0...v2.1.0
[1.4.0]: https://github.com/RabehX/Securify/releases/tag/v1.4.0
