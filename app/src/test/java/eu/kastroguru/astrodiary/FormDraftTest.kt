package eu.kastroguru.astrodiary

import eu.kastroguru.astrodiary.ui.common.MomentDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The bottom tabs rebuild a screen every time it is opened again. A form that keeps what was entered
 * only in its own fields loses it there: a chosen birth date came back as 1 January 1990.
 */
class FormDraftTest {

    @Test fun aNewFormHasAMomentButNoPlace() {
        val draft = MomentDraft()
        assertEquals("1990-01-01", draft.dateLabel)
        assertEquals("12:00", draft.timeLabel)
        assertFalse(draft.hasPlace)
        draft.setPlace(43.2, 27.9, "Europe/Sofia", "Varna", "")
        assertTrue(draft.hasPlace)
    }

    @Test fun bothFormsKeepTheirDraftWhenTheScreenIsRebuilt() {
        val ui = File("src/main/java/eu/kastroguru/astrodiary/ui")
        for (path in listOf("birthdata/BirthDataFormFragment.kt", "events/EventFormFragment.kt")) {
            val source = File(ui, path).readText()
            assertTrue("$path does not save its draft", "draft.save(outState)" in source)
            assertTrue("$path does not restore its draft", "draft.restore(savedInstanceState)" in source)
            // The stored row is loaded once; a second time it would replace what was typed since.
            val loads = Regex("viewModel\\.selectItem\\(").findAll(source).toList()
            assertEquals("$path loads the stored row in one place", 1, loads.size)
            val before = source.substring(0, loads[0].range.first).lines().takeLast(4).joinToString("\n")
            assertTrue("$path loads the stored row over the draft", "!draft.filled" in before)
        }
    }
}
