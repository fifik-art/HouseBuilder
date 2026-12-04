package app.housebuilder.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import app.housebuilder.ui.theme.HB
import app.housebuilder.ui.theme.HBType

/** Segmented control: equal-width options in a field-grey track, the chosen one lifted in white. */
@Composable
fun <T> Segmented(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(PanelShape).background(HB.Field).padding(HB.S1),
        horizontalArrangement = Arrangement.spacedBy(HB.S1),
    ) {
        options.forEach { option ->
            val on = option == selected
            val bg by animateColorAsState(if (on) HB.SurfaceSolid else Color.Transparent, tween(HB.DurationMs), label = "seg")
            Box(
                Modifier
                    .weight(1f)
                    .height(40.dp)
                    .then(if (on) Modifier.shadow(2.dp, PanelShape) else Modifier)
                    .clip(PanelShape)
                    .background(bg)
                    .clickable(role = Role.Tab) { onSelect(option) }
                    .semantics { this.selected = on },
                contentAlignment = Alignment.Center,
            ) { BasicText(label(option), style = HBType.Label.copy(color = if (on) HB.Ink else HB.Text2), maxLines = 1) }
        }
    }
}

/** A row of pill chips; the selected one is ink. */
@Composable
fun <T> Chips(options: List<T>, selected: T?, label: (T) -> String, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(HB.S2)) {
        options.forEach { option ->
            val on = option == selected
            Box(
                Modifier
                    .height(36.dp)
                    .clip(PanelShape)
                    .background(if (on) HB.Ink else HB.Field)
                    .clickable(role = Role.RadioButton) { onSelect(option) }
                    .semantics { this.selected = on }
                    .padding(horizontal = HB.S4),
                contentAlignment = Alignment.Center,
            ) { BasicText(label(option), style = HBType.Label.copy(color = if (on) HB.OnInk else HB.Ink)) }
        }
    }
}

/** Label on the left, − value + on the right. */
@Composable
fun Stepper(label: String, hint: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HB.S1)) {
            BasicText(label, style = HBType.Body)
            BasicText(hint, style = HBType.Caption)
        }
        Row(
            Modifier.clip(PanelShape).background(HB.Field).padding(HB.S1),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HB.S1),
        ) {
            StepButton(Icon.Minus, "Decrease ${label.lowercase()}", onMinus)
            BasicText(value, style = HBType.Body.copy(fontFamily = app.housebuilder.ui.theme.HBType.Mono), modifier = Modifier.width(64.dp).semantics { contentDescription = "$label $value" })
            StepButton(Icon.Plus, "Increase ${label.lowercase()}", onPlus)
        }
    }
}

@Composable
private fun StepButton(icon: Icon, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(PanelShape).background(HB.SurfaceSolid)
            .clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { LucideIcon(icon, HB.Ink, size = 18.dp) }
}

/** On/off switch with its label. */
@Composable
fun SwitchRow(label: String, hint: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    val knob by animateDpAsState(if (checked) 20.dp else 0.dp, tween(HB.DurationMs), label = "knob")
    val track by animateColorAsState(if (checked) HB.Ink else Color(0xFFC4C4C2), tween(HB.DurationMs), label = "track")
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onChange(!checked) }
            .semantics { stateDescription = if (checked) "On" else "Off" }
            .padding(vertical = HB.S2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HB.S1)) {
            BasicText(label, style = HBType.Body)
            if (hint != null) BasicText(hint, style = HBType.Caption)
        }
        Box(Modifier.width(52.dp).height(32.dp).clip(PanelShape).background(track).padding(HB.S1)) {
            Box(Modifier.offset(x = knob).size(24.dp).shadow(1.dp, PanelShape).clip(PanelShape).background(HB.SurfaceSolid))
        }
    }
}

/** Colour swatch with its name underneath. */
@Composable
fun Swatch(name: String, color: Color, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.clickable(role = Role.RadioButton, onClick = onClick).semantics { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(HB.S2),
    ) {
        Box(
            Modifier
                .size(48.dp)
                .then(if (selected) Modifier.border(2.dp, HB.Ink, PanelShape).padding(4.dp) else Modifier)
                .clip(PanelShape)
                .background(color)
                .border(1.dp, HB.Line, PanelShape),
        )
        BasicText(name, style = HBType.Caption.copy(color = if (selected) HB.Ink else HB.Text2))
    }
}

/** Thin divider between list rows. */
@Composable
fun Divider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(HB.Line))
}

/** A list row: icon tile, title and detail, chevron. */
@Composable
fun ListRow(icon: Icon, title: String, detail: String, selected: Boolean = false, onClick: (() -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .semantics { this.selected = selected }
            .padding(vertical = HB.S3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HB.S3),
    ) {
        Box(
            Modifier.size(40.dp).clip(PanelShape).background(if (selected) HB.Ink else HB.Field),
            contentAlignment = Alignment.Center,
        ) { LucideIcon(icon, if (selected) HB.OnInk else HB.Ink, size = 18.dp) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HB.S1)) {
            BasicText(title, style = HBType.Label)
            BasicText(detail, style = HBType.Caption)
        }
        if (onClick != null) LucideIcon(Icon.ChevronRight, HB.Text3, size = 18.dp)
    }
}
