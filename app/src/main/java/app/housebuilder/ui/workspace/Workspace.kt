package app.housebuilder.ui.workspace

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.housebuilder.model.SampleBathroom
import app.housebuilder.model.SampleRoom
import app.housebuilder.model.Sun
import app.housebuilder.scene.RoomScene
import app.housebuilder.scene.SceneLook
import app.housebuilder.ui.components.Icon
import app.housebuilder.ui.components.IconButton
import app.housebuilder.ui.components.LucideIcon
import app.housebuilder.ui.components.PanelShape
import app.housebuilder.ui.components.glass
import app.housebuilder.ui.theme.HB
import app.housebuilder.ui.theme.HBType
import kotlinx.coroutines.delay
import kotlin.math.sin

/** The workspace modes from the design's mode bar. */
enum class Mode(val label: String, val icon: Icon) {
    Build("Build", Icon.Box),
    Furnish("Furnish", Icon.Sofa),
    Finish("Finish", Icon.Paint),
    Plumbing("Plumbing", Icon.Droplet),
    Electrics("Electrics", Icon.Zap),
    Sun("Sun", Icon.Sun),
}

/** Everything the tabs change, kept here so it survives switching between them. */
class WorkspaceState {
    var mode by mutableStateOf(Mode.Build)
    var selectedId by mutableStateOf<String?>(null)

    var sofaWidth by mutableFloatStateOf(2.2f)
    var sofaDepth by mutableFloatStateOf(0.95f)

    var wallPaint by mutableIntStateOf(0)
    var floorFinish by mutableIntStateOf(0)

    var showPlumbing by mutableStateOf(false)

    var night by mutableStateOf(false)
    var livingLampOn by mutableStateOf(true)
    var diningLampOn by mutableStateOf(true)

    var season by mutableStateOf(Sun.Season.Summer)
    var hourIndex by mutableIntStateOf(3)
    var playing by mutableStateOf(false)
}

@Composable
fun Workspace(onBack: () -> Unit) {
    val state = remember { WorkspaceState() }
    var lastMode by rememberSaveable { mutableStateOf(Mode.Build) }
    LaunchedEffect(Unit) { state.mode = lastMode }

    BackHandler(onBack = onBack)

    // Pick something sensible to show selected when a tab opens.
    LaunchedEffect(state.mode) {
        lastMode = state.mode
        state.playing = false
        state.selectedId = when (state.mode) {
            Mode.Furnish -> "sofa"
            else -> null
        }
    }

    val room = remember(state.mode, state.sofaWidth, state.sofaDepth, state.showPlumbing) {
        when (state.mode) {
            Mode.Plumbing -> SampleBathroom.bathroom(plumbing = state.showPlumbing)
            Mode.Electrics -> SampleRoom.livingRoom(state.sofaWidth, state.sofaDepth, withElectrics = true)
            else -> SampleRoom.livingRoom(state.sofaWidth, state.sofaDepth)
        }
    }

    val look = sceneLook(state)
    val livingRoom = state.mode != Mode.Plumbing

    Box(
        Modifier
            .fillMaxSize()
            .background(
                if (state.mode == Mode.Electrics && state.night) Brush.linearGradient(listOf(Color(0xFF2A2C33), Color(0xFF15161A)))
                else Brush.linearGradient(listOf(HB.BgLight, Color(0xFFF2F2F0), Color(0xFFE1E1DF), HB.BgShade)),
            ),
    ) {
        RoomScene(
            room = room,
            selectedId = state.selectedId,
            onSelect = { state.selectedId = it },
            modifier = Modifier.fillMaxSize(),
            wallColor = if (livingRoom) Paints.walls[state.wallPaint].color.takeIf { state.wallPaint != 0 } else null,
            floorColor = if (livingRoom) Paints.floors[state.floorFinish].color.takeIf { state.floorFinish != 0 } else null,
            look = look,
        )

        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = HB.S3, vertical = HB.S2),
        ) {
            Header(
                title = "Maple St.",
                subtitle = "${room.name} · ${room.areaLabel}",
                onMenu = onBack,
            )
            Spacer(Modifier.height(HB.S3))
            ModeBar(state.mode, onSelect = { state.mode = it })
            Spacer(Modifier.weight(1f))
            AnimatedContent(
                targetState = state.mode,
                transitionSpec = { fadeIn(tween(HB.DurationMs)) togetherWith fadeOut(tween(HB.DurationMs)) },
                label = "sheet",
            ) { mode ->
                when (mode) {
                    Mode.Build -> BuildSheet(state, room)
                    Mode.Furnish -> FurnishSheet(state, room)
                    Mode.Finish -> FinishSheet(state)
                    Mode.Plumbing -> PlumbingSheet(state)
                    Mode.Electrics -> ElectricsSheet(state, room)
                    Mode.Sun -> SunSheet(state)
                }
            }
        }
    }

    // "Play the day" steps through the hours.
    LaunchedEffect(state.playing, state.season) {
        if (!state.playing) return@LaunchedEffect
        state.hourIndex = 0
        val last = state.season.hours.lastIndex
        while (state.hourIndex < last) {
            delay(900)
            state.hourIndex += 1
        }
        state.playing = false
    }
}

