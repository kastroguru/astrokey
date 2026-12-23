package eu.kastroguru.astrodiary.ui.now

import android.graphics.Typeface
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.updatePadding
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.domain.sky.SkyEvent

/** The two lists under the sky: what is special in it now, told in full, and what comes next. */
internal class SkyEventCards(private val box: LinearLayout, private val words: SkyWords) {

    private val ctx = box.context
    private fun dp(v: Int) = (v * ctx.resources.displayMetrics.density).toInt()

    fun render(now: List<SkyEvent>, next: List<SkyEvent>, onPlay: (SkyEvent) -> Unit, onGoTo: (SkyEvent) -> Unit) {
        box.removeAllViews()
        if (now.isNotEmpty()) {
            box.addView(heading(R.string.sky_now_title))
            for (e in now) box.addView(card().apply {
                addView(line(words.title(e), R.color.text_primary, 16f, bold = true))
                addView(line(words.whenAndWhere(e), R.color.gold, 13f, top = 2))
                addView(line(words.text(e), R.color.text_secondary, 15f, top = 8).apply { setLineSpacing(0f, 1.15f) })
                addView(line(ctx.getString(R.string.sky_play_again), R.color.gold, 12f, top = 8))
                setOnClickListener { onPlay(e) }
            })
        }
        if (next.isNotEmpty()) {
            box.addView(heading(R.string.sky_next_title))
            box.addView(card().apply {
                isClickable = false
                next.forEachIndexed { i, e ->
                    if (i > 0) addView(View(ctx).apply {
                        setBackgroundColor(ContextCompat.getColor(ctx, R.color.divider))
                        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1))
                    })
                    addView(LinearLayout(ctx).apply {
                        orientation = LinearLayout.VERTICAL
                        updatePadding(top = dp(9), bottom = dp(9))
                        addView(line(words.title(e), R.color.text_primary, 15f))
                        addView(line(words.whenAndWhere(e), R.color.text_secondary, 13f, top = 1))
                        setOnClickListener { onGoTo(e) }
                    })
                }
                addView(line(ctx.getString(R.string.sky_next_hint), R.color.gold, 12f, top = 4))
            })
        }
    }

    private fun heading(@StringRes text: Int) = line(ctx.getString(text), R.color.gold, 13f).apply {
        isAllCaps = true
        letterSpacing = 0.1f
        updatePadding(left = dp(4), top = dp(10), bottom = dp(2))
    }

    private fun card() = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundResource(R.drawable.bg_reading_card)
        updatePadding(dp(14), dp(10), dp(14), dp(12))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply { topMargin = dp(6) }
    }

    private fun line(text: String, color: Int, size: Float, top: Int = 0, bold: Boolean = false) = TextView(ctx).apply {
        this.text = text
        textSize = size
        setTextColor(ContextCompat.getColor(ctx, color))
        if (bold) setTypeface(typeface, Typeface.BOLD)
        updatePadding(top = dp(top))
    }
}
