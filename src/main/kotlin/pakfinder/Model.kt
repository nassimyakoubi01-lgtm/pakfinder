package pakfinder

import androidx.compose.ui.graphics.Color

const val EXPIRATION_MINUTES = 30
const val FRESH_LIMIT_MINUTES = 5
const val MEDIUM_LIMIT_MINUTES = 15
const val OCCUPIED_THRESHOLD = 2
const val DEFAULT_DISTANCE = 500
const val MY_POSITION = "Ma position"

enum class SpotType(val label: String) {
    FREE("Gratuit"),
    PAID("Payant"),
    BLUE_ZONE("Zone bleue")
}

enum class SpotCategory(val label: String) {
    STANDARD("Standard"),
    PMR("PMR"),
    ELECTRIC("Électrique"),
    MOTO("Moto"),
    DELIVERY("Livraison")
}

/** Fraîcheur d'un signalement = couleur du marqueur. */
enum class Freshness(val color: Color, val label: String) {
    FRESH(Color(0xFF2E9E4F), "moins de 5 min"),
    MEDIUM(Color(0xFFF39C12), "5 à 15 min"),
    OLD(Color(0xFFE03B3B), "plus de 15 min (probablement prise)")
}

/** Un signalement de place libre (data class immuable : on modifie avec copy()). */
data class ParkingSpot(
    val id: Long,
    val position: GeoPoint,
    val type: SpotType,
    val category: SpotCategory,
    val note: String,
    val address: String,
    val reportedAt: Long,
    val lastSeenAt: Long,
    val confirmations: Int = 0,
    val occupiedVotes: Int = 0
) {
    fun ageMinutes(now: Long): Long = ((now - lastSeenAt) / 60_000L).coerceAtLeast(0L)

    fun freshness(now: Long): Freshness {
        val age = ageMinutes(now)
        return when {
            age < FRESH_LIMIT_MINUTES -> Freshness.FRESH
            age < MEDIUM_LIMIT_MINUTES -> Freshness.MEDIUM
            else -> Freshness.OLD
        }
    }

    fun isExpired(now: Long): Boolean = now - lastSeenAt >= EXPIRATION_MINUTES * 60_000L
}