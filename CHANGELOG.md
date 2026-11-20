# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [2.0.0] - Unreleased

### Added
- **On-Device Security Checks**: Detection across five domains:
  - *Root & Kernel*: Magisk, KernelSU, APatch, SUSFS, `su` binaries, abnormal mounts
  - *Memory & Injection*: inline hooks, GOT/PLT hooks, Zygote tampering
  - *Hooking Frameworks*: Zygisk, LSPosed, Frida artifacts
  - *Emulators*: QEMU, hypervisors, virtual GPU renderers
  - *System Integrity*: SELinux, seccomp, active debuggers, Widevine
- **Dual Flavor Split**:
  - `foss` (default): ad-free, telemetry-free build with zero Google Play Ads or Firebase dependencies.
  - `play`: Google Play edition with AdMob (Native & App Open ads), UMP consent management, and opt-in Firebase Crashlytics & Analytics.
- **Standard Play Integrity Verification**: Token provider warm-up, single-use random `requestHash`, HTTPS enforcement, `requestDetails` verification, and typed handling for Play Protect and App Access Risk verdicts.
- **Material 3 Expressive UI & Haze 2.1**: Dynamic color (Android 12+), 8 WGSN 2026 seed palettes, AMOLED pure-black dark mode, Solid / Frosted Blur / Liquid Glass backdrops, variable fonts (`Google Sans Flex`, `Google Sans Code`, `Noto Sans Arabic`), and full Arabic RTL support.
- **Architecture & Toolchain**:
  - Multi-module structure: `:app`, `:baselineprofile`, `:core:model`, `:core:data`, `:core:common`, `:core:datastore`, `:core:designsystem`, `:core:network`, and composite `build-logic` convention plugins.
  - AndroidX Navigation 3 type-safe back stack, ProtoBuf-backed DataStore, AppCompat per-app language storage, animated shield-to-cookie splash screen, and Baseline Profile benchmark setup.
  - Android 17 (`compileSdk = 37.2`, `targetSdk = 37`, `minSdk = 26`), Gradle 9.9+, AGP 9.5+, R8 Full Mode (`optimization {}`), and `SYMBOL_TABLE` native symbols.

### Changed
- Consolidated reusable design system primitives, haptics, and typography into `:core:designsystem`.
- Isolated Retrofit/OkHttp networking in `:core:network` and security scan / Play Integrity data sources behind `:core:data` repositories.
- Updated Play Store & FOSS release workflow for flavor-scoped APKs.

### Removed
- Removed duplicated legacy UI components, unused resources, old hardware-info/logcat-export views, and legacy docs configs.

---

## [1.4.0] - 2026-05-30

### Added
- **First Open-Source Release**: Full Kotlin & Jetpack Compose Android application codebase published to GitHub.
- Google Play Integrity API provider and backend verification integration.
- On-device root and KernelSU detection.
- Automated GitHub Actions release pipeline with SHA-256 APK checksum generation.
- Material 3 Expressive UI with dynamic color, custom seed picker, and pure AMOLED black theme.
- Device & system hardware inspector (ABI, kernel version, fingerprint, patch level).
- Per-app language switcher supporting English and Arabic.
- Logcat diagnostic export via Android Storage Access Framework.
- Markdown viewer for Privacy Policy and Terms of Service.
- Unit test suite for `HomeViewModel` and `IntegrityRepository`.

---

## [1.3.0] - 2024-01-24

### Changed
- Rebuilt application using Kotlin and Jetpack Compose.
- Migrated architecture to MVVM with ProtoBuf DataStore preferences.
- Added Export Logcat diagnostic utility.
- Added Android 15 platform support.
- Introduced Dagger Hilt dependency injection.
- Added device info encryption and masking.

---

## [1.1.0] - 2024-01-24

### Added
- Device info hiding and quick screenshot sharing.
- Arabic language localization.
- Kernel version display.
- Enhanced root detection checks (up to 20 heuristics).

---

## [1.0.0] - 2023-12-31

### Added
- Initial project release.
- Core root detection for Magisk and KernelSU.
- Material Design 3 user interface with dynamic color.

[2.0.0]: https://github.com/RabehX/Securify/compare/v1.4.0...HEAD
[1.4.0]: https://github.com/RabehX/Securify/compare/v1.3.0...v1.4.0
[1.3.0]: https://github.com/RabehX/Securify/compare/v1.1.0...v1.3.0
[1.1.0]: https://github.com/RabehX/Securify/compare/v1.0.0...v1.1.0
[1.0.0]: https://github.com/RabehX/Securify/releases/tag/v1.0.0
