package eu.kastroguru.astrodiary.ui.common

import android.view.View
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.skedgo.converter.TimezoneMapper
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.data.network.FoundPlaces
import eu.kastroguru.astrodiary.data.network.NominatimResult
import eu.kastroguru.astrodiary.data.network.placeName
import kotlin.math.roundToInt

/** The two questions about a place, the same in the chart form, the event form and Now. */
object PlacePicker {

    /** Which of the places found is meant. A remembered one comes alone, with a way to look further. */
    fun choose(root: View, found: FoundPlaces, searchAgain: () -> Unit, picked: (NominatimResult, timezoneId: String) -> Unit) {
        if (found.places.isEmpty()) {
            Snackbar.make(root, R.string.no_results_found, Snackbar.LENGTH_SHORT).show()
            return
        }
        val dialog = MaterialAlertDialogBuilder(root.context)
            .setTitle(R.string.select_location)
            .setItems(found.places.map { it.displayName }.toTypedArray()) { _, i ->
                val place = found.places[i]
                picked(place, timezoneAt(place.lat.toDouble(), place.lon.toDouble()))
            }
            .setNegativeButton(R.string.cancel, null)
        if (found.remembered) dialog.setNeutralButton(R.string.place_search_again) { _, _ -> searchAgain() }
        dialog.show()
    }

    /**
     * Asked before saving when the city was rewritten after its coordinates were found. Either may be
     * meant: another town, or the same spot under the name of a village the map does not know.
     */
    fun checkRenamed(root: View, draft: MomentDraft, city: String, country: String, searchAgain: () -> Unit, save: () -> Unit) {
        if (draft.placeFits(city, country)) return save()
        val message = root.context.getString(
            R.string.place_changed_message, placeName(draft.placeCity, draft.placeCountry), placeName(city, country),
        )
        MaterialAlertDialogBuilder(root.context)
            .setTitle(R.string.place_changed_title)
            .setMessage(message)
            .setPositiveButton(R.string.place_search_again) { _, _ -> searchAgain() }
            .setNegativeButton(R.string.place_keep) { _, _ -> save() }
            .show()
    }

    private fun timezoneAt(lat: Double, lon: Double): String =
        TimezoneMapper.latLngToTimezoneString(lat, lon).takeIf { it.isNotBlank() }
            ?: (lon / 15.0).roundToInt().let { if (it >= 0) "GMT+$it" else "GMT$it" }
}
