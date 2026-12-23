package eu.kastroguru.astrodiary.data

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import dagger.hilt.android.qualifiers.ApplicationContext
import eu.kastroguru.astrodiary.data.db.AppDatabase
import eu.kastroguru.astrodiary.data.db.dao.BirthDataDao
import eu.kastroguru.astrodiary.data.db.dao.HistoryEventDao
import eu.kastroguru.astrodiary.domain.calculator.AstroCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

/**
 * Corrects the Chiron stored with charts and events saved up to 1.7.
 *
 * Those versions shipped without the asteroid ephemeris, so Chiron came from an approximate orbit:
 * typically a degree out, up to 7.7° for older births, and in the wrong sign for about one date in
 * fifteen. Positions are stored with each row, so shipping the file fixes only new charts; this
 * rewrites the five Chiron columns of the existing ones. Nothing the user typed is touched, and a
 * row that is already right is left alone, so running it again changes nothing.
 *
 * Runs once after the update, and after every import, because a backup made by an older version
 * carries the old positions with it.
 */
@Singleton
class ChironRepair @Inject constructor(
    @ApplicationContext context: Context,
    private val db: AppDatabase,
    private val charts: BirthDataDao,
    private val events: HistoryEventDao,
    private val calculator: AstroCalculator,
) {
    private val prefs = context.getSharedPreferences("data_repairs", Context.MODE_PRIVATE)

    suspend fun runOnce() {
        if (prefs.getBoolean(DONE, false)) return
        try {
            run()
            prefs.edit().putBoolean(DONE, true).apply()
        } catch (e: Exception) {
            Log.e("ChironRepair", "Not repaired, will retry on the next start", e)
        }
    }

    suspend fun run() = withContext(Dispatchers.IO) {
        db.withTransaction {
            for (c in charts.getAllOnce()) {
                val fix = correct(
                    c.chironD, c.yearUtc, c.monthUtc, c.dayUtc, c.hourUtc, c.minutesUtc,
                    listOf(c.cusp1, c.cusp2, c.cusp3, c.cusp4, c.cusp5, c.cusp6,
                        c.cusp7, c.cusp8, c.cusp9, c.cusp10, c.cusp11, c.cusp12),
                ) ?: continue
                charts.update(c.copy(chironD = fix.lon, chironS = fix.sign, chironDeg = fix.degree,
                    chironM = fix.minute, chironH = fix.house))
            }
            for (e in events.getAllOnce()) {
                val fix = correct(
                    e.chironD, e.yearUtc, e.monthUtc, e.dayUtc, e.hourUtc, e.minutesUtc,
                    listOf(e.cusp1, e.cusp2, e.cusp3, e.cusp4, e.cusp5, e.cusp6,
                        e.cusp7, e.cusp8, e.cusp9, e.cusp10, e.cusp11, e.cusp12),
                ) ?: continue
                events.update(e.copy(chironD = fix.lon, chironS = fix.sign, chironDeg = fix.degree,
                    chironM = fix.minute, chironH = fix.house))
            }
        }
    }

    /** The stored cusps decide the house, so it stays in the system the row was saved with. */
    private fun correct(
        stored: Double, y: Int, m: Int, d: Int, h: Int, min: Int, cusps: List<Double>,
    ): Position? {
        val lon = calculator.longitudeAt("chiron", calculator.julianDay(y, m, d, h + min / 60.0)) ?: return null
        val off = abs(lon - stored).let { minOf(it, 360.0 - it) }
        return if (off < TOLERANCE_DEG) null else Position.of(lon, cusps)
    }

    data class Position(val lon: Double, val sign: Int, val degree: Int, val minute: Int, val house: Int) {
        companion object {
            fun of(lon: Double, cusps: List<Double>): Position {
                val inSign = lon % 30.0
                return Position(
                    lon = lon,
                    sign = (lon / 30.0).toInt().coerceIn(0, 11) + 1,
                    degree = inSign.toInt(),
                    minute = ((inSign - inSign.toInt()) * 60.0).toInt(),
                    house = AstroCalculator.planetHouse(lon, cusps),
                )
            }
        }
    }

    private companion object {
        const val DONE = "chiron_from_ephemeris"
        const val TOLERANCE_DEG = 0.001
    }
}
