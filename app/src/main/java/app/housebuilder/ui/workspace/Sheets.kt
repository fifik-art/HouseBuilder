package app.housebuilder.ui.workspace

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.housebuilder.model.Catalog
import app.housebuilder.model.CatalogItem
import app.housebuilder.model.Category
import app.housebuilder.model.Finishes
import app.housebuilder.model.HouseGeometry
import app.housebuilder.model.Level
import app.housebuilder.model.Need
import app.housebuilder.model.OpeningType
import app.housebuilder.model.Placed
import app.housebuilder.model.RoomPlan
import app.housebuilder.model.RoomShape
import app.housebuilder.model.Sun
import app.housebuilder.model.WindowPreset
import app.housebuilder.model.m
import app.housebuilder.model.newId
import app.housebuilder.ui.components.Chips
import app.housebuilder.ui.components.Divider
import app.housebuilder.ui.components.FieldButton
import app.housebuilder.ui.components.Icon
import app.housebuilder.ui.components.IconButton
import app.housebuilder.ui.components.InkButton
import app.housebuilder.ui.components.ListRow
import app.housebuilder.ui.components.LucideIcon
import app.housebuilder.ui.components.PanelShape
import app.housebuilder.ui.components.Segmented
import app.housebuilder.ui.components.Stepper
import app.housebuilder.ui.components.Swatch
import app.housebuilder.ui.components.SwitchRow
import app.housebuilder.ui.components.glass
import app.housebuilder.ui.theme.HB
import app.housebuilder.ui.theme.HBType
import kotlin.math.roundToInt
import app.housebuilder.model.Opening as OpeningPlan

// ------------------------------------------------------------------ shared bits

@Composable
private fun Sheet(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .glass()
            .heightIn(max = 460.dp)
            .verticalScroll(rememberScrollState())
            .padding(HB.S4),
        verticalArrangement = Arrangement.spacedBy(HB.S4),
        content = content,
    )
}

@Composable
private fun SheetTitle(title: String, detail: String?, onClose: (() -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HB.S1)) {
            BasicText(title, style = HBType.Title)
            if (detail != null) BasicText(detail, style = HBType.Measure)
        }
        if (onClose != null) IconButton(Icon.Close, "Close", onClick = onClose)
    }
}

@Composable
private fun Hint(icon: Icon, title: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(HB.S3)) {
        Box(Modifier.clip(PanelShape).background(HB.Field).padding(HB.S2)) { LucideIcon(icon, HB.Ink) }
        Column(verticalArrangement = Arrangement.spacedBy(HB.S1)) {
            BasicText(title, style = HBType.Body)
            BasicText(detail, style = HBType.Caption)
        }
    }
}

/** Arrow pad that nudges by 10 cm, plus an optional rotate button. */
@Composable
private fun MovePad(onMove: (dx: Float, dz: Float) -> Unit, onRotate: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(HB.S2), verticalAlignment = Alignment.CenterVertically) {
        BasicText("Move", style = HBType.Body, modifier = Modifier.weight(1f))
        PadButton(Icon.ChevronLeft, "Move left") { onMove(-0.1f, 0f) }
        PadButton(Icon.ChevronUp, "Move back") { onMove(0f, -0.1f) }
        PadButton(Icon.ChevronDown, "Move forward") { onMove(0f, 0.1f) }
        PadButton(Icon.ChevronRight, "Move right") { onMove(0.1f, 0f) }
        if (onRotate != null) PadButton(Icon.Rotate, "Turn 90°", onRotate)
    }
}

@Composable
private fun PadButton(icon: Icon, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(PanelShape).background(HB.Field)
            .clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { LucideIcon(icon, HB.Ink, size = 18.dp) }
}

private fun Float.r2(): Float = (this * 100f).roundToInt() / 100f
private fun Float.step(by: Float, min: Float, max: Float): Float = (this + by).r2().coerceIn(min, kotlin.math.max(min, max))

private val roomNames = listOf("Living room", "Kitchen", "Bedroom", "Bathroom", "Hall", "Office", "Dining room", "Utility")

// ------------------------------------------------------------------ Build

