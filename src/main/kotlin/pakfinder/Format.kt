package pakfinder

import java.text.Normalizer
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/** 250 -> "250 m", 1000 -> "1 km". */
fun formatDistance(meters: Int): String =
    if (meters >= 1000) "${meters / 1000} km" else "$meters m"

/** Heure locale HH:mm d'un timestamp. */
fun formatTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("HH:mm"))

/** "à l'instant" ou "il y a 3 min". */
fun ageLabel(minutes: Long): String =
    if (minutes < 1) "à l'instant" else "il y a $minutes min"

/** "aujourd'hui", "hier", "lundi"... (comme dans la maquette de l'historique). */
fun dayLabel(millis: Long): String {
    val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    val days = ChronoUnit.DAYS.between(date, LocalDate.now())
    return when {
        days <= 0L -> "aujourd'hui"
        days == 1L -> "hier"
        days < 7L -> date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.FRENCH)
        else -> date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    }
}

/** Extension function : minuscules, sans accents (pour la recherche d'adresse). */
fun String.normalized(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase()
        .trim()