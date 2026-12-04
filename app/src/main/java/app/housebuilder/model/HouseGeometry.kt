package app.housebuilder.model

import kotlin.math.max
import kotlin.math.min

/**
 * Turns one [Level] of a [House] into the shapes the 3D scene draws.
 *
 * The level is centred on the origin so the camera always looks at it. Walls are built
 * inside each room's footprint, one per edge, and every door or window on an edge cuts it
 * into pieces (full height beside the opening, below the sill, above the head). With
 * [cutaway] on, walls facing the camera (front and right) drop to 0.9 m.
 *
 * Item ids say what was tapped: `floor:<room>`, `wall:<room>:<edge>`, `opening:<room>:<id>`,
 * `piece:<id>`.
 */
object HouseGeometry {
    const val WALL = 0.15f
    const val CUT = 0.9f

    data class Built(
        val room: Room,
        /** Plan → scene offset (subtract from plan coordinates). */
        val cx: Float,
        val cz: Float,
        /** Lights that are on: item id → world position. */
        val lamps: Map<String, Triple<Float, Float, Float>>,
    )

    fun build(level: Level, cutaway: Boolean = true, plumbing: Boolean = false, hideFurniture: Boolean = false): Built {
        val rooms = level.rooms
        val minX = rooms.minOfOrNull { it.x } ?: 0f
        val minZ = rooms.minOfOrNull { it.z } ?: 0f
        val maxX = rooms.maxOfOrNull { it.x + it.width } ?: 0f
        val maxZ = rooms.maxOfOrNull { it.z + it.depth } ?: 0f
        val cx = (minX + maxX) / 2f
        val cz = (minZ + maxZ) / 2f
        val h = level.height

        val items = mutableListOf<Item>()
        items += Item("ground", "Ground", ItemKind.Decor, "", listOf(block(-25f, -0.27f, -25f, 25f, -0.25f, 25f, Finish.Ground)), selectable = false)

        rooms.forEach { r ->
            items += floor(r, cx, cz)
            r.edges().forEach { e -> items += wall(r, e, h, cutaway, cx, cz) }
            r.openings.forEach { o -> opening(r, o, h, cx, cz)?.let { items += it } }
        }

        val lamps = mutableMapOf<String, Triple<Float, Float, Float>>()
        level.furniture.forEach { p ->
            val cat = Catalog.item(p.catalogId) ?: return@forEach
            val isFixture = cat.category == Category.Bathroom || cat.category == Category.Kitchen
            if (hideFurniture && !cat.isLight) {
                if (plumbing && isFixture) items += outline(p, cx, cz)
                return@forEach
            }
            val kind = when {
                cat.isLight -> ItemKind.Light
                cat.category == Category.Bathroom -> ItemKind.Fixture
                cat.category == Category.Decor -> ItemKind.Decor
                else -> ItemKind.Furniture
            }
            items += Item(
                id = "piece:${p.id}",
                label = cat.label,
                kind = kind,
                sizeLabel = if (cat.category == Category.Stairs) "${m(p.width)} × ${m(p.depth)} m · 16 steps" else "${m(p.width)} × ${m(p.depth)} m",
                shapes = cat.build(p.width, p.depth, h).map { it.placed(p.turns, p.x - cx, p.z - cz) },
            )
            if (cat.lightAt != null && p.on) {
                val local = cat.lightAt.invoke(p.width, p.depth, h)
                val world = Shape.Ball(local.first, local.second, local.third, 0.01f, Finish.Lamp).placed(p.turns, p.x - cx, p.z - cz) as Shape.Ball
                lamps["piece:${p.id}"] = Triple(world.cx, world.cy, world.cz)
            }
        }

        if (plumbing) items += pipes(level, cx, cz)

        val name = if (rooms.isEmpty()) level.name else "${level.name} · ${"%.0f".format(rooms.sumOf { it.area.toDouble() })} m²"
        return Built(Room(name, maxX - minX, maxZ - minZ, h, items), cx, cz, lamps)
    }

    private fun floor(r: RoomPlan, cx: Float, cz: Float): Item {
        val x0 = r.x - cx; val z0 = r.z - cz; val x1 = x0 + r.width; val z1 = z0 + r.depth
        val shapes = if (r.shape == RoomShape.L && r.notchWidth > 0f && r.notchDepth > 0f) {
            val nx = x1 - r.notchWidth; val nz = z1 - r.notchDepth
            listOf(block(x0, -0.25f, z0, x1, 0f, nz, Finish.OakLight), block(x0, -0.25f, nz, nx, 0f, z1, Finish.OakLight))
        } else listOf(block(x0, -0.25f, z0, x1, 0f, z1, Finish.OakLight))
        return Item(
            "floor:${r.id}", r.name, ItemKind.Floor,
            if (r.shape == RoomShape.L) "${m(r.width)} × ${m(r.depth)} m, notch ${m(r.notchWidth)} × ${m(r.notchDepth)} · ${"%.2f".format(r.area)} m²"
            else "${m(r.width)} × ${m(r.depth)} m · ${"%.2f".format(r.area)} m²",
            shapes, tint = Finishes.floors[r.floorFinish.coerceIn(0, Finishes.floors.lastIndex)].argb.takeIf { r.floorFinish != 0 },
        )
    }

