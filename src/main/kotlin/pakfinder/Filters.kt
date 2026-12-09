package pakfinder

val DISTANCES = listOf(100, 250, 500, 1000)
val FRESHNESS_OPTIONS = listOf(5, 15, 30)

/** Filtres de stationnement (README 2.3). Ensemble vide = "tous". */
data class SpotFilters(
    val types: Set<SpotType> = emptySet(),
    val categories: Set<SpotCategory> = emptySet(),
    val maxDistance: Int = DEFAULT_DISTANCE,
    val maxAgeMinutes: Int = EXPIRATION_MINUTES
) {
    val isActive: Boolean
        get() = types.isNotEmpty() || categories.isNotEmpty() ||
                maxDistance != DEFAULT_DISTANCE || maxAgeMinutes != EXPIRATION_MINUTES

    fun matches(spot: ParkingSpot, from: GeoPoint, now: Long): Boolean =
        (types.isEmpty() || spot.type in types) &&
                (categories.isEmpty() || spot.category in categories) &&
                spot.position.distanceTo(from) <= maxDistance &&
                spot.ageMinutes(now) < maxAgeMinutes

    /** Texte court pour l'historique : "Gratuit · 500 m". */
    fun summary(): String = buildList {
        add(if (types.isEmpty()) "Tous types" else types.sortedBy { it.ordinal }.joinToString("/") { it.label })
        if (categories.isNotEmpty()) add(categories.sortedBy { it.ordinal }.joinToString("/") { it.label })
        add(formatDistance(maxDistance))
        if (maxAgeMinutes < EXPIRATION_MINUTES) add("< $maxAgeMinutes min")
    }.joinToString(" · ")
}