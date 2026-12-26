package eu.kastroguru.astrodiary.ui.events

import eu.kastroguru.astrodiary.ui.common.openOutside
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.data.db.entity.BirthDataEntity
import eu.kastroguru.astrodiary.data.network.FoundPlaces
import eu.kastroguru.astrodiary.databinding.FragmentEventFormBinding
import eu.kastroguru.astrodiary.ui.common.MomentDraft
import eu.kastroguru.astrodiary.ui.common.PlacePicker
import eu.kastroguru.astrodiary.ui.common.WheelPickers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import java.util.Calendar

@AndroidEntryPoint
class EventFormFragment : Fragment() {

    private var _binding: FragmentEventFormBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EventViewModel by viewModels()

    private val draft = MomentDraft()
    private var editId = 0L

    private var persons: List<BirthDataEntity> = emptyList()
    private var personId: Long? = null      // what the dropdown shows; set before the chart list has loaded
    private var savedPhoto: String? = null  // the photo the stored event has
    private var photo: String? = null       // the photo in the form, perhaps one picked a moment ago

    // System photo picker — no storage permission needed.
    private val pickImage = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@registerForActivityResult
        viewLifecycleOwner.lifecycleScope.launch {
            val newPath = viewModel.saveImage(uri)
            if (newPath == null) {
                Snackbar.make(binding.root, R.string.event_image_failed, Snackbar.LENGTH_SHORT).show()
                return@launch
            }
            viewModel.holdPhoto(newPath)
            photo = newPath
            updateImageUi()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        draft.restore(savedInstanceState)
        val saved = savedInstanceState ?: return
        personId = if (saved.containsKey(KEY_PERSON)) saved.getLong(KEY_PERSON) else null
        savedPhoto = saved.getString(KEY_SAVED_PHOTO)
        photo = saved.getString(KEY_PHOTO)
        if (photo != savedPhoto) viewModel.holdPhoto(photo)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        draft.save(outState)
        personId?.let { outState.putLong(KEY_PERSON, it) }
        outState.putString(KEY_SAVED_PHOTO, savedPhoto)
        outState.putString(KEY_PHOTO, photo)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEventFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        editId = arguments?.getLong("eventId") ?: 0L
        val isEdit = editId > 0L
        // Starting values go in once: on a screen being rebuilt they would wipe what was entered since.
        if (!isEdit && !draft.filled) {
            val now = Calendar.getInstance()
            draft.setMoment(now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE))
            personId = viewModel.chosenPersonId            // a new event starts on the app-wide person
            draft.filled = true
        }

        // Populate the person dropdown from the natal charts; keep it in sync if charts change.
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.availablePersons.collect { list ->
                persons = list
                val labels = listOf(getString(R.string.person_none)) + list.map { it.name }
                binding.spinnerPerson.adapter = ArrayAdapter(
                    requireContext(), android.R.layout.simple_spinner_dropdown_item, labels
                )
                applyPersonSelection()
            }
        }
        binding.spinnerPerson.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (persons.isNotEmpty()) personId = persons.getOrNull(position - 1)?.id   // 0 is "None"
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        if (isEdit) {
            requireActivity().title = getString(R.string.edit_birth_data)
            binding.buttonSave.text = getString(R.string.recalculate_update)
        }
        if (isEdit && !draft.filled) {
            viewModel.selectItem(editId)
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel.selectedItem.filterNotNull().take(1).collect { e ->
                    draft.setMoment(e.year, e.month, e.day, e.hour, e.minutes)
                    draft.setPlace(e.latitude, e.longitude, e.timezone, e.city, e.country)
                    draft.filled = true
                    binding.editName.setText(e.name)
                    binding.editCity.setText(e.city)
                    binding.editCountry.setText(e.country)
                    binding.editDescription.setText(e.description)
                    binding.editTags.setText(e.tags)
                    binding.switchGlobal.isChecked = e.isGlobal
                    personId = e.personId
                    applyPersonSelection()
                    savedPhoto = e.imagePath
                    photo = e.imagePath
                    updateImageUi()
                    showDraft()
                }
            }
        }

        updateImageUi()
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

        binding.buttonPickImage.setOnClickListener {
            openOutside { pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        }
        binding.buttonDeleteImage.setOnClickListener {
            // A photo just picked goes now; one the event already has goes when the event is saved.
            viewModel.holdPhoto(null)
            photo = null
            updateImageUi()
        }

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
                    name = name,
                    year = draft.year, month = draft.month, day = draft.day,
                    hour = draft.hour, minutes = draft.minute,
                    city = city,
                    country = country,
                    timezoneId = draft.timezoneId,
                    latitude = draft.latitude, longitude = draft.longitude,
                    description = binding.editDescription.text.toString(),
                    tags = binding.editTags.text.toString(),
                    isGlobal = binding.switchGlobal.isChecked,
                    personId = personId?.takeIf { id -> persons.any { it.id == id } },   // its chart may be deleted
                    imagePath = photo,
                    editId = editId
                )
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.formState.collect { state ->
                when (state) {
                    is EventFormState.Idle    -> binding.progressBar.isVisible = false
                    is EventFormState.Loading -> binding.progressBar.isVisible = true
                    is EventFormState.PlacesFound -> {
                        binding.progressBar.isVisible = false
                        viewModel.resetFormState()        // shown once, not again on every return
                        choosePlace(state.found)
                    }
                    is EventFormState.Success -> {
                        binding.progressBar.isVisible = false
                        Snackbar.make(binding.root, R.string.saved_successfully, Snackbar.LENGTH_SHORT).show()
                        viewModel.resetFormState()
                        findNavController().navigateUp()
                    }
                    is EventFormState.Error -> {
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

    /** Spinner position 0 = "None"; positions 1..n map to [persons]. */
    private fun applyPersonSelection() {
        val id = personId
        val idx = if (id == null) 0 else persons.indexOfFirst { it.id == id }.let { if (it < 0) 0 else it + 1 }
        if (binding.spinnerPerson.adapter != null && idx < binding.spinnerPerson.adapter.count) {
            binding.spinnerPerson.setSelection(idx)
        }
    }

    private fun showDraft() {
        binding.buttonPickDate.text = draft.dateLabel
        binding.buttonPickTime.text = draft.timeLabel
        if (draft.hasPlace) {
            binding.textLocationSelected.text = getString(R.string.location_selected, draft.latitude, draft.longitude)
            binding.textTimezone.text = getString(R.string.timezone_detected, draft.timezoneId)
        }
    }

    private fun updateImageUi() {
        val path = photo
        val file = path?.let { java.io.File(it) }
        if (file != null && file.exists()) {
            viewLifecycleOwner.lifecycleScope.launch {
                val bitmap = EventPhotos.load(path, EventPhotos.PREVIEW_PX)
                if (path == photo) binding.imagePreview.setImageBitmap(bitmap)
            }
            binding.imagePreview.isVisible = true
            binding.textNoImage.isVisible = false
            binding.buttonDeleteImage.isVisible = true
            binding.buttonPickImage.text = getString(R.string.event_image_replace)
        } else {
            binding.imagePreview.setImageDrawable(null)
            binding.imagePreview.isVisible = false
            binding.textNoImage.isVisible = true
            binding.buttonDeleteImage.isVisible = false
            binding.buttonPickImage.text = getString(R.string.event_image_upload)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }

    private companion object {
        const val KEY_PERSON = "person"
        const val KEY_SAVED_PHOTO = "saved_photo"
        const val KEY_PHOTO = "photo"
    }
}
