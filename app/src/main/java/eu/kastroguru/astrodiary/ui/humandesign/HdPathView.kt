package eu.kastroguru.astrodiary.ui.humandesign

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.Typeface
import android.text.TextPaint
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import eu.kastroguru.astrodiary.R
import kotlin.math.hypot

/**
 * The path as one winding line with eleven stops: four, four and three to a row, so the order reads
 * by itself. Colours as in the bodygraph: Design plum, Personality bronze.
 */
class HdPathView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    data class Stop(val gate: String, val name: String, val isDesign: Boolean)
    data class Content(val stops: List<Stop>, val parts: List<String>)

    var content: Content? = null
        set(value) {
            if (field == value) return
            field = value
            contentDescription = context.getString(R.string.hd_path_view) +
                value?.stops.orEmpty().mapIndexed { i, s -> " ${i + 1}. ${s.name}, ${s.gate}." }.joinToString("")
            invalidate()
        }
    var onStopTap: ((Int) -> Unit)? = null

    private val design = ContextCompat.getColor(context, R.color.hd_design)
    private val personality = ContextCompat.getColor(context, R.color.hd_personality)
    private val halo = ContextCompat.getColor(context, R.color.background_dark)
    private val d = resources.displayMetrics.density
    private val road = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        color = ContextCompat.getColor(context, R.color.divider)
    }
    private val disc = Paint(Paint.ANTI_ALIAS_FLAG)
    private val text = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(w, (w * 0.98f).toInt())
    }

    private fun rowY(row: Int) = width * (0.17f + row * 0.32f)

    private fun centre(i: Int): PointF {
        val w = width.toFloat()
        val left = 0.135f; val right = 0.865f
        return when {
            i < 4 -> PointF(w * (left + (right - left) * i / 3f), rowY(0))
            i < 8 -> PointF(w * (right - (right - left) * (i - 4) / 3f), rowY(1))
            else -> PointF(w * (left + (right - left) * (i - 8) / 2f), rowY(2))
        }
    }

    override fun onDraw(canvas: Canvas) {
        val c = content ?: return
        if (c.stops.size != 11) return
        val w = width.toFloat()
        val r = w * 0.066f

        // The road, bending round at the end of every row
        road.strokeWidth = w * 0.022f
        val bend = w * 0.2f
        canvas.drawPath(Path().apply {
            moveTo(centre(0).x, centre(0).y)
            lineTo(centre(3).x, centre(3).y)
            cubicTo(centre(3).x + bend * 0.75f, centre(3).y + bend * 0.4f, centre(4).x + bend * 0.75f, centre(4).y - bend * 0.4f, centre(4).x, centre(4).y)
            lineTo(centre(7).x, centre(7).y)
            cubicTo(centre(7).x - bend * 0.75f, centre(7).y + bend * 0.4f, centre(8).x - bend * 0.75f, centre(8).y - bend * 0.4f, centre(8).x, centre(8).y)
            lineTo(centre(10).x, centre(10).y)
        }, road)

        text.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        c.parts.forEachIndexed { row, title ->
            text.color = ContextCompat.getColor(context, R.color.text_primary)
            text.textSize = w * 0.036f
            canvas.drawText(title, w / 2, rowY(row) - r - w * 0.03f, text)
        }

        c.stops.forEachIndexed { i, stop ->
            val p = centre(i)
            disc.color = if (stop.isDesign) design else personality
            disc.setShadowLayer(3 * d, 0f, d, 0x33000000)
            canvas.drawCircle(p.x, p.y, r, disc)
            text.color = 0xFFFFFFFF.toInt()
            text.textSize = w * 0.036f
            canvas.drawText(stop.gate, p.x, p.y + w * 0.013f, text)
            name(canvas, "${i + 1}. ${stop.name}", p.x, p.y + r + w * 0.036f, if (i < 8) w * 0.225f else w * 0.25f)
        }
    }

    /** Up to three short lines under a stop; a word that would not fit makes its line smaller. */
    private fun name(canvas: Canvas, label: String, x: Float, top: Float, max: Float) {
        text.color = ContextCompat.getColor(context, R.color.text_secondary)
        text.textSize = width * 0.029f
        val lines = mutableListOf("")
        for (word in label.split(" ")) {
            val longer = (lines.last() + " " + word).trim()
            if (text.measureText(longer) <= max || lines.last().isEmpty()) lines[lines.size - 1] = longer else lines += word
        }
        val size = text.textSize
        lines.forEachIndexed { k, line ->
            text.textSize = size * minOf(1f, max / text.measureText(line))
            // A soft edge in the screen colour keeps the road from running through the letters
            val y = top + k * size * 1.2f
            val ink = text.color
            text.style = Paint.Style.STROKE; text.strokeWidth = 4 * d; text.color = halo
            canvas.drawText(line, x, y, text)
            text.style = Paint.Style.FILL; text.color = ink
            canvas.drawText(line, x, y, text)
        }
    }

    private val taps = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent) = true
        override fun onSingleTapUp(e: MotionEvent): Boolean {
            val stops = content?.stops?.size ?: return false
            val hit = (0 until stops).minByOrNull { hypot(centre(it).x - e.x, centre(it).y - e.y) } ?: return false
            if (hypot(centre(hit).x - e.x, centre(hit).y - e.y) > width * 0.13f) return false
            performClick()
            onStopTap?.invoke(hit)
            return true
        }
    })

    @Suppress("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent) = taps.onTouchEvent(event) || super.onTouchEvent(event)
}
