package pakfinder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Slider
import androidx.compose.material.SliderDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Écran des filtres (README 2.3) : type, catégorie, distance, fraîcheur. */
@Composable
fun FiltersScreen(state: AppState) {
    var draft by remember { mutableStateOf(state.filters) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            "Filtres",
            onClose = { state.screen = Screen.MAP },
            actions = { TextButton(onClick = { draft = SpotFilters() }) { Text("Réinitialiser", color = Palette.Red) } }
        )
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionTitle("Type (aucun choix = tous)")
            ChipRow(SpotType.entries, { it.label }, { it in draft.types }) { t ->
                draft = draft.copy(types = if (t in draft.types) draft.types - t else draft.types + t)
            }

            SectionTitle("Catégorie (aucun choix = toutes)")
            ChipRow(SpotCategory.entries, { it.label }, { it in draft.categories }) { c ->
                draft = draft.copy(categories = if (c in draft.categories) draft.categories - c else draft.categories + c)
            }

            SectionTitle("Distance maximale : ${formatDistance(draft.maxDistance)}")
            val steps = DISTANCES.size - 1
            Slider(
                value = DISTANCES.indexOf(draft.maxDistance).coerceAtLeast(0).toFloat(),
                onValueChange = { draft = draft.copy(maxDistance = DISTANCES[it.roundToInt().coerceIn(0, steps)]) },
                valueRange = 0f..steps.toFloat(),
                steps = steps - 1,
                colors = SliderDefaults.colors(thumbColor = Palette.Blue, activeTrackColor = Palette.Blue)
            )
            ChipRow(DISTANCES, { formatDistance(it) }, { it == draft.maxDistance }) { draft = draft.copy(maxDistance = it) }

            SectionTitle("Fraîcheur du signalement")
            ChipRow(FRESHNESS_OPTIONS, { "moins de $it min" }, { it == draft.maxAgeMinutes }) { draft = draft.copy(maxAgeMinutes = it) }

            Text(
                "${state.spots.count { !it.isExpired(state.now) && draft.matches(it, state.zoneCenter, state.now) }} place(s) correspondent à ces filtres autour de « ${state.zoneLabel} ».",
                fontSize = 13.sp, color = Palette.Muted
            )
        }
        Surface(elevation = 8.dp) {
            DarkButton("Appliquer", Modifier.fillMaxWidth().padding(16.dp)) { state.applyFilters(draft) }
        }
    }
}