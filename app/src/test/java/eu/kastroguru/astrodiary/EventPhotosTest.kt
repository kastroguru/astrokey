package eu.kastroguru.astrodiary

import eu.kastroguru.astrodiary.ui.events.EventPhotos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EventPhotosTest {
    /** Whatever the camera, what is decoded stays under twice the wanted size and never falls below it. */
    @Test fun aPhotoIsNeverDecodedMuchLargerThanItIsShown() {
        for (longest in listOf(300, 400, 799, 800, 1600, 4000, 8160, 12000, 16320)) for (px in listOf(400, 1080)) {
            val left = longest / EventPhotos.sampleFor(longest, px)
            assertTrue("$longest -> $left for $px", left < px * 2)
            assertTrue("$longest -> $left for $px", left >= minOf(px, longest))
        }
        assertEquals(1, EventPhotos.sampleFor(300, 400))
    }
}
