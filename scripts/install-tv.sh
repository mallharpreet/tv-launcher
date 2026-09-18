#!/bin/zsh
set -euo pipefail

TV_IP="${1:-}"
ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
ADB="$ANDROID_HOME/platform-tools/adb"
APK_PATH="$(cd "$(dirname "$0")/.." && pwd)/android/app/build/outputs/apk/debug/app-debug.apk"

if [ -z "$TV_IP" ]; then
  echo "Usage: ./scripts/install-tv.sh TV_IP"
  exit 1
fi

if [ ! -x "$ADB" ]; then
  echo "adb not found at $ADB"
  exit 1
fi

if [ ! -f "$APK_PATH" ]; then
  echo "APK not found. Build the android app in Android Studio first."
  echo "Expected: $APK_PATH"
  exit 1
fi

"$ADB" connect "${TV_IP}:5555"
"$ADB" install -r "$APK_PATH"
