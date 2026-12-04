package app.housebuilder.ui.build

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import app.housebuilder.model.Item
import app.housebuilder.model.Room
import app.housebuilder.model.SampleRoom
import app.housebuilder.scene.RoomScene
import app.housebuilder.ui.components.FieldButton
import app.housebuilder.ui.components.Icon
import app.housebuilder.ui.components.IconButton
import app.housebuilder.ui.components.InkButton
import app.housebuilder.ui.components.LucideIcon
import app.housebuilder.ui.components.PanelShape
import app.housebuilder.ui.components.glass
import app.housebuilder.ui.theme.HB
import app.housebuilder.ui.theme.HBType

/** The workspace modes from the design's mode bar. Only Build is built so far. */
private enum class Mode(val label: String, val icon: Icon, val ready: Boolean) {
    Build("Build", Icon.Box, true),
    Furnish("Furnish", Icon.Sofa, false),
    Finish("Finish", Icon.Paint, false),
    Plumbing("Plumbing", Icon.Droplet, false),
    Electrics("Electrics", Icon.Zap, false),
    Sun("Sun", Icon.Sun, false),
}

@Composable
fun BuildScreen(room: Room = remember { SampleRoom.livingRoom() }) {
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    val selected = room.item(selectedId)

    Box(
        Modifier
            .fillMaxSize()
            // The gallery backdrop: bright upper left, falling into soft shade on the right.
            .background(Brush.linearGradient(listOf(HB.BgLight, Color(0xFFF2F2F0), Color(0xFFE1E1DF), HB.BgShade))),
    ) {
        RoomScene(
            room = room,
            selectedId = selectedId,
            onSelect = { selectedId = it },
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = HB.S3, vertical = HB.S2),
        ) {
            Header(room)
            Spacer(Modifier.height(HB.S3))
            ModeBar(onUnavailable = { notice = "$it is designed and comes next in the build." })
            Spacer(Modifier.weight(1f))
            AnimatedContent(
                targetState = selected,
                transitionSpec = { fadeIn(tween(HB.DurationMs)) togetherWith fadeOut(tween(HB.DurationMs)) },
                label = "selection",
            ) { item ->
                if (item != null) SelectionSheet(item, onDone = { selectedId = null })
                else HintSheet(notice)
            }
        }
    }
}

@Composable
private fun Header(room: Room) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = HB.S1),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(Icon.Menu, "Your houses", onClick = { /* Houses screen comes next */ })
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BasicText("Maple St.", style = HBType.Title)
            BasicText("${room.name} · ${room.areaLabel}", style = HBType.Caption)
        }
        IconButton(Icon.Share, "Share this house", onClick = { /* Sharing comes later */ })
    }
}

@Composable
private fun ModeBar(onUnavailable: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().glass().padding(HB.S1),
        horizontalArrangement = Arrangement.spacedBy(HB.S1),
    ) {
        Mode.entries.forEach { mode ->
            val active = mode == Mode.Build
            Column(
                Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(PanelShape)
                    .background(if (active) HB.Ink else Color.Transparent)
                    .clickable(role = Role.Tab) { if (!mode.ready) onUnavailable(mode.label) }
                    .semantics {
                        selected = active
                        if (!mode.ready) stateDescription = "Coming next"
                    },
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

@Composable
private fun HintSheet(notice: String?) {
    Row(
        Modifier.fillMaxWidth().glass().padding(HB.S4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HB.S3),
    ) {
        Box(
            Modifier.clip(PanelShape).background(HB.Field).padding(HB.S2),
            contentAlignment = Alignment.Center,
        ) { LucideIcon(Icon.Hand, HB.Ink) }
        Column(verticalArrangement = Arrangement.spacedBy(HB.S1)) {
            BasicText("Tap a wall or a piece of furniture", style = HBType.Body)
            BasicText(
                notice ?: "Drag with one finger to orbit, pinch to zoom, two fingers to pan.",
                style = HBType.Caption,
            )
        }
    }
}

@Composable
private fun SelectionSheet(item: Item, onDone: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .glass()
            .padding(HB.S4)
            .semantics { contentDescription = "Selected: ${item.label}, ${item.sizeLabel}" },
        verticalArrangement = Arrangement.spacedBy(HB.S4),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(HB.S3)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HB.S1)) {
                BasicText(item.label, style = HBType.Title)
                BasicText(item.sizeLabel, style = HBType.Measure)
            }
            IconButton(Icon.Close, "Clear selection", onClick = onDone)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
            FieldButton("Change size", onClick = { /* Size editor: see design 5b */ }, icon = Icon.Ruler, modifier = Modifier.weight(1f))
            InkButton("Done", onClick = onDone, modifier = Modifier.weight(1f))
        }
    }
}
