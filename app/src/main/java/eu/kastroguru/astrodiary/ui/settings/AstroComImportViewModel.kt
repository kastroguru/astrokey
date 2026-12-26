package eu.kastroguru.astrodiary.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import eu.kastroguru.astrodiary.data.aaf.AafParser
import eu.kastroguru.astrodiary.data.repository.BirthDataRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The import runs here and not in the dialog, which a rotation or a switch to dark mode rebuilds. */
@HiltViewModel
class AstroComImportViewModel @Inject constructor(private val repository: BirthDataRepository) : ViewModel() {

    sealed interface State {
        data object Asking : State
        data class Working(val record: Int, val of: Int) : State
        /** [refused] names the people whose chart was not saved. */
        data class Done(val added: Int, val skipped: Int, val refused: List<String>) : State
    }

    private val _state = MutableStateFlow<State>(State.Asking)
    val state: StateFlow<State> = _state.asStateFlow()

    /** False when [text] holds no record at all. */
    fun import(text: String): Boolean {
        val parsed = AafParser.parse(text)
        if (parsed.entries.isEmpty() && parsed.refused.isEmpty()) return false
        _state.value = State.Working(0, parsed.entries.size)
        viewModelScope.launch {
            val new = AafParser.notOnPhone(parsed.entries, repository.getAll().first())
            val refused = parsed.refused.toMutableList()
            new.forEachIndexed { i, entry ->
                _state.value = State.Working(i + 1, new.size)
                repository.calculateAndSave(
                    name = entry.name,
                    year = entry.year, month = entry.month, day = entry.day,
                    hour = entry.hour, minutes = entry.minute,
                    city = entry.city, country = entry.country,
                    timezoneId = entry.timezoneId,
                    latitude = entry.latitude, longitude = entry.longitude,
                ).onFailure { refused += entry.name }
            }
            val added = new.size - (refused.size - parsed.refused.size)
            _state.value = State.Done(added, skipped = parsed.entries.size - new.size, refused)
        }
        return true
    }
}
