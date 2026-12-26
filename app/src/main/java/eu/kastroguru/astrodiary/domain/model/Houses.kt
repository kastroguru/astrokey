package eu.kastroguru.astrodiary.domain.model

import kotlin.math.abs

/**
 * The twelve cusps in one house system, and the two angles of the sky.
 *
 * Never read an angle off [cusps]. It is cusp 1 or 10 in Placidus, Koch, Regiomontanus and Porphyry,
 * but in Whole Sign neither angle is a cusp and in Equal the Midheaven is not.
 */
data class Houses(val cusps: List<Double>, val ascendant: Double, val midheaven: Double) {

    val descendant: Double get() = (ascendant + 180.0) % 360.0
    val imumCoeli: Double get() = (midheaven + 180.0) % 360.0

    /** Keyed as in the aspect settings. */
    val angles: Map<String, Double> =
        linkedMapOf("asc" to ascendant, "dsc" to descendant, "mc" to midheaven, "ic" to imumCoeli)

    /** A line across a wheel: a cusp, an [angle] (by its key), or both at once. */
    data class Line(val longitude: Double, val angle: String?, val isCusp: Boolean)

    /** All that a wheel draws: the twelve cusps in order, then the angles that are none of them. */
    val lines: List<Line>

    init {
        val free = LinkedHashMap(angles)
        val twelve = cusps.map { cusp ->
            val angle = free.entries.firstOrNull { apart(it.value, cusp) < SAME_PLACE_DEG }?.key
            if (angle != null) free.remove(angle)
            Line(cusp, angle, isCusp = true)
        }
        lines = twelve + free.map { (key, longitude) -> Line(longitude, key, isCusp = false) }
    }

    /** Where the number of a house (1–12) stands: in the middle, or beside an angle that runs through it. */
    fun numberAt(house: Int): Double {
        val start = cusps[house - 1]
        val width = (cusps[house % 12] - start).mod(360.0)
        val inside = lines.filter { !it.isCusp }.map { (it.longitude - start).mod(360.0) }.filter { it < width }
        val (from, to) = (inside + listOf(0.0, width)).sorted().zipWithNext().maxByOrNull { (a, b) -> b - a }!!
        return (start + (from + to) / 2.0).mod(360.0)
    }

    private fun apart(a: Double, b: Double) = abs(a - b).mod(360.0).let { minOf(it, 360.0 - it) }

    private companion object { const val SAME_PLACE_DEG = 0.0001 }
}
