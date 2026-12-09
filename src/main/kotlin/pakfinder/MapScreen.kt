package pakfinder

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Divider
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.ExperimentalComposeUiApi

@Composable
fun MapScreen(state: AppState) {
    Box(Modifier.fillMaxSize()) {
        MapCanvas(state)

        // Barre de recherche + bouton filtres (maquette 1)
        Column(Modifier.align(Alignment.TopCenter).padding(12.dp).fillMaxWidth()) {
            SearchBar(state)
            if (state.suggestionsOpen) Suggestions(state)
            if (state.filters.isActive || state.zoneLabel != MY_POSITION) ZoneChip(state)
        }

        // Boutons zoom et recentrage
        Column(
            Modifier.align(Alignment.CenterEnd).padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RoundButton(Icons.Filled.Add, "Zoom avant") { state.zoomIn() }
            RoundButton(Icons.Filled.Remove, "Zoom arrière") { state.zoomOut() }
            RoundButton(Icons.Filled.MyLocation, "Recentrer sur ma position", tint = Palette.Blue) { state.recenter() }
        }

        // Légende des couleurs
        Legend(Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 150.dp))

        // Bas : fiche de la place sélectionnée + bouton signaler
        Column(
            Modifier.align(Alignment.BottomCenter).padding(12.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            state.selectedSpot()?.let { SpotCard(it, state) }
            DarkButton("+ Signaler une place", Modifier.fillMaxWidth()) { state.screen = Screen.REPORT }
        }
    }
}

@Composable
private fun RoundButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, tint: Color = Color.Black, onClick: () -> Unit) {
    Surface(shape = CircleShape, elevation = 4.dp, color = Color.White) {
        IconButton(onClick = onClick, modifier = Modifier.size(44.dp)) {
            Icon(icon, contentDescription = description, tint = tint)
        }
    }
}

@Composable
private fun SearchBar(state: AppState) {
    Surface(shape = RoundedCornerShape(14.dp), elevation = 4.dp, color = Color.White) {
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = state.query,
                onValueChange = { state.query = it; state.suggestionsOpen = it.isNotBlank() },
                placeholder = { Text("Rechercher une adresse") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { state.query = ""; state.suggestionsOpen = false }) {
                            Icon(Icons.Filled.Close, contentDescription = "Effacer")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { state.search() }),
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { state.screen = Screen.FILTERS }) {
                Icon(
                    Icons.Filled.Tune, contentDescription = "Filtres",
                    tint = if (state.filters.isActive) Palette.Blue else Color.Black
                )
            }
        }
    }
}

@Composable
private fun Suggestions(state: AppState) {
    val results = MapData.suggest(state.query)
    Surface(shape = RoundedCornerShape(12.dp), elevation = 4.dp, color = Color.White, modifier = Modifier.padding(top = 6.dp)) {
        Column {
            if (results.isEmpty()) {
                Text("Aucune adresse trouvée", color = Palette.Muted, modifier = Modifier.padding(14.dp))
            }
            results.forEachIndexed { i, place ->
                if (i > 0) Divider()
                Text(
                    place.title,
                    modifier = Modifier.fillMaxWidth().clickable { state.goToPlace(place) }.padding(14.dp)
                )
            }
        }
    }
}

@Composable
private fun ZoneChip(state: AppState) {
    Surface(shape = RoundedCornerShape(50), color = Palette.Dark, modifier = Modifier.padding(top = 8.dp)) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${state.zoneLabel} · ${state.filters.summary()}",
                color = Color.White, fontSize = 13.sp
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.Filled.Close, contentDescription = "Réinitialiser",
                tint = Color.White,
                modifier = Modifier.size(16.dp).clickable { state.filters = SpotFilters(); state.recenter() }
            )
        }
    }
}

