package eu.kastroguru.astrodiary

import de.thmac.swisseph.SweDate
import de.thmac.swisseph.SwissEph
import eu.kastroguru.astrodiary.data.db.entity.BirthDataEntity
import eu.kastroguru.astrodiary.data.db.entity.HistoryEventEntity
import eu.kastroguru.astrodiary.data.inHouses
import eu.kastroguru.astrodiary.domain.calculator.AstroCalculator
import eu.kastroguru.astrodiary.domain.calculator.housesAt
import eu.kastroguru.astrodiary.domain.model.ChartUtil
import eu.kastroguru.astrodiary.domain.model.Houses
import eu.kastroguru.astrodiary.domain.model.ZodiacSign
import eu.kastroguru.astrodiary.domain.synastry.Resonance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/**
 * Up to 1.8 cusps 1 and 10 were taken for the Ascendant and the Midheaven in every house system. In
 * Equal cusp 10 is not the Midheaven and in Whole Sign neither is, so there the wheel, the aspects to
 * the angles, the Lot of Fortune, the directions and the pair reading went by the wrong points.
 */
class HousesTest {

    private val swe = SwissEph()

    /** Sofia on 1 September 2000, 12:15 UT: Ascendant 16°25′ Sagittarius, Midheaven 8°44′ Libra. */
    private fun sample(system: Char): Houses =
        swe.housesAt(SweDate(2000, 9, 1, 12.25, SweDate.SE_GREG_CAL).julDay, 42.7, 23.3, system)

    private val anglesAreCusps = listOf('P', 'K', 'R', 'O')
    private val everySystem = anglesAreCusps + listOf('E', 'W')

    /** Expected degrees from the C library (pyswisseph 2.0). */
    @Test
    fun theAnglesAreTheSameInEveryHouseSystem() {
        for (system in everySystem) {
            assertEquals("Ascendant in $system", 256.42425, sample(system).ascendant, 0.0001)
            assertEquals("Midheaven in $system", 188.72508, sample(system).midheaven, 0.0001)
        }
        assertEquals(240.0, sample('W').cusps[0], 0.0001)
        assertEquals(150.0, sample('W').cusps[9], 0.0001)
        assertEquals(166.42425, sample('E').cusps[9], 0.0001)
    }

    @Test
    fun aWheelDrawsEveryCuspAndEveryAngleOnce() {
        for (system in anglesAreCusps) {
            val lines = sample(system).lines
            assertEquals("lines in $system", 12, lines.size)
            assertEquals(mapOf(0 to "asc", 3 to "ic", 6 to "dsc", 9 to "mc"),
                lines.withIndex().filter { it.value.angle != null }.associate { it.index to it.value.angle })
        }
        fun beside(system: Char) = sample(system).lines.drop(12).associate { it.angle to it.isCusp }
        assertEquals(mapOf("asc" to false, "dsc" to false, "mc" to false, "ic" to false), beside('W'))
        assertEquals(mapOf("mc" to false, "ic" to false), beside('E'))
    }

    @Test
    fun aHouseNumberKeepsClearOfAnAngle() {
        val placidus = sample('P')
        for (house in 1..12) {
            val start = placidus.cusps[house - 1]
            val middle = start + (placidus.cusps[house % 12] - start).mod(360.0) / 2
            assertEquals("house $house", middle.mod(360.0), placidus.numberAt(house), 1e-9)
        }
        for (system in listOf('E', 'W')) for (house in 1..12) {
            val houses = sample(system)
            val number = houses.numberAt(house)
            assertEquals("the number of house $house in $system", house, AstroCalculator.planetHouse(number, houses.cusps))
            for ((angle, longitude) in houses.angles)
                assertTrue("$house beside $angle in $system", abs(number - longitude).let { minOf(it, 360 - it) } > 7.0)
        }
    }

