package eu.kastroguru.astrodiary.ui.transit

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.domain.calculator.TransitTimeline
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The aspect's strength over time: 1.0 where it is exact, 0.0 where it is out of orb.
 *
 * Every date a reader needs is on the drawing itself: the exact days above their peaks, and under
 * the axis the day each spell begins and the day it ends. A slow planet can leave orb and come back
 * months later when it turns retrograde over the same degree — separate humps on this curve, which
 * is the thing that is hard to picture from dates in a row.
 */
class AspectStrengthView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyle: Int = 0
) : View(context, attrs, defStyle) {

    data class Data(
        val curve: List<TransitTimeline.Sample>,
        val stretches: List<TransitTimeline.Stretch>,
        val nowMs: Long,
    )

    var data: Data? = null
        set(value) {
            if (field == value) return
            field = value
            animateIn()
        }

    /** How much of the curve is drawn, left to right. */
    private var reveal = 1f
    private var animator: ValueAnimator? = null

    private fun animateIn() {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1100
            interpolator = DecelerateInterpolator(1.6f)
            addUpdateListener { reveal = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = dp(2.5f)
        strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = dp(1f) }
    private val marker = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = dp(1.5f)
        pathEffect = DashPathEffect(floatArrayOf(dp(4f), dp(4f)), 0f)
    }
    private val leader = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = dp(1f) }
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val label = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = sp(11f) }

    private val path = Path()

    private fun dp(v: Float) = v * resources.displayMetrics.density
    private fun sp(v: Float) = v * resources.displayMetrics.scaledDensity

    private val row get() = label.textSize * 1.35f

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        setMeasuredDimension(measuredWidth, (dp(118f) + row * (TOP_ROWS + BOTTOM_ROWS)).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        val d = data ?: return
        if (d.curve.size < 2) return

        val accent = ContextCompat.getColor(context, R.color.gold)
        val primary = ContextCompat.getColor(context, R.color.text_primary)
        val secondary = ContextCompat.getColor(context, R.color.text_secondary)

        val padL = dp(20f); val padR = dp(10f)
        val padT = dp(8f) + row * TOP_ROWS; val padB = dp(8f) + row * BOTTOM_ROWS
        val w = width.toFloat(); val h = height.toFloat()
        val plotW = w - padL - padR; val plotH = h - padT - padB
        val axisY = padT + plotH

        // Zoom to where anything actually happens: a Pluto scan spans years but the aspect may be
        // in orb for two months of it, and a flat line either side says nothing.
        val scanFrom = d.curve.first().ms
        val scanTo = d.curve.last().ms
        val begins = d.stretches.firstOrNull()?.let { it.enterMs ?: scanFrom } ?: scanFrom
        val ends = d.stretches.lastOrNull()?.let { it.exitMs ?: scanTo } ?: scanTo
        val pad = ((ends - begins).coerceAtLeast(3_600_000L) * 0.08).toLong()
        val fromMs = maxOf(scanFrom, begins - pad)
        val toMs = minOf(scanTo, ends + pad)
        val range = (toMs - fromMs).toFloat().coerceAtLeast(1f)
        fun x(ms: Long) = padL + plotW * ((ms - fromMs).toFloat() / range)
        fun y(strength: Double) = padT + plotH * (1f - strength.toFloat())

        // Grid: 0, ½ and 1 — "1" is exact, "0" is out of range.
        grid.color = ContextCompat.getColor(context, R.color.card_stroke)
        label.color = secondary
        for ((value, text) in listOf(1.0 to "1", 0.5 to "", 0.0 to "0")) {
            val yy = y(value)
            canvas.drawLine(padL, yy, w - padR, yy, grid)
            if (text.isNotEmpty()) canvas.drawText(text, dp(4f), yy + label.textSize * 0.36f, label)
        }

        // The curve, one spell at a time so the current one can stand out. The edges and the exact
        // hits are added to the samples: between two samples four days apart the peak would
        // otherwise be cut off below 1.
        canvas.save()
        canvas.clipRect(0f, 0f, padL + (plotW + padR) * reveal, h)
        for (s in d.stretches) {
            val from = s.enterMs ?: scanFrom
            val to = s.exitMs ?: scanTo
            val points = d.curve.filter { it.ms in from..to }.map { it.ms to it.strength } +
                listOfNotNull(s.enterMs?.let { it to 0.0 }, s.exitMs?.let { it to 0.0 }) +
                s.exactMs.map { it to 1.0 }
            val sorted = points.sortedBy { it.first }
            if (sorted.size < 2) continue

            path.reset()
            sorted.forEachIndexed { i, (ms, v) -> if (i == 0) path.moveTo(x(ms), y(v)) else path.lineTo(x(ms), y(v)) }
            line.color = accent
            line.alpha = if (s.isCurrent) 255 else 150
            canvas.drawPath(path, line)
            path.lineTo(x(sorted.last().first), axisY)
            path.lineTo(x(sorted.first().first), axisY)
            path.close()
            fill.color = accent
            fill.alpha = if (s.isCurrent) 85 else 40
            canvas.drawPath(path, fill)
        }

        // "Now".
        if (d.nowMs in fromMs..toMs) {
            marker.color = secondary
            val nowX = x(d.nowMs)
            canvas.drawLine(nowX, padT, nowX, axisY, marker)
            val text = context.getString(R.string.aspect_graph_now)
            label.color = secondary
            val tw = label.measureText(text)
            val tx = if (nowX + dp(4f) + tw > w - padR) nowX - dp(4f) - tw else nowX + dp(4f)
            canvas.drawText(text, tx, axisY - dp(5f), label)
        }

        val formats = dateFormats(toMs - fromMs)
        val exact = d.stretches.flatMap { it.exactMs }
        for (hit in exact) {
            dot.color = accent
            canvas.drawCircle(x(hit), y(1.0), dp(4f), dot)
        }
        val topRows = FloatArray(TOP_ROWS) { Float.NEGATIVE_INFINITY }
        for (hit in exact) {
            drawDate(canvas, formats.format(Date(hit)), x(hit), padL, w - padR, topRows, accent, bold = true) { r ->
                padT - dp(9f) - r * row
            }
        }

        // The first and last day of every spell, under the axis and joined to the point they mean.
        // Two close dates take two rows rather than one of them being dropped.
        val bottomRows = FloatArray(BOTTOM_ROWS) { Float.NEGATIVE_INFINITY }
        val edges = d.stretches
            .flatMap { s -> listOfNotNull(s.enterMs, s.exitMs).map { it to s.isCurrent } }
        for ((ms, current) in edges) {
            val r = drawDate(
                canvas, formats.format(Date(ms)), x(ms), padL, w - padR, bottomRows,
                if (current) primary else secondary, bold = current,
            ) { r -> axisY + dp(6f) + (r + 1) * row - row * 0.2f }
            if (r >= 0) {
                leader.color = if (current) primary else secondary
                leader.alpha = 130
                canvas.drawLine(x(ms), axisY, x(ms), axisY + dp(6f) + r * row, leader)
            }
        }
        canvas.restore()
    }

    /** Writes a date centred on [cx] in the first row with room for it; returns the row, or -1. */
    private fun drawDate(
        canvas: Canvas, text: String, cx: Float, left: Float, right: Float,
        rowEnds: FloatArray, color: Int, bold: Boolean, baseline: (Int) -> Float,
    ): Int {
        label.isFakeBoldText = bold
        val tw = label.measureText(text)
        val tx = (cx - tw / 2).coerceIn(left, (right - tw).coerceAtLeast(left))
        val r = rowEnds.indexOfFirst { tx >= it }
        if (r >= 0) {
            label.color = color
            canvas.drawText(text, tx, baseline(r), label)
            rowEnds[r] = tx + tw + dp(7f)
        }
        label.isFakeBoldText = false
        return r
    }

    /** A Moon transit is over in hours, so its edges need the clock; a Pluto one needs the year. */
    private fun dateFormats(spanMs: Long): SimpleDateFormat {
        val days = spanMs / 86_400_000.0
        val pattern = when {
            days < 6 -> "d MMM HH:mm"
            days < 200 -> "d MMM"
            else -> "d MMM yy"
        }
        return SimpleDateFormat(pattern, Locale.getDefault())
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        reveal = 1f
        super.onDetachedFromWindow()
    }

    private companion object {
        const val TOP_ROWS = 2
        const val BOTTOM_ROWS = 3
    }
}
