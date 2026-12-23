package eu.kastroguru.astrodiary.domain.sky

import de.thmac.swisseph.DblObj
import de.thmac.swisseph.SweConst
import de.thmac.swisseph.SwissEph
import kotlin.math.abs
import kotlin.math.floor

/**
 * What the sky over a place looks like at a moment, and what is worth looking at in it.
 *
 * Everything comes from Swiss Ephemeris, nothing from a table of dates, so it holds for any year and
 * place the app accepts. No Android here: the caller hands over an ephemeris of its own, and the
 * [lock] every other user of the library holds. Both are needed: the Java port keeps part of its
 * state in static fields, so two instances on two threads still trip over each other (seen as a
 * NullPointerException inside `FileData`). The lock is taken per call, so a long search never holds
 * up a chart.
 */
class SkyCalculator(private val swe: SwissEph, private val lock: Any = Any()) {

    /** @param dayStartMs local midnight of the day shown, for its sunrise and sunset. */
    fun momentAt(ms: Long, latitude: Double, longitude: Double, dayStartMs: Long): SkyMoment {
        val jd = jdOf(ms)
        val geo = doubleArrayOf(longitude, latitude, 0.0)
        val sun = body("sun", jd, geo)
        val moon = body("moon", jd, geo)
        val dayStart = jdOf(dayStartMs)
        val events = eventsAt(jd, geo, dayStart)
        return SkyMoment(
            ms = ms,
            latitude = latitude,
            sun = sun,
            moon = moon,
            planets = VISIBLE.map { body(it, jd, geo) },
            moonPhaseDeg = norm(moon.longitude - sun.longitude),
            sunriseMs = riseOrSet("sun", dayStart, geo, rise = true)?.takeIf { it < dayStart + 1 }?.let(::msOf),
            sunsetMs = riseOrSet("sun", dayStart, geo, rise = false)?.takeIf { it < dayStart + 1 }?.let(::msOf),
            events = events,
            solarEclipseNow = if (events.any { it.kind == SkyEventKind.SOLAR_ECLIPSE }) solarCoverage(jd, geo) else 0.0,
            lunarEclipseNow = if (events.any { it.kind == SkyEventKind.LUNAR_ECLIPSE }) umbralMagnitude(jd, geo) else 0.0,
        )
    }

    // ── What is special at a moment ───────────────────────────────────────────

    private fun eventsAt(jd: Double, geo: DoubleArray, dayStart: Double): List<SkyEvent> {
        val found = ArrayList<SkyEvent>()
        val sun = lonSpeed("sun", jd)
        val moon = lonSpeed("moon", jd)
        val phase = norm(moon.first - sun.first)

        // An eclipse can only happen at a new or full Moon, so look for one only near those.
        if (dist(phase, 0.0) < 16.0) {
            nextSolarEclipse(jd - 1.5, geo)?.takeIf { abs(jdOf(it.peakMs) - jd) < EVENT_HALF_DAY }?.let { found += it }
        }
        if (dist(phase, 180.0) < 16.0) {
            nextLunarEclipse(jd - 1.5, geo)?.takeIf { abs(jdOf(it.peakMs) - jd) < EVENT_HALF_DAY }?.let { found += it }
        }
        for (key in VISIBLE) appearanceAround(key, dayStart, geo)?.let { found += it }

        for (i in VISIBLE.indices) for (j in i + 1 until VISIBLE.size) {
            val a = lonSpeed(VISIBLE[i], jd)
            val b = lonSpeed(VISIBLE[j], jd)
            // Side by side but inside the Sun's glare is nothing anyone can look at.
            if (dist(a.first, b.first) > 1.0 || dist(a.first, sun.first) < 12.0) continue
            val gap = wrap180(a.first - b.first)
            val rel = a.second - b.second
            val peak = if (abs(rel) > 0.02) jd - gap / rel else jd
            if (abs(peak - jd) > 8) continue
            found += SkyEvent(SkyEventKind.CONJUNCTION, msOf(peak), VISIBLE[i], VISIBLE[j])
        }
        for (key in STATIONING) {
            val before = lonSpeed(key, jd - STATION_DAYS).second
            val after = lonSpeed(key, jd + STATION_DAYS).second
            if (before * after < 0) {
                val at = bisect(jd - STATION_DAYS, jd + STATION_DAYS) { lonSpeed(key, it).second }
                found += station(key, at, before > 0)
            }
        }
        seasonOrIngress(jd)?.let { found += it }

        val eclipsed = found.any { it.kind == SkyEventKind.SOLAR_ECLIPSE || it.kind == SkyEventKind.LUNAR_ECLIPSE }
        if (!eclipsed) {
            val rel = moon.second - sun.second
            val toNew = -wrap180(phase) / rel
            val toFull = -wrap180(phase - 180.0) / rel
            if (abs(toNew) < EVENT_HALF_DAY) found += syzygy(jd + toNew, full = false)
            if (abs(toFull) < EVENT_HALF_DAY) found += syzygy(jd + toFull, full = true)
        }
        for (key in VISIBLE) {
            val p = lonSpeed(key, jd)
            val gap = wrap180(moon.first - p.first)
            if (abs(gap) > 3.5 || dist(p.first, sun.first) < 12.0) continue
            found += SkyEvent(SkyEventKind.MOON_MEETS_PLANET, msOf(jd - gap / (moon.second - p.second)), "moon", key)
        }
        return found.sortedBy { it.kind.ordinal }
    }

