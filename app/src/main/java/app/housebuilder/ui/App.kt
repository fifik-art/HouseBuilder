package app.housebuilder.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import app.housebuilder.ui.houses.HousesScreen
import app.housebuilder.ui.theme.HB
import app.housebuilder.ui.workspace.Workspace

private enum class Screen { Houses, Workspace }

/** Your houses → open a house → the workspace; the menu button or system Back returns. */
@Composable
fun App() {
    var screen by rememberSaveable { mutableStateOf(Screen.Houses) }
    Crossfade(targetState = screen, animationSpec = tween(HB.DurationMs), label = "screen") { current ->
        when (current) {
            Screen.Houses -> HousesScreen(onOpen = { screen = Screen.Workspace })
            Screen.Workspace -> Workspace(onBack = { screen = Screen.Houses })
        }
    }
}
