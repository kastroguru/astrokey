package eu.kastroguru.astrodiary.ui.transit

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import eu.kastroguru.astrodiary.data.db.entity.BirthDataEntity
import eu.kastroguru.astrodiary.data.repository.BirthDataRepository
import eu.kastroguru.astrodiary.domain.RulershipChain
import eu.kastroguru.astrodiary.domain.calculator.AstroCalculator
import eu.kastroguru.astrodiary.domain.calculator.TransitTimeline
import eu.kastroguru.astrodiary.domain.model.AstroData
import eu.kastroguru.astrodiary.domain.model.Houses
import eu.kastroguru.astrodiary.domain.model.ZodiacSign
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject
import kotlin.coroutines.coroutineContext

data class FocusAspectState(
    val natal: BirthDataEntity? = null,
    val transit: AstroData? = null,
    val natalHouses: Houses? = null,
    val focusNatalKey: String = "",
    val focusTransitKey: String = "",
    val natalRulerKey: String = "",
    val transitRulerKey: String = "",
    val isLoading: Boolean = true,
    /** When this aspect starts, perfects (possibly more than once) and fades. */
    val passage: TransitTimeline.Passage? = null,
    /** True once the scan has finished — a null [passage] then means "no dates", not "still working". */
    val timingDone: Boolean = false,
)

@HiltViewModel
class TransitAspectDetailViewModel @Inject constructor(
    private val repository: BirthDataRepository,
    private val calculator: AstroCalculator,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(FocusAspectState())
    val state: StateFlow<FocusAspectState> = _state.asStateFlow()

    private var loadJob: Job? = null

    fun load(
        natalDataId: Long,
        transitMs: Long,
        focusNatalKey: String,
        focusTransitKey: String,
        aspectDeg: Int = -1,
        isPd: Boolean = false,
        directedLon: Double = Double.NaN,
    ) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val natal = repository.getAll().first().find { it.id == natalDataId } ?: return@launch
            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = transitMs }
            val (transit, houses) = withContext(Dispatchers.Default) {
                calculator.calculate(
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH),
                    cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0,
                    natal.latitude, natal.longitude
                ) to repository.housesOf(natal)
            }
            val natalFocusDeg = natalDeg(natal, houses, focusNatalKey)
            // A direction moves the point away from where the planet stands in the sky that day.
            val outerDeg = if (isPd && !directedLon.isNaN()) directedLon
                else transit.planets[focusTransitKey]?.absoluteDegree ?: 0.0

            _state.value = FocusAspectState(
                natal           = natal,
                transit         = transit,
                natalHouses     = houses,
                focusNatalKey   = focusNatalKey,
                focusTransitKey = focusTransitKey,
                natalRulerKey   = rulerAt(natalFocusDeg),
                transitRulerKey = rulerAt(outerDeg),
                isLoading       = false
            )

            // Directions carry their own "exact on" date, so the transit scan applies to transits only.
            if (isPd || aspectDeg < 0) {
                _state.value = _state.value.copy(timingDone = true)
            } else {
                val passage = withContext(Dispatchers.Default) {
                    val job = coroutineContext[Job]
                    TransitTimeline.passage(
                        transitKey     = focusTransitKey,
                        natalLongitude = natalFocusDeg,
                        aspectDeg      = aspectDeg,
                        orb            = TransitTimeline.TRANSIT_ORB_DEG,
                        nowJd          = calculator.julianDayFromMs(transitMs),
                        isActive       = { job?.isActive != false },
                    ) { jd -> calculator.longitudeAt(focusTransitKey, jd) }
                }
                _state.value = _state.value.copy(passage = passage, timingDone = true)
            }
        }
    }

    private fun natalDeg(e: BirthDataEntity, houses: Houses, key: String) = when (key) {
        "sun"     -> e.sunD;  "moon"    -> e.moonD;  "mercury" -> e.mercuryD
        "venus"   -> e.venusD; "mars"   -> e.marsD;  "jupiter" -> e.jupiterD
        "saturn"  -> e.saturnD; "uranus"-> e.uranusD; "neptune"-> e.neptuneD
        "pluto"   -> e.plutoD; "chiron" -> e.chironD; "rahu"   -> e.rahuD
        "lilith"  -> e.lilithD
        "asc"     -> houses.ascendant; "desc" -> houses.descendant
        "mc"      -> houses.midheaven; "ic"   -> houses.imumCoeli
        else      -> 0.0
    }

    /** Ancient rulers, from the one place that decides them (see [RulershipChain]). */
    private fun rulerAt(degree: Double): String =
        RulershipChain.rulerOfSign(ZodiacSign.fromId((degree / 30.0).toInt() % 12 + 1))
}
