package eu.kastroguru.astrodiary.ui.reading

import android.os.Bundle
import android.view.LayoutInflater
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import eu.kastroguru.astrodiary.ui.chart.ChartViewModel
import eu.kastroguru.astrodiary.ui.export.Exportable
import eu.kastroguru.astrodiary.ui.export.ExportSheet
import eu.kastroguru.astrodiary.ui.export.ExportSection
import eu.kastroguru.astrodiary.ui.export.ExportDoc
import eu.kastroguru.astrodiary.ui.export.ChartFacts
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.ui.common.richText
import eu.kastroguru.astrodiary.databinding.FragmentChartReadingBinding
import eu.kastroguru.astrodiary.domain.model.Planet
import eu.kastroguru.astrodiary.ui.chart.localizedName
import kotlinx.coroutines.launch

/**
 * The chart as a piece of writing rather than a diagram: who the person is, then each body in turn —
 * what it does, where it plays out, and where that part of life is actually decided.
 *
 * The wheel is not here on purpose. It is one tap away from the toolbar for anyone who wants it,
 * which is the whole shape of the plain-language mode.
 */
@AndroidEntryPoint
class ChartReadingFragment : Fragment(), Exportable {

    private var _binding: FragmentChartReadingBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ChartReadingViewModel by viewModels()
    /** Only for the wheel and the positions that open an exported reading. */
    private val chart: ChartViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChartReadingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val id = arguments?.getLong("birthDataId") ?: return
        viewModel.load(id)
        chart.load(id)

        // The only route to synastry for plain-mode readers: they come straight here from the
        // list and never see the data screen that carries the other entry point.
        binding.buttonSynastry.setOnClickListener {
            findNavController().navigate(
                R.id.synastryFragment,
                Bundle().apply { putLong("birthDataId", id) },
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                val entity = state.entity ?: return@collect
                binding.textName.text = entity.name
                binding.textBorn.text = getString(
                    R.string.reading_born_line,
                    "%02d.%02d.%04d".format(entity.day, entity.month, entity.year),
                    "%02d:%02d".format(entity.hour, entity.minutes),
                    entity.city,
                )
                render(state.sections)
            }
        }
    }

    /** The one open body, so the screen never turns into a wall of text again. */
    private var openBody: View? = null
    private var openArrow: TextView? = null

    private fun render(sections: List<ChartReadingViewModel.Section>) {
        val box = binding.container
        box.removeAllViews()
        openBody = null
        openArrow = null
        val bulgarian = AppCompatDelegate.getApplicationLocales().toLanguageTags().startsWith("bg")

        var lastKind: ChartReadingViewModel.Section.Kind? = null
        for (section in sections) {
            if (section.kind != lastKind) {
                box.addView(groupHeading(groupName(section.kind)))
                lastKind = section.kind
            }
            box.addView(collapsible(headingFor(section), if (bulgarian) section.text.bg else section.text.en))
        }
    }

    private fun groupName(kind: ChartReadingViewModel.Section.Kind) = getString(when (kind) {
        ChartReadingViewModel.Section.Kind.WHO_YOU_ARE -> R.string.reading_group_who
        ChartReadingViewModel.Section.Kind.HOW_IT_SHOWS -> R.string.reading_group_shows
        ChartReadingViewModel.Section.Kind.IN_THE_WORLD -> R.string.reading_group_world
    })

    override fun export(): ExportDoc? {
        val state = viewModel.state.value
        val person = state.entity ?: return null
        val data = chart.astroData.value ?: return null
        val bulgarian = AppCompatDelegate.getApplicationLocales().toLanguageTags().startsWith("bg")
        val title = getString(R.string.export_reading)
        return ExportDoc(
            title = person.name,
            subtitle = "$title  ·  ${binding.textBorn.text}",
            fileName = ExportSheet.fileName(person.name, title),
            picture = ChartFacts.wheel(requireContext(), data),
            facts = ChartFacts.positions(requireContext(), data),
            sections = state.sections.groupBy { it.kind }.map { (kind, sections) ->
                ExportSection(groupName(kind), null, sections.map { headingFor(it) to if (bulgarian) it.text.bg else it.text.en })
            },
        )
    }

    /** "Слънце в Телец · 12 дом · владетелят Венера е в 11 дом" — the names live here, not in the texts. */
    private fun headingFor(s: ChartReadingViewModel.Section): String {
        val ctx = requireContext()
        val subject = when (s.planetKey) {
            "asc" -> getString(R.string.point_asc)
            // Ketu is read but is not a `Planet`, so it needs its own name here.
            "ketu" -> getString(R.string.point_ketu)
            else -> Planet.values().find { it.key == s.planetKey }?.localizedName(ctx) ?: ""
        }
        val parts = mutableListOf<String>()
        s.sign?.let { parts += getString(R.string.reading_in_sign, subject, it.localizedName(ctx)) }
        s.house?.let { parts += getString(R.string.reading_in_house, it) }
        if (s.rulerHouse != null && s.rulerKey != null) {
            val rulerName = Planet.values().find { it.key == s.rulerKey }?.localizedName(ctx) ?: ""
            parts += getString(R.string.reading_ruler_in_house, rulerName, s.rulerHouse)
        }
        return parts.joinToString("  ·  ")
    }

    private fun groupHeading(text: String) = TextView(requireContext()).apply {
        this.text = text
        setTextColor(ContextCompat.getColor(requireContext(), R.color.gold))
        textSize = 13f
        isAllCaps = true
        letterSpacing = 0.1f
        val d = resources.displayMetrics.density
        updatePadding(left = (4 * d).toInt(), top = (22 * d).toInt(), bottom = (6 * d).toInt())
    }

    /**
     * A heading that opens its text when tapped. The readings run to a few hundred characters each,
     * and thirteen of them stacked open made the screen unusable — so the list is the resting state.
     */
    private fun collapsible(heading: String, body: String): View {
        val ctx = requireContext()
        val d = resources.displayMetrics.density

        val arrow = TextView(ctx).apply {
            text = "▾"
            updatePadding(left = (10 * resources.displayMetrics.density).toInt())
            setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
            textSize = 14f
        }
        val title = TextView(ctx).apply {
            text = heading
            setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
            textSize = 15f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(title)
            addView(arrow)
        }
        val text = TextView(ctx).apply {
            this.text = richText(body)
            setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
            textSize = 15f
            setLineSpacing(0f, 1.15f)
            updatePadding(top = (10 * d).toInt())
            visibility = View.GONE
        }
        val card = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.bg_reading_card)
            updatePadding((14 * d).toInt(), (14 * d).toInt(), (14 * d).toInt(), (14 * d).toInt())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (8 * d).toInt() }
            isClickable = true
            addView(row)
            addView(text)
            setOnClickListener { toggle(text, arrow) }
        }
        return card
    }

    private fun toggle(body: View, arrow: TextView) {
        TransitionManager.beginDelayedTransition(binding.container, AutoTransition().setDuration(180))
        val wasOpen = body.visibility == View.VISIBLE
        openBody?.visibility = View.GONE
        openArrow?.text = "▾"
        if (wasOpen) {
            openBody = null
            openArrow = null
            return
        }
        body.visibility = View.VISIBLE
        arrow.text = "▴"
        openBody = body
        openArrow = arrow
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
