# GlassTime

**GlassTime** is a FaceTime-style Android video calling prototype built with **Kotlin** and **Jetpack Compose**, featuring a translucent "liquid glass" UI, camera and call state controls, and sound effects.

## Features

* **Liquid Glass UI:** Custom `LiquidGlassCard` components with translucent surfaces and specular gradient borders.
* **Home Grid:** Contact cards showing call status and quick-launch call actions.
* **Call Simulation Menu:**
  * **Outgoing Calling Test:** Auto-connects after a short delay.
  * **Manual Incoming Call Test:** Trigger an incoming call preview on demand.
  * **Auto-Answer Test:** Answers incoming calls automatically.
* **Active Call Screen:** Controls for toggling the camera, muting/unmuting the microphone, switching front/back preview, and ending a call.
* **Call & UI Audio:** Bundled `.wav` sound resources (`ringtone.wav`, `connect.wav`, `flip.wav`, `end_call.wav`) in `app/src/main/res/raw/`.
* **Permissions:** Runtime permission handling (`READ_CONTACTS` and camera/audio permissions as configured in `AndroidManifest.xml`).

## Project Structure

* `app/src/main/java/com/example/glasstime/MainActivity.kt` — Main Compose UI, call simulation states, and call screen logic.
* `app/src/main/AndroidManifest.xml` — App package metadata and required permissions.
* `app
