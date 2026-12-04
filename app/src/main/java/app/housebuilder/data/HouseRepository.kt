package app.housebuilder.data

import android.content.Context
import app.housebuilder.model.House
import app.housebuilder.model.Level
import app.housebuilder.model.Opening
import app.housebuilder.model.OpeningType
import app.housebuilder.model.Placed
import app.housebuilder.model.RoomPlan
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Houses are saved as one JSON file each in the app's private storage. Writes go to a
 * temporary file first and are then renamed, so a crash never leaves a half-written house.
 */
class HouseRepository(context: Context) {
    private val dir = File(context.filesDir, "houses").apply { mkdirs() }
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = false }

    fun list(): List<House> {
        if (dir.listFiles()?.isEmpty() != false && !File(dir, ".seeded").exists()) {
            Samples.all().forEach { save(it) }
            File(dir, ".seeded").writeText("1")
        }
        return dir.listFiles { f -> f.extension == "json" }.orEmpty()
            .mapNotNull { f -> runCatching { json.decodeFromString(House.serializer(), f.readText()) }.getOrNull() }
            .sortedByDescending { it.updatedAt }
    }

    fun get(id: String): House? =
        File(dir, "$id.json").takeIf { it.exists() }?.let { runCatching { json.decodeFromString(House.serializer(), it.readText()) }.getOrNull() }

    fun save(house: House) {
        val tmp = File(dir, "${house.id}.json.tmp")
        tmp.writeText(json.encodeToString(House.serializer(), house))
        tmp.renameTo(File(dir, "${house.id}.json"))
    }

    fun delete(id: String) {
        File(dir, "$id.json").delete()
    }
}

/** The houses from the designs, so the app opens on something real. */
object Samples {
    fun all() = listOf(maple(), studio())

    fun newHouse(name: String) = House(
        name = name,
        levels = listOf(
            Level(
                name = "Ground floor",
                rooms = listOf(
                    RoomPlan(
                        name = "Living room", x = 0f, z = 0f, width = 5f, depth = 4f,
                        openings = listOf(Opening(edge = 1, type = OpeningType.Door, offset = 2f, width = 0.9f, sill = 0f, head = 2.1f)),
                    ),
                ),
            ),
        ),
    )

    private fun door(edge: Int, offset: Float, width: Float = 0.9f) = Opening(edge = edge, type = OpeningType.Door, offset = offset, width = width, sill = 0f, head = 2.1f)
    private fun window(edge: Int, offset: Float, width: Float, sill: Float = 0.85f, head: Float = 2.35f) =
        Opening(edge = edge, type = OpeningType.Window, offset = offset, width = width, sill = sill, head = head)

