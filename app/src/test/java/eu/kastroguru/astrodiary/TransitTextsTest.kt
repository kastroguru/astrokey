package eu.kastroguru.astrodiary

import eu.kastroguru.astrodiary.domain.humandesign.TransitInterpretations
import eu.kastroguru.astrodiary.domain.model.Planet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The transit corpus: nothing missing, nothing repeated, nothing in the wrong voice or alphabet. */
class TransitTextsTest {

    private val keys = Planet.values().map { it.key }
    private val all = TransitInterpretations.general + TransitInterpretations.byAspect

    @Test fun everyPairAndEveryAspectIsWritten() {
        assertEquals(keys.flatMap { t -> keys.map { "${t}_$it" } }.toSet(), TransitInterpretations.general.keys)
        assertEquals(keys.flatMap { t -> listOf(0, 60, 90, 120, 150, 180).map { "${t}_$it" } }.toSet(), TransitInterpretations.byAspect.keys)
    }

    @Test fun noTextIsUsedTwice() {
        val texts = all.values.flatMap { listOf(it.first, it.second) }
        assertEquals(texts.size, texts.toSet().size)
    }

    @Test fun eachLanguageKeepsToItsOwnAlphabet() = all.forEach { (key, text) ->
        assertTrue(key, text.first.none { it in 'а'..'я' || it in 'А'..'Я' })
        assertTrue(key, text.second.none { it in 'a'..'z' || it in 'A'..'Z' })
    }

    @Test fun theTextNeverNamesWhatTheHeadingAlreadySays() {
        val names = Regex("(?<!\\p{L})(транзит|наталн|меркурий|венера|юпитер|сатурн|уран|нептун|плутон|хирон|раху|лилит|квадрат|тригон|опозици|съвпадени|transit|natal|mercury|venus|jupiter|saturn|uranus|neptune|pluto|chiron|lilith|square|trine)", RegexOption.IGNORE_CASE)
        all.forEach { (key, t) -> listOf(t.first, t.second).forEach { assertTrue("$key: $it", names.find(it) == null) } }
    }

    @Test fun bulgarianAddressesTheReaderFormally() {
        val informal = Regex("(?<!\\p{L})(ти|теб|твоя|твоят|твоето|твоите|си ти)(?!\\p{L})", RegexOption.IGNORE_CASE)
        val quoted = Regex("„[^“]*“")
        all.forEach { (key, t) -> assertTrue(key, informal.find(t.second.replace(quoted, "")) == null) }
    }
}
