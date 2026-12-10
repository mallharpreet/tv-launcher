# Library Home

![Library Home on a TCL Google TV](screenshot.png)

Netflix-style home for a TCL Google TV; Jellyfin; Play opens Wholphin.

## Inspired by CleanYourTV

[CleanYourTV](https://github.com/Gathin23/cleanyourtv) is a small offline Android TV home: disable bloat (never uninstall), a dock of real apps, and no `INTERNET` permission in the launcher so it stays tiny and private.

That home is great for apps. It cannot play library trailers or talk to Jellyfin, because it is designed not to go online.

This project is a personal companion Home for the same TCL. It keeps CleanYourTV’s ideas — a quiet dock, no ads, the Play Store apps you actually use — and adds the Netflix / Google TV *library* layer that Home could not.

## What it is

A Netflix-style Home on the TV. Debian Jellyfin is the library. A muted preview of *your* files fills the screen. Title logos come from Jellyfin. Play opens [Wholphin](https://github.com/damontecres/Wholphin), the native player.

The dock is Wholphin, Stremio, SmartTube, YouTube, Netflix, and Spotify.

The top bar is quiet: clock and weather on the left (weather from the [CleanYourTV Weather add-on](https://github.com/Gathin23/cleanyourtv/tree/main/addons/weather) content provider), Wi-Fi and Settings on the right.

Left and Right (and the small chevrons) walk the library. A timer bar under the wordmark fills, then advances to the next title.

## Why it looks this way

These choices were hard-won and should stay locked:

- Not a poster shelf of movies and shows. The web Netflix hero: big title art, a little meta, the picture *is* the show.
- No plot synopsis overlay, and no heavy dark wash over the trailer.
- Auto-rotate only via the visible timer line. Chevrons skip immediately and reset the bar.
- Series and movies come from the full Jellyfin libraries, not a 12-item Continue Watching cap.
- Disable-never-uninstall still applies to the TV. This app is an extra Home, not a flash or root tool.
- `server.json` (Jellyfin URL and token) is local-only. This repo has `server.json.example` only.

## Build and install

You need JDK 17 and an Android SDK (platform 34). From this folder:

```bash
cp server.json.example app/src/main/assets/server.json
# Edit that file with your Jellyfin URL and API token. Do not commit it.
./gradlew assembleRelease
```

Sideload `app/build/outputs/apk/release/app-release.apk` onto the TV and launch `tv.home.library/.HomeActivity`.

Do not put a real token, a LAN address, or a Wi-Fi name in this repository.
