package app.housebuilder.model

/**
 * The 3.40 × 2.80 m bathroom from the design: walk-in shower with a glass panel, toilet,
 * floating oak vanity with mirror, and a bathtub. With [plumbing] on, the fixtures give way
 * to their footprints and the pipework shows: cold and hot supply along the walls, drains
 * across the floor to the soil stack in the corner, and a marker at every connection point.
 */
object SampleBathroom {
    private const val W = 3.4f
    private const val D = 2.8f
    private const val H = 2.6f
    private const val T = 0.2f
    private const val X0 = -W / 2
    private const val X1 = W / 2
    private const val Z0 = -D / 2
    private const val Z1 = D / 2

    data class Point(val id: String, val label: String, val detail: String, val kind: Kind) {
        enum class Kind { Cold, Hot, Drain }
    }

    fun bathroom(plumbing: Boolean): Room {
        val items = mutableListOf(ground(), floor(), walls())
        items += if (plumbing) pipework() else fixtures()
        return Room(name = "Bathroom", width = W, depth = D, height = H, items = items)
    }

    private fun ground() = Item(
        "ground", "Ground", ItemKind.Decor, "",
        listOf(block(-15f, -0.27f, -15f, 15f, -0.25f, 15f, Finish.Ground)), selectable = false,
    )

    private fun floor() = Item(
        "floor", "Floor tiles", ItemKind.Floor, "${m(W)} × ${m(D)} m",
        listOf(block(X0 - T, -0.25f, Z0 - T, X1 + T, 0f, Z1 + T, Finish.Stone)),
    )

    private fun walls() = Item(
        "walls", "Walls", ItemKind.Wall, "Back and left walls 2.60 m high",
        listOf(
            block(X0 - T, 0f, Z0 - T, X1 + T, H, Z0, Finish.Plaster),   // back
            block(X0 - T, 0f, Z0, X0, H, Z1 + T, Finish.Plaster),       // left
            block(X0, 0f, Z1, X1 + T, 0.3f, Z1 + T, Finish.Plaster),    // front, cut low
            block(X1, 0f, Z0, X1 + T, 0.3f, Z1, Finish.Plaster),        // right, cut low
        ),
    )

    // ------------------------------------------------------------------ fixtures

    private fun fixtures(): List<Item> = listOf(
        Item(
            "shower", "Walk-in shower", ItemKind.Fixture, "1.00 × 1.00 m · glass panel",
            listOf(
                block(X0, 0f, Z0, X0 + 1.0f, 0.03f, Z0 + 1.0f, Finish.Ceramic),
                block(X0 + 0.2f, 0.03f, Z0 + 0.86f, X0 + 0.8f, 0.035f, Z0 + 0.9f, Finish.PipeDrain),
                block(X0 + 0.99f, 0.03f, Z0, X0 + 1.01f, 2.0f, Z0 + 1.0f, Finish.Glass),
                block(X0 + 0.49f, 2.05f, Z0, X0 + 0.51f, 2.07f, Z0 + 0.35f, Finish.Chrome),
                Shape.Column(cx = X0 + 0.5f, baseY = 1.98f, cz = Z0 + 0.35f, radius = 0.13f, height = 0.03f, finish = Finish.Chrome),
                block(X0 + 0.42f, 0.95f, Z0, X0 + 0.58f, 1.1f, Z0 + 0.06f, Finish.Chrome),
            ),
        ),
        Item(
            "toilet", "Toilet", ItemKind.Fixture, "0.40 × 0.66 m",
            listOf(
                block(-0.3f, 0.38f, Z0, 0.1f, 0.8f, Z0 + 0.18f, Finish.Ceramic),
                Shape.Column(cx = -0.1f, baseY = 0f, cz = Z0 + 0.42f, radius = 0.19f, height = 0.4f, finish = Finish.Ceramic),
                block(-0.28f, 0.4f, Z0 + 0.2f, 0.08f, 0.43f, Z0 + 0.64f, Finish.Plaster),
            ),
        ),
        Item(
            "vanity", "Basin and vanity", ItemKind.Fixture, "0.80 × 0.48 m · mirror above",
            listOf(
                block(0.6f, 0.3f, Z0, 1.4f, 0.62f, Z0 + 0.48f, Finish.OakLight),
                block(0.58f, 0.62f, Z0, 1.42f, 0.66f, Z0 + 0.5f, Finish.Plaster),
                block(0.76f, 0.66f, Z0 + 0.08f, 1.24f, 0.8f, Z0 + 0.44f, Finish.Ceramic),
                Shape.Column(cx = 1.0f, baseY = 0.8f, cz = Z0 + 0.05f, radius = 0.015f, height = 0.2f, finish = Finish.Chrome),
                block(0.65f, 1.05f, Z0, 1.35f, 1.8f, Z0 + 0.02f, Finish.Mirror),
            ),
        ),
        Item(
            "bathtub", "Bathtub", ItemKind.Fixture, "1.70 × 0.78 m",
            listOf(
                block(X0, 0f, -0.35f, X0 + 0.78f, 0.56f, 1.35f, Finish.Ceramic),
                block(X0 + 0.08f, 0.5f, -0.27f, X0 + 0.7f, 0.565f, 1.27f, Finish.Stone),
                block(X0 + 0.1f, 0.6f, 1.3f, X0 + 0.14f, 0.75f, 1.35f, Finish.Chrome),
            ),
        ),
    )

