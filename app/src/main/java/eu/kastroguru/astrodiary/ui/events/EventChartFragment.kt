package eu.kastroguru.astrodiary.ui.events

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.data.ChartDisplayPrefs
import eu.kastroguru.astrodiary.data.network.placeName
import eu.kastroguru.astrodiary.databinding.FragmentChartBinding
import eu.kastroguru.astrodiary.domain.calculator.AstroCalculator
import eu.kastroguru.astrodiary.ui.chart.PlanetRowAdapter
import eu.kastroguru.astrodiary.ui.chart.populatePlanetTable
import eu.kastroguru.astrodiary.ui.chart.setupPlanetTable
import eu.kastroguru.astrodiary.ui.export.ChartFacts
import eu.kastroguru.astrodiary.ui.export.ExportDoc
import eu.kastroguru.astrodiary.ui.export.ExportSection
import eu.kastroguru.astrodiary.ui.export.Exportable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class EventChartFragment : Fragment(), Exportable {

    private var _binding: FragmentChartBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EventViewModel by viewModels()
    private lateinit var adapter: PlanetRowAdapter

    @Inject lateinit var astroCalculator: AstroCalculator
    @Inject lateinit var chartDisplayPrefs: ChartDisplayPrefs

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentChartBinding.inflate(inflater, container, false).also { _binding = it }.root

    override fun onViewCreated(view: android.view.View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = setupPlanetTable(binding.recyclerView, binding.headerDignity, chartDisplayPrefs)

        val id = arguments?.getLong("eventId") ?: return
        viewModel.selectItem(id)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedItem.collectLatest { entity ->
                entity ?: return@collectLatest
                val astroData = withContext(Dispatchers.Default) {
                    astroCalculator.calculate(
                        entity.yearUtc, entity.monthUtc, entity.dayUtc,
                        entity.hourUtc + entity.minutesUtc / 60.0,
                        entity.latitude, entity.longitude,
                        chartDisplayPrefs.houseSystemChar
                    )
                }
                binding.chartView.astroData = astroData
                populatePlanetTable(adapter, binding.cardAspectGrid, binding.containerAspectGrid, astroData, chartDisplayPrefs, requireContext())
            }
        }
    }

    override fun export(): ExportDoc? {
        val event = viewModel.selectedItem.value ?: return null
        val data = _binding?.chartView?.astroData ?: return null
        val moment = "%02d.%02d.%d, %02d:%02d".format(event.day, event.month, event.year, event.hour, event.minutes)
        val place = placeName(event.city, event.country)
        return ExportDoc(
            title = event.name,
            subtitle = listOf(moment, place).filter { it.isNotBlank() }.joinToString("  ·  "),
            fileName = event.name,
            picture = ChartFacts.wheel(requireContext(), data),
            facts = ChartFacts.positions(requireContext(), data),
            sections = listOfNotNull(
                event.description.takeIf { it.isNotBlank() }?.let { ExportSection(getString(R.string.description), null, listOf("" to it)) },
                ChartFacts.cusps(requireContext(), data),
            ),
        )
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
