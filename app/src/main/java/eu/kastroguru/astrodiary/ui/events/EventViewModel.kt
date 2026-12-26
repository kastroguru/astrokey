package eu.kastroguru.astrodiary.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import eu.kastroguru.astrodiary.data.SelectedChartStore
import eu.kastroguru.astrodiary.data.db.entity.BirthDataEntity
import eu.kastroguru.astrodiary.data.db.entity.HistoryEventEntity
import eu.kastroguru.astrodiary.data.network.FoundPlaces
import eu.kastroguru.astrodiary.data.network.NominatimResult
import eu.kastroguru.astrodiary.data.network.PlaceFinder
import eu.kastroguru.astrodiary.data.network.geocodingMessage
import eu.kastroguru.astrodiary.data.repository.BirthDataRepository
import eu.kastroguru.astrodiary.data.repository.HistoryEventRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

enum class EventSortOrder { DATE_DESC, DATE_ASC, NAME_ASC }

/**
 * Gallery filter: an optional person (natal chart) AND an optional set of tags. An event matches if
 * (no person selected OR it belongs to that person) AND (no tags selected OR it carries any of them).
 */
data class EventFilter(
    val personId: Long? = null,
    val tags: Set<String> = emptySet(),
    val sortOrder: EventSortOrder = EventSortOrder.DATE_DESC
)

sealed class EventUiState {
    object Loading : EventUiState()
    data class Success(val items: List<HistoryEventEntity>) : EventUiState()
    data class Error(val message: String) : EventUiState()
}

sealed class EventFormState {
    object Idle : EventFormState()
    object Loading : EventFormState()
    data class PlacesFound(val found: FoundPlaces) : EventFormState()
    data class Success(val id: Long) : EventFormState()
    data class Error(val message: String) : EventFormState()
}

