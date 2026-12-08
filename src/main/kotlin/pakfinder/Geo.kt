package pakfinder

import kotlin.math.hypot

/** Coordonnées en mètres dans un plan local (x vers l'est, y vers le sud). */
data class GeoPoint(val x: Double, val y: Double) {
    fun distanceTo(other: GeoPoint): Double = hypot(x - other.x, y - other.y)
}

data class Street(val name: String, val from: GeoPoint, val to: GeoPoint, val major: Boolean)

data class Place(val name: String, val position: GeoPoint, val isStreet: Boolean = false) {
    val title: String get() = if (isStreet) "$name, Brest" else name
}

object MapData {
    private const val EXTENT = 1000.0
    private const val STEP = 250.0

    private val verticalNames = listOf(
        "Avenue Georges Clemenceau", "Rue Anatole France", "Rue de Lyon",
        "Rue de Strasbourg", "Rue de Siam", "Rue Louis Pasteur",
        "Boulevard Gambetta", "Rue Émile Zola", "Rue Algésiras"
    )
    private val horizontalNames = listOf(
        "Cours Dajot", "Rue Traverse", "Rue de la Mairie",
        "Rue Victor Hugo", "Rue Jean Jaurès", "Rue Duquesne",
        "Rue d'Aiguillon", "Rue Jules Michelet", "Quai Commandant Malbert"
    )

    val streets: List<Street> = buildList {
        verticalNames.forEachIndexed { i, name ->
            val x = -EXTENT + i * STEP
            add(Street(name, GeoPoint(x, -EXTENT), GeoPoint(x, EXTENT), major = i % 2 == 0))
        }
        horizontalNames.forEachIndexed { i, name ->
            val y = -EXTENT + i * STEP
            add(Street(name, GeoPoint(-EXTENT, y), GeoPoint(EXTENT, y), major = i % 2 == 0))
        }
    }

    val landmarks: List<Place> = listOf(
        Place("Centre-ville", GeoPoint(0.0, 0.0)),
        Place("Gare de Brest", GeoPoint(-500.0, 500.0)),
        Place("Port de commerce", GeoPoint(750.0, -500.0))
    )

    val places: List<Place> = landmarks + streets.map {
        Place(it.name, GeoPoint((it.from.x + it.to.x) / 2, (it.from.y + it.to.y) / 2), isStreet = true)
    }

    fun findPlace(query: String): Place? {
        val q = query.normalized()
        if (q.isEmpty()) return null
        return places.firstOrNull { it.name.normalized() == q || it.title.normalized() == q }
            ?: places.firstOrNull { it.name.normalized().contains(q) }
    }

    fun suggest(query: String, limit: Int = 4): List<Place> {
        val q = query.normalized()
        if (q.isEmpty()) return emptyList()
        return places
            .filter { it.name.normalized().contains(q) }
            .sortedBy { if (it.name.normalized().startsWith(q)) 0 else 1 }
            .take(limit)
    }

    fun nearestStreetName(p: GeoPoint): String =
        streets.minBy { distanceToSegment(p, it.from, it.to) }.name

    private fun distanceToSegment(p: GeoPoint, a: GeoPoint, b: GeoPoint): Double {
        val dx = b.x - a.x
        val dy = b.y - a.y
        val lengthSq = dx * dx + dy * dy
        if (lengthSq == 0.0) return p.distanceTo(a)
        val t = (((p.x - a.x) * dx + (p.y - a.y) * dy) / lengthSq).coerceIn(0.0, 1.0)
        return p.distanceTo(GeoPoint(a.x + t * dx, a.y + t * dy))
    }
}