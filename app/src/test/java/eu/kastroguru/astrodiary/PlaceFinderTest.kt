package eu.kastroguru.astrodiary

import android.content.SharedPreferences
import eu.kastroguru.astrodiary.data.LocationCache
import eu.kastroguru.astrodiary.data.network.GeocodingApi
import eu.kastroguru.astrodiary.data.network.NominatimResult
import eu.kastroguru.astrodiary.data.network.PlaceFinder
import eu.kastroguru.astrodiary.ui.common.MomentDraft
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy

/**
 * Whoever once picked the wrong town was offered only that town from then on: the search answered from
 * what it remembered and never asked again.
 */
class PlaceFinderTest {

    private val bulgaria = NominatimResult("42.6977", "23.3219", "София, Столична, България")
    private val madagascar = NominatimResult("-15.35", "47.21", "Sofia, Mahajanga, Madagascar")

    private class Service(val answer: List<NominatimResult>) : GeocodingApi {
        val asked = ArrayList<String>()
        override suspend fun search(query: String, format: String, limit: Int, addressdetails: Int, languages: String): List<NominatimResult> {
            asked += query
            return answer
        }
    }

    /** SharedPreferences over a map: only the two calls the cache makes. */
    private fun prefs(stored: MutableMap<String, String> = HashMap()): SharedPreferences {
        lateinit var editor: SharedPreferences.Editor
        editor = proxy { name, args -> if (name == "putString") { stored[args[0] as String] = args[1] as String; editor } else Unit }
        return proxy { name, args -> if (name == "getString") stored[args[0] as String] else editor }
    }

    private inline fun <reified T> proxy(crossinline call: (String, Array<Any?>) -> Any?): T =
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, args ->
            call(method.name, args ?: emptyArray()).takeUnless { method.returnType == Void.TYPE }
        } as T

    @Test fun aWrongPickCanBeCorrected() = runBlocking {
        val service = Service(listOf(bulgaria, madagascar))
        val finder = PlaceFinder(service, LocationCache(prefs()))

        val first = finder.find("Sofia", "")
        assertEquals(2, first.places.size)
        assertFalse(first.remembered)
        finder.remember(first, madagascar, "Indian/Antananarivo")

        val second = finder.find("sofia ", "")
        assertTrue(second.remembered)
        assertEquals("the full name tells the two towns apart", listOf("Sofia, Mahajanga, Madagascar"), second.places.map { it.displayName })
        assertEquals("a remembered place needs no network", 1, service.asked.size)

        val again = finder.find("Sofia", "", online = true)
        assertEquals(2, again.places.size)
        finder.remember(again, bulgaria, "Europe/Sofia")
        assertEquals("София, Столична, България", finder.find("Sofia", "").places.single().displayName)
    }

    @Test fun aPlaceStoredByAnOlderVersionShowsItsCoordinates() = runBlocking {
        val finder = PlaceFinder(Service(emptyList()), LocationCache(prefs(hashMapOf("varna_" to "43.2073873|27.9166653|Europe/Sofia"))))
        val found = finder.find("Varna", "")
        assertTrue(found.remembered)
        assertEquals("Varna (43.21, 27.92)", found.places.single().displayName)
        assertEquals("43.2073873", found.places.single().lat)
    }

    @Test fun theCountryIsOptionalInTheQuestionToo() = runBlocking {
        val service = Service(emptyList())
        val finder = PlaceFinder(service, LocationCache(prefs()))
        finder.find("Ruse", "")
        finder.find("Ruse", "Bulgaria")
        assertEquals(listOf("Ruse", "Ruse, Bulgaria"), service.asked)
    }

    @Test fun aRenamedCityNoLongerFitsItsCoordinates() {
        val draft = MomentDraft().apply { setPlace(43.2, 27.9, "Europe/Sofia", "Varna", "") }
        assertTrue(draft.placeFits("varna", ""))
        assertTrue("a country written afterwards is no other place", draft.placeFits("Varna", "Bulgaria"))
        assertFalse(draft.placeFits("Sofia", ""))

        draft.setPlace(42.7, 23.3, "Europe/Sofia", "Sofia", "Bulgaria")
        assertTrue(draft.placeFits("Sofia", ""))
        assertFalse(draft.placeFits("Sofia", "Madagascar"))

        draft.setPlace(42.7, 23.3, "Europe/Sofia", "", "")
        assertTrue("an imported chart may have coordinates and no name", draft.placeFits("Sofia", ""))
    }
}
