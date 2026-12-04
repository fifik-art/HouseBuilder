package app.housebuilder.model

/**
 * The living room from the design canvas: 6 × 4 m, 2.75 m ceiling, cut-away front walls,
 * oak floor, a window on the back wall, sofa, coffee table, armchair, TV unit,
 * dining set and a plant. The sofa's size is a parameter so the Furnish tab can resize it,
 * and [withElectrics] adds ceiling pendants, sockets and switches for the Electrics tab.
 */
object SampleRoom {
    private const val W = 6f
    private const val D = 4f
    const val H = 2.75f
    private const val T = 0.2f        // wall thickness
    private const val CUT = 0.9f      // height of the cut-away front walls

    private const val X0 = -W / 2
    private const val X1 = W / 2
    private const val Z0 = -D / 2
    private const val Z1 = D / 2

    const val SOFA_MIN_WIDTH = 1.6f
    const val SOFA_MAX_WIDTH = 2.8f
    const val SOFA_MIN_DEPTH = 0.85f
    const val SOFA_MAX_DEPTH = 1.10f

    fun livingRoom(sofaWidth: Float = 2.2f, sofaDepth: Float = 0.95f, withElectrics: Boolean = false): Room {
        val items = mutableListOf(
            ground(), floor(), backWall(), leftWall(), frontWall(), rightWall(),
            rug(), sofa(sofaWidth, sofaDepth), coffeeTable(), armchair(), tvUnit(), diningSet(), plant(),
        )
        if (withElectrics) items += electrics()
        return Room(name = "Living room", width = W, depth = D, height = H, items = items)
    }

    fun seatsFor(width: Float): String = when {
        width < 2.0f -> "2-seat"
        width < 2.4f -> "3-seat"
        else -> "4-seat"
    }

    private fun ground() = Item(
        "ground", "Ground", ItemKind.Decor, "",
        listOf(block(-15f, -0.27f, -15f, 15f, -0.25f, 15f, Finish.Ground)), selectable = false,
    )

    private fun floor() = Item(
        "floor", "Floor", ItemKind.Floor, "6.00 × 4.00 m",
        listOf(block(X0 - T, -0.25f, Z0 - T, X1 + T, 0f, Z1 + T, Finish.OakLight)),
    )

    // Back wall with a window opening (x 1.0–2.6, sill 0.85, head 2.35).
    private fun backWall(): Item {
        val wz0 = Z0 - T; val wz1 = Z0
        return Item(
            "wall_back", "Back wall", ItemKind.Wall, "6.40 × 2.75 m · window 1.60 m",
            listOf(
                block(X0 - T, 0f, wz0, 1.0f, H, wz1, Finish.Plaster),
                block(2.6f, 0f, wz0, X1 + T, H, wz1, Finish.Plaster),
                block(1.0f, 0f, wz0, 2.6f, 0.85f, wz1, Finish.Plaster),
                block(1.0f, 2.35f, wz0, 2.6f, H, wz1, Finish.Plaster),
            ),
        )
    }

    // Left wall with a window opening (z −1.0 to 0.6).
    private fun leftWall(): Item {
        val wx0 = X0 - T; val wx1 = X0
        return Item(
            "wall_left", "Left wall", ItemKind.Wall, "4.00 × 2.75 m · window 1.60 m",
            listOf(
                block(wx0, 0f, Z0, wx1, H, -1.0f, Finish.Plaster),
                block(wx0, 0f, 0.6f, wx1, H, Z1 + T, Finish.Plaster),
                block(wx0, 0f, -1.0f, wx1, 0.85f, 0.6f, Finish.Plaster),
                block(wx0, 2.35f, -1.0f, wx1, H, 0.6f, Finish.Plaster),
            ),
        )
    }

    // Front wall is cut low so the room can be seen; it has the door gap (x 1.4–2.3).
    private fun frontWall() = Item(
        "wall_front", "Front wall", ItemKind.Wall, "6.40 m · door 0.90 m",
        listOf(
            block(X0 - T, 0f, Z1, 1.4f, CUT, Z1 + T, Finish.Plaster),
            block(2.3f, 0f, Z1, X1 + T, CUT, Z1 + T, Finish.Plaster),
        ),
    )

    private fun rightWall() = Item(
        "wall_right", "Right wall", ItemKind.Wall, "4.00 × 2.75 m",
        listOf(block(X1, 0f, Z0, X1 + T, CUT, Z1, Finish.Plaster)),
    )

