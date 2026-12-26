package eu.kastroguru.astrodiary.ui.transit

import eu.kastroguru.astrodiary.data.longDatePattern
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.data.AspectPrefs
import eu.kastroguru.astrodiary.data.ChartDisplayPrefs
import eu.kastroguru.astrodiary.data.SelectedChartStore
import eu.kastroguru.astrodiary.data.db.entity.BirthDataEntity
import eu.kastroguru.astrodiary.data.repository.BirthDataRepository
import eu.kastroguru.astrodiary.domain.calculator.AstroCalculator
import eu.kastroguru.astrodiary.domain.calculator.PrimaryDirectionsCalculator
import eu.kastroguru.astrodiary.domain.calculator.TransitTimeline
import eu.kastroguru.astrodiary.domain.model.AstroData
import eu.kastroguru.astrodiary.domain.model.Houses
import eu.kastroguru.astrodiary.domain.model.Planet
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject
import kotlin.math.abs

data class TransitAspect(
    val transitPlanet: String,
    val natalPlanet: String,
    val aspectName: String,
    val orb: Double,
    val isApplying: Boolean,
    val exactDegree: Int,
    /** Primary-directions only: the promissor's directed longitude (NaN for transit aspects). */
    val directedLon: Double = Double.NaN,
    /** Primary-directions only: localized "exact <date>" label shown instead of the orb. */
    val perfectionLabel: String? = null,
)

/** How far one tap moves the date. Days and longer follow the calendar, so the 5th stays the 5th and noon stays noon. */
enum class TransitStep(val labelRes: Int, private val field: Int, private val amount: Int) {
    MINUTE(R.string.step_1min,    Calendar.MINUTE,       1),
    MIN5  (R.string.step_5min,    Calendar.MINUTE,       5),
    MIN10 (R.string.step_10min,   Calendar.MINUTE,       10),
    MIN15 (R.string.step_15min,   Calendar.MINUTE,       15),
    HOUR  (R.string.step_hour,    Calendar.HOUR_OF_DAY,  1),
    DAY   (R.string.step_day,     Calendar.DAY_OF_MONTH, 1),
    WEEK  (R.string.step_week,    Calendar.DAY_OF_MONTH, 7),
    MONTH (R.string.step_month,   Calendar.MONTH,        1),
    MONTH3(R.string.step_3months, Calendar.MONTH,        3),
    YEAR  (R.string.step_year,    Calendar.YEAR,         1);

    /** [ms] moved by [steps] of these (negative = back), on the clock of [zone]. */
    fun move(ms: Long, steps: Int, zone: TimeZone): Long =
        Calendar.getInstance(zone).apply { timeInMillis = ms; add(field, amount * steps) }.timeInMillis
}

/** What the transit screen draws, in the order of its dropdown. The first two show the same data. */
enum class TransitMode { TRANSIT_WHEEL, TRANSIT_STRIP, PRIMARY_DIRECTIONS }

data class TransitUiState(
    val natalData: BirthDataEntity? = null,
    val transitAstro: AstroData? = null,
    /** The natal houses in the system chosen in Settings — the houses the transits move through. */
    val natalHouses: Houses? = null,
    val aspects: List<TransitAspect> = emptyList(),
    val allBirthData: List<BirthDataEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val dateLabel: String = "",
    val selectedStep: TransitStep = TransitStep.DAY,
    val isLive: Boolean = true,   // true = follow real time; false = manual navigation
    // ── Primary-directions mode ──
    val mode: TransitMode = TransitMode.TRANSIT_WHEEL,
    val pdHouses: Houses? = null,
    val pdNatalLongitudes: Map<String, Double> = emptyMap(),
    val pdDirected: List<PrimaryDirectionsCalculator.DirectedPosition> = emptyList(),
    val pdDirections: List<PrimaryDirectionsCalculator.PrimaryDirection> = emptyList(),
    val pdAgeYears: Double = 0.0,
    val pdCurrentArc: Double = 0.0,
)

