package pakfinder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.Icon
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.delay
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun App(state: AppState = remember { AppState() }) {
    PakTheme {
        val scaffoldState = rememberScaffoldState()

        // Horloge : met à jour les couleurs de fraîcheur et fait expirer les signalements.
        LaunchedEffect(Unit) {
            while (true) {
                delay(5_000)
                state.tick()
            }
        }

        // Messages courts (Snackbar) émis par l'état.
        LaunchedEffect(state.message) {
            state.message?.let {
                scaffoldState.snackbarHostState.showSnackbar(it)
                state.message = null
            }
        }

        val inMain = state.screen == Screen.MAP || state.screen == Screen.HISTORY || state.screen == Screen.SETTINGS
        Scaffold(
            scaffoldState = scaffoldState,
            bottomBar = { if (inMain) NavBar(state) }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (state.screen) {
                    Screen.MAP -> MapScreen(state)
                    Screen.REPORT -> ReportScreen(state)
                    Screen.FILTERS -> FiltersScreen(state)
                    Screen.HISTORY -> HistoryScreen(state)
                    Screen.SETTINGS -> SettingsScreen(state)
                }
            }
        }
    }
}

@Composable
private fun NavBar(state: AppState) {
    BottomNavigation(backgroundColor = Color.White, contentColor = Palette.Muted) {
        BottomNavigationItem(
            selected = state.screen == Screen.MAP,
            onClick = { state.screen = Screen.MAP },
            icon = { Icon(Icons.Filled.Map, contentDescription = null) },
            label = { Text("Carte") },
            selectedContentColor = Palette.Blue
        )
        BottomNavigationItem(
            selected = state.screen == Screen.HISTORY,
            onClick = { state.screen = Screen.HISTORY },
            icon = { Icon(Icons.Filled.History, contentDescription = null) },
            label = { Text("Historique") },
            selectedContentColor = Palette.Blue
        )
        BottomNavigationItem(
            selected = state.screen == Screen.SETTINGS,
            onClick = { state.screen = Screen.SETTINGS },
            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
            label = { Text("Réglages") },
            selectedContentColor = Palette.Blue
        )
    }
}

@Preview
@Composable
fun AppPreview() {
    App()
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "PakFinder",
        state = rememberWindowState(size = DpSize(430.dp, 720.dp))
    ) {
        App()
    }
}