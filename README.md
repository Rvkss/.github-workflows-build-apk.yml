# One UI 9.5 + Dynamic Island Launcher (Lite)

Lightweight Android launcher built specifically for **Redmi Note 10T 5G (4GB RAM)** and similar devices.

## Features
- **One UI 9.5 Aesthetic**: Squircle icon shapes, clean bottom-docked layout, One UI-style App Drawer with live search.
- **Dynamic Island Smart Pill**:
  - Compact pill at punch-hole with configurable **Top Offset**.
  - **Live Music Playback Controls**: Play/Pause, Previous, Next, track title & artist (via `MediaSessionManager`).
  - **Notification Pill & Card**: Tap pill to expand, view latest notification, or open the app.
  - **Optional System Overlay**: Keep the Dynamic Island visible even outside the home screen.
- **One UI 9.5 Weather + 4GB RAM Widget**:
  - Live Clock & Date.
  - Real-time **RAM Usage Bar** (`Used / Total GB`) with one-tap refresh/trim.
  - Live **Weather** powered by Open-Meteo (no API key required, configurable city/coordinates in Settings).

## How to Build APK on Mobile (GitHub Actions)
1. Unzip `OneUI95IslandLauncher.zip` and upload all files (including `.github/workflows/build-apk.yml`) to a new GitHub repository.
2. Open the **Actions** tab in your GitHub repository.
3. Run **Build One UI 9.5 Island Launcher APK** (or it runs automatically on push).
4. Download **OneUI95-Island-Launcher-APK** from the completed workflow run and install `app-debug.apk`.
