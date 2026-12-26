package eu.kastroguru.astrodiary.ui.export

import android.content.Context
import android.graphics.Picture
import android.view.View
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.domain.model.AstroData
import eu.kastroguru.astrodiary.domain.model.ChartUtil
import eu.kastroguru.astrodiary.domain.model.Planet
import eu.kastroguru.astrodiary.domain.model.ZodiacSign
import eu.kastroguru.astrodiary.ui.chart.AstroChartView
import eu.kastroguru.astrodiary.ui.chart.localizedName

/** A chart as facts and as a picture, for every screen that exports one. */
object ChartFacts {

    /** "Слънце" → "Козирог 10°43′, 10 дом". */
    fun positions(ctx: Context, data: AstroData): List<Pair<String, String>> = Planet.values().mapNotNull { planet ->
        val pos = data.planets[planet.key] ?: return@mapNotNull null
        val retrograde = ChartUtil.retrogradeStatus(planet.key, pos.speed)?.let { " $it" }.orEmpty()
        planet.localizedName(ctx) to place(ctx, pos.absoluteDegree) + retrograde + ", " + ctx.getString(R.string.wheel_house, pos.house)
    }

    fun cusps(ctx: Context, data: AstroData): ExportSection = ExportSection(
        ctx.getString(R.string.house_cusps), null,
        listOf("" to (
            data.cusps.mapIndexed { i, d -> ctx.getString(R.string.wheel_house, i + 1) to d } +
                // In Whole Sign and Equal the angles are no cusps, so the twelve lines do not name them
                data.houses.lines.filter { !it.isCusp }.mapNotNull { line ->
                    when (line.angle) {
                        "asc" -> ctx.getString(R.string.point_asc) to line.longitude
                        "mc" -> ctx.getString(R.string.point_mc) to line.longitude
                        else -> null
                    }
                }
            ).joinToString("\n") { (name, longitude) -> name + " — " + place(ctx, longitude) }),
    )

    fun place(ctx: Context, absolute: Double): String {
        val degree = absolute.mod(360.0)
        val inSign = degree % 30.0
        return ZodiacSign.fromDegree(degree).localizedName(ctx) + " %d°%02d′".format(inSign.toInt(), ((inSign % 1.0) * 60).toInt())
    }

    /** The wheel for a screen that has none of its own to photograph. */
    fun wheel(ctx: Context, data: AstroData): Picture? = AstroChartView(ctx).run {
        astroData = data
        finishArrival()
        val side = View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY)
        measure(side, side)
        layout(0, 0, measuredWidth, measuredHeight)
        record()
    }
}
