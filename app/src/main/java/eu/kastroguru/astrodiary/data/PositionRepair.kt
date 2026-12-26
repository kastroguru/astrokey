package eu.kastroguru.astrodiary.data

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import dagger.hilt.android.qualifiers.ApplicationContext
import eu.kastroguru.astrodiary.data.db.AppDatabase
import eu.kastroguru.astrodiary.data.db.dao.BirthDataDao
import eu.kastroguru.astrodiary.data.db.dao.HistoryEventDao
import eu.kastroguru.astrodiary.data.db.entity.BirthDataEntity
import eu.kastroguru.astrodiary.data.db.entity.HistoryEventEntity
import eu.kastroguru.astrodiary.domain.calculator.AstroCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

/**
 * Corrects what charts and events saved by older versions carry in their rows. Positions and houses
 * are stored, so a corrected calculation reaches only new charts.
 *
 * **Chiron and the lunar node, up to 1.7.** Those versions shipped without the asteroid ephemeris.
 * Chiron came from an approximate orbit, typically a degree out and up to 7.7° for older births. Its
 * failure also left the library in its built-in approximation for whatever was calculated next, and
 * that was the node: up to 0.015° out. That is nothing in a chart wheel, but an arrow of Human Design
 * turns every 0.078°, so about one saved chart in thirty showed the wrong one.
 *
 * **Houses, up to 1.8.** A row was stored in the house system chosen at that moment, and its cusps 1
 * and 10 were taken for the Ascendant and the Midheaven, which they are not in Whole Sign or Equal.
 * Every row is brought to [AstroCalculator.STORED_HOUSE_SYSTEM], where they are.
 *
 * Nothing the user typed is touched, and a row that is already right is left alone, so running it
 * again changes nothing.
 *
 * Runs once after the update, and after every import, because a backup made by an older version
 * carries the old positions with it.
 */
@Singleton
class PositionRepair @Inject constructor(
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
            Log.e("PositionRepair", "Not repaired, will retry on the next start", e)
        }
    }

    suspend fun run() = withContext(Dispatchers.IO) {
        db.withTransaction {
            for (c in charts.getAllOnce()) {
                val jd = calculator.julianDay(c.yearUtc, c.monthUtc, c.dayUtc, c.hourUtc + c.minutesUtc / 60.0)
                val cusps = calculator.houses(c.yearUtc, c.monthUtc, c.dayUtc, c.hourUtc, c.minutesUtc,
                    c.latitude, c.longitude, AstroCalculator.STORED_HOUSE_SYSTEM).cusps
                var fixed = c.inHouses(cusps)
                correct("chiron", c.chironD, jd, cusps)?.let {
                    fixed = fixed.copy(chironD = it.lon, chironS = it.sign, chironDeg = it.degree,
                        chironM = it.minute, chironH = it.house)
                }
                correct("rahu", c.rahuD, jd, cusps)?.let {
                    fixed = fixed.copy(rahuD = it.lon, rahuS = it.sign, rahuDeg = it.degree,
                        rahuM = it.minute, rahuH = it.house)
                }
                if (fixed != c) charts.update(fixed)
            }
            for (e in events.getAllOnce()) {
                val jd = calculator.julianDay(e.yearUtc, e.monthUtc, e.dayUtc, e.hourUtc + e.minutesUtc / 60.0)
                val cusps = calculator.houses(e.yearUtc, e.monthUtc, e.dayUtc, e.hourUtc, e.minutesUtc,
                    e.latitude, e.longitude, AstroCalculator.STORED_HOUSE_SYSTEM).cusps
                var fixed = e.inHouses(cusps)
                correct("chiron", e.chironD, jd, cusps)?.let {
                    fixed = fixed.copy(chironD = it.lon, chironS = it.sign, chironDeg = it.degree,
                        chironM = it.minute, chironH = it.house)
                }
                correct("rahu", e.rahuD, jd, cusps)?.let {
                    fixed = fixed.copy(rahuD = it.lon, rahuS = it.sign, rahuDeg = it.degree,
                        rahuM = it.minute, rahuH = it.house)
                }
                if (fixed != e) events.update(fixed)
            }
        }
    }

    private fun correct(body: String, stored: Double, jd: Double, cusps: List<Double>): Position? {
        val lon = calculator.longitudeAt(body, jd) ?: return null
        return if (isOff(stored, lon)) Position.of(lon, cusps) else null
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

    companion object {
        /** A new correction needs a new name here, or phones that ran the last one never see it. */
        private const val DONE = "chiron_node_and_houses"

        /** Far below the 0.026° of the finest Human Design step, far above rounding. */
        private const val TOLERANCE_DEG = 0.00001

        fun isOff(stored: Double, exact: Double): Boolean =
            abs(exact - stored).let { minOf(it, 360.0 - it) } >= TOLERANCE_DEG
    }
}

/** The same row with its cusps, and the house of every body, in another house system. */
internal fun BirthDataEntity.inHouses(cusps: List<Double>): BirthDataEntity {
    fun house(longitude: Double) = AstroCalculator.planetHouse(longitude, cusps)
    return copy(
        sunH = house(sunD), moonH = house(moonD), mercuryH = house(mercuryD),
        venusH = house(venusD), marsH = house(marsD), jupiterH = house(jupiterD),
        saturnH = house(saturnD), uranusH = house(uranusD), neptuneH = house(neptuneD),
        plutoH = house(plutoD), chironH = house(chironD), rahuH = house(rahuD),
        lilithH = house(lilithD),
        cusp1 = cusps[0], cusp2 = cusps[1], cusp3 = cusps[2], cusp4 = cusps[3],
        cusp5 = cusps[4], cusp6 = cusps[5], cusp7 = cusps[6], cusp8 = cusps[7],
        cusp9 = cusps[8], cusp10 = cusps[9], cusp11 = cusps[10], cusp12 = cusps[11],
    )
}

/** The same row with its cusps, and the house of every body, in another house system. */
internal fun HistoryEventEntity.inHouses(cusps: List<Double>): HistoryEventEntity {
    fun house(longitude: Double) = AstroCalculator.planetHouse(longitude, cusps)
    return copy(
        sunH = house(sunD), moonH = house(moonD), mercuryH = house(mercuryD),
        venusH = house(venusD), marsH = house(marsD), jupiterH = house(jupiterD),
        saturnH = house(saturnD), uranusH = house(uranusD), neptuneH = house(neptuneD),
        plutoH = house(plutoD), chironH = house(chironD), rahuH = house(rahuD),
        lilithH = house(lilithD),
        cusp1 = cusps[0], cusp2 = cusps[1], cusp3 = cusps[2], cusp4 = cusps[3],
        cusp5 = cusps[4], cusp6 = cusps[5], cusp7 = cusps[6], cusp8 = cusps[7],
        cusp9 = cusps[8], cusp10 = cusps[9], cusp11 = cusps[10], cusp12 = cusps[11],
    )
}
