package app.housebuilder.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import app.housebuilder.data.HouseRepository
import app.housebuilder.data.Samples
import app.housebuilder.ui.houses.HousesScreen
import app.housebuilder.ui.theme.HB
import app.housebuilder.ui.workspace.Workspace

/** Your houses → open a house → the workspace; the menu button or system Back returns. */
@Composable
fun App() {
    val context = LocalContext.current
    val repo = remember { HouseRepository(context.applicationContext) }
    var houses by remember { mutableStateOf(repo.list()) }
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    fun refresh() { houses = repo.list() }

    val open = openId?.let { id -> houses.firstOrNull { it.id == id } ?: repo.get(id) }
    Crossfade(targetState = open, animationSpec = tween(HB.DurationMs), label = "screen") { house ->
        if (house == null) {
            HousesScreen(
                houses = houses,
                onOpen = { openId = it.id },
                onNew = {
                    val new = Samples.newHouse("House ${houses.size + 1}")
                    repo.save(new)
                    refresh()
                    openId = new.id
                },
                onRename = { h, name -> repo.save(h.copy(name = name, updatedAt = System.currentTimeMillis())); refresh() },
                onDelete = { h -> repo.delete(h.id); refresh() },
            )
        } else {
            Workspace(
                house = house,
                onSave = { repo.save(it) },
                onBack = { refresh(); openId = null },
            )
        }
    }
}
