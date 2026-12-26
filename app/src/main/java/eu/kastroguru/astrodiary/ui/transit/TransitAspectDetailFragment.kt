package eu.kastroguru.astrodiary.ui.transit

import eu.kastroguru.astrodiary.data.longDatePattern
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dagger.hilt.android.AndroidEntryPoint
import eu.kastroguru.astrodiary.ui.reading.TransitWords
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.databinding.FragmentTransitAspectDetailBinding
import eu.kastroguru.astrodiary.domain.calculator.TransitTimeline
import eu.kastroguru.astrodiary.domain.humandesign.TransitInterpretations
import eu.kastroguru.astrodiary.domain.model.Planet
import eu.kastroguru.astrodiary.domain.model.ZodiacSign
import eu.kastroguru.astrodiary.ui.chart.localizedName
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import eu.kastroguru.astrodiary.ui.events.EventAspectPhrase
import java.util.Locale
import eu.kastroguru.astrodiary.ui.chart.withSignBadges

@AndroidEntryPoint
class TransitAspectDetailFragment : Fragment() {

    private var _binding: FragmentTransitAspectDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TransitAspectDetailViewModel by viewModels()

    private var isPd = false
    private var aspectDeg = -1
    private var transitMs = 0L
    private var directedLon = Double.NaN   // primary directions: the promissor's directed longitude

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTransitAspectDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val natalKey   = arguments?.getString("natalPlanetKey")   ?: return
        val transitKey = arguments?.getString("transitPlanetKey") ?: return
        val natalId    = arguments?.getLong("natalDataId")        ?: return
        transitMs = arguments?.getLong("transitMs") ?: return
        isPd = arguments?.getBoolean("isPd") ?: false
        directedLon = (arguments?.getFloat("directedLon") ?: -1f).toDouble().let { if (it < 0) Double.NaN else it }

