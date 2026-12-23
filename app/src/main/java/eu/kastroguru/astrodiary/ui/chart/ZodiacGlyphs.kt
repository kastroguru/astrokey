package eu.kastroguru.astrodiary.ui.chart

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import eu.kastroguru.astrodiary.domain.model.Element
import eu.kastroguru.astrodiary.domain.model.ZodiacSign

/**
 * The traditional astrological zodiac-sign glyphs, drawn as canvas paths (no font/emoji).
 * Shared by every chart so all wheels render the signs identically.
 *
 * Draws [sign] centred at (0,0) with half-size [s]; the caller translates the canvas to the
 * target position first.
 */
object ZodiacGlyphs {

    /** Element colours — the sign ring, the sign badges, planet glyphs and cusps all use these. */
    fun elementColor(element: Element): Int = when (element) {
        Element.FIRE  -> FIRE
        Element.EARTH -> EARTH
        Element.WATER -> WATER
        Element.AIR   -> AIR
    }

    private val FIRE  = Color.parseColor("#D1452E")  // brick red
    private val EARTH = Color.parseColor("#5E3E26")  // walnut brown
    private val WATER = Color.parseColor("#2B5FC4")  // deep blue
    private val AIR   = Color.parseColor("#C4932A")  // gold

    /** Glyph half-size as a share of the badge radius — the widest glyphs still stay on the disc. */
    private const val GLYPH_IN_BADGE = 0.92f
    private val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    /**
     * A sign badge: a disc in the sign's element colour with the white glyph on it. Replaces the
     * emoji ♈…♓, whose colours have nothing to do with the element (Pisces comes out red).
     */
    fun drawBadge(canvas: Canvas, sign: ZodiacSign, cx: Float, cy: Float, radius: Float) {
        discPaint.color = elementColor(sign.element)
        canvas.drawCircle(cx, cy, radius, discPaint)
        canvas.save()
        canvas.translate(cx, cy)
        draw(canvas, sign, radius * GLYPH_IN_BADGE)
        canvas.restore()
    }

