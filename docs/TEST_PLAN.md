# Toshiba 65\" field test plan

## Gate 1 — install and launch
1. Install the debug APK on the Galaxy phone.
2. Confirm the app opens without a crash.
3. Keep the phone and Toshiba TV on the same Wi-Fi network.

## Gate 2 — discovery and pairing
1. Tap automatic discovery.
2. Confirm the Toshiba/Android TV device appears.
3. Select it and confirm a 6-character pairing code appears on the TV.
4. Enter the code in the app.
5. Confirm the app shows Connected.

## Gate 3 — core navigation
Test: Up, Down, Left, Right, OK, Back, Home.
Expected: every short press produces exactly one TV action.

## Gate 4 — repeated controls
Test: Volume +/-, Channel +/-, long press D-pad.
Expected: short press moves once; long press repeats/acts as a long key event where supported.

## Gate 5 — TV-specific keys
Test: Input, Guide, Live/TV, Menu, Info/123, Subtitle, Teletext, PVR, Last Channel, Favorites.
Expected: note any Toshiba-specific mapping that differs from Android's standard key code.

## Gate 6 — app shortcuts
Test: Netflix, YouTube, Prime Video, Google Play.
Expected: installed TV app opens directly. If a deep link is not handled by this Toshiba firmware, replace it with the TV package ID.

## Gate 7 — standby/power
1. Power the TV off with the app.
2. Wait 30 seconds.
3. Try Power again.
Expected: if network standby stays active, the TV wakes. If not, v0.3 will add Wake-on-LAN / Toshiba-specific wake handling.

## Record for iteration
For every failed button, record: remote skin, button label, observed TV behavior, expected behavior.
