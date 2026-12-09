package pakfinder

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Écran "Historique" (maquette 3) : relancer en un clic, supprimer un élément ou tout effacer. */
@Composable
fun HistoryScreen(state: AppState) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            "Historique",
            actions = {
                if (state.history.isNotEmpty()) {
                    TextButton(onClick = { state.clearHistory() }) { Text("Tout effacer", color = Palette.Red) }
                }
            }
        )
        if (state.history.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Aucune recherche pour le moment.\nCherchez une adresse ou appliquez des filtres sur la carte.",
                    color = Palette.Muted
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(state.history, key = { it.at.toString() + it.title + it.filters.hashCode() }) { entry ->
                    Row(
                        Modifier.fillMaxWidth().clickable { state.replay(entry) }.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.History, contentDescription = null, tint = Palette.Blue)
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(entry.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text("${entry.filters.summary()} · ${dayLabel(entry.at)}", fontSize = 13.sp, color = Palette.Muted)
                        }
                        IconButton(onClick = { state.deleteHistory(entry) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Supprimer cet élément")
                        }
                    }
                    Divider()
                }
            }
        }
    }
}