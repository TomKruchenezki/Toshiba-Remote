# Product Specification — Tom's Toshiba Remote

## 1. Product vision
A personal, fast Android remote that feels like the two physical Toshiba remotes already in the home instead of a generic smart-TV controller. The app should open directly into the remote, require no account, show no ads, and keep all control traffic on the home network.

Target TV: Toshiba 65-inch Android TV, same product family identified from the supplied rear label. Primary phone target: modern Samsung Galaxy Android device.

## 2. User problem
The physical remotes are easy to misplace and third-party remote apps tend to add ads, subscriptions or unfamiliar layouts. The user already has muscle memory for two existing remotes, so the product should preserve those layouts while adding phone-only conveniences.

## 3. MVP scope
### P0 — required
- Pair once with the Android TV using the standard on-screen pairing code.
- Remember the TV and reconnect automatically.
- Two visual skins: Black remote and Toshiba CT-95003.
- D-pad + OK, Home, Back, Power, Volume +/−, Mute, Channel +/−.
- Numeric 0–9, Menu, Guide, Input, Captions, PVR/DVR and Play/Pause where supported.
- Haptic feedback on taps.
- Local-only operation.

### P1 — after real-device validation
- Long-press repeat for volume/channel/navigation.
- Touchpad/swipe remote.
- Keyboard for TV search fields.
- Live volume / power state.
- Better automatic rediscovery if DHCP changes the TV IP.
- Wake-on-LAN for power-on from standby if the Toshiba firmware supports it.

### P2 — polish
- Voice input.
- Custom macros (e.g. TV → HDMI 1 → volume preset).
- User-editable quick buttons.
- Home-screen quick actions / widget.

## 4. UX structure
1. First launch: connection card → automatic scan → select Toshiba → TV shows code → enter code.
2. Normal launch: reconnect automatically and open the last-used remote skin.
3. Top bar: TV name and green connection status; small “switch TV” action.
4. Segmented control: “Black remote” / “CT-95003”.
5. Main remote surface scrolls only if necessary; most-used controls stay high on screen.

## 5. Visual direction
- Black skin: matte black shell, raised dark-gray controls, large circular navigation ring, three bright streaming shortcut pills, numeric keypad at the bottom.
- White skin: warm off-white body, black center navigation module, paired rectangular streaming buttons, physical-remote spacing inspired by the CT-95003 photo.
- Not a photorealistic scan: it should visually echo the remotes while remaining readable and touch-friendly on a phone.

## 6. Technical architecture
Phone → local Wi-Fi → Android TV Remote Service v2.

- Discovery: mDNS `_androidtvremote2._tcp.`
- Pairing: TLS TCP 6467, persistent RSA client certificate, 6-hex-character PIN challenge.
- Control: TLS TCP 6466, protobuf-varint framing.
- Commands: Android keycodes in `RemoteKeyInject`; app shortcuts via `RemoteAppLinkLaunchRequest`.
- Persistence: app-private client identity + SharedPreferences for host and UI state.
- UI: Kotlin + Jetpack Compose.

## 7. Success criteria
- First-time pairing in under 30 seconds once both devices are on the same Wi-Fi.
- D-pad response feels immediate (<150 ms on typical LAN).
- App reopens into a usable remote without requiring another PIN.
- Core controls function for a full evening without reconnect intervention.
- Zero external accounts and zero cloud dependency.

## 8. Risks / validation gates
- Toshiba firmware may register some remote buttons differently; validate every non-core key on the real TV.
- Streaming deep links can differ by firmware/app version; map fallback keycodes if needed.
- Deep standby can shut down networking; test network-standby/Wake-on-LAN separately.
- mDNS can be blocked by guest Wi-Fi/mesh isolation; manual IP remains mandatory fallback.

## 9. Release plan
- v0.1: source-complete MVP, two skins, manual/automatic pairing, core keys.
- v0.2: real Toshiba test fixes + long press + robust reconnection.
- v0.3: keyboard/touchpad + WoL if supported.
- v1.0: signed personal APK, final icons, polish and regression test pass.
