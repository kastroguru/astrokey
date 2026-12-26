package eu.kastroguru.astrodiary

import eu.kastroguru.astrodiary.ui.chart.spreadOnCircle
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Label spreading on every wheel ([spreadOnCircle]): the strip's rule, on a closed circle. */
class TransitWheelSpreadTest {

    private val eps = 1e-9

    @Test
    fun labelsWithRoomDoNotMove() {
        assertArrayEquals(doubleArrayOf(350.0, 10.0, 120.0), spreadOnCircle(listOf(350.0, 10.0, 120.0), 8.0), eps)
    }

    @Test
    fun aCrowdAcrossZeroIsCentredLikeAnyOther() {
        assertArrayEquals(doubleArrayOf(356.0, 4.0), spreadOnCircle(listOf(359.0, 1.0), 8.0), eps)
    }

    /**
     * Five planets in Capricorn on the Descendant, which is where the circle's angles start again from
     * zero. The natal wheel used to average 357° and 6° to 181° and drew two of them in Cancer.
     */
    @Test
    fun aGroupOnTheDescendantStaysThere() {
        val capricorn = listOf(4.4, 14.3, 18.0, 18.9, 24.2)
        val shown = spreadOnCircle(capricorn, 9.5)
        capricorn.forEachIndexed { i, exact ->
            val moved = (shown[i] - exact + 180.0).mod(360.0) - 180.0
            assertTrue("$exact moved by $moved", moved in -19.0..19.0)
        }
        assertArrayEquals("side by side, in order", DoubleArray(5) { (shown[0] + it * 9.5).mod(360.0) }, shown, 1e-6)
    }

    /** No label goes further than half the width of the largest group there can be. */
    @Test
    fun noLabelIsThrownAcrossTheWheel() {
        val rnd = Random(11)
        repeat(4_000) {
            val width = if (it % 2 == 0) 360.0 else 60.0
            val from = rnd.nextDouble(360.0)
            val exact = List(13) { (from + rnd.nextDouble(width)).mod(360.0) }
            spreadOnCircle(exact, 9.5).forEachIndexed { i, shown ->
                val moved = (shown - exact[i] + 180.0).mod(360.0) - 180.0
                assertTrue("${exact[i]} moved by $moved", moved in -57.1..57.1)
            }
        }
    }

    @Test
    fun thirteenBodiesNeverOverlap() {
        val rnd = Random(7)
        repeat(2_000) {
            // Half the skies are bunched into one sign, which is where labels fight for room.
            val width = if (it % 2 == 0) 360.0 else 30.0
            val from = rnd.nextDouble(360.0)
            val shown = spreadOnCircle(List(13) { (from + rnd.nextDouble(width)).mod(360.0) }, 9.5).sorted()
            shown.indices.forEach { i ->
                val gap = (shown[(i + 1) % 13] - shown[i]).mod(360.0)
                assertTrue("gap $gap", gap >= 9.5 - 1e-6)
            }
        }
    }
}
