package eu.kastroguru.astrodiary.ui.now

import androidx.core.graphics.ColorUtils

/** The colours the sky takes as the Sun moves, and the ones the naked-eye planets really have. */
internal object SkyPalette {

    private class Stop(val alt: Float, val top: Int, val mid: Int, val low: Int)

    // Keyed by the Sun's altitude: astronomical night, nautical and civil twilight, the horizon, day.
    private val stops = listOf(
        Stop(-18f, 0xFF0B1030.toInt(), 0xFF171D4B.toInt(), 0xFF2B3168.toInt()),
        Stop(-12f, 0xFF131A48.toInt(), 0xFF2B3073.toInt(), 0xFF5F5190.toInt()),
        Stop(-6f, 0xFF26346F.toInt(), 0xFF67589F.toInt(), 0xFFE0948F.toInt()),
        Stop(-1f, 0xFF45629F.toInt(), 0xFFB48FBA.toInt(), 0xFFFFB27C.toInt()),
        Stop(4f, 0xFF5B90D0.toInt(), 0xFFABC3E6.toInt(), 0xFFFFDDA8.toInt()),
        Stop(14f, 0xFF539ADB.toInt(), 0xFF92C5EF.toInt(), 0xFFDCEDFA.toInt()),
        Stop(60f, 0xFF3D8ADA.toInt(), 0xFF7FBDF0.toInt(), 0xFFCFE8FB.toInt()),
    )

    /** Top, middle and horizon colours for the Sun at [alt] degrees. */
    fun at(alt: Float): IntArray {
        val first = stops.first()
        val last = stops.last()
        if (alt <= first.alt) return intArrayOf(first.top, first.mid, first.low)
        if (alt >= last.alt) return intArrayOf(last.top, last.mid, last.low)
        val i = stops.indexOfLast { it.alt <= alt }
        val a = stops[i]
        val b = stops[i + 1]
        val t = (alt - a.alt) / (b.alt - a.alt)
        return intArrayOf(
            ColorUtils.blendARGB(a.top, b.top, t),
            ColorUtils.blendARGB(a.mid, b.mid, t),
            ColorUtils.blendARGB(a.low, b.low, t),
        )
    }

    fun planet(key: String): Int = when (key) {
        "mercury" -> 0xFFD9CDBE.toInt()
        "venus" -> 0xFFFFF3C9.toInt()
        "mars" -> 0xFFFF7A4D.toInt()
        "jupiter" -> 0xFFFFDFA8.toInt()
        "saturn" -> 0xFFEBCF8E.toInt()
        "uranus" -> 0xFF9FE3E6.toInt()
        "neptune" -> 0xFF7FA6FF.toInt()
        "pluto" -> 0xFFC9A6C9.toInt()
        "moon" -> 0xFFF4F1E4.toInt()
        else -> 0xFFFFFFFF.toInt()
    }
}
