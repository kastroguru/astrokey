package eu.kastroguru.astrodiary.ui.now

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.domain.model.Planet
import eu.kastroguru.astrodiary.domain.model.ZodiacSign
import eu.kastroguru.astrodiary.domain.sky.EclipseType
import eu.kastroguru.astrodiary.domain.sky.SkyEvent
import eu.kastroguru.astrodiary.domain.sky.SkyEventKind
import eu.kastroguru.astrodiary.domain.sky.SkyEventTexts
import eu.kastroguru.astrodiary.domain.sky.SkyMoment
import eu.kastroguru.astrodiary.ui.chart.localizedName
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** The words for what the sky is doing, in the app's language and the place's own time. */
internal class SkyWords(private val context: Context, private val city: String, private val zone: TimeZone) {

    fun headline(sky: SkyMoment): String {
        sky.events.firstOrNull()?.let { return title(it) }
        val alt = sky.sun.altitude
        // Before the meridian the Sun is east of it, whichever hemisphere one stands in.
        val morning = sky.sun.azimuth < 180
        return context.getString(when {
            alt < -12 -> R.string.sky_night
            alt < -1 -> if (morning) R.string.sky_dawn else R.string.sky_dusk
            alt < 5 -> if (morning) R.string.sky_sunrise else R.string.sky_sunset
            else -> R.string.sky_day
        })
    }

    fun sunTimes(sky: SkyMoment): String {
        val up = sky.sunriseMs
        val down = sky.sunsetMs
        return when {
            up != null && down != null -> context.getString(R.string.sky_sun_times, format("HH:mm", up), format("HH:mm", down))
            up == null && down == null ->
                context.getString(if (sky.sun.altitude > 0) R.string.sky_polar_day else R.string.sky_polar_night)
            else -> ""
        }
    }

    fun title(e: SkyEvent): String = when (e.kind) {
        SkyEventKind.SOLAR_ECLIPSE -> context.getString(when (e.eclipseType) {
            EclipseType.TOTAL -> R.string.sky_solar_total
            EclipseType.ANNULAR -> R.string.sky_solar_annular
            else -> R.string.sky_solar_partial
        })
        SkyEventKind.LUNAR_ECLIPSE -> context.getString(when (e.eclipseType) {
            EclipseType.TOTAL -> R.string.sky_lunar_total
            EclipseType.PARTIAL -> R.string.sky_lunar_partial
            else -> R.string.sky_lunar_penumbral
        })
        SkyEventKind.MORNING_FIRST -> context.getString(R.string.sky_morning_first, body(e.bodyKey))
        SkyEventKind.MORNING_LAST -> context.getString(R.string.sky_morning_last, body(e.bodyKey))
        SkyEventKind.EVENING_FIRST -> context.getString(R.string.sky_evening_first, body(e.bodyKey))
        SkyEventKind.EVENING_LAST -> context.getString(R.string.sky_evening_last, body(e.bodyKey))
        SkyEventKind.CONJUNCTION -> context.getString(R.string.sky_conjunction, body(e.bodyKey), body(e.otherKey))
        SkyEventKind.MOON_MEETS_PLANET -> context.getString(R.string.sky_moon_meets, body(e.otherKey))
        SkyEventKind.RETROGRADE_BEGINS -> context.getString(R.string.sky_retro_begins, body(e.bodyKey), sign(e))
        SkyEventKind.RETROGRADE_ENDS -> context.getString(R.string.sky_retro_ends, body(e.bodyKey), sign(e))
        SkyEventKind.NEW_MOON -> context.getString(R.string.sky_new_moon, sign(e))
        SkyEventKind.FULL_MOON -> context.getString(R.string.sky_full_moon, sign(e))
        SkyEventKind.EQUINOX -> context.getString(R.string.sky_equinox)
        SkyEventKind.SOLSTICE -> context.getString(R.string.sky_solstice)
        SkyEventKind.SUN_ENTERS_SIGN -> context.getString(R.string.sky_ingress, sign(e))
    }

    /** "2 август 2027, 12:14" and, for an eclipse, whether it can be seen from here. */
    fun whenAndWhere(e: SkyEvent): String {
        val date = format("d MMMM yyyy, HH:mm", e.peakMs)
        val eclipse = e.kind == SkyEventKind.SOLAR_ECLIPSE || e.kind == SkyEventKind.LUNAR_ECLIPSE
        if (!eclipse) return date
        val seen = when {
            !e.visibleHere -> context.getString(R.string.sky_not_seen_here, city)
            e.kind == SkyEventKind.SOLAR_ECLIPSE ->
                context.getString(R.string.sky_seen_here, city, Math.round(e.magnitude * 100).coerceIn(1, 100).toInt())
            else -> context.getString(R.string.sky_seen_here_plain, city)
        }
        return "$date  ·  $seen"
    }

    fun text(e: SkyEvent): String {
        val both = SkyEventTexts.of(e)
        return if (AppCompatDelegate.getApplicationLocales().toLanguageTags().startsWith("bg")) both.bg else both.en
    }

    private fun body(key: String?) = Planet.values().firstOrNull { it.key == key }?.localizedName(context).orEmpty()
    private fun sign(e: SkyEvent) = e.signIndex?.let { ZodiacSign.fromId(it + 1).localizedName(context) }.orEmpty()
    private fun format(pattern: String, ms: Long) =
        SimpleDateFormat(pattern, Locale.getDefault()).apply { timeZone = zone }.format(Date(ms))
}
