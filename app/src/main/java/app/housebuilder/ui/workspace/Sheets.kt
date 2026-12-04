package app.housebuilder.ui.workspace

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.housebuilder.model.ItemKind
import app.housebuilder.model.Room
import app.housebuilder.model.SampleBathroom
import app.housebuilder.model.SampleRoom
import app.housebuilder.model.Sun
import app.housebuilder.model.m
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
import kotlin.math.abs
import kotlin.math.roundToInt

object Paints {
    data class Paint(val name: String, val color: Color)

    /** Index 0 is the default plaster, which keeps the scene's own material. */
    val walls = listOf(
        Paint("Chalk", Color(0xFFF2F2F0)), Paint("Fog", Color(0xFFD9DBD9)), Paint("Sage", Color(0xFFB9C2B0)),
        Paint("Sand", Color(0xFFDCCBB2)), Paint("Clay", Color(0xFFC98F74)), Paint("Dusk", Color(0xFF8E9BAA)),
        Paint("Olive", Color(0xFF7D7F5E)), Paint("Graphite", Color(0xFF3E3F42)),
    )
    val floors = listOf(
        Paint("Light oak", Color(0xFFC9A87E)), Paint("Dark oak", Color(0xFF7A5A3C)),
        Paint("Stone", Color(0xFFD6D3CC)), Paint("Concrete", Color(0xFF9C9B95)),
    )
}

@Composable
private fun Sheet(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().glass().padding(HB.S4),
        verticalArrangement = Arrangement.spacedBy(HB.S4),
        content = content,
    )
}

@Composable
private fun SheetTitle(title: String, detail: String?, trailing: @Composable (() -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HB.S1)) {
            BasicText(title, style = HBType.Title)
            if (detail != null) BasicText(detail, style = HBType.Measure)
        }
        trailing?.invoke()
    }
}

// ------------------------------------------------------------------ Build

@Composable
fun BuildSheet(state: WorkspaceState, room: Room) {
    val item = room.item(state.selectedId)
    Sheet {
        if (item == null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(HB.S3)) {
                Box(Modifier.clip(PanelShape).background(HB.Field).padding(HB.S2)) { LucideIcon(Icon.Hand, HB.Ink) }
                Column(verticalArrangement = Arrangement.spacedBy(HB.S1)) {
                    BasicText("Tap a wall or a piece of furniture", style = HBType.Body)
                    BasicText("One finger orbits, pinch zooms, two fingers pan.", style = HBType.Caption)
                }
            }
        } else {
            SheetTitle(item.label, item.sizeLabel) {
                IconButton(Icon.Close, "Clear selection", onClick = { state.selectedId = null })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
                if (item.id == "sofa") {
                    FieldButton("Change size", onClick = { state.mode = Mode.Furnish }, icon = Icon.Ruler, modifier = Modifier.weight(1f))
                } else if (item.kind == ItemKind.Wall) {
                    FieldButton("Paint", onClick = { state.mode = Mode.Finish }, icon = Icon.Paint, modifier = Modifier.weight(1f))
                }
                InkButton("Done", onClick = { state.selectedId = null }, modifier = Modifier.weight(1f))
            }
        }
    }
}

// ------------------------------------------------------------------ Furnish

private enum class SofaPreset(val label: String, val width: Float?) {
    Two("2-seat", 1.8f), Three("3-seat", 2.2f), Four("4-seat", 2.6f), Custom("Custom", null)
}

private fun Float.step(by: Float, min: Float, max: Float): Float =
    ((this + by) * 100f).roundToInt().div(100f).coerceIn(min, max)

@Composable
fun FurnishSheet(state: WorkspaceState, room: Room) {
    val item = room.item(state.selectedId)
    Sheet {
        if (item != null && item.id != "sofa") {
            SheetTitle(item.label, item.sizeLabel) {
                IconButton(Icon.Close, "Clear selection", onClick = { state.selectedId = null })
            }
            BasicText("Sizes are editable for the sofa in this build; more pieces follow the same pattern.", style = HBType.Caption)
            FieldButton("Edit the sofa", onClick = { state.selectedId = "sofa" }, icon = Icon.Sofa, modifier = Modifier.fillMaxWidth())
            return@Sheet
        }
        val w = state.sofaWidth
        val d = state.sofaDepth
        val preset = SofaPreset.entries.firstOrNull { it.width != null && abs(it.width - w) < 0.001f && abs(d - 0.95f) < 0.001f }
            ?: SofaPreset.Custom
        SheetTitle("${SampleRoom.seatsFor(w)} sofa", "${m(w)} × ${m(d)} m")
        Segmented(SofaPreset.entries, preset, { it.label }, onSelect = { p ->
            if (p.width != null) { state.sofaWidth = p.width; state.sofaDepth = 0.95f }
            else state.sofaWidth = state.sofaWidth.step(0.1f, SampleRoom.SOFA_MIN_WIDTH, SampleRoom.SOFA_MAX_WIDTH)
            state.selectedId = "sofa"
        })
        Stepper(
            "Width", "${m(SampleRoom.SOFA_MIN_WIDTH)} to ${m(SampleRoom.SOFA_MAX_WIDTH)} m", "${m(w)} m",
            onMinus = { state.sofaWidth = w.step(-0.1f, SampleRoom.SOFA_MIN_WIDTH, SampleRoom.SOFA_MAX_WIDTH) },
            onPlus = { state.sofaWidth = w.step(0.1f, SampleRoom.SOFA_MIN_WIDTH, SampleRoom.SOFA_MAX_WIDTH) },
        )
        Divider()
        Stepper(
            "Depth", "${m(SampleRoom.SOFA_MIN_DEPTH)} to ${m(SampleRoom.SOFA_MAX_DEPTH)} m", "${m(d)} m",
            onMinus = { state.sofaDepth = d.step(-0.05f, SampleRoom.SOFA_MIN_DEPTH, SampleRoom.SOFA_MAX_DEPTH) },
            onPlus = { state.sofaDepth = d.step(0.05f, SampleRoom.SOFA_MIN_DEPTH, SampleRoom.SOFA_MAX_DEPTH) },
        )
    }
}

