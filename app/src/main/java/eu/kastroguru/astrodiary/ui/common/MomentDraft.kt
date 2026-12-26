package eu.kastroguru.astrodiary.ui.common

import android.os.Bundle

/**
 * The moment and the place a chart or event form is working on.
 *
 * The bottom tabs take a screen apart when it is left and build a new one when it is opened again,
 * and Android does the same after closing the app in the background. Text fields restore themselves;
 * these values only stand on buttons and labels, so until 1.9 they were gone: a date chosen on the
 * wheels came back as 1 January 1990, without a word about it.
 */
class MomentDraft {

    /** True once the starting values are in, so a rebuilt form does not load them over what was entered. */
    var filled = false

    var year = 1990
    var month = 1
    var day = 1
    var hour = 12
    var minute = 0
    var latitude = Double.NaN
    var longitude = Double.NaN
    var timezoneId = ""
    /** What the coordinates were found for, to notice when the city is rewritten afterwards. */
    var placeCity = ""
    var placeCountry = ""

    val hasPlace: Boolean get() = !latitude.isNaN() && !longitude.isNaN()
    val dateLabel: String get() = "%04d-%02d-%02d".format(year, month, day)
    val timeLabel: String get() = "%02d:%02d".format(hour, minute)

    fun setMoment(year: Int, month: Int, day: Int, hour: Int, minute: Int) {
        this.year = year; this.month = month; this.day = day
        this.hour = hour; this.minute = minute
    }

    fun setPlace(latitude: Double, longitude: Double, timezoneId: String, city: String, country: String) {
        this.latitude = latitude; this.longitude = longitude; this.timezoneId = timezoneId
        placeCity = city; placeCountry = country
    }

    /** Whether the coordinates still belong to [city]. A name or a country written or cleared later changes nothing. */
    fun placeFits(city: String, country: String): Boolean =
        city.isBlank() || placeCity.isBlank() || city.equals(placeCity, ignoreCase = true) &&
            (country.isBlank() || placeCountry.isBlank() || country.equals(placeCountry, ignoreCase = true))

    fun save(out: Bundle) = out.putBundle(KEY, Bundle().apply {
        putBoolean("filled", filled)
        putIntArray("moment", intArrayOf(year, month, day, hour, minute))
        putDouble("latitude", latitude)
        putDouble("longitude", longitude)
        putString("timezone", timezoneId)
        putString("city", placeCity)
        putString("country", placeCountry)
    })

    fun restore(saved: Bundle?) {
        val from = saved?.getBundle(KEY) ?: return
        filled = from.getBoolean("filled")
        from.getIntArray("moment")?.let { (y, m, d, h, min) -> setMoment(y, m, d, h, min) }
        setPlace(
            from.getDouble("latitude", Double.NaN), from.getDouble("longitude", Double.NaN),
            from.getString("timezone", ""), from.getString("city", ""), from.getString("country", ""),
        )
    }

    private companion object { const val KEY = "moment_draft" }
}