    // ── What is coming ────────────────────────────────────────────────────────

    /**
     * The next event of each kind after [ms], soonest first. [isActive] is asked between searches so
     * leaving the screen abandons the work.
     */
    fun upcoming(ms: Long, latitude: Double, longitude: Double, isActive: () -> Boolean = { true }): List<SkyEvent> {
        val geo = doubleArrayOf(longitude, latitude, 0.0)
        val jd = jdOf(ms) + 0.01
        val found = ArrayList<SkyEvent>()
        fun add(find: () -> SkyEvent?) { if (isActive()) find()?.let { found += it } }

        add { nextSolarEclipse(jd, geo) }
        add { nextLunarEclipse(jd, geo) }
        add { nextSyzygy(jd, full = false) }
        add { nextSyzygy(jd, full = true) }
        add { nextQuarterDay(jd) }
        for (key in STATIONING) add { nextStation(key, jd) }
        for (key in VISIBLE) add { nextAppearance(key, floor(jd) + 0.5 - longitude / 360.0, geo) }
        add { nextConjunction(jd) }
        return found.sortedBy { it.peakMs }
    }

    fun nextSolarEclipse(jd: Double, geo: DoubleArray): SkyEvent? {
        val t = DoubleArray(10)
        val err = StringBuffer()
        val rc = synchronized(lock) { swe.swe_sol_eclipse_when_glob(jd, FLAGS, 0, t, 0, err) }
        if (rc < 0) return null
        val here = localSolarMaximum(t[2], t[3], geo)
        val type = when {
            rc and SweConst.SE_ECL_TOTAL != 0 || rc and SweConst.SE_ECL_ANNULAR_TOTAL != 0 -> EclipseType.TOTAL
            rc and SweConst.SE_ECL_ANNULAR != 0 -> EclipseType.ANNULAR
            else -> EclipseType.PARTIAL
        }
        return SkyEvent(
            SkyEventKind.SOLAR_ECLIPSE, msOf(if (here != null) here.first else t[0]), "sun", "moon",
            signIndex = signOf("sun", t[0]), eclipseType = type,
            magnitude = here?.second ?: 0.0, visibleHere = here != null,
        )
    }

    /** The moment and size of the deepest phase above this horizon, or null when none is seen. */
    private fun localSolarMaximum(from: Double, to: Double, geo: DoubleArray): Pair<Double, Double>? {
        var best = 0.0
        var at = 0.0
        var jd = from
        while (jd <= to) {
            val m = solarCoverage(jd, geo)
            if (m > best) { best = m; at = jd }
            jd += 2.0 / 1440.0
        }
        return if (best > 0.005) at to best else null
    }

    private fun solarCoverage(jd: Double, geo: DoubleArray): Double {
        val attr = DoubleArray(20)
        val rc = synchronized(lock) { swe.swe_sol_eclipse_how(jd, FLAGS, geo, attr, StringBuffer()) }
        if (rc <= 0) return 0.0
        return if (body("sun", jd, geo).altitude > -0.3) attr[0].coerceAtLeast(0.0) else 0.0
    }

