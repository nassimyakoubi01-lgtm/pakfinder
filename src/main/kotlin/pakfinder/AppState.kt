package pakfinder

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.hypot

const val PIN_LIFT = 22f      // le rond du marqueur est dessiné au-dessus de la position réelle
const val TAP_RADIUS = 28f
const val MIN_ZOOM = 0.15f
const val MAX_ZOOM = 2.0f

enum class Screen { MAP, REPORT, FILTERS, HISTORY, SETTINGS }

/**
 * État de l'application (cf. cours : "décrire l'état séparément", f(état) = UI).
 * Toutes les propriétés observables sont des mutableStateOf / mutableStateListOf :
 * quand l'une change, Compose recompose uniquement les fonctions @Composable qui la lisent.
 */
class AppState {
    var screen by mutableStateOf(Screen.MAP)

    var now by mutableStateOf(System.currentTimeMillis())
        private set

    val spots = mutableStateListOf<ParkingSpot>()
    val history = mutableStateListOf<HistoryEntry>()

    // Position GPS (simulée) de l'utilisateur et zone consultée (peut être une adresse recherchée)
    var userPlace by mutableStateOf(MapData.landmarks.first())
    val userPosition: GeoPoint get() = userPlace.position
    var zoneCenter by mutableStateOf(userPlace.position)
    var zoneLabel by mutableStateOf(MY_POSITION)

    // Caméra de la carte
    var mapCenter by mutableStateOf(userPlace.position)
    var zoom by mutableStateOf(0.5f)           // pixels par mètre

    var filters by mutableStateOf(SpotFilters())
    var selectedId by mutableStateOf<Long?>(null)

    var query by mutableStateOf("")
    var suggestionsOpen by mutableStateOf(false)
    var message by mutableStateOf<String?>(null)

    private var ratedIds by mutableStateOf(emptySet<Long>())
    private var nextId = 1L

    init {
        loadDemoSpots()
        history.addAll(HistoryStore.load())
    }

    // ------------------------------------------------------------------ données

    fun visibleSpots(): List<ParkingSpot> =
        spots.filter { !it.isExpired(now) && filters.matches(it, zoneCenter, now) }

    fun selectedSpot(): ParkingSpot? = spots.firstOrNull { it.id == selectedId }

    fun hasRated(id: Long): Boolean = id in ratedIds

    /** Appelée toutes les quelques secondes : met l'heure à jour et supprime les signalements expirés. */
    fun tick() {
        now = System.currentTimeMillis()
        spots.removeAll { it.isExpired(now) }
        if (selectedId != null && spots.none { it.id == selectedId }) selectedId = null
    }

    fun loadDemoSpots() {
        val t = System.currentTimeMillis()
        now = t
        spots.clear()
        selectedId = null
        ratedIds = emptySet()

        fun seed(
            x: Double, y: Double, type: SpotType, category: SpotCategory, ageMin: Int,
            note: String = "", confirmations: Int = 0, occupied: Int = 0
        ) {
            val p = GeoPoint(x, y)
            val ts = t - ageMin * 60_000L
            spots.add(
                ParkingSpot(nextId++, p, type, category, note, MapData.nearestStreetName(p), ts, ts, confirmations, occupied)
            )
        }

        seed(6.0, 120.0, SpotType.FREE, SpotCategory.STANDARD, 3, "Place côté droit", confirmations = 2)
        seed(130.0, -6.0, SpotType.PAID, SpotCategory.STANDARD, 9)
        seed(-144.0, 252.0, SpotType.BLUE_ZONE, SpotCategory.STANDARD, 12)
        seed(256.0, -170.0, SpotType.FREE, SpotCategory.PMR, 1, "Devant la pharmacie")
        seed(-256.0, -105.0, SpotType.PAID, SpotCategory.ELECTRIC, 6, "Borne 22 kW libre")
        seed(-6.0, -330.0, SpotType.FREE, SpotCategory.MOTO, 14)
        seed(-244.0, 40.0, SpotType.FREE, SpotCategory.PMR, 5)
        seed(506.0, 240.0, SpotType.FREE, SpotCategory.STANDARD, 27, confirmations = 1)
        // Autour de la gare
        seed(-494.0, 450.0, SpotType.FREE, SpotCategory.STANDARD, 20, occupied = 1)
        seed(-506.0, 560.0, SpotType.BLUE_ZONE, SpotCategory.DELIVERY, 10, "Zone livraison")
        // Autour du port de commerce
        seed(742.0, -480.0, SpotType.PAID, SpotCategory.STANDARD, 2)
        seed(700.0, -506.0, SpotType.BLUE_ZONE, SpotCategory.STANDARD, 17)
    }

    // ------------------------------------------------------------------ signalements

