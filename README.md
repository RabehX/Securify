<div align="center">

<img src="docs/readme/banner.webp" width="98%" alt="Is your phone really safe? The Securify overview shows Fully Protected.">

# Securify

**Find root, hooks, and tampering on your Android device**

[![Release](https://img.shields.io/github/v/release/RabehX/Securify?label=Release&labelColor=3d2a51&color=8a4fd8)](https://github.com/RabehX/Securify/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/RabehX/Securify/total?label=Downloads&labelColor=3d2a51&color=8a4fd8)](https://github.com/RabehX/Securify/releases)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-8a4fd8?labelColor=3d2a51)](#download)
[![License](https://img.shields.io/badge/License-GPL--3.0-8a4fd8?labelColor=3d2a51)](LICENSE)

[Download](#download) · [Privacy](docs/PRIVACY_POLICY.md) · [Changelog](CHANGELOG.md) · [Help](#help) · [Telegram](https://t.me/RabehX)

<br>

<img src="docs/readme/root.webp" width="24%" alt="Find root that's hiding. The overview shows two root and kernel threats.">
<img src="docs/readme/checks.webp" width="24%" alt="Five checks, one tap: root, injection, hooks, emulators, and system.">
<img src="docs/readme/hardware.webp" width="24%" alt="Checked down to the chip. The bootloader is locked and Verified Boot is green.">
<img src="docs/readme/integrity.webp" width="24%" alt="Every Play Integrity level: Basic, Device, and Strong.">

</div>

## Features

### Device scan

Runs on your device, with no internet connection needed.

- **Root and kernel:** Magisk, KernelSU, APatch, SUSFS, `su` binaries, and modified mounts
- **Memory and injection:** inline, GOT/PLT, and JNI hooks, hidden libraries, and modified system code
- **Hooking frameworks:** Zygisk, LSPosed, Frida, ART method hooks, and Play Integrity spoofing modules
- **Emulators and containers:** QEMU, hypervisors, virtual GPUs, and app-cloning sandboxes
- **System integrity:** SELinux, debuggers, spoofed properties, TrickyStore, APK signature, and Widevine

Each threat comes with an explanation and a severity level.

> [!NOTE]
> A clean scan means nothing was found. It can't prove that a device is unmodified.

### Hardware attestation

Reads signed proof from your phone's security chip, without Google Play services.

- **Boot state:** bootloader lock and Verified Boot, including custom keys
- **Security level:** StrongBox, TEE, or software only
- **Certificate chain:** Google root, built-in revocation list, and proof of possession
- **Patch levels:** system, vendor, and boot

### Play Integrity

Only in the Google Play version. On Android 13 and newer, install or update Securify from Google Play to get the Basic and Strong verdicts.

- **Device verdicts:** Basic, Device, and Strong
- **App verdicts:** app recognition, license, and signing certificate
- **Google Play Protect:** harmful apps, and whether protection is on
- **App access risk:** apps that can capture or cover the screen

### App

- **Reports:** share your results as Markdown, without serial numbers or personal identifiers
- **Themes:** Material 3 Expressive, dynamic color, color palettes, and AMOLED black
- **Backdrops:** Solid, Frosted Blur, and Liquid Glass
- **Large screens:** two-pane layout on tablets and foldables
- **Languages:** English, Arabic, and Brazilian Portuguese ([add yours](CONTRIBUTING.md))

## Download

For 64-bit devices with Android 8.0 or newer.

<a href="https://play.google.com/store/apps/details?id=io.github.rabehx.securify"><img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" height="72" alt="Get it on Google Play"></a>
<a href="https://github.com/RabehX/Securify/releases/latest"><img src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" height="72" alt="Get it on GitHub"></a>
<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/RabehX/Securify"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" height="72" alt="Get it on Obtainium"></a>

| | Google Play | GitHub and Obtainium |
|---|:---:|:---:|
| Play Integrity | Yes | No |
| Ads | Yes | No |
| Analytics and crash reports | Optional | No |

## More

<details>
<summary><b>Verify a GitHub download</b></summary>
<br>

```bash
gh attestation verify Securify-*-release.apk -R RabehX/Securify
```

To check the signing certificate with [`apksigner`](https://developer.android.com/tools/apksigner):

```bash
apksigner verify --print-certs Securify-*-release.apk
```

```text
SHA-1    88:BC:B1:99:44:CC:68:6C:D8:A0:4B:D2:74:E1:2B:CC:12:82:60:86
SHA-256  64:F1:E8:E1:9D:9E:38:DA:6E:F3:92:F6:D4:1C:5B:65:14:6C:BB:42:12:B4:94:4D:2B:19:39:C6:7B:24:78:24
```

Each release also has a `checksum.txt` file.

</details>

<details>
<summary><b>Build from source</b></summary>
<br>

The checks come from **Rei**, a separate library that isn't public yet, so you need access to its package to build Securify. [CONTRIBUTING.md](CONTRIBUTING.md) has the setup steps, and [ARCHITECTURE.md](docs/ARCHITECTURE.md) explains the code.

```bash
./gradlew :app:assembleFossDebug
```

</details>

## Help

- **Questions and news:** [Telegram](https://t.me/RabehX)
- **Bugs and ideas:** [open an issue](https://github.com/RabehX/Securify/issues/new/choose)
- **Security problems:** [report privately](SECURITY.md)
- **Code and translations:** [contributing guide](CONTRIBUTING.md)

## Star history

<a href="https://github.com/RabehX/Securify/stargazers"><picture><source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/RabehX/Securify/readme-assets/stars-dark.svg"><img src="https://raw.githubusercontent.com/RabehX/Securify/readme-assets/stars-light.svg" width="100%" alt="Securify's GitHub stars over time"></picture></a>