    fun nextLunarEclipse(jd: Double, geo: DoubleArray): SkyEvent? {
        val t = DoubleArray(10)
        val rc = synchronized(lock) { swe.swe_lun_eclipse_when(jd, FLAGS, 0, t, 0, StringBuffer()) }
        if (rc < 0) return null
        val type = when {
            rc and SweConst.SE_ECL_TOTAL != 0 -> EclipseType.TOTAL
            rc and SweConst.SE_ECL_PARTIAL != 0 -> EclipseType.PARTIAL
            else -> EclipseType.PENUMBRAL
        }
        // It lasts for hours: it counts as seen when the Moon is up at any point of it. For a total
        // or partial one that means the umbra, since the penumbra alone is barely noticeable.
        val (from, to) = if (type == EclipseType.PENUMBRAL) t[6] to t[7] else t[2] to t[3]
        val seen = (0..8).any { body("moon", from + (to - from) * it / 8, geo).altitude > 0 }
        return SkyEvent(
            SkyEventKind.LUNAR_ECLIPSE, msOf(t[0]), "moon", "sun",
            signIndex = signOf("moon", t[0]), eclipseType = type,
            magnitude = umbralMagnitude(t[0], geo), visibleHere = seen,
        )
    }

    private fun umbralMagnitude(jd: Double, geo: DoubleArray): Double {
        val attr = DoubleArray(20)
        val rc = synchronized(lock) { swe.swe_lun_eclipse_how(jd, FLAGS, geo, attr, StringBuffer()) }
        return if (rc <= 0) 0.0 else attr[0].coerceAtLeast(0.0)
    }

    private fun nextSyzygy(jd: Double, full: Boolean): SkyEvent {
        val target = if (full) 180.0 else 0.0
        fun phase(at: Double) = norm(lonSpeed("moon", at).first - lonSpeed("sun", at).first)
        var at = jd + norm(target - phase(jd)) / SYNODIC_RATE
        repeat(6) { at -= wrap180(phase(at) - target) / SYNODIC_RATE }
        return syzygy(at, full)
    }

    private fun syzygy(jd: Double, full: Boolean) = SkyEvent(
        if (full) SkyEventKind.FULL_MOON else SkyEventKind.NEW_MOON,
        msOf(jd), "moon", signIndex = signOf("moon", jd),
    )

    private fun nextQuarterDay(jd: Double): SkyEvent {
        val lon = lonSpeed("sun", jd).first
        return solarPoint(jd + (90.0 - lon % 90.0) / 0.9856, (floor(lon / 90.0) + 1) * 90.0 % 360.0)
    }

    private fun seasonOrIngress(jd: Double): SkyEvent? {
        val lon = lonSpeed("sun", jd).first
        val nearest = Math.round(lon / 30.0) * 30.0
        return if (abs(lon - nearest) < 0.5) solarPoint(jd, nearest % 360.0) else null
    }

    private fun solarPoint(guess: Double, target: Double): SkyEvent {
        var at = guess
        repeat(6) { at -= wrap180(lonSpeed("sun", at).first - target) / 0.9856 }
        val kind = when (target.toInt()) {
            0, 180 -> SkyEventKind.EQUINOX
            90, 270 -> SkyEventKind.SOLSTICE
            else -> SkyEventKind.SUN_ENTERS_SIGN
        }
        return SkyEvent(kind, msOf(at), "sun", signIndex = (target / 30).toInt())
    }

    private fun nextStation(key: String, jd: Double): SkyEvent? {
        val step = if (key == "mercury") 4.0 else 8.0
        var at = jd
        var speed = lonSpeed(key, at).second
        while (at < jd + HORIZON_DAYS) {
            val next = lonSpeed(key, at + step).second
            if (speed * next < 0) {
                return station(key, bisect(at, at + step) { lonSpeed(key, it).second }, speed > 0)
            }
            at += step
            speed = next
        }
        return null
    }

    private fun station(key: String, jd: Double, turnsBack: Boolean) = SkyEvent(
        if (turnsBack) SkyEventKind.RETROGRADE_BEGINS else SkyEventKind.RETROGRADE_ENDS,
        msOf(jd), key, signIndex = signOf(key, jd),
    )

    /** The next close meeting of two planets that stands clear of the Sun's glare. */
    private fun nextConjunction(jd: Double): SkyEvent? {
        var best: Triple<Double, String, String>? = null
        for (i in VISIBLE.indices) for (j in i + 1 until VISIBLE.size) {
            fun gap(at: Double) = wrap180(lonSpeed(VISIBLE[i], at).first - lonSpeed(VISIBLE[j], at).first)
            var at = jd
            var g = gap(at)
            while (at < minOf(jd + HORIZON_DAYS, best?.first ?: Double.MAX_VALUE)) {
                val next = gap(at + 3.0)
                if (g * next < 0 && abs(g) + abs(next) < 90) {
                    val hit = bisect(at, at + 3.0, ::gap)
                    if (dist(lonSpeed(VISIBLE[i], hit).first, lonSpeed("sun", hit).first) >= 12.0) {
                        if (hit < (best?.first ?: Double.MAX_VALUE)) best = Triple(hit, VISIBLE[i], VISIBLE[j])
                        break
                    }
                }
                at += 3.0
                g = next
            }
        }
        return best?.let { SkyEvent(SkyEventKind.CONJUNCTION, msOf(it.first), it.second, it.third) }
    }

