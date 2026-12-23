package eu.kastroguru.astrodiary

import eu.kastroguru.astrodiary.domain.humandesign.HdCrossAngle
import eu.kastroguru.astrodiary.domain.humandesign.HdCrossTexts
import eu.kastroguru.astrodiary.domain.humandesign.crossAngle
import org.junit.Assert.assertEquals
import org.junit.Test

/** The angle follows from the profile: seven right, one juxtaposition, four left. */
class IncarnationCrossTest {
    @Test fun angleOfEveryProfile() {
        val right = listOf(1 to 3, 1 to 4, 2 to 4, 2 to 5, 3 to 5, 3 to 6, 4 to 6)
        val left = listOf(5 to 1, 5 to 2, 6 to 2, 6 to 3)
        right.forEach { (p, d) -> assertEquals("$p/$d", HdCrossAngle.RIGHT, crossAngle(p, d)) }
        left.forEach { (p, d) -> assertEquals("$p/$d", HdCrossAngle.LEFT, crossAngle(p, d)) }
        assertEquals(HdCrossAngle.JUXTAPOSITION, crossAngle(4, 1))
    }

    @Test fun everyAngleIsExplained() = assertEquals(HdCrossAngle.values().toSet(), HdCrossTexts.angle.keys)
}
