package eu.kastroguru.astrodiary.ui.chart

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.domain.model.AstroData
import eu.kastroguru.astrodiary.domain.model.ChartUtil
import eu.kastroguru.astrodiary.domain.model.Planet
import eu.kastroguru.astrodiary.domain.model.ZodiacSign
import kotlin.math.*

class AstroChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var astroData: AstroData? = null
        set(value) {
            val first = field == null && value != null
            field = value
            if (first) reveal()
            invalidate()
        }

    // ── Ring radii ────────────────────────────────────────────────────────────
    private val R_SIGN_OUT = 0.985f  // outer zodiac ring edge
    private val R_SIGN_IN  = 0.875f  // inner zodiac ring edge
    private val R_PLANET   = 0.775f  // planet glyphs
    private val R_DEG      = 0.676f  // whole degrees
    private val R_MIN      = 0.618f  // minutes, smaller and paler
    private val R_HOUSE    = 0.565f  // outer edge of the house-number band
    private val R_HNUM     = 0.530f
    private val R_ASPECT   = 0.495f  // aspect lines end here

    // ── Aspect definitions ────────────────────────────────────────────────────
    private data class AspectDef(val angle: Int, val orb: Float, val width: Float)
    private val ASPECTS = listOf(
        AspectDef(0, 8f, 1.4f), AspectDef(60, 6f, 1.2f), AspectDef(90, 8f, 1.5f),
        AspectDef(120, 8f, 1.5f), AspectDef(150, 5f, 1.0f), AspectDef(180, 8f, 1.5f),
    )

    private fun mk(b: Paint.() -> Unit) = Paint(Paint.ANTI_ALIAS_FLAG).apply(b)
    private val axisPnt     = mk { style = Paint.Style.STROKE; strokeWidth = 4.5f; strokeCap = Paint.Cap.ROUND }
    private val housePnt    = mk { style = Paint.Style.STROKE; strokeWidth = 3f }
    private val houseNumPnt = mk { color = WheelArt.INK_SOFT; textAlign = Paint.Align.CENTER }
    private val textPnt     = mk { textAlign = Paint.Align.CENTER }
    private val boldFont    = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)

    // ── Arrival ───────────────────────────────────────────────────────────────
    /** 0 → 1 the first time a chart is shown: the planets travel out to their places, then the aspects are drawn. */
    private var arrived = 1f
    private var arrival: android.animation.ValueAnimator? = null

    private fun reveal() {
        arrival?.cancel()
        arrived = 0f
        arrival = android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1300
            interpolator = android.view.animation.DecelerateInterpolator(1.6f)
            addUpdateListener { arrived = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    /** Straight to the finished picture, for a wheel that is printed rather than watched. */
    fun finishArrival() { arrival?.cancel(); arrived = 1f }

    // ── Selection ─────────────────────────────────────────────────────────────
    /** Tap a planet to single out its aspects and read its position; tap elsewhere to let go. */
    private var selected: String? = null
    private class Hit(val key: String, val x: Float, val y: Float)
    private val hits = ArrayList<Hit>()

    private fun select(x: Float, y: Float) {
        val cx = width / 2f; val cy = height / 2f
        val px = (x - tx - cx) / scale + cx
        val py = (y - ty - cy) / scale + cy
        val reach = min(cx, cy) * 0.1f
        val hit = hits.minByOrNull { hypot(it.x - px, it.y - py) }?.takeIf { hypot(it.x - px, it.y - py) < reach }
        selected = hit?.key?.takeIf { it != selected }
        hit?.let { announceForAccessibility(description(it.key)) }
        invalidate()
    }

    private fun description(key: String): String {
        val planet = Planet.values().first { it.key == key }
        val pos = astroData?.planets?.get(key) ?: return planet.localizedName(context)
        return planet.localizedName(context) + ", " + ZodiacSign.fromId(pos.sign).localizedName(context) + " " +
            position(pos.absoluteDegree) + ", " + context.getString(R.string.wheel_house, pos.house)
    }

    private fun position(absolute: Double): String {
        val inSign = absolute.mod(30.0)
        return "%d°%02d′".format(inSign.toInt(), ((inSign % 1.0) * 60).toInt())
    }

    // ── Zoom / pan ────────────────────────────────────────────────────────────
    // dragEnabled: single-finger pan is locked until the user has pinched once.
    // Resets when the view is detached (tab change / fragment destroy).
    private var scale = 1f; private var tx = 0f; private var ty = 0f
    private var dragEnabled = false
    private var lx = 0f; private var ly = 0f; private var pid = MotionEvent.INVALID_POINTER_ID

    private val scaleD = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScaleBegin(d: ScaleGestureDetector): Boolean { dragEnabled = true; return true }
        override fun onScale(d: ScaleGestureDetector): Boolean { scale = (scale * d.scaleFactor).coerceIn(0.5f, 5f); invalidate(); return true }
    })
    private val gestD = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDoubleTap(e: MotionEvent): Boolean {
            scale = 1f; tx = 0f; ty = 0f; dragEnabled = false; invalidate(); return true
        }
        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            // A wheel that is itself a button (the preview on the person's screen) keeps being one.
            if (hasOnClickListeners()) performClick() else select(e.x, e.y)
            return true
        }
    })

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        arrival?.cancel(); arrived = 1f
        scale = 1f; tx = 0f; ty = 0f; dragEnabled = false
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        scaleD.onTouchEvent(e); gestD.onTouchEvent(e)
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> { lx = e.x; ly = e.y; pid = e.getPointerId(0) }
            MotionEvent.ACTION_POINTER_DOWN -> parent?.requestDisallowInterceptTouchEvent(true)
            MotionEvent.ACTION_MOVE -> {
                if (e.pointerCount > 1) parent?.requestDisallowInterceptTouchEvent(true)
                else if (dragEnabled) parent?.requestDisallowInterceptTouchEvent(true)
                if (!scaleD.isInProgress && dragEnabled) {
                    val i = e.findPointerIndex(pid)
                    if (i >= 0) { tx += e.getX(i) - lx; ty += e.getY(i) - ly; lx = e.getX(i); ly = e.getY(i); invalidate() }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> pid = MotionEvent.INVALID_POINTER_ID
            MotionEvent.ACTION_POINTER_UP -> {
                val i = e.actionIndex; if (e.getPointerId(i) == pid) {
                    val ni = if (i == 0) 1 else 0; lx = e.getX(ni); ly = e.getY(ni); pid = e.getPointerId(ni)
                }
            }
        }
        return true
    }

    override fun onMeasure(w: Int, h: Int) {
        val width = MeasureSpec.getSize(w)
        setMeasuredDimension(width, wheelHeight(width, resources))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f; val cy = height / 2f; val r = min(cx, cy) * 0.955f
        val asc = astroData?.cusps?.getOrNull(0) ?: 0.0
        val angle = { ecliptic: Double -> chartAngle(ecliptic, asc) }
        canvas.save()
        canvas.translate(tx, ty)
        canvas.scale(scale, scale, cx, cy)

        WheelArt.disc(canvas, cx, cy, r * R_SIGN_OUT)
        WheelArt.zodiacRing(canvas, cx, cy, r * R_SIGN_OUT, r * R_SIGN_IN, angle)
        WheelArt.degreeScale(canvas, cx, cy, r * R_SIGN_IN, angle)
        drawHouseDivisions(canvas, cx, cy, r, asc)
        WheelArt.ring(canvas, cx, cy, r * R_HOUSE)
        WheelArt.ring(canvas, cx, cy, r * R_ASPECT)
        drawAspects(canvas, cx, cy, r, asc)
        drawPlanets(canvas, cx, cy, r, asc)
        selected?.let { drawSelection(canvas, cx, cy, r, it) }

        canvas.restore()
    }

    private fun drawHouseDivisions(canvas: Canvas, cx: Float, cy: Float, r: Float, asc: Double) {
        val cusps = astroData?.cusps ?: return
        // The band that carries the numbers, faintly tinted so they read as a scale of their own
        canvas.drawCircle(cx, cy, r * (R_HOUSE + R_ASPECT) / 2f, mk {
            style = Paint.Style.STROKE; strokeWidth = r * (R_HOUSE - R_ASPECT); color = Color.parseColor("#F0EDF8")
        })
        houseNumPnt.textSize = r * 0.042f
        houseNumPnt.typeface = boldFont
        for (i in 0 until 12) {
            val angle = chartAngle(cusps[i], asc)
            // A cusp takes the colour of its sign's element; the four angles stay thicker
            val angular = i % 3 == 0
            val pnt = if (angular) axisPnt else housePnt
            pnt.color = elementColor(ZodiacSign.fromDegree(cusps[i].mod(360.0)).element)
            pnt.alpha = if (angular) 255 else 150
            WheelArt.spoke(canvas, cx, cy, r * (R_SIGN_IN - 0.004f), r * (if (angular) R_ASPECT else R_HOUSE), angle, pnt)
            val mid = midBetween(cusps[i], cusps[(i + 1) % 12])
            val (hx, hy) = pt(cx, cy, r * R_HNUM, chartAngle(mid, asc))
            canvas.drawText("${i + 1}", hx, hy + houseNumPnt.textSize * 0.36f, houseNumPnt)
        }
    }

    private class Contact(val a: String, val b: String, val degA: Double, val degB: Double, val angle: Int, val width: Float, val looseness: Float)

    private fun contacts(): List<Contact> {
        val data = astroData ?: return emptyList()
        val prefs: SharedPreferences = context.getSharedPreferences("aspect_settings", Context.MODE_PRIVATE)
        val excluded = buildSet<String> {
            if (!prefs.getBoolean("chiron", true)) add("chiron")
            if (!prefs.getBoolean("lilith", true)) add("lilith")
            if (!prefs.getBoolean("rahu",   true)) add("rahu")
        }
        val points = Planet.values().filter { it.key !in excluded }
            .mapNotNull { p -> data.planets[p.key]?.let { p.key to it.absoluteDegree } }.toMutableList()
        val cusps = data.cusps
        for ((key, i) in listOf("asc" to 0, "dsc" to 6, "mc" to 9, "ic" to 3))
            if (prefs.getBoolean(key, false) && cusps.size > i) points += key to cusps[i]

        return buildList {
            for (i in points.indices) for (j in i + 1 until points.size) {
                val (a, degA) = points[i]; val (b, degB) = points[j]
                val apart = angDist(degA, degB)
                val asp = ASPECTS.firstOrNull { abs(apart - it.angle) <= it.orb } ?: continue
                add(Contact(a, b, degA, degB, asp.angle, asp.width, (abs(apart - asp.angle) / asp.orb).toFloat()))
            }
        }.sortedByDescending { it.looseness }                     // the tightest end up on top
    }

    private fun drawAspects(canvas: Canvas, cx: Float, cy: Float, r: Float, asc: Double) {
        val grown = ((arrived - 0.45f) / 0.55f).coerceIn(0f, 1f)
        if (grown <= 0f) return
        val ar = r * R_ASPECT
        val unit = r / 330f
        val line = mk { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        val shown = contacts()
        val chosen = selected
        val badges = ArrayList<Triple<Float, Float, Contact>>()
        for (c in shown) {
            val mine = chosen == null || c.a == chosen || c.b == chosen
            val (ax, ay) = pt(cx, cy, ar, chartAngle(c.degA, asc))
            val (bx, by) = pt(cx, cy, ar, chartAngle(c.degB, asc))
            val tight = 1f - c.looseness
            line.color = WheelArt.aspectColor(c.angle)
            // A loose aspect is a hint, an exact one a statement: weight and depth say which is which
            line.alpha = if (mine) (60 + 185 * tight * tight).toInt() else 14
            line.strokeWidth = c.width * unit * (0.65f + 1.5f * tight * tight)
            line.pathEffect = if (c.angle == 150) android.graphics.DashPathEffect(floatArrayOf(7f * unit, 5f * unit), 0f) else null
            canvas.drawLine(ax, ay, ax + (bx - ax) * grown, ay + (by - ay) * grown, line)
            // Symbols where they say something: on the tight ones, or on everything the chosen planet touches
            if (c.angle != 0 && grown >= 1f && mine && (chosen != null || c.looseness < 0.4f))
                badges += Triple((ax + bx) / 2f, (ay + by) / 2f, c)
        }
        for ((x, y, c) in badges) WheelArt.aspectBadge(canvas, x, y, r * 0.030f, c.angle)
        if (chosen == null) for (c in shown) for (deg in listOf(c.degA, c.degB)) {
            val (x, y) = pt(cx, cy, ar, chartAngle(deg, asc))
            canvas.drawCircle(x, y, r * 0.007f, mk { color = WheelArt.INK_SOFT })
        }
    }

    private fun drawPlanets(canvas: Canvas, cx: Float, cy: Float, r: Float, asc: Double) {
        val data = astroData ?: return
        hits.clear()
        val entries = Planet.values().mapNotNull { p -> data.planets[p.key]?.let { p to it } }
        val trueAngles = entries.map { chartAngle(it.second.absoluteDegree, asc) }
        val displayAngles = resolveCollisions(trueAngles)
        val chosen = selected
        val related = if (chosen == null) emptySet() else
            contacts().filter { it.a == chosen || it.b == chosen }.flatMap { listOf(it.a, it.b) }.toSet() + chosen

        val pointer = mk { style = Paint.Style.STROKE; strokeWidth = r * 0.0035f; strokeCap = Paint.Cap.ROUND }
        val halo = mk { style = Paint.Style.STROKE; color = Color.parseColor("#FAF8FD"); strokeJoin = Paint.Join.ROUND; textAlign = Paint.Align.CENTER }

        fun label(text: String, radius: Float, angle: Double, size: Float, color: Int, alpha: Int, font: android.graphics.Typeface?) {
            val (x, y) = pt(cx, cy, radius, angle)
            // A white edge around every label, so a cusp running behind it never cuts through a number
            halo.textSize = size; halo.typeface = font; halo.strokeWidth = size * 0.32f; halo.alpha = alpha
            textPnt.textSize = size; textPnt.typeface = font; textPnt.color = color; textPnt.alpha = alpha
            canvas.drawText(text, x, y + size * 0.36f, halo)
            canvas.drawText(text, x, y + size * 0.36f, textPnt)
        }

        entries.forEachIndexed { i, (planet, pos) ->
            // One after another, from the centre outwards
            val t = ((arrived * 1.5f) - i * 0.5f / entries.size).coerceIn(0f, 1f)
            if (t <= 0f) return@forEachIndexed
            val color = elementColor(pos.sign)
            val alpha = ((if (chosen == null || planet.key in related) 255 else 60) * t).toInt()
            val display = displayAngles[i]
            val glyphR = r * (R_PLANET * (0.35f + 0.65f * t))

            pointer.color = color; pointer.alpha = alpha
            val (hx, hy) = pt(cx, cy, r * (R_SIGN_IN - 0.036f), trueAngles[i])
            WheelArt.spoke(canvas, cx, cy, r * R_SIGN_IN, r * (R_SIGN_IN - 0.036f), trueAngles[i], pointer)
            if (t >= 1f) {
                val (ex, ey) = pt(cx, cy, r * (R_PLANET + 0.052f), display)
                canvas.drawLine(hx, hy, ex, ey, pointer)
            }

            val (px, py) = pt(cx, cy, glyphR, display)
            if (planet.key == chosen) canvas.drawCircle(px, py, r * 0.058f, mk { this.color = color; this.alpha = 38 })
            label(planet.glyph, glyphR, display, r * 0.088f, color, alpha, null)
            if (t >= 1f) {
                val inSign = pos.absoluteDegree.mod(30.0)
                label("${inSign.toInt()}°", r * R_DEG, display, r * 0.044f, color, alpha, boldFont)
                label("%02d′".format(((inSign % 1.0) * 60).toInt()), r * R_MIN, display, r * 0.032f, WheelArt.INK_SOFT, alpha, null)
                ChartUtil.retrogradeStatus(planet.key, pos.speed)?.let { status ->
                    textPnt.typeface = boldFont; textPnt.textSize = r * 0.034f
                    textPnt.color = if (status == "R") RETROGRADE else STATIONARY; textPnt.alpha = alpha
                    // On the outer side of the glyph: the degrees run inwards from it
                    val outward = if (cos(Math.toRadians(display)) < -0.5) -1f else 1f
                    canvas.drawText(status, px + r * 0.052f * outward, py - r * 0.022f, textPnt)
                }
            }
            hits += Hit(planet.key, px, py)
        }
    }

    /** The chosen planet in words, in the middle of the wheel where its aspects cross. */
    private fun drawSelection(canvas: Canvas, cx: Float, cy: Float, r: Float, key: String) {
        val planet = Planet.values().firstOrNull { it.key == key } ?: return
        val pos = astroData?.planets?.get(key) ?: return
        val sign = ZodiacSign.fromId(pos.sign)
        val name = planet.localizedName(context)
        val where = sign.localizedName(context) + " " + position(pos.absoluteDegree)
        val house = context.getString(R.string.wheel_house, pos.house)

        val title = mk { textAlign = Paint.Align.CENTER; textSize = r * 0.066f; typeface = boldFont; color = elementColor(pos.sign) }
        val body = mk { textAlign = Paint.Align.CENTER; textSize = r * 0.050f; color = WheelArt.INK }
        val badge = r * 0.030f
        val w = maxOf(title.measureText(name), body.measureText(where) + badge * 2.6f, body.measureText(house)) + r * 0.11f
        val h = r * 0.27f
        val box = RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
        canvas.drawRoundRect(box, r * 0.035f, r * 0.035f, mk { color = Color.WHITE; alpha = 240 })
        canvas.drawRoundRect(box, r * 0.035f, r * 0.035f, mk { style = Paint.Style.STROKE; strokeWidth = r * 0.004f; color = WheelArt.LINE })
        canvas.drawText(name, cx, cy - r * 0.045f, title)
        canvas.drawText(where, cx + badge * 1.3f, cy + r * 0.030f, body)
        ZodiacGlyphs.drawBadge(canvas, sign, cx - body.measureText(where) / 2f, cy + r * 0.013f, badge)
        body.color = WheelArt.INK_SOFT
        canvas.drawText(house, cx, cy + r * 0.098f, body)
    }

    /**
     * Spread planet canvas angles so no two are closer than MIN_SEP.
     * Uses a cluster-expansion sweep: each pass finds groups of planets that are
     * too close, spreads them evenly around their centroid, then re-centres.
     * Handles any number of planets in the same sign correctly.
     */
    private fun resolveCollisions(angles: List<Double>, minSep: Double = 9.5): List<Double> {
        val n = angles.size
        if (n <= 1) return angles

        val indexed = angles.mapIndexed { i, a -> i to a }.sortedBy { it.second }
        val disp = indexed.map { it.second }.toMutableList()

        // Multiple passes: find clusters and expand them evenly
        repeat(50) {
            var i = 0
            while (i < n) {
                // Grow a cluster: consecutive planets within minSep of each other
                val cluster = mutableListOf(i)
                while (cluster.last() < n - 1) {
                    val next = cluster.last() + 1
                    if (((disp[next] - disp[cluster.last()] + 360.0) % 360.0) < minSep)
                        cluster.add(next)
                    else break
                }
                if (cluster.size > 1) {
                    // Spread evenly around cluster centroid
                    val centroid = cluster.map { disp[it] }.average()
                    val halfSpan  = minSep * (cluster.size - 1) / 2.0
                    cluster.forEachIndexed { idx, pidx ->
                        disp[pidx] = (centroid - halfSpan + idx * minSep + 360.0) % 360.0
                    }
                }
                i += cluster.size
            }
        }

        val result = DoubleArray(n)
        indexed.forEachIndexed { si, (oi, _) -> result[oi] = disp[si] }
        return result.toList()
    }

    /** Shortest angular distance between two canvas angles (0–180). */
    private fun angDist(a: Double, b: Double): Double {
        val d = ((b - a + 360.0) % 360.0)
        return if (d > 180.0) 360.0 - d else d
    }

    /** Map a sign ID (1–12) to its element colour. */
    private fun elementColor(signId: Int): Int {
        val element = try { ZodiacSign.fromId(signId).element } catch (_: Exception) { return WheelArt.INK }
        return elementColor(element)
    }

    private fun elementColor(element: eu.kastroguru.astrodiary.domain.model.Element): Int =
        ZodiacGlyphs.elementColor(element)

    // ── Coordinate helpers ────────────────────────────────────────────────────

    /**
     * chartAngle: ecliptic → canvas angle.
     * Canvas: 0=East, 90=South(bottom), 180=West(ASC-left), 270=North(top).
     * Use pt() / spoke() which apply +sin (canvas Y-down convention).
     * Signs go counter-clockwise: from ASC downward → bottom → right → top → back to ASC.
     */
    private fun chartAngle(ecliptic: Double, asc: Double): Double {
        var v = (180.0 - (ecliptic - asc)) % 360.0
        if (v < 0) v += 360.0
        return v
    }

    private fun pt(cx: Float, cy: Float, r: Float, deg: Double): Pair<Float, Float> {
        val a = Math.toRadians(deg)
        return cx + r * cos(a).toFloat() to cy + r * sin(a).toFloat()
    }

    private fun midBetween(a: Double, b: Double): Double {
        val d = ((b - a) % 360.0 + 360.0) % 360.0
        return (a + d / 2.0) % 360.0
    }

    private companion object {
        val RETROGRADE = Color.parseColor("#D8404A")
        val STATIONARY = Color.parseColor("#E08A1E")
    }
}

/**
 * Height of a round chart [width] wide: square, but never more than 80 % of the screen height.
 * Squaring by width alone made the wheel taller than the viewport on a tablet in landscape — Android
 * 16 ignores the portrait lock there — so only its top half showed. Phones in portrait are
 * unaffected: their width is always the smaller side. The wheel is drawn centred in the box.
 */
internal fun wheelHeight(width: Int, res: android.content.res.Resources): Int =
    min(width, (res.displayMetrics.heightPixels * 0.8f).toInt())
