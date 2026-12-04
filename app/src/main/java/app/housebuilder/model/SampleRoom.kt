package app.housebuilder.model

/**
 * The living room from the design canvas: 6 × 4 m, 2.75 m ceiling, cut-away front walls,
 * oak floor, a window on the back wall, sofa, coffee table, armchair, TV unit,
 * dining set and a plant.
 */
object SampleRoom {
    private const val W = 6f
    private const val D = 4f
    private const val H = 2.75f
    private const val T = 0.2f        // wall thickness
    private const val CUT = 0.9f      // height of the cut-away front walls

    private val x0 = -W / 2; private val x1 = W / 2
    private val z0 = -D / 2; private val z1 = D / 2

    fun livingRoom(): Room = Room(
        name = "Living room",
        width = W, depth = D, height = H,
        items = listOf(ground(), floor(), backWall(), leftWall(), frontWall(), rightWall(),
            rug(), sofa(), coffeeTable(), armchair(), tvUnit(), diningSet(), plant()),
    )

    private fun ground() = Item(
        "ground", "Ground", ItemKind.Decor, "",
        listOf(block(-15f, -0.27f, -15f, 15f, -0.25f, 15f, Finish.Ground)), selectable = false,
    )

    private fun floor() = Item(
        "floor", "Oak floor", ItemKind.Floor, "6.00 × 4.00 m",
        listOf(block(x0 - T, -0.25f, z0 - T, x1 + T, 0f, z1 + T, Finish.OakLight)),
    )

    // Back wall with a window opening (x 1.0–2.6, sill 0.85, head 2.35).
    private fun backWall(): Item {
        val wz0 = z0 - T; val wz1 = z0
        return Item(
            "wall_back", "Back wall", ItemKind.Wall, "6.40 × 2.75 m · window 1.60 m",
            listOf(
                block(x0 - T, 0f, wz0, 1.0f, H, wz1, Finish.Plaster),
                block(2.6f, 0f, wz0, x1 + T, H, wz1, Finish.Plaster),
                block(1.0f, 0f, wz0, 2.6f, 0.85f, wz1, Finish.Plaster),
                block(1.0f, 2.35f, wz0, 2.6f, H, wz1, Finish.Plaster),
            ),
        )
    }

    // Left wall with a window opening (z −1.0 to 0.6).
    private fun leftWall(): Item {
        val wx0 = x0 - T; val wx1 = x0
        return Item(
            "wall_left", "Left wall", ItemKind.Wall, "4.00 × 2.75 m · window 1.60 m",
            listOf(
                block(wx0, 0f, z0, wx1, H, -1.0f, Finish.Plaster),
                block(wx0, 0f, 0.6f, wx1, H, z1 + T, Finish.Plaster),
                block(wx0, 0f, -1.0f, wx1, 0.85f, 0.6f, Finish.Plaster),
                block(wx0, 2.35f, -1.0f, wx1, H, 0.6f, Finish.Plaster),
            ),
        )
    }

    // Front wall is cut low so the room can be seen; it has the door gap (x 1.4–2.3).
    private fun frontWall() = Item(
        "wall_front", "Front wall", ItemKind.Wall, "6.40 m · door 0.90 m",
        listOf(
            block(x0 - T, 0f, z1, 1.4f, CUT, z1 + T, Finish.Plaster),
            block(2.3f, 0f, z1, x1 + T, CUT, z1 + T, Finish.Plaster),
        ),
    )

    private fun rightWall() = Item(
        "wall_right", "Right wall", ItemKind.Wall, "4.00 × 2.75 m",
        listOf(block(x1, 0f, z0, x1 + T, CUT, z1, Finish.Plaster)),
    )

    private fun rug() = Item(
        "rug", "Rug", ItemKind.Decor, "2.70 × 2.00 m",
        listOf(block(-2.05f, 0f, -0.85f, 0.65f, 0.012f, 1.15f, Finish.Stone)),
    )

    // Sofa faces the TV: its back is towards the front (+z).
    private fun sofa(): Item {
        val sx0 = -1.8f; val sx1 = 0.4f; val sz0 = 0.9f; val sz1 = 1.85f
        val arm = 0.18f
        return Item(
            "sofa", "3-seat sofa", ItemKind.Furniture, "2.20 × 0.95 m",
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
            block(-1.6f, 0.08f, z0 + 0.04f, 0.2f, 0.5f, z0 + 0.46f, Finish.Plaster),
            block(-1.5f, 0f, z0 + 0.12f, 0.1f, 0.08f, z0 + 0.38f, Finish.Dark),
            block(-1.2f, 0.85f, z0 + 0.02f, -0.2f, 1.45f, z0 + 0.06f, Finish.Dark),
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
}
