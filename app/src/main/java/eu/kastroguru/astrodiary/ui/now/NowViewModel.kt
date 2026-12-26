package eu.kastroguru.astrodiary.ui.now

import eu.kastroguru.astrodiary.data.longDatePattern
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.data.ChartDisplayPrefs
import eu.kastroguru.astrodiary.data.NowPlaceStore
import eu.kastroguru.astrodiary.data.network.FoundPlaces
import eu.kastroguru.astrodiary.data.network.PlaceFinder
import eu.kastroguru.astrodiary.data.network.geocodingMessage
import eu.kastroguru.astrodiary.data.network.NominatimResult
import eu.kastroguru.astrodiary.domain.calculator.AstroCalculator
import eu.kastroguru.astrodiary.domain.model.AstroData
import eu.kastroguru.astrodiary.domain.sky.SkyCalculator
import eu.kastroguru.astrodiary.domain.sky.SkyEvent
import eu.kastroguru.astrodiary.domain.sky.SkyMoment
import eu.kastroguru.astrodiary.ui.transit.TransitStep
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject

data class NowState(
    val astroData: AstroData? = null,
    val city: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String,
    val isLoading: Boolean = false,
    val error: String? = null,
    /** What a search found, until the screen has offered it. */
    val found: FoundPlaces? = null,
    val selectedStep: TransitStep = TransitStep.DAY,
    val isLive: Boolean = true,
    val dateLabel: String = "",
    /** The sky over the place at the chosen moment, and what is special in it. */
    val sky: SkyMoment? = null,
    /** What comes next, soonest first. */
    val upcoming: List<SkyEvent> = emptyList(),
)

