package eu.kastroguru.astrodiary

import eu.kastroguru.astrodiary.ui.chart.spreadOnCircle
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Label spreading on the transit wheel ([spreadOnCircle]): the strip's rule, on a closed circle. */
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
