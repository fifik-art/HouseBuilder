package app.housebuilder.scene

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import app.housebuilder.model.Finish
import app.housebuilder.model.ItemKind
import app.housebuilder.model.Room
import app.housebuilder.model.Shape
import com.google.android.filament.MaterialInstance
import io.github.sceneview.SceneView
import io.github.sceneview.SurfaceType
import io.github.sceneview.math.Position
import io.github.sceneview.math.Size
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberOnGestureListener

/**
 * The white "study model" room. SceneView's default look already gives the gallery feel
 * we designed: soft DPCF shadows from a high key light, a fill light, SSAO in the corners
 * and a touch of bloom. The selected item switches to an unlit white material, so it reads
 * as softly glowing against the lit plaster around it.
 *
 * One finger orbits, pinch zooms, two fingers pan (SceneView's default camera manipulator).
 * A tap selects the item under the finger; a tap on empty space clears the selection.
 */
@Composable
fun RoomScene(
    room: Room,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val materialLoader = rememberMaterialLoader(engine)
    val selectable = remember(room) { room.items.filter { it.selectable }.map { it.id }.toSet() }

    SceneView(
        modifier = modifier,
        engine = engine,
        modelLoader = modelLoader,
        materialLoader = materialLoader,
        // Transparent, so the Compose gallery gradient behind the scene shows past the ground.
        surfaceType = SurfaceType.TextureSurface,
        isOpaque = false,
        autoCenterContent = false,
        cameraNode = rememberCameraNode(engine) {
            position = Position(x = 5.2f, y = 6.4f, z = 7.4f)
            lookAt(Position(x = 0f, y = 0.4f, z = 0f))
        },
        onGestureListener = rememberOnGestureListener(
            onSingleTapConfirmed = { _, node ->
                val id = node?.name?.takeIf { it in selectable }
                onSelect(if (id == selectedId) null else id)
            },
        ),
    ) {
        // Materials are created once per loader, on the main thread (SceneView's rule).
        val finishes: Map<Finish, MaterialInstance> = remember(materialLoader) {
            Finish.entries.associateWith { finish ->
                val (color, roughness) = when (finish) {
                    Finish.Plaster -> Color(0xFFF2F2F0) to 0.95f
                    Finish.Oak -> Color(0xFFB08A5E) to 0.7f
                    Finish.OakLight -> Color(0xFFC9A87E) to 0.75f
                    Finish.Fabric -> Color(0xFFB9B9B4) to 1.0f
                    Finish.Stone -> Color(0xFFE6E5E1) to 0.9f
                    Finish.Dark -> Color(0xFF1E1E21) to 0.5f
                    Finish.Leaf -> Color(0xFF5E6B55) to 0.85f
                    Finish.Ground -> Color(0xFFE4E4E2) to 1.0f
                }
                materialLoader.createColorInstance(color, metallic = 0f, roughness = roughness)
            }
        }
        val glow: MaterialInstance = remember(materialLoader) {
            materialLoader.createUnlitColorInstance(Color(0xFFFFFFFF))
        }

        room.items.forEach { item ->
            val selected = item.id == selectedId
            val casts = item.kind != ItemKind.Decor || item.id == "plant"
            item.shapes.forEachIndexed { index, shape -> key(item.id, index) {
                val material = if (selected) glow else finishes.getValue(shape.finish)
                when (shape) {
                    is Shape.Block -> CubeNode(
                        size = Size(shape.sx, shape.sy, shape.sz),
                        position = Position(shape.cx, shape.cy, shape.cz),
                        materialInstance = material,
                        apply = { name = item.id; isShadowCaster = casts; isShadowReceiver = true },
                    )
                    is Shape.Column -> CylinderNode(
                        radius = shape.radius,
                        height = shape.height,
                        position = Position(shape.cx, shape.baseY + shape.height / 2f, shape.cz),
                        materialInstance = material,
                        apply = { name = item.id; isShadowCaster = casts; isShadowReceiver = true },
                    )
                    is Shape.Ball -> SphereNode(
                        radius = shape.radius,
                        position = Position(shape.cx, shape.cy, shape.cz),
                        materialInstance = material,
                        apply = { name = item.id; isShadowCaster = casts; isShadowReceiver = true },
                    )
                }
            } }
        }
    }
}
