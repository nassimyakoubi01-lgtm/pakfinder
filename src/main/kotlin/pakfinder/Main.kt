package pakfinder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

/** Étape 0 : simple fenêtre pour vérifier que Gradle + Compose Desktop fonctionnent. */
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "PakFinder",
        state = rememberWindowState(size = DpSize(430.dp, 860.dp))
    ) {
        MaterialTheme {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("PakFinder")
            }
        }
    }
}