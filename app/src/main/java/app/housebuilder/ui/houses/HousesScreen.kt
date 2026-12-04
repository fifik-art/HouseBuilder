package app.housebuilder.ui.houses

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.housebuilder.model.Finishes
import app.housebuilder.model.House
import app.housebuilder.ui.components.Divider
import app.housebuilder.ui.components.FieldButton
import app.housebuilder.ui.components.Icon
import app.housebuilder.ui.components.IconButton
import app.housebuilder.ui.components.InkButton
import app.housebuilder.ui.components.LucideIcon
import app.housebuilder.ui.components.PanelShape
import app.housebuilder.ui.components.glass
import app.housebuilder.ui.theme.HB
import app.housebuilder.ui.theme.HBType
import kotlin.math.max
import kotlin.math.min

/** "Your houses": the most recent house as a hero card, the rest as a list. All saved on the phone. */
@Composable
fun HousesScreen(
    houses: List<House>,
    onOpen: (House) -> Unit,
    onNew: () -> Unit,
    onRename: (House, String) -> Unit,
    onDelete: (House) -> Unit,
) {
    var managing by remember { mutableStateOf<House?>(null) }
    Box(Modifier.fillMaxSize().background(HB.Bg)) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = HB.S4, vertical = HB.S2),
        ) {
            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicText("Your houses", style = HBType.TitleLarge, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(HB.S4))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(HB.S4)) {
                val hero = houses.firstOrNull()
                if (hero == null) {
                    BasicText("No houses yet. Start one below.", style = HBType.Body)
                } else {
                    Column(
                        Modifier.fillMaxWidth().clickable(role = Role.Button) { onOpen(hero) }.semantics { contentDescription = "Open ${hero.name}" },
                        verticalArrangement = Arrangement.spacedBy(HB.S3),
                    ) {
                        PlanThumb(hero, Modifier.fillMaxWidth().aspectRatio(358f / 240f))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HB.S1)) {
                                BasicText(hero.name, style = HBType.TitleLarge)
                                BasicText(meta(hero), style = HBType.Caption)
                            }
                            IconButton(Icon.Settings, "Rename or delete ${hero.name}", onClick = { managing = hero })
                            Spacer(Modifier.size(HB.S2))
                            Box(Modifier.clip(PanelShape).background(HB.Ink).padding(horizontal = HB.S4, vertical = HB.S2)) {
                                BasicText("Open", style = HBType.Label.copy(color = HB.OnInk))
                            }
                        }
                    }
                }
                if (houses.size > 1) {
                    Column {
                        BasicText("Earlier", style = HBType.Caption, modifier = Modifier.padding(bottom = HB.S1))
                        houses.drop(1).forEach { house ->
                            Divider()
                            Row(
                                Modifier.fillMaxWidth().clickable(role = Role.Button) { onOpen(house) }.padding(vertical = HB.S3),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(HB.S3),
                            ) {
                                PlanThumb(house, Modifier.size(64.dp))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HB.S1)) {
                                    BasicText(house.name, style = HBType.Label)
                                    BasicText(meta(house), style = HBType.Caption)
                                }
                                IconButton(Icon.Settings, "Rename or delete ${house.name}", onClick = { managing = house })
                            }
                        }
                    }
                }
            }
            InkButton("Start a new house", onClick = onNew, icon = Icon.Plus, modifier = Modifier.fillMaxWidth().padding(top = HB.S3))
        }

        managing?.let { house ->
            Box(
                Modifier.fillMaxSize().background(Color(0x66141416)).clickable(role = Role.Button) { managing = null },
                contentAlignment = Alignment.BottomCenter,
            ) {
                ManagePanel(
                    house,
                    onRename = { onRename(house, it); managing = null },
                    onDelete = { onDelete(house); managing = null },
                    onClose = { managing = null },
                )
            }
        }
    }
}

@Composable
private fun ManagePanel(house: House, onRename: (String) -> Unit, onDelete: () -> Unit, onClose: () -> Unit) {
    var name by remember(house.id) { mutableStateOf(house.name) }
    var confirmDelete by remember(house.id) { mutableStateOf(false) }
    Column(
        Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(HB.S3)
            .fillMaxWidth()
            .glass()
            .clickable(enabled = false) {}
            .padding(HB.S4),
        verticalArrangement = Arrangement.spacedBy(HB.S4),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText("House name", style = HBType.Title, modifier = Modifier.weight(1f))
            IconButton(Icon.Close, "Close", onClick = onClose)
        }
        BasicTextField(
            value = name,
            onValueChange = { name = it.take(40) },
            singleLine = true,
            textStyle = HBType.Body,
            cursorBrush = SolidColor(HB.Ink),
            modifier = Modifier.fillMaxWidth().clip(PanelShape).background(HB.Field).padding(HB.S3)
                .semantics { contentDescription = "House name" },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
            FieldButton(
                if (confirmDelete) "Tap again to delete" else "Delete house",
                onClick = { if (confirmDelete) onDelete() else confirmDelete = true },
                icon = Icon.Trash, modifier = Modifier.weight(1f),
            )
            InkButton("Save", onClick = { if (name.isNotBlank()) onRename(name.trim()) }, modifier = Modifier.weight(1f))
        }
    }
}

private fun meta(h: House): String {
    val levels = "${h.levels.size} level${if (h.levels.size > 1) "s" else ""}"
    val days = ((System.currentTimeMillis() - h.updatedAt) / 86_400_000L).toInt()
    val edited = when (days) { 0 -> "Edited today"; 1 -> "Edited yesterday"; else -> "Edited $days days ago" }
    return "$levels · ${"%.0f".format(h.area)} m² · $edited"
}

/** A small floor plan of the ground floor, drawn from the saved rooms. */
@Composable
private fun PlanThumb(house: House, modifier: Modifier) {
    val rooms = house.levels.first().rooms
    Canvas(modifier.clip(PanelShape).background(Color(0xFFF7F7F5))) {
        if (rooms.isEmpty()) return@Canvas
        val x0 = rooms.minOf { it.x }; val z0 = rooms.minOf { it.z }
        val x1 = rooms.maxOf { it.x + it.width }; val z1 = rooms.maxOf { it.z + it.depth }
        val pad = min(size.width, size.height) * 0.14f
        val scale = min((size.width - 2 * pad) / max(0.1f, x1 - x0), (size.height - 2 * pad) / max(0.1f, z1 - z0))
        val ox = (size.width - (x1 - x0) * scale) / 2f
        val oz = (size.height - (z1 - z0) * scale) / 2f
        val stroke = max(1.5f, scale * 0.12f)
        rooms.forEach { r ->
            val path = Path()
            r.corners().forEachIndexed { i, (cx, cz) ->
                val p = Offset(ox + (cx - x0) * scale, oz + (cz - z0) * scale)
                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            path.close()
            val floor = if (r.floorFinish != 0) Color(Finishes.floors[r.floorFinish.coerceIn(0, Finishes.floors.lastIndex)].argb) else Color.White
            drawPath(path, floor.copy(alpha = 0.55f))
            drawPath(path, HB.Ink, style = Stroke(width = stroke))
        }
    }
}

@Suppress("unused")
@Composable
private fun Chevron() = LucideIcon(Icon.ChevronRight, HB.Text3, size = 18.dp)
