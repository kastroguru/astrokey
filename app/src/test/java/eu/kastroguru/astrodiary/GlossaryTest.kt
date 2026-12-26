package eu.kastroguru.astrodiary

import eu.kastroguru.astrodiary.ui.help.Glossary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlossaryTest {
    @Test fun everyTermIsExplainedInBothLanguagesOnce() {
        val all = Glossary.all
        assertEquals(all.size, all.map { it.name.first }.toSet().size)
        assertEquals(all.size, all.map { it.name.second }.toSet().size)
        for (t in all) {
            assertTrue(t.name.first, t.text.first.length > 40 && t.text.second.length > 40)
            assertTrue(t.name.second, Regex("[а-яА-Я]").containsMatchIn(t.text.second))
            assertTrue(t.name.first, !Regex("[а-яА-Я]").containsMatchIn(t.name.first + t.text.first))
        }
    }

    /** The table shows these codes; each must be in the entry its header opens. */
    @Test fun theTableHeaderExplainsEveryDignityCode() {
        val dignity = Glossary.table.first { "dignity" in it.name.first }.text
        for (code in listOf("Dm", "Ex", "Dt", "Fl")) assertTrue(code, "$code:" in dignity.first && "$code:" in dignity.second)
    }
}
