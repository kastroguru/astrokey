package eu.kastroguru.astrodiary.ui.birthdata

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.data.network.placeName
import eu.kastroguru.astrodiary.databinding.FragmentBirthDataDetailBinding
import eu.kastroguru.astrodiary.domain.model.Houses
import eu.kastroguru.astrodiary.domain.model.ZodiacSign
import eu.kastroguru.astrodiary.ui.chart.ChartViewModel
import kotlinx.coroutines.launch
import eu.kastroguru.astrodiary.ui.chart.withSignBadges

@AndroidEntryPoint
class BirthDataDetailFragment : Fragment() {

    private var _binding: FragmentBirthDataDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BirthDataViewModel by viewModels()
    private val chartViewModel: ChartViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBirthDataDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val id = arguments?.getLong("birthDataId") ?: return

        viewModel.selectItem(id)
        chartViewModel.load(id)

        viewLifecycleOwner.lifecycleScope.launch {
            chartViewModel.astroData.collect { data ->
                data ?: return@collect
                binding.chartPreview.astroData = data
                binding.textCusps.text = withSignBadges(cuspList(data.houses))
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedItem.collect { entity ->
                entity ?: return@collect
                binding.textName.text = entity.name
                binding.textDateTime.text = "%04d-%02d-%02d %02d:%02d".format(
                    entity.year, entity.month, entity.day, entity.hour, entity.minutes
                )
                binding.textLocation.text = placeName(entity.city, entity.country)
                binding.textTimezone.text = entity.timezone
                binding.textLatLon.text = "%.4f, %.4f".format(entity.latitude, entity.longitude)
            }
        }

        binding.buttonEdit.setOnClickListener {
            findNavController().navigate(
                R.id.action_birthDataDetailFragment_to_birthDataFormFragment,
                Bundle().apply { putLong("birthDataId", id) }
            )
        }

        // Tapping the preview opens the full chart screen, same as the button below.
        binding.chartPreview.setOnClickListener { binding.buttonViewChart.performClick() }

        binding.buttonViewChart.setOnClickListener {
            findNavController().navigate(
                R.id.action_birthDataDetailFragment_to_chartFragment,
                Bundle().apply { putLong("birthDataId", id) }
            )
        }

        binding.buttonReading.setOnClickListener {
            findNavController().navigate(
                R.id.chartReadingFragment,
                Bundle().apply { putLong("birthDataId", id) }
            )
        }

        binding.buttonSynastry.setOnClickListener {
            findNavController().navigate(
                R.id.synastryFragment,
                Bundle().apply { putLong("birthDataId", id) }
            )
        }

        binding.buttonViewTable.setOnClickListener {
            findNavController().navigate(
                R.id.action_birthDataDetailFragment_to_planetTableFragment,
                Bundle().apply { putLong("birthDataId", id) }
            )
        }
    }

    /** The twelve cusps in the current house system, then the Ascendant and the Midheaven if they are none of them. */
    private fun cuspList(houses: Houses): String {
        fun line(name: String, longitude: Double): String {
            val sign = ZodiacSign.fromDegree(longitude)
            val inSign = longitude - (sign.id - 1) * 30
            val degree = inSign.toInt()
            return "%-3s %s %2d°%02d'".format(name, sign.symbol, degree, ((inSign - degree) * 60).toInt())
        }
        val angles = houses.lines.filter { !it.isCusp }.associate { it.angle to it.longitude }
        return (houses.cusps.mapIndexed { i, cusp -> line("H${i + 1}", cusp) } +
            listOfNotNull(angles["asc"]?.let { line("Asc", it) }, angles["mc"]?.let { line("MC", it) })).joinToString("\n")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
