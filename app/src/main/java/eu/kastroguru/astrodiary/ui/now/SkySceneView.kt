package eu.kastroguru.astrodiary.ui.now

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.graphics.ColorUtils
import eu.kastroguru.astrodiary.domain.model.Planet
import eu.kastroguru.astrodiary.domain.sky.EclipseType
import eu.kastroguru.astrodiary.domain.sky.SkyEvent
import eu.kastroguru.astrodiary.domain.sky.SkyEventKind
import eu.kastroguru.astrodiary.domain.sky.SkyMoment
import java.util.Random
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * The sky behind the Now chart, as it really stands over the chosen place.
 *
 * Two layers of truth. At rest it shows the actual moment: the Sun and Moon at their true height and
 * direction, the colours the Sun's depth gives the sky, the Moon's real phase, the planets that are
 * up. When something rare is happening — an eclipse, a planet's first dawn after weeks behind the
 * Sun, a station — [play] tells it as a short scene of its own and then settles back to the moment.
 *
 * Cost: hills and stars are laid out once per size, gradients are rebuilt only when their colours
 * change, frames are capped, and nothing runs while the view is off screen or scrolled away. With
 * animations switched off in the system settings it draws one still picture.
 */
class SkySceneView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyle: Int = 0
) : View(context, attrs, defStyle) {

    /** Where the horizon runs, from the top of the view. The wheel stands on the ground below it. */
    var horizonPx: Float = dp(224f)
        set(value) { field = value; layoutScenery(); invalidate() }

    private var moment: SkyMoment? = null

    // What is on screen now, eased towards the moment so stepping through time moves the sky.
    private var shownSunAlt = Float.NaN
    private var shownSunAz = 0f
    private var shownMoonAlt = 0f
    private var shownMoonAz = 0f
    private var shownPhase = 0f

    private var sceneEvent: SkyEvent? = null
    private var sceneStart = 0L
    /** 1 while an event scene has the sky to itself, 0 at rest. */
    private var sceneMix = 0f
    private var sceneT = 0f

    fun show(next: SkyMoment) {
        val first = moment == null
        moment = next
        if (first) {
            // Arrive a little before the moment, so the Sun is seen to climb (or sink) into place.
            val rising = next.sun.azimuth < 180 == next.latitude >= 0 || next.sun.altitude < -12
            shownSunAlt = next.sun.altitude.toFloat() + if (rising) -14f else 14f
            shownSunAz = next.sun.azimuth.toFloat() + if (rising) -14f else 14f
            shownMoonAlt = next.moon.altitude.toFloat() - 6f
            shownMoonAz = next.moon.azimuth.toFloat() - 6f
            shownPhase = next.moonPhaseDeg.toFloat()
        }
        if (!animated) settle()
        restart()
        invalidate()
    }

    /** Plays the scene for [event]; tapping its line on the screen plays it again. */
    fun play(event: SkyEvent) {
        if (!SkyScenes.hasScene(event.kind)) return
        sceneEvent = event
        sceneStart = clock()
        sceneT = 0f
        if (!animated) { sceneMix = 1f; sceneT = STILL_AT }
        restart()
        invalidate()
    }

    fun stopScene() {
        if (sceneEvent == null) return
        sceneEvent = null
        if (!animated) sceneMix = 0f
        invalidate()
    }

    private fun settle() {
        val m = moment ?: return
        shownSunAlt = m.sun.altitude.toFloat(); shownSunAz = m.sun.azimuth.toFloat()
        shownMoonAlt = m.moon.altitude.toFloat(); shownMoonAz = m.moon.azimuth.toFloat()
        shownPhase = m.moonPhaseDeg.toFloat()
    }

    // ── The clock ─────────────────────────────────────────────────────────────

    private val animated get() = android.os.Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled()
    private fun clock() = android.os.SystemClock.uptimeMillis()
    private var lastFrame = 0L
    private var running = false
    private val visibleRect = Rect()

    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            if (getGlobalVisibleRect(visibleRect)) {
                advance()
                invalidate()
                postDelayed(this, FRAME_MS)
            } else {
                lastFrame = 0L
                postDelayed(this, 400)          // scrolled away: only check whether it is back
            }
        }
    }

    private fun restart() {
        removeCallbacks(tick)
        running = isAttachedToWindow && windowVisibility == VISIBLE && animated
        lastFrame = 0L
        if (running) post(tick)
    }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); restart() }
    override fun onDetachedFromWindow() { running = false; removeCallbacks(tick); super.onDetachedFromWindow() }
    override fun onWindowVisibilityChanged(visibility: Int) { super.onWindowVisibilityChanged(visibility); restart() }

    private fun advance() {
        val now = clock()
        val dt = if (lastFrame == 0L) 0f else min(100L, now - lastFrame) / 1000f
        lastFrame = now
        val m = moment ?: return
        val k = 1f - exp(-dt * 1.7f)
        shownSunAlt += (m.sun.altitude.toFloat() - shownSunAlt) * k
        shownSunAz += turn(shownSunAz, m.sun.azimuth.toFloat()) * k
        shownMoonAlt += (m.moon.altitude.toFloat() - shownMoonAlt) * k
        shownMoonAz += turn(shownMoonAz, m.moon.azimuth.toFloat()) * k
        shownPhase += turn(shownPhase, m.moonPhaseDeg.toFloat()) * k

        val event = sceneEvent
        if (event != null) {
            sceneT = (now - sceneStart) / SkyScenes.durationMs(event.kind).toFloat()
            sceneMix = min(1f, sceneMix + dt * 1.6f)
            if (sceneT >= 1f) sceneEvent = null
        } else {
            sceneMix = max(0f, sceneMix - dt * 1.1f)
        }
        if (event != null) lastEvent = event
    }

    /** Kept while the scene fades out, after [sceneEvent] has been cleared. */
    private var lastEvent: SkyEvent? = null

    private fun turn(from: Float, to: Float): Float {
        var d = (to - from) % 360f
        if (d > 180f) d -= 360f
        if (d < -180f) d += 360f
        return d
    }

    // ── Scenery laid out once ─────────────────────────────────────────────────

    private class Star(val x: Float, val y: Float, val r: Float, val phase: Float, val speed: Float)
    private var stars = emptyList<Star>()
    private val hills = List(3) { Path() }
    private val clip = Path()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) { layoutScenery() }

    private fun layoutScenery() {
        if (width == 0 || height == 0) return
        val w = width.toFloat(); val h = height.toFloat()
        val rnd = Random(7)
        stars = List(110) {
            Star(rnd.nextFloat() * w, rnd.nextFloat().pow(1.15f) * horizonPx,
                dp(0.5f + rnd.nextFloat().pow(3) * 1.3f), rnd.nextFloat() * 6.28f, 0.6f + rnd.nextFloat() * 1.8f)
        }
        // Three ridges, each nearer and darker than the one behind it.
        val shapes = listOf(
            Triple(-dp(16f), dp(13f), 1.15f), Triple(-dp(4f), dp(9f), 1.9f), Triple(dp(11f), dp(7f), 2.7f),
        )
        for ((i, shape) in shapes.withIndex()) {
            val (lift, height, waves) = shape
            hills[i].apply {
                reset(); moveTo(0f, h)
                var x = 0f
                while (x <= w + dp(6f)) {
                    val u = x / w * 2f * PI.toFloat() * waves
                    lineTo(x, horizonPx + lift + height * (sin(u + i * 2.1f) * 0.62f + sin(u * 2.3f + i) * 0.38f))
                    x += dp(5f)
                }
                lineTo(w, h); close()
            }
        }
        clip.reset()
        clip.addRoundRect(RectF(0f, 0f, w, h), dp(18f), dp(18f), Path.Direction.CW)
        skyKey = 0L
    }

    // ── Drawing ───────────────────────────────────────────────────────────────

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val shape = Path()
    private val oval = RectF()

    private fun dp(v: Float) = v * resources.displayMetrics.density

    override fun onDraw(canvas: Canvas) {
        val m = moment ?: return
        if (stars.isEmpty()) return
        val t = (if (animated) clock() % 3_600_000L else 0L) / 1000f
        canvas.save()
        canvas.clipPath(clip)

        val rest = Frame(
            sunAlt = shownSunAlt, sunX = azimuthX(shownSunAz, m.latitude), sunY = altitudeY(shownSunAlt),
            moonX = azimuthX(shownMoonAz, m.latitude), moonY = altitudeY(shownMoonAlt),
            moonUp = ((shownMoonAlt + 2f) / 3f).coerceIn(0f, 1f), phase = shownPhase,
            solar = m.solarEclipseNow.toFloat(), lunar = m.lunarEclipseNow.toFloat(),
            solarSide = solarSide(m),
        )
        val event = sceneEvent ?: lastEvent
        if (event == null || sceneMix <= 0f) {
            drawFrame(canvas, rest, m, null, 0f, t, 1f)
        } else if (sceneMix >= 1f) {
            drawFrame(canvas, SkyScenes.frame(event, sceneT.coerceIn(0f, 1f), this), m, event, sceneT.coerceIn(0f, 1f), t, 1f)
        } else {
            drawFrame(canvas, rest, m, null, 0f, t, 1f)
            canvas.saveLayerAlpha(0f, 0f, width.toFloat(), height.toFloat(), (smooth(sceneMix) * 255).toInt())
            drawFrame(canvas, SkyScenes.frame(event, sceneT.coerceIn(0f, 1f), this), m, event, sceneT.coerceIn(0f, 1f), t, 1f)
            canvas.restore()
        }
        canvas.restore()
    }

    /** Everything one picture of the sky needs; the resting moment and each scene both make one. */
    internal data class Frame(
        val sunAlt: Float, val sunX: Float, val sunY: Float,
        val moonX: Float = 0f, val moonY: Float = 0f, val moonUp: Float = 0f, val phase: Float = 180f,
        val sunScale: Float = 1f, val moonScale: Float = 1f,
        /** Fraction of the Sun's diameter covered, and the side the Moon stands on (−1…1). */
        val solar: Float = 0f, val solarSide: Float = 0f, val annular: Boolean = false,
        /** Fraction of the Moon inside the umbra, and the side the shadow comes from. */
        val lunar: Float = 0f, val lunarSide: Float = 1f,
        val showPlanets: Boolean = true,
        val actors: List<Actor> = emptyList(),
        val trail: List<Pair<Float, Float>> = emptyList(),
    )

    /** A planet with a part in a scene: drawn larger, named, and glowing with [light]. */
    internal data class Actor(val key: String, val x: Float, val y: Float, val light: Float)

    private fun drawFrame(canvas: Canvas, f: Frame, m: SkyMoment, event: SkyEvent?, sceneT: Float, t: Float, a: Float) {
        val w = width.toFloat(); val h = height.toFloat()
        // Daylight barely changes until most of the disc is gone, then falls away all at once.
        val dark = if (f.annular) f.solar.coerceIn(0f, 1f).pow(8) * 0.45f else f.solar.coerceIn(0f, 1f).pow(9)

        drawSky(canvas, f.sunAlt, dark, w, h)
        drawStars(canvas, max(((-f.sunAlt - 5f) / 8f).coerceIn(0f, 1f), dark * 0.85f), t)
        if (f.sunAlt < -10f && event == null) drawMeteor(canvas, t, w)
        if (f.showPlanets && event == null) drawPlanets(canvas, m, max((-f.sunAlt - 3f) / 8f, dark), t)
        if (f.trail.size > 1) drawTrail(canvas, f.trail)
        if (f.moonUp > 0f && f.solar <= 0f) drawMoon(canvas, f, max(0f, (f.sunAlt + 4f) / 14f).coerceAtMost(1f))
        if (f.sunY < horizonPx + dp(60f)) drawSun(canvas, f, dark, t)
        for (actor in f.actors) drawActor(canvas, actor, t)
        drawClouds(canvas, f.sunAlt, dark, t, w)
        drawGround(canvas, f.sunAlt, dark, w, h)
    }

    private var skyKey = 0L
    private var skyShader: Shader? = null

    private fun drawSky(canvas: Canvas, sunAlt: Float, dark: Float, w: Float, h: Float) {
        // A tenth of a degree is below what the eye can tell apart, and saves a gradient per frame.
        val key = Math.round(sunAlt * 10f) * 1000L + Math.round(dark * 200f)
        if (key != skyKey || skyShader == null) {
            skyKey = key
            val c = SkyPalette.at(sunAlt)
            val top = ColorUtils.blendARGB(c[0], ECLIPSE_TOP, dark)
            val mid = ColorUtils.blendARGB(c[1], ECLIPSE_MID, dark)
            val low = ColorUtils.blendARGB(c[2], ECLIPSE_LOW, dark)
            skyShader = LinearGradient(0f, 0f, 0f, horizonPx + dp(10f), intArrayOf(top, mid, low),
                floatArrayOf(0f, 0.58f, 1f), Shader.TileMode.CLAMP)
        }
        fill.shader = skyShader
        fill.alpha = 255
        canvas.drawRect(0f, 0f, w, h, fill)
        fill.shader = null
    }

    private fun drawStars(canvas: Canvas, strength: Float, t: Float) {
        if (strength <= 0.01f) return
        fill.color = Color.WHITE
        for (s in stars) {
            fill.alpha = (strength * (0.55f + 0.45f * sin(t * s.speed + s.phase)) * 235).toInt().coerceIn(0, 255)
            canvas.drawCircle(s.x, s.y, s.r, fill)
        }
        fill.alpha = 255
    }

    /** One every eleven seconds or so, from a different place each time. */
    private fun drawMeteor(canvas: Canvas, t: Float, w: Float) {
        if (!animated) return
        val cycle = t / 11f
        val u = (cycle - cycle.toInt()) * 11f / 0.9f
        if (u > 1f) return
        val seed = Random(cycle.toInt().toLong() * 31 + 5)
        val x0 = w * (0.15f + seed.nextFloat() * 0.6f); val y0 = horizonPx * (0.12f + seed.nextFloat() * 0.3f)
        val dx = dp(95f) * if (seed.nextBoolean()) 1 else -1; val dy = dp(42f)
        val head = smooth(u); val tail = max(0f, head - 0.35f)
        stroke.color = Color.WHITE
        stroke.strokeWidth = dp(1.4f)
        stroke.alpha = (sin(u * PI.toFloat()) * 220).toInt()
        canvas.drawLine(x0 + dx * tail, y0 + dy * tail, x0 + dx * head, y0 + dy * head, stroke)
    }

    private fun drawPlanets(canvas: Canvas, m: SkyMoment, strength: Float, t: Float) {
        val s = strength.coerceIn(0f, 1f)
        if (s <= 0.02f) return
        text.textSize = dp(11f)
        for (p in m.planets) {
            if (p.altitude < 1.0) continue
            val x = azimuthX(p.azimuth.toFloat(), m.latitude); val y = altitudeY(p.altitude.toFloat())
            val color = SkyPalette.planet(p.key)
            val r = if (p.key == "venus" || p.key == "jupiter") dp(2.6f) else dp(1.9f)
            soft(canvas, x, y, r * 4.5f, color, s * 0.55f * (0.9f + 0.1f * sin(t * 1.3f + x)))
            fill.color = ColorUtils.blendARGB(color, Color.WHITE, 0.45f); fill.alpha = (s * 255).toInt()
            canvas.drawCircle(x, y, r, fill)
            text.color = Color.WHITE; text.alpha = (s * 190).toInt()
            canvas.drawText(glyph(p.key), x, y - dp(7f), text)
        }
        fill.alpha = 255
    }

    private fun drawActor(canvas: Canvas, actor: Actor, t: Float) {
        if (actor.light <= 0.01f) return
        val l = actor.light.coerceIn(0f, 1f)
        val color = SkyPalette.planet(actor.key)
        val pulse = 1f + 0.12f * sin(t * 2.4f)
        soft(canvas, actor.x, actor.y, dp(26f) * pulse, color, l * 0.75f)
        stroke.color = Color.WHITE; stroke.strokeWidth = dp(1.1f)
        val ray = dp(13f) * pulse * l
        for (i in 0 until 4) {
            val angle = i * PI.toFloat() / 4f + t * 0.12f
            val len = if (i % 2 == 0) ray else ray * 0.55f
            stroke.alpha = (l * 170).toInt()
            canvas.drawLine(actor.x - cos(angle) * len, actor.y - sin(angle) * len,
                actor.x + cos(angle) * len, actor.y + sin(angle) * len, stroke)
        }
        fill.color = ColorUtils.blendARGB(color, Color.WHITE, 0.55f); fill.alpha = (l * 255).toInt()
        canvas.drawCircle(actor.x, actor.y, dp(4.2f), fill)
        fill.alpha = 255
        text.color = Color.WHITE; text.alpha = (l * 235).toInt(); text.textSize = dp(16f)
        canvas.drawText(glyph(actor.key), actor.x, actor.y - dp(19f), text)
    }

    private fun drawTrail(canvas: Canvas, points: List<Pair<Float, Float>>) {
        stroke.color = Color.WHITE; stroke.strokeWidth = dp(1.6f)
        for (i in 1 until points.size) {
            stroke.alpha = (150f * i / points.size).toInt()
            canvas.drawLine(points[i - 1].first, points[i - 1].second, points[i].first, points[i].second, stroke)
        }
    }

    private fun drawSun(canvas: Canvas, f: Frame, dark: Float, t: Float) {
        val r = dp(17f) * f.sunScale
        val low = (1f - f.sunAlt / 16f).coerceIn(0f, 1f)
        val core = ColorUtils.blendARGB(0xFFFFF6D8.toInt(), 0xFFFFC46B.toInt(), low)
        val halo = ColorUtils.blendARGB(0xFFFFE9A8.toInt(), 0xFFFF8A4C.toInt(), low)
        val bright = 1f - dark

        soft(canvas, f.sunX, f.sunY, r * (6.5f + 0.4f * sin(t * 0.8f)), halo, 0.62f * bright)
        soft(canvas, f.sunX, f.sunY, r * 2.6f, core, 0.85f * bright)

        // Rays turn slowly, and only while the Sun is low: the moment of a sunrise.
        val rays = low * bright * ((f.sunAlt + 9f) / 9f).coerceIn(0f, 1f)
        if (rays > 0.02f) {
            fill.color = halo
            for (i in 0 until 14) {
                val angle = i * 2f * PI.toFloat() / 14f + t * 0.05f
                val len = r * (5.2f + 1.5f * sin(t * 0.7f + i * 1.9f))
                val half = 0.045f
                shape.reset()
                shape.moveTo(f.sunX + cos(angle) * r, f.sunY + sin(angle) * r)
                shape.lineTo(f.sunX + cos(angle - half) * len, f.sunY + sin(angle - half) * len)
                shape.lineTo(f.sunX + cos(angle + half) * len, f.sunY + sin(angle + half) * len)
                shape.close()
                fill.alpha = (rays * 42).toInt()
                canvas.drawPath(shape, fill)
            }
        }
        if (f.solar > 0f) drawEclipsedSun(canvas, f, r, core, dark, t)
        else { fill.color = core; fill.alpha = 255; canvas.drawCircle(f.sunX, f.sunY, r, fill) }
        fill.alpha = 255
    }

    private fun drawEclipsedSun(canvas: Canvas, f: Frame, r: Float, core: Int, dark: Float, t: Float) {
        // The corona was always there; it shows once the disc is gone.
        val corona = if (f.annular) 0f else ((dark - 0.55f) / 0.45f).coerceIn(0f, 1f)
        if (corona > 0f) {
            soft(canvas, f.sunX, f.sunY, r * 3.6f, 0xFFDDE6FF.toInt(), corona * 0.95f)
            stroke.color = 0xFFEFF3FF.toInt()
            for (i in 0 until 40) {
                val angle = i * 2f * PI.toFloat() / 40f
                val len = r * (1.5f + 0.75f * abs(sin(i * 2.7f)) + 0.12f * sin(t * 1.4f + i))
                stroke.strokeWidth = dp(1.2f); stroke.alpha = (corona * 75).toInt()
                canvas.drawLine(f.sunX + cos(angle) * r, f.sunY + sin(angle) * r,
                    f.sunX + cos(angle) * len, f.sunY + sin(angle) * len, stroke)
            }
        }
        fill.color = core; fill.alpha = 255
        canvas.drawCircle(f.sunX, f.sunY, r, fill)
        val moonR = if (f.annular) r * 0.93f else r * 1.03f
        // Covered fraction of the diameter → distance between the two centres.
        val gap = (r + moonR - 2f * r * f.solar.coerceIn(0f, 1.05f)).coerceAtLeast(0f)
        val mx = f.sunX + gap * f.solarSide; val my = f.sunY - gap * 0.18f * f.solarSide
        // The new Moon itself cannot be seen against the sky: only the bite it takes from the Sun.
        canvas.save()
        if (corona <= 0f) { shape.reset(); shape.addCircle(f.sunX, f.sunY, r, Path.Direction.CW); canvas.clipPath(shape) }
        fill.color = ColorUtils.blendARGB(SkyPalette.at(f.sunAlt)[1], 0xFF05060F.toInt(), max(dark, 0.25f))
        canvas.drawCircle(mx, my, moonR, fill)
        canvas.restore()
        // The diamond ring: the last bead of sunlight at the edge, just before and after totality.
        val bead = (1f - abs(f.solar - 0.985f) / 0.03f).coerceIn(0f, 1f)
        if (bead > 0f && !f.annular) {
            val bx = f.sunX - r * f.solarSide; val by = f.sunY + r * 0.18f * f.solarSide
            soft(canvas, bx, by, r * 1.5f * bead, Color.WHITE, bead)
        }
    }

    private fun drawMoon(canvas: Canvas, f: Frame, daylight: Float) {
        val r = dp(14f) * f.moonScale
        val umbra = f.lunar.coerceIn(0f, 1.6f)
        val copper = ((umbra - 0.75f) / 0.35f).coerceIn(0f, 1f)
        val alpha = f.moonUp * (1f - 0.45f * daylight)
        val lit = (1f - cos(Math.toRadians(f.phase.toDouble())).toFloat()) / 2f
        val halo = ColorUtils.blendARGB(0xFFDDE4FF.toInt(), 0xFFD0552B.toInt(), copper)
        soft(canvas, f.moonX, f.moonY, r * 4.2f, halo, alpha * (0.15f + 0.4f * lit) * (1f - daylight))

        canvas.saveLayerAlpha(f.moonX - r * 1.2f, f.moonY - r * 1.2f, f.moonX + r * 1.2f, f.moonY + r * 1.2f,
            (alpha * 255).toInt().coerceIn(0, 255))
        shape.reset(); shape.addCircle(f.moonX, f.moonY, r, Path.Direction.CW)
        canvas.clipPath(shape)
        if (daylight < 0.5f) {                                   // earthshine; invisible by day
            fill.color = 0xFF2A3157.toInt(); fill.alpha = 200
            canvas.drawCircle(f.moonX, f.moonY, r, fill)
        }
        // The lit part: half a disc on the Sun's side, plus or minus the terminator's half-ellipse.
        val waxing = f.phase % 360f < 180f
        val south = (moment?.latitude ?: 0.0) < 0
        val right = waxing != south                              // seen from the south it is mirrored
        val k = cos(Math.toRadians((f.phase % 360f).toDouble())).toFloat()
        shape.reset()
        oval.set(f.moonX - r, f.moonY - r, f.moonX + r, f.moonY + r)
        shape.addArc(oval, if (right) -90f else 90f, 180f)
        val half = r * abs(k)
        oval.set(f.moonX - half, f.moonY - r, f.moonX + half, f.moonY + r)
        val towardsLit = k > 0
        shape.arcTo(oval, if (right) 90f else -90f, if (towardsLit) -180f else 180f)
        shape.close()
        fill.color = 0xFFFDFBF1.toInt(); fill.alpha = 255
        canvas.drawPath(shape, fill)
        canvas.save(); canvas.clipPath(shape)
        fill.color = 0xFFCFCBBE.toInt(); fill.alpha = 120
        for ((dx, dy, s) in SEAS) canvas.drawCircle(f.moonX + dx * r, f.moonY + dy * r, s * r, fill)
        canvas.restore()

        if (umbra > 0f) {
            // The Earth's shadow is about 2.6 Moons across.
            val shadowR = r * 2.6f
            val gap = (shadowR + r - 2f * r * umbra).coerceAtLeast(0f)
            fill.shader = RadialGradient(f.moonX + gap * f.lunarSide, f.moonY - gap * 0.25f, shadowR,
                intArrayOf(shade(0xFF8E3215.toInt(), 0.55f + 0.35f * copper), shade(0xFFB4502A.toInt(), 0.5f + 0.35f * copper), shade(0xFF1A0F1E.toInt(), 0.92f - 0.35f * copper)),
                floatArrayOf(0f, 0.6f, 1f), Shader.TileMode.CLAMP)
            fill.alpha = 255
            canvas.drawCircle(f.moonX + gap * f.lunarSide, f.moonY - gap * 0.25f, shadowR, fill)
            fill.shader = null
        }
        canvas.restore()
        fill.alpha = 255
    }

    private fun drawClouds(canvas: Canvas, sunAlt: Float, dark: Float, t: Float, w: Float) {
        val day = ((sunAlt + 7f) / 10f).coerceIn(0f, 1f) * (1f - dark)
        if (day <= 0.02f) return
        val warm = (1f - abs(sunAlt) / 9f).coerceIn(0f, 1f)
        val color = ColorUtils.blendARGB(Color.WHITE, 0xFFFFC3A6.toInt(), warm)
        for (i in 0 until 3) {
            val span = w + dp(180f)
            val x = (t * dp(3f + i * 1.6f) + i * span * 0.37f) % span - dp(90f)
            val y = horizonPx * (0.44f + 0.15f * i)
            val s = dp(20f + i * 5f)
            for ((dx, dy, r) in PUFFS) soft(canvas, x + dx * s, y + dy * s, r * s, color, 0.34f * day)
        }
    }

    private var groundKey = 0L
    private val groundShaders = arrayOfNulls<Shader>(3)

    private fun drawGround(canvas: Canvas, sunAlt: Float, dark: Float, w: Float, h: Float) {
        val key = Math.round(sunAlt * 5f) * 1000L + Math.round(dark * 100f)
        val light = ((sunAlt + 9f) / 20f).coerceIn(0f, 1f) * (1f - dark * 0.9f)
        if (key != groundKey || groundShaders[0] == null || skyKey == 0L) {
            groundKey = key
            val haze = ColorUtils.blendARGB(SkyPalette.at(sunAlt)[2], ECLIPSE_LOW, dark)
            for (i in 0..2) {
                val c = ColorUtils.blendARGB(NIGHT_HILLS[i], DAY_HILLS[i], light)
                // The far ridge fades into the haze; the near ground runs on under the wheel.
                val top = ColorUtils.blendARGB(c, haze, 0.42f - 0.19f * i)
                groundShaders[i] = LinearGradient(0f, horizonPx - dp(24f), 0f, h, top,
                    ColorUtils.blendARGB(c, ColorUtils.blendARGB(NIGHT_GROUND, DAY_GROUND, light), 0.8f), Shader.TileMode.CLAMP)
            }
        }
        for (i in 0..2) {
            fill.shader = groundShaders[i]; fill.alpha = 255
            canvas.drawPath(hills[i], fill)
        }
        fill.shader = null
    }

    private val softMask: Bitmap by lazy {
        // One soft disc, tinted and scaled for every glow: a gradient object per glow per frame
        // would keep the garbage collector busy.
        Bitmap.createBitmap(128, 128, Bitmap.Config.ALPHA_8).also { b ->
            Canvas(b).drawCircle(64f, 64f, 64f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(64f, 64f, 64f, intArrayOf(Color.BLACK, 0x59000000, 0x14000000, 0),
                    floatArrayOf(0f, 0.38f, 0.7f, 1f), Shader.TileMode.CLAMP)
            })
        }
    }

    private fun soft(canvas: Canvas, x: Float, y: Float, r: Float, color: Int, strength: Float) {
        glow.color = color
        glow.alpha = (strength.coerceIn(0f, 1f) * 255).toInt()
        glow.isFilterBitmap = true
        oval.set(x - r, y - r, x + r, y + r)
        canvas.drawBitmap(softMask, null, oval, glow)
    }

    private fun shade(color: Int, a: Float) = ColorUtils.setAlphaComponent(color, (a.coerceIn(0f, 1f) * 255).toInt())
    private fun glyph(key: String) = Planet.values().firstOrNull { it.key == key }?.glyph.orEmpty() + "\uFE0E"

    // ── Sky coordinates → screen ──────────────────────────────────────────────

    /** Facing the equator: east on the left from the north, on the right from the south. */
    internal fun azimuthX(azimuth: Float, latitude: Double): Float {
        val a = ((azimuth % 360f) + 360f) % 360f
        val fromMeridian = if (latitude >= 0) a - 180f else if (a > 180f) 360f - a else -a
        return width * (0.5f + (fromMeridian / 125f).coerceIn(-1.05f, 1.05f) * 0.44f)
    }

    internal fun altitudeY(altitude: Float): Float {
        val headroom = horizonPx - dp(88f)                       // the caption keeps the top to itself
        return if (altitude < 0) horizonPx - altitude * dp(5f)
        else horizonPx - headroom * sin(Math.toRadians(min(90f, altitude * 1.35f).toDouble())).toFloat()
    }

    /** Which side of the Sun the Moon is on: it always crosses from west to east. */
    private fun solarSide(m: SkyMoment): Float {
        val e = m.events.firstOrNull { it.kind == SkyEventKind.SOLAR_ECLIPSE } ?: return 0f
        val before = m.ms < e.peakMs
        return if (before == (m.latitude >= 0)) 1f else -1f
    }

    private companion object {
        const val FRAME_MS = 24L
        const val STILL_AT = 0.5f

        val ECLIPSE_TOP = 0xFF0B0F2B.toInt()
        val ECLIPSE_MID = 0xFF1C2350.toInt()
        val ECLIPSE_LOW = 0xFFD98B5F.toInt()        // during totality it is sunset on every horizon
        val NIGHT_HILLS = intArrayOf(0xFF2B2F5E.toInt(), 0xFF20244C.toInt(), 0xFF171A3B.toInt())
        val DAY_HILLS = intArrayOf(0xFF9DB7C9.toInt(), 0xFF8FB5A3.toInt(), 0xFFA8C7B5.toInt())
        val NIGHT_GROUND = 0xFF23264F.toInt()
        val DAY_GROUND = 0xFFDCE8DF.toInt()
        val SEAS = listOf(Triple(-0.32f, -0.28f, 0.3f), Triple(0.22f, -0.38f, 0.2f), Triple(0.34f, 0.08f, 0.24f),
            Triple(-0.12f, 0.34f, 0.18f), Triple(-0.52f, 0.14f, 0.2f))
        val PUFFS = listOf(Triple(-1.5f, 0.15f, 1f), Triple(-0.5f, -0.2f, 1.35f), Triple(0.65f, 0f, 1.2f), Triple(1.7f, 0.2f, 0.9f))
    }
}

internal fun smooth(x: Float): Float { val c = x.coerceIn(0f, 1f); return c * c * (3f - 2f * c) }