    private fun wall(r: RoomPlan, e: Edge, levelHeight: Float, cutaway: Boolean, cx: Float, cz: Float): Item {
        val (ox, oz) = e.outward
        val facesCamera = cutaway && (oz == 1 || ox == 1)
        val top = if (facesCamera) CUT else levelHeight
        val len = e.length
        // Edge parameter s runs 0..len from corner a towards b.
        val dir = if (e.alongX) kotlin.math.sign(e.b.first - e.a.first) else kotlin.math.sign(e.b.second - e.a.second)
        val ops = r.openings.filter { it.edge == e.index }.sortedBy { it.offset }
        val pieces = mutableListOf<Triple<Float, Float, Pair<Float, Float>>>() // s0, s1, (y0, y1)
        var cur = 0f
        ops.forEach { o ->
            val s0 = o.offset.coerceIn(0f, len); val s1 = (o.offset + o.width).coerceIn(0f, len)
            if (s0 > cur) pieces += Triple(cur, s0, 0f to top)
            if (o.sill > 0.01f) pieces += Triple(s0, s1, 0f to min(o.sill, top))
            if (o.head < top) pieces += Triple(s0, s1, o.head to top)
            cur = max(cur, s1)
        }
        if (cur < len) pieces += Triple(cur, len, 0f to top)

        val shapes = pieces.filter { it.second - it.first > 0.005f && it.third.second - it.third.first > 0.005f }.map { (s0, s1, ys) ->
            val pa = e.a.first + if (e.alongX) dir * s0 else 0f
            val pb = e.a.first + if (e.alongX) dir * s1 else 0f
            val qa = e.a.second + if (!e.alongX) dir * s0 else 0f
            val qb = e.a.second + if (!e.alongX) dir * s1 else 0f
            if (e.alongX) {
                val zIn = e.a.second - oz * WALL      // wall sits inside the room
                block(min(pa, pb) - cx, ys.first, min(e.a.second, zIn) - cz, max(pa, pb) - cx, ys.second, max(e.a.second, zIn) - cz, Finish.Plaster)
            } else {
                val xIn = e.a.first - ox * WALL
                block(min(e.a.first, xIn) - cx, ys.first, min(qa, qb) - cz, max(e.a.first, xIn) - cx, ys.second, max(qa, qb) - cz, Finish.Plaster)
            }
        }
        val doors = ops.count { it.type == OpeningType.Door }; val windows = ops.size - doors
        val detail = buildString {
            append("${m(len)} m")
            if (doors > 0) append(" · $doors door" + if (doors > 1) "s" else "")
            if (windows > 0) append(" · $windows window" + if (windows > 1) "s" else "")
        }
        return Item(
            "wall:${r.id}:${e.index}", "${r.name}, ${e.label.lowercase()}", ItemKind.Wall, detail, shapes,
            tint = Finishes.walls[r.wallPaint.coerceIn(0, Finishes.walls.lastIndex)].argb.takeIf { r.wallPaint != 0 },
        )
    }

    private fun opening(r: RoomPlan, o: Opening, levelHeight: Float, cx: Float, cz: Float): Item? {
        val e = r.edges().getOrNull(o.edge) ?: return null
        val (ox, oz) = e.outward
        val dir = if (e.alongX) kotlin.math.sign(e.b.first - e.a.first) else kotlin.math.sign(e.b.second - e.a.second)
        val s0 = o.offset; val s1 = o.offset + o.width
        val head = min(o.head, levelHeight)
        val shapes = if (o.type == OpeningType.Window) {
            // A pane of glass in the middle of the wall's thickness.
            if (e.alongX) {
                val x0 = e.a.first + dir * s0; val x1 = e.a.first + dir * s1
                val zc = e.a.second - oz * WALL / 2
                listOf(block(min(x0, x1) - cx, o.sill, zc - 0.01f - cz, max(x0, x1) - cx, head, zc + 0.01f - cz, Finish.Glass))
            } else {
                val z0 = e.a.second + dir * s0; val z1 = e.a.second + dir * s1
                val xc = e.a.first - ox * WALL / 2
                listOf(block(xc - 0.01f - cx, o.sill, min(z0, z1) - cz, xc + 0.01f - cx, head, max(z0, z1) - cz, Finish.Glass))
            }
        } else {
            // A door leaf opened 90° into the room, hinged at the start of the opening.
            val leaf = o.width - 0.04f
            if (e.alongX) {
                val hx = e.a.first + dir * s0
                val zIn = e.a.second - oz * WALL
                val zFar = zIn - oz * leaf
                listOf(block(hx - 0.02f - cx, 0f, min(zIn, zFar) - cz, hx + 0.02f - cx, head - 0.02f, max(zIn, zFar) - cz, Finish.Plaster))
            } else {
                val hz = e.a.second + dir * s0
                val xIn = e.a.first - ox * WALL
                val xFar = xIn - ox * leaf
                listOf(block(min(xIn, xFar) - cx, 0f, hz - 0.02f - cz, max(xIn, xFar) - cx, head - 0.02f, hz + 0.02f - cz, Finish.Plaster))
            }
        }
        val label = if (o.type == OpeningType.Door) "Door" else "Window"
        return Item("opening:${r.id}:${o.id}", label, ItemKind.Opening, "${m(o.width)} × ${m(head - o.sill)} m · ${m(o.sill)} m from the floor", shapes)
    }

