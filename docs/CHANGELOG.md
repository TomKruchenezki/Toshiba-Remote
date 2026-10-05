# Changelog

## 0.3.0
- Added two completely independent device profiles: the black Cellcom remote and the white Toshiba CT-95003 remote now keep separate hosts, pairing states, TLS identities, and live connections.
- Switching remote skins now switches the active device connection automatically.
- Added a dual-device pairing screen with per-profile discovery, IP selection, status, re-pairing, and forget controls.
- Preserved the existing Toshiba pairing when upgrading from the earlier single-device builds.
- Rebuilt both remote layouts from the original photographs instead of the earlier approximation.
- Recreated the physical Cellcom remote structure: six top controls, navigation ring, Back / Star / LIVE, VOL / Apps / CH, service shortcuts, number rows, Mute and Last Channel.
- Recreated the Toshiba CT-95003 structure: Power, app rows, colored key, Play/Pause, integrated black navigation block, VOL / TV / Mute / CH, Subtitle / TEXT / PVR.
- Added additional Android TV key mappings for TV power, STB power, app switch, TV contents menu, and related hardware functions.
- Added a Cellcom TV package shortcut (`com.cellcom.cellcom_tv`).
- Kept network command sending on `Dispatchers.IO` and automatic reconnect behavior.

# Changelog

## 0.2.1
- Fixed all remote button commands failing silently on Android because socket writes were happening on the main UI thread.
- Moved Android TV command transmission to `Dispatchers.IO`.
- Aligned the Remote v2 client identity with the reference implementation (`atvremote`, version `1.0.0`).
- Enabled IME capability negotiation and surfaced protocol errors internally.

## 0.2.0
- Reworked both remote layouts to match the photographed remotes more closely.
- Fixed black-remote volume/channel controls so plus and minus are separate commands.
- Added long-press commands for D-pad, volume, and channel controls.
- Added Android TV key mappings for Search, Favorites/Bookmark, Last Channel, Teletext, and Number Entry.
- Added verified Android TV app links: Netflix (`netflix://`), YouTube, Prime Video, and Play Store.
- Added a custom vector launcher icon.
- Added a GitHub Actions workflow that builds a debug APK and publishes it as an artifact.
- Bumped app version to 0.2.0.

## 0.1.0
- Initial product prototype with pairing, mDNS discovery, TLS, Remote v2 key injection, and two Compose remote skins.
