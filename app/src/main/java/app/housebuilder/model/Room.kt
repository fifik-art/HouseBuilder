package app.housebuilder.model

/**
 * A room is a list of selectable [Item]s, each built from simple [Shape]s.
 *
 * Coordinates are metres. SceneView/Filament is Y-up: x runs along the room's width,
 * y is height above the finished floor, z runs from the back wall (negative, north) to the
 * front (positive, south, towards the default camera).
 */
enum class Finish {
    Plaster, Oak, OakLight, Fabric, Stone, Dark, Leaf, Ground,
    Ceramic, Chrome, Glass, Mirror, PipeCold, PipeHot, PipeDrain,
    /** A lamp shade: plaster when off, warm glow when the lamp is on. */
    Lamp,
}

enum class ItemKind { Floor, Wall, Opening, Furniture, Decor, Fixture, Light, Point, Pipe }

sealed interface Shape {
    val finish: Finish

    /** Axis-aligned box given by its centre and full size. */
    data class Block(
        val cx: Float, val cy: Float, val cz: Float,
        val sx: Float, val sy: Float, val sz: Float,
        override val finish: Finish,
    ) : Shape

    /** Upright cylinder standing on [baseY]. */
    data class Column(
        val cx: Float, val baseY: Float, val cz: Float,
        val radius: Float, val height: Float,
        override val finish: Finish,
    ) : Shape

    data class Ball(
        val cx: Float, val cy: Float, val cz: Float,
        val radius: Float,
        override val finish: Finish,
    ) : Shape
}

data class Item(
    val id: String,
    val label: String,
    val kind: ItemKind,
    /** Shown in the selection sheet, e.g. "2.20 × 0.95 m". */
    val sizeLabel: String,
    val shapes: List<Shape>,
    val selectable: Boolean = true,
    /** Paint or floor colour chosen by the user (ARGB); null keeps the shape's own finish. */
    val tint: Long? = null,
)

data class Room(
    val name: String,
    val width: Float,
    val depth: Float,
    val height: Float,
    val items: List<Item>,
) {
    val areaLabel: String get() = "%.0f m²".format(width * depth)
    fun item(id: String?): Item? = items.firstOrNull { it.id == id }
}

/** Builds boxes from min/max corners, which reads better than centre + size for walls. */
fun block(x0: Float, y0: Float, z0: Float, x1: Float, y1: Float, z1: Float, finish: Finish) = Shape.Block(
    cx = (x0 + x1) / 2f, cy = (y0 + y1) / 2f, cz = (z0 + z1) / 2f,
    sx = kotlin.math.abs(x1 - x0), sy = kotlin.math.abs(y1 - y0), sz = kotlin.math.abs(z1 - z0),
    finish = finish,
)

/** Metres with two decimals, the way the designs show every measurement. */
fun m(v: Float): String = "%.2f".format(v)
