# House Builder

Plan, furnish and finish a house in 3D on your phone. Android first (Kotlin, Jetpack Compose,
[SceneView](https://github.com/sceneview/sceneview) on Google Filament).

What works today:

* **Your houses** → open a house (the menu button or Back returns).
* **Build:** orbit, zoom and tap any wall or piece of furniture; it glows and a sheet shows its size.
* **Furnish:** 2-, 3- and 4-seat presets or custom width and depth; the sofa resizes live in 3D.
* **Finish:** eight wall paints and four floor finishes, applied live.
* **Plumbing:** a bathroom with shower, toilet, vanity and bath; switch to the plumbing layer to
  see hot and cold supply, drains and the soil stack.
* **Electrics:** sockets, switches and pendants; **Night** turns the daylight off and the two
  switches light the room with warm lamps.
* **Sun:** real sun positions for Bratislava (48° N), summer or winter, hour by hour or
  "play the day"; the shadows move through the room.

See [docs/HANDOFF.md](docs/HANDOFF.md) for the full design and build plan.

## Run it in Android Studio

1. Install the latest stable **Android Studio** (it must support Android Gradle Plugin 9.5).
2. **File › Open** and pick this folder. Let Gradle sync; accept any SDK prompts
   (the project compiles against **Android SDK 37** and uses **JDK 21**, which Android Studio bundles).
3. Pick an emulator or a phone with Android 7.0 or newer and press **Run ▶**.

If sync fails with "This version of the Android Gradle plugin is not supported", update Android
Studio. If it asks for SDK Platform 37, install it from **Tools › SDK Manager**.

On an emulator, use a recent system image with hardware graphics (Filament needs OpenGL ES 3).

## What's where

```
app/src/main/java/app/housebuilder/
  MainActivity.kt          entry point
  ui/App.kt                Your houses ↔ workspace navigation
  ui/houses/               Your houses screen
  ui/workspace/            the workspace: header, mode bar and one sheet per tab
  scene/RoomScene.kt       the 3D room (SceneView), materials, tap-to-select
  model/                   Room / Item / Shape, the living room, the bathroom, sun maths
  ui/theme/Tokens.kt       design tokens (colours, type, radius, spacing)
  ui/components/           glass panels, buttons, Lucide icons
design/                    tokens.json and tokens.css from the design canvas
docs/HANDOFF.md            screens, components, 3D rules, scope and build order
```

## Versions

AGP 9.5.2 · Gradle 9.9.2 · Kotlin 2.4.21 · Compose BOM 2026.09.00 · SceneView 4.79.0 ·
compileSdk 37 · minSdk 24 · JVM 21. These match SceneView 4.79.0's own build.

## Credits

Fonts: Instrument Serif and Geist / Geist Mono, SIL Open Font License (docs/FONTS-OFL.txt).
Icons: path data from [Lucide](https://lucide.dev) (ISC).
