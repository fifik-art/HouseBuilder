package app.housebuilder.scene

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import app.housebuilder.model.Finish
import app.housebuilder.model.ItemKind
import app.housebuilder.model.Room
import app.housebuilder.model.Shape
import com.google.android.filament.LightManager
import com.google.android.filament.MaterialInstance
import io.github.sceneview.DEFAULT_FILL_LIGHT_INTENSITY
import io.github.sceneview.DEFAULT_MAIN_LIGHT_DIRECTION
import io.github.sceneview.DEFAULT_MAIN_LIGHT_INTENSITY
import io.github.sceneview.SceneView
import io.github.sceneview.SurfaceType
import io.github.sceneview.math.Direction
import io.github.sceneview.math.Position
import io.github.sceneview.math.Size
import io.github.sceneview.math.colorOf
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberEnvironment
import io.github.sceneview.rememberEnvironmentLoader
import io.github.sceneview.rememberFillLightNode
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberOnGestureListener
import io.github.sceneview.rememberRenderInvalidator

/** How the scene is lit. Null values keep SceneView's default gallery look. */
data class SceneLook(
    val sunDirection: Triple<Float, Float, Float>? = null,
    val sunIntensity: Float? = null,
    val sunColor: Color? = null,
    val fillIntensity: Float? = null,
    /** Multiplies the sky (image-based) light; low values read as night. */
    val skyScale: Float = 1f,
    /** Lamps that are on: item id → world position of the light. */
    val lamps: Map<String, Triple<Float, Float, Float>> = emptyMap(),
)

private val WARM = Color(0xFFFFD9A8)

/**
 * The white "study model" room. SceneView's default look already gives the gallery feel
 * we designed: soft DPCF shadows from a high key light, a fill light, SSAO in the corners
 * and a touch of bloom. The selected item switches to an unlit white material, so it reads
 * as softly glowing against the lit plaster around it.
 *
 * One finger orbits, pinch zooms, two fingers pan (SceneView's default camera manipulator).
 * A tap selects the item under the finger; a tap on empty space clears the selection.
 *
 * The same scene stays alive while the user switches tabs: only [room], the finishes and the
 * [look] change, so switching is instant.
 */
