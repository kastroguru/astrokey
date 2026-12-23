package eu.kastroguru.astrodiary.ui.common

import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.StyleSpan

/** The one mark our written texts use: `**bold**`. Everything else is shown as it stands. */
fun richText(text: String): CharSequence {
    if ("**" !in text) return text
    val out = SpannableStringBuilder()
    text.split("**").forEachIndexed { i, part ->
        val start = out.length
        out.append(part)
        if (i % 2 == 1) out.setSpan(StyleSpan(Typeface.BOLD), start, out.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    return out
}
