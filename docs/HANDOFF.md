# House Builder: build handoff

This is the bridge between the design canvas and the Kotlin app. The designs live on the
**House Planner App** canvas (Claude design artifact, four pages: Core flow, Furnish & finish,
Systems & light, States). This document says what to build, in what order, and how it should behave.

## 1. Brief

House Builder is a phone app for homeowners and hobbyists who want to sketch, furnish and finish
a house in 3D without CAD skills. It should feel calm and expensive, like an architect's white
study model in a bright gallery: the house is the hero, the tools stay quiet. Every UI decision
serves that: white light, real depth, neutral surfaces, one dark ink accent, measurements always legible.

## 2. Navigation

```
Your houses ──► House workspace (Build in 3D)
                 ├─ header: menu (Your houses) · house name + level/area · share
                 ├─ mode bar: Build · Furnish · Finish · Plumbing · Electrics · Sun
                 ├─ view: 3D · Plan · Walk          levels: 2 / 1 / G (+ manage levels)
                 └─ tool bar (Build mode): Block · Room · Wall · Door · Window · Stairs
```

* **Hub and spoke.** The workspace is the hub. Each mode and each tool opens a focused screen with
  a Back (to the workspace) and, where something is being edited, a Done.
* **Bottom sheets** hold the controls for the current task; the 3D view stays visible above them.
* **Selection is the main interaction**: tap anything in 3D → it glows softly and casts a shadow →
  a sheet shows its name, size and actions.

## 3. Screen inventory

| # | Screen | Canvas board | Notes |
|---|---|---|---|
| 1 | Your houses | `Projects` | hero card + list with dividers; empty, loading states |
| 2 | Build in 3D (workspace) | `Main` | mode bar, levels, tool bar, block size + material |
| 3 | Draw a room | `Room` | rectangle; drag a corner; name, width, length, ceiling |
| 4 | L-shaped room | `RoomL` | A–D measurements tied to letters on the plan; inside-corner handle |
| 5 | Doors | `Openings` | wall switcher, segment measurements, door type, hinge side |
| 6 | Window height | `Window` | presets: standard, to floor, full height, high |
| 7 | Stairs & railings | `Stairs` | section view; railing glass / steel bars / solid / off |
| 8 | Levels | `Floors` | exploded levels, stair opening with railing |
| 9 | Furniture | `Furniture` | catalogue, search, categories; selected item chip with Change size |
| 10 | Sofa size | `FurnitureSize` | presets + custom width/depth/seat height |
| 11 | Paint & flooring | `Finishes` | wall paint live preview; link to tiles |
| 12 | Wall tiles | `Tiles` | drag the top edge to set height; doors/windows cut through; custom shape |
| 13 | Bathroom & plumbing | `Bathroom` | fixtures catalogue; plumbing layer with cold/hot/drain points |
| 14 | Electrics | `Electrics` | points, wiring layer, night preview with real switches |
| 15 | Sun study | `SunStudy` | summer/winter, hours, play the day, north arrow |
| — | States | `ProjectsEmpty`, `ProjectsLoading`, `NotFound`, `SaveError`, `FurnitureEmpty` | |

The 3D pictures on the canvas are offline path-traced renders made to show the intended look.
The app renders live with SceneView/Filament; see section 6.

## 4. Design tokens

Source of truth: `design/tokens.json` (also `design/tokens.css` from the canvas). In code:
`app/src/main/java/app/housebuilder/ui/theme/Tokens.kt`.

* **Colour:** neutral surfaces + one accent, ink `#141416`. Text `#4F4F55` (8.0:1) and `#66666C` (5.7:1).
  Content colours are allowed only where meaning needs them: paint swatches, wood, cold/hot/drain
  pipes (`#4D6B8C` / `#A65C42` / `#333336`), lighting/power cables (`#C78C2E` / `#2E2E33`).