    @Test
    fun theLotOfFortuneDoesNotDependOnTheHouseSystem() {
        val expected = (256.42425 + 40.0 - 159.3).mod(360.0)       // by day: Ascendant + Moon − Sun
        for (system in everySystem)
            assertEquals(system.toString(), expected, ChartUtil.partOfFortune(sample(system), sun = 159.3, moon = 40.0).absoluteDegree, 0.0001)
    }

    /** The Descendant stands at 16°25′ Gemini, so in Whole Sign the 7th house begins below the horizon. */
    @Test
    fun aSunUnderTheHorizonIsNightEvenInTheSeventhHouse() {
        val houses = sample('W')
        assertEquals(7, AstroCalculator.planetHouse(70.0, houses.cusps))
        val byNight = (256.42425 + 70.0 - 40.0).mod(360.0)         // by night: Ascendant + Sun − Moon
        assertEquals(byNight, ChartUtil.partOfFortune(houses, sun = 70.0, moon = 40.0).absoluteDegree, 0.0001)
    }

    @Test
    fun aPairReadingAsksByTheRealAngles() {
        for (system in everySystem) {
            val chart = Resonance.Chart(emptyMap(), sample(system))
            assertEquals("Descendant in $system", ZodiacSign.GEMINI, chart.descendantSign)
            assertEquals("Imum Coeli in $system", ZodiacSign.ARIES, chart.imumCoeliSign)
        }
    }

    /** What the repair does to a row saved under another house system. */
    @Test
    fun movingARowToOtherHousesTouchesNothingElse() {
        val cusps = sample('P').cusps
        val chart = row(BirthDataEntity::class).copy(sunD = 200.0, moonD = 260.0)
        val event = row(HistoryEventEntity::class).copy(sunD = 200.0, moonD = 260.0)
        val movedChart = chart.inHouses(cusps)
        val movedEvent = event.inHouses(cusps)
        assertEquals(listOf(10, 1), listOf(movedChart.sunH, movedChart.moonH))
        assertEquals(listOf(10, 1), listOf(movedEvent.sunH, movedEvent.moonH))

        val houseColumn = Regex("cusp\\d+|[a-z]+H")
        for ((before, after) in listOf(chart to movedChart, event to movedEvent)) {
            val old = columns(before); val new = columns(after)
            assertEquals(cusps, (1..12).map { new["cusp$it"] })
            assertEquals(13, new.keys.count { it.endsWith("H") })
            assertEquals(old.filterKeys { !houseColumn.matches(it) }, new.filterKeys { !houseColumn.matches(it) })
            for ((name, house) in new.filterKeys { it.endsWith("H") })
                assertEquals(name, AstroCalculator.planetHouse(new[name.dropLast(1) + "D"] as Double, cusps), house)
        }
        assertEquals("a row already in these houses stays as it is", movedChart, movedChart.inHouses(cusps))
    }

    private fun columns(row: Any): Map<String, Any?> = row.javaClass.declaredFields
        .filter { !java.lang.reflect.Modifier.isStatic(it.modifiers) }
        .associate { it.isAccessible = true; it.name to it.get(row) }

    /** Beyond the polar circle Placidus does not exist; the library answers with Porphyry, whose cusps 1 and 10 are the angles too. */
    @Test
    fun theStoredSystemHasItsAnglesOnTheCuspsEverywhere() {
        for (latitude in listOf(-90.0, -66.6, 0.0, 66.6, 75.0, 89.99, 90.0)) for (hour in 0..23) {
            val h = swe.housesAt(SweDate(2000, 9, 1, hour.toDouble(), SweDate.SE_GREG_CAL).julDay, latitude, 23.3, AstroCalculator.STORED_HOUSE_SYSTEM)
            assertTrue("$latitude at $hour: $h", (h.cusps + h.ascendant + h.midheaven).all { !it.isNaN() && !it.isInfinite() })
            assertEquals("Ascendant at $latitude", h.ascendant, h.cusps[0], 1e-9)
            assertEquals("Midheaven at $latitude", h.midheaven, h.cusps[9], 1e-9)
        }
    }
}
