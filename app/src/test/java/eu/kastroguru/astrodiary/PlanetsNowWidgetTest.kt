package eu.kastroguru.astrodiary

import eu.kastroguru.astrodiary.domain.model.AstroData
import eu.kastroguru.astrodiary.domain.model.Houses
import eu.kastroguru.astrodiary.domain.model.Planet
import eu.kastroguru.astrodiary.domain.model.PlanetPosition
import eu.kastroguru.astrodiary.domain.model.ZodiacSign
import eu.kastroguru.astrodiary.widget.PlanetsNowWidget
import org.junit.Assert.assertEquals
import org.junit.Test

class PlanetsNowWidgetTest {

    /** 29°59′ is still that sign; the widget once rounded the Ascendant and could write "30°". */
    @Test
    fun degreesAreCutAsInTheRestOfTheApp() {
        val sky = AstroData(
            julianDay = 0.0, obliquity = 23.4,
            planets = Planet.values().associate { it.key to at(59.99) },
            // Whole Sign: the first cusp is not the Ascendant
            houses = Houses(List(12) { (210.0 + it * 30) % 360 }, ascendant = 239.99, midheaven = 150.0),
        )
        val shown = PlanetsNowWidget.positions(sky)
        assertEquals(8, shown.size)
        assertEquals(Triple(Planet.SUN, ZodiacSign.TAURUS, 29), shown.first())
        assertEquals(Triple(null, ZodiacSign.SCORPIO, 29), shown.last())
    }

    private fun at(degree: Double) =
        PlanetPosition(degree, (degree / 30).toInt() + 1, (degree % 30).toInt(), ((degree % 1) * 60).toInt(), house = 1)
}
