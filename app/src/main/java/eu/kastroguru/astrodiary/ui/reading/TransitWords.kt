package eu.kastroguru.astrodiary.ui.reading

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.domain.humandesign.TransitInterpretations
import eu.kastroguru.astrodiary.domain.interpretation.PlanetGrammar
import eu.kastroguru.astrodiary.domain.model.Planet
import eu.kastroguru.astrodiary.ui.chart.localizedName
import eu.kastroguru.astrodiary.ui.events.EventAspectPhrase
import eu.kastroguru.astrodiary.ui.transit.TransitAspect

/** One transit said in words — the same words on the reading screen, the aspect screen and in an export. */
object TransitWords {

    /** "Сатурн квадрат вашата Луна" — the possessive follows the gender of the body's name. */
    fun heading(ctx: Context, aspect: TransitAspect): String {
        val format = when (PlanetGrammar.of(aspect.natalPlanet)) {
            PlanetGrammar.Gender.FEMININE -> R.string.transit_reading_heading_f
            PlanetGrammar.Gender.NEUTER -> R.string.transit_reading_heading_n
            else -> R.string.transit_reading_heading_m
        }
        return ctx.getString(format, name(ctx, aspect.transitPlanet),
            EventAspectPhrase.aspectName(ctx, aspect.exactDegree).lowercase(), name(ctx, aspect.natalPlanet))
    }

    fun phase(ctx: Context, aspect: TransitAspect): String =
        ctx.getString(if (aspect.isApplying) R.string.transit_reading_building else R.string.transit_reading_fading)

    /** What the two bring up together, then how the transiting one goes about it through this aspect. */
    fun body(transit: String, natal: String, aspectDeg: Int): String? {
        val bulgarian = AppCompatDelegate.getApplicationLocales().toLanguageTags().startsWith("bg")
        val general = TransitInterpretations.getGeneral(transit, natal) ?: return null
        return listOfNotNull(general, TransitInterpretations.getByAspect(transit, aspectDeg))
            .joinToString("\n\n") { if (bulgarian) it.second else it.first }
    }

    private fun name(ctx: Context, key: String) =
        Planet.values().find { it.key == key }?.localizedName(ctx).orEmpty()
}
