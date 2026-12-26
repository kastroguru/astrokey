package eu.kastroguru.astrodiary.data.network

import eu.kastroguru.astrodiary.data.CachedLocation
import eu.kastroguru.astrodiary.data.LocationCache
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/** What a search for [city] offers. A [remembered] place is the one chosen earlier for the same words, alone. */
data class FoundPlaces(
    val city: String,
    val country: String,
    val places: List<NominatimResult>,
    val remembered: Boolean = false,
)

/**
 * Finds a place by name for the chart form, the event form and Now: first the one chosen on this
 * phone for the same words, then OpenStreetMap.
 *
 * The remembered place must never be the last word. Until 1.9 it was: whoever once picked the wrong
 * Sofia was offered only that one from then on, with nothing on the screen to tell it apart.
 */
@Singleton
class PlaceFinder @Inject constructor(
    private val api: GeocodingApi,
    private val cache: LocationCache,
) {
    /** @param online asks the network even when a place is remembered. */
    suspend fun find(city: String, country: String, online: Boolean = false): FoundPlaces {
        val known = if (online) null else cache.get(city, country)
        return if (known != null) FoundPlaces(city, country, listOf(known.asResult(city, country)), remembered = true)
        else FoundPlaces(city, country, api.searchPlaces(placeName(city, country)))
    }

    fun remember(found: FoundPlaces, place: NominatimResult, timezoneId: String) = cache.put(
        found.city, found.country,
        CachedLocation(place.lat.toDouble(), place.lon.toDouble(), timezoneId, place.displayName),
    )

    /** An entry from before 1.9 has no full name; its coordinates are what tells two towns apart. */
    private fun CachedLocation.asResult(city: String, country: String) = NominatimResult(
        lat = lat.toString(),
        lon = lon.toString(),
        displayName = name.ifBlank { placeName(city, country) + " (%.2f, %.2f)".format(Locale.ROOT, lat, lon) },
    )
}

/** "City, Country", or the city alone: the country is optional everywhere and must leave no comma behind. */
fun placeName(city: String, country: String): String =
    listOf(city, country).filter { it.isNotBlank() }.joinToString(", ")
