package eu.kastroguru.astrodiary.domain.sky

/** A body as an observer at the chosen place sees it. */
data class SkyBody(
    val key: String,
    /** Degrees from north through east: 90 = east, 180 = south, 270 = west. */
    val azimuth: Double,
    /** Degrees above the horizon, refraction included; negative = below it. */
    val altitude: Double,
    val longitude: Double,
    val speed: Double,
)

enum class SkyEventKind {
    SOLAR_ECLIPSE, LUNAR_ECLIPSE,
    /** The planet is back in the dawn sky after weeks hidden by the Sun: the heliacal rising. */
    MORNING_FIRST,
    /** Its last dawn before it sinks into the Sun's light (Mercury and Venus only). */
    MORNING_LAST,
    /** Its first evening after passing behind the Sun (Mercury and Venus only). */
    EVENING_FIRST,
    /** The heliacal setting: last seen at dusk. */
    EVENING_LAST,
    CONJUNCTION, MOON_MEETS_PLANET,
    RETROGRADE_BEGINS, RETROGRADE_ENDS,
    NEW_MOON, FULL_MOON,
    EQUINOX, SOLSTICE, SUN_ENTERS_SIGN,
}

enum class EclipseType { TOTAL, ANNULAR, PARTIAL, PENUMBRAL }

data class SkyEvent(
    val kind: SkyEventKind,
    /** Exact moment: greatest eclipse, exact conjunction, station… */
    val peakMs: Long,
    val bodyKey: String? = null,
    val otherKey: String? = null,
    /** 0–11 for the sign the Sun enters or the event falls in. */
    val signIndex: Int? = null,
    val eclipseType: EclipseType? = null,
    /** How much of the disc is covered at the greatest phase seen from the chosen place. */
    val magnitude: Double = 0.0,
    /** For eclipses: whether any of it can be seen from the chosen place. */
    val visibleHere: Boolean = true,
)

data class SkyMoment(
    val ms: Long,
    val latitude: Double,
    val sun: SkyBody,
    val moon: SkyBody,
    val planets: List<SkyBody>,
    /** Sun→Moon elongation: 0 new, 90 first quarter, 180 full, 270 last quarter. */
    val moonPhaseDeg: Double,
    val sunriseMs: Long?,
    val sunsetMs: Long?,
    /** What is special right now, most striking first. */
    val events: List<SkyEvent>,
    /** Fraction of the Sun's diameter covered at this very moment, seen from here. */
    val solarEclipseNow: Double = 0.0,
    /** Fraction of the Moon's diameter inside the Earth's umbra at this very moment. */
    val lunarEclipseNow: Double = 0.0,
)
