<div align="center">
  <img src="docs/screenshots/feature_graphic.png" alt="Securify">

## About

Securify is an open-source root, tampering, and Play Integrity checker for Android based on Material 3 Expressive.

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

### Features

- Minimalist UI based on the latest Material 3 Expressive guidelines
    - Dynamic color (Android 12+), 8 built-in palettes, and pure AMOLED dark mode
    - Solid, Frosted Blur, and Liquid Glass backdrops powered by Haze
    - Full English and Arabic (RTL) support
- Five on-device security checks
    - **Root & Kernel**: Magisk, KernelSU, APatch, SUSFS, `su` binaries, and abnormal mounts
    - **Memory & Injection**: inline hooks, GOT/PLT hooks, and Zygote memory tampering
    - **Hooking Frameworks**: Zygisk, LSPosed, EdXposed, and Frida artifacts
    - **Emulators**: QEMU, hypervisor traps, virtual GPUs, and AVD artifacts
    - **System Integrity**: SELinux state, seccomp, active debuggers, and Widevine
- Google Play Integrity API attestation
    - Basic, Device, and Strong device recognition verdicts
    - Play Protect status, App Access Risk, app licensing, and signing certificate SHA-256
    - Replay-protected single-use `requestHash` with HTTPS-only verification

## Translation

This project is [available on Hosted Weblate](https://hosted.weblate.org/engage/securify/) for
translation.

You can contribute to this project even if you are not a developer by helping in translating this
project into languages you know.

<a href="https://hosted.weblate.org/engage/securify/">
<img src="https://hosted.weblate.org/widget/securify/horizontal-auto.svg" alt="Translation status" />
</a>

## Download

- **Google Play**: Get automatic updates from the [Google Play Store](https://play.google.com/store/apps/details?id=io.github.rabehx.securify).
- **GitHub Releases**: Download the ad-free, telemetry-free `foss` APK directly from [Releases](https://github.com/RabehX/Securify/releases/latest).

> [!TIP]
> To [verify](https://developer.android.com/studio/command-line/apksigner#usage-verify) the APK
> downloaded from GitHub, check its signing certificate fingerprints:
> ```
>   SHA1: 88:BC:B1:99:44:CC:68:6C:D8:A0:4B:D2:74:E1:2B:CC:12:82:60:86
> SHA256: 64:F1:E8:E1:9D:9E:38:DA:6E:F3:92:F6:D4:1C:5B:65:14:6C:BB:42:12:B4:94:4D:2B:19:39:C6:7B:24:78:24
> ```
> Per-APK SHA256 and MD5 checksums are published in `checksum.txt` with every release.

## Building

Requires **JDK 25** and **Android SDK 37.2** (`minSdk = 26`).

```bash
git clone https://github.com/RabehX/Securify.git
cd Securify
./gradlew :app:assembleFossDebug --no-daemon
```

For optional `local.properties` keys, tests, and module architecture, see [CONTRIBUTING.md](CONTRIBUTING.md) and [AGENTS.md](AGENTS.md).

## Star History

Please give this repo a star if you liked my work

[![Star History Chart](https://app.repohistory.com/api/svg?repo=RabehX/Securify&type=Date&background=F8F5FF&color=6750A4)](https://app.repohistory.com/star-history)