    // ------------------------------------------------------------------ plumbing layer

    val points = listOf(
        Point("p_shower", "Shower", "Mixer on the wall at 1.02 m · floor drain Ø 50 mm", Point.Kind.Hot),
        Point("p_toilet", "Toilet", "Cold on the wall at 0.20 m · drain Ø 110 mm", Point.Kind.Cold),
        Point("p_basin", "Basin", "Hot and cold at 0.55 m · drain Ø 40 mm", Point.Kind.Hot),
        Point("p_bath", "Bathtub", "Hot and cold at 0.62 m · floor drain Ø 50 mm", Point.Kind.Drain),
    )

    private fun pipeX(x0: Float, x1: Float, y: Float, z: Float, r: Float, f: Finish) = block(x0, y - r, z - r, x1, y + r, z + r, f)
    private fun pipeY(x: Float, y0: Float, y1: Float, z: Float, r: Float, f: Finish) = block(x - r, y0, z - r, x + r, y1, z + r, f)
    private fun pipeZ(x: Float, y: Float, z0: Float, z1: Float, r: Float, f: Finish) = block(x - r, y - r, z0, x + r, y + r, z1, f)
    private fun stub(x: Float, y: Float, f: Finish) = block(x - 0.035f, y - 0.035f, Z0, x + 0.035f, y + 0.035f, Z0 + 0.07f, f)

    private fun pipework(): List<Item> {
        val zw = Z0 + 0.03f
        val cold = 0.12f; val hot = 0.22f
        val footprints = Item(
            "footprints", "Fixture outlines", ItemKind.Decor, "", selectable = false,
            shapes = listOf(
                block(X0, 0f, Z0, X0 + 1.0f, 0.008f, Z0 + 1.0f, Finish.Plaster),
                block(-0.3f, 0f, Z0, 0.1f, 0.008f, Z0 + 0.66f, Finish.Plaster),
                block(0.6f, 0f, Z0, 1.4f, 0.008f, Z0 + 0.5f, Finish.Plaster),
                block(X0, 0f, -0.35f, X0 + 0.78f, 0.008f, 1.35f, Finish.Plaster),
            ),
        )
        val supply = Item(
            "supply", "Hot and cold supply", ItemKind.Pipe, "Along the back and left walls",
            listOf(
                pipeX(X0 + 0.03f, 1.3f, cold, zw, 0.018f, Finish.PipeCold),
                pipeX(X0 + 0.03f, 1.1f, hot, zw, 0.018f, Finish.PipeHot),
                pipeZ(X0 + 0.03f, cold, Z0, 1.1f, 0.018f, Finish.PipeCold),
                pipeZ(X0 + 0.03f, hot, Z0, 0.95f, 0.018f, Finish.PipeHot),
                // risers to the shower mixer, toilet and basin
                pipeY(X0 + 0.44f, hot, 1.02f, zw, 0.016f, Finish.PipeHot),
                pipeY(X0 + 0.56f, cold, 1.02f, zw, 0.016f, Finish.PipeCold),
                pipeY(0.02f, cold, 0.2f, zw, 0.016f, Finish.PipeCold),
                pipeY(0.88f, hot, 0.55f, zw, 0.016f, Finish.PipeHot),
                pipeY(1.12f, cold, 0.55f, zw, 0.016f, Finish.PipeCold),
                // connection stubs on the wall
                stub(X0 + 0.44f, 1.02f, Finish.PipeHot), stub(X0 + 0.56f, 1.02f, Finish.PipeCold),
                stub(0.02f, 0.2f, Finish.PipeCold), stub(0.88f, 0.55f, Finish.PipeHot), stub(1.12f, 0.55f, Finish.PipeCold),
            ),
        )
        val drains = Item(
            "drains", "Drains", ItemKind.Pipe, "To the soil stack in the corner · Ø 40–110 mm",
            listOf(
                block(X0 + 0.42f, 0f, Z0 + 0.8f, X0 + 0.58f, 0.012f, Z0 + 0.96f, Finish.PipeDrain),   // shower drain
                block(X0 + 0.3f, 0f, 0.95f, X0 + 0.46f, 0.012f, 1.11f, Finish.PipeDrain),            // bath drain
                pipeZ(X0 + 0.5f, 0.03f, Z0 + 0.06f, Z0 + 0.88f, 0.04f, Finish.PipeDrain),
                pipeZ(X0 + 0.38f, 0.03f, Z0 + 0.06f, 1.03f, 0.04f, Finish.PipeDrain),
                pipeX(X0 + 0.38f, X1 - 0.12f, 0.03f, Z0 + 0.06f, 0.045f, Finish.PipeDrain),
                stub(-0.1f, 0.18f, Finish.PipeDrain), stub(1.0f, 0.45f, Finish.PipeDrain),
                Shape.Column(cx = X1 - 0.12f, baseY = -0.25f, cz = Z0 + 0.08f, radius = 0.06f, height = H + 0.25f, finish = Finish.PipeDrain),
            ),
        )
        return listOf(footprints, supply, drains)
    }
}