/** The lighting for the current tab: the real sun in Sun, night with lamps in Electrics. */
private fun sceneLook(state: WorkspaceState): SceneLook = when {
    state.mode == Mode.Sun -> {
        val hour = state.season.hours[state.hourIndex.coerceIn(0, state.season.hours.lastIndex)]
        val p = Sun.position(state.season, hour.toDouble())
        val height = (sin(Math.toRadians(p.elevationDeg)) / sin(Math.toRadians(60.0))).coerceIn(0.0, 1.0).toFloat()
        val warmth = ((p.elevationDeg - 4.0) / 30.0).coerceIn(0.0, 1.0).toFloat()
        SceneLook(
            sunDirection = Sun.lightDirection(p),
            sunIntensity = 10_000f * (0.3f + 0.7f * height),
            sunColor = lerp(Color(0xFFFFB27A), Color.White, warmth),
            fillIntensity = 1_200f,
            skyScale = 0.55f,
        )
    }
    state.mode == Mode.Electrics && state.night -> SceneLook(
        sunIntensity = 120f,
        sunColor = Color(0xFF9FB3D6),
        fillIntensity = 0f,
        skyScale = 0.04f,
        lamps = buildMap {
            SampleRoom.lampSpots.forEach { spot ->
                val on = if (spot.itemId == "pendant_living") state.livingLampOn else state.diningLampOn
                if (on) put(spot.itemId, Triple(spot.x, spot.y, spot.z))
            }
        },
    )
    else -> SceneLook()
}

@Composable
private fun Header(title: String, subtitle: String, onMenu: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = HB.S1),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(Icon.Menu, "Your houses", onClick = onMenu)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BasicText(title, style = HBType.Title)
            BasicText(subtitle, style = HBType.Caption)
        }
        IconButton(Icon.Share, "Share this house", onClick = {})
    }
}

@Composable
private fun ModeBar(current: Mode, onSelect: (Mode) -> Unit) {
    Row(
        Modifier.fillMaxWidth().glass().padding(HB.S1),
        horizontalArrangement = Arrangement.spacedBy(HB.S1),
    ) {
        Mode.entries.forEach { mode ->
            val active = mode == current
            Column(
                Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(PanelShape)
                    .background(if (active) HB.Ink else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelect(mode) }
                    .semantics { selected = active },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val tint = if (active) HB.OnInk else HB.Text2
                LucideIcon(mode.icon, tint, size = 18.dp)
                BasicText(mode.label, style = HBType.Caption.copy(color = tint), maxLines = 1)
            }
        }
    }
}