@Composable
fun BuildSheet(state: WorkspaceState, @Suppress("UNUSED_PARAMETER") built: HouseGeometry.Built) {
    if (state.addingRoom) { AddRoomSheet(state); return }
    when (val p = state.pick) {
        is Pick.Floor -> state.level.room(p.roomId)?.let { RoomSheet(state, it) } ?: BuildHome(state)
        is Pick.Wall -> state.level.room(p.roomId)?.let { WallSheet(state, it, p.edge) } ?: BuildHome(state)
        is Pick.Opening -> {
            val room = state.level.room(p.roomId)
            val o = room?.opening(p.openingId)
            if (room != null && o != null) OpeningSheet(state, room, o) else BuildHome(state)
        }
        is Pick.Piece -> PieceSheet(state, p.pieceId)
        null -> BuildHome(state)
    }
}

@Composable
private fun BuildHome(state: WorkspaceState) {
    val level = state.level
    Sheet {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
            Chips(state.house.levels, level, { it.name }, onSelect = { state.levelId = it.id; state.selectedId = null }, modifier = Modifier.weight(1f))
            FieldButton("Level", onClick = {
                val n = state.house.levels.size
                val new = Level(name = "Level $n")
                state.edit { it.copy(levels = it.levels + new) }
                state.levelId = new.id
            }, icon = Icon.Plus)
        }
        Segmented(listOf(true, false), state.cutaway, { if (it) "Cut-away walls" else "Full walls" }, onSelect = { state.cutaway = it })
        if (level.rooms.isEmpty()) {
            Hint(Icon.Box, "This level is empty", "Add a room to start. You can draw rectangles or L-shapes.")
        } else {
            Hint(Icon.Hand, "Tap a floor, a wall or a door", "Floors resize rooms, walls take doors and windows.")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
            if (level.rooms.isEmpty() && state.house.levels.size > 1) {
                FieldButton("Remove level", onClick = {
                    val id = level.id
                    state.edit { h -> h.copy(levels = h.levels.filter { it.id != id }) }
                    state.levelId = state.house.levels.first().id
                }, modifier = Modifier.weight(1f))
            }
            InkButton("Add room", onClick = { state.addingRoom = true; state.selectedId = null }, icon = Icon.Plus, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun AddRoomSheet(state: WorkspaceState) {
    var shape by remember { mutableStateOf(RoomShape.Rect) }
    var name by remember { mutableStateOf(roomNames.first()) }
    var w by remember { mutableFloatStateOf(4.2f) }
    var d by remember { mutableFloatStateOf(3.6f) }
    var nw by remember { mutableFloatStateOf(1.6f) }
    var nd by remember { mutableFloatStateOf(1.4f) }
    val area = w * d - if (shape == RoomShape.L) nw * nd else 0f
    Sheet {
        SheetTitle("New room", "${m(w)} × ${m(d)} m · ${"%.2f".format(area)} m²", onClose = { state.addingRoom = false })
        Segmented(RoomShape.entries, shape, { if (it == RoomShape.Rect) "Rectangle" else "L-shape" }, onSelect = { shape = it })
        Chips(roomNames, name, { it }, onSelect = { name = it })
        Stepper("Width", "2.00 to 12.00 m", "${m(w)} m", onMinus = { w = w.step(-0.1f, 2f, 12f) }, onPlus = { w = w.step(0.1f, 2f, 12f) })
        Divider()
        Stepper("Depth", "2.00 to 12.00 m", "${m(d)} m", onMinus = { d = d.step(-0.1f, 2f, 12f) }, onPlus = { d = d.step(0.1f, 2f, 12f) })
        if (shape == RoomShape.L) {
            Divider()
            Stepper("Notch width", "Cut from the front-right corner", "${m(nw)} m", onMinus = { nw = nw.step(-0.1f, 0.6f, w - 1f) }, onPlus = { nw = nw.step(0.1f, 0.6f, w - 1f) })
            Divider()
            Stepper("Notch depth", "", "${m(nd)} m", onMinus = { nd = nd.step(-0.1f, 0.6f, d - 1f) }, onPlus = { nd = nd.step(0.1f, 0.6f, d - 1f) })
        }
        BasicText("The room goes to the right of the rooms already on this level. Move it afterwards from its floor.", style = HBType.Caption)
        Row(horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
            FieldButton("Cancel", onClick = { state.addingRoom = false }, modifier = Modifier.weight(1f))
            InkButton("Add room", onClick = {
                val rooms = state.level.rooms
                val room = RoomPlan(
                    name = name,
                    x = rooms.maxOfOrNull { it.x + it.width } ?: 0f,
                    z = rooms.minOfOrNull { it.z } ?: 0f,
                    width = w, depth = d, shape = shape,
                    notchWidth = if (shape == RoomShape.L) nw.coerceAtMost(w - 1f) else 0f,
                    notchDepth = if (shape == RoomShape.L) nd.coerceAtMost(d - 1f) else 0f,
                )
                state.editLevel { it.copy(rooms = it.rooms + room) }
                state.addingRoom = false
                state.select("floor:${room.id}")
            }, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun RoomSheet(state: WorkspaceState, room: RoomPlan) {
    fun update(change: (RoomPlan) -> RoomPlan) = state.editLevel { it.withRoom(change(room)) }
    Sheet {
        SheetTitle(room.name, "${m(room.width)} × ${m(room.depth)} m · ${"%.2f".format(room.area)} m²", onClose = { state.selectedId = null })
        Chips(roomNames, room.name, { it }, onSelect = { n -> update { it.copy(name = n) } })
        Segmented(RoomShape.entries, room.shape, { if (it == RoomShape.Rect) "Rectangle" else "L-shape" }, onSelect = { s ->
            if (s != room.shape) update {
                // Wall numbering changes between shapes, so doors and windows are cleared.
                if (s == RoomShape.L) it.copy(shape = s, notchWidth = (it.width * 0.4f).r2(), notchDepth = (it.depth * 0.4f).r2(), openings = emptyList())
                else it.copy(shape = s, notchWidth = 0f, notchDepth = 0f, openings = emptyList())
            }
        })
        Stepper("Width", "2.00 to 12.00 m", "${m(room.width)} m",
            onMinus = { update { it.copy(width = it.width.step(-0.1f, kotlin.math.max(2f, it.notchWidth + 1f), 12f)) } },
            onPlus = { update { it.copy(width = it.width.step(0.1f, 2f, 12f)) } })
        Divider()
        Stepper("Depth", "2.00 to 12.00 m", "${m(room.depth)} m",
            onMinus = { update { it.copy(depth = it.depth.step(-0.1f, kotlin.math.max(2f, it.notchDepth + 1f), 12f)) } },
            onPlus = { update { it.copy(depth = it.depth.step(0.1f, 2f, 12f)) } })
        if (room.shape == RoomShape.L) {
            Divider()
            Stepper("Notch width", "", "${m(room.notchWidth)} m",
                onMinus = { update { it.copy(notchWidth = it.notchWidth.step(-0.1f, 0.6f, it.width - 1f)) } },
                onPlus = { update { it.copy(notchWidth = it.notchWidth.step(0.1f, 0.6f, it.width - 1f)) } })
            Divider()
            Stepper("Notch depth", "", "${m(room.notchDepth)} m",
                onMinus = { update { it.copy(notchDepth = it.notchDepth.step(-0.1f, 0.6f, it.depth - 1f)) } },
                onPlus = { update { it.copy(notchDepth = it.notchDepth.step(0.1f, 0.6f, it.depth - 1f)) } })
        }
        Divider()
        MovePad(onMove = { dx, dz -> update { it.copy(x = (it.x + dx).r2(), z = (it.z + dz).r2()) } })
        Row(horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
            FieldButton("Delete room", onClick = {
                state.editLevel { l -> l.copy(rooms = l.rooms.filter { it.id != room.id }) }
                state.selectedId = null
            }, icon = Icon.Trash, modifier = Modifier.weight(1f))
            InkButton("Done", onClick = { state.selectedId = null }, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun WallSheet(state: WorkspaceState, room: RoomPlan, edgeIndex: Int) {
    val edge = room.edges().getOrNull(edgeIndex) ?: return
    val ops = room.openings.filter { it.edge == edgeIndex }.sortedBy { it.offset }
    fun add(type: OpeningType) {
        val width = if (type == OpeningType.Door) 0.9f else 1.2f
        if (edge.length < width + 0.2f) return
        // First free spot from the middle outwards, else the middle.
        val candidates = (0..20).flatMap { k -> listOf(k, -k) }.map { k -> ((edge.length - width) / 2f + k * 0.25f).r2() }
            .filter { it >= 0.1f && it + width <= edge.length - 0.1f }
        val offset = candidates.firstOrNull { c -> ops.none { o -> c < o.offset + o.width + 0.1f && c + width > o.offset - 0.1f } }
            ?: ((edge.length - width) / 2f).r2()
        val o = if (type == OpeningType.Door) OpeningPlan(edge = edgeIndex, type = type, offset = offset, width = width, sill = 0f, head = 2.1f)
        else OpeningPlan(edge = edgeIndex, type = type, offset = offset, width = width, sill = WindowPreset.Standard.sill, head = WindowPreset.Standard.head)
        state.editLevel { it.withRoom(room.copy(openings = room.openings + o)) }
        state.select("opening:${room.id}:${o.id}")
    }
    Sheet {
        SheetTitle("${room.name}, ${edge.label.lowercase()}", "${m(edge.length)} m long", onClose = { state.selectedId = null })
        if (ops.isEmpty()) {
            BasicText("No doors or windows on this wall yet.", style = HBType.Caption)
        } else {
            Column {
                ops.forEachIndexed { i, o ->
                    if (i > 0) Divider()
                    ListRow(
                        if (o.type == OpeningType.Door) Icon.Door else Icon.Window,
                        if (o.type == OpeningType.Door) "Door" else "Window",
                        "${m(o.width)} m wide · ${m(o.offset)} m from the corner",
                        onClick = { state.select("opening:${room.id}:${o.id}") },
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
            FieldButton("Add door", onClick = { add(OpeningType.Door) }, icon = Icon.Door, modifier = Modifier.weight(1f))
            InkButton("Add window", onClick = { add(OpeningType.Window) }, icon = Icon.Window, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun OpeningSheet(state: WorkspaceState, room: RoomPlan, o: OpeningPlan) {
    val edge = room.edges().getOrNull(o.edge) ?: return
    fun update(change: (OpeningPlan) -> OpeningPlan) = state.editLevel { it.withRoom(room.withOpening(change(o))) }
    val isDoor = o.type == OpeningType.Door
    Sheet {
        SheetTitle(if (isDoor) "Door" else "Window", "${m(o.width)} × ${m(o.head - o.sill)} m · ${room.name}, ${edge.label.lowercase()}", onClose = { state.selectedId = null })
        if (!isDoor) {
            val preset = WindowPreset.entries.firstOrNull { it.sill == o.sill && it.head == o.head } ?: WindowPreset.Standard
            Segmented(WindowPreset.entries, preset, { it.label }, onSelect = { p -> update { it.copy(sill = p.sill, head = p.head) } })
        }
        Stepper("Width", "0.60 to ${m(kotlin.math.min(4f, edge.length - 0.2f))} m", "${m(o.width)} m",
            onMinus = { update { it.copy(width = it.width.step(-0.1f, 0.6f, edge.length - it.offset - 0.1f)) } },
            onPlus = { update { it.copy(width = it.width.step(0.1f, 0.6f, kotlin.math.min(4f, edge.length - it.offset - 0.1f))) } })
        Divider()
        Stepper("From the corner", "Along the wall", "${m(o.offset)} m",
            onMinus = { update { it.copy(offset = it.offset.step(-0.1f, 0.1f, edge.length - it.width - 0.1f)) } },
            onPlus = { update { it.copy(offset = it.offset.step(0.1f, 0.1f, edge.length - it.width - 0.1f)) } })
        if (isDoor) {
            Divider()
            Stepper("Height", "1.90 to 2.40 m", "${m(o.head)} m",
                onMinus = { update { it.copy(head = it.head.step(-0.05f, 1.9f, 2.4f)) } },
                onPlus = { update { it.copy(head = it.head.step(0.05f, 1.9f, 2.4f)) } })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
            FieldButton("Delete", onClick = {
                state.editLevel { it.withRoom(room.copy(openings = room.openings.filter { x -> x.id != o.id })) }
                state.select("wall:${room.id}:${o.edge}")
            }, icon = Icon.Trash, modifier = Modifier.weight(1f))
            InkButton("Done", onClick = { state.select("wall:${room.id}:${o.edge}") }, modifier = Modifier.weight(1f))
        }
    }
}

// ------------------------------------------------------------------ Furnish

@Composable
fun FurnishSheet(state: WorkspaceState) {
    val p = state.pick
    if (p is Pick.Piece) { PieceSheet(state, p.pieceId); return }
    val room = state.focusRoom
    Sheet {
        SheetTitle("Add furniture", room?.let { "Into: ${it.name}" } ?: "Add a room first, in Build")
        if (state.level.rooms.size > 1 && room != null) {
            Chips(state.level.rooms, room, { it.name }, onSelect = { state.focusRoomId = it.id })
        }
        Chips(Category.entries, state.catalogCategory, { it.label }, onSelect = { state.catalogCategory = it })
        val items = Catalog.items.filter { it.category == state.catalogCategory }
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
                row.forEach { item ->
                    CatalogTile(item, enabled = room != null, modifier = Modifier.weight(1f)) { if (room != null) addPiece(state, item, room) }
                }
                if (row.size == 1) Box(Modifier.weight(1f))
            }
        }
        BasicText("Tap a piece in 3D to move, turn, resize or delete it.", style = HBType.Caption)
    }
}

@Composable
private fun CatalogTile(item: CatalogItem, enabled: Boolean, modifier: Modifier, onAdd: () -> Unit) {
    Row(
        modifier
            .clip(PanelShape)
            .background(HB.Field)
            .clickable(enabled = enabled, role = Role.Button, onClick = onAdd)
            .semantics { contentDescription = "Add ${item.label}" }
            .padding(HB.S3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HB.S2),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HB.S1)) {
            BasicText(item.label, style = HBType.Label, maxLines = 1)
            BasicText(if (item.resizable) "From ${m(item.widthRange.start)} m · custom" else "${m(item.width)} × ${m(item.depth)} m", style = HBType.Caption, maxLines = 1)
        }
        LucideIcon(Icon.Plus, HB.Ink, size = 18.dp)
    }
}

private fun addPiece(state: WorkspaceState, item: CatalogItem, room: RoomPlan) {
    val piece = Placed(
        catalogId = item.id,
        x = (room.x + (room.width - room.notchWidth.coerceAtLeast(0f) * 0f) / 2f).r2(),
        z = (room.z + (room.depth - room.notchDepth) / 2f).r2(),
        width = item.width, depth = item.depth,
    )
    state.editLevel { it.copy(furniture = it.furniture + piece) }
    state.select("piece:${piece.id}")
}

@Composable
private fun PieceSheet(state: WorkspaceState, pieceId: String) {
    val piece = state.level.piece(pieceId) ?: return
    val item = Catalog.item(piece.catalogId) ?: return
    fun update(change: (Placed) -> Placed) = state.editLevel { it.withPiece(change(piece)) }
    Sheet {
        SheetTitle(item.label, "${m(piece.width)} × ${m(piece.depth)} m", onClose = { state.selectedId = null })
        if (item.widthRange.start < item.widthRange.endInclusive) {
            Stepper("Width", "${m(item.widthRange.start)} to ${m(item.widthRange.endInclusive)} m", "${m(piece.width)} m",
                onMinus = { update { it.copy(width = it.width.step(-0.1f, item.widthRange.start, item.widthRange.endInclusive)) } },
                onPlus = { update { it.copy(width = it.width.step(0.1f, item.widthRange.start, item.widthRange.endInclusive)) } })
            Divider()
        }
        if (item.depthRange.start < item.depthRange.endInclusive) {
            Stepper("Depth", "${m(item.depthRange.start)} to ${m(item.depthRange.endInclusive)} m", "${m(piece.depth)} m",
                onMinus = { update { it.copy(depth = it.depth.step(-0.05f, item.depthRange.start, item.depthRange.endInclusive)) } },
                onPlus = { update { it.copy(depth = it.depth.step(0.05f, item.depthRange.start, item.depthRange.endInclusive)) } })
            Divider()
        }
        MovePad(
            onMove = { dx, dz -> update { it.copy(x = (it.x + dx).r2(), z = (it.z + dz).r2()) } },
            onRotate = { update { it.copy(turns = (it.turns + 1) % 4) } },
        )
        if (item.isLight) SwitchRow("On at night", "Used by the Electrics night preview", piece.on) { on -> update { it.copy(on = on) } }
        Row(horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
            FieldButton("Delete", onClick = {
                state.editLevel { l -> l.copy(furniture = l.furniture.filter { it.id != piece.id }) }
                state.selectedId = null
            }, icon = Icon.Trash, modifier = Modifier.weight(1f))
            FieldButton("Duplicate", onClick = {
                val copy = piece.copy(id = newId(), x = (piece.x + 0.3f).r2(), z = (piece.z + 0.3f).r2())
                state.editLevel { it.copy(furniture = it.furniture + copy) }
                state.select("piece:${copy.id}")
            }, icon = Icon.Copy, modifier = Modifier.weight(1f))
        }
    }
}

// ------------------------------------------------------------------ Finish

private enum class Surface(val label: String) { Walls("Walls"), Floor("Floor") }

@Composable
fun FinishSheet(state: WorkspaceState) {
    var surface by remember { mutableStateOf(Surface.Walls) }
    val room = state.focusRoom
    Sheet {
        if (room == null) {
            Hint(Icon.Paint, "No rooms on this level", "Add a room in Build, then paint it here.")
            return@Sheet
        }
        Chips(state.level.rooms, room, { it.name }, onSelect = { state.focusRoomId = it.id })
        Segmented(Surface.entries, surface, { it.label }, onSelect = { surface = it })
        val swatches = if (surface == Surface.Walls) Finishes.walls else Finishes.floors
        val selected = (if (surface == Surface.Walls) room.wallPaint else room.floorFinish).coerceIn(0, swatches.lastIndex)
        Row(verticalAlignment = Alignment.Bottom) {
            BasicText(if (surface == Surface.Walls) "Paint" else "Flooring", style = HBType.Title, modifier = Modifier.weight(1f))
            BasicText(swatches[selected].name, style = HBType.Caption)
        }
        swatches.chunked(4).forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEachIndexed { i, sw ->
                    val index = rowIndex * 4 + i
                    Swatch(sw.name, Color(sw.argb), selected = index == selected, onClick = {
                        state.editLevel { l -> l.withRoom(if (surface == Surface.Walls) room.copy(wallPaint = index) else room.copy(floorFinish = index)) }
                    }, modifier = Modifier.weight(1f))
                }
                repeat(4 - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

// ------------------------------------------------------------------ Plumbing

@Composable
fun PlumbingSheet(state: WorkspaceState) {
    val fixtures = state.level.furniture.mapNotNull { p -> Catalog.item(p.catalogId)?.takeIf { it.needs.isNotEmpty() }?.let { p to it } }
    Sheet {
        SwitchRow("Show pipes", "Hides furniture; shows cold, hot and drain runs", state.showPipes) { state.showPipes = it }
        if (state.showPipes) {
            Row(horizontalArrangement = Arrangement.spacedBy(HB.S4)) {
                Legend(Color(0xFF4D6B8C), "Cold")
                Legend(Color(0xFFA65C42), "Hot")
                Legend(Color(0xFF333336), "Drain")
            }
        }
        if (fixtures.isEmpty()) {
            Hint(Icon.Droplet, "No fixtures on this level", "Add a toilet, shower, basin, bath, washer or kitchen counter.")
        } else {
            Column {
                fixtures.forEachIndexed { i, (p, item) ->
                    if (i > 0) Divider()
                    val needs = item.needs.joinToString(" · ") { when (it) { Need.Cold -> "cold"; Need.Hot -> "hot"; Need.Drain -> "drain" } }
                    ListRow(Icon.Droplet, item.label, needs.replaceFirstChar { it.uppercase() }, selected = state.selectedId == "piece:${p.id}", onClick = {
                        state.selectedId = if (state.selectedId == "piece:${p.id}") null else "piece:${p.id}"
                    })
                }
            }
        }
        FieldButton("Add fixtures", onClick = { state.catalogCategory = Category.Bathroom; state.mode = Mode.Furnish }, icon = Icon.Plus, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun Legend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
        Box(Modifier.size(10.dp).clip(PanelShape).background(color))
        BasicText(label, style = HBType.Caption)
    }
}

// ------------------------------------------------------------------ Electrics

@Composable
fun ElectricsSheet(state: WorkspaceState) {
    val lights = state.level.furniture.filter { Catalog.item(it.catalogId)?.isLight == true }
    Sheet {
        SwitchRow("Night preview", "Daylight off; only the lamps that are on light the room", state.night) { state.night = it }
        if (lights.isEmpty()) {
            Hint(Icon.Bulb, "No lights on this level", "Add pendant or floor lamps, then switch them here.")
        } else {
            Column {
                lights.forEachIndexed { i, p ->
                    if (i > 0) Divider()
                    val label = Catalog.item(p.catalogId)?.label ?: "Light"
                    val room = state.level.rooms.firstOrNull { p.x >= it.x && p.x <= it.x + it.width && p.z >= it.z && p.z <= it.z + it.depth }
                    SwitchRow("$label${room?.let { " · ${it.name}" } ?: ""}", null, p.on) { on -> state.editLevel { it.withPiece(p.copy(on = on)) } }
                }
            }
        }
        FieldButton("Add a light", onClick = { state.catalogCategory = Category.Lighting; state.mode = Mode.Furnish }, icon = Icon.Plus, modifier = Modifier.fillMaxWidth())
    }
}

// ------------------------------------------------------------------ Sun

private val facings = listOf(180.0 to "South", 270.0 to "West", 0.0 to "North", 90.0 to "East")
private val places = listOf(48.15 to "Bratislava", 51.5 to "London", 40.4 to "Madrid", 59.9 to "Oslo")

@Composable
fun SunSheet(state: WorkspaceState) {
    val hours = state.season.hours
    val hour = hours[state.hourIndex.coerceIn(0, hours.lastIndex)]
    val p = Sun.position(state.season, hour.toDouble(), state.house.latitude)
    Sheet {
        Column(verticalArrangement = Arrangement.spacedBy(HB.S1)) {
            BasicText("%02d:00".format(hour), style = HBType.TitleLarge, modifier = Modifier.semantics { contentDescription = "$hour o'clock" })
            BasicText(
                if (p.elevationDeg < 0) "The sun is below the horizon" else "Sun ${p.elevationDeg.roundToInt()}° high, from the ${Sun.compass(p.azimuthDeg)}",
                style = HBType.Caption,
            )
        }
        Segmented(Sun.Season.entries, state.season, { it.label }, onSelect = {
            state.season = it
            state.hourIndex = if (it == Sun.Season.Summer) 3 else 1
            state.playing = false
        })
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
            Box(
                Modifier.size(48.dp).clip(PanelShape).background(HB.Ink)
                    .clickable(role = Role.Button) { state.playing = !state.playing }
                    .semantics { contentDescription = if (state.playing) "Pause" else "Play the day" },
                contentAlignment = Alignment.Center,
            ) { LucideIcon(if (state.playing) Icon.Pause else Icon.Play, HB.OnInk) }
            Chips(hours, hour, { it.toString() }, onSelect = { h -> state.playing = false; state.hourIndex = hours.indexOf(h) }, modifier = Modifier.weight(1f))
        }
        Divider()
        Row {
            BasicText("Daylight", style = HBType.Caption, modifier = Modifier.weight(1f))
            BasicText(Sun.daylight(state.season, state.house.latitude), style = HBType.Measure)
        }
        BasicText("Front of the house faces", style = HBType.Caption)
        Chips(facings, facings.firstOrNull { it.first == state.house.frontFacing } ?: facings.first(), { it.second }, onSelect = { f ->
            state.edit { it.copy(frontFacing = f.first) }
        })
        BasicText("Location", style = HBType.Caption)
        Chips(places, places.minByOrNull { kotlin.math.abs(it.first - state.house.latitude) } ?: places.first(), { it.second }, onSelect = { pl ->
            state.edit { it.copy(latitude = pl.first) }
        })
    }
}
