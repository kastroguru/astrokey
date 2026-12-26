package eu.kastroguru.astrodiary.data

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** [name] is the full name the place was offered under; empty in entries stored before 1.9. */
data class CachedLocation(val lat: Double, val lon: Double, val timezoneId: String, val name: String = "")

/**
 * The place chosen last time for the same city and country, so that a known town needs no network.
 * Read and written through [eu.kastroguru.astrodiary.data.network.PlaceFinder].
 */
@Singleton
class LocationCache(private val prefs: SharedPreferences) {

    @Inject constructor(@ApplicationContext context: Context) :
        this(context.getSharedPreferences("location_cache", Context.MODE_PRIVATE))

    fun get(city: String, country: String): CachedLocation? {
        val parts = prefs.getString(cacheKey(city, country), null)?.split("|", limit = 4) ?: return null
        val lat = parts.getOrNull(0)?.toDoubleOrNull() ?: return null
        val lon = parts.getOrNull(1)?.toDoubleOrNull() ?: return null
        return CachedLocation(lat, lon, parts.getOrNull(2) ?: return null, parts.getOrElse(3) { "" })
    }

    fun put(city: String, country: String, place: CachedLocation) {
        prefs.edit().putString(cacheKey(city, country), with(place) { "$lat|$lon|$timezoneId|$name" }).apply()
    }

    private fun cacheKey(city: String, country: String) =
        "${city.trim().lowercase()}_${country.trim().lowercase()}"
}
