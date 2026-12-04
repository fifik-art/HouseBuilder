package app.housebuilder.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.housebuilder.ui.theme.HB
import app.housebuilder.ui.theme.HBType

val PanelShape = RoundedCornerShape(HB.Radius)

/** The floating panel used for sheets and bars: dense white, hairline edge, soft shadow. */
fun Modifier.glass(elevation: Boolean = true): Modifier = this
    .then(if (elevation) Modifier.shadow(12.dp, PanelShape, ambientColor = Color(0x22141416), spotColor = Color(0x22141416)) else Modifier)
    .clip(PanelShape)
    .background(HB.Surface)
    .border(width = 1.dp, color = Color(0xE6FFFFFF), shape = PanelShape)

@Composable
fun IconButton(icon: Icon, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(HB.Touch)
            .glass()
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { LucideIcon(icon, HB.Ink) }
}

@Composable
fun InkButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: Icon? = null) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(PanelShape)
            .background(HB.Ink)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = HB.S4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HB.S2, Alignment.CenterHorizontally),
    ) {
        if (icon != null) LucideIcon(icon, HB.OnInk, size = 18.dp)
        BasicText(text, style = HBType.Label.copy(color = HB.OnInk))
    }
}

@Composable
fun FieldButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: Icon? = null) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(PanelShape)
            .background(HB.Field)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = HB.S4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HB.S2, Alignment.CenterHorizontally),
    ) {
        if (icon != null) LucideIcon(icon, HB.Ink, size = 18.dp)
        BasicText(text, style = HBType.Label)
    }
}