// ------------------------------------------------------------------ Finish

private enum class Surface(val label: String) { Walls("Walls"), Floor("Floor") }

@Composable
fun FinishSheet(state: WorkspaceState) {
    var surface by rememberSaveable { mutableStateOf(Surface.Walls) }
    Sheet {
        Segmented(Surface.entries, surface, { it.label }, onSelect = { surface = it })
        val paints = if (surface == Surface.Walls) Paints.walls else Paints.floors
        val selected = if (surface == Surface.Walls) state.wallPaint else state.floorFinish
        Row(verticalAlignment = Alignment.Bottom) {
            BasicText(if (surface == Surface.Walls) "Paint" else "Flooring", style = HBType.Title, modifier = Modifier.weight(1f))
            BasicText(paints[selected].name + if (surface == Surface.Walls) ", matte" else "", style = HBType.Caption)
        }
        paints.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                row.forEach { paint ->
                    val index = paints.indexOf(paint)
                    Swatch(
                        paint.name, paint.color, selected = index == selected,
                        onClick = { if (surface == Surface.Walls) state.wallPaint = index else state.floorFinish = index },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(4 - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

// ------------------------------------------------------------------ Plumbing

@Composable
fun PlumbingSheet(state: WorkspaceState) {
    Sheet {
        Segmented(listOf(false, true), state.showPlumbing, { if (it) "Plumbing" else "Fixtures" }, onSelect = {
            state.showPlumbing = it
            state.selectedId = null
        })
        if (!state.showPlumbing) {
            Column {
                listOf(
                    Triple("shower", "Walk-in shower", "Hot · cold · floor drain"),
                    Triple("toilet", "Toilet", "Cold · drain"),
                    Triple("vanity", "Basin and vanity", "Hot · cold · drain"),
                    Triple("bathtub", "Bathtub", "Hot · cold · drain"),
                ).forEachIndexed { i, (id, title, needs) ->
                    if (i > 0) Divider()
                    ListRow(Icon.Droplet, title, needs, selected = state.selectedId == id, onClick = {
                        state.selectedId = if (state.selectedId == id) null else id
                    })
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(HB.S4)) {
                Legend(Color(0xFF4D6B8C), "Cold inlet")
                Legend(Color(0xFFA65C42), "Hot inlet")
                Legend(Color(0xFF333336), "Drain outlet")
            }
            Column {
                SampleBathroom.points.forEachIndexed { i, p ->
                    if (i > 0) Divider()
                    ListRow(Icon.Droplet, p.label, p.detail)
                }
            }
        }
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
fun ElectricsSheet(state: WorkspaceState, room: Room) {
    Sheet {
        Segmented(listOf(false, true), state.night, { if (it) "Night" else "Points" }, onSelect = {
            state.night = it
            state.selectedId = null
        })
        if (!state.night) {
            val points = room.items.filter { it.kind == ItemKind.Point || it.kind == ItemKind.Light }
            BasicText(
                "${points.count { it.id.startsWith("socket") }} sockets · ${points.count { it.id.startsWith("switch") }} switches · " +
                    "${points.count { it.kind == ItemKind.Light }} ceiling lights",
                style = HBType.Caption,
            )
            Column {
                points.take(4).forEachIndexed { i, item ->
                    if (i > 0) Divider()
                    val icon = when {
                        item.kind == ItemKind.Light -> Icon.Bulb
                        item.id.startsWith("switch") -> Icon.Zap
                        else -> Icon.Plug
                    }
                    ListRow(icon, item.label, item.sizeLabel, selected = state.selectedId == item.id, onClick = {
                        state.selectedId = if (state.selectedId == item.id) null else item.id
                    })
                }
            }
        } else {
            Column {
                SwitchRow("Living room pendant", "Switch by the hall door", state.livingLampOn) { state.livingLampOn = it }
                Divider()
                SwitchRow("Dining pendant", "Switch by the window", state.diningLampOn) { state.diningLampOn = it }
            }
        }
    }
}

// ------------------------------------------------------------------ Sun

@Composable
fun SunSheet(state: WorkspaceState) {
    val hours = state.season.hours
    val hour = hours[state.hourIndex.coerceIn(0, hours.lastIndex)]
    val p = Sun.position(state.season, hour.toDouble())
    Sheet {
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HB.S1)) {
                BasicText("%02d:00".format(hour), style = HBType.TitleLarge, modifier = Modifier.semantics { contentDescription = "$hour o'clock" })
                BasicText("Sun ${p.elevationDeg.roundToInt()}° high, from the ${Sun.compass(p.azimuthDeg)}", style = HBType.Caption)
            }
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
            Chips(hours, hour, { it.toString() }, onSelect = { h ->
                state.playing = false
                state.hourIndex = hours.indexOf(h)
            }, modifier = Modifier.weight(1f))
        }
        Divider()
        Row {
            BasicText("Daylight", style = HBType.Caption, modifier = Modifier.weight(1f))
            BasicText(Sun.daylight(state.season), style = HBType.Measure)
        }
        BasicText("Bratislava · 48° N · the front of the house faces south", style = HBType.Caption)
    }
}