    fun report(type: SpotType, category: SpotCategory, note: String) {
        val t = System.currentTimeMillis()
        now = t
        val position = userPosition
        val spot = ParkingSpot(
            id = nextId++, position = position, type = type, category = category, note = note,
            address = MapData.nearestStreetName(position), reportedAt = t, lastSeenAt = t
        )
        spots.add(spot)
        ratedIds = ratedIds + spot.id        // on ne vote pas pour sa propre place
        recenter()
        var text = "Place signalée, merci !"
        if (!filters.matches(spot, zoneCenter, t)) {
            filters = SpotFilters()
            text = "Place signalée (filtres réinitialisés pour l'afficher)"
        }
        selectedId = spot.id
        screen = Screen.MAP
        message = text
    }

    fun confirm(id: Long) {
        val index = spots.indexOfFirst { it.id == id }
        if (index < 0 || hasRated(id)) return
        val t = System.currentTimeMillis()
        now = t
        val spot = spots[index]
        spots[index] = spot.copy(confirmations = spot.confirmations + 1, lastSeenAt = t)
        ratedIds = ratedIds + id
        message = "Merci, place confirmée !"
    }

    fun markOccupied(id: Long) {
        val index = spots.indexOfFirst { it.id == id }
        if (index < 0 || hasRated(id)) return
        val spot = spots[index]
        val votes = spot.occupiedVotes + 1
        ratedIds = ratedIds + id
        if (votes >= OCCUPIED_THRESHOLD) {
            spots.removeAt(index)
            selectedId = null
            message = "Place retirée de la carte"
        } else {
            spots[index] = spot.copy(occupiedVotes = votes)
            message = "Merci, signalement pris en compte"
        }
    }

    // ------------------------------------------------------------------ carte

    fun toScreen(p: GeoPoint, size: Size): Offset = Offset(
        size.width / 2f + ((p.x - mapCenter.x) * zoom).toFloat(),
        size.height / 2f + ((p.y - mapCenter.y) * zoom).toFloat()
    )

    fun panBy(dxPx: Float, dyPx: Float) {
        mapCenter = GeoPoint(
            (mapCenter.x - dxPx / zoom).coerceIn(-1300.0, 1300.0),
            (mapCenter.y - dyPx / zoom).coerceIn(-1300.0, 1300.0)
        )
    }

    fun zoomIn() { zoom = (zoom * 1.25f).coerceAtMost(MAX_ZOOM) }
    fun zoomOut() { zoom = (zoom / 1.25f).coerceAtLeast(MIN_ZOOM) }

    fun onMapTap(tap: Offset, size: Size) {
        val hit = visibleSpots()
            .map { it to toScreen(it.position, size) }
            .minByOrNull { (_, s) -> hypot(s.x - tap.x, s.y - PIN_LIFT - tap.y) }
        val close = hit != null && hypot(hit.second.x - tap.x, hit.second.y - PIN_LIFT - tap.y) <= TAP_RADIUS
        selectedId = if (close) hit?.first?.id else null
        suggestionsOpen = false
    }

    /** Bouton "Recentrer sur ma position". */
    fun recenter() {
        zoneLabel = MY_POSITION
        zoneCenter = userPosition
        mapCenter = userPosition
        query = ""
        suggestionsOpen = false
    }

    // ------------------------------------------------------------------ recherche d'adresse

    fun search(raw: String = query) {
        val text = raw.trim()
        suggestionsOpen = false
        if (text.isEmpty()) return
        val place = MapData.findPlace(text)
        if (place == null) {
            message = "Adresse introuvable : « $text »"
            return
        }
        goToPlace(place)
    }

    fun goToPlace(place: Place) {
        query = place.name
        zoneLabel = place.title
        zoneCenter = place.position
        mapCenter = place.position
        selectedId = null
        suggestionsOpen = false
        addHistory(place.title, filters)
    }

    // ------------------------------------------------------------------ filtres

    fun applyFilters(newFilters: SpotFilters) {
        filters = newFilters
        addHistory(zoneLabel, newFilters)
        screen = Screen.MAP
        message = "Filtres appliqués"
    }

    // ------------------------------------------------------------------ historique

    fun replay(entry: HistoryEntry) {
        filters = entry.filters
        val place = if (entry.title == MY_POSITION) null else MapData.findPlace(entry.title.removeSuffix(", Brest"))
        if (place == null) {
            recenter()
            addHistory(MY_POSITION, filters)
        } else {
            goToPlace(place)
        }
        screen = Screen.MAP
        message = "Recherche relancée"
    }

    private fun addHistory(title: String, f: SpotFilters) {
        history.removeAll { it.title == title && it.filters == f }
        history.add(0, HistoryEntry(System.currentTimeMillis(), title, f))
        while (history.size > 50) history.removeAt(history.lastIndex)
        HistoryStore.save(history)
    }

    fun deleteHistory(entry: HistoryEntry) {
        history.remove(entry)
        HistoryStore.save(history)
    }

    fun clearHistory() {
        history.clear()
        HistoryStore.save(history)
    }

    // ------------------------------------------------------------------ réglages

    fun changeUserPlace(place: Place) {
        userPlace = place
        recenter()
        message = "Position simulée : ${place.name}"
    }
}