* **Type:** Instrument Serif (titles), Geist (UI), Geist Mono (measurements). Bundled under `res/font` (OFL).
* **Shape:** one corner radius, 16 dp, on every control, panel, chip and swatch.
* **Space:** 4 · 8 · 12 · 16 · 24 · 32 · 48 · 64 dp. Touch targets ≥ 44 dp.
* **Motion:** 150–250 ms state transitions (180 ms default). Honour "remove animations".

## 5. Components

Header (icon button · title/subtitle · icon button) · Mode bar · Tool bar · Level picker ·
Glass panel / bottom sheet · Segmented control · Pill chips · Fields (label above, mono values) ·
Stepper (− value +) · Switch · Ink button / field button / icon button · Swatch (rounded square) ·
Catalogue tile (render thumbnail, name, "From … m · Custom") · List row with divider ·
Measurement label (mono) · Ink chip with stem (labels a point in 3D) · Point marker (24 dp badge) ·
Empty state (icon, serif title, one sentence, primary + secondary action) · Skeleton block.

Icons: Lucide, stroke 1.75 on a 24 grid (`ui/components/Icons.kt` draws them from path data).

## 6. 3D: what "good" means

* **Look:** white study model in a bright gallery. SceneView 4.x defaults already match:
  soft DPCF shadows from a high key light, a fill light, SSAO in corners, slight bloom, PBR Neutral
  tone mapping. Materials are matte (roughness 0.7–1.0) except glass and chrome.
* **Selection:** the selected item swaps to an unlit white material (reads as a soft glow) and keeps
  its shadow; everything else stays lit. A tap on empty space clears it.
* **Camera:** one finger orbits, pinch zooms, two fingers pan. Double tap resets. Keep the room in
  view; never go under the floor.
* **Cut-away walls:** walls facing the camera drop to 0.9 m so rooms can be seen.
* **Performance:** render on demand (SceneView default), target 60 fps on a mid-range phone,
  under ~150 draw calls per level; merge static geometry per level once editing stops.
* **Units:** metres in the model, shown to 2 decimals (`4.20 m`), area to 2 decimals (`15.12 m²`).

## 7. Data model (first cut)

`House → Level[] → Room[] → Item[]`, where an `Item` is a wall, opening, fixture, furniture piece
or system point (plumbing inlet/outlet, socket, switch, light) with a footprint, height, finish and
links (switch → lights, fixture → plumbing points). The starter code has the `Room`/`Item`/`Shape`
part: `app/src/main/java/app/housebuilder/model/`.

## 8. Scope

**v1 (first release):** Your houses · workspace with Build mode · draw rectangular and L-shaped
rooms · doors and windows (incl. full-height) · levels and straight stairs with railings ·
furniture catalogue with size presets and custom sizes · wall paint and floor finishes ·
sun study · save locally · all empty/loading/error states.

**v2:** wall tiles with drag-to-height · bathroom fixtures and plumbing layer · electrics with
wiring layer and night preview · walk-through view · kitchen planner · roofs · measure and PDF export.

**Later:** AR view, versions (Option A/B), sharing and comments, templates and floor-plan tracing.

## 9. Build order

1. ✅ One real 3D room with the gallery look and tap-to-select (this repo, `BuildScreen`).
2. Room model from data: walls with openings generated from a footprint (rectangle, L-shape).
3. Your houses + local persistence.
4. Draw a room (corner drag on the floor plane, snapping to 5 cm).
5. Doors and windows on any wall (openings cut walls; tiles later reuse the same cut logic).
6. Furniture catalogue (glTF models), placement by drag, size editor.
7. Levels and stairs.
8. Finishes and sun study (directional light driven by sun position for the house's latitude).

## 10. Open questions

* iPhone later: Kotlin Multiplatform shared model + RealityKit on iOS, or a separate Swift app?
* Furniture models: build a small in-house glTF set, or license a catalogue?
* Accounts and sync: local-only for v1, or sign-in from day one?
