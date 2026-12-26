package eu.kastroguru.astrodiary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Work handed to `View.post` can run after the fragment's view is destroyed (a tab tapped while
 * the app is still starting). `binding` is null by then and the app crashes, so such a block may
 * use only views it captured beforehand.
 */
class PostedViewWorkTest {

    @Test
    fun postedBlocksDoNotReadTheBinding() {
        val ui = File("src/main/java/eu/kastroguru/astrodiary/ui")
        val fragments = ui.walkTopDown().filter { it.name.endsWith("Fragment.kt") }.toList()
        assertTrue("no fragments found under $ui", fragments.isNotEmpty())
        val offenders = fragments.flatMap { file ->
            postedBlocks(file.readText())
                .filter { Regex("""\bbinding\b""").containsMatchIn(it) }
                .map { "${file.name}: ${it.trim().lineSequence().first()}" }
        }
        assertEquals(emptyList<String>(), offenders)
    }

    private fun postedBlocks(source: String): List<String> =
        Regex("""\.post(Delayed)?\s*(\([^)]*\)\s*)?\{""").findAll(source).map { match ->
            val start = match.range.last + 1
            var depth = 1
            var i = start
            while (depth > 0) {
                when (source[i++]) { '{' -> depth++; '}' -> depth-- }
            }
            source.substring(start, i - 1)
        }.toList()
}
