# House Builder

Plan, furnish and finish a house in 3D on your phone. Android first (Kotlin, Jetpack Compose,
[SceneView](https://github.com/sceneview/sceneview) on Google Filament).

This is the starter: one real 3D living room in the white "study model" look, which you can
orbit, zoom and tap to select. Walls and furniture glow softly when selected and a sheet shows
their name and size. The workspace header and mode bar match the designs; the other modes are
designed and come next (see [docs/HANDOFF.md](docs/HANDOFF.md)).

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
  ui/build/BuildScreen.kt  the workspace: header, mode bar, selection sheet
  scene/RoomScene.kt       the 3D room (SceneView), materials, tap-to-select
  model/                   Room / Item / Shape, and the sample living room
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
