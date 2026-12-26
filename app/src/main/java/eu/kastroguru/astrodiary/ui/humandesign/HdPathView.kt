package eu.kastroguru.astrodiary.ui.humandesign

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.domain.humandesign.HdStep
import eu.kastroguru.astrodiary.domain.humandesign.HdWay
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min

/**
 * The path as a map: the two Suns at the top and on the left, the two Earths on the right and at the
 * bottom, the other planets between them, and a named arrow for every way from one to another.
 * Colours as in the bodygraph: Design plum, Personality bronze.
 *
 * Everything is measured in [unit], the width of the drawing. The places were found by a search for
 * the layout that leaves the names on the short ways the most room; moving one circle by a hundredth
 * can cost a label its size, so look at all languages after a change.
 */
class HdPathView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    data class Stop(val gate: String, val name: String)
    data class Content(val stops: Map<HdStep, Stop>, val ways: Map<HdWay, String>)

    var content: Content? = null
        set(value) {
            if (field == value) return
            field = value
            contentDescription = context.getString(R.string.hd_path_view) +
                value?.stops.orEmpty().entries.joinToString("") { (k, s) -> " ${k.ordinal + 1}. ${s.name}, ${s.gate}." }
            invalidate()
        }
    var onStopTap: ((HdStep) -> Unit)? = null
    var onWayTap: ((HdWay) -> Unit)? = null

    private val design = ContextCompat.getColor(context, R.color.hd_design)
    private val personality = ContextCompat.getColor(context, R.color.hd_personality)
    private val ground = ContextCompat.getColor(context, R.color.background_dark)
    private val ink = ContextCompat.getColor(context, R.color.text_primary)
    private val wayColor = ContextCompat.getColor(context, R.color.text_secondary)
    private val ringColor = ContextCompat.getColor(context, R.color.divider)
    private val leapColor = ContextCompat.getColor(context, R.color.hd_leap)
    private val leapInk = ContextCompat.getColor(context, R.color.hd_leap_text)
    private val d = resources.displayMetrics.density
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val text = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    /** Where the names of the ways were drawn, for the taps. */
    private val names = mutableListOf<Pair<HdWay, PointF>>()

    /** The whole width on a phone; on a tablet it stops growing before the map outgrows the screen. */
    private fun unitFor(w: Int) = min(w.toFloat(), MAX_WIDTH_DP * d)
    private val unit get() = unitFor(width)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(w, (unitFor(w) * HEIGHT).toInt())
    }

    private fun place(x: Float, y: Float) = PointF(width / 2f + unit * x, unit * (HEIGHT / 2 + y))
    private fun centre(step: HdStep) = PLACE.getValue(step).let { (x, y) -> place(x, y) }

    override fun onDraw(canvas: Canvas) {
        val c = content ?: return
        if (c.stops.size != HdStep.values().size) return
        // The patches behind the names have the colour of the screen; on white paper they need this panel
        fill.color = ground
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 14 * d, 14 * d, fill)
        line.color = ringColor
        line.strokeWidth = unit * 0.004f
        val top = centre(HdStep.WORK); val right = centre(HdStep.LESSON)
        val bottom = centre(HdStep.GROUND); val left = centre(HdStep.VITALITY)
        canvas.drawOval(RectF(left.x, top.y, right.x, bottom.y), line)
        names.clear()
        for ((way, name) in c.ways) drawWay(canvas, way, name)
        for ((step, stop) in c.stops) drawStop(canvas, step, stop)
    }

    private fun drawWay(canvas: Canvas, way: HdWay, name: String) {
        val a = centre(way.from); val b = centre(way.to)
        val whole = Path().apply {
            moveTo(a.x, a.y)
            // The two long outer ways bow outwards, past the circle that lies on the straight line
            val bow = BOW[way]?.let { (x, y) -> place(x, y) }
            if (bow == null) lineTo(b.x, b.y) else quadTo(bow.x, bow.y, b.x, b.y)
        }
        val m = PathMeasure(whole, false)
        val from = unit * (RADIUS + 0.012f)
        val to = m.length - from
        line.color = wayColor
        line.strokeWidth = unit * 0.0035f
        canvas.drawPath(Path().also { m.getSegment(from, to, it, true) }, line)
        arrow(canvas, m, to, 1)
        if (way.isLeap) arrow(canvas, m, from, -1)
        when {
            // The way through the middle passes behind SQ, so it is named on both sides of it
            way == HdWay.BREAKTHROUGH -> for (part in listOf(0.26f, 0.74f)) label(canvas, m, m.length * part, way, name, unit * 0.2f)
            way.isLeap -> label(canvas, m, m.length / 2, way, name, to - from - unit * 0.052f)
            else -> label(canvas, m, m.length / 2 - unit * 0.008f, way, name, to - from - unit * 0.03f)
        }
    }

    private fun arrow(canvas: Canvas, m: PathMeasure, at: Float, direction: Int) {
        val p = FloatArray(2); val t = FloatArray(2)
        m.getPosTan(at, p, t)
        val s = unit * 0.016f
        val dx = t[0] * direction; val dy = t[1] * direction
        fill.color = wayColor
        canvas.drawPath(Path().apply {
            moveTo(p[0] + dx * s * 0.4f, p[1] + dy * s * 0.4f)
            lineTo(p[0] - dx * s - dy * s * 0.6f, p[1] - dy * s + dx * s * 0.6f)
            lineTo(p[0] - dx * s + dy * s * 0.6f, p[1] - dy * s - dx * s * 0.6f)
            close()
        }, fill)
    }

    /** The name lies along its way, never upside down, on a patch that interrupts the line. */
    private fun label(canvas: Canvas, m: PathMeasure, at: Float, way: HdWay, name: String, along: Float) {
        val p = FloatArray(2); val t = FloatArray(2)
        m.getPosTan(at, p, t)
        var angle = Math.toDegrees(atan2(t[1], t[0]).toDouble()).toFloat()
        if (angle > 90f) angle -= 180f else if (angle < -90f) angle += 180f
        // Across an upright way there is more room than along it, and nobody has to turn their head
        val upright = abs(abs(angle) - 90f) < 5f
        if (upright) angle = 0f
        val room = if (upright) unit * 0.115f else along
        // Two rows, broken at the space, or at the soft hyphen that a one-word translation carries
        val rows = if (way.isLeap) name.replace("\u00AD", "- ").split(" ") else listOf(name)
        text.textSize = unit * 0.0255f
        text.textSize *= min(1f, room / rows.maxOf { text.measureText(it) })
        val half = rows.maxOf { text.measureText(it) } / 2 + unit * 0.009f
        val step = text.textSize * 1.1f
        val tall = step * rows.size / 2 + unit * 0.004f
        canvas.save()
        canvas.translate(p[0], p[1])
        canvas.rotate(angle)
        fill.color = if (way.isLeap) leapColor else ground
        canvas.drawRoundRect(RectF(-half, -tall, half, tall), 3 * d, 3 * d, fill)
        text.color = if (way.isLeap) leapInk else ink
        rows.forEachIndexed { i, row ->
            canvas.drawText(row, 0f, (i - (rows.size - 1) / 2f) * step - (text.ascent() + text.descent()) / 2, text)
        }
        canvas.restore()
        names += way to PointF(p[0], p[1])
    }

    private fun drawStop(canvas: Canvas, step: HdStep, stop: Stop) {
        val p = centre(step); val r = unit * RADIUS
        fill.color = if (step.isDesign) design else personality
        fill.setShadowLayer(3 * d, 0f, d, 0x33000000)
        canvas.drawCircle(p.x, p.y, r, fill)
        fill.clearShadowLayer()
        text.color = 0xFFFFFFFF.toInt()
        // FE0E asks for the plain sign: some phones would draw a coloured emoji instead
        text.textSize = unit * 0.05f
        canvas.drawText(step.body.glyph + "\uFE0E", p.x, p.y - r * 0.28f, text)
        text.textSize = unit * 0.027f
        text.textSize *= min(1f, r * 1.88f / text.measureText(stop.name))
        canvas.drawText(stop.name, p.x, p.y + r * 0.14f, text)
        text.textSize = unit * 0.036f
        canvas.drawText(stop.gate, p.x, p.y + r * 0.62f, text)

        // Its number in the order of the path, on the rim, where no way begins or ends
        val low = step == HdStep.HURT || step == HdStep.PEOPLE
        val nx = p.x + r * 0.74f * (if (low) -1 else 1); val ny = p.y - r * 0.74f * (if (low) -1 else 1)
        fill.color = ground
        canvas.drawCircle(nx, ny, unit * 0.021f, fill)
        text.color = ink
        text.textSize = unit * 0.026f
        canvas.drawText("${step.ordinal + 1}", nx, ny - (text.ascent() + text.descent()) / 2, text)
    }

    private val taps = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent) = true
        override fun onSingleTapUp(e: MotionEvent): Boolean {
            if (content?.stops?.size != HdStep.values().size) return false
            fun far(p: PointF) = hypot(p.x - e.x, p.y - e.y)
            val stop = HdStep.values().minByOrNull { far(centre(it)) } ?: return false
            val way = names.minByOrNull { far(it.second) }
            // A circle first, then the name of a way, then a near miss of a circle
            when {
                far(centre(stop)) <= unit * RADIUS -> onStopTap?.invoke(stop)
                way != null && far(way.second) <= unit * 0.075f -> onWayTap?.invoke(way.first)
                far(centre(stop)) <= unit * RADIUS * 1.25f -> onStopTap?.invoke(stop)
                else -> return false
            }
            performClick()
            return true
        }
    })

    @Suppress("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent) = taps.onTouchEvent(event) || super.onTouchEvent(event)

    internal companion object {
        private const val MAX_WIDTH_DP = 460
        const val RADIUS = 0.084f
        private const val HEIGHT = 1.644f

        /** Offsets from the middle of the map, in units. */
        val PLACE = mapOf(
            HdStep.WORK to (0f to -0.72f),
            HdStep.LESSON to (0.405f to 0f),
            HdStep.VITALITY to (-0.405f to 0f),
            HdStep.GROUND to (0f to 0.72f),
            HdStep.ATTRACTION to (0f to 0.40f),
            HdStep.THOUGHTS to (-0.275f to 0.20f),
            HdStep.FEELINGS to (0.275f to 0.20f),
            HdStep.HEART to (0f to 0f),
            HdStep.HURT to (-0.275f to -0.20f),
            HdStep.PEOPLE to (0.275f to -0.20f),
            HdStep.PLENTY to (0f to -0.40f),
        )
        val BOW = mapOf(HdWay.CHALLENGE to (0.36f to -0.56f), HdWay.STABILITY to (-0.36f to 0.56f))
    }
}
