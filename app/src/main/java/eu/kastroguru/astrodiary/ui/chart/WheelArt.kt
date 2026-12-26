package eu.kastroguru.astrodiary.ui.chart

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.graphics.ColorUtils
import eu.kastroguru.astrodiary.domain.model.Houses
import eu.kastroguru.astrodiary.domain.model.ZodiacSign
import kotlin.math.cos
import kotlin.math.sin

/**
 * The parts every wheel in the app is made of — the disc, the zodiac ring, the degree scale and the
 * colours of the aspects — so the natal, the transit and the directions wheel look like one family.
 *
 * Angles are canvas degrees, as `drawArc` takes them; the caller passes its own ecliptic → canvas
 * function, because each wheel is turned to its own Ascendant.
 */
internal object WheelArt {

    val LINE = Color.parseColor("#C9C5DC")       // thin rings and separators
    val INK = Color.parseColor("#3A3558")        // axes, house numbers, text on the wheel
    val INK_SOFT = Color.parseColor("#857FA3")   // minutes, ticks

    private val DISC_CENTER = Color.WHITE
    private val DISC_EDGE = Color.parseColor("#F5F2FB")

    /** One colour per aspect, everywhere: warm is tension, cool is ease. */
    fun aspectColor(angle: Int): Int = when (angle) {
        0 -> CONJUNCTION
        60 -> SEXTILE
        90 -> SQUARE
        120 -> TRINE
        150 -> QUINCUNX
        180 -> OPPOSITION
        else -> INK
    }

    private val CONJUNCTION = Color.parseColor("#6A4FB3")
    private val SEXTILE = Color.parseColor("#1F9A83")
    private val SQUARE = Color.parseColor("#D8404A")
    private val TRINE = Color.parseColor("#2F74D0")
    private val QUINCUNX = Color.parseColor("#C08A1E")
    private val OPPOSITION = Color.parseColor("#A8325E")

    fun aspectSymbol(angle: Int): String = when (angle) {
        0 -> "☌"; 60 -> "⚹"; 90 -> "□"; 120 -> "△"; 150 -> "⚻"; 180 -> "☍"; else -> ""
    }

    private fun mk(b: Paint.() -> Unit) = Paint(Paint.ANTI_ALIAS_FLAG).apply(b)

    /** The wheel's body, lifted off the page by a soft violet shadow. */
    fun disc(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        val shadow = radius * 1.035f
        canvas.drawCircle(cx, cy + radius * 0.008f, shadow, mk {
            shader = RadialGradient(cx, cy + radius * 0.008f, shadow,
                intArrayOf(0x59463C78, 0x59463C78, 0x00463C78), floatArrayOf(0f, 0.955f, 1f), Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(cx, cy, radius, mk {
            shader = RadialGradient(cx, cy, radius, DISC_CENTER, DISC_EDGE, Shader.TileMode.CLAMP)
        })
    }

    /** Twelve element-coloured sectors, each lit from within, with our white glyphs on them. */
    fun zodiacRing(canvas: Canvas, cx: Float, cy: Float, outer: Float, inner: Float, angle: (Double) -> Double) {
        val outerOval = RectF(cx - outer, cy - outer, cx + outer, cy + outer)
        val innerOval = RectF(cx - inner, cy - inner, cx + inner, cy + inner)
        val fill = mk { style = Paint.Style.FILL }
        val gap = mk { style = Paint.Style.STROKE; color = Color.WHITE; strokeWidth = outer * 0.006f }
        val sector = Path()
        val glyph = (outer - inner) * 0.56f

        for (i in 0 until 12) {
            val sign = ZodiacSign.fromId(i + 1)
            val start = angle(i * 30.0).toFloat()
            val base = ZodiacGlyphs.elementColor(sign.element)
            fill.shader = RadialGradient(cx, cy, outer,
                intArrayOf(ColorUtils.blendARGB(base, Color.WHITE, 0.22f), ColorUtils.blendARGB(base, Color.WHITE, 0.22f), base),
                floatArrayOf(0f, inner / outer, 1f), Shader.TileMode.CLAMP)
            sector.reset()
            sector.arcTo(outerOval, start, -30f)
            sector.arcTo(innerOval, start - 30f, 30f)
            sector.close()
            canvas.drawPath(sector, fill)
            spoke(canvas, cx, cy, outer, inner, angle(i * 30.0), gap)

            val a = Math.toRadians(angle(i * 30.0 + 15.0))
            val mid = (outer + inner) / 2f
            canvas.save()
            canvas.translate(cx + mid * cos(a).toFloat(), cy + mid * sin(a).toFloat())
            ZodiacGlyphs.draw(canvas, sign, glyph)
            canvas.restore()
        }
        canvas.drawCircle(cx, cy, inner, gap)
    }

    /** A protractor under the signs: every degree, longer at 5° and 10°, so a position can be read. */
    fun degreeScale(canvas: Canvas, cx: Float, cy: Float, radius: Float, angle: (Double) -> Double) {
        val tick = mk { style = Paint.Style.STROKE; color = INK_SOFT }
        for (d in 0 until 360) {
            val length = when { d % 10 == 0 -> 0.030f; d % 5 == 0 -> 0.022f; else -> 0.012f }
            tick.strokeWidth = radius * if (d % 5 == 0) 0.0030f else 0.0018f
            tick.alpha = if (d % 5 == 0) 220 else 130
            spoke(canvas, cx, cy, radius, radius * (1f - length), angle(d.toDouble()), tick)
        }
    }

    fun ring(canvas: Canvas, cx: Float, cy: Float, radius: Float, width: Float = radius * 0.0035f, color: Int = LINE) {
        canvas.drawCircle(cx, cy, radius, mk { style = Paint.Style.STROKE; strokeWidth = width; this.color = color })
    }

    fun spoke(canvas: Canvas, cx: Float, cy: Float, r1: Float, r2: Float, deg: Double, paint: Paint) {
        val a = Math.toRadians(deg)
        val c = cos(a).toFloat()
        val s = sin(a).toFloat()
        canvas.drawLine(cx + r1 * c, cy + r1 * s, cx + r2 * c, cy + r2 * s, paint)
    }

    /**
     * "Asc", "MC" … on the angles that are no house cusp: all four in Whole Sign, the Midheaven and its
     * opposite in Equal. There the line alone would read as one more cusp.
     */
    fun angleNames(canvas: Canvas, cx: Float, cy: Float, radius: Float, size: Float, lines: List<Houses.Line>, angle: (Double) -> Double) {
        val text = mk { textAlign = Paint.Align.CENTER; textSize = size; color = INK; isFakeBoldText = true }
        val edge = mk {
            textAlign = Paint.Align.CENTER; textSize = size; color = Color.WHITE; isFakeBoldText = true
            style = Paint.Style.STROKE; strokeWidth = size * 0.35f; strokeJoin = Paint.Join.ROUND
        }
        for (line in lines) {
            if (line.isCusp) continue
            val name = ANGLE_NAMES[line.angle] ?: continue
            val a = Math.toRadians(angle(line.longitude))
            val x = cx + radius * cos(a).toFloat()
            val y = cy + radius * sin(a).toFloat() + size * 0.36f
            canvas.drawText(name, x, y, edge)
            canvas.drawText(name, x, y, text)
        }
    }

    private val ANGLE_NAMES = mapOf("asc" to "Asc", "dsc" to "Dsc", "mc" to "MC", "ic" to "IC")

    /** An aspect as a drawn sign on a white coin; the fonts of older phones lack half of these. */
    fun aspectBadge(canvas: Canvas, x: Float, y: Float, s: Float, angle: Int) {
        val color = aspectColor(angle)
        canvas.drawCircle(x, y, s, mk { this.color = Color.WHITE })
        val p = mk { style = Paint.Style.STROKE; strokeWidth = s * 0.17f; this.color = color; strokeJoin = Paint.Join.ROUND; strokeCap = Paint.Cap.ROUND }
        canvas.drawCircle(x, y, s, mk { style = Paint.Style.STROKE; strokeWidth = s * 0.09f; this.color = color; alpha = 130 })
        val k = s * 0.5f
        when (angle) {
            0 -> {
                canvas.drawCircle(x - k * 0.2f, y + k * 0.2f, k * 0.5f, p)
                canvas.drawLine(x + k * 0.16f, y - k * 0.16f, x + k * 0.8f, y - k * 0.8f, p)
            }
            60 -> for (i in 0 until 3) {
                val a = Math.toRadians(90.0 + i * 60.0)
                canvas.drawLine(x - k * cos(a).toFloat(), y - k * sin(a).toFloat(), x + k * cos(a).toFloat(), y + k * sin(a).toFloat(), p)
            }
            90 -> canvas.drawRect(x - k * 0.8f, y - k * 0.8f, x + k * 0.8f, y + k * 0.8f, p)
            120 -> canvas.drawPath(Path().apply {
                moveTo(x, y - k); lineTo(x + k * 0.95f, y + k * 0.66f); lineTo(x - k * 0.95f, y + k * 0.66f); close()
            }, p)
            150 -> canvas.drawPath(Path().apply {
                moveTo(x - k, y + k * 0.7f); lineTo(x + k, y + k * 0.7f); moveTo(x, y + k * 0.7f); lineTo(x, y); lineTo(x - k * 0.7f, y - k * 0.7f)
                moveTo(x, y); lineTo(x + k * 0.7f, y - k * 0.7f)
            }, p)
            180 -> {
                canvas.drawLine(x - k * 0.4f, y + k * 0.4f, x + k * 0.4f, y - k * 0.4f, p)
                canvas.drawCircle(x - k * 0.7f, y + k * 0.7f, k * 0.38f, p); canvas.drawCircle(x + k * 0.7f, y - k * 0.7f, k * 0.38f, p)
            }
        }
    }
}