    private fun rug() = Item(
        "rug", "Rug", ItemKind.Decor, "2.70 × 2.00 m",
        listOf(block(-2.05f, 0f, -0.85f, 0.65f, 0.012f, 1.15f, Finish.Stone)),
    )

    // Sofa faces the TV: its back is towards the front (+z). It grows to the right.
    private fun sofa(width: Float, depth: Float): Item {
        val sx0 = -1.8f; val sx1 = sx0 + width
        val sz1 = 1.85f; val sz0 = sz1 - depth
        val arm = 0.18f
        return Item(
            "sofa", "${seatsFor(width)} sofa", ItemKind.Furniture, "${m(width)} × ${m(depth)} m",
            listOf(
                block(sx0, 0.1f, sz0, sx1, 0.42f, sz1, Finish.Fabric),                 // base + seat
                block(sx0, 0.42f, sz1 - 0.24f, sx1, 0.84f, sz1, Finish.Fabric),       // back
                block(sx0, 0.42f, sz0, sx0 + arm, 0.62f, sz1 - 0.24f, Finish.Fabric), // arms
                block(sx1 - arm, 0.42f, sz0, sx1, 0.62f, sz1 - 0.24f, Finish.Fabric),
                block(sx0 + 0.05f, 0f, sz0 + 0.05f, sx0 + 0.1f, 0.1f, sz0 + 0.1f, Finish.Dark), // legs
                block(sx1 - 0.1f, 0f, sz0 + 0.05f, sx1 - 0.05f, 0.1f, sz0 + 0.1f, Finish.Dark),
                block(sx0 + 0.05f, 0f, sz1 - 0.1f, sx0 + 0.1f, 0.1f, sz1 - 0.05f, Finish.Dark),
                block(sx1 - 0.1f, 0f, sz1 - 0.1f, sx1 - 0.05f, 0.1f, sz1 - 0.05f, Finish.Dark),
            ),
        )
    }

    private fun coffeeTable() = Item(
        "coffee_table", "Coffee table", ItemKind.Furniture, "1.00 × 0.60 m",
        listOf(
            block(-1.2f, 0.36f, -0.25f, -0.2f, 0.4f, 0.35f, Finish.Plaster),
            block(-1.12f, 0f, -0.17f, -0.28f, 0.36f, 0.27f, Finish.Oak),
        ),
    )

    // Armchair by the left wall, facing into the room (+x).
    private fun armchair() = Item(
        "armchair", "Armchair", ItemKind.Furniture, "0.85 × 0.85 m",
        listOf(
            block(-2.85f, 0.1f, -0.45f, -2.0f, 0.42f, 0.4f, Finish.Fabric),
            block(-2.85f, 0.42f, -0.45f, -2.63f, 0.8f, 0.4f, Finish.Fabric),
            block(-2.85f, 0.42f, -0.45f, -2.0f, 0.62f, -0.29f, Finish.Fabric),
            block(-2.85f, 0.42f, 0.24f, -2.0f, 0.62f, 0.4f, Finish.Fabric),
            block(-2.8f, 0f, -0.4f, -2.05f, 0.1f, 0.35f, Finish.Dark),
        ),
    )

    private fun tvUnit() = Item(
        "tv_unit", "TV unit", ItemKind.Furniture, "1.80 × 0.42 m",
        listOf(
            block(-1.6f, 0.08f, Z0 + 0.04f, 0.2f, 0.5f, Z0 + 0.46f, Finish.Plaster),
            block(-1.5f, 0f, Z0 + 0.12f, 0.1f, 0.08f, Z0 + 0.38f, Finish.Dark),
            block(-1.2f, 0.85f, Z0 + 0.02f, -0.2f, 1.45f, Z0 + 0.06f, Finish.Dark),
        ),
    )

    private fun diningSet(): Item {
        val tx0 = 1.0f; val tx1 = 2.5f; val tz0 = -1.4f; val tz1 = -0.45f
        val legs = listOf(tx0 + 0.08f to tz0 + 0.08f, tx1 - 0.08f to tz0 + 0.08f, tx0 + 0.08f to tz1 - 0.08f, tx1 - 0.08f to tz1 - 0.08f)
            .map { (x, z) -> block(x - 0.025f, 0f, z - 0.025f, x + 0.025f, 0.72f, z + 0.025f, Finish.Oak) }
        val chairs = listOf(1.42f to tz0 - 0.28f, 2.08f to tz0 - 0.28f, 1.42f to tz1 + 0.28f, 2.08f to tz1 + 0.28f)
            .flatMap { (x, z) ->
                val back = if (z < tz0) z - 0.2f else z + 0.2f
                listOf(
                    block(x - 0.22f, 0.44f, z - 0.22f, x + 0.22f, 0.48f, z + 0.22f, Finish.Plaster),
                    block(x - 0.2f, 0.48f, back - 0.025f, x + 0.2f, 0.86f, back + 0.025f, Finish.Plaster),
                    block(x - 0.18f, 0f, z - 0.18f, x + 0.18f, 0.44f, z + 0.18f, Finish.Oak),
                )
            }
        return Item(
            "dining", "Dining table and chairs", ItemKind.Furniture, "1.50 × 0.95 m · 4 chairs",
            listOf(block(tx0, 0.72f, tz0, tx1, 0.76f, tz1, Finish.OakLight)) + legs + chairs,
        )
    }

    private fun plant() = Item(
        "plant", "Plant", ItemKind.Decor, "Ø 0.40 m · 1.10 m tall",
        listOf(
            Shape.Column(cx = -2.5f, baseY = 0f, cz = 1.5f, radius = 0.18f, height = 0.4f, finish = Finish.Plaster),
            Shape.Ball(cx = -2.5f, cy = 0.78f, cz = 1.5f, radius = 0.32f, finish = Finish.Leaf),
            Shape.Ball(cx = -2.35f, cy = 0.62f, cz = 1.4f, radius = 0.22f, finish = Finish.Leaf),
        ),
    )

    // ------------------------------------------------------------------ electrics

    /** Where each lamp's light comes from, for the night preview's point lights. */
    data class LampSpot(val itemId: String, val x: Float, val y: Float, val z: Float)

    val lampSpots = listOf(
        LampSpot("pendant_living", -0.7f, 1.62f, 0.05f),
        LampSpot("pendant_dining", 1.75f, 1.62f, -0.92f),
    )

    private fun pendant(id: String, label: String, x: Float, z: Float, r: Float) = Item(
        id, label, ItemKind.Light, "Hangs 1.0 m from the ceiling",
        listOf(
            block(x - 0.006f, 1.8f, z - 0.006f, x + 0.006f, H, z + 0.006f, Finish.Dark),
            Shape.Column(cx = x, baseY = H - 0.03f, cz = z, radius = 0.06f, height = 0.03f, finish = Finish.Plaster),
            Shape.Ball(cx = x, cy = 1.75f, cz = z, radius = r, finish = Finish.Lamp),
        ),
    )

    private fun socketOnBackWall(id: String, label: String, x: Float, y: Float, wide: Boolean) = Item(
        id, label, ItemKind.Point, "${m(y)} m from the floor",
        listOf(block(x - (if (wide) 0.08f else 0.045f), y - 0.045f, Z0, x + (if (wide) 0.08f else 0.045f), y + 0.045f, Z0 + 0.015f, Finish.Plaster)),
    )

    private fun electrics(): List<Item> = listOf(
        pendant("pendant_living", "Living room pendant", -0.7f, 0.05f, 0.2f),
        pendant("pendant_dining", "Dining pendant", 1.75f, -0.92f, 0.24f),
        socketOnBackWall("socket_tv", "Double socket, TV wall", 0.45f, 0.3f, wide = true),
        socketOnBackWall("socket_dining", "Double socket, dining wall", 2.75f, 0.3f, wide = true),
        socketOnBackWall("switch_dining", "Switch for the dining pendant", 0.75f, 1.1f, wide = false),
        Item(
            "switch_living", "Switch by the hall door", ItemKind.Point, "1.10 m high · controls the living room pendant",
            listOf(block(X0, 1.055f, 1.7f, X0 + 0.015f, 1.145f, 1.79f, Finish.Plaster)),
        ),
        Item(
            "socket_sofa", "Double socket, behind the armchair", ItemKind.Point, "0.30 m from the floor",
            listOf(block(X0, 0.255f, -0.08f, X0 + 0.015f, 0.345f, 0.08f, Finish.Plaster)),
        ),
    )
}
