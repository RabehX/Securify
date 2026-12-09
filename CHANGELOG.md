# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [2.1.0] - 2026-12-09

### Added
- **Offline Hardware Key Attestation**: Verifies Android Keystore `TEE` and `StrongBox` X.509 certificate chains (`1.3.6.1.4.1.11129.2.1.17`) locally without Google Play Services, including Google RSA-4096 and EC P-384 SPKI root pinning, offline CRL checks, Proof-of-Possession, bootloader lock state, Verified Boot (including custom AVB keys), `vbmeta` and APEX digests, RKP/Factory provisioning, and attested patch levels.
- **Expanded On-Device Security Checks**: Updated to 60 threat codes across five domains (`Root`, `Injection`, `Framework`, `Emulator`, `Integrity`), separating active tamper findings from non-blocking policy and environment advisories.
- **Adaptive Layout & Report Export**: Two-pane layout on large screens and Markdown scan report sharing.
- **Build Flavors (`foss` and `play`)**:
  - `foss` (default): Excludes Google Play Integrity, AdMob, UMP, and Firebase SDKs, strips `DEPENDENCY_INFO_BLOCK`, aligns native libraries to 16 KB pages, and publishes SLSA build provenance in GitHub Releases.
  - `play`: Google Play build with Play Integrity API, AdMob, UMP consent, and opt-in Firebase Crashlytics and Analytics.
- **UI & Localization**: Material 3 Expressive components, Haze 2.1 backdrops (Solid, Frosted Blur, Liquid Glass), dynamic color, 8 color palettes, AMOLED dark mode, variable fonts (`Google Sans Flex`, `Google Sans Code`, `Noto Sans Arabic`), and added Brazilian Portuguese (`pt-BR`) alongside English and Arabic (RTL).
- **Modularization & Tooling**:
  - Split project into `:app`, `:baselineprofile`, `:core:model`, `:core:data`, `:core:common`, `:core:datastore`, `:core:designsystem`, `:core:network`, and `build-logic`.
  - Migrated to AndroidX Navigation 3, ProtoBuf DataStore, AppCompat per-app locales, animated splash screen, and generated Baseline and Startup Profiles.
  - Updated toolchain to Android 17 (`compileSdk = 37.2`, `targetSdk = 37`, `minSdk = 26`), Gradle 9.9+, AGP 9.5+, R8 Full Mode, and 64-bit-only native packaging (`arm64-v8a`, `x86_64`).

### Changed
- Moved shared UI components, typography, and haptics into `:core:designsystem`.
- Moved Retrofit and OkHttp into `:core:network` and exposed security and integrity repositories from `:core:data`.
- Updated CI and release workflows for flavor isolation and 16 KB alignment checks.

### Removed
- Removed duplicated UI components, unused resources, old hardware-info and logcat-export screens, and legacy documentation configs.

---

## [1.4.0] - 2026-05-30

### Added
- Initial open-source release built with Kotlin and Jetpack Compose.
- Google Play Integrity API verification with backend decoding.
- On-device root and KernelSU detection.
