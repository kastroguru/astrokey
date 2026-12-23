package eu.kastroguru.astrodiary.ui.now

import eu.kastroguru.astrodiary.domain.sky.EclipseType
import eu.kastroguru.astrodiary.domain.sky.SkyEvent
import eu.kastroguru.astrodiary.domain.sky.SkyEventKind
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * The short scenes: what each rare event looks like, told in a few seconds.
 *
 * A scene is only a function from time (0…1) to a [SkySceneView.Frame]; the view does all the
 * drawing. They show the event itself, not the chosen moment — an eclipse on the far side of the
 * Earth has a scene too, and the text beside it says that it cannot be seen from here.
 */
internal object SkyScenes {

    fun hasScene(kind: SkyEventKind) = true

    fun durationMs(kind: SkyEventKind): Long = when (kind) {
        SkyEventKind.SOLAR_ECLIPSE, SkyEventKind.LUNAR_ECLIPSE -> 14_000
        SkyEventKind.MORNING_FIRST, SkyEventKind.MORNING_LAST,
        SkyEventKind.EVENING_FIRST, SkyEventKind.EVENING_LAST -> 10_000
        SkyEventKind.RETROGRADE_BEGINS, SkyEventKind.RETROGRADE_ENDS -> 10_000
        else -> 8_000
    }

    fun frame(e: SkyEvent, t: Float, v: SkySceneView): SkySceneView.Frame {
        val w = v.width.toFloat()
        val horizon = v.horizonPx
        fun y(f: Float) = horizon * f
        return when (e.kind) {
            SkyEventKind.SOLAR_ECLIPSE -> solarEclipse(e, t, w, y(0.62f))
            SkyEventKind.LUNAR_ECLIPSE -> lunarEclipse(e, t, w, y(0.62f))

            // A dawn: the planet clears the hills while it is still dark and the Sun follows it up.
            SkyEventKind.MORNING_FIRST -> dawn(e, t, w, horizon, fades = false)
            SkyEventKind.MORNING_LAST -> dawn(e, t, w, horizon, fades = true)
            SkyEventKind.EVENING_FIRST -> dusk(e, t, w, horizon, fades = false)
            SkyEventKind.EVENING_LAST -> dusk(e, t, w, horizon, fades = true)

            SkyEventKind.CONJUNCTION, SkyEventKind.MOON_MEETS_PLANET -> meeting(e, t, w, y(0.6f))
            SkyEventKind.RETROGRADE_BEGINS, SkyEventKind.RETROGRADE_ENDS -> station(e, t, w, y(0.62f))

            SkyEventKind.FULL_MOON -> {
                val u = smooth(t / 0.75f)
                night(-13f + 3f * (1 - u)).copy(moonX = w * (0.28f + 0.2f * u), moonY = horizon + horizon * (0.16f - 0.56f * u),
                    moonUp = 1f, phase = 180f, moonScale = 2.3f - 0.4f * u)
            }
            // The old crescent thins out to nothing, then the young one opens on the other side.
            SkyEventKind.NEW_MOON -> night(-11f).copy(moonX = w * 0.5f, moonY = y(0.6f), moonUp = 1f,
                phase = 325f + 70f * smooth(t), moonScale = 2f)

            // The Sun walks its whole arc for the day; the solstice arcs are the high and the low one.
            SkyEventKind.EQUINOX, SkyEventKind.SOLSTICE, SkyEventKind.SUN_ENTERS_SIGN -> {
                val top = when (e.signIndex) { 3 -> 62f; 9 -> 24f; else -> 45f }
                val u = smooth(t)
                val alt = -9f + (top + 9f) * sin(PI.toFloat() * u * 0.62f)
                SkySceneView.Frame(sunAlt = alt, sunX = w * (0.06f + 0.62f * u), sunY = v.altitudeY(alt), sunScale = 1.25f)
            }
        }
    }

    private fun night(alt: Float) = SkySceneView.Frame(sunAlt = alt, sunX = 0f, sunY = Float.MAX_VALUE)

    /** In and out again: 0 at first contact, 1 at greatest phase, held there for a breath. */
    private fun bell(t: Float): Float {
        val d = abs(t - 0.5f)
        return if (d < 0.08f) 1f else 1f - (d - 0.08f) / 0.42f
    }

    private fun solarEclipse(e: SkyEvent, t: Float, w: Float, y: Float): SkySceneView.Frame {
        val peak = when {
            e.visibleHere -> e.magnitude.toFloat().coerceIn(0.05f, 1.04f)
            e.eclipseType == EclipseType.TOTAL -> 1.04f
            e.eclipseType == EclipseType.ANNULAR -> 0.965f
            else -> 0.6f
        }
        val annular = e.eclipseType == EclipseType.ANNULAR && peak > 0.9f
        return SkySceneView.Frame(
            sunAlt = 26f, sunX = w * 0.5f, sunY = y, sunScale = 2f,
            solar = peak * bell(t), solarSide = if (t < 0.5f) 1f else -1f, annular = annular, showPlanets = false,
        )
    }