    // ── First and last appearances ────────────────────────────────────────────

    /**
     * Whether [key] can be picked out in the twilight of the day starting at [dayStart].
     *
     * The traditional test, the *arcus visionis*: at the moment the planet stands on the horizon the
     * Sun must be deep enough below it. Bright Venus needs under 6°, faint Mars over 14°. The depths
     * are Schoch's. Real dates move by a few days with the haze and the observer's eyes.
     */
    private fun seenInTwilight(key: String, dayStart: Double, geo: DoubleArray, morning: Boolean, arc: Double): Boolean {
        val at = riseOrSet(key, dayStart, geo, rise = morning) ?: return false
        val sun = lonSpeed("sun", at).first
        // West of the Sun it rises before it; east of the Sun it sets after it.
        val west = wrap180(lonSpeed(key, at).first - sun) < 0
        if (west != morning) return false
        return body("sun", at, geo).altitude <= -arc
    }

    /** The appearance or disappearance within a couple of days of [dayStart], if there is one. */
    private fun appearanceAround(key: String, dayStart: Double, geo: DoubleArray): SkyEvent? {
        if (dist(lonSpeed(key, dayStart).first, lonSpeed("sun", dayStart).first) > MAX_TWILIGHT_ELONGATION) return null
        for (test in TESTS) {
            val arc = test.arcs[key] ?: continue
            // A first sighting is news on the day and just after it; a last one, just before it.
            val days = if (test.isFirst) (-APPEARANCE_DAYS..0) else (0..APPEARANCE_DAYS)
            for (d in days) appearanceOn(key, dayStart + d, geo, test, arc)?.let { return it }
        }
        return null
    }

    private fun appearanceOn(key: String, day: Double, geo: DoubleArray, test: Test, arc: Double): SkyEvent? {
        if (!seenInTwilight(key, day, geo, test.morning, arc)) return null
        val other = if (test.isFirst) day - 1 else day + 1
        if (seenInTwilight(key, other, geo, test.morning, arc)) return null
        val at = riseOrSet(key, day, geo, rise = test.morning) ?: return null
        return SkyEvent(test.kind, msOf(at), key, signIndex = signOf(key, at))
    }

    private fun nextAppearance(key: String, fromDay: Double, geo: DoubleArray): SkyEvent? {
        var best: SkyEvent? = null
        for (test in TESTS) {
            val arc = test.arcs[key] ?: continue
            var day = fromDay + 1
            var seen = seenInTwilight(key, day, geo, test.morning, arc)
            while (day < fromDay + HORIZON_DAYS) {
                if (best != null && msOf(day) > best.peakMs) break
                val elongation = dist(lonSpeed(key, day + APPEARANCE_STEP).first, lonSpeed("sun", day + APPEARANCE_STEP).first)
                // Far from the Sun nothing can change; skip the costly rise and set searches.
                val next = if (elongation > MAX_TWILIGHT_ELONGATION) {
                    val west = wrap180(lonSpeed(key, day).first - lonSpeed("sun", day).first) < 0
                    west == test.morning
                } else seenInTwilight(key, day + APPEARANCE_STEP, geo, test.morning, arc)
                val wanted = if (test.isFirst) !seen && next else seen && !next
                if (wanted) {
                    val hit = (0..APPEARANCE_STEP.toInt()).firstNotNullOfOrNull { appearanceOn(key, day + it, geo, test, arc) }
                    if (hit != null) { if (best == null || hit.peakMs < best.peakMs) best = hit; break }
                }
                day += APPEARANCE_STEP
                seen = next
            }
        }
        return best
    }

    private class Test(val kind: SkyEventKind, val morning: Boolean, val isFirst: Boolean, val arcs: Map<String, Double>)

    // ── Ephemeris access ──────────────────────────────────────────────────────

    private fun lonSpeed(key: String, jd: Double): Pair<Double, Double> {
        val xx = DoubleArray(6)
        val rc = synchronized(lock) { swe.swe_calc_ut(jd, IDS.getValue(key), FLAGS or SweConst.SEFLG_SPEED, xx, StringBuffer()) }
        check(rc >= 0) { "No position for $key at $jd" }
        return norm(xx[0]) to xx[3]
    }

