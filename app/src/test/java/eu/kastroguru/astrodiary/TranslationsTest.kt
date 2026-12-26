package eu.kastroguru.astrodiary

import eu.kastroguru.astrodiary.data.AppLanguage
import eu.kastroguru.astrodiary.data.AppText
import eu.kastroguru.astrodiary.domain.interpretation.written.SunInSign
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Guards the languages that come from `tools/i18n`: a gap there shows English in the middle of a screen. */
class TranslationsTest {

    private val translated = AppLanguage.values().toList() - AppLanguage.BULGARIAN - AppLanguage.ENGLISH
    private val ready = translated.filter { File("src/main/assets/i18n/${it.tag}/core.json").exists() }

    private fun strings(folder: String) = Regex("""<string name="(\w+)"[^>]*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)
        .findAll(File("src/main/res/$folder/strings.xml").readText()).associate { it.groupValues[1] to it.groupValues[2] }

    private fun folder(l: AppLanguage) = "values-" + if ('-' in l.tag) "b+" + l.tag.replace('-', '+') else l.tag

    private fun placeholders(s: String) = Regex("""%(\d+\$)?[a-zA-Z]""").findAll(s.replace("%%", "")).map { it.value }.sorted().toList()

    @Test
    fun everyInterfaceStringIsTranslatedWithItsArguments() {
        val en = strings("values")
        for (l in ready) {
            val own = strings(folder(l))
            assertEquals("${l.tag}: missing", emptySet<String>(), en.keys - own.keys)
            assertEquals("${l.tag}: arguments", emptyList<String>(), en.keys.filter { placeholders(en.getValue(it)) != placeholders(own.getValue(it)) })
        }
    }

    /** The app and i18n.py must hash a text the same way, or every lookup silently falls back to English. */
    @Test
    fun theAppFindsWhatTheToolWrote() {
        for (l in ready) {
            val file = File("src/main/assets/i18n/${l.tag}/core.json").readText()
            assertTrue(l.tag, SunInSign.entries.values.all { "\"${AppText.key(it.en)}\":" in file })
        }
    }

    @Test
    fun androidOffersExactlyTheFinishedLanguages() {
        val listed = Regex("android:name=\"([^\"]+)\"").findAll(File("src/main/res/xml/locales_config.xml").readText()).map { it.groupValues[1] }.toSet()
        assertEquals(AppLanguage.offered.map { it.tag }.toSet(), listed)
    }

    /** On Android 12 and older a language set in any other way is forgotten when the app is closed. */
    @Test
    fun theLanguageIsSetInOnePlaceOnly() {
        val setters = File("src/main/java").walkTopDown().filter { it.extension == "kt" && ".setApplicationLocales(" in it.readText() }
        assertEquals(listOf("ChosenLanguage.kt"), setters.map { it.name }.toList())
    }

    /** By default Google Play sends a phone only the languages in its settings, and the app offers all of its own. */
    @Test
    fun everyPhoneGetsEveryLanguage() {
        assertTrue(Regex("""bundle\s*\{\s*language\s*\{\s*enableSplit = false""").containsMatchIn(File("build.gradle.kts").readText()))
    }

    @Test
    fun aPhoneLanguageFindsItsAppLanguage() {
        assertEquals(AppLanguage.SERBIAN, AppLanguage.of("sr-RS"))
        assertEquals(AppLanguage.SERBIAN, AppLanguage.of("sr-Latn"))
        assertEquals(AppLanguage.GERMAN, AppLanguage.of("de-AT"))
        assertEquals(AppLanguage.BULGARIAN, AppLanguage.of("bg-BG"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.of("ja-JP"))
    }
}
