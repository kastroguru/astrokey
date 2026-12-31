package eu.kastroguru.astrodiary.data

import android.annotation.SuppressLint
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import eu.kastroguru.astrodiary.domain.interpretation.Bilingual
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Locale

/**
 * A language of the app. [tag] is the locale tag, the resource folder and the asset folder. Only a
 * [finished] one is offered to people: the rest would show English in the middle of a screen.
 */
enum class AppLanguage(val tag: String, val ownName: String, val finished: Boolean = false) {
    BULGARIAN("bg", "Български", finished = true),
    ENGLISH("en", "English", finished = true),
    GERMAN("de", "Deutsch", finished = true),
    SPANISH("es", "Español", finished = true),
    FRENCH("fr", "Français", finished = true),
    ITALIAN("it", "Italiano", finished = true),
    POLISH("pl", "Polski", finished = true),
    RUSSIAN("ru", "Русский", finished = true),
    SERBIAN("sr-Latn", "Srpski", finished = true),
    TURKISH("tr", "Türkçe", finished = true);

    companion object {
        fun of(tags: String): AppLanguage =
            values().firstOrNull { tags.startsWith(it.tag, ignoreCase = true) }
                // "sr-RS" on a phone means Serbian too, whichever alphabet the app writes it in.
                ?: values().firstOrNull { tags.substringBefore('-').equals(it.tag.substringBefore('-'), ignoreCase = true) }
                ?: ENGLISH

        val offered: List<AppLanguage> = values().filter { it.finished }

        /** The offered ones, the phone's own first. */
        fun inOrder(first: AppLanguage): List<AppLanguage> = offered.sortedByDescending { it == first }
    }
}

/**
 * The written texts in the language of the app.
 *
 * Bulgarian and English live beside each other in the source. Every other language is one file,
 * `assets/i18n/<tag>/core.json`, keyed by a hash of the English text, so a text can move or be used
 * twice without touching the translations — and editing the English drops the stale translation
 * instead of showing it. A text without a translation falls back to English.
 *
 * The files are built by `tools/i18n/i18n.py`.
 */
@SuppressLint("StaticFieldLeak") // the application context, which lives as long as the process
object AppText {

    private var context: Context? = null
    private var loadedFor: AppLanguage? = null
    private var table: JSONObject? = null

    fun init(app: Context) { context = app.applicationContext }

    val language: AppLanguage
        get() {
            val chosen = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            return AppLanguage.of(chosen.ifEmpty { Locale.getDefault().toLanguageTag() })
        }

    fun of(en: String, bg: String): String = when (val lang = language) {
        AppLanguage.BULGARIAN -> bg
        AppLanguage.ENGLISH -> en
        else -> translation(lang, en) ?: en
    }

    fun of(text: Bilingual): String =
        if (text.parts.isEmpty()) of(text.en, text.bg) else text.parts.joinToString("\n\n") { of(it) }

    /** Whether the current language has this very text, rather than English standing in for it. */
    fun has(text: Bilingual): Boolean = when (val lang = language) {
        AppLanguage.BULGARIAN, AppLanguage.ENGLISH -> true
        else -> if (text.parts.isEmpty()) translation(lang, text.en) != null else text.parts.all(::has)
    }

    /** Reads the file ahead of the first screen that needs it. */
    fun preload() { language.takeIf { it != AppLanguage.BULGARIAN && it != AppLanguage.ENGLISH }?.let(::tableFor) }

    private fun translation(lang: AppLanguage, en: String): String? =
        tableFor(lang)?.optString(key(en))?.takeIf { it.isNotEmpty() }

    @Synchronized
    private fun tableFor(lang: AppLanguage): JSONObject? {
        if (loadedFor != lang) {
            table = runCatching {
                context!!.assets.open("i18n/${lang.tag}/core.json").use { JSONObject(it.readBytes().toString(Charsets.UTF_8)) }
            }.getOrNull()
            loadedFor = lang
        }
        return table
    }

    /** First ten hex digits of the SHA-1 of the English text; `i18n.py` computes the same. */
    fun key(en: String): String = MessageDigest.getInstance("SHA-1").digest(en.toByteArray())
        .take(5).joinToString("") { "%02x".format(Locale.ROOT, it) }
}

/** English to Bulgarian, as every text object in the code writes its pairs. */
fun Pair<String, String>.loc(): String = AppText.of(first, second)

fun tr(en: String, bg: String): String = AppText.of(en, bg)

/** A date pattern in the word order of the app's language: "23. Dezember 2026", "23 de diciembre de 2026". */
fun datePattern(skeleton: String): String =
    android.text.format.DateFormat.getBestDateTimePattern(Locale.getDefault(), skeleton)

/** Day, month in words and year; Bulgarian and English keep the form the app has always used. */
fun longDatePattern(year: Boolean = true): String = when (AppText.language) {
    AppLanguage.BULGARIAN, AppLanguage.ENGLISH -> if (year) "d MMMM yyyy" else "d MMMM"
    else -> datePattern(if (year) "dMMMMy" else "dMMMM")
}