    private fun signOf(key: String, jd: Double) = (lonSpeed(key, jd).first / 30).toInt().coerceIn(0, 11)

    private fun body(key: String, jd: Double, geo: DoubleArray): SkyBody {
        val xx = DoubleArray(6)
        synchronized(lock) { swe.swe_calc_ut(jd, IDS.getValue(key), FLAGS or SweConst.SEFLG_SPEED, xx, StringBuffer()) }
        val hor = DoubleArray(3)
        synchronized(lock) { swe.swe_azalt(jd, SweConst.SE_ECL2HOR, geo, 1013.25, 10.0, doubleArrayOf(xx[0], xx[1], xx[2]), hor) }
        return SkyBody(key, norm(hor[0] + 180.0), hor[2], norm(xx[0]), xx[3])   // Swiss Eph counts from south
    }

    /** Null near the poles, where a body may not rise or set at all. */
    private fun riseOrSet(key: String, from: Double, geo: DoubleArray, rise: Boolean): Double? {
        val out = DblObj()
        val which = if (rise) SweConst.SE_CALC_RISE else SweConst.SE_CALC_SET
        val rc = synchronized(lock) { swe.swe_rise_trans(from, IDS.getValue(key), null, FLAGS, which, geo, 1013.25, 10.0, out, StringBuffer()) }
        return if (rc < 0 || out.`val` <= 0) null else out.`val`
    }

    private fun bisect(lo: Double, hi: Double, f: (Double) -> Double): Double {
        var a = lo
        var b = hi
        val fa = f(a)
        while (b - a > 1.0 / 1440.0) {
            val mid = (a + b) / 2
            if ((f(mid) < 0) == (fa < 0)) a = mid else b = mid
        }
        return (a + b) / 2
    }

    companion object {
        private const val FLAGS = SweConst.SEFLG_SWIEPH
        private const val EVENT_HALF_DAY = 0.6
        private const val STATION_DAYS = 2.0
        private const val APPEARANCE_DAYS = 3
        private const val APPEARANCE_STEP = 5.0
        private const val MAX_TWILIGHT_ELONGATION = 40.0
        private const val HORIZON_DAYS = 400.0
        private const val SYNODIC_RATE = 12.1907

        /** The planets the naked eye sees, the ones a sky scene can honestly show. */
        val VISIBLE = listOf("mercury", "venus", "mars", "jupiter", "saturn")
        private val STATIONING = VISIBLE + listOf("uranus", "neptune", "pluto")

        private val IDS = mapOf(
            "sun" to SweConst.SE_SUN, "moon" to SweConst.SE_MOON, "mercury" to SweConst.SE_MERCURY,
            "venus" to SweConst.SE_VENUS, "mars" to SweConst.SE_MARS, "jupiter" to SweConst.SE_JUPITER,
            "saturn" to SweConst.SE_SATURN, "uranus" to SweConst.SE_URANUS,
            "neptune" to SweConst.SE_NEPTUNE, "pluto" to SweConst.SE_PLUTO,
        )

        // Mars, Jupiter and Saturn come out of the Sun's light only at dawn and enter it only at dusk.
        private val TESTS = listOf(
            Test(SkyEventKind.MORNING_FIRST, morning = true, isFirst = true,
                mapOf("mercury" to 13.0, "venus" to 5.7, "mars" to 14.5, "jupiter" to 9.3, "saturn" to 13.0)),
            Test(SkyEventKind.EVENING_LAST, morning = false, isFirst = false,
                mapOf("mercury" to 11.0, "venus" to 5.2, "mars" to 13.2, "jupiter" to 7.4, "saturn" to 10.0)),
            Test(SkyEventKind.EVENING_FIRST, morning = false, isFirst = true,
                mapOf("mercury" to 10.5, "venus" to 6.0)),
            Test(SkyEventKind.MORNING_LAST, morning = true, isFirst = false,
                mapOf("mercury" to 9.5, "venus" to 6.0)),
        )

        fun jdOf(ms: Long): Double = 2440587.5 + ms / 86_400_000.0
        fun msOf(jd: Double): Long = Math.round((jd - 2440587.5) * 86_400_000.0)

        private fun norm(a: Double): Double = ((a % 360.0) + 360.0) % 360.0
        private fun wrap180(a: Double): Double = norm(a + 180.0) - 180.0
        private fun dist(a: Double, b: Double): Double = abs(wrap180(a - b))
    }
}
