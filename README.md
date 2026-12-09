<div align="center">
  <img src="docs/screenshots/feature_graphic.png" alt="Securify">

## About

Securify is an open-source Android app for checking root access, runtime tampering, hardware key attestation, and Google Play Integrity.

</div>

<div align="center">

<a href="https://hosted.weblate.org/engage/securify/">
  <img src="https://img.shields.io/weblate/progress/securify?logo=weblate&labelColor=1a1a1a&color=2ecba9" alt="Translation">
</a>
<a href="https://github.com/RabehX/Securify/releases/latest">
  <img src="https://img.shields.io/github/v/release/RabehX/Securify?logo=github&labelColor=1a1a1a" alt="Release">
</a>
<a href="https://github.com/RabehX/Securify/releases">
  <img src="https://img.shields.io/github/downloads/RabehX/Securify/total?logo=github&labelColor=1a1a1a" alt="Downloads">
</a>
<a href="https://github.com/RabehX/Securify/blob/master/LICENSE">
  <img src="https://img.shields.io/github/license/RabehX/Securify?logo=gnu&color=blue&labelColor=1a1a1a" alt="License">
</a>
<a href="https://t.me/RabehX">
  <img src="https://img.shields.io/badge/Telegram-%40RabehX-26A5E4?logo=telegram&logoColor=white&labelColor=1a1a1a" alt="Telegram">
</a>

<p>
  <a href="https://play.google.com/store/apps/details?id=io.github.rabehx.securify">
    <img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" width="200" alt="Get it on Google Play">
  </a>
  <a href="https://github.com/RabehX/Securify/releases/latest">
    <img src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" width="200" alt="Get it on GitHub">
  </a>
</p>
<p>
  <a href="https://hosted.weblate.org/engage/securify/">
    <img src="https://hosted.weblate.org/widget/securify/287x66-black.png" alt="Translation status" />
  </a>
</p>

</div>

## Screenshots

<p align="center" width="100%">
<img src="docs/screenshots/01_safe.png" width="33%"><img src="docs/screenshots/02_hiding.png" width="33%"><img src="docs/screenshots/03_checks.png" width="33%"><img src="docs/screenshots/04_integrity.png" width="33%"><img src="docs/screenshots/05_black.png" width="33%"><img src="docs/screenshots/06_yours.png" width="33%">
</p>

## Features

- **Material 3 Expressive UI**
  - Dynamic color on Android 12+, 8 color palettes, and pure AMOLED dark mode
  - Solid, Frosted Blur, and Liquid Glass backdrops using Haze
  - Adaptive two-pane layout on tablets, foldables, and desktop windows
  - Export scan results as a Markdown report
  - Multi-language support with RTL
- **On-Device Security Checks (60 checks across 5 domains)**
  - **Root & Kernel**: Magisk, KernelSU, APatch, SUSFS v2.1+, Zygote lineage, `su` binaries, and mount consistency
  - **Memory & Injection**: inline, GOT/PLT, and JNI hooks, copy-on-write system pages, syscall divergence, and `.so` integrity
  - **Hooking Frameworks**: Zygisk, LSPosed, `ArtMethod` hooks, `eBPF` tracing handles, foreign `ClassLoader`s, and Frida
  - **Emulators & Containers**: QEMU, hypervisor traps, virtual GPUs, AVD artifacts, and app-cloning sandboxes
  - **System Integrity**: SELinux, seccomp, active debuggers, property spoofing, APK Signing Block (`v2`/`v3`/`v3.1`/`v3.2`), `PackageManager` checks, and Widevine
- **Offline Hardware Key Attestation**
  - Direct Android Keystore `TEE` / `StrongBox` X.509 certificate verification with Google RSA-4096 and EC P-384 SPKI root pinning, bundled offline CRL checks, Proof-of-Possession, and spoofing checks
  - Displays bootloader lock state, Verified Boot status (including custom AVB keys), `vbmeta` and APEX digests, KeyMint HAL generation, RKP/Factory provisioning, and attested patch levels
- **Google Play Integrity (`play` edition)**
  - Basic, Device, and Strong device integrity verdicts
  - Play Protect status, App Access Risk, app licensing, and signing certificate SHA-256
  - Single-use `requestHash` verified over HTTPS

## Translation

Translations are managed on [Hosted Weblate](https://hosted.weblate.org/engage/securify/). Contributions in any language are welcome.

<a href="https://hosted.weblate.org/engage/securify/">
<img src="https://hosted.weblate.org/widget/securify/horizontal-auto.svg" alt="Translation status" />
</a>

## Download

- **Google Play**: Install from the [Google Play Store](https://play.google.com/store/apps/details?id=io.github.rabehx.securify).
- **Obtainium**: [Add Securify](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/RabehX/Securify) to receive automatic updates from GitHub Releases.
- **GitHub Releases**: Download the ad-free `foss` APK from [Releases](https://github.com/RabehX/Securify/releases/latest) (no Google Play Services, ads, or analytics).

> [!NOTE]
> You can verify GitHub Release APKs with [`apksigner`](https://developer.android.com/studio/command-line/apksigner#usage-verify) and GitHub attestations:
> ```text
>   SHA1: 88:BC:B1:99:44:CC:68:6C:D8:A0:4B:D2:74:E1:2B:CC:12:82:60:86
> SHA256: 64:F1:E8:E1:9D:9E:38:DA:6E:F3:92:F6:D4:1C:5B:65:14:6C:BB:42:12:B4:94:4D:2B:19:39:C6:7B:24:78:24
> ```
> ```bash
> gh attestation verify Securify-*-release.apk --owner RabehX
> ```
> Each release includes `checksum.txt` with SHA-256 and MD5 digests.

## Architecture

Securify is a multi-module Android project built with Jetpack Compose, Navigation 3, Hilt, ProtoBuf DataStore, R8 Full Mode, and Baseline Profiles, with `foss` and `play` build flavors.

The app source code is open source under GPLv3. On-device checks and hardware key attestation run offline via a precompiled native detection engine with no network access or telemetry.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the module graph, dependency rules, and testing setup.

## Building

Requires **JDK 25**, **Android SDK 37.2** (`minSdk = 26`), and GitHub Packages credentials (`gpr.user` and `gpr.key` in `local.properties`, or `GITHUB_ACTOR` and `GITHUB_TOKEN`) to resolve hosted dependencies.

```bash
git clone https://github.com/RabehX/Securify.git
cd Securify
./gradlew :app:assembleFossDebug --no-daemon
```

See [CONTRIBUTING.md](CONTRIBUTING.md) and [AGENTS.md](AGENTS.md) for local setup, tests, and style rules.

## Star History

[![Star History Chart](https://app.repohistory.com/api/svg?repo=RabehX/Securify&type=Date&background=F8F5FF&color=6750A4)](https://app.repohistory.com/star-history)
