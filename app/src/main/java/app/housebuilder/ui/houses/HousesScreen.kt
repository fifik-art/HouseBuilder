package app.housebuilder.ui.houses

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.housebuilder.R
import app.housebuilder.ui.components.Divider
import app.housebuilder.ui.components.Icon
import app.housebuilder.ui.components.IconButton
import app.housebuilder.ui.components.InkButton
import app.housebuilder.ui.components.LucideIcon
import app.housebuilder.ui.components.PanelShape
import app.housebuilder.ui.theme.HB
import app.housebuilder.ui.theme.HBType

private data class House(val name: String, val meta: String, @DrawableRes val image: Int)

private val houses = listOf(
    House("Maple St.", "3 levels · 96 m² · Edited today", R.drawable.house_maple),
    House("Garden studio", "1 level · 18 m² · Edited 3 days ago", R.drawable.house_studio),
    House("Lake cabin", "2 levels · 52 m² · Draft", R.drawable.house_cabin),
)

/** "Your houses": a hero card for the most recent house, the rest as a list with dividers. */
@Composable
fun HousesScreen(onOpen: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(HB.Bg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = HB.S4, vertical = HB.S2),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BasicText("Your houses", style = HBType.TitleLarge, modifier = Modifier.weight(1f))
            IconButton(Icon.Settings, "Settings", onClick = {})
        }
        Spacer(Modifier.height(HB.S5))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(HB.S4)) {
            val hero = houses.first()
            Column(
                Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOpen).semantics { contentDescription = "Open ${hero.name}" },
                verticalArrangement = Arrangement.spacedBy(HB.S3),
            ) {
                Image(
                    painter = painterResource(hero.image),
                    contentDescription = "White model of the ${hero.name} house",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().aspectRatio(358f / 260f).clip(PanelShape),
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HB.S1)) {
                        BasicText(hero.name, style = HBType.TitleLarge)
                        BasicText(hero.meta, style = HBType.Caption)
                    }
                    Box(Modifier.clip(PanelShape).background(HB.Ink).padding(horizontal = HB.S4, vertical = HB.S2)) {
                        BasicText("Open", style = HBType.Label.copy(color = HB.OnInk))
                    }
                }
            }
            Column {
                BasicText("Earlier", style = HBType.Caption, modifier = Modifier.padding(bottom = HB.S1))
                houses.drop(1).forEach { house ->
                    Divider()
                    Row(
                        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOpen).padding(vertical = HB.S3),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(HB.S3),
                    ) {
                        Image(
                            painter = painterResource(house.image),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(64.dp).clip(PanelShape),
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HB.S1)) {
                            BasicText(house.name, style = HBType.Label)
                            BasicText(house.meta, style = HBType.Caption)
                        }
                        LucideIcon(Icon.ChevronRight, HB.Text3, size = 18.dp)
                    }
                }
            }
        }
        InkButton("Start a new house", onClick = onOpen, icon = Icon.Plus, modifier = Modifier.fillMaxWidth().padding(top = HB.S3))
    }
}