@Composable
fun RoomScene(
    room: Room,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
    look: SceneLook = SceneLook(),
    /** Size of the plan in metres; sets how far back the camera starts. */
    frameSize: Float = 6f,
) {
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val materialLoader = rememberMaterialLoader(engine)
    val environmentLoader = rememberEnvironmentLoader(engine)
    val environment = rememberEnvironment(environmentLoader, isOpaque = false)
    val invalidator = rememberRenderInvalidator()
    val selectable = remember(room) { room.items.filter { it.selectable }.map { it.id }.toSet() }

    // The sky light lives on a raw Filament object, so changing it needs an explicit frame.
    val baseSky = remember(environment) { environment.indirectLight?.intensity ?: 0f }
    SideEffect {
        environment.indirectLight?.let { ibl ->
            val target = baseSky * look.skyScale
            if (ibl.intensity != target) {
                ibl.intensity = target
                invalidator.requestRender()
            }
        }
    }

    SceneView(
        modifier = modifier,
        engine = engine,
        modelLoader = modelLoader,
        materialLoader = materialLoader,
        environmentLoader = environmentLoader,
        environment = environment,
        renderInvalidator = invalidator,
        // Transparent, so the Compose gallery gradient behind the scene shows past the ground.
        surfaceType = SurfaceType.TextureSurface,
        isOpaque = false,
        autoCenterContent = false,
        cameraNode = rememberCameraNode(engine) {
            // Same three-quarter view as the designs, pulled back to fit the plan.
            val distance = kotlin.math.max(frameSize, 5f) * 1.25f + 3f
            val k = distance / 11.15f
            position = Position(x = 5.2f * k, y = 6.4f * k, z = 7.4f * k)
            lookAt(Position(x = 0f, y = 0.4f, z = 0f))
        },
        mainLightNode = rememberMainLightNode(engine) {
            val d = look.sunDirection
            lightDirection = if (d != null) Direction(d.first, d.second, d.third) else DEFAULT_MAIN_LIGHT_DIRECTION
            intensity = look.sunIntensity ?: DEFAULT_MAIN_LIGHT_INTENSITY
            color = colorOf(look.sunColor ?: Color.White)
        },
        fillLightNode = rememberFillLightNode(engine) {
            intensity = look.fillIntensity ?: DEFAULT_FILL_LIGHT_INTENSITY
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
                when (finish) {
                    Finish.Plaster, Finish.Lamp -> materialLoader.createColorInstance(Color(0xFFF2F2F0), roughness = 0.95f)
                    Finish.Oak -> materialLoader.createColorInstance(Color(0xFFB08A5E), roughness = 0.7f)
                    Finish.OakLight -> materialLoader.createColorInstance(Color(0xFFC9A87E), roughness = 0.75f)
                    Finish.Fabric -> materialLoader.createColorInstance(Color(0xFFB9B9B4), roughness = 1.0f)
                    Finish.Stone -> materialLoader.createColorInstance(Color(0xFFE6E5E1), roughness = 0.9f)
                    Finish.Dark -> materialLoader.createColorInstance(Color(0xFF1E1E21), roughness = 0.5f)
                    Finish.Leaf -> materialLoader.createColorInstance(Color(0xFF5E6B55), roughness = 0.85f)
                    Finish.Ground -> materialLoader.createColorInstance(Color(0xFFE4E4E2), roughness = 1.0f)
                    Finish.Ceramic -> materialLoader.createColorInstance(Color(0xFFF4F4F2), roughness = 0.25f, reflectance = 0.6f)
                    Finish.Chrome -> materialLoader.createColorInstance(Color(0xFFD8D8D8), metallic = 1f, roughness = 0.2f)
                    Finish.Glass -> materialLoader.createColorInstance(Color(0x55C9D6DC), roughness = 0.05f)
                    Finish.Mirror -> materialLoader.createColorInstance(Color(0xFF222428), metallic = 0.6f, roughness = 0.1f)
                    Finish.PipeCold -> materialLoader.createColorInstance(Color(0xFF4D6B8C), roughness = 0.6f)
                    Finish.PipeHot -> materialLoader.createColorInstance(Color(0xFFA65C42), roughness = 0.6f)
                    Finish.PipeDrain -> materialLoader.createColorInstance(Color(0xFF333336), roughness = 0.6f)
                }
            }
        }
        val glow: MaterialInstance = remember(materialLoader) { materialLoader.createUnlitColorInstance(Color.White) }
        val lampOn: MaterialInstance = remember(materialLoader) { materialLoader.createUnlitColorInstance(WARM) }
        // One material per paint or floor colour the user picked, made once and reused.
        val tinted = remember(materialLoader) { HashMap<Long, MaterialInstance>() }
        fun tint(argb: Long): MaterialInstance = tinted.getOrPut(argb) {
            materialLoader.createColorInstance(Color(argb), roughness = 0.9f)
        }

        room.items.forEach { item ->
            val selected = item.id == selectedId
            val casts = item.kind != ItemKind.Decor && item.kind != ItemKind.Opening
            item.shapes.forEachIndexed { index, shape ->
                key(item.id, index) {
                    val material = when {
                        selected -> glow
                        shape.finish == Finish.Lamp && item.id in look.lamps -> lampOn
                        item.tint != null && item.kind == ItemKind.Wall && shape.finish == Finish.Plaster -> tint(item.tint)
                        item.tint != null && item.kind == ItemKind.Floor -> tint(item.tint)
                        else -> finishes.getValue(shape.finish)
                    }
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
                }
            }
        }

        // Lamps that are switched on light the room with warm point lights.
        look.lamps.forEach { (id, p) ->
            key("light_$id") {
                LightNode(
                    type = LightManager.Type.POINT,
                    intensity = 4_000f,
                    position = Position(p.first, p.second, p.third),
                    color = colorOf(WARM),
                    apply = { falloff(6f) },
                )
            }
        }
    }
}
