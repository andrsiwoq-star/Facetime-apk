# GlassTime

A FaceTime-style Android video calling prototype built with **Kotlin** and **Jetpack Compose**, featuring a translucent "liquid glass" UI.

## Features
- **Liquid Glass UI:** Custom `LiquidGlassCard` component with translucent surfaces and specular gradient borders.
- **Home Grid:** Contact cards showing call status and quick-launch taps.
- **Call Simulation Menu:**
  - Outgoing **Calling Test** (auto-connects after 1.8s)
  - Manual **Incoming Call Test**
  - **Auto-Answer Test** (answers after 2s)
- **Active Call Screen:** Toggles for camera, microphone, front/back preview tap, and end call.
- **Permissions:** Runtime `READ_CONTACTS` permission prompt.

## Building & Downloading the APK
This project builds automatically using **GitHub Actions** (`.github/workflows/build.yml`).

1. Open the **Actions** tab in this repository.
2. Select the latest green **Build Android APK** workflow run.
3. Scroll down to **Artifacts** and download **`app-debug-apk`**.
4. Extract the `.zip` and install the `.apk` on your Android device.

## Notes
- Developed and maintained directly from mobile via the GitHub web editor and Actions CI/CD.
