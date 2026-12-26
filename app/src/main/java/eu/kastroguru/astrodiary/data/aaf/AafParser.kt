package eu.kastroguru.astrodiary.data.aaf

import eu.kastroguru.astrodiary.data.backup.AstroKeyImport
import eu.kastroguru.astrodiary.data.db.entity.BirthDataEntity
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToInt

data class AafEntry(
    val name: String,
    val day: Int,
    val month: Int,
    val year: Int,
    val hour: Int,
    val minute: Int,
    val timezoneId: String,
    val latitude: Double,
    val longitude: Double,
    val city: String,
    val country: String
)

/** [refused] names the people whose date, time or place could not be read: saved, they would be a wrong chart. */
data class AafText(val entries: List<AafEntry>, val refused: List<String>)

/**
 * Reads the AAF export of Astro.com, pasted as text. A record is two lines:
 *
 *     #A93:Louie,Kate,f,6.1.1994,11:47,Mountain View (Santa Clara County),CA (US)
 *     #B93:2449359.32431,37n23,122w05,8hw00,0
 *
 * The second one holds the Julian day of the moment in UT, latitude, longitude, zone and hours of
 * summer time. Line breaks are not relied on: some clipboards lose them, and a copied page has text of
 * its own after the last record.
 */
object AafParser {

    private val DATE = Regex("""(\d{1,2})\.(\d{1,2})\.(\d{4})""")
    private val TIME = Regex("""(\d{1,2}):(\d{2})(?::(\d{2}))?""")
    private val COORDINATE = Regex("""(\d+)([nsew])(\d+)""", RegexOption.IGNORE_CASE)
    private val ZONE = Regex("""(\d+)h([ew])(\d*)""", RegexOption.IGNORE_CASE)

    private const val JULIAN_DAY_1970 = 2440587.5

    /** Local time is never further from UT than this, summer time included. */
    private const val MAX_OFFSET_MIN = 16 * 60

    fun parse(text: String): AafText {
        val entries = ArrayList<AafEntry>()
        val refused = ArrayList<String>()
        for (record in text.split("#A93:").drop(1)) {
            if (record.isBlank()) continue
            val entry = entry(record)
            if (entry != null) entries += entry else refused += name(fields(record)).ifEmpty { record.trim().take(20) }
        }
        return AafText(entries, refused)
    }

    /** What the phone does not have yet, by the rule of the backup file: name, moment and place; copies are counted. */
    fun notOnPhone(entries: List<AafEntry>, phone: List<BirthDataEntity>): List<AafEntry> {
        val there = phone.groupingBy(AstroKeyImport::chartKey).eachCountTo(HashMap())
        return entries.filter { e ->
            val key = AstroKeyImport.chartKey(e.name, e.year, e.month, e.day, e.hour, e.minute, e.timezoneId, e.latitude, e.longitude)
            val left = there[key] ?: 0
            if (left > 0) there[key] = left - 1
            left == 0
        }
    }

    private fun entry(record: String): AafEntry? {
        val person = fields(record)
        val place = fields(record.substringAfter("#B93:", ""))
        if (person.size < 7 || place.size < 4) return null

        val (day, month, year) = DATE.find(person[3])?.destructured?.toList()?.map(String::toInt) ?: return null
        val (hour, minute, second) = TIME.find(person[4])?.destructured?.toList()?.map { it.toIntOrNull() ?: 0 } ?: return null
        val local = secondsOnTheClock(year, month, day, hour, minute, second) ?: return null
        val latitude = coordinate(place[1], "ns") ?: return null
        val longitude = coordinate(place[2], "ew") ?: return null

        // The Julian day is the moment itself, so it leaves no doubt about the zone or summer time
        val moment = place[0].toDoubleOrNull()?.let { (it - JULIAN_DAY_1970) * 86_400 }
        val offset = if (moment != null) ((local - moment) / 60).roundToInt() else offset(place[3], place.getOrElse(4) { "" })
        if (offset == null || abs(offset) > MAX_OFFSET_MIN) return null

        return AafEntry(
            name = name(person), day = day, month = month, year = year, hour = hour, minute = minute,
            timezoneId = "GMT%s%02d:%02d".format(Locale.ROOT, if (offset < 0) "-" else "+", abs(offset) / 60, abs(offset) % 60),
            latitude = latitude, longitude = longitude,
            city = person.subList(5, person.size - 1).joinToString(", "), country = person.last(),
        )
    }

    private fun fields(line: String): List<String> =
        line.substringBefore('#').replace(Regex("""\s+"""), " ").split(",").map(String::trim)

    /** An unknown last name is written as an asterisk. */
    private fun name(person: List<String>): String =
        listOf(person.getOrElse(1) { "" }, person[0]).filter { it.isNotBlank() && it != "*" }.joinToString(" ")

    /** Null when there is no such day or hour. The app counts in the Gregorian calendar, so it cannot take earlier dates. */
    private fun secondsOnTheClock(year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int): Long? {
        if (year < 1583) return null
        val clock = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear(); isLenient = false; set(year, month - 1, day, hour, minute, second)
        }
        return try { clock.timeInMillis / 1000 } catch (e: IllegalArgumentException) { null }
    }

    /** `37n23` is 37°23′ north; south and west count down from zero. */
    private fun coordinate(field: String, directions: String): Double? {
        val (degrees, direction, minutes) = COORDINATE.find(field)?.destructured ?: return null
        val at = directions.indexOf(direction.lowercase())
        if (at < 0) return null
        return (degrees.toInt() + minutes.toInt() / 60.0) * if (at == 0) 1 else -1
    }

    /** `8hw00` is eight hours west; [summer] is how many hours the clocks were ahead of that. */
    private fun offset(zone: String, summer: String): Int? {
        val (hours, direction, minutes) = ZONE.find(zone)?.destructured ?: return null
        val standard = hours.toInt() * 60 + (minutes.toIntOrNull() ?: 0)
        return (if (direction.lowercase() == "w") -standard else standard) + 60 * (summer.takeWhile(Char::isDigit).toIntOrNull() ?: 0)
    }
}
