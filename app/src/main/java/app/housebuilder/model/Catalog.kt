package app.housebuilder.model

/**
 * Everything that can be placed in a room. Each piece is built from simple shapes in its own
 * local frame: origin at the centre of the footprint, width along x, depth along z, the back
 * of the piece towards −z, height from the floor (y = 0) up.
 */
enum class Category(val label: String) {
    Seating("Seating"), Tables("Tables"), Storage("Storage"), Beds("Beds"), Kitchen("Kitchen"),
    Bathroom("Bathroom"), Lighting("Lighting"), Decor("Decor"), Stairs("Stairs"),
}

enum class Need { Cold, Hot, Drain }

class CatalogItem(
    val id: String,
    val label: String,
    val category: Category,
    val width: Float,
    val depth: Float,
    val widthRange: ClosedFloatingPointRange<Float> = width..width,
    val depthRange: ClosedFloatingPointRange<Float> = depth..depth,
    val needs: Set<Need> = emptySet(),
    /** Lights: where the light comes from, in local coordinates (y measured from the floor). */
    val lightAt: ((w: Float, d: Float, ceiling: Float) -> Triple<Float, Float, Float>)? = null,
    val build: (w: Float, d: Float, ceiling: Float) -> List<Shape>,
) {
    val resizable: Boolean get() = widthRange.start < widthRange.endInclusive || depthRange.start < depthRange.endInclusive
    val isLight: Boolean get() = lightAt != null
}

private fun b(x0: Float, y0: Float, z0: Float, x1: Float, y1: Float, z1: Float, f: Finish) = block(x0, y0, z0, x1, y1, z1, f)

object Catalog {

    private fun sofa(w: Float, d: Float): List<Shape> {
        val x0 = -w / 2; val x1 = w / 2; val z0 = -d / 2; val z1 = d / 2
        val arm = 0.18f
        return listOf(
            b(x0, 0.1f, z0, x1, 0.42f, z1, Finish.Fabric),
            b(x0, 0.42f, z0, x1, 0.84f, z0 + 0.24f, Finish.Fabric),
            b(x0, 0.42f, z0 + 0.24f, x0 + arm, 0.62f, z1, Finish.Fabric),
            b(x1 - arm, 0.42f, z0 + 0.24f, x1, 0.62f, z1, Finish.Fabric),
            b(x0 + 0.05f, 0f, z0 + 0.05f, x0 + 0.1f, 0.1f, z0 + 0.1f, Finish.Dark),
            b(x1 - 0.1f, 0f, z0 + 0.05f, x1 - 0.05f, 0.1f, z0 + 0.1f, Finish.Dark),
            b(x0 + 0.05f, 0f, z1 - 0.1f, x0 + 0.1f, 0.1f, z1 - 0.05f, Finish.Dark),
            b(x1 - 0.1f, 0f, z1 - 0.1f, x1 - 0.05f, 0.1f, z1 - 0.05f, Finish.Dark),
        )
    }

