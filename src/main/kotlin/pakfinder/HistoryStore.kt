package pakfinder

import java.io.File

/** Une ligne de l'historique (README 2.4). */
data class HistoryEntry(
    val at: Long,
    val title: String,
    val filters: SpotFilters
)

/** Enregistrement LOCAL de l'historique (README 2.4) dans ~/.pakfinder/history.tsv. */
object HistoryStore {
    private val file = File(System.getProperty("user.home"), ".pakfinder/history.tsv")

    fun load(): List<HistoryEntry> = try {
        if (!file.exists()) emptyList() else file.readLines().mapNotNull { parse(it) }
    } catch (e: Exception) {
        emptyList()
    }

    fun save(entries: List<HistoryEntry>) {
        try {
            file.parentFile?.mkdirs()
            file.writeText(entries.joinToString("\n") { format(it) })
        } catch (e: Exception) {
            // Non bloquant : l'application fonctionne sans sauvegarde.
        }
    }

    private fun format(e: HistoryEntry): String = listOf(
        e.at.toString(),
        e.title.replace("\t", " "),
        e.filters.types.joinToString(",") { it.name },
        e.filters.categories.joinToString(",") { it.name },
        e.filters.maxDistance.toString(),
        e.filters.maxAgeMinutes.toString()
    ).joinToString("\t")

    private fun parse(line: String): HistoryEntry? {
        val p = line.split("\t")
        if (p.size < 6) return null
        return try {
            HistoryEntry(
                at = p[0].toLong(),
                title = p[1],
                filters = SpotFilters(
                    types = p[2].split(",").filter { it.isNotBlank() }.map { SpotType.valueOf(it) }.toSet(),
                    categories = p[3].split(",").filter { it.isNotBlank() }.map { SpotCategory.valueOf(it) }.toSet(),
                    maxDistance = p[4].toInt(),
                    maxAgeMinutes = p[5].toInt()
                )
            )
        } catch (e: Exception) {
            null
        }
    }
}