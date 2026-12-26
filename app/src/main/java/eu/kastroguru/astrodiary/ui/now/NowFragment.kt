package eu.kastroguru.astrodiary.ui.now

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import eu.kastroguru.astrodiary.ui.export.record
import eu.kastroguru.astrodiary.ui.export.Exportable
import eu.kastroguru.astrodiary.ui.export.ExportSheet
import eu.kastroguru.astrodiary.ui.export.ExportSection
import eu.kastroguru.astrodiary.ui.export.ExportDoc
import eu.kastroguru.astrodiary.ui.export.ChartFacts
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.data.ChartDisplayPrefs
import eu.kastroguru.astrodiary.data.network.FoundPlaces
import eu.kastroguru.astrodiary.data.network.placeName
import eu.kastroguru.astrodiary.databinding.FragmentNowBinding
import eu.kastroguru.astrodiary.domain.sky.SkyEvent
import eu.kastroguru.astrodiary.ui.chart.PlanetRowAdapter
import eu.kastroguru.astrodiary.ui.chart.populatePlanetTable
import eu.kastroguru.astrodiary.ui.chart.setupPlanetTable
import eu.kastroguru.astrodiary.ui.common.PlacePicker
import eu.kastroguru.astrodiary.ui.transit.TransitStep
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@AndroidEntryPoint
class NowFragment : Fragment(), Exportable {

    private var _binding: FragmentNowBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NowViewModel by viewModels()
    private lateinit var adapter: PlanetRowAdapter

    @Inject lateinit var chartDisplayPrefs: ChartDisplayPrefs

    private val chipButtons = mutableListOf<MaterialButton>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNowBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = setupPlanetTable(binding.recyclerView, binding.headerDignity, chartDisplayPrefs)

        binding.skyScene.horizonPx = SKY_HORIZON_DP * resources.displayMetrics.density

        // Toggle city search section
        binding.btnEditLocation.setOnClickListener {
            val expanding = binding.layoutCitySearch.visibility != View.VISIBLE
            if (expanding) {      // only here: filled in on every refresh, the old name came back while typing
                binding.editCity.setText(viewModel.state.value.city)
                binding.editCountry.setText(viewModel.state.value.country)
            }
            binding.layoutCitySearch.visibility = if (expanding) View.VISIBLE else View.GONE
            binding.btnEditLocation.setImageResource(
                if (expanding) android.R.drawable.ic_menu_close_clear_cancel else R.drawable.ic_edit
            )
        }

        // Location search
        binding.buttonSearchCity.setOnClickListener { searchPlace() }
        binding.buttonRefresh.setOnClickListener { viewModel.calculateNow() }

        // Time navigation
        buildStepChips()
        binding.btnBack.setOnClickListener       { viewModel.goBack() }
        binding.btnForward.setOnClickListener    { viewModel.goForward() }
        binding.btnNowRefresh.setOnClickListener { viewModel.goNow() }
        binding.tvNowDate.setOnClickListener     { showDateTimePicker() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    binding.progressBar.isVisible = state.isLoading

                    state.error?.let { Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show(); viewModel.errorShown() }

                    // Real current time at location
                    val tz = TimeZone.getTimeZone(state.timezoneId)
                    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).apply { timeZone = tz }
                    binding.textCurrentTime.text = sdf.format(Date())
                    binding.textLocation.text = placeName(state.city, state.country) + "  (%.4f, %.4f)".format(state.latitude, state.longitude)
                    binding.textTimezone.text = state.timezoneId

                    state.found?.let { viewModel.placesShown(); choosePlace(it) }

                    // Date label for selected chart time
                    binding.tvNowDate.text = state.dateLabel

                    // Highlight selected step chip
                    chipButtons.forEachIndexed { idx, btn ->
                        val isSelected = TransitStep.values()[idx] == state.selectedStep
                        btn.setStrokeColorResource(if (isSelected) R.color.gold else R.color.card_stroke)
                        btn.setTextColor(if (isSelected) ContextCompat.getColor(requireContext(), R.color.gold)
                                         else Color.GRAY)
                    }

                    binding.chartView.astroData = state.astroData
                    renderSky(state)

