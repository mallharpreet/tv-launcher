# TV Launcher

Private Google TV app plus a Mac media server. Sideload the APK, point it at this computer, and play files from `media/`.

This is a home/dev setup. The server is LAN-only and has no login.

## Layout

- `server/` — Node/TypeScript API and video streaming
- `web/` — 10-foot TV UI
- `android/` — thin Google TV WebView shell
- `media/` — drop mp4 files here (not committed)

## Run the Mac server

```bash
npm install
npm run dev
```

Open [http://127.0.0.1:8787](http://127.0.0.1:8787) on this Mac. The terminal prints a `TV URL` such as `http://192.168.x.x:8787` for the TCL.

The server page is [http://127.0.0.1:8787/#settings](http://127.0.0.1:8787/#settings). Use it to copy the TV update URL and to save a Real-Debrid token and weather city. Those values stay in `server/.env` on this Mac and are not committed.

Put `.mp4` files in `media/` and refresh. HTML5 playback works best with H.264 mp4. mkv may fail until we add ExoPlayer.

## Android TV app

1. Open `android/` in Android Studio.
2. Put your Mac `TV URL` in `android/local.properties`:

```properties
sdk.dir=/Users/admin/Library/Android/sdk
server.url=http://192.168.x.x:8787
```

3. Build the app and install it with Android Studio or `scripts/install-tv.sh`.

See [docs/adb-tv.md](docs/adb-tv.md).

## Later

Ideas we are not building yet live in [docs/later-ideas.md](docs/later-ideas.md).