@HiltViewModel
class NowViewModel @Inject constructor(
    private val astroCalculator: AstroCalculator,
    private val placeFinder: PlaceFinder,
    private val chartDisplayPrefs: ChartDisplayPrefs,
    private val placeStore: NowPlaceStore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(placeStore.place.let {
        NowState(city = it.city, country = it.country, latitude = it.latitude, longitude = it.longitude, timezoneId = it.timezoneId)
    })
    val state: StateFlow<NowState> = _state.asStateFlow()

    var selectedTimeMs: Long = System.currentTimeMillis()
        private set

    /** The clock of the chosen place: the one the person reading it lives by. */
    private fun placeZone(): TimeZone = TimeZone.getTimeZone(_state.value.timezoneId)

    // Its own ephemeris (a search moves its files about), but the calculator's lock: see SkyCalculator.
    private val sky by lazy { SkyCalculator(astroCalculator.openEphemeris(), lock = astroCalculator) }
    private val skyMutex = Mutex()
    private var skyJob: Job? = null
    private var upcomingJob: Job? = null
    /** Where and when the list was last worked out; an hour later it is still the same list. */
    private var upcomingKey = ""

    private var refreshJob: Job? = null
    private var chartJob: Job? = null

    init { startRefreshing() }

    private fun startRefreshing() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            while (isActive) {
                if (_state.value.isLive) {
                    selectedTimeMs = System.currentTimeMillis()
                    calculateAt(selectedTimeMs)
                }
                delay(60_000L)
            }
        }
    }

    fun calculateNow() {
        if (_state.value.isLive) selectedTimeMs = System.currentTimeMillis()
        calculateAt(selectedTimeMs)
    }

    fun selectStep(step: TransitStep) {
        _state.value = _state.value.copy(selectedStep = step)
    }

    fun goBack() {
        selectedTimeMs = _state.value.selectedStep.move(selectedTimeMs, -1, placeZone())
        _state.value = _state.value.copy(isLive = false)
        calculateAt(selectedTimeMs)
    }

    fun goForward() {
        selectedTimeMs = _state.value.selectedStep.move(selectedTimeMs, 1, placeZone())
        _state.value = _state.value.copy(isLive = false)
        calculateAt(selectedTimeMs)
    }

    fun goNow() {
        selectedTimeMs = System.currentTimeMillis()
        _state.value = _state.value.copy(isLive = true)
        calculateAt(selectedTimeMs)
    }

    fun setDateTime(year: Int, month: Int, day: Int, hour: Int, minute: Int) {
        val cal = Calendar.getInstance(placeZone()).apply {
            set(year, month - 1, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }
        selectedTimeMs = cal.timeInMillis
        _state.value = _state.value.copy(isLive = false)
        calculateAt(selectedTimeMs)
    }

    /** Moves the chart to the exact moment of an event from the list. */
    fun goTo(event: SkyEvent) {
        selectedTimeMs = event.peakMs
        _state.value = _state.value.copy(isLive = false)
        calculateAt(selectedTimeMs)
    }

    private fun lookAtSky(ms: Long) {
        skyJob?.cancel()
        skyJob = viewModelScope.launch {
            val s = _state.value
            val midnight = Calendar.getInstance(placeZone()).apply {
                timeInMillis = ms
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val seen = quietly { sky.momentAt(ms, s.latitude, s.longitude, midnight) } ?: return@launch
            _state.value = _state.value.copy(sky = seen)
            lookAhead(ms, s.latitude, s.longitude)
        }
    }

    private fun lookAhead(ms: Long, lat: Double, lon: Double) {
        val key = "${ms / 21_600_000L}:$lat:$lon"
        if (key == upcomingKey) return
        upcomingKey = key
        upcomingJob?.cancel()
        upcomingJob = viewModelScope.launch {
            val job = coroutineContext[Job]
            val next = quietly { sky.upcoming(ms, lat, lon) { job?.isActive != false } }
            if (next == null) upcomingKey = "" else _state.value = _state.value.copy(upcoming = next)
        }
    }

    /** The sky is an addition to the chart: if it cannot be worked out, the chart still shows. */
    private suspend fun <T> quietly(work: () -> T): T? = withContext(Dispatchers.Default) {
        skyMutex.withLock {
            try { work() } catch (e: Exception) { Log.w("NowViewModel", "Sky not available", e); null }
        }
    }

    private fun calculateAt(ms: Long) {
        lookAtSky(ms)
        chartJob?.cancel()                      // a quick second tap must not be overtaken by the first
        chartJob = viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isLoading = true, error = null)
                val (lat, lon) = _state.value.run { latitude to longitude }
                val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = ms }
                val data = withContext(Dispatchers.Default) {
                    astroCalculator.calculate(
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH) + 1,
                        cal.get(Calendar.DAY_OF_MONTH),
                        cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0,
                        lat, lon,
                        chartDisplayPrefs.houseSystemChar
                    )
                }
                val dateFmt = SimpleDateFormat(longDatePattern() + ", HH:mm", Locale.getDefault()).apply { timeZone = placeZone() }
                val label = dateFmt.format(cal.time) +
                        if (_state.value.isLive) context.getString(R.string.now_live_label) else ""
                _state.value = _state.value.copy(astroData = data, isLoading = false, dateLabel = label)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.geocodingMessage(context))
            }
        }
    }

    /** Only [usePlace] moves the screen: a search given up, or one that failed, leaves it where it was. */
    fun searchCity(city: String, country: String, online: Boolean = false) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val found = placeFinder.find(city, country, online)
                _state.value = _state.value.copy(isLoading = false, found = found)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.geocodingMessage(context))
            }
        }
    }

    fun placesShown() { _state.value = _state.value.copy(found = null) }
    fun errorShown() { _state.value = _state.value.copy(error = null) }

    fun usePlace(found: FoundPlaces, place: NominatimResult, timezoneId: String) {
        placeFinder.remember(found, place, timezoneId)
        applyLocation(found.city, found.country, place.lat.toDouble(), place.lon.toDouble(), timezoneId)
    }

    private fun applyLocation(city: String, country: String, lat: Double, lon: Double, tz: String) {
        _state.value = _state.value.copy(
            city = city, country = country, latitude = lat, longitude = lon, timezoneId = tz,
            isLoading = false
        )
        placeStore.place = NowPlaceStore.Place(city, country, lat, lon, tz)
        calculateNow()
    }

    override fun onCleared() { super.onCleared(); refreshJob?.cancel() }
}
