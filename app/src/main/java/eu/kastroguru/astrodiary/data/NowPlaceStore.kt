package eu.kastroguru.astrodiary.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** The place picked last on the Now screen. The home-screen widget shows the sky over the same one. */
@Singleton
class NowPlaceStore @Inject constructor(@ApplicationContext context: Context) {

    data class Place(val city: String, val country: String, val latitude: Double, val longitude: Double, val timezoneId: String)

    private val prefs = context.getSharedPreferences("now_settings", Context.MODE_PRIVATE)

    var place: Place
        get() = Place(
            city = prefs.getString("city", null) ?: "Sofia",
            country = prefs.getString("country", null) ?: "Bulgaria",
            latitude = prefs.getFloat("lat", 42.6977f).toDouble(),
            longitude = prefs.getFloat("lon", 23.3219f).toDouble(),
            timezoneId = prefs.getString("tz", null) ?: "Europe/Sofia",
        )
        set(p) = prefs.edit()
            .putString("city", p.city).putString("country", p.country)
            .putFloat("lat", p.latitude.toFloat()).putFloat("lon", p.longitude.toFloat())
            .putString("tz", p.timezoneId).apply()
}
