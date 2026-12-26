package eu.kastroguru.astrodiary.ui.birthdata

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.data.network.FoundPlaces
import eu.kastroguru.astrodiary.databinding.FragmentBirthDataFormBinding
import eu.kastroguru.astrodiary.ui.common.MomentDraft
import eu.kastroguru.astrodiary.ui.common.PlacePicker
import eu.kastroguru.astrodiary.ui.common.WheelPickers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.take

@AndroidEntryPoint
class BirthDataFormFragment : Fragment() {

    private var _binding: FragmentBirthDataFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BirthDataViewModel by viewModels()

    private val draft = MomentDraft()

    /** 0 = create new; >0 = edit existing */
    private var editId = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        draft.restore(savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        draft.save(outState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBirthDataFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        editId = arguments?.getLong("birthDataId") ?: 0L
        val isEdit = editId > 0L

        if (isEdit) {
            requireActivity().title = getString(R.string.edit_birth_data)
            binding.buttonSave.text = getString(R.string.recalculate_update)
        }
        // The stored chart is read once: on a screen being rebuilt it would wipe what was typed since.
        if (isEdit && !draft.filled) {
            viewModel.selectItem(editId)
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel.selectedItem.filterNotNull().take(1).collect { entity ->
                    draft.setMoment(entity.year, entity.month, entity.day, entity.hour, entity.minutes)
                    draft.setPlace(entity.latitude, entity.longitude, entity.timezone, entity.city, entity.country)
                    draft.filled = true
                    binding.editName.setText(entity.name)
                    binding.editCity.setText(entity.city)
                    binding.editCountry.setText(entity.country)
                    showDraft()
                }
            }
        }
        showDraft()

        binding.buttonPickDate.setOnClickListener {
            WheelPickers.pickDate(requireContext(), draft.year, draft.month, draft.day) { y, m, d ->
                draft.year = y; draft.month = m; draft.day = d; showDraft()
            }
        }

        binding.buttonPickTime.setOnClickListener {
            WheelPickers.pickTime(requireContext(), draft.hour, draft.minute) { h, m ->
                draft.hour = h; draft.minute = m; showDraft()
            }
        }

        binding.buttonSearchCity.setOnClickListener { searchPlace() }

        // Save / Update
        binding.buttonSave.setOnClickListener {
            val name = binding.editName.text.toString().trim()
            if (name.isBlank()) { binding.layoutName.error = getString(R.string.error_name_required); return@setOnClickListener }
            binding.layoutName.error = null

            if (!draft.hasPlace) {
                Snackbar.make(binding.root, R.string.error_location_required, Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (draft.timezoneId.isBlank()) {
                Snackbar.make(binding.root, R.string.timezone_not_detected, Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val city = binding.editCity.text.toString().trim()
            val country = binding.editCountry.text.toString().trim()
            PlacePicker.checkRenamed(binding.root, draft, city, country, searchAgain = { searchPlace() }) {
                viewModel.calculateAndSave(
                    name       = name,
                    year       = draft.year, month = draft.month, day = draft.day,
                    hour       = draft.hour, minutes = draft.minute,
                    city       = city,
                    country    = country,
                    timezoneId = draft.timezoneId,
                    latitude   = draft.latitude,
                    longitude  = draft.longitude,
                    editId     = editId
                )
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.formState.collect { state ->
                when (state) {
                    is FormState.Idle    -> binding.progressBar.isVisible = false
                    is FormState.Loading -> binding.progressBar.isVisible = true
                    is FormState.PlacesFound -> {
                        binding.progressBar.isVisible = false
                        viewModel.resetFormState()        // shown once, not again on every return
                        choosePlace(state.found)
                    }
                    is FormState.Success -> {
                        binding.progressBar.isVisible = false
                        viewModel.resetFormState()
                        if (editId > 0L) {
                            // An edit returns to where it started — the list or the chart's
                            // screen — which reloads the recalculated chart on its own.
                            findNavController().popBackStack()
                        } else {
                            findNavController().navigate(
                                R.id.action_birthDataFormFragment_to_chartFragment,
                                Bundle().apply { putLong("birthDataId", state.id) }
                            )
                        }
                    }
                    is FormState.Error -> {
                        binding.progressBar.isVisible = false
                        Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                        viewModel.resetFormState()
                    }
                }
            }
        }
    }

    private fun searchPlace(online: Boolean = false) {
        val city = binding.editCity.text.toString().trim()
        val country = binding.editCountry.text.toString().trim()
        if (city.isBlank()) { binding.layoutCity.error = getString(R.string.error_city_required); return }
        binding.layoutCity.error = null
        viewModel.searchCity(city, country, online)
    }

    private fun choosePlace(found: FoundPlaces) =
        PlacePicker.choose(binding.root, found, searchAgain = { searchPlace(online = true) }) { place, timezoneId ->
            draft.setPlace(place.lat.toDouble(), place.lon.toDouble(), timezoneId, found.city, found.country)
            viewModel.rememberPlace(found, place, timezoneId)
            showDraft()
            binding.textTimezone.text = getString(R.string.timezone_auto, timezoneId)
        }

    private fun showDraft() {
        binding.buttonPickDate.text = draft.dateLabel
        binding.buttonPickTime.text = draft.timeLabel
        if (draft.hasPlace) {
            binding.textLocationSelected.text = getString(R.string.location_selected, draft.latitude, draft.longitude)
            binding.textTimezone.text = getString(R.string.timezone_detected, draft.timezoneId)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