                    val data = state.astroData ?: return@collect
                    populatePlanetTable(adapter, binding.cardAspectGrid, binding.containerAspectGrid, data, chartDisplayPrefs, requireContext())
                }
            }
        }
    }

    // ── The sky ───────────────────────────────────────────────────────────────

    /** Scenes already played by themselves, so a refresh every minute does not start them again. */
    private val played = HashSet<String>()
    private var shownEvents: Any? = null

    private fun renderSky(state: NowState) {
        val sky = state.sky ?: return
        val words = SkyWords(requireContext(), state.city, TimeZone.getTimeZone(state.timezoneId))
        binding.skyScene.show(sky)
        binding.tvSkyTitle.text = words.headline(sky)
        binding.tvSkySubtitle.text = words.sunTimes(sky)

        sky.events.firstOrNull()?.let { if (played.add(it.kind.name + it.bodyKey + it.peakMs / 86_400_000L)) binding.skyScene.play(it) }

        // Rebuilt only when the lists change: a refresh must not close a text someone is reading.
        val key = listOf(sky.events.map { Triple(it.kind, it.bodyKey, it.peakMs / 600_000L) }, state.upcoming, state.city)
        if (key == shownEvents) return
        shownEvents = key
        SkyEventCards(binding.skyEvents, words).render(
            sky.events, state.upcoming.take(MAX_UPCOMING),
            onPlay = { showScene(it) },
            onGoTo = { viewModel.goTo(it); showScene(it) },
        )
    }

    override fun export(): ExportDoc? {
        val state = viewModel.state.value
        val data = state.astroData ?: return null
        val title = getString(R.string.now)
        val words = SkyWords(requireContext(), state.city, TimeZone.getTimeZone(state.timezoneId))
        return ExportDoc(
            title = state.dateLabel.substringBefore(" ("),
            subtitle = state.city,
            fileName = ExportSheet.fileName(title, state.dateLabel.substringBefore(",")),
            picture = binding.skyFrame.record(),
            facts = ChartFacts.positions(requireContext(), data),
            sections = listOfNotNull(
                state.sky?.events?.takeIf { it.isNotEmpty() }?.let { events ->
                    ExportSection(getString(R.string.sky_now_title), null, events.map { words.title(it) + "  ·  " + words.whenAndWhere(it) to words.text(it) })
                },
                ChartFacts.cusps(requireContext(), data),
            ),
        )
    }

    private fun showScene(event: SkyEvent) {
        played += event.kind.name + event.bodyKey + event.peakMs / 86_400_000L
        (binding.root as NestedScrollView).smoothScrollTo(0, 0)
        binding.skyScene.play(event)
    }

    private fun buildStepChips() {
        chipButtons.clear()
        val ctx = requireContext()
        val container = binding.chipGroup
        container.removeAllViews()

        TransitStep.values().forEach { step ->
            val btn = MaterialButton(ctx, null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = getString(step.labelRes)
                textSize = 11f
                setPadding(16, 0, 16, 0)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { it.marginEnd = 4 }
                setOnClickListener { viewModel.selectStep(step) }
            }
            container.addView(btn)
            chipButtons += btn
        }

        val defaultIdx = TransitStep.values().indexOf(TransitStep.DAY)
        if (defaultIdx >= 0) {
            // Captured: the block may run after the view, and with it the binding, is gone.
            val scroll = binding.chipScrollView
            scroll.post {
                val chip = chipButtons[defaultIdx]
                val scrollX = (chip.left - scroll.width / 2 + chip.width / 2).coerceAtLeast(0)
                scroll.scrollTo(scrollX, 0)
            }
        }
    }

    private fun showDateTimePicker() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(viewModel.state.value.timezoneId)).apply {
            timeInMillis = viewModel.selectedTimeMs
        }
        DatePickerDialog(requireContext(), { _, y, m, d ->
            TimePickerDialog(requireContext(), { _, h, min ->
                viewModel.setDateTime(y, m + 1, d, h, min)
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun searchPlace(online: Boolean = false) {
        val city = binding.editCity.text.toString().trim()
        val country = binding.editCountry.text.toString().trim()
        if (city.isBlank()) Snackbar.make(binding.root, R.string.enter_city_name, Snackbar.LENGTH_SHORT).show()
        else viewModel.searchCity(city, country, online)
    }

    private fun choosePlace(found: FoundPlaces) =
        PlacePicker.choose(binding.root, found, searchAgain = { searchPlace(online = true) }) { place, timezoneId ->
            viewModel.usePlace(found, place, timezoneId)
            binding.layoutCitySearch.visibility = View.GONE
            binding.btnEditLocation.setImageResource(R.drawable.ic_edit)
        }

    override fun onResume() {
        super.onResume()
        viewModel.calculateNow()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null; shownEvents = null }

    private companion object {
        const val SKY_HORIZON_DP = 222f
        const val MAX_UPCOMING = 8
    }
}
