package eu.kastroguru.astrodiary.ui.export

import android.content.Context
import android.graphics.Picture
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.data.db.entity.BirthDataEntity
import eu.kastroguru.astrodiary.ui.reading.TransitWords
import eu.kastroguru.astrodiary.ui.transit.TransitAspect

/** Transits on paper: the picture, the list from the strongest to the weakest, and what each one means. */
object TransitExport {

    fun doc(ctx: Context, person: BirthDataEntity, title: String, date: String, picture: Picture?, aspects: List<TransitAspect>): ExportDoc {
        val ranked = aspects.sortedBy { it.orb }
        return ExportDoc(
            title = person.name,
            subtitle = "$title  ·  $date",
            fileName = ExportSheet.fileName(person.name, title, date.substringBefore(",")),
            picture = picture,
            facts = ranked.map { TransitWords.heading(ctx, it) to strength(ctx, it) },
            sections = listOfNotNull(ExportSection(ctx.getString(R.string.export_ranked), null, ranked.mapNotNull { a ->
                if (!a.directedLon.isNaN()) return@mapNotNull null   // written for transits; a direction lasts for years
                val text = TransitWords.body(a.transitPlanet, a.natalPlanet, a.exactDegree) ?: return@mapNotNull null
                TransitWords.heading(ctx, a) + "  ·  " + strength(ctx, a) to text
            }).takeIf { it.items.isNotEmpty() }),
        )
    }

    private fun strength(ctx: Context, a: TransitAspect) =
        (a.perfectionLabel ?: ctx.getString(R.string.orb_format, "%.1f".format(a.orb))) + ", " + TransitWords.phase(ctx, a)
}