    private fun maple(): House {
        // Edges of a rectangle: 0 left, 1 front, 2 right, 3 back (see RoomPlan.corners).
        val ground = Level(
            name = "Ground floor",
            rooms = listOf(
                RoomPlan(
                    name = "Living room", x = 0f, z = 0f, width = 6f, depth = 4f,
                    openings = listOf(window(3, 0.4f, 1.6f), window(0, 1.0f, 1.6f), door(1, 4.4f), door(2, 0.6f)),
                ),
                RoomPlan(
                    name = "Kitchen", x = 6f, z = 0f, width = 3.5f, depth = 4f, floorFinish = 2,
                    openings = listOf(door(0, 2.5f), window(3, 1.1f, 1.8f, sill = 1.0f, head = 2.1f), door(2, 0.6f)),
                ),
                RoomPlan(
                    name = "Hall", x = 9.5f, z = 0f, width = 2f, depth = 4f,
                    openings = listOf(door(0, 2.5f), door(1, 0.55f)),
                ),
            ),
            furniture = listOf(
                Placed(catalogId = "rug", x = 2.3f, z = 2.15f, width = 2.7f, depth = 2.0f),
                Placed(catalogId = "sofa", x = 2.3f, z = 3.375f, turns = 2, width = 2.2f, depth = 0.95f),
                Placed(catalogId = "coffee_table", x = 2.3f, z = 2.05f, width = 1.0f, depth = 0.6f),
                Placed(catalogId = "armchair", x = 0.6f, z = 1.975f, turns = 3, width = 0.85f, depth = 0.85f),
                Placed(catalogId = "tv_unit", x = 2.3f, z = 0.38f, width = 1.8f, depth = 0.42f),
                Placed(catalogId = "dining", x = 4.75f, z = 1.1f, width = 1.5f, depth = 1.55f),
                Placed(catalogId = "plant", x = 0.5f, z = 3.5f, width = 0.5f, depth = 0.5f),
                Placed(catalogId = "pendant", x = 2.3f, z = 2.05f, width = 0.4f, depth = 0.4f),
                Placed(catalogId = "pendant", x = 4.75f, z = 1.1f, width = 0.5f, depth = 0.5f),
                Placed(catalogId = "counter", x = 7.45f, z = 0.46f, width = 2.6f, depth = 0.62f),
                Placed(catalogId = "fridge", x = 9.05f, z = 0.48f, width = 0.6f, depth = 0.65f),
                Placed(catalogId = "island", x = 7.6f, z = 2.2f, width = 2.0f, depth = 0.9f),
                Placed(catalogId = "stairs", x = 10.5f, z = 2.0f, width = 1.0f, depth = 3.6f),
            ),
        )
        val upper = Level(
            name = "Level 1",
            rooms = listOf(
                RoomPlan(
                    name = "Bedroom", x = 0f, z = 0f, width = 4.5f, depth = 4f, wallPaint = 2,
                    openings = listOf(window(3, 1.4f, 1.6f), door(2, 1.6f, 0.8f)),
                ),
                RoomPlan(
                    name = "Bathroom", x = 4.5f, z = 0f, width = 3.4f, depth = 2.8f, floorFinish = 2,
                    openings = listOf(door(0, 1.6f, 0.8f), window(3, 1.3f, 0.8f, sill = 1.6f, head = 2.2f)),
                ),
            ),
            furniture = listOf(
                Placed(catalogId = "bed_double", x = 2.25f, z = 1.25f, width = 1.6f, depth = 2.1f),
                Placed(catalogId = "wardrobe", x = 0.45f, z = 3.0f, turns = 3, width = 1.2f, depth = 0.6f),
                Placed(catalogId = "pendant", x = 2.25f, z = 2.6f, width = 0.4f, depth = 0.4f),
                Placed(catalogId = "shower", x = 5.15f, z = 0.65f, width = 1.0f, depth = 1.0f),
                Placed(catalogId = "toilet", x = 6.1f, z = 0.48f, width = 0.4f, depth = 0.66f),
                Placed(catalogId = "vanity", x = 7.2f, z = 0.39f, width = 0.8f, depth = 0.48f),
                Placed(catalogId = "bathtub", x = 6.4f, z = 2.2f, width = 1.7f, depth = 0.78f),
            ),
        )
        return House(name = "Maple St.", levels = listOf(ground, upper))
    }

    private fun studio() = House(
        name = "Garden studio",
        levels = listOf(
            Level(
                name = "Ground floor",
                rooms = listOf(
                    RoomPlan(
                        name = "Studio", x = 0f, z = 0f, width = 4.5f, depth = 4f, floorFinish = 1,
                        openings = listOf(door(1, 0.5f), window(1, 1.8f, 2.4f, sill = 0f, head = 2.4f), window(3, 1.5f, 1.4f)),
                    ),
                ),
                furniture = listOf(
                    Placed(catalogId = "desk", x = 2.25f, z = 0.65f, width = 1.4f, depth = 0.7f),
                    Placed(catalogId = "bookshelf", x = 0.4f, z = 2.0f, turns = 3, width = 0.9f, depth = 0.35f),
                    Placed(catalogId = "armchair", x = 3.4f, z = 2.8f, turns = 3, width = 0.85f, depth = 0.85f),
                    Placed(catalogId = "floor_lamp", x = 4.0f, z = 3.5f, width = 0.4f, depth = 0.4f),
                    Placed(catalogId = "plant", x = 0.5f, z = 3.5f, width = 0.5f, depth = 0.5f),
                ),
            ),
        ),
        updatedAt = System.currentTimeMillis() - 3 * 24 * 3600 * 1000L,
    )
}
