package eu.kastroguru.astrodiary

import de.thmac.swisseph.SwissEph
import eu.kastroguru.astrodiary.domain.sky.EclipseType
import eu.kastroguru.astrodiary.domain.sky.SkyCalculator
import eu.kastroguru.astrodiary.domain.sky.SkyEvent
import eu.kastroguru.astrodiary.domain.sky.SkyEventKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** Checked against published almanac dates, not against the code's own output. */
class SkyCalculatorTest {

    private val sky = SkyCalculator(SwissEph().apply { swe_set_ephe_path(File("src/main/assets/ephe").absolutePath) })
    private val sofia = ZoneId.of("Europe/Sofia")
    private val lat = 42.6977
    private val lon = 23.3219

    private fun utc(s: String) = LocalDateTime.parse(s).toInstant(ZoneOffset.UTC).toEpochMilli()

    private fun at(utcTime: String, latitude: Double = lat, longitude: Double = lon, zone: ZoneId = sofia) =
        utc(utcTime).let { ms ->
            val day = java.time.Instant.ofEpochMilli(ms).atZone(zone).toLocalDate()
            sky.momentAt(ms, latitude, longitude, day.atStartOfDay(zone).toInstant().toEpochMilli())
        }

    private fun near(expectedUtc: String, actual: Long, minutes: Int) = assertTrue(
        "expected $expectedUtc, was ${java.time.Instant.ofEpochMilli(actual)}",
        abs(utc(expectedUtc) - actual) <= minutes * 60_000L,
    )

    private fun List<SkyEvent>.of(kind: SkyEventKind, body: String? = null) =
        firstOrNull { it.kind == kind && (body == null || it.bodyKey == body) }

    @Test
    fun sunriseAndSunsetInSofia() {
        val m = at("2026-12-22T10:00:00")
        near("2026-12-22T05:53:00", m.sunriseMs!!, 4)
        near("2026-12-22T14:56:00", m.sunsetMs!!, 4)
        assertTrue("noon Sun stands in the south", m.sun.azimuth in 170.0..190.0)
        assertEquals("winter noon altitude is 90 − latitude − 23.4", 23.9, m.sun.altitude, 0.6)
    }

    @Test
    fun theSunRisesInTheEast() {
        val m = at("2026-03-20T04:35:00")
        assertTrue("azimuth ${m.sun.azimuth}", m.sun.azimuth in 85.0..97.0)
        assertTrue("altitude ${m.sun.altitude}", abs(m.sun.altitude) < 3)
    }

    @Test
    fun totalSolarEclipseOf2027() {
        val e = sky.upcoming(utc("2027-06-01T00:00:00"), 25.69, 32.64).of(SkyEventKind.SOLAR_ECLIPSE)!!   // Luxor
        assertEquals(EclipseType.TOTAL, e.eclipseType)
        near("2027-08-02T10:02:00", e.peakMs, 6)
        assertTrue("total from Luxor, was ${e.magnitude}", e.magnitude >= 1.0)

        val inSofia = at("2027-08-02T09:15:00").events.of(SkyEventKind.SOLAR_ECLIPSE)!!
        assertTrue("partial from Sofia, was ${inSofia.magnitude}", inSofia.visibleHere && inSofia.magnitude in 0.4..0.8)
    }

    @Test
    fun anEclipseOnTheOtherSideOfTheWorldIsNotSeenHere() {
        // Annular, 6 February 2027: South America and West Africa.
        val e = sky.upcoming(utc("2026-12-22T00:00:00"), lat, lon).of(SkyEventKind.SOLAR_ECLIPSE)!!
        near("2027-02-06T16:00:00", e.peakMs, 10)
        assertEquals(EclipseType.ANNULAR, e.eclipseType)
        assertFalse(e.visibleHere)
    }

    @Test
    fun totalLunarEclipseOfSeptember2025() {
        val m = at("2025-09-07T18:12:00")
        val e = m.events.of(SkyEventKind.LUNAR_ECLIPSE)!!
        near("2025-09-07T18:12:00", e.peakMs, 3)
        assertEquals(EclipseType.TOTAL, e.eclipseType)
        assertTrue(e.visibleHere)
        assertTrue("fully inside the umbra, was ${m.lunarEclipseNow}", m.lunarEclipseNow > 1.3)
        assertEquals("the eclipse replaces the plain full Moon", null, m.events.of(SkyEventKind.FULL_MOON))
    }

    @Test
    fun marsHeliacalRisingFollowsItsConjunctionWithTheSun() {
        // Conjunction 9 January 2026; faint and slow, Mars needs months to clear the dawn. Computed
        // separately from sidereal time and declination: when Mars rises over Sofia the Sun is
        // 13.9° down on 3 June and 15.0° on 10 June, so it passes Mars' 14.5° in between.
        val e = nextAppearance("2026-01-10", "mars")
        assertEquals(SkyEventKind.MORNING_FIRST, e.kind)
        between("2026-06-04", "2026-06-10", e)
    }

    @Test
    fun jupiterHeliacalRisingComesTwoWeeksAfterConjunction() {
        val e = nextAppearance("2025-06-25", "jupiter")           // conjunction 24 June 2025
        assertEquals(SkyEventKind.MORNING_FIRST, e.kind)
        between("2025-07-05", "2025-07-18", e)
    }

    @Test
    fun venusSwitchesFromEveningToMorningWithinDaysOfInferiorConjunction() {
        val e = nextAppearance("2020-06-04", "venus")             // inferior conjunction 3 June 2020
        assertEquals(SkyEventKind.MORNING_FIRST, e.kind)
        between("2020-06-06", "2020-06-14", e)
    }

    @Test
    fun aFirstAppearanceIsShownOnItsDay() {
        val e = nextAppearance("2025-06-25", "jupiter")
        val day = java.time.Instant.ofEpochMilli(e.peakMs).atZone(sofia).toLocalDate()
        fun shown(d: LocalDate) = at(d.toString() + "T09:00:00").events.of(SkyEventKind.MORNING_FIRST, "jupiter")
        assertEquals(e.peakMs.toDouble(), shown(day)!!.peakMs.toDouble(), 120_000.0)
        assertNotNull(shown(day.plusDays(2)))
        assertEquals(null, shown(day.plusDays(6)))
        assertEquals("not announced before it happens", null, shown(day.minusDays(2)))
    }

    @Test
    fun stationsSyzygiesAndSeasons() {
        val next = sky.upcoming(utc("2026-12-22T19:00:00"), lat, lon)
        near("2026-12-24T01:28:00", next.of(SkyEventKind.FULL_MOON)!!.peakMs, 3)
        near("2027-01-07T20:24:00", next.of(SkyEventKind.NEW_MOON)!!.peakMs, 3)
        val equinox = next.of(SkyEventKind.EQUINOX)!!
        near("2027-03-20T20:25:00", equinox.peakMs, 3)
        assertEquals(0, equinox.signIndex)
        assertEquals("soonest first", next.sortedBy { it.peakMs }, next)

        // Mercury turned retrograde on 9 November 2025.
        val m = at("2025-11-09T19:00:00")
        near("2025-11-09T19:02:00", m.events.of(SkyEventKind.RETROGRADE_BEGINS, "mercury")!!.peakMs, 90)
        near("2026-12-21T20:50:00", at("2026-12-21T20:00:00").events.of(SkyEventKind.SOLSTICE)!!.peakMs, 3)
    }

    @Test
    fun greatConjunctionOf2020() {
        val e = at("2020-12-21T18:20:00").events.of(SkyEventKind.CONJUNCTION)!!
        assertEquals("jupiter" to "saturn", e.bodyKey to e.otherKey)
        near("2020-12-21T18:20:00", e.peakMs, 180)
    }

    @Test
    fun polarNightHasNoSunriseAndDoesNotFail() {
        val m = at("2026-12-22T11:00:00", 78.22, 15.65, ZoneId.of("Arctic/Longyearbyen"))
        assertEquals(null, m.sunriseMs)
        assertEquals(null, m.sunsetMs)
        assertTrue(m.sun.altitude < 0)
        sky.upcoming(utc("2026-12-22T11:00:00"), 78.22, 15.65)
    }

    private fun nextAppearance(day: String, body: String): SkyEvent {
        val kinds = setOf(SkyEventKind.MORNING_FIRST, SkyEventKind.EVENING_LAST, SkyEventKind.EVENING_FIRST, SkyEventKind.MORNING_LAST)
        return sky.upcoming(utc(day + "T00:00:00"), lat, lon).first { it.kind in kinds && it.bodyKey == body }
    }

    private fun between(from: String, to: String, e: SkyEvent) {
        val day = java.time.Instant.ofEpochMilli(e.peakMs).truncatedTo(ChronoUnit.DAYS)
        assertTrue("was $day", !day.isBefore(LocalDate.parse(from).atStartOfDay().toInstant(ZoneOffset.UTC)) &&
            !day.isAfter(LocalDate.parse(to).atStartOfDay().toInstant(ZoneOffset.UTC)))
    }
}
