package pakfinder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Réglages : simuler la position GPS (pas de vrai GPS sur un PC) et recharger la démo. */
@Composable
fun SettingsScreen(state: AppState) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Réglages")
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionTitle("Position GPS simulée")
            Text(
                "Choisissez où vous vous trouvez.",
                fontSize = 13.sp, color = Palette.Muted
            )
            ChipRow(MapData.landmarks, { it.name }, { it == state.userPlace }) { state.changeUserPlace(it) }

            SectionTitle("Données de démonstration")
            OutlinedButton(onClick = { state.loadDemoSpots(); state.message = "Signalements de démonstration rechargés" }, modifier = Modifier.fillMaxWidth()) {
                Text("Recharger les signalements de démo")
            }
            Text(
                "Les signalements expirent après $EXPIRATION_MINUTES minutes : ce bouton permet de repartir avec de nouvelles places fraîches.",
                fontSize = 12.sp, color = Palette.Muted
            )
        }
    }
}