@HiltViewModel
class TransitViewModel @Inject constructor(
    private val repository: BirthDataRepository,
    private val calculator: AstroCalculator,
    private val aspectPrefs: AspectPrefs,
    private val chartDisplayPrefs: ChartDisplayPrefs,
    private val selectedChartStore: SelectedChartStore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(TransitUiState())
    val state: StateFlow<TransitUiState> = _state.asStateFlow()

    var transitMs: Long = System.currentTimeMillis()
        private set
    // Shown and picked on the phone's own clock: it used to be UTC without a word about it, so
    // "now" in Sofia read two or three hours early.
    private val dateFmt get() = SimpleDateFormat(longDatePattern() + ", HH:mm", Locale.getDefault())

    private var refreshJob: Job? = null
    private var calcJob: Job? = null
    private val pdCalc = PrimaryDirectionsCalculator()
    private val calcMutex = Mutex()   // serialize shared SwissEph access

    // ── Primary-directions per-natal cache ─────────────────────────────────────
    // Stepping the transit date only changes the arc of direction; the equatorial chart, the house
    // cusps and the ~122-sample True-Solar-Arc converter all depend ONLY on the natal chart (+ house
    // system for the cusps). Recomputing them every step was ~137 Swiss-Eph calls and caused the ANR.
    // We cache them keyed by a natal signature so a date step costs just the 2-call directedArc.
    // Only ever read/written inside calcMutex.withLock, so no extra synchronization is needed.
    private data class PdNatalCache(
        val natalKey: String,
        val houseSystem: Char,
        val birthJd: Double,
        val eq: PrimaryDirectionsCalculator.EquatorialChart,
        val houses: Houses,
        val arcToYears: (Double) -> Double,
    )
    private var pdNatalCache: PdNatalCache? = null

    /** Signature that changes whenever the natal data that feeds the cached values changes. */
    private fun natalSignature(natal: BirthDataEntity): String =
        "${natal.id}:${natal.yearUtc}-${natal.monthUtc}-${natal.dayUtc}-${natal.hourUtc}-${natal.minutesUtc}:${natal.latitude},${natal.longitude}"

    init {
        // Follow the app-wide selected chart, so the person picked on any other screen is already
        // selected here. Falls back to the first chart when the selection is empty or was deleted.
        viewModelScope.launch {
            combine(repository.getAll(), selectedChartStore.selectedId) { list, id -> list to id }
                .collect { (list, id) ->
                    _state.value = _state.value.copy(allBirthData = list)
                    if (list.isEmpty()) return@collect
                    val wanted = list.find { it.id == id } ?: list.first()
                    if (_state.value.natalData?.id != wanted.id) {
                        _state.value = _state.value.copy(natalData = wanted)
                        calculate()
                    }
                    // Only an empty selection is filled in. An id missing from the list may be a chart
                    // saved a moment ago that Room has not delivered yet; storing the fallback would
                    // undo that choice for every screen.
                    if (id == null) selectedChartStore.select(wanted.id)
                }
        }
    }

    fun selectNatal(entity: BirthDataEntity) {
        selectedChartStore.select(entity.id)          // every screen follows this choice
        if (_state.value.natalData?.id == entity.id) return
        _state.value = _state.value.copy(natalData = entity)
        calculate()
    }

    fun selectStep(step: TransitStep) {
        _state.value = _state.value.copy(selectedStep = step)
    }

    fun setMode(mode: TransitMode) {
        if (_state.value.mode == mode) return
        _state.value = _state.value.copy(mode = mode)
        calculate()
    }

    fun goBack() {
        transitMs = _state.value.selectedStep.move(transitMs, -1, TimeZone.getDefault())
        _state.value = _state.value.copy(isLive = false)
        calculate()
    }

    fun goForward() {
        transitMs = _state.value.selectedStep.move(transitMs, 1, TimeZone.getDefault())
        _state.value = _state.value.copy(isLive = false)
        calculate()
    }

    fun goNow() {
        transitMs = System.currentTimeMillis()
        _state.value = _state.value.copy(isLive = true)
        calculate()
    }

    /** Set an explicit date and time, on the phone's clock. */
    fun setTransitDateTime(year: Int, month: Int, day: Int, hour: Int, minute: Int) {
        val cal = Calendar.getInstance().apply {
            set(year, month - 1, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }
        transitMs = cal.timeInMillis
        _state.value = _state.value.copy(isLive = false)
        calculate()
    }

    fun calculateNow() {
        if (_state.value.isLive) {
            transitMs = System.currentTimeMillis()
        }
        calculate()
    }

    private fun calculate() {
        val natal = _state.value.natalData ?: return
        val mode  = _state.value.mode
        val live  = _state.value.isLive
        val ms    = transitMs
        calcJob?.cancel()                       // the newest choice wins; ten quick taps are one calculation
        calcJob = viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                // All Swiss-Ephemeris work runs OFF the main thread (PD computes thousands of
                // positions) and is serialized — the shared SwissEph instance is not thread-safe.
                val apply: (TransitUiState) -> TransitUiState = withContext(Dispatchers.Default) {
                    calcMutex.withLock {
                        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = ms }
                        val year  = cal.get(Calendar.YEAR)
                        val month = cal.get(Calendar.MONTH) + 1
                        val day   = cal.get(Calendar.DAY_OF_MONTH)
                        val hour  = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0
                        val label = dateFmt.format(cal.time) + if (live) context.getString(R.string.now_live_label) else ""

                        if (mode == TransitMode.PRIMARY_DIRECTIONS) {
                            val pd = computePrimaryDirections(natal, year, month, day, hour)
                            ({ it.copy(
                                isLoading = false, dateLabel = label, errorMessage = null,
                                pdHouses = pd.houses, pdNatalLongitudes = pd.natal,
                                pdDirected = pd.directed, pdDirections = pd.directions, pdAgeYears = pd.age,
                                pdCurrentArc = pd.currentArc,
                            ) })
                        } else {
                            val transitAstro = calculator.calculate(year, month, day, hour, natal.latitude, natal.longitude)
                            val aspects = calculateAspects(transitAstro, natal)
                            val houses = repository.housesOf(natal)
                            ({ it.copy(
                                transitAstro = transitAstro, natalHouses = houses, aspects = aspects,
                                isLoading = false, dateLabel = label, errorMessage = null,
                            ) })
                        }
                    }
                }
                _state.value = apply(_state.value)      // on what the screen shows now, not at the start
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = e.message)
            }
        }
    }

    // ── Primary directions ────────────────────────────────────────────────────
    private data class PdResult(
        val houses: Houses,
        val natal: Map<String, Double>,
        val directed: List<PrimaryDirectionsCalculator.DirectedPosition>,
        val directions: List<PrimaryDirectionsCalculator.PrimaryDirection>,
        val age: Double,
        val currentArc: Double,
    )

    private fun computePrimaryDirections(natal: BirthDataEntity, year: Int, month: Int, day: Int, hour: Double): PdResult {
        // Reuse the natal-invariant heavy work (equatorial chart, houses, arc→years converter) across
        // date steps; rebuild only when the natal chart or the house system actually changes.
        val sig         = natalSignature(natal)
        val houseSystem = chartDisplayPrefs.houseSystemChar
        val cache = pdNatalCache?.takeIf { it.natalKey == sig && it.houseSystem == houseSystem }
            ?: run {
                val birthJd = calculator.julianDay(natal.yearUtc, natal.monthUtc, natal.dayUtc, natal.hourUtc + natal.minutesUtc / 60.0)
                PdNatalCache(
                    natalKey = sig,
                    houseSystem = houseSystem,
                    birthJd = birthJd,
                    eq = calculator.computeEquatorial(natal.yearUtc, natal.monthUtc, natal.dayUtc, natal.hourUtc, natal.minutesUtc, natal.latitude, natal.longitude),
                    houses = repository.housesOf(natal),
                    arcToYears = calculator.trueSolarArcConverter(birthJd, maxYears = 120),  // ~122 Sun-RA samples, built ONCE per natal
                ).also { pdNatalCache = it }
            }

        val birthJd = cache.birthJd
        val eq      = cache.eq
        val houses  = cache.houses
        val toYears = cache.arcToYears

        val selJd = calculator.julianDay(year, month, day, hour)
        val age   = ((selJd - birthJd) / 365.2421904).coerceAtLeast(0.0)
        val arc   = calculator.directedArc(birthJd, age)   // the only date-dependent Swiss-Eph work (2 calls)

        // Bodies included per the "displayed aspects of objects" settings.
        // Sun..Pluto are always on; Chiron/Lilith/Rahu and the angles are toggleable.
        val planetLon = LinkedHashMap<String, Double>().apply {
            put("sun", natal.sunD); put("moon", natal.moonD); put("mercury", natal.mercuryD)
            put("venus", natal.venusD); put("mars", natal.marsD); put("jupiter", natal.jupiterD)
            put("saturn", natal.saturnD); put("uranus", natal.uranusD); put("neptune", natal.neptuneD)
            put("pluto", natal.plutoD)
            if (aspectPrefs.includeChiron) put("chiron", natal.chironD)
            if (aspectPrefs.includeRahu)   put("rahu", natal.rahuD)
            if (aspectPrefs.includeLilith) put("lilith", natal.lilithD)
        }
        val angles = LinkedHashMap<String, Double>().apply {
            if (aspectPrefs.includeAsc) put("asc", houses.ascendant)
            if (aspectPrefs.includeMc)  put("mc", houses.midheaven)
            if (aspectPrefs.includeDsc) put("desc", houses.descendant)
            if (aspectPrefs.includeIc)  put("ic", houses.imumCoeli)
        }
        val allLon = LinkedHashMap(planetLon).apply { putAll(angles) }
        val directed = pdCalc.directedPositions(planetLon, eq.obliquity, arc)
        val directions = pdCalc.calculate(
            eq = eq, longitudes = allLon,
            promissors = planetLon.keys.toList(),
            significators = allLon.keys.toList(),
            arcToYears = toYears,
            includeConverse = true, maxYears = 120.0,
        )
        return PdResult(houses, allLon, directed, directions, age, arc)
    }

    fun startLiveRefresh() {
        // A date picked by hand is not recalculated by the loop below, yet the house system may have
        // changed in Settings meanwhile — and the houses follow it.
        if (!_state.value.isLive && _state.value.mode != TransitMode.PRIMARY_DIRECTIONS) calculate()
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            while (isActive) {
                if (_state.value.isLive) {
                    transitMs = System.currentTimeMillis()
                    calculate()
                }
                delay(60_000)
            }
        }
    }

    fun stopLiveRefresh() { refreshJob?.cancel() }

    // ── Aspect calculation ────────────────────────────────────────────────────
    private fun calculateAspects(transit: AstroData, natal: BirthDataEntity): List<TransitAspect> {
        val natalPlanets = extractNatalPlanets(natal)
        val orb = TransitTimeline.TRANSIT_ORB_DEG      // same orb the aspect timeline scans with
        val aspectDefs = listOf(
            Triple(0, "Conjunction", orb), Triple(60, "Sextile", orb),
            Triple(90, "Square", orb),    Triple(120, "Trine", orb),
            Triple(150, "Quincunx", orb), Triple(180, "Opposition", orb)
        )
        // Mirror all filters from the chart view so the list stays in sync
        val aspectPrefs = context.getSharedPreferences("aspect_settings", Context.MODE_PRIVATE)
        val excluded = buildSet<String> {
            if (!aspectPrefs.getBoolean("chiron", true)) add("chiron")
            if (!aspectPrefs.getBoolean("lilith", true)) add("lilith")
            if (!aspectPrefs.getBoolean("rahu",   true)) add("rahu")
        }
        val hidePersonal = aspectPrefs.getBoolean("hide_personal_transits", false)
        val personalKeys = setOf("sun", "moon", "mercury", "venus", "mars")
        val filteredNatalPlanets = natalPlanets.filterKeys { it !in excluded }

        val result = mutableListOf<TransitAspect>()
        for (tPlanet in Planet.values()) {
            if (tPlanet.key in excluded) continue
            if (hidePersonal && tPlanet.key in personalKeys) continue
            val tPos = transit.planets[tPlanet.key] ?: continue
            for ((nKey, nDeg) in filteredNatalPlanets) {
                for ((aspectDeg, aspectName, maxOrb) in aspectDefs) {
                    val diff = angleDiff(tPos.absoluteDegree, nDeg)
                    val orb  = abs(diff - aspectDeg).let { minOf(it, abs(diff - (360 - aspectDeg))) }
                    if (orb <= maxOrb) {
                        result += TransitAspect(tPlanet.key, nKey, aspectName,
                            Math.round(orb * 10.0) / 10.0,
                            TransitTimeline.isApplying(tPos.absoluteDegree, tPos.speed, nDeg, aspectDeg),
                            aspectDeg)
                    }
                }
            }
        }
        return result.sortedBy { it.orb }
    }

    private fun angleDiff(a: Double, b: Double): Double {
        val raw = abs(a - b) % 360.0; return if (raw > 180) 360 - raw else raw
    }

    private fun extractNatalPlanets(natal: BirthDataEntity): Map<String, Double> = mapOf(
        "sun" to natal.sunD, "moon" to natal.moonD, "mercury" to natal.mercuryD,
        "venus" to natal.venusD, "mars" to natal.marsD, "jupiter" to natal.jupiterD,
        "saturn" to natal.saturnD, "uranus" to natal.uranusD, "neptune" to natal.neptuneD,
        "pluto" to natal.plutoD, "chiron" to natal.chironD, "rahu" to natal.rahuD,
        "lilith" to natal.lilithD
    )
}
