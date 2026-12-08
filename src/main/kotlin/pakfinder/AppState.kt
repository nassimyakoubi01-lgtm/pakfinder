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

enum class Screen { MAP }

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

    // Position GPS (simulée) de l'utilisateur et zone consultée (peut être une adresse recherchée)
    var userPlace by mutableStateOf(MapData.landmarks.first())
    val userPosition: GeoPoint get() = userPlace.position
    var zoneCenter by mutableStateOf(userPlace.position)
    var zoneLabel by mutableStateOf(MY_POSITION)

    // Caméra de la carte
    var mapCenter by mutableStateOf(userPlace.position)
    var zoom by mutableStateOf(0.5f)           // pixels par mètre

    var selectedId by mutableStateOf<Long?>(null)

    var query by mutableStateOf("")
    var suggestionsOpen by mutableStateOf(false)
    var message by mutableStateOf<String?>(null)

    private var nextId = 1L

    init {
        loadDemoSpots()
    }

    // ------------------------------------------------------------------ données

    fun visibleSpots(): List<ParkingSpot> =
        spots.filter { !it.isExpired(now) }

    fun selectedSpot(): ParkingSpot? = spots.firstOrNull { it.id == selectedId }

    fun loadDemoSpots() {
        val t = System.currentTimeMillis()
        now = t
        spots.clear()
        selectedId = null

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
    }

}