    private fun outline(p: Placed, cx: Float, cz: Float): Item {
        val w = if (p.turns % 2 == 0) p.width else p.depth
        val d = if (p.turns % 2 == 0) p.depth else p.width
        return Item("outline:${p.id}", "", ItemKind.Decor, "", listOf(block(p.x - w / 2 - cx, 0f, p.z - d / 2 - cz, p.x + w / 2 - cx, 0.008f, p.z + d / 2 - cz, Finish.Plaster)), selectable = false)
    }

    /**
     * A simple, readable pipe layout: each fixture gets a cold (and hot) supply from the nearest
     * wall of its room and a drain along the floor to a soil stack in that room's back-left corner.
     */
    private fun pipes(level: Level, cx: Float, cz: Float): List<Item> {
        val out = mutableListOf<Item>()
        level.furniture.forEach { p ->
            val cat = Catalog.item(p.catalogId) ?: return@forEach
            if (cat.needs.isEmpty()) return@forEach
            val room = level.rooms.firstOrNull { p.x >= it.x && p.x <= it.x + it.width && p.z >= it.z && p.z <= it.z + it.depth } ?: return@forEach
            // Back of the piece, after its rotation.
            val (bx, bz) = when (((p.turns % 4) + 4) % 4) {
                1 -> (p.x + p.depth / 2) to p.z
                2 -> p.x to (p.z + p.depth / 2)
                3 -> (p.x - p.depth / 2) to p.z
                else -> p.x to (p.z - p.depth / 2)
            }
            val wallZ = room.z + WALL; val wallX = room.x + WALL
            val stackX = room.x + 0.12f; val stackZ = room.z + 0.12f
            val shapes = mutableListOf<Shape>()
            fun run(y: Float, r: Float, f: Finish) {
                // from the fixture's back to the back wall, then along it to the corner
                shapes += block(min(bx, bx) - r - cx, y - r, min(bz, wallZ) - cz, bx + r - cx, y + r, max(bz, wallZ) - cz, f)
                shapes += block(min(bx, wallX) - cx, y - r, wallZ - r - cz, max(bx, wallX) - cx, y + r, wallZ + r - cz, f)
            }
            if (Need.Cold in cat.needs) run(0.12f, 0.018f, Finish.PipeCold)
            if (Need.Hot in cat.needs) run(0.22f, 0.018f, Finish.PipeHot)
            if (Need.Drain in cat.needs) {
                shapes += block(bx - 0.04f - cx, 0f, min(bz, stackZ) - cz, bx + 0.04f - cx, 0.07f, max(bz, stackZ) - cz, Finish.PipeDrain)
                shapes += block(min(bx, stackX) - cx, 0f, stackZ - 0.04f - cz, max(bx, stackX) - cx, 0.07f, stackZ + 0.04f - cz, Finish.PipeDrain)
                shapes += Shape.Column(stackX - cx, -0.25f, stackZ - cz, 0.06f, level.height + 0.25f, Finish.PipeDrain)
            }
            val needs = cat.needs.joinToString(" · ") { when (it) { Need.Cold -> "cold"; Need.Hot -> "hot"; Need.Drain -> "drain" } }
            out += Item("pipes:${p.id}", "${cat.label} pipes", ItemKind.Pipe, needs.replaceFirstChar { it.uppercase() }, shapes)
        }
        return out
    }
}

/** Paints and floor finishes, shared by the scene and the Finish tab. Index 0 keeps the default. */
object Finishes {
    data class Swatch(val name: String, val argb: Long)

    val walls = listOf(
        Swatch("Chalk", 0xFFF2F2F0), Swatch("Fog", 0xFFD9DBD9), Swatch("Sage", 0xFFB9C2B0), Swatch("Sand", 0xFFDCCBB2),
        Swatch("Clay", 0xFFC98F74), Swatch("Dusk", 0xFF8E9BAA), Swatch("Olive", 0xFF7D7F5E), Swatch("Graphite", 0xFF3E3F42),
    )
    val floors = listOf(
        Swatch("Light oak", 0xFFC9A87E), Swatch("Dark oak", 0xFF7A5A3C), Swatch("Stone", 0xFFD6D3CC), Swatch("Concrete", 0xFF9C9B95),
    )
}
