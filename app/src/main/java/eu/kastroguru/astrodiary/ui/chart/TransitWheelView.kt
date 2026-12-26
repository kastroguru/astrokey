package eu.kastroguru.astrodiary.ui.chart

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.data.AspectPrefs
import eu.kastroguru.astrodiary.domain.calculator.TransitTimeline
import eu.kastroguru.astrodiary.domain.model.AstroData
import eu.kastroguru.astrodiary.domain.model.ChartUtil
import eu.kastroguru.astrodiary.domain.model.Houses
import eu.kastroguru.astrodiary.domain.model.Planet
import eu.kastroguru.astrodiary.domain.model.ZodiacSign
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/**
 * TRANSIT biwheel — the default view of the transit screen; [AspectsChartView] is the same data as a
 * strip.
 *
 * From the rim inwards: the zodiac, the transiting planets (blue), the natal planets (gold), the house
 * numbers and the aspect circle. The wheel is the natal one: its Ascendant is on the left and the
 * cusps are natal, so a transit is read straight off the natal house it stands in.
 *
 * As on the strip, only labels move when they crowd: ticks, dots and aspect lines stay on the exact
 * degree, and a thin connector joins a label to its tick.
 */
class TransitWheelView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyle: Int = 0,
) : View(context, attrs, defStyle) {

    /** One line across the middle, by planet key. */
    data class Link(val transitKey: String, val natalKey: String, val angle: Int, val orb: Double)

    /** The natal houses in the current house system. */
    var natalHouses: Houses? = null
        set(v) { field = v; invalidate() }
    var natalPlanets: Map<String, Double> = emptyMap()
        set(v) { field = v; invalidate() }
    var transitData: AstroData? = null
        set(v) { field = v; invalidate() }
    /** Taken from the list under the chart, so that the two can never disagree. */
    var links: List<Link> = emptyList()
        set(v) { field = v; invalidate() }

    /** The tapped planet: its aspects stay, the others step back. Null shows everything. */
    private var selected: Pair<Boolean, String>? = null   // transiting or natal, and its key

    /** Called when a planet of either ring is tapped. */
    var onPlanetClick: ((Planet) -> Unit)? = null

    private val aspectPrefs = AspectPrefs(context)

    private companion object {
        // Radii, as fractions of the wheel's radius
        const val R_SIGN_OUT = 0.98f
        const val R_SIGN_IN  = 0.88f
        const val R_T_GLYPH  = 0.785f
        const val R_T_DEG    = 0.712f
        const val R_DIVIDER  = 0.675f   // between the transit and the natal ring
        const val R_N_GLYPH  = 0.590f
        const val R_N_DEG    = 0.522f
        const val R_HOUSE    = 0.490f   // house numbers sit between this circle and the aspect circle
        const val R_ASPECT   = 0.430f
        const val R_ANGLE    = 0.392f   // names of the angles that are no cusp
        const val TICK       = 0.022f
        // Smallest angle between two labels; the natal ring is shorter, so it needs more
        const val T_SEP = 7.5
        const val N_SEP = 9.5

        val BACKGROUND    = Color.WHITE
        val TRANSIT_COLOR = Color.parseColor("#1A237E")
        val NATAL_COLOR   = Color.parseColor("#8A6A00")
    }

    private fun mk(b: Paint.() -> Unit) = Paint(Paint.ANTI_ALIAS_FLAG).apply(b)
    private val fillPnt  = mk { style = Paint.Style.FILL }
    private val circPnt  = mk { style = Paint.Style.STROKE; strokeWidth = 1.5f; color = WheelArt.LINE }
    private val cuspPnt  = mk { style = Paint.Style.STROKE }
    private val linePnt  = mk { style = Paint.Style.STROKE; strokeWidth = 2.4f; alpha = 220 }
    private val tickPnt  = mk { style = Paint.Style.STROKE; strokeWidth = 3.5f }
    private val leadPnt  = mk { style = Paint.Style.STROKE; strokeWidth = 1.4f; color = WheelArt.INK_SOFT }
    private val textPnt  = mk { textAlign = Paint.Align.CENTER }
    private val haloPnt  = mk {
        style = Paint.Style.STROKE; strokeJoin = Paint.Join.ROUND
        textAlign = Paint.Align.CENTER; color = BACKGROUND
    }

    private class Hit(val x: Float, val y: Float, val planet: Planet, val transiting: Boolean)
    private val hits = mutableListOf<Hit>()

    private class Body(val planet: Planet, val lon: Double, val retrograde: Boolean)

    override fun onMeasure(w: Int, h: Int) {
        val width = MeasureSpec.getSize(w)
        setMeasuredDimension(width, wheelHeight(width, resources))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        hits.clear()
        val transit = transitData ?: return
        val houses = natalHouses ?: return
        val cx = width / 2f; val cy = height / 2f
        val r = min(cx, cy) * 0.98f
        if (r <= 0f) return

        val hidden = buildSet {
            if (!aspectPrefs.includeChiron) add("chiron")
            if (!aspectPrefs.includeLilith) add("lilith")
            if (!aspectPrefs.includeRahu) add("rahu")
        }
        val personal = if (aspectPrefs.hidePersonalTransits)
            setOf("sun", "moon", "mercury", "venus", "mars") else emptySet()
        val shown = Planet.values().filter { it.key !in hidden }
        val transits = shown.filter { it.key !in personal }.mapNotNull { p ->
            transit.planets[p.key]?.let {
                Body(p, it.absoluteDegree, ChartUtil.retrogradeStatus(p.key, it.speed) == "R")
            }
        }
        val natals = shown.mapNotNull { p -> natalPlanets[p.key]?.let { Body(p, it, false) } }

        WheelArt.disc(canvas, cx, cy, r * R_SIGN_OUT)
        WheelArt.zodiacRing(canvas, cx, cy, r * R_SIGN_OUT, r * R_SIGN_IN, ::angle)
        drawHouses(canvas, cx, cy, r, houses)
        for (f in listOf(R_DIVIDER, R_HOUSE, R_ASPECT)) canvas.drawCircle(cx, cy, r * f, circPnt)
        WheelArt.degreeScale(canvas, cx, cy, r * R_SIGN_IN, ::angle)
        drawLinks(canvas, cx, cy, r, transits, natals)
        WheelArt.angleNames(canvas, cx, cy, r * R_ANGLE, r * 0.040f, houses.lines, ::angle)
        drawRing(canvas, cx, cy, r, transits, TRANSIT_COLOR, R_SIGN_IN, R_T_GLYPH, R_T_DEG, T_SEP, 0.082f)
        drawRing(canvas, cx, cy, r, natals, NATAL_COLOR, R_DIVIDER, R_N_GLYPH, R_N_DEG, N_SEP, 0.076f)
        drawLegend(canvas, cx, cy, r)
    }

    private fun drawHouses(canvas: Canvas, cx: Float, cy: Float, r: Float, houses: Houses) {
        for (line in houses.lines) {
            cuspPnt.color = ZodiacGlyphs.elementColor(ZodiacSign.fromDegree(line.longitude.mod(360.0)).element)
            cuspPnt.strokeWidth = if (line.angle != null) 4.5f else 3f   // the four angles are thicker
            spoke(canvas, cx, cy, r * R_ASPECT, r * R_SIGN_IN, angle(line.longitude), cuspPnt)
        }
        textPnt.textSize = r * 0.038f
        textPnt.color = WheelArt.INK_SOFT
        for (house in 1..12)
            label(canvas, "$house", cx, cy, r * (R_HOUSE + R_ASPECT) / 2f, angle(houses.numberAt(house)))
    }

    private fun drawLinks(canvas: Canvas, cx: Float, cy: Float, r: Float, transits: List<Body>, natals: List<Body>) {
        val rim = r * R_ASPECT
        // Widest first, so the tightest contact is drawn on top (the list is sorted by orb).
        for (link in links.asReversed()) {
            val t = transits.find { it.planet.key == link.transitKey } ?: continue
            val n = natals.find { it.planet.key == link.natalKey } ?: continue
            val color = WheelArt.aspectColor(link.angle)
            val mine = selected?.let { (transiting, key) -> key == if (transiting) link.transitKey else link.natalKey } ?: true
            // The closer to exact, the heavier the line: the eye finds the strongest contact first
            val tight = (1.0 - link.orb / TransitTimeline.TRANSIT_ORB_DEG).coerceIn(0.0, 1.0).toFloat()
            val ta = angle(t.lon); val na = angle(n.lon)
            val x1 = x(cx, rim, ta); val y1 = y(cy, rim, ta)
            val x2 = x(cx, rim, na); val y2 = y(cy, rim, na)
            linePnt.color = color
            linePnt.alpha = if (mine) (90 + 150 * tight).toInt() else 16
            linePnt.strokeWidth = r * (0.0035f + 0.0065f * tight)
            canvas.drawLine(x1, y1, x2, y2, linePnt)
            fillPnt.color = TRANSIT_COLOR; canvas.drawCircle(x1, y1, r * 0.011f, fillPnt)
            fillPnt.color = NATAL_COLOR;   canvas.drawCircle(x2, y2, r * 0.011f, fillPnt)
            if (!mine) continue
            // Two thirds of the way to the natal end rather than the middle: oppositions all cross at
            // the centre and their symbols would pile up there. A conjunction has hardly any line, so
            // its symbol is pulled inwards, off its own dots.
            var sx = x1 + (x2 - x1) * 0.66f; var sy = y1 + (y2 - y1) * 0.66f
            if (link.angle == 0) { sx += (cx - sx) * 0.11f; sy += (cy - sy) * 0.11f }
            WheelArt.aspectBadge(canvas, sx, sy, r * 0.028f, link.angle)
        }
    }

    /** One ring of planets hanging inwards from the circle at [rTick], where their exact degree is. */
    private fun drawRing(
        canvas: Canvas, cx: Float, cy: Float, r: Float, bodies: List<Body>, color: Int,
        rTick: Float, rGlyph: Float, rDeg: Float, sep: Double, glyphSize: Float,
    ) {
        val exact = bodies.map { angle(it.lon) }
        val drawn = spreadOnCircle(exact, sep)
        bodies.forEachIndexed { i, body ->
            tickPnt.color = color
            spoke(canvas, cx, cy, r * (rTick - TICK), r * rTick, exact[i], tickPnt)
            val from = r * (rTick - TICK); val to = r * (rGlyph + glyphSize * 0.52f)
            canvas.drawLine(
                x(cx, from, exact[i]), y(cy, from, exact[i]), x(cx, to, drawn[i]), y(cy, to, drawn[i]), leadPnt
            )
            textPnt.color = color
            textPnt.textSize = r * glyphSize
            val gx = x(cx, r * rGlyph, drawn[i]); val gy = y(cy, r * rGlyph, drawn[i])
            if (selected == Pair(color == TRANSIT_COLOR, body.planet.key)) {
                fillPnt.color = color; fillPnt.alpha = 34
                canvas.drawCircle(gx, gy, r * glyphSize * 0.62f, fillPnt)
                fillPnt.alpha = 255
            }
            haloText(canvas, body.planet.glyph, gx, gy + textPnt.textSize * 0.36f)
            hits += Hit(gx, gy, body.planet, color == TRANSIT_COLOR)
            textPnt.textSize = r * 0.036f
            val degree = "${body.lon.mod(30.0).toInt()}°" + if (body.retrograde) "R" else ""
            haloText(canvas, degree, x(cx, r * rDeg, drawn[i]), y(cy, r * rDeg, drawn[i]) + textPnt.textSize * 0.36f)
        }
    }

    /** Text outlined in the background colour, so that a cusp passing behind it does not cross it out. */
    private fun haloText(canvas: Canvas, text: String, x: Float, y: Float) {
        haloPnt.textSize = textPnt.textSize
        haloPnt.strokeWidth = textPnt.textSize * 0.28f
        canvas.drawText(text, x, y, haloPnt)
        canvas.drawText(text, x, y, textPnt)
    }

    /** Which colour is which, in the two upper corners the circle leaves empty. */
    private fun drawLegend(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        textPnt.textSize = r * 0.05f
        textPnt.isFakeBoldText = true
        val top = cy - r + textPnt.textSize
        textPnt.textAlign = Paint.Align.LEFT
        textPnt.color = TRANSIT_COLOR
        canvas.drawText(context.getString(R.string.strip_label_transit), cx - r, top, textPnt)
        textPnt.textAlign = Paint.Align.RIGHT
        textPnt.color = NATAL_COLOR
        canvas.drawText(context.getString(R.string.strip_label_natal), cx + r, top, textPnt)
        textPnt.textAlign = Paint.Align.CENTER
        textPnt.isFakeBoldText = false
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action == MotionEvent.ACTION_UP) {
            val hit = hits.minByOrNull { hypot(it.x - e.x, it.y - e.y) }
                ?.takeIf { hypot(it.x - e.x, it.y - e.y) < width * 0.05f }
            val tapped = hit?.let { it.transiting to it.planet.key }
            selected = tapped.takeIf { it != selected }
            invalidate()
            if (hit != null && selected != null) onPlanetClick?.invoke(hit.planet)
        }
        return true
    }

    // ── Geometry: canvas angles, 0° = right, growing clockwise; the Ascendant is at 180° ──────────
    private fun angle(lon: Double): Double = (180.0 - (lon - (natalHouses?.ascendant ?: 0.0))).mod(360.0)
    private fun x(cx: Float, rad: Float, deg: Double) = cx + rad * cos(Math.toRadians(deg)).toFloat()
    private fun y(cy: Float, rad: Float, deg: Double) = cy + rad * sin(Math.toRadians(deg)).toFloat()
    private fun spoke(c: Canvas, cx: Float, cy: Float, r1: Float, r2: Float, deg: Double, p: Paint) =
        c.drawLine(x(cx, r1, deg), y(cy, r1, deg), x(cx, r2, deg), y(cy, r2, deg), p)
    private fun label(c: Canvas, text: String, cx: Float, cy: Float, rad: Float, deg: Double) =
        c.drawText(text, x(cx, rad, deg), y(cy, rad, deg) + textPnt.textSize * 0.36f, textPnt)
}

/**
 * [spreadAround] for a circle: label angles at least [minSep] apart, each moved as little as possible.
 * The circle is cut open in the middle of its widest gap, where no label can need the room.
 */
internal fun spreadOnCircle(angles: List<Double>, minSep: Double): DoubleArray {
    if (angles.size < 2) return angles.toDoubleArray()
    val sorted = angles.sorted()
    val widest = sorted.indices.maxByOrNull { (sorted[(it + 1) % sorted.size] - sorted[it]).mod(360.0) }!!
    val cut = sorted[widest] + (sorted[(widest + 1) % sorted.size] - sorted[widest]).mod(360.0) / 2
    val open = angles.map { (it - cut).mod(360.0) }
    val spread = spreadAround(open, List(angles.size) { minSep / 2 }, 0.0, 360.0)
    return DoubleArray(angles.size) { (spread[it] + cut).mod(360.0) }
}
