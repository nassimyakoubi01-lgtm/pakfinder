package pakfinder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Écran "Signaler une place" (maquette 2) : type, catégorie, note optionnelle, position GPS. */
@Composable
fun ReportScreen(state: AppState) {
    var type by remember { mutableStateOf(SpotType.FREE) }
    var category by remember { mutableStateOf(SpotCategory.STANDARD) }
    var note by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Signaler une place", onClose = { state.screen = Screen.MAP })
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionTitle("Position")
            Surface(shape = RoundedCornerShape(12.dp), color = Palette.Chip, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Position actuelle (GPS)", fontSize = 15.sp)
                        Text(MapData.nearestStreetName(state.userPosition), fontSize = 12.sp, color = Palette.Muted)
                    }
                }
            }

            SectionTitle("Type")
            ChipRow(SpotType.entries, { it.label }, { it == type }) { type = it }

            SectionTitle("Catégorie")
            ChipRow(SpotCategory.entries, { it.label }, { it == category }) { category = it }

            SectionTitle("Note (optionnelle)")
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 80) note = it },
                placeholder = { Text("Ex. : devant la boulangerie") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("${note.length}/80", fontSize = 11.sp, color = Palette.Muted)
            Text(
                "Le signalement disparaîtra automatiquement après $EXPIRATION_MINUTES minutes.",
                fontSize = 12.sp, color = Palette.Muted
            )
        }
        Surface(elevation = 8.dp) {
            DarkButton("Publier", Modifier.fillMaxWidth().padding(16.dp)) {
                state.report(type, category, note.trim())
            }
        }
    }
}