# Screen Timeout Tile

A minimal Android Quick Settings tile that lets you cycle through screen timeout durations with a single tap — no need to dig into Settings every time.

---

## What it does

Adds a tile to your Quick Settings panel. Every tap moves to the next longer timeout you have ticked in the app, then wraps to the shortest one. All are ticked by default:

15 seconds → 30 seconds → 1 minute → 2 minutes → 5 minutes → 10 minutes

Each level has its own icon so you can tell at a glance what timeout is currently active.

---

## Features

- One tap to change screen timeout directly from Quick Settings
- 6 timeout presets with matching icons
- Syncs with system timeout on tile load — stays accurate even if you change it elsewhere
- Shows a custom icon if the system timeout doesn't match any preset
- Permission check built in — tile shows as unavailable if permission is revoked

---

## Setup

### 1. Grant Permission

On first launch, the app will ask for **Write Settings** permission. Tap **Grant Permission** and allow it from the system screen.

### 2. Add the Tile

On Android 13 and newer, tap **Add tile** in the app. Otherwise:

1. Swipe down twice to open the Quick Settings panel
2. Tap the pencil / edit icon to enter edit mode
3. Find **Screen Timeout** in the inactive tiles
4. Drag it into your active tiles where WiFi and Bluetooth are, tap Done

### 3. Use It

Tap the tile anytime to cycle to the next timeout duration.

---

## Requirements

- Android 7.0 (API 24) or higher
- Write Settings permission

---

## Tech Stack

- Kotlin
- Plain Android views (no libraries)
- TileService API

---

## Project Structure

```
app/src/main/java/com/timeout/
├── MainActivity.kt         # Permission screen + onboarding UI
└── TimeoutTileService.kt   # Quick Settings tile logic
```

---

## Build

```bash
# Debug
./gradlew assembleDebug

# Release (small, but unsigned: it will not install as is)
./gradlew assembleRelease

# Unit test
./gradlew test
```

For a small APK you can install, use **Build → Generate Signed App Bundle / APK** in Android Studio and pick the release variant.

Output: `app/build/outputs/apk/`

---

## License

MIT