    fun draw(canvas: Canvas, sign: ZodiacSign, s: Float, color: Int = Color.WHITE) {
        val sw = maxOf(2f, s * 0.15f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color; style = Paint.Style.STROKE; strokeWidth = sw
            strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        }
        val path = Path()
        val oval = RectF()

        when (sign) {
            // ── Aries ♈ ──
            ZodiacSign.ARIES -> {
                canvas.drawLine(0f, 0f, 0f, s * 0.45f, p)
                oval.set(-s * 0.5f, -s * 0.4f, 0f, s * 0.4f)
                canvas.drawArc(oval, 0f, -180f, false, p)
                oval.set(0f, -s * 0.4f, s * 0.5f, s * 0.4f)
                canvas.drawArc(oval, 180f, 180f, false, p)
            }
            // ── Taurus ♉ ──
            ZodiacSign.TAURUS -> {
                canvas.drawCircle(0f, s * 0.15f, s * 0.4f, p)
                path.moveTo(-s * 0.28f, -s * 0.22f); path.quadTo(-s * 0.55f, -s * 0.15f, -s * 0.45f, -s * 0.5f)
                path.moveTo(s * 0.28f, -s * 0.22f); path.quadTo(s * 0.55f, -s * 0.15f, s * 0.45f, -s * 0.5f)
            }
            // ── Gemini ♊ ──
            ZodiacSign.GEMINI -> {
                canvas.drawLine(-s * 0.22f, -s * 0.45f, -s * 0.22f, s * 0.45f, p)
                canvas.drawLine(s * 0.22f, -s * 0.45f, s * 0.22f, s * 0.45f, p)
                canvas.drawLine(-s * 0.44f, -s * 0.45f, s * 0.44f, -s * 0.45f, p)
                canvas.drawLine(-s * 0.44f, s * 0.45f, s * 0.44f, s * 0.45f, p)
            }
            // ── Cancer ♋ ──
            ZodiacSign.CANCER -> {
                val cr = s * 0.18f; val ar = cr * 2f
                val ucy = -s * 0.26f
                canvas.drawCircle(-cr, ucy, cr, p)
                oval.set(-ar, ucy - ar, ar, ucy + ar)
                canvas.drawArc(oval, 180f, 180f, false, p)
                val lcy = s * 0.26f
                canvas.drawCircle(cr, lcy, cr, p)
                oval.set(-ar, lcy - ar, ar, lcy + ar)
                canvas.drawArc(oval, 180f, -180f, false, p)
            }
            // ── Leo ♌ ──
            ZodiacSign.LEO -> {
                canvas.drawCircle(-s * 0.33f, s * 0.14f, s * 0.17f, p)
                path.moveTo(-s * 0.20f, s * 0.03f)
                path.cubicTo(-s * 0.52f, -s * 0.36f, -s * 0.26f, -s * 0.58f, s * 0.04f, -s * 0.58f)
                path.cubicTo(s * 0.44f, -s * 0.58f, s * 0.44f, -s * 0.22f, s * 0.26f, s * 0.10f)
                path.cubicTo(s * 0.10f, s * 0.38f, s * 0.18f, s * 0.55f, s * 0.34f, s * 0.54f)
                path.cubicTo(s * 0.45f, s * 0.53f, s * 0.51f, s * 0.45f, s * 0.52f, s * 0.36f)
            }
            // ── Virgo ♍ ──
            ZodiacSign.VIRGO -> {
                stems(path, s)
                // the last stem runs on down, and a loop crosses back over it
                path.lineTo(s * 0.20f, s * 0.30f)
                path.cubicTo(s * 0.20f, s * 0.46f, s * 0.30f, s * 0.56f, s * 0.48f, s * 0.58f)
                path.moveTo(s * 0.20f, -s * 0.16f)
                path.cubicTo(s * 0.34f, -s * 0.40f, s * 0.62f, -s * 0.28f, s * 0.56f, s * 0.02f)
                path.cubicTo(s * 0.50f, s * 0.28f, s * 0.24f, s * 0.46f, s * 0.02f, s * 0.58f)
            }
            // ── Libra ♎ ──
            ZodiacSign.LIBRA -> {
                path.moveTo(-s * 0.42f, 0f)
                path.cubicTo(-s * 0.42f, -s * 0.55f, s * 0.42f, -s * 0.55f, s * 0.42f, 0f)
                canvas.drawPath(path, p); path.reset()
                canvas.drawLine(-s * 0.62f, 0f, s * 0.62f, 0f, p)
                canvas.drawLine(-s * 0.58f, s * 0.32f, s * 0.58f, s * 0.32f, p)
            }
            // ── Scorpio ♏ ──
            ZodiacSign.SCORPIO -> {
                stems(path, s)
                // the last stem turns up into the sting
                path.lineTo(s * 0.20f, s * 0.26f)
                path.cubicTo(s * 0.20f, s * 0.50f, s * 0.46f, s * 0.52f, s * 0.60f, s * 0.26f)
                path.moveTo(s * 0.38f, s * 0.24f)
                path.lineTo(s * 0.62f, s * 0.20f)
                path.lineTo(s * 0.68f, s * 0.44f)
            }
            // ── Sagittarius ♐ ──
            ZodiacSign.SAGITTARIUS -> {
                canvas.drawLine(-s * 0.38f, s * 0.38f, s * 0.42f, -s * 0.42f, p)
                canvas.drawLine(s * 0.42f, -s * 0.42f, s * 0.15f, -s * 0.42f, p)
                canvas.drawLine(s * 0.42f, -s * 0.42f, s * 0.42f, -s * 0.15f, p)
                canvas.drawLine(-s * 0.18f, -s * 0.18f, s * 0.18f, s * 0.18f, p)
            }
            // ── Capricorn ♑ ──
            ZodiacSign.CAPRICORN -> {
                path.moveTo(-s * 0.58f, -s * 0.42f)
                path.cubicTo(-s * 0.40f, -s * 0.50f, -s * 0.36f, -s * 0.30f, -s * 0.34f, s * 0.22f)
                path.cubicTo(-s * 0.32f, -s * 0.20f, -s * 0.16f, -s * 0.50f, 0f, -s * 0.44f)
                path.cubicTo(s * 0.14f, -s * 0.38f, s * 0.10f, -s * 0.05f, s * 0.10f, s * 0.20f)
                path.cubicTo(s * 0.10f, s * 0.44f, -s * 0.02f, s * 0.58f, -s * 0.18f, s * 0.56f)
                canvas.drawCircle(s * 0.31f, s * 0.20f, s * 0.21f, p)
            }
            // ── Aquarius ♒ ──
            ZodiacSign.AQUARIUS -> {
                for (y in listOf(-s * 0.18f, s * 0.18f)) {
                    path.moveTo(-s * 0.5f, y)
                    path.quadTo(-s * 0.25f, y - s * 0.24f, 0f, y)
                    path.quadTo(s * 0.25f, y + s * 0.24f, s * 0.5f, y)
                }
            }
            // ── Pisces ♓ ──
            ZodiacSign.PISCES -> {
                val rr = s * 0.38f; val xO = s * 0.48f
                oval.set(-xO - rr, -rr, -xO + rr, rr)
                canvas.drawArc(oval, 270f, 180f, false, p)
                oval.set(xO - rr, -rr, xO + rr, rr)
                canvas.drawArc(oval, 270f, -180f, false, p)
                canvas.drawLine(-s * 0.58f, 0f, s * 0.58f, 0f, p)
            }
        }
        canvas.drawPath(path, p)
    }

    /** Leaves [path] at the foot of the third stem, for the sign to finish. */
    private fun stems(path: Path, s: Float) {
        path.moveTo(-s * 0.62f, -s * 0.38f)
        path.quadTo(-s * 0.48f, -s * 0.46f, -s * 0.48f, -s * 0.20f)
        path.lineTo(-s * 0.48f, s * 0.26f)
        path.moveTo(-s * 0.48f, -s * 0.20f)
        path.cubicTo(-s * 0.46f, -s * 0.50f, -s * 0.14f, -s * 0.54f, -s * 0.14f, -s * 0.18f)
        path.lineTo(-s * 0.14f, s * 0.26f)
        path.moveTo(-s * 0.14f, -s * 0.18f)
        path.cubicTo(-s * 0.12f, -s * 0.50f, s * 0.20f, -s * 0.54f, s * 0.20f, -s * 0.18f)
        path.lineTo(s * 0.20f, s * 0.10f)
    }
}
