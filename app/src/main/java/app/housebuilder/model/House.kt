package app.housebuilder.model

import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * The editable house, saved as JSON. Everything the user makes lives here; the 3D scene is
 * generated from it (see [HouseGeometry]).
 *
 * Plan coordinates are metres on the floor: x to the right, z towards the front of the house
 * (south). A room's footprint starts at its (x, z) corner.
 */
@Serializable
data class House(
    val id: String = newId(),
    val name: String,
    val levels: List<Level>,
    val latitude: Double = Sun.BRATISLAVA_LATITUDE,
    /** Which way the front of the house (+z) faces, in degrees from north. 180 = south. */
    val frontFacing: Double = 180.0,
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val area: Float get() = levels.sumOf { l -> l.rooms.sumOf { it.area.toDouble() } }.toFloat()
    fun level(id: String?): Level = levels.firstOrNull { it.id == id } ?: levels.first()
    fun withLevel(level: Level): House = copy(levels = levels.map { if (it.id == level.id) level else it })
}

@Serializable
data class Level(
    val id: String = newId(),
    val name: String,
    val height: Float = 2.75f,
    val rooms: List<RoomPlan> = emptyList(),
    val furniture: List<Placed> = emptyList(),
) {
    fun room(id: String?): RoomPlan? = rooms.firstOrNull { it.id == id }
    fun piece(id: String?): Placed? = furniture.firstOrNull { it.id == id }
    fun withRoom(room: RoomPlan) = copy(rooms = rooms.map { if (it.id == room.id) room else it })
    fun withPiece(piece: Placed) = copy(furniture = furniture.map { if (it.id == piece.id) piece else it })
}

@Serializable
enum class RoomShape { Rect, L }

@Serializable
data class RoomPlan(
    val id: String = newId(),
    val name: String,
    val x: Float,
    val z: Float,
    val width: Float,
    val depth: Float,
    val shape: RoomShape = RoomShape.Rect,
    /** L-shape: the notch is cut from the front-right corner. */
    val notchWidth: Float = 0f,
    val notchDepth: Float = 0f,
    val wallPaint: Int = 0,
    val floorFinish: Int = 0,
    val openings: List<Opening> = emptyList(),
) {
    val area: Float get() = width * depth - if (shape == RoomShape.L) notchWidth * notchDepth else 0f
    fun opening(id: String?): Opening? = openings.firstOrNull { it.id == id }
    fun withOpening(o: Opening) = copy(openings = openings.map { if (it.id == o.id) o else it })

    /**
     * Footprint corners, counter-clockwise when seen from above with z towards the viewer:
     * walking from one corner to the next, the room is on the left.
     */
    fun corners(): List<Pair<Float, Float>> {
        val x0 = x; val z0 = z; val x1 = x + width; val z1 = z + depth
        return if (shape == RoomShape.Rect || notchWidth <= 0f || notchDepth <= 0f) {
            listOf(x0 to z0, x0 to z1, x1 to z1, x1 to z0)
        } else {
            val nx = x1 - notchWidth; val nz = z1 - notchDepth
            listOf(x0 to z0, x0 to z1, nx to z1, nx to nz, x1 to nz, x1 to z0)
        }
    }

    /** Wall edges in the same order as [corners]. */
    fun edges(): List<Edge> {
        val c = corners()
        return c.indices.map { i -> Edge(i, c[i], c[(i + 1) % c.size]) }
    }
}

data class Edge(val index: Int, val a: Pair<Float, Float>, val b: Pair<Float, Float>) {
    val length: Float get() = kotlin.math.abs(b.first - a.first) + kotlin.math.abs(b.second - a.second)
    val alongX: Boolean get() = a.second == b.second
    /** Outward normal as whole numbers (the room is on the left when walking a → b). */
    val outward: Pair<Int, Int>
        get() {
            val dx = kotlin.math.sign(b.first - a.first).toInt(); val dz = kotlin.math.sign(b.second - a.second).toInt()
            return -dz to dx
        }
    /** Human name from the outward direction, with the front of the house facing south. */
    val label: String
        get() = when (outward) {
            0 to -1 -> "Back wall"
            0 to 1 -> "Front wall"
            -1 to 0 -> "Left wall"
            else -> "Right wall"
        }
}

@Serializable
enum class OpeningType { Door, Window }

@Serializable
data class Opening(
    val id: String = newId(),
    val edge: Int,
    val type: OpeningType,
    /** Distance from the edge's start corner to the near side of the opening. */
    val offset: Float,
    val width: Float,
    val sill: Float,
    val head: Float,
)

@Serializable
data class Placed(
    val id: String = newId(),
    val catalogId: String,
    /** Centre of the footprint on the plan. */
    val x: Float,
    val z: Float,
    /** Quarter turns clockwise seen from above: 0..3. */
    val turns: Int = 0,
    val width: Float,
    val depth: Float,
    /** For lights: switched on in the night preview. */
    val on: Boolean = true,
)

fun newId(): String = UUID.randomUUID().toString().take(8)

/** Window height presets from the design (sill, head) in metres. */
enum class WindowPreset(val label: String, val sill: Float, val head: Float) {
    Standard("Standard", 0.9f, 2.1f),
    ToFloor("To floor", 0.0f, 2.1f),
    Full("Full height", 0.0f, 2.7f),
    High("High", 1.6f, 2.4f),
}