    private fun legs(w: Float, d: Float, h: Float, inset: Float, r: Float, f: Finish): List<Shape> =
        listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f).map { (sx, sz) ->
            val cx = sx * (w / 2 - inset); val cz = sz * (d / 2 - inset)
            b(cx - r, 0f, cz - r, cx + r, h, cz + r, f)
        }

    private fun chair(cx: Float, cz: Float, backTowardsMinusZ: Boolean): List<Shape> {
        val back = if (backTowardsMinusZ) cz - 0.2f else cz + 0.2f
        return listOf(
            b(cx - 0.22f, 0.44f, cz - 0.22f, cx + 0.22f, 0.48f, cz + 0.22f, Finish.Plaster),
            b(cx - 0.2f, 0.48f, back - 0.025f, cx + 0.2f, 0.86f, back + 0.025f, Finish.Plaster),
            b(cx - 0.18f, 0f, cz - 0.18f, cx + 0.18f, 0.44f, cz + 0.18f, Finish.Oak),
        )
    }

    val items: List<CatalogItem> = listOf(
        // ---------------------------------------------------------------- seating
        CatalogItem("sofa", "Sofa", Category.Seating, 2.2f, 0.95f, 1.6f..2.8f, 0.85f..1.1f) { w, d, _ -> sofa(w, d) },
        CatalogItem("armchair", "Armchair", Category.Seating, 0.85f, 0.85f, 0.7f..1.0f, 0.75f..1.0f) { w, d, _ -> sofa(w, d) },
        CatalogItem("bench", "Oak bench", Category.Seating, 1.6f, 0.4f, 1.0f..2.4f) { w, d, _ ->
            listOf(b(-w / 2, 0.4f, -d / 2, w / 2, 0.45f, d / 2, Finish.OakLight)) +
                listOf(-1f, 1f).map { s -> b(s * (w / 2 - 0.1f) - 0.03f, 0f, -d / 2 + 0.04f, s * (w / 2 - 0.1f) + 0.03f, 0.4f, d / 2 - 0.04f, Finish.OakLight) }
        },
        // ---------------------------------------------------------------- tables
        CatalogItem("coffee_table", "Coffee table", Category.Tables, 1.0f, 0.6f, 0.6f..1.4f, 0.5f..0.9f) { w, d, _ ->
            listOf(b(-w / 2, 0.36f, -d / 2, w / 2, 0.4f, d / 2, Finish.Plaster)) + legs(w, d, 0.36f, 0.06f, 0.02f, Finish.Oak)
        },
        CatalogItem("dining", "Dining table, 4 chairs", Category.Tables, 1.5f, 1.55f, 1.2f..2.4f) { w, d, _ ->
            val td = 0.95f
            listOf(b(-w / 2, 0.72f, -td / 2, w / 2, 0.76f, td / 2, Finish.OakLight)) +
                legs(w, td, 0.72f, 0.08f, 0.025f, Finish.Oak) +
                listOf(-w * 0.22f, w * 0.22f).flatMap { cx -> chair(cx, -td / 2 - 0.08f, true) + chair(cx, td / 2 + 0.08f, false) }
        },
        CatalogItem("desk", "Desk", Category.Tables, 1.4f, 0.7f, 1.0f..2.0f, 0.6f..0.8f) { w, d, _ ->
            listOf(b(-w / 2, 0.72f, -d / 2, w / 2, 0.75f, d / 2, Finish.Plaster)) + legs(w, d, 0.72f, 0.04f, 0.02f, Finish.Dark) +
                chair(0f, d / 2 + 0.1f, false)
        },
        // ---------------------------------------------------------------- storage
        CatalogItem("tv_unit", "TV unit", Category.Storage, 1.8f, 0.42f, 1.2f..2.4f) { w, d, _ ->
            listOf(
                b(-w / 2, 0.08f, -d / 2, w / 2, 0.5f, d / 2, Finish.Plaster),
                b(-w / 2 + 0.1f, 0f, -d / 2 + 0.08f, w / 2 - 0.1f, 0.08f, d / 2 - 0.08f, Finish.Dark),
                b(-w * 0.28f, 0.85f, -d / 2 - 0.02f, w * 0.28f, 1.45f, -d / 2 + 0.02f, Finish.Dark),
            )
        },
        CatalogItem("wardrobe", "Wardrobe", Category.Storage, 1.2f, 0.6f, 0.8f..2.4f) { w, d, _ ->
            listOf(b(-w / 2, 0f, -d / 2, w / 2, 2.2f, d / 2, Finish.Plaster), b(-0.006f, 0.05f, d / 2 - 0.004f, 0.006f, 2.15f, d / 2 + 0.002f, Finish.Stone))
        },
        CatalogItem("bookshelf", "Bookshelf", Category.Storage, 0.9f, 0.35f, 0.6f..1.8f) { w, d, _ ->
            listOf(b(-w / 2, 0f, -d / 2, w / 2, 2.0f, -d / 2 + 0.03f, Finish.OakLight)) +
                (0..5).map { i -> b(-w / 2, i * 0.39f, -d / 2, w / 2, i * 0.39f + 0.03f, d / 2, Finish.OakLight) } +
                listOf(-1f, 1f).map { s -> b(s * w / 2 - 0.015f, 0f, -d / 2, s * w / 2 + 0.015f, 2.0f, d / 2, Finish.OakLight) }
        },
        // ---------------------------------------------------------------- beds
        CatalogItem("bed_double", "Double bed", Category.Beds, 1.6f, 2.1f, 1.4f..2.0f) { w, d, _ ->
            listOf(
                b(-w / 2, 0f, -d / 2, w / 2, 0.28f, d / 2, Finish.OakLight),
                b(-w / 2 + 0.03f, 0.28f, -d / 2 + 0.05f, w / 2 - 0.03f, 0.48f, d / 2 - 0.03f, Finish.Plaster),
                b(-w / 2, 0.44f, -d / 2 + d * 0.38f, w / 2, 0.54f, d / 2, Finish.Fabric),
                b(-w / 2 + 0.12f, 0.48f, -d / 2 + 0.1f, -0.04f, 0.62f, -d / 2 + 0.45f, Finish.Plaster),
                b(0.04f, 0.48f, -d / 2 + 0.1f, w / 2 - 0.12f, 0.62f, -d / 2 + 0.45f, Finish.Plaster),
                b(-w / 2 - 0.02f, 0f, -d / 2, w / 2 + 0.02f, 1.0f, -d / 2 + 0.06f, Finish.OakLight),
            )
        },
        CatalogItem("bed_single", "Single bed", Category.Beds, 0.9f, 2.0f, 0.8f..1.2f) { w, d, _ ->
            listOf(
                b(-w / 2, 0f, -d / 2, w / 2, 0.28f, d / 2, Finish.OakLight),
                b(-w / 2 + 0.03f, 0.28f, -d / 2 + 0.05f, w / 2 - 0.03f, 0.48f, d / 2 - 0.03f, Finish.Plaster),
                b(-w / 2, 0.44f, -d / 2 + d * 0.38f, w / 2, 0.54f, d / 2, Finish.Fabric),
                b(-w / 2 + 0.1f, 0.48f, -d / 2 + 0.1f, w / 2 - 0.1f, 0.62f, -d / 2 + 0.42f, Finish.Plaster),
                b(-w / 2 - 0.02f, 0f, -d / 2, w / 2 + 0.02f, 0.9f, -d / 2 + 0.06f, Finish.OakLight),
            )
        },
        // ---------------------------------------------------------------- kitchen
        CatalogItem("counter", "Kitchen counter", Category.Kitchen, 2.4f, 0.62f, 1.2f..4.2f, needs = setOf(Need.Cold, Need.Hot, Need.Drain)) { w, d, _ ->
            listOf(b(-w / 2, 0f, -d / 2, w / 2, 0.88f, d / 2, Finish.Stone), b(-w / 2, 0.88f, -d / 2, w / 2, 0.92f, d / 2 + 0.02f, Finish.Plaster)) +
                (1 until (w / 0.6f).toInt()).map { i -> val x = -w / 2 + i * 0.6f; b(x - 0.003f, 0.05f, d / 2, x + 0.003f, 0.84f, d / 2 + 0.006f, Finish.Plaster) }
        },
        CatalogItem("island", "Kitchen island", Category.Kitchen, 2.0f, 0.9f, 1.2f..3.0f, 0.8f..1.2f) { w, d, _ ->
            listOf(b(-w / 2, 0f, -d / 2, w / 2, 0.88f, d / 2, Finish.Stone), b(-w / 2 - 0.1f, 0.88f, -d / 2 - 0.05f, w / 2 + 0.1f, 0.93f, d / 2 + 0.2f, Finish.Plaster))
        },
        CatalogItem("fridge", "Fridge", Category.Kitchen, 0.6f, 0.65f, 0.6f..0.9f) { w, d, _ ->
            listOf(b(-w / 2, 0f, -d / 2, w / 2, 1.85f, d / 2, Finish.Plaster), b(w / 2 - 0.08f, 0.9f, d / 2, w / 2 - 0.05f, 1.4f, d / 2 + 0.03f, Finish.Chrome))
        },
        // ---------------------------------------------------------------- bathroom
        CatalogItem("toilet", "Toilet", Category.Bathroom, 0.4f, 0.66f, needs = setOf(Need.Cold, Need.Drain)) { w, d, _ ->
            listOf(
                b(-w / 2, 0.38f, -d / 2, w / 2, 0.8f, -d / 2 + 0.18f, Finish.Ceramic),
                Shape.Column(0f, 0f, 0.06f, 0.19f, 0.4f, Finish.Ceramic),
                b(-0.18f, 0.4f, -d / 2 + 0.2f, 0.18f, 0.43f, d / 2 - 0.02f, Finish.Plaster),
            )
        },
        CatalogItem("vanity", "Basin and vanity", Category.Bathroom, 0.8f, 0.48f, 0.6f..1.4f, needs = setOf(Need.Cold, Need.Hot, Need.Drain)) { w, d, _ ->
            listOf(
                b(-w / 2, 0.3f, -d / 2, w / 2, 0.62f, d / 2, Finish.OakLight),
                b(-w / 2 - 0.02f, 0.62f, -d / 2, w / 2 + 0.02f, 0.66f, d / 2 + 0.02f, Finish.Plaster),
                b(-0.24f, 0.66f, -d / 2 + 0.08f, 0.24f, 0.8f, d / 2 - 0.04f, Finish.Ceramic),
                Shape.Column(0f, 0.8f, -d / 2 + 0.05f, 0.015f, 0.2f, Finish.Chrome),
                b(-w / 2 + 0.05f, 1.05f, -d / 2 - 0.01f, w / 2 - 0.05f, 1.8f, -d / 2 + 0.01f, Finish.Mirror),
            )
        },
        CatalogItem("shower", "Walk-in shower", Category.Bathroom, 1.0f, 1.0f, 0.8f..1.6f, 0.8f..1.2f, needs = setOf(Need.Cold, Need.Hot, Need.Drain)) { w, d, _ ->
            listOf(
                b(-w / 2, 0f, -d / 2, w / 2, 0.03f, d / 2, Finish.Ceramic),
                b(-w / 2 + 0.2f, 0.03f, d / 2 - 0.14f, w / 2 - 0.2f, 0.035f, d / 2 - 0.1f, Finish.PipeDrain),
                b(w / 2 - 0.01f, 0.03f, -d / 2, w / 2 + 0.01f, 2.0f, d / 2, Finish.Glass),
                b(-0.01f, 2.05f, -d / 2, 0.01f, 2.07f, -d / 2 + 0.35f, Finish.Chrome),
                Shape.Column(0f, 1.98f, -d / 2 + 0.35f, 0.13f, 0.03f, Finish.Chrome),
                b(-0.08f, 0.95f, -d / 2, 0.08f, 1.1f, -d / 2 + 0.06f, Finish.Chrome),
            )
        },
        CatalogItem("bathtub", "Bathtub", Category.Bathroom, 1.7f, 0.78f, 1.5f..1.9f, 0.7f..0.9f, needs = setOf(Need.Cold, Need.Hot, Need.Drain)) { w, d, _ ->
            listOf(
                b(-w / 2, 0f, -d / 2, w / 2, 0.56f, d / 2, Finish.Ceramic),
                b(-w / 2 + 0.08f, 0.5f, -d / 2 + 0.08f, w / 2 - 0.08f, 0.565f, d / 2 - 0.08f, Finish.Stone),
            )
        },
        CatalogItem("washer", "Washing machine", Category.Bathroom, 0.6f, 0.6f, needs = setOf(Need.Cold, Need.Drain)) { w, d, _ ->
            listOf(b(-w / 2, 0f, -d / 2, w / 2, 0.85f, d / 2, Finish.Plaster), b(-0.18f, 0.22f, d / 2, 0.18f, 0.58f, d / 2 + 0.02f, Finish.Mirror))
        },
        // ---------------------------------------------------------------- lighting
        CatalogItem(
            "pendant", "Pendant lamp", Category.Lighting, 0.4f, 0.4f, 0.3f..0.6f,
            lightAt = { _, _, ceiling -> Triple(0f, ceiling - 1.15f, 0f) },
        ) { w, _, ceiling ->
            listOf(
                b(-0.006f, ceiling - 0.95f, -0.006f, 0.006f, ceiling, 0.006f, Finish.Dark),
                Shape.Column(0f, ceiling - 0.03f, 0f, 0.06f, 0.03f, Finish.Plaster),
                Shape.Ball(0f, ceiling - 1.0f, 0f, w / 2, Finish.Lamp),
            )
        },
        CatalogItem(
            "floor_lamp", "Floor lamp", Category.Lighting, 0.4f, 0.4f,
            lightAt = { _, _, _ -> Triple(0f, 1.45f, 0f) },
        ) { _, _, _ ->
            listOf(
                Shape.Column(0f, 0f, 0f, 0.16f, 0.03f, Finish.Dark),
                Shape.Column(0f, 0f, 0f, 0.012f, 1.45f, Finish.Dark),
                Shape.Column(0f, 1.3f, 0f, 0.2f, 0.3f, Finish.Lamp),
            )
        },
        // ---------------------------------------------------------------- decor
        CatalogItem("plant", "Plant", Category.Decor, 0.5f, 0.5f) { _, _, _ ->
            listOf(
                Shape.Column(0f, 0f, 0f, 0.18f, 0.4f, Finish.Plaster),
                Shape.Ball(0f, 0.78f, 0f, 0.3f, Finish.Leaf),
                Shape.Ball(0.12f, 0.62f, -0.08f, 0.2f, Finish.Leaf),
            )
        },
        CatalogItem("rug", "Rug", Category.Decor, 2.4f, 1.7f, 1.2f..3.6f, 0.8f..3.0f) { w, d, _ ->
            listOf(b(-w / 2, 0f, -d / 2, w / 2, 0.012f, d / 2, Finish.Stone))
        },
        // ---------------------------------------------------------------- stairs
        CatalogItem("stairs", "Straight stairs", Category.Stairs, 1.1f, 3.9f, 0.8f..1.4f, 3.0f..4.8f) { w, d, ceiling ->
            val steps = 16
            val rise = (ceiling + 0.2f) / steps
            val run = d / steps
            (0 until steps).map { i ->
                // rises from the front (+z) to the back (−z)
                b(-w / 2, 0f, d / 2 - (i + 1) * run, w / 2, (i + 1) * rise, d / 2 - i * run, Finish.OakLight)
            } + b(w / 2, 0f, -d / 2, w / 2 + 0.03f, ceiling + 1.1f, d / 2, Finish.Glass)
        },
    )

    private val byId = items.associateBy { it.id }
    fun item(id: String): CatalogItem? = byId[id]
}

/** Rotates a local shape by quarter turns clockwise (seen from above) and moves it to (x, z). */
fun Shape.placed(turns: Int, x: Float, z: Float, y: Float = 0f): Shape {
    val t = ((turns % 4) + 4) % 4
    fun rot(px: Float, pz: Float): Pair<Float, Float> = when (t) {
        1 -> -pz to px
        2 -> -px to -pz
        3 -> pz to -px
        else -> px to pz
    }
    return when (this) {
        is Shape.Block -> {
            val (rx, rz) = rot(cx, cz)
            val swap = t % 2 == 1
            copy(cx = rx + x, cy = cy + y, cz = rz + z, sx = if (swap) sz else sx, sz = if (swap) sx else sz)
        }
        is Shape.Column -> { val (rx, rz) = rot(cx, cz); copy(cx = rx + x, baseY = baseY + y, cz = rz + z) }
        is Shape.Ball -> { val (rx, rz) = rot(cx, cz); copy(cx = rx + x, cy = cy + y, cz = rz + z) }
    }
}
