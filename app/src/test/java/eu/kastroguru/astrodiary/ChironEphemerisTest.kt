package eu.kastroguru.astrodiary

import de.thmac.swisseph.SweConst
import de.thmac.swisseph.SweDate
import de.thmac.swisseph.SwissEph
import eu.kastroguru.astrodiary.data.ChironRepair
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Up to 1.7 the asteroid files were not bundled, so Chiron failed in Swiss Ephemeris on every date
 * and fell back to an approximate orbit without anyone noticing. This reads it from the files that
 * actually ship; the expected longitudes come from the C library (pyswisseph 2.0).
 */
class ChironEphemerisTest {

    private val swe = SwissEph().apply { swe_set_ephe_path(File("src/main/assets/ephe").absolutePath) }

    private fun chiron(year: Int): Double {
        val xx = DoubleArray(6)
        val err = StringBuffer()
        val jd = SweDate(year, 1, 1, 12.0, SweDate.SE_GREG_CAL).julDay
        val rc = swe.swe_calc_ut(jd, SweConst.SE_CHIRON, SweConst.SEFLG_SWIEPH or SweConst.SEFLG_SPEED, xx, err)
        assertTrue("Chiron for $year: $err", rc >= 0)
        return xx[0]
    }

    @Test
    fun chironComesFromTheBundledFiles() {
        val expected = mapOf(
            1920 to 2.62, 1940 to 107.54, 1950 to 255.83, 1970 to 2.53,
            1980 to 39.29, 1990 to 103.81, 2000 to 251.62, 2020 to 1.61,
        )
        for ((year, lon) in expected) assertEquals("Chiron on 1 Jan $year", lon, chiron(year), 0.01)
    }

    @Test
    fun theBundledFilesCoverEveryYearTheFormsAccept() {
        for (year in listOf(1800, 1850, 2100, 2399)) chiron(year)
    }

    @Test
    fun aCorrectedPositionFillsEveryColumnConsistently() {
        val cusps = List(12) { it * 30.0 + 15.0 }
        val p = ChironRepair.Position.of(251.62, cusps)
        assertEquals(9, p.sign)
        assertEquals(11, p.degree)
        assertEquals(37, p.minute)
        assertEquals(8, p.house)
    }
}