        aspectDeg = arguments?.getInt("aspectDeg") ?: -1
        viewModel.load(natalId, transitMs, natalKey, transitKey, aspectDeg, isPd, directedLon)

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    if (state.isLoading || state.natal == null || state.transit == null) return@collect
                    updateUI(state)
                }
            }
        }
    }

    private fun updateUI(state: FocusAspectState) {
        val natal   = state.natal!!
        val transit = state.transit!!

        // ── Build natal planet absolute-degree map ────────────────────────────
        val natalAbs = mapOf(
            "sun" to natal.sunD, "moon" to natal.moonD, "mercury" to natal.mercuryD,
            "venus" to natal.venusD, "mars" to natal.marsD, "jupiter" to natal.jupiterD,
            "saturn" to natal.saturnD, "uranus" to natal.uranusD, "neptune" to natal.neptuneD,
            "pluto" to natal.plutoD, "chiron" to natal.chironD, "rahu" to natal.rahuD,
            "lilith" to natal.lilithD
        ) + listOfNotNull(natalAngle(state)?.let { state.focusNatalKey to it })
        // In primary-directions mode the outer point is the promissor's DIRECTED position
        // (not its transit position): show only that point so the wheel reflects the direction.
        val transitAbs = if (isPd && !directedLon.isNaN())
            mapOf(state.focusTransitKey to directedLon)
        else transit.planets.mapValues { it.value.absoluteDegree }

        // ── Wire wheel view ───────────────────────────────────────────────────
        binding.focusWheelView.apply {
            focusNatalKey   = state.focusNatalKey
            focusTransitKey = state.focusTransitKey
            natalRulerKey   = state.natalRulerKey
            transitRulerKey = state.transitRulerKey
            natalHouses     = state.natalHouses
            this.natalAbs   = natalAbs
            this.transitAbs = transitAbs
        }

        // ── Title: "♅ Уран → ♂ Марс" ─────────────────────────────────────────
        val nPlanet = Planet.values().find { it.key == state.focusNatalKey }
        val natalName = EventAspectPhrase.pointName(requireContext(), state.focusNatalKey)
        val tPlanet = Planet.values().find { it.key == state.focusTransitKey }
        binding.tvPlanetTitle.text = "${tPlanet?.glyph ?: state.focusTransitKey} → ${nPlanet?.glyph ?: natalName}"

        val nNatalPos  = natalAbs[state.focusNatalKey]
        val tTransPos  = transitAbs[state.focusTransitKey]
        val nSignLabel = if (nNatalPos != null) {
            val s = ZodiacSign.fromId(((nNatalPos / 30.0).toInt() % 12) + 1)
            "${s.symbol} ${s.localizedName(requireContext())}"
        } else ""
        val tSignLabel = if (tTransPos != null) {
            val s = ZodiacSign.fromId(((tTransPos / 30.0).toInt() % 12) + 1)
            "${s.symbol} ${s.localizedName(requireContext())}"
        } else ""
        binding.tvAspectDetail.text = withSignBadges(
            "${tPlanet?.localizedName(requireContext()) ?: state.focusTransitKey} $tSignLabel  ✦  ${natal.name}: ${natalName} $nSignLabel")

        // ── Legend ────────────────────────────────────────────────────────────
        binding.tvLegendNatal.text   = getString(R.string.legend_natal_aspects, natalName)
        binding.tvLegendTransit.text = getString(
            if (isPd) R.string.legend_directed_aspects else R.string.legend_transit_aspects,
            tPlanet?.localizedName(requireContext()) ?: state.focusTransitKey)
        binding.tvLegendCross.text   = getString(R.string.legend_cross_aspect)

        renderTiming(state)

        // ── Interpretation ────────────────────────────────────────────────────
        // Written for transits, which last days or months; a primary direction works over years.
        val interp = if (isPd) null else TransitWords.body(state.focusTransitKey, state.focusNatalKey, aspectDeg)
        if (interp != null) {
            binding.tvInterpretation.visibility = View.VISIBLE
            binding.tvInterpretation.text = interp
        } else {
            binding.tvInterpretation.visibility = View.GONE
        }
    }

    /** Directions reach the angles too; those are not among the planets of the chart. */
    private fun natalAngle(state: FocusAspectState): Double? = state.natalHouses?.run {
        when (state.focusNatalKey) {
            "asc" -> ascendant
            "desc" -> descendant
            "mc" -> midheaven
            "ic" -> imumCoeli
            else -> null
        }
    }

    /**
     * A transit is a stretch of time, not a moment: it drifts into orb, perfects — sometimes three
     * times, when the planet turns retrograde over the same degree — and fades.
     */
    private fun renderTiming(state: FocusAspectState) {
        val passage = state.passage
        if (passage == null) {
            // Scanning an outer planet's whole retrograde loop takes a few seconds — say so rather
            // than letting the card pop in unannounced. Once the scan is done with nothing to show
            // (an ephemeris that cannot place the body), drop the card instead of waiting forever.
            val working = !isPd && aspectDeg >= 0 && !state.timingDone
            binding.cardWindow.visibility = if (working) View.VISIBLE else View.GONE
            binding.tvWindowRange.text = if (working) getString(R.string.aspect_window_calculating) else ""
            binding.tvWindowExact.text = ""
            binding.tvWindowNote.visibility = View.GONE
            binding.tvWindowOrb.visibility = View.GONE
            binding.tvWindowPeriods.visibility = View.GONE
            setGraphVisible(false)
            return
        }
        binding.cardWindow.visibility = View.VISIBLE
        // The Moon is through an aspect within hours, so for it the day alone says nothing.
        val hours = passage.enterMs != null && passage.exitMs != null &&
            passage.exitMs - passage.enterMs < 3 * 86_400_000L
        val fmt = SimpleDateFormat(if (hours) longDatePattern(year = false) + ", HH:mm" else longDatePattern(), Locale.getDefault())
        fun date(ms: Long) = fmt.format(Date(ms))

        binding.tvWindowRange.text = when {
            passage.enterMs != null && passage.exitMs != null ->
                getString(R.string.aspect_window_range, date(passage.enterMs), date(passage.exitMs))
            passage.exitMs != null  -> getString(R.string.aspect_window_until, date(passage.exitMs))
            passage.enterMs != null -> getString(R.string.aspect_window_from, date(passage.enterMs))
            else -> getString(R.string.aspect_window_long)
        }
        binding.tvWindowExact.text = when (passage.exactMs.size) {
            0 -> getString(R.string.aspect_exact_none)
            1 -> getString(R.string.aspect_exact_one, date(passage.exactMs[0]))
            else -> getString(
                R.string.aspect_exact_many,
                passage.exactMs.size,
                passage.exactMs.joinToString("  ·  ") { date(it) }
            )
        }
        binding.tvWindowNote.visibility = if (passage.isRepeating) View.VISIBLE else View.GONE

        binding.tvWindowOrb.visibility = View.VISIBLE
        binding.tvWindowOrb.text = getString(R.string.aspect_window_orb, passage.orbDeg.toInt())

        // With several spells the two lines above describe only the current one; list them all.
        val several = passage.stretches.size > 1
        binding.tvWindowPeriods.visibility = if (several) View.VISIBLE else View.GONE
        if (several) binding.tvWindowPeriods.text = passage.stretches.withIndex().joinToString("\n") { (i, st) ->
            val from = st.enterMs?.let(::date) ?: "…"
            val to = st.exitMs?.let(::date) ?: "…"
            val period = getString(R.string.aspect_period, i + 1, from, to)
            if (st.exactMs.isEmpty()) period
            else period + getString(R.string.aspect_period_exact, st.exactMs.joinToString(", ") { date(it) })
        }

        val hasCurve = passage.curve.any { it.strength > 0.0 }
        setGraphVisible(hasCurve)
        if (hasCurve) {
            binding.aspectStrength.data = AspectStrengthView.Data(
                curve = passage.curve,
                stretches = passage.stretches,
                nowMs = transitMs,
            )
        }
    }

    private fun setGraphVisible(visible: Boolean) {
        val v = if (visible) View.VISIBLE else View.GONE
        binding.tvGraphTitle.visibility = v
        binding.aspectStrength.visibility = v
        binding.tvGraphCaption.visibility = v
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
