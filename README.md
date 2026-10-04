# Tom's Toshiba Remote

Personal Android remote for a Toshiba 65-inch Android TV, modeled after the two physical remotes photographed for the project (including Toshiba CT-95003).

## Current version: 0.2.0

Implemented:
- Android TV Remote Service v2 pairing over TLS (port 6467)
- Remote control over TLS (port 6466)
- mDNS discovery via `_androidtvremote2._tcp.`
- Persistent client certificate and remembered TV IP
- D-pad, OK, Back, Home, Power, volume, mute, channel, Input, Guide, media and TV keys
- Netflix, YouTube, Prime Video and Google Play shortcuts
- Two Compose skins matching the photographed black and white remotes
- Haptic feedback and selected long-press support
- GitHub Actions APK build workflow

## Build locally
Open the project in current Android Studio, let Gradle sync, then run the `app` configuration on an Android phone.

Command-line build (with Android SDK 35 installed and Gradle 8.9 available):

```bash
gradle :app:assembleDebug
```

APK output:

`app/build/outputs/apk/debug/app-debug.apk`

## GitHub build
The included `.github/workflows/android-debug-apk.yml` builds a debug APK and uploads it as a workflow artifact on pushes to `main` or manual dispatch.

## First real-TV test
Follow `docs/TEST_PLAN.md`. The protocol layer is based on Android TV Remote v2 and still needs field validation against this exact Toshiba firmware, especially Toshiba-specific keys and wake-from-standby.

## Privacy
No cloud backend, account, analytics, or ads. TV control traffic stays on the local network.
