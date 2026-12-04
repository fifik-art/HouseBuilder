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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.housebuilder.model.Category
import app.housebuilder.model.House
import app.housebuilder.model.HouseGeometry
import app.housebuilder.model.Level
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
import kotlin.math.max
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

/** What a tap in 3D picked, decoded from the scene item id (see HouseGeometry). */
sealed interface Pick {
    data class Floor(val roomId: String) : Pick
    data class Wall(val roomId: String, val edge: Int) : Pick
    data class Opening(val roomId: String, val openingId: String) : Pick
    data class Piece(val pieceId: String) : Pick

    companion object {
        fun of(id: String?): Pick? {
            val p = id?.split(":") ?: return null
            return when (p.firstOrNull()) {
                "floor" -> p.getOrNull(1)?.let { Floor(it) }
                "wall" -> if (p.size >= 3) p[2].toIntOrNull()?.let { Wall(p[1], it) } else null
                "opening" -> if (p.size >= 3) Opening(p[1], p[2]) else null
                "piece" -> p.getOrNull(1)?.let { Piece(it) }
                else -> null
            }
        }
    }
}

/** Everything the workspace edits. Every change goes through [edit], which saves and records undo. */
class WorkspaceState(initial: House, private val persist: (House) -> Unit) {
    var house by mutableStateOf(initial)
        private set
    private val history = ArrayDeque<House>()
    var canUndo by mutableStateOf(false)
        private set

    var levelId by mutableStateOf(initial.levels.first().id)
    val level: Level get() = house.level(levelId)

    var mode by mutableStateOf(Mode.Build)
    var selectedId by mutableStateOf<String?>(null)
    val pick: Pick? get() = Pick.of(selectedId)

    /** The room the Furnish and Finish tabs work in: the last room tapped, else the first. */
    var focusRoomId by mutableStateOf<String?>(null)
    val focusRoom get() = level.room(focusRoomId) ?: level.rooms.firstOrNull()

    var cutaway by mutableStateOf(true)
    var addingRoom by mutableStateOf(false)
    var catalogCategory by mutableStateOf(Category.Seating)

    var showPipes by mutableStateOf(false)
    var night by mutableStateOf(false)
    var season by mutableStateOf(Sun.Season.Summer)
    var hourIndex by mutableIntStateOf(3)
    var playing by mutableStateOf(false)

    fun edit(change: (House) -> House) {
        history.addLast(house)
        while (history.size > 60) history.removeFirst()
        house = change(house).copy(updatedAt = System.currentTimeMillis())
        canUndo = true
        persist(house)
    }

    fun editLevel(change: (Level) -> Level) = edit { h -> h.withLevel(change(h.level(levelId))) }

    fun undo() {
        val previous = history.removeLastOrNull() ?: return
        house = previous
        canUndo = history.isNotEmpty()
        if (house.levels.none { it.id == levelId }) levelId = house.levels.first().id
        if (selectedId != null && !exists(selectedId)) selectedId = null
        persist(house)
    }

    fun select(id: String?) {
        selectedId = id
        when (val p = Pick.of(id)) {
            is Pick.Floor -> focusRoomId = p.roomId
            is Pick.Wall -> focusRoomId = p.roomId
            is Pick.Opening -> focusRoomId = p.roomId
            else -> Unit
        }
    }

    private fun exists(id: String?): Boolean = when (val p = Pick.of(id)) {
        is Pick.Floor -> level.room(p.roomId) != null
        is Pick.Wall -> level.room(p.roomId) != null
        is Pick.Opening -> level.room(p.roomId)?.opening(p.openingId) != null
        is Pick.Piece -> level.piece(p.pieceId) != null
        null -> false
    }
}

@Composable
fun Workspace(house: House, onSave: (House) -> Unit, onBack: () -> Unit) {
    val state = remember(house.id) { WorkspaceState(house, onSave) }
    BackHandler {
        when {
            state.addingRoom -> state.addingRoom = false
            state.selectedId != null -> state.selectedId = null
            else -> onBack()
        }
    }
    LaunchedEffect(state.mode) {
        state.playing = false
        state.addingRoom = false
        if (state.mode != Mode.Build && state.mode != Mode.Furnish) state.selectedId = null
    }

    val level = state.level
    val plumbingView = state.mode == Mode.Plumbing && state.showPipes
    val built = remember(level, state.cutaway, plumbingView) {
        HouseGeometry.build(level, cutaway = state.cutaway, plumbing = plumbingView, hideFurniture = plumbingView)
    }
    val frame = remember(state.house.id) {
        val first = HouseGeometry.build(state.house.levels.first())
        max(first.room.width, first.room.depth)
    }
    val night = state.mode == Mode.Electrics && state.night

    Box(
        Modifier
            .fillMaxSize()
            .background(
                if (night) Brush.linearGradient(listOf(Color(0xFF2A2C33), Color(0xFF15161A)))
                else Brush.linearGradient(listOf(HB.BgLight, Color(0xFFF2F2F0), Color(0xFFE1E1DF), HB.BgShade)),
            ),
    ) {
        RoomScene(
            room = built.room,
            selectedId = state.selectedId,
            onSelect = { state.select(it) },
            modifier = Modifier.fillMaxSize(),
            look = sceneLook(state, built.lamps),
            frameSize = frame,
        )

        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = HB.S3, vertical = HB.S2),
        ) {
            Header(state, onMenu = onBack)
            Spacer(Modifier.height(HB.S3))
            ModeBar(state.mode, onSelect = { state.mode = it })
            Spacer(Modifier.weight(1f))
            AnimatedContent(
                targetState = state.mode,
                transitionSpec = { fadeIn(tween(HB.DurationMs)) togetherWith fadeOut(tween(HB.DurationMs)) },
                label = "sheet",
            ) { mode ->
                when (mode) {
                    Mode.Build -> BuildSheet(state, built)
                    Mode.Furnish -> FurnishSheet(state)
                    Mode.Finish -> FinishSheet(state)
                    Mode.Plumbing -> PlumbingSheet(state)
                    Mode.Electrics -> ElectricsSheet(state)
                    Mode.Sun -> SunSheet(state)
                }
            }
        }
    }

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
private fun sceneLook(state: WorkspaceState, lamps: Map<String, Triple<Float, Float, Float>>): SceneLook = when {
    state.mode == Mode.Sun -> {
        val hour = state.season.hours[state.hourIndex.coerceIn(0, state.season.hours.lastIndex)]
        val raw = Sun.position(state.season, hour.toDouble(), state.house.latitude)
        // Turn the sky with the house: the scene's +z is the direction the front faces.
        val p = raw.copy(azimuthDeg = (raw.azimuthDeg + (180.0 - state.house.frontFacing) + 360.0) % 360.0)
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
        lamps = lamps,
    )
    else -> SceneLook()
}

@Composable
private fun Header(state: WorkspaceState, onMenu: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = HB.S1),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(Icon.Menu, "Your houses", onClick = onMenu)
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            BasicText(state.house.name, style = HBType.Title, maxLines = 1)
            val rooms = state.level.rooms
            BasicText(
                if (rooms.isEmpty()) state.level.name else "${state.level.name} · ${rooms.size} room${if (rooms.size > 1) "s" else ""} · ${"%.0f".format(rooms.sumOf { it.area.toDouble() })} m²",
                style = HBType.Caption, maxLines = 1,
            )
        }
        Box(Modifier.alpha(if (state.canUndo) 1f else 0.4f)) {
            IconButton(Icon.Undo, "Undo", onClick = { state.undo() })
        }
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
