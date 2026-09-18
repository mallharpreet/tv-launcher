# ADB over the network

Use this to install the launcher on a TCL Google TV without a USB cable.

## On the TV

1. Open Settings.
2. Enable Developer options (often About → Build number, pressed several times).
3. Turn on USB debugging and Network debugging / Wireless debugging.
4. Note the TV IP address (Settings → Network).

## On this Mac

```bash
export ANDROID_HOME="$HOME/Library/Android/sdk"
export PATH="$ANDROID_HOME/platform-tools:$PATH"

adb connect TV_IP:5555
adb devices
```

If wireless debugging shows a pairing code, pair first:

```bash
adb pair TV_IP:PAIR_PORT
```

Then install:

```bash
./scripts/install-tv.sh TV_IP
```

The app appears in the Google TV apps row. It does not replace Home yet.

Keep the Mac server running and use the same Wi-Fi as the TV.