@Composable
private fun Legend(modifier: Modifier) {
    Surface(shape = RoundedCornerShape(10.dp), elevation = 2.dp, color = Color.White.copy(alpha = 0.92f), modifier = modifier) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Freshness.entries.forEach { f ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(f.color))
                    Spacer(Modifier.width(6.dp))
                    Text(f.label, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun SpotCard(spot: ParkingSpot, state: AppState) {
    val rated = state.hasRated(spot.id)
    Surface(shape = RoundedCornerShape(14.dp), elevation = 6.dp, color = Color.White) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(12.dp).clip(CircleShape).background(spot.freshness(state.now).color))
                Spacer(Modifier.width(8.dp))
                Text(
                    "${spot.address} · ${spot.type.label}",
                    fontWeight = FontWeight.SemiBold, fontSize = 16.sp, modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { state.selectedId = null }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Fermer la fiche")
                }
            }
            Spacer(Modifier.height(4.dp))
            val distance = formatDistance(spot.position.distanceTo(state.userPosition).toInt().coerceAtLeast(1))
            Text(
                "${spot.category.label} · signalée à ${formatTime(spot.reportedAt)} (${ageLabel(spot.ageMinutes(state.now))}) · $distance",
                color = Palette.Muted, fontSize = 13.sp
            )
            if (spot.note.isNotBlank()) Text("« ${spot.note} »", fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
            Text(
                "${spot.confirmations} confirmation(s) · ${spot.occupiedVotes} signalement(s) « occupée »",
                color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { state.confirm(spot.id) }, enabled = !rated,
                    colors = ButtonDefaults.buttonColors(backgroundColor = Palette.GreenText, contentColor = Color.White),
                    modifier = Modifier.weight(1f)
                ) { Text("Confirmer") }
                OutlinedButton(
                    onClick = { state.markOccupied(spot.id) }, enabled = !rated,
                    modifier = Modifier.weight(1f)
                ) { Text("Occupée", color = if (rated) Palette.Muted else Palette.Red) }
            }
            if (rated) Text("Vous avez déjà donné votre avis sur cette place.", fontSize = 11.sp, color = Palette.Muted, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun MapCanvas(state: AppState) {
    var size by remember { mutableStateOf(Size.Zero) }
    Canvas(
        Modifier.fillMaxSize()
            .background(Color(0xFFEFEDE6))
            .pointerInput(Unit) { detectDragGestures { change, drag -> change.consume(); state.panBy(drag.x, drag.y) } }
            .pointerInput(Unit) { detectTapGestures { offset -> state.onMapTap(offset, size) } }
            .onPointerEvent(PointerEventType.Scroll) { event ->
                val dy = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                if (dy < 0) state.zoomIn() else if (dy > 0) state.zoomOut()
            }
    ) {
        size = this.size
        drawStreets(state)
        drawLandmarks(state)
        drawZone(state)
        state.visibleSpots().forEach { drawSpot(state, it) }
        drawUser(state)
    }
}

private fun DrawScope.drawStreets(state: AppState) {
    MapData.streets.forEach { street ->
        val a = state.toScreen(street.from, size)
        val b = state.toScreen(street.to, size)
        drawLine(Color.White, a, b, strokeWidth = if (street.major) 16f else 9f, cap = StrokeCap.Round)
        drawLine(Color(0xFFB7B3A8), a, b, strokeWidth = if (street.major) 2f else 1f)
    }
}

private fun DrawScope.drawLandmarks(state: AppState) {
    MapData.landmarks.forEach { place ->
        val p = state.toScreen(place.position, size)
        drawCircle(Color(0xFF8E8E93), radius = 6f, center = p)
    }
}

private fun DrawScope.drawZone(state: AppState) {
    val p = state.toScreen(state.zoneCenter, size)
    val radius = state.filters.maxDistance * state.zoom
    drawCircle(Palette.Blue.copy(alpha = 0.07f), radius = radius, center = p)
    drawCircle(Palette.Blue.copy(alpha = 0.35f), radius = radius, center = p, style = Stroke(width = 2f))
}

private fun DrawScope.drawSpot(state: AppState, spot: ParkingSpot) {
    val p = state.toScreen(spot.position, size)
    val color = spot.freshness(state.now).color
    val head = Offset(p.x, p.y - PIN_LIFT)
    drawCircle(Color.Black.copy(alpha = 0.18f), radius = 5f, center = p)
    drawLine(color, p, head, strokeWidth = 4f)
    if (spot.id == state.selectedId) drawCircle(Color.Black, radius = 17f, center = head)
    drawCircle(Color.White, radius = 15f, center = head)
    drawCircle(color, radius = 12f, center = head)
}

private fun DrawScope.drawUser(state: AppState) {
    val p = state.toScreen(state.userPosition, size)
    drawCircle(Palette.Blue.copy(alpha = 0.25f), radius = 20f, center = p)
    drawCircle(Color.White, radius = 11f, center = p)
    drawCircle(Palette.Blue, radius = 8f, center = p)
}