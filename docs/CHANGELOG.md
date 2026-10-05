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
