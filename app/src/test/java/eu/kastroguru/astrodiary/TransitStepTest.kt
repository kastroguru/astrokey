package eu.kastroguru.astrodiary

import eu.kastroguru.astrodiary.ui.transit.TransitStep
import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** A step used to be 30 or 365 days of milliseconds, so the date and the hour drifted away from the calendar. */
class TransitStepTest {

    private val sofia = TimeZone.getTimeZone("Europe/Sofia")
    private val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT).apply { timeZone = sofia }

    private fun moved(from: String, step: TransitStep, times: Int): String {
        var ms = format.parse(from)!!.time
        repeat(kotlin.math.abs(times)) { ms = step.move(ms, if (times > 0) 1 else -1, sofia) }
        return format.format(ms)
    }

    @Test fun twelveMonthsAreAYear() = assertEquals("2027-01-05 12:00", moved("2026-01-05 12:00", TransitStep.MONTH, 12))
    @Test fun fourQuartersAreAYear() = assertEquals("2025-01-05 12:00", moved("2026-01-05 12:00", TransitStep.MONTH3, -4))
    @Test fun aYearKeepsTheDateAcrossALeapYear() = assertEquals("2030-06-15 08:30", moved("2026-06-15 08:30", TransitStep.YEAR, 4))
    @Test fun aDayKeepsTheHourWhenTheClocksChange() = assertEquals("2026-03-29 12:00", moved("2026-03-28 12:00", TransitStep.DAY, 1))
    @Test fun aMonthEndsWhereTheMonthEnds() = assertEquals("2026-02-28 12:00", moved("2026-01-31 12:00", TransitStep.MONTH, 1))
    @Test fun anHourIsAnHourWhenTheClocksChange() = assertEquals("2026-03-29 04:30", moved("2026-03-29 02:30", TransitStep.HOUR, 1))
}