    private fun lunarEclipse(e: SkyEvent, t: Float, w: Float, y: Float): SkySceneView.Frame {
        val peak = when (e.eclipseType) {
            EclipseType.TOTAL -> maxOf(1.15f, e.magnitude.toFloat())
            EclipseType.PARTIAL -> e.magnitude.toFloat().coerceIn(0.08f, 0.98f)
            else -> 0.06f                                          // penumbral: barely a stain on the edge
        }
        return night(-16f).copy(
            moonX = w * (0.44f + 0.12f * t), moonY = y, moonUp = 1f, phase = 180f, moonScale = 2.6f,
            lunar = peak * bell(t), lunarSide = if (t < 0.5f) 1f else -1f,
        )
    }

    private fun dawn(e: SkyEvent, t: Float, w: Float, horizon: Float, fades: Boolean): SkySceneView.Frame {
        val sunAlt = -15f + 17f * smooth(t)
        val up = smooth(t / 0.55f)
        val light = if (fades) 1f - smooth((t - 0.25f) / 0.45f) else up * (1f - 0.45f * smooth((t - 0.75f) / 0.25f))
        return SkySceneView.Frame(
            sunAlt = sunAlt, sunX = w * 0.24f, sunY = horizon - sunAlt * horizon * 0.022f, sunScale = 1.35f, showPlanets = false,
            actors = listOf(SkySceneView.Actor(e.bodyKey!!, w * (0.27f + 0.08f * t), horizon * (1.06f - 0.4f * up - 0.08f * t), light)),
        )
    }

    private fun dusk(e: SkyEvent, t: Float, w: Float, horizon: Float, fades: Boolean): SkySceneView.Frame {
        val sunAlt = 2f - 15f * smooth(t)
        val light = if (fades) smooth(t / 0.4f) * (1f - smooth((t - 0.6f) / 0.35f)) else smooth((t - 0.2f) / 0.45f)
        return SkySceneView.Frame(
            sunAlt = sunAlt, sunX = w * 0.76f, sunY = horizon - sunAlt * horizon * 0.022f, sunScale = 1.35f, showPlanets = false,
            actors = listOf(SkySceneView.Actor(e.bodyKey!!, w * (0.65f + 0.08f * t), horizon * (0.58f + (if (fades) 0.42f else 0.2f) * t), light)),
        )
    }

    private fun meeting(e: SkyEvent, t: Float, w: Float, y: Float): SkySceneView.Frame {
        val near = smooth(t / 0.7f)
        val apart = w * (0.3f * (1f - near) + 0.045f)
        val lift = w * 0.03f
        val second = SkySceneView.Actor(e.otherKey!!, w * 0.5f + apart, y - lift, 0.75f + 0.25f * near)
        val base = night(-9f)
        return if (e.bodyKey == "moon") base.copy(
            moonX = w * 0.5f - apart, moonY = y + lift, moonUp = 1f, phase = 55f, moonScale = 1.7f, showPlanets = false,
            actors = listOf(second.copy(x = second.x + w * 0.05f)),
        ) else base.copy(
            showPlanets = false,
            actors = listOf(SkySceneView.Actor(e.bodyKey!!, w * 0.5f - apart, y + lift, 0.75f + 0.25f * near), second),
        )
    }

    /** The loop a planet draws among the stars, up to the point where it stops and turns. */
    private fun station(e: SkyEvent, t: Float, w: Float, y: Float): SkySceneView.Frame {
        val direct = e.kind == SkyEventKind.RETROGRADE_ENDS
        // East is on the left, so forward motion runs leftwards, and the loop is drawn to its turn.
        fun at(u: Float): Pair<Float, Float> {
            val a = (u - 0.5f) * 2f
            val drift = 1.35f * a - 0.62f * sin(PI.toFloat() * a * 1.5f)
            return w * (0.5f - 0.24f * drift) to y - w * 0.055f * cos(PI.toFloat() * a * 0.9f) * (if (direct) -1f else 1f)
        }
        // The two turning points of the curve above; slow into the turn, then a little way on.
        val turnAt = if (direct) 0.616f else 0.384f
        val from = turnAt - 0.27f
        val u = if (t < 0.6f) from + (turnAt - from) * smooth(t / 0.6f) else turnAt + 0.2f * smooth((t - 0.6f) / 0.4f).let { it * it }
        val steps = 46
        val trail = (0..steps).map { at(from + (u - from) * it / steps) }
        return night(-15f).copy(
            showPlanets = false, trail = trail,
            actors = listOf(SkySceneView.Actor(e.bodyKey!!, trail.last().first, trail.last().second, 1f)),
        )
    }
}
