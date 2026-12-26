package eu.kastroguru.astrodiary.domain.interpretation

/**
 * One piece of interpretation text in the two languages it is written in. Every other language is a
 * translation looked up by the English text (see `data/AppText`), so nothing here grows with them.
 *
 * The interpretation layer is deliberately free of Android and of any screen: it is plain data that
 * can be shown in a natal chart screen, a bottom sheet, a report or a future "what am I like" page
 * without being rewritten. Picking the language stays with the UI.
 *
 * [parts] is set when the text was put together from written ones: a translation exists for each
 * part, not for the joined result.
 */
data class Bilingual(val en: String, val bg: String, val parts: List<Bilingual> = emptyList()) {
    /** True when both languages are actually written — used by the coverage tests. */
    val isComplete: Boolean get() = en.isNotBlank() && bg.isNotBlank()

    companion object {
        /** Written texts one under another. */
        fun paragraphs(vararg parts: Bilingual) = Bilingual(
            en = parts.joinToString("\n\n") { it.en },
            bg = parts.joinToString("\n\n") { it.bg },
            parts = parts.toList(),
        )
    }
}

/** Shorthand so the content files read as content and not as code. */
internal fun t(en: String, bg: String) = Bilingual(en, bg)
