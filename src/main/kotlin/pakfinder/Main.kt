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

        Scaffold(
            scaffoldState = scaffoldState,
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (state.screen) {
                    Screen.MAP -> MapScreen(state)
                    Screen.REPORT -> ReportScreen(state)
                    Screen.FILTERS -> FiltersScreen(state)
                }
            }
        }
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