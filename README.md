<div align="center">

<img src="docs/assets/logo.svg" width="120" alt="Tom's Toshiba Remote logo">

# Tom Remote

**One Android app, two physical remotes, two independent Android TV connections.**

Pixel-matched Cellcom and Toshiba CT-95003 layouts, each paired to its own device. Local-only communication, no ads, no account, no cloud.

[![Build APK](https://github.com/TomKruchenezki/Toshiba-Remote/actions/workflows/build-apk.yml/badge.svg)](https://github.com/TomKruchenezki/Toshiba-Remote/actions/workflows/build-apk.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-minSdk%2026-3DDC84?logo=android&logoColor=white)
![Version](https://img.shields.io/badge/version-0.3.0-6C63FF)

</div>

## Overview

Tom's Toshiba Remote is a personal Android app that recreates the two physical remotes used with a Toshiba 65-inch Android TV, including the Toshiba CT-95003 layout.

The app talks directly to Android TV over the home network using the Android TV Remote v2 protocol. Pairing is local, credentials are stored on-device, and remote-control traffic does not pass through a backend.

## Highlights

- Two dedicated remote skins based on the photographed black and white remotes
- D-pad, OK, Home, Back, Power, Volume, Mute, Channel, Input, Guide and media controls
- Netflix, YouTube, Prime Video and Google Play shortcuts
- Android TV discovery through mDNS
- TLS pairing and control channels
- Remembered TV connection and local client certificate
- Haptic feedback and long-press support
- Native Kotlin + Jetpack Compose UI
- CI-generated debug APK through GitHub Actions

## Project structure

```text
app/
└── src/main/
    ├── java/com/tom/toshibaremote/
    │   ├── data/       # Preferences and certificate storage
    │   ├── protocol/   # Discovery, pairing, TLS and TV commands
    │   └── ui/         # Compose screens and remote layouts
    ├── res/
    └── AndroidManifest.xml

docs/
├── PRODUCT_SPEC.md
├── ARCHITECTURE.md
├── TEST_PLAN.md
├── CHANGELOG.md
└── ROADMAP.md
```

## Architecture

```text
Galaxy phone
     │
     │  Wi-Fi / local network
     ▼
Android TV Remote Service
     │
     ├── mDNS discovery
     ├── TLS pairing :6467
     └── TLS control :6466
     │
     ▼
Toshiba 65-inch Android TV
```

For implementation details, see [Architecture](docs/ARCHITECTURE.md).

## Build

Requirements:

- JDK 17
- Android SDK 35
- Gradle 8.9
- Android Studio recommended

Build the debug APK:

```bash
gradle :app:assembleDebug
```

Output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

GitHub Actions also builds a downloadable debug APK artifact on pushes to `main`.

## Current status

**v0.3.0 - dual-device hardware-validation beta**

The app compiles successfully and produces a verified installable APK. Core Toshiba control has already been validated on the real TV. The current milestone is validating the new Cellcom pairing plus every physical-button mapping on both devices before cutting the signed v1.0 release.

See [Test Plan](docs/TEST_PLAN.md) and [Roadmap](docs/ROADMAP.md).

## Privacy and security

- No analytics
- No advertising
- No account system
- No cloud backend
- TV communication stays on the local network

Never commit pairing codes, certificates, private keys, Wi-Fi credentials, or private network details.

## Documentation

| Document | Purpose |
| --- | --- |
| [Product spec](docs/PRODUCT_SPEC.md) | Scope, UX and product requirements |
| [Architecture](docs/ARCHITECTURE.md) | Technical design and protocol layers |
| [Test plan](docs/TEST_PLAN.md) | TV validation checklist |
| [Roadmap](docs/ROADMAP.md) | Planned development milestones |
| [Changelog](docs/CHANGELOG.md) | Version history |

## Tech stack

**Kotlin · Jetpack Compose · Material 3 · Android TV Remote v2 · TLS · mDNS · Bouncy Castle · GitHub Actions**

---

<div align="center">
Built as a purpose-made two-device remote: Cellcom TV + Toshiba CT-95003.
</div>
