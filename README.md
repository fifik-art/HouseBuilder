# House Builder

Plan, furnish and finish a house in 3D on your phone. Android first (Kotlin, Jetpack Compose,
[SceneView](https://github.com/sceneview/sceneview) on Google Filament).

What works today (everything is saved on the phone, and every change can be undone):

* **Your houses:** a floor-plan thumbnail of each saved house; start a new one, rename or delete.
* **Build:** add rectangular or L-shaped rooms, resize and move them, add levels. Tap a wall to add
  doors and windows that cut real openings; set width, position, door height and window type
  (standard, to the floor, full height, high). Cut-away or full walls.
* **Furnish:** a catalogue of 24 pieces (sofas, tables, beds, kitchen, bathroom, lights, stairs…).
  Tap a piece to move it in 10 cm steps, turn it, resize it within its range, duplicate or delete it.
* **Finish:** eight wall paints and four floors, per room.
* **Plumbing:** lists the fixtures on the level and what each needs; **Show pipes** draws the cold,
  hot and drain runs to each fixture.
* **Electrics:** switch every light on or off; **Night preview** turns daylight off so only the
  lamps that are on light the house.
* **Sun:** real sun positions for your location and the way the front of the house faces, summer
  or winter, hour by hour or "play the day".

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
  model/                   House / Level / RoomPlan, furniture catalogue, 3D geometry, sun maths
  data/HouseRepository.kt  saving houses as JSON, and the sample houses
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
