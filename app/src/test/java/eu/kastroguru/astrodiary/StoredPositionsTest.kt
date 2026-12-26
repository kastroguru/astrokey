package eu.kastroguru.astrodiary

import de.thmac.swisseph.SweConst
import de.thmac.swisseph.SweDate
import de.thmac.swisseph.SwissEph
import eu.kastroguru.astrodiary.data.PositionRepair
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Up to 1.7 the asteroid files were not bundled, so Chiron failed in Swiss Ephemeris on every date
 * and fell back to an approximate orbit without anyone noticing. This reads it from the files that
 * actually ship; the expected longitudes come from the C library (pyswisseph 2.0).
 */
class StoredPositionsTest {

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
        val p = PositionRepair.Position.of(251.62, cusps)
        assertEquals(9, p.sign)
        assertEquals(11, p.degree)
        assertEquals(37, p.minute)
        assertEquals(8, p.house)
    }

    /**
     * The node right after Chiron, the order the app uses. While Chiron's file was missing this
     * came out up to 0.015° wrong and turned Human Design arrows.
     */
    @Test
    fun theNodeIsExactRightAfterChiron() {
        val expected = mapOf(
            1950 to 12.481416, 1970 to 344.056727, 1980 to 150.389260, 1990 to 316.870272, 2000 to 123.954131, 2020 to 98.386431,
        )
        for ((year, lon) in expected) {
            chiron(year)
            val xx = DoubleArray(6)
            val jd = SweDate(year, 1, 1, 12.0, SweDate.SE_GREG_CAL).julDay
            swe.swe_calc_ut(jd, SweConst.SE_TRUE_NODE, SweConst.SEFLG_SWIEPH or SweConst.SEFLG_SPEED, xx, StringBuffer())
            assertEquals("Node on 1 Jan $year", lon, xx[0], 0.00001)
        }
    }

    @Test
    fun aNodeWrongByThousandthsOfADegreeIsCorrected() {
        assertTrue(PositionRepair.isOff(stored = 214.834639, exact = 214.831009))
        assertTrue(!PositionRepair.isOff(stored = 214.831009, exact = 214.8310091))
        assertTrue(!PositionRepair.isOff(stored = 359.999999, exact = 0.000001))
    }
}