@HiltViewModel
class EventViewModel @Inject constructor(
    private val repository: HistoryEventRepository,
    private val birthDataRepository: BirthDataRepository,
    private val placeFinder: PlaceFinder,
    private val selectedChartStore: SelectedChartStore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow<EventUiState>(EventUiState.Loading)
    val uiState: StateFlow<EventUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow<EventFormState>(EventFormState.Idle)
    val formState: StateFlow<EventFormState> = _formState.asStateFlow()

    private val _selectedItem = MutableStateFlow<HistoryEventEntity?>(null)
    val selectedItem: StateFlow<HistoryEventEntity?> = _selectedItem.asStateFlow()

    private val _availableTags = MutableStateFlow<List<String>>(emptyList())
    val availableTags: StateFlow<List<String>> = _availableTags.asStateFlow()

    private val _filter = MutableStateFlow(EventFilter())
    val filter: StateFlow<EventFilter> = _filter.asStateFlow()

    // Natal charts available to assign as an event's "person".
    private val _availablePersons = MutableStateFlow<List<BirthDataEntity>>(emptyList())
    val availablePersons: StateFlow<List<BirthDataEntity>> = _availablePersons.asStateFlow()

    // "All persons" is an explicit user override: while it is on, the gallery ignores the app-wide
    // selection instead of snapping back to a single person.
    private var showAllPersonsOverride = false

    init {
        loadAll()
        watchMetadata()
        watchPersons()
        followSelectedChart()
    }

    /** The gallery shows the app-wide selected person (see SelectedChartStore) unless "all" is chosen. */
    private fun followSelectedChart() {
        viewModelScope.launch {
            selectedChartStore.selectedId.collect { id ->
                if (showAllPersonsOverride) return@collect
                if (_filter.value.personId != id) applyPersonFilter(id)
            }
        }
    }

    /** The app-wide person, offered as the default owner of a new event. */
    val chosenPersonId: Long? get() = selectedChartStore.selectedId.value

    private fun watchPersons() {
        viewModelScope.launch {
            birthDataRepository.getAll().collect { _availablePersons.value = it }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun loadAll() {
        viewModelScope.launch {
            _filter.flatMapLatest { f ->
                val base = if (f.personId != null) repository.getByPerson(f.personId) else repository.getAll()
                base.map { items ->
                    val byTags = if (f.tags.isEmpty()) items
                                 else items.filter { e -> tagsOf(e).any { it in f.tags } }
                    when (f.sortOrder) {
                        EventSortOrder.DATE_DESC -> byTags
                        EventSortOrder.DATE_ASC  -> byTags.reversed()
                        EventSortOrder.NAME_ASC  -> byTags.sortedBy { it.name }
                    }
                }
            }.collect { items -> _uiState.value = EventUiState.Success(items) }
        }
    }

    // The tags offered in the filter depend on the selected person: when one is chosen, only that
    // person's events' tags are shown. Reactive to Room so it stays in sync with any change.
    private fun watchMetadata() {
        viewModelScope.launch {
            combine(repository.getAll(), _filter.map { it.personId }.distinctUntilChanged()) { events, personId ->
                val scoped = if (personId != null) events.filter { it.personId == personId } else events
                scoped.flatMap { tagsOf(it) }.distinct().sorted()
            }.collect { _availableTags.value = it }
        }
    }

    private fun tagsOf(e: HistoryEventEntity): List<String> =
        e.tags.split(",").map { it.trim() }.filter { it.isNotBlank() }

    fun clearFilter() {
        showAllPersonsOverride = true
        _filter.value = EventFilter()
    }

    /**
     * Selecting a person resets tags, since the available tag set changes with the person, and makes
     * that person the app-wide selection so the chart/transit/Human-Design screens follow along.
     */
    fun setPersonFilter(personId: Long?) {
        showAllPersonsOverride = personId == null
        if (personId != null) selectedChartStore.select(personId)
        applyPersonFilter(personId)
    }

    private fun applyPersonFilter(personId: Long?) {
        _filter.value = _filter.value.copy(personId = personId, tags = emptySet())
    }
    fun setTags(tags: Set<String>) { _filter.value = _filter.value.copy(tags = tags) }
    fun setSortOrder(order: EventSortOrder) { _filter.value = _filter.value.copy(sortOrder = order) }

    fun selectItem(id: Long) {
        viewModelScope.launch { _selectedItem.value = repository.getById(id) }
    }

    fun delete(entity: HistoryEventEntity) {
        viewModelScope.launch { repository.delete(entity) }
    }

    fun restore(entity: HistoryEventEntity) {
        viewModelScope.launch { repository.insert(entity) }
    }

    fun deleteTag(tag: String, deleteEvents: Boolean) {
        viewModelScope.launch { repository.deleteTag(tag, deleteEvents) }
    }

    /** @param online looks past the place remembered for these words. */
    fun searchCity(city: String, country: String, online: Boolean = false) {
        viewModelScope.launch {
            _formState.value = EventFormState.Loading
            _formState.value = try {
                EventFormState.PlacesFound(placeFinder.find(city, country, online))
            } catch (e: Exception) {
                EventFormState.Error(e.geocodingMessage(context))
            }
        }
    }

    fun rememberPlace(found: FoundPlaces, place: NominatimResult, timezoneId: String) =
        placeFinder.remember(found, place, timezoneId)

    fun calculateAndSave(
        name: String, year: Int, month: Int, day: Int, hour: Int, minutes: Int,
        city: String, country: String, timezoneId: String, latitude: Double, longitude: Double,
        description: String, tags: String, isGlobal: Boolean, personId: Long? = null,
        imagePath: String? = null, editId: Long = 0L
    ) {
        if (_formState.value !is EventFormState.Idle) return    // a second tap would store a second event
        // From here on the photo belongs to the event being written, even if the screen is left at once.
        val photo = unsavedPhoto.also { unsavedPhoto = null }
        viewModelScope.launch {
            _formState.value = EventFormState.Loading
            val result = withContext(NonCancellable) {
                repository.calculateAndSave(
                    name, year, month, day, hour, minutes,
                    city, country, timezoneId, latitude, longitude,
                    description, tags, isGlobal, personId, imagePath, editId
                )
            }
            if (result.isFailure) unsavedPhoto = photo
            if (result.isSuccess) {
                _formState.value = EventFormState.Success(result.getOrThrow())
            } else {
                _formState.value = EventFormState.Error(result.exceptionOrNull()?.message ?: "Error")
            }
        }
    }

    fun resetFormState() { _formState.value = EventFormState.Idle }

    /** A photo picked in the form while no event owns it. It outlives a tab switch and goes with the form. */
    private var unsavedPhoto: String? = null

    /** Copies a picked image into internal storage; returns its stored path (null on failure). */
    suspend fun saveImage(uri: android.net.Uri): String? = repository.saveImage(uri)

    /** Remembers the photo now in the form, null for none, and removes the one picked before it. */
    fun holdPhoto(path: String?) {
        if (unsavedPhoto != path) repository.deleteImageFile(unsavedPhoto)
        unsavedPhoto = path
    }

    override fun onCleared() = repository.deleteImageFile(unsavedPhoto)

    /** Removes an owned image file (on replace, on image delete, or once a delete is permanent). */
    fun deleteImageFile(path: String?) = repository.deleteImageFile(path)
}
