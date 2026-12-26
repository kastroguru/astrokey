package eu.kastroguru.astrodiary.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.util.Log
import android.util.TypedValue
import android.widget.RemoteViews
import dagger.hilt.android.AndroidEntryPoint
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.data.NowPlaceStore
import eu.kastroguru.astrodiary.domain.calculator.AstroCalculator
import eu.kastroguru.astrodiary.domain.model.AstroData
import eu.kastroguru.astrodiary.domain.model.Planet
import eu.kastroguru.astrodiary.domain.model.ZodiacSign
import eu.kastroguru.astrodiary.ui.chart.SignCell
import eu.kastroguru.astrodiary.ui.chart.localizedName
import eu.kastroguru.astrodiary.ui.chart.signCellBitmaps
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject

/**
 * The sky over the place of the Now screen, on the home screen. Android renews it once an hour and the
 * app whenever it is left, so a new place or language shows at once.
 */
@AndroidEntryPoint
class PlanetsNowWidget : AppWidgetProvider() {

    @Inject lateinit var places: NowPlaceStore

    /** Lazy, because making it for the first time copies the ephemeris files. */
    @Inject lateinit var calculator: dagger.Lazy<AstroCalculator>

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                manager.updateAppWidget(appWidgetIds, views(context.applicationContext))
            } catch (e: Exception) {
                Log.w("PlanetsNowWidget", "Not renewed, it keeps showing the hour before", e)
            } finally {
                pending.finish()
            }
        }
    }

    private fun views(context: Context): RemoteViews {
        val place = places.place
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        val sky = calculator.get().calculate(
            utc.get(Calendar.YEAR), utc.get(Calendar.MONTH) + 1, utc.get(Calendar.DAY_OF_MONTH),
            utc.get(Calendar.HOUR_OF_DAY) + utc.get(Calendar.MINUTE) / 60.0,
            place.latitude, place.longitude,
        )
        val there = Calendar.getInstance(TimeZone.getTimeZone(place.timezoneId)).apply { time = utc.time }

        return RemoteViews(context.packageName, R.layout.widget_planets_now).apply {
            setTextViewText(R.id.widget_title, context.getString(R.string.widget_title))
            setTextViewText(R.id.widget_time, "%02d:%02d · %s".format(there.get(Calendar.HOUR_OF_DAY), there.get(Calendar.MINUTE), place.city))

            // Pictures, because the text of a widget cannot carry our sign badge
            val shown = positions(sky)
            val size = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 24f, context.resources.displayMetrics)
            val pictures = signCellBitmaps(shown.map { (body, sign, degree) -> SignCell(body?.glyph ?: "↑", sign, "$degree°", color(body)) }, size)
            shown.forEachIndexed { i, (body, sign, degree) ->
                setImageViewBitmap(CELLS[i], pictures[i])
                val name = body?.localizedName(context) ?: context.getString(R.string.point_asc)
                setContentDescription(CELLS[i], "$name, ${sign.localizedName(context)} $degree°")
            }

            // As from its icon: the app comes back where it was left
            context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
                setOnClickPendingIntent(
                    android.R.id.background,
                    PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE),
                )
            }
        }
    }

    private fun color(body: Planet?): Int = Color.parseColor(when (body) {
        Planet.SUN     -> "#FFD700"
        Planet.MOON    -> "#BBDDFF"
        Planet.MERCURY -> "#CCCCCC"
        Planet.VENUS   -> "#FF9EAD"
        Planet.MARS    -> "#E53935"
        Planet.JUPITER -> "#FF9800"
        Planet.SATURN  -> "#9090A0"
        else           -> "#4CAF50"
    })

    companion object {

        private val CELLS = intArrayOf(
            R.id.widget_sun, R.id.widget_moon, R.id.widget_mercury, R.id.widget_venus,
            R.id.widget_mars, R.id.widget_jupiter, R.id.widget_saturn, R.id.widget_asc,
        )

        /** Sign and whole degree of what the widget shows; the last one, without a body, is the Ascendant. */
        internal fun positions(sky: AstroData): List<Triple<Planet?, ZodiacSign, Int>> {
            val bodies = listOf(Planet.SUN, Planet.MOON, Planet.MERCURY, Planet.VENUS, Planet.MARS, Planet.JUPITER, Planet.SATURN)
            return bodies.map { it to sky.planets.getValue(it.key).absoluteDegree }.plus(null to sky.houses.ascendant)
                .map { (body, degree) -> Triple(body, ZodiacSign.fromDegree(degree), (degree % 30).toInt()) }
        }

        /** Renews the widgets on the home screen, if there are any. */
        fun renew(context: Context) {
            val widget = ComponentName(context, PlanetsNowWidget::class.java)
            val ids = AppWidgetManager.getInstance(context)?.getAppWidgetIds(widget) ?: return   // null on a device without widgets
            if (ids.isEmpty()) return
            context.sendBroadcast(
                Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).setComponent(widget).putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            )
        }
    }
}
