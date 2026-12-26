package eu.kastroguru.astrodiary.ui.birthdata

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import eu.kastroguru.astrodiary.data.db.entity.BirthDataEntity
import eu.kastroguru.astrodiary.data.SelectedChartStore
import eu.kastroguru.astrodiary.data.network.FoundPlaces
import eu.kastroguru.astrodiary.data.network.NominatimResult
import eu.kastroguru.astrodiary.data.network.PlaceFinder
import eu.kastroguru.astrodiary.data.network.geocodingMessage
import eu.kastroguru.astrodiary.data.repository.BirthDataRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

sealed class BirthDataUiState {
    object Loading : BirthDataUiState()
    data class Success(val items: List<BirthDataEntity>) : BirthDataUiState()
    data class Error(val message: String) : BirthDataUiState()
}

sealed class FormState {
    object Idle : FormState()
    object Loading : FormState()
    data class PlacesFound(val found: FoundPlaces) : FormState()
    data class Success(val id: Long) : FormState()
    data class Error(val message: String) : FormState()
}

@HiltViewModel
class BirthDataViewModel @Inject constructor(
    private val repository: BirthDataRepository,
    private val placeFinder: PlaceFinder,
    private val selectedChartStore: SelectedChartStore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow<BirthDataUiState>(BirthDataUiState.Loading)
    val uiState: StateFlow<BirthDataUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow<FormState>(FormState.Idle)
    val formState: StateFlow<FormState> = _formState.asStateFlow()

    private val _selectedItem = MutableStateFlow<BirthDataEntity?>(null)
    val selectedItem: StateFlow<BirthDataEntity?> = _selectedItem.asStateFlow()

    init {
        loadAll()
    }

    private fun loadAll() {
        viewModelScope.launch {
            repository.getAll().collect { items ->
                _uiState.value = BirthDataUiState.Success(items)
            }
        }
    }

    fun selectItem(id: Long) {
        viewModelScope.launch {
            _selectedItem.value = repository.getById(id)
        }
    }

    /** Makes [id] the person every screen shows. */
    fun choose(id: Long) = selectedChartStore.select(id)

    /** The chosen person, if they were just deleted — so that undo gives the choice back too. */
    private var deletedChoice: Long? = null

    fun delete(entity: BirthDataEntity) {
        viewModelScope.launch {
            deletedChoice = entity.id.takeIf { it == selectedChartStore.selectedId.value }
            repository.delete(entity)
            if (selectedChartStore.selectedId.value == entity.id) selectedChartStore.clear()
        }
    }

    fun restore(entity: BirthDataEntity) {
        viewModelScope.launch {
            repository.insert(entity)
            if (deletedChoice == entity.id) selectedChartStore.select(entity.id)
        }
    }

    /** @param online looks past the place remembered for these words. */
    fun searchCity(city: String, country: String, online: Boolean = false) {
        viewModelScope.launch {
            _formState.value = FormState.Loading
            _formState.value = try {
                FormState.PlacesFound(placeFinder.find(city, country, online))
            } catch (e: Exception) {
                FormState.Error(e.geocodingMessage(context))
            }
        }
    }

    fun rememberPlace(found: FoundPlaces, place: NominatimResult, timezoneId: String) =
        placeFinder.remember(found, place, timezoneId)

    fun calculateAndSave(
        name: String,
        year: Int, month: Int, day: Int,
        hour: Int, minutes: Int,
        city: String, country: String,
        timezoneId: String,
        latitude: Double,
        longitude: Double,
        editId: Long = 0L
    ) {
        if (_formState.value !is FormState.Idle) return         // a second tap would store a second chart
        viewModelScope.launch {
            _formState.value = FormState.Loading
            val result = withContext(NonCancellable) {          // saved even if the screen is left at once
                repository.calculateAndSave(
                    name, year, month, day, hour, minutes,
                    city, country, timezoneId, latitude, longitude,
                    editId = editId
                )
            }
            if (editId == 0L) result.onSuccess { choose(it) }   // a new chart is opened, so it is chosen
            _formState.value = if (result.isSuccess) {
                FormState.Success(result.getOrThrow())
            } else {
                FormState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun resetFormState() {
        _formState.value = FormState.Idle
    }
}
