package eu.kastroguru.astrodiary.ui.reading

import eu.kastroguru.astrodiary.data.longDatePattern
import android.os.Bundle
import android.view.LayoutInflater
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import eu.kastroguru.astrodiary.ui.export.TransitExport
import eu.kastroguru.astrodiary.ui.export.Exportable
import eu.kastroguru.astrodiary.ui.export.ExportDoc
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.databinding.FragmentTransitReadingBinding
import eu.kastroguru.astrodiary.domain.humandesign.TransitInterpretations
import eu.kastroguru.astrodiary.domain.interpretation.PlanetGrammar
import eu.kastroguru.astrodiary.domain.model.Planet
import eu.kastroguru.astrodiary.ui.chart.localizedName
import eu.kastroguru.astrodiary.ui.events.EventAspectPhrase
import eu.kastroguru.astrodiary.ui.transit.TransitAspect
import eu.kastroguru.astrodiary.ui.transit.TransitUiState
import eu.kastroguru.astrodiary.ui.transit.TransitViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * What is affecting the selected person right now, in words — and nothing else.
 *
 * Deliberately not the transit screen with its date stepper: someone who does not read charts has no
 * idea what moving the date means, so there is nothing to move here. Just today's active contacts,
 * strongest first, each explained. The full screen with the aspectarian is behind the wheel button
 * in the toolbar for anyone who wants it.
 */
@AndroidEntryPoint
class TransitReadingFragment : Fragment(), Exportable {

    private var _binding: FragmentTransitReadingBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TransitViewModel by viewModels()

    private var spinnerNames: List<String> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTransitReadingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { render(it) }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.startLiveRefresh()
    }

    override fun onPause() {
        super.onPause()
        viewModel.stopLiveRefresh()
    }

    private fun render(state: TransitUiState) {
        bindPersonSpinner(state)
        binding.tvToday.text = getString(
            R.string.transit_reading_today,
            SimpleDateFormat(longDatePattern(), Locale.getDefault()).format(Date())
        )

        // Primary directions are an astrologer's technique; this screen stays on transits only.
        val aspects = state.aspects.filter { it.directedLon.isNaN() }.take(MAX_SHOWN)
        binding.tvEmpty.visibility = if (aspects.isEmpty() && !state.isLoading) View.VISIBLE else View.GONE

        // The screen refreshes every minute; rebuilding would close the text someone is reading.
        val shown = state.natalData?.id to aspects.map { listOf(it.transitPlanet, it.natalPlanet, it.exactDegree, it.isApplying) }
        if (shown == shownAspects) return
        shownAspects = shown

        val box = binding.container
        box.removeAllViews()
        openBody = null
        openArrow = null
        for (aspect in aspects) {
            box.addView(card(aspect, state))
        }
    }

    private var shownAspects: Any? = null

    override fun export(): ExportDoc? {
        val state = viewModel.state.value
        val person = state.natalData ?: return null
        return TransitExport.doc(requireContext(), person, getString(R.string.pd_method_transits), state.dateLabel,
            null, state.aspects.filter { it.directedLon.isNaN() })
    }

    private fun bindPersonSpinner(state: TransitUiState) {
        if (state.allBirthData.isEmpty()) return
        val names = state.allBirthData.map { it.name }
        if (names != spinnerNames) {
            spinnerNames = names
            binding.spinnerNatal.onItemSelectedListener = null
            binding.spinnerNatal.adapter = ArrayAdapter(
                requireContext(), android.R.layout.simple_spinner_item, names
            ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
            binding.spinnerNatal.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, position: Int, id: Long) {
                    val list = viewModel.state.value.allBirthData
                    if (position in list.indices) viewModel.selectNatal(list[position])
                }
                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
        }
        val index = state.allBirthData.indexOfFirst { it.id == state.natalData?.id }
        if (index >= 0 && binding.spinnerNatal.selectedItemPosition != index) {
            binding.spinnerNatal.setSelection(index)
        }
    }

    /** The one open body, so eight long readings cannot stack into a wall of text. */
    private var openBody: View? = null
    private var openArrow: TextView? = null

    /**
     * A heading that opens its reading when tapped: "Сатурн квадрат вашата Луна · набира сила".
     * The dates line inside the opened text is what navigates on — tapping the heading only opens
     * and closes, so a tap never takes you somewhere by surprise.
     */
    private fun card(aspect: TransitAspect, state: TransitUiState): View {
        val ctx = requireContext()
        val d = resources.displayMetrics.density
        val heading = TransitWords.heading(ctx, aspect)
        val phase = TransitWords.phase(ctx, aspect)
        val bodyText = TransitWords.body(aspect.transitPlanet, aspect.natalPlanet, aspect.exactDegree)
            ?: getString(R.string.transit_reading_no_text)

        val arrow = TextView(ctx).apply {
            text = "▾"
            updatePadding(left = (10 * resources.displayMetrics.density).toInt())
            setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
            textSize = 14f
        }
        val title = TextView(ctx).apply {
            text = heading
            setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val body = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            addView(TextView(ctx).apply {
                text = bodyText
                setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
                textSize = 15f
                setLineSpacing(0f, 1.15f)
                updatePadding(top = (10 * d).toInt())
            })
            addView(TextView(ctx).apply {
                text = getString(R.string.transit_reading_tap_for_dates)
                setTextColor(ContextCompat.getColor(ctx, R.color.gold))
                textSize = 13f
                updatePadding(top = (10 * d).toInt())
                isClickable = true
                setOnClickListener { openDetail(aspect, state) }
            })
        }
        return LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.bg_reading_card)
            updatePadding((14 * d).toInt(), (14 * d).toInt(), (14 * d).toInt(), (14 * d).toInt())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (10 * d).toInt() }
            isClickable = true
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(title)
                addView(arrow)
            })
            addView(TextView(ctx).apply {
                text = phase
                setTextColor(ContextCompat.getColor(ctx, R.color.gold))
                textSize = 13f
                updatePadding(top = (2 * d).toInt())
            })
            addView(body)
            setOnClickListener {
                TransitionManager.beginDelayedTransition(binding.container, AutoTransition().setDuration(180))
                val wasOpen = body.visibility == View.VISIBLE
                openBody?.visibility = View.GONE
                openArrow?.text = "▾"
                if (wasOpen) { openBody = null; openArrow = null } else {
                    body.visibility = View.VISIBLE
                    arrow.text = "▴"
                    openBody = body
                    openArrow = arrow
                }
            }
        }
    }

    private fun openDetail(aspect: TransitAspect, state: TransitUiState) {
        findNavController().navigate(
            R.id.transitAspectDetailFragment,
            bundleOf(
                "natalPlanetKey" to aspect.natalPlanet,
                "transitPlanetKey" to aspect.transitPlanet,
                "natalDataId" to (state.natalData?.id ?: 0L),
                "transitMs" to viewModel.transitMs,
                "isPd" to false,
                "directedLon" to -1f,
                "aspectDeg" to aspect.exactDegree,
            )
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        shownAspects = null
        spinnerNames = emptyList()   // the next view starts with an empty spinner
        _binding = null
    }

    private companion object { const val MAX_SHOWN = 8 }
}
