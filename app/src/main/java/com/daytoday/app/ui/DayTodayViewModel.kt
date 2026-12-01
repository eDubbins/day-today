package com.daytoday.app.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.daytoday.app.data.local.BehaviorEntity
import com.daytoday.app.data.local.BehaviorLogEntity
import com.daytoday.app.data.local.BehaviorLogWithTitle
import com.daytoday.app.data.local.CastleRoomEntity
import com.daytoday.app.data.local.DailyRunEntity
import com.daytoday.app.data.local.DayTodayDatabase
import com.daytoday.app.data.local.RegionalMapTileEntity
import com.daytoday.app.data.local.SeedData
import com.daytoday.app.domain.BehaviorCategory
import com.daytoday.app.domain.BehaviorInsightItem
import com.daytoday.app.domain.CastleBlueprintShifter
import com.daytoday.app.domain.CastleTierInfo
import com.daytoday.app.domain.DataPortabilityService
import com.daytoday.app.domain.DayTodayBackupSnapshot
import com.daytoday.app.domain.EnergyModality
import com.daytoday.app.domain.FloatingParticle
import com.daytoday.app.domain.MomentumPhysicsEngine
import com.daytoday.app.domain.PredictiveAnalyticsEngine
import com.daytoday.app.domain.RegionalMapGenerator
import com.daytoday.app.domain.RunPhase
import com.daytoday.app.domain.SceneMode
import com.daytoday.app.domain.ShiftedCastleBlueprint
import com.daytoday.app.domain.WeatherDragState
import com.daytoday.app.domain.WindowTimeOfDay
import com.daytoday.app.ui.renderer.ProceduralSceneRenderer
import com.daytoday.app.ui.renderer.SceneRenderState
import com.daytoday.app.ui.renderer.SceneRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.UUID
import kotlin.random.Random

enum class AppTab(val label: String) {
    EXPEDITION("Daily Run"),
    WORLD_MAP("World Map"),
    INSIGHTS("Insights & Data")
}

data class DayTodayUiState(
    val isLoading: Boolean = true,
    val activeTab: AppTab = AppTab.EXPEDITION,
    val currentLogicalDate: String = "",
    val runPhase: RunPhase = RunPhase.DAWN_CHECKIN,
    val activeRun: DailyRunEntity? = null,
    val yesterdayRun: DailyRunEntity? = null,
    val yesterdayLogs: List<BehaviorLogWithTitle> = emptyList(),
    val todayLogs: List<BehaviorLogWithTitle> = emptyList(),

    // Dawn Check-In Draft State
    val draftRestedness: Int = 3,
    val draftModality: EnergyModality = EnergyModality.CENTERED,
    val draftStrength: Int = 3,
    val draftSleepNotes: String = "",
    val previewTemporalMultiplier: Double = 1.0,

    // Castle Blueprint, Awakening Montage & Bedtime Transition
    val castleBlueprint: ShiftedCastleBlueprint? = null,
    val selectedCastleRoom: CastleRoomEntity? = null,
    val montageProgress: Float = 0f,
    val bedtimeProgress: Float = 0f,

    // Daytime Expedition Physics & Quick-Tap Palette
    val velocity: Double = MomentumPhysicsEngine.V_MIN,
    val totalDistance: Double = 0.0,
    val fireStabilized: Boolean = false,
    val viceDragSecondsRemaining: Float = 0f,
    val weatherDrag: WeatherDragState = WeatherDragState.CLEAR,
    val sceneState: SceneRenderState = SceneRenderState(),
    val quickBarBehaviors: List<BehaviorEntity> = emptyList(),
    val pinnedQuickBarIds: Set<String> = emptySet(),
    val quickTapBehaviors: List<BehaviorEntity> = emptyList(),
    val allBehaviors: List<BehaviorEntity> = emptyList(),

    // Drawers / Dialogs
    val showMorningCatchUpSheet: Boolean = false,
    val showBehaviorLibrarySheet: Boolean = false,
    val showQuickBarEditorSheet: Boolean = false,
    val showCreateBehaviorDialog: Boolean = false,
    val showEveningReturnDialog: Boolean = false,
    val showStudyJournalSheet: Boolean = false,
    val showPortabilityDialog: Boolean = false,

    // Regional Map & Predictive Insights
    val mapTiles: List<RegionalMapTileEntity> = emptyList(),
    val lastUnlockedTile: RegionalMapTileEntity? = null,
    val insightItems: List<BehaviorInsightItem> = emptyList(),
    val allRunsCount: Int = 0,
    val statusBannerMessage: String? = null
)

class DayTodayViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DayTodayDatabase.getInstance(application)
    private val dao = db.dayTodayDao()

    val sceneRenderer: SceneRenderer = ProceduralSceneRenderer()

    private val _uiState = MutableStateFlow(DayTodayUiState())
    val uiState: StateFlow<DayTodayUiState> = _uiState.asStateFlow()

    private var particleSeq = 0L
    private var lastDistancePersistTimeMs = 0L
    private val finalizeBedtimeMutex = Mutex()
    private val testPrefs = application.getSharedPreferences("daytoday_test_prefs", Context.MODE_PRIVATE)
    private var testDayOffsetDays: Long
        get() = testPrefs.getLong("test_day_offset_days", 0L)
        set(value) {
            testPrefs.edit().putLong("test_day_offset_days", value).apply()
        }
    private val quickBarPrefs = application.getSharedPreferences("daytoday_quick_bar_prefs", Context.MODE_PRIVATE)
    private val pinnedQuickBarIdsFlow = MutableStateFlow(loadInitialQuickBarIds())
    private var dateStreamsJob: Job? = null
    private var insightsStreamJob: Job? = null

    private fun loadInitialQuickBarIds(): List<String> {
        val initialized = quickBarPrefs.getBoolean("quick_bar_initialized", false)
        if (!initialized) {
            val defaults = listOf("seed_medication", "seed_hygiene", "seed_wind_down")
            quickBarPrefs.edit()
                .putBoolean("quick_bar_initialized", true)
                .putString("pinned_quick_bar_ids_csv", defaults.joinToString(","))
                .apply()
            return defaults
        }
        val raw = quickBarPrefs.getString("pinned_quick_bar_ids_csv", "").orEmpty()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }

    private fun savePinnedQuickBarIds(ids: List<String>) {
        val clean = ids.distinct()
        quickBarPrefs.edit()
            .putBoolean("quick_bar_initialized", true)
            .putString("pinned_quick_bar_ids_csv", clean.joinToString(","))
            .apply()
        pinnedQuickBarIdsFlow.value = clean
    }

    init {
        initializeApp()
        startPhysicsAndClockLoop()
    }

    /**
     * Logical run day cuts over at 4:00 AM local time so late-night activity before
     * 4:00 AM still belongs to the prior calendar run before the 4:00 AM fail-safe.
     */
    private fun currentLogicalDate(now: LocalDateTime = LocalDateTime.now()): LocalDate {
        val base = if (now.hour < 4) now.toLocalDate().minusDays(1) else now.toLocalDate()
        return base.plusDays(testDayOffsetDays)
    }

    private fun initializeApp() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                DayTodayDatabase.seedIfEmpty(dao)
                performFourAmAutoRollover()
            }

            val todayDate = currentLogicalDate().toString()
            val yesterdayDate = currentLogicalDate().minusDays(1).toString()

            observeDatabaseStreams(todayDate, yesterdayDate)
            loadInitialRunState(todayDate, yesterdayDate)
        }
    }

    private suspend fun performFourAmAutoRollover() {
        val currentLogical = currentLogicalDate().toString()
        val staleActiveRuns = dao.getActiveRuns().filter { it.date < currentLogical }
        if (staleActiveRuns.isEmpty()) return

        var currentTiles = dao.getAllMapTiles().toMutableList()
        for (stale in staleActiveRuns) {
            val modality = EnergyModality.fromCode(stale.energyModality)
            val resolvedTileId = stale.exploredTileId ?: run {
                val newTile = RegionalMapGenerator.uncoverNextTile(
                    existingTiles = currentTiles,
                    modality = modality,
                    unlockedOnDate = stale.date
                )
                dao.upsertMapTile(newTile)
                currentTiles.add(newTile)
                newTile.id
            }

            val fourAmMillis = runCatching {
                LocalDate.parse(stale.date).plusDays(1)
                    .atTime(4, 0)
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
            }.getOrDefault(System.currentTimeMillis())

            dao.upsertRun(
                stale.copy(
                    exploredTileId = resolvedTileId,
                    returnHomeTimestamp = stale.returnHomeTimestamp ?: fourAmMillis,
                    isCompleted = 1,
                    autoClosed = 1
                )
            )
        }
        recomputeAnalyticsInBackground()
    }

    private fun observeDatabaseStreams(todayDate: String, yesterdayDate: String) {
        val fourteenDaysAgoMs = System.currentTimeMillis() - (14L * 24L * 60L * 60L * 1000L)

        dateStreamsJob?.cancel()
        dateStreamsJob = viewModelScope.launch {
            val primaryStream = combine(
                dao.observeAllBehaviors(),
                dao.observeRollingBehaviorFrequency(fourteenDaysAgoMs),
                dao.observeLogsForRun(todayDate)
            ) { allBehaviors, freqRows, todayLogs ->
                Triple(allBehaviors, freqRows, todayLogs)
            }
            val secondaryStream = combine(
                dao.observeLogsForRun(yesterdayDate),
                dao.observeAllMapTiles(),
                pinnedQuickBarIdsFlow
            ) { yesterdayLogs, tiles, pinnedIds ->
                Triple(yesterdayLogs, tiles, pinnedIds)
            }
            combine(primaryStream, secondaryStream) { primary, secondary ->
                val (allBehaviors, freqRows, todayLogs) = primary
                val (yesterdayLogs, tiles, pinnedIds) = secondary
                val byId = allBehaviors.associateBy { it.id }
                val quickBar = pinnedIds.mapNotNull { byId[it] }
                val pinnedSet = quickBar.map { it.id }.toSet()
                val quickTap = computeQuickTapPalette(
                    allBehaviors = allBehaviors,
                    rankedIds14d = freqRows.map { it.behaviorId },
                    excludedIds = pinnedSet
                )
                QuadruplePlusTiles(
                    allBehaviors = allBehaviors,
                    quickBar = quickBar,
                    pinnedIds = pinnedSet,
                    quickTap = quickTap,
                    todayLogs = todayLogs,
                    yesterdayLogs = yesterdayLogs,
                    tiles = tiles
                )
            }.collect { bundle ->
                _uiState.update { state ->
                    state.copy(
                        allBehaviors = bundle.allBehaviors,
                        quickBarBehaviors = bundle.quickBar,
                        pinnedQuickBarIds = bundle.pinnedIds,
                        quickTapBehaviors = bundle.quickTap,
                        todayLogs = bundle.todayLogs,
                        yesterdayLogs = bundle.yesterdayLogs,
                        mapTiles = bundle.tiles
                    )
                }
            }
        }

        insightsStreamJob?.cancel()
        insightsStreamJob = viewModelScope.launch {
            combine(
                dao.observeAllRunsDesc(),
                dao.observeAllBehaviors(),
                dao.observeAllPredictiveMetrics()
            ) { runs, behaviors, metrics ->
                Triple(runs, behaviors, metrics)
            }.collect { (runs, behaviors, metrics) ->
                val logs = withContext(Dispatchers.IO) { dao.getAllBehaviorLogs() }
                val insights = PredictiveAnalyticsEngine.buildInsightItems(
                    runs = runs,
                    behaviors = behaviors,
                    logs = logs,
                    metrics = metrics
                )
                _uiState.update { state ->
                    state.copy(
                        insightItems = insights,
                        allRunsCount = runs.size
                    )
                }
            }
        }
    }

    private data class QuadruplePlusTiles(
        val allBehaviors: List<BehaviorEntity>,
        val quickBar: List<BehaviorEntity>,
        val pinnedIds: Set<String>,
        val quickTap: List<BehaviorEntity>,
        val todayLogs: List<BehaviorLogWithTitle>,
        val yesterdayLogs: List<BehaviorLogWithTitle>,
        val tiles: List<RegionalMapTileEntity>
    )

    private fun computeQuickTapPalette(
        allBehaviors: List<BehaviorEntity>,
        rankedIds14d: List<String>,
        excludedIds: Set<String> = emptySet()
    ): List<BehaviorEntity> {
        val eligible = allBehaviors.filter { it.id !in excludedIds }
        if (eligible.isEmpty()) return emptyList()
        val byId = eligible.associateBy { it.id }
        val ordered = LinkedHashMap<String, BehaviorEntity>()

        // 1. Rolling 14-day frequency order (most-used in last 14 days first)
        for (id in rankedIds14d) {
            byId[id]?.let { ordered[id] = it }
        }

        // 2. Day-1 starter staples next so brand-new runs begin with curated core habits
        for (starterId in SeedData.DAY_1_STARTER_IDS) {
            if (starterId !in ordered) {
                byId[starterId]?.let { ordered[starterId] = it }
            }
        }

        // 3. Remaining behaviors ranked by overall usageCount descending, then title
        eligible
            .filter { it.id !in ordered }
            .sortedWith(compareByDescending<BehaviorEntity> { it.usageCount }.thenBy { it.title })
            .forEach { behavior -> ordered[behavior.id] = behavior }

        return ordered.values.toList()
    }

    private suspend fun loadInitialRunState(todayDate: String, yesterdayDate: String) {
        val (todayRun, yesterdayRun, rooms, allTiles) = withContext(Dispatchers.IO) {
            val t = dao.getRunByDate(todayDate)
            val y = dao.getRunByDate(yesterdayDate)
            val r = dao.getAllCastleRooms()
            val tiles = dao.getAllMapTiles()
            QuadRunData(t, y, r, tiles)
        }

        val blueprint = CastleBlueprintShifter.generateBlueprintForDate(todayDate, rooms)
        val tMult = MomentumPhysicsEngine.computeTemporalMultiplier(LocalTime.now())

        val initialPhase = when {
            todayRun == null -> RunPhase.YESTERDAY_REVIEW
            todayRun.isCompleted == 1 -> RunPhase.SLEEPING_QUARTERS
            todayRun.startingRoomId == null -> RunPhase.CASTLE_BLUEPRINT
            else -> RunPhase.DAY_EXPEDITION
        }

        val initialVelocity = if (todayRun != null && initialPhase == RunPhase.DAY_EXPEDITION) {
            val dawnLocalTime = todayRun.dawnTimestamp?.let {
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalTime()
            } ?: LocalTime.now()
            MomentumPhysicsEngine.computeInitialVelocity(dawnLocalTime, todayRun.startingTier)
        } else {
            MomentumPhysicsEngine.V_MIN
        }

        val initialMode = when (initialPhase) {
            RunPhase.YESTERDAY_REVIEW,
            RunPhase.DAWN_CHECKIN,
            RunPhase.CASTLE_BLUEPRINT -> SceneMode.COZY_BEDROOM
            RunPhase.AWAKENING_MONTAGE -> SceneMode.AWAKENING_MONTAGE
            RunPhase.DAY_EXPEDITION -> SceneMode.BIOME_EXPEDITION
            RunPhase.CASTLE_STUDY -> SceneMode.CASTLE_STUDY_LOUNGE
            RunPhase.BEDTIME_MONTAGE -> SceneMode.BEDTIME_TRANSITION
            RunPhase.SLEEPING_QUARTERS -> SceneMode.SLEEPING_BEDROOM
        }

        val activeModality = EnergyModality.fromCode(todayRun?.energyModality)
        val activeTile = todayRun?.exploredTileId?.let { id -> allTiles.firstOrNull { it.id == id } }
        val windowTod = WindowTimeOfDay.fromHour(LocalTime.now().hour)

        _uiState.update { state ->
            state.copy(
                isLoading = false,
                currentLogicalDate = todayDate,
                runPhase = initialPhase,
                activeRun = todayRun,
                yesterdayRun = yesterdayRun,
                previewTemporalMultiplier = tMult,
                castleBlueprint = blueprint,
                selectedCastleRoom = rooms.firstOrNull { it.id == todayRun?.startingRoomId },
                velocity = initialVelocity,
                totalDistance = todayRun?.totalDistance ?: 0.0,
                lastUnlockedTile = activeTile,
                sceneState = state.sceneState.copy(
                    mode = initialMode,
                    biome = activeModality.biome,
                    energyStrength = todayRun?.energyStrength ?: 3,
                    velocity = initialVelocity,
                    startingTier = todayRun?.startingTier ?: 3,
                    windowTimeOfDay = windowTod
                )
            )
        }
    }

    private data class QuadRunData(
        val todayRun: DailyRunEntity?,
        val yesterdayRun: DailyRunEntity?,
        val rooms: List<CastleRoomEntity>,
        val tiles: List<RegionalMapTileEntity>
    )

    private fun startPhysicsAndClockLoop() {
        viewModelScope.launch {
            var lastTickMs = System.currentTimeMillis()
            var lastRolloverCheckMs = lastTickMs
            while (true) {
                delay(33L) // ~30fps smooth pixel motion & low battery footprint
                val nowMs = System.currentTimeMillis()
                val dt = ((nowMs - lastTickMs).coerceIn(1L, 120L)) / 1000f
                lastTickMs = nowMs

                // Check 4:00 AM logical day boundary once every 60s
                if (nowMs - lastRolloverCheckMs > 60_000L) {
                    lastRolloverCheckMs = nowMs
                    val expectedDate = currentLogicalDate().toString()
                    if (expectedDate != _uiState.value.currentLogicalDate && _uiState.value.currentLogicalDate.isNotEmpty()) {
                        initializeApp()
                    }
                }

                val windowTod = WindowTimeOfDay.fromHour(LocalTime.now().hour)
                val prevPhase = _uiState.value.runPhase

                _uiState.update { state ->
                    val nextClock = state.sceneState.animClockSeconds + dt
                    val activeParticles = state.sceneState.particles
                        .mapNotNull { p ->
                            val nextP = p.progress + dt * 0.75f
                            if (nextP >= 1f) null else p.copy(progress = nextP)
                        }

                    when (state.runPhase) {
                        RunPhase.AWAKENING_MONTAGE -> {
                            val durationSec = CastleTierInfo.montageDurationSecondsForTier(state.activeRun?.startingTier ?: 3)
                            val nextMontage = (state.montageProgress + dt / durationSec).coerceAtMost(1f)
                            val finished = nextMontage >= 1f
                            state.copy(
                                runPhase = if (finished) RunPhase.DAY_EXPEDITION else RunPhase.AWAKENING_MONTAGE,
                                montageProgress = nextMontage,
                                sceneState = state.sceneState.copy(
                                    mode = if (finished) SceneMode.BIOME_EXPEDITION else SceneMode.AWAKENING_MONTAGE,
                                    animClockSeconds = nextClock,
                                    montageProgress = nextMontage,
                                    windowTimeOfDay = windowTod,
                                    particles = activeParticles
                                )
                            )
                        }

                        RunPhase.DAY_EXPEDITION -> {
                            val modality = EnergyModality.fromCode(state.activeRun?.energyModality)
                            val nextDragSec = (state.viceDragSecondsRemaining - dt).coerceAtLeast(0f)
                            val nextWeather = if (nextDragSec > 0f) state.weatherDrag else WeatherDragState.CLEAR
                            val nextVelocity = MomentumPhysicsEngine.stepVelocityDecay(
                                currentVelocity = state.velocity,
                                dtSeconds = dt,
                                modality = modality,
                                viceDragActive = nextDragSec > 0f,
                                fireStabilized = state.fireStabilized
                            )
                            val distDelta = MomentumPhysicsEngine.distanceDeltaForFrame(nextVelocity, dt)
                            val nextDistance = state.totalDistance + distDelta
                            val nextScroll = state.sceneState.scrollOffset + (nextVelocity.toFloat() * dt * 26f)

                            if (nowMs - lastDistancePersistTimeMs > 5000L && state.activeRun != null) {
                                lastDistancePersistTimeMs = nowMs
                                persistDistance(state.activeRun, nextDistance)
                            }

                            state.copy(
                                velocity = nextVelocity,
                                totalDistance = nextDistance,
                                viceDragSecondsRemaining = nextDragSec,
                                weatherDrag = nextWeather,
                                sceneState = state.sceneState.copy(
                                    mode = SceneMode.BIOME_EXPEDITION,
                                    biome = modality.biome,
                                    energyStrength = state.activeRun?.energyStrength ?: 3,
                                    velocity = nextVelocity,
                                    scrollOffset = nextScroll,
                                    animClockSeconds = nextClock,
                                    windowTimeOfDay = windowTod,
                                    weatherDrag = nextWeather,
                                    particles = activeParticles
                                )
                            )
                        }

                        RunPhase.CASTLE_STUDY -> {
                            state.copy(
                                sceneState = state.sceneState.copy(
                                    mode = SceneMode.CASTLE_STUDY_LOUNGE,
                                    biome = EnergyModality.fromCode(state.activeRun?.energyModality).biome,
                                    animClockSeconds = nextClock,
                                    windowTimeOfDay = windowTod,
                                    particles = activeParticles
                                )
                            )
                        }

                        RunPhase.BEDTIME_MONTAGE -> {
                            val nextBedtime = (state.bedtimeProgress + dt / 3.2f).coerceAtMost(1f)
                            val finished = nextBedtime >= 1f
                            state.copy(
                                runPhase = if (finished) RunPhase.SLEEPING_QUARTERS else RunPhase.BEDTIME_MONTAGE,
                                bedtimeProgress = nextBedtime,
                                sceneState = state.sceneState.copy(
                                    mode = if (finished) SceneMode.SLEEPING_BEDROOM else SceneMode.BEDTIME_TRANSITION,
                                    animClockSeconds = nextClock,
                                    bedtimeProgress = nextBedtime,
                                    windowTimeOfDay = windowTod,
                                    particles = activeParticles
                                )
                            )
                        }

                        else -> {
                            val targetMode = if (state.runPhase == RunPhase.SLEEPING_QUARTERS) {
                                SceneMode.SLEEPING_BEDROOM
                            } else {
                                SceneMode.COZY_BEDROOM
                            }
                            state.copy(
                                previewTemporalMultiplier = MomentumPhysicsEngine.computeTemporalMultiplier(LocalTime.now()),
                                sceneState = state.sceneState.copy(
                                    mode = targetMode,
                                    animClockSeconds = nextClock,
                                    windowTimeOfDay = windowTod,
                                    particles = activeParticles
                                )
                            )
                        }
                    }
                }

                if (prevPhase == RunPhase.BEDTIME_MONTAGE && _uiState.value.runPhase == RunPhase.SLEEPING_QUARTERS) {
                    finalizeBedtimeSeal()
                }
            }
        }
    }

    private fun persistDistance(run: DailyRunEntity, distance: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateRunDistance(run.date, distance)
        }
    }

    // --- Navigation & Modals ---

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setMorningCatchUpOpen(open: Boolean) {
        _uiState.update { it.copy(showMorningCatchUpSheet = open) }
    }

    fun setBehaviorLibraryOpen(open: Boolean) {
        _uiState.update { it.copy(showBehaviorLibrarySheet = open) }
    }

    fun setQuickBarEditorOpen(open: Boolean) {
        _uiState.update { it.copy(showQuickBarEditorSheet = open) }
    }

    fun proceedFromYesterdayReviewToDawnCheckIn() {
        _uiState.update {
            it.copy(
                runPhase = RunPhase.DAWN_CHECKIN,
                showMorningCatchUpSheet = false
            )
        }
    }

    fun returnToYesterdayReview() {
        _uiState.update {
            it.copy(
                runPhase = RunPhase.YESTERDAY_REVIEW,
                showMorningCatchUpSheet = false
            )
        }
    }

    fun removeYesterdayLogById(logId: String, behaviorId: String) {
        viewModelScope.launch {
            val yesterdayDate = currentLogicalDate().minusDays(1).toString()
            withContext(Dispatchers.IO) {
                dao.deleteBehaviorLogById(logId)
                dao.decrementBehaviorUsage(behaviorId)
                recomputeAnalyticsInBackground()
            }
            _uiState.update {
                it.copy(statusBannerMessage = "Removed event occurrence from yesterday ($yesterdayDate).")
            }
        }
    }

    fun setCreateBehaviorOpen(open: Boolean) {
        _uiState.update { it.copy(showCreateBehaviorDialog = open) }
    }

    fun setEveningReturnOpen(open: Boolean) {
        _uiState.update { it.copy(showEveningReturnDialog = open) }
    }

    fun setStudyJournalOpen(open: Boolean) {
        _uiState.update { it.copy(showStudyJournalSheet = open) }
    }

    fun setPortabilityDialogOpen(open: Boolean) {
        _uiState.update { it.copy(showPortabilityDialog = open) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    // --- Phase 1: Dawn Check-In & Morning Catch-Up (T-1 Attribution + sleep_notes) ---

    fun updateDraftRestedness(rating: Int) {
        _uiState.update { it.copy(draftRestedness = rating.coerceIn(1, 5)) }
    }

    fun updateDraftModality(modality: EnergyModality) {
        _uiState.update { it.copy(draftModality = modality) }
    }

    fun updateDraftStrength(strength: Int) {
        _uiState.update { it.copy(draftStrength = strength.coerceIn(1, 5)) }
    }

    fun updateDraftSleepNotes(notes: String) {
        _uiState.update { it.copy(draftSleepNotes = notes) }
    }

    /**
     * Logs a lingering late-night behavior from the Morning Catch-Up Drawer attributed
     * strictly to yesterday's run (T-1) so T+1 predictive correlations remain accurate.
     */
    fun logCatchUpBehaviorForYesterday(behavior: BehaviorEntity) {
        viewModelScope.launch {
            val yesterdayDate = currentLogicalDate().minusDays(1).toString()
            withContext(Dispatchers.IO) {
                var yesterday = dao.getRunByDate(yesterdayDate)
                if (yesterday == null) {
                    yesterday = DailyRunEntity(
                        date = yesterdayDate,
                        restednessRating = 3,
                        energyModality = EnergyModality.CENTERED.code,
                        energyStrength = 3,
                        startingTier = 3,
                        isCompleted = 1,
                        autoClosed = 1
                    )
                    dao.upsertRun(yesterday)
                }
                val log = BehaviorLogEntity(
                    id = UUID.randomUUID().toString(),
                    runDate = yesterdayDate,
                    behaviorId = behavior.id,
                    loggedAt = System.currentTimeMillis(),
                    impulseApplied = behavior.baseWeight
                )
                dao.insertBehaviorLog(log)
                dao.incrementBehaviorUsage(behavior.id)
                recomputeAnalyticsInBackground()
            }
            _uiState.update {
                it.copy(statusBannerMessage = "Logged '${behavior.title}' to yesterday ($yesterdayDate).")
            }
        }
    }

    fun submitDawnCheckIn() {
        viewModelScope.launch {
            val state = _uiState.value
            val todayDate = state.currentLogicalDate.ifEmpty { currentLogicalDate().toString() }
            val nowMs = System.currentTimeMillis()
            val run = DailyRunEntity(
                date = todayDate,
                dawnTimestamp = nowMs,
                restednessRating = state.draftRestedness,
                energyModality = state.draftModality.code,
                energyStrength = state.draftStrength,
                startingTier = state.activeRun?.startingTier ?: 3,
                sleepNotes = state.draftSleepNotes.trim().ifEmpty { null },
                isCompleted = 0
            )
            val rooms = withContext(Dispatchers.IO) {
                dao.upsertRun(run)
                dao.getAllCastleRooms()
            }
            val blueprint = CastleBlueprintShifter.generateBlueprintForDate(todayDate, rooms)
            _uiState.update {
                it.copy(
                    activeRun = run,
                    runPhase = RunPhase.CASTLE_BLUEPRINT,
                    castleBlueprint = blueprint,
                    sceneState = it.sceneState.copy(
                        mode = SceneMode.COZY_BEDROOM,
                        biome = state.draftModality.biome,
                        energyStrength = state.draftStrength
                    )
                )
            }
        }
    }

    // --- Phase 2: Castle Room Selection & Awakening Montage ---

    fun selectCastleRoomAndAwaken(room: CastleRoomEntity) {
        viewModelScope.launch {
            val currentRun = _uiState.value.activeRun ?: return@launch
            val dawnTime = currentRun.dawnTimestamp?.let {
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalTime()
            } ?: LocalTime.now()

            val initialV0 = MomentumPhysicsEngine.computeInitialVelocity(dawnTime, room.tier)
            val initialDistance = if (currentRun.totalDistance > 0.0) {
                currentRun.totalDistance
            } else {
                MomentumPhysicsEngine.computeInitialDistance(dawnTime, room.tier)
            }
            val updatedRun = currentRun.copy(
                startingTier = room.tier,
                startingRoomId = room.id,
                totalDistance = initialDistance
            )
            withContext(Dispatchers.IO) {
                dao.upsertRun(updatedRun)
            }

            _uiState.update {
                it.copy(
                    activeRun = updatedRun,
                    selectedCastleRoom = room,
                    runPhase = RunPhase.AWAKENING_MONTAGE,
                    montageProgress = 0f,
                    velocity = initialV0,
                    totalDistance = initialDistance,
                    sceneState = it.sceneState.copy(
                        mode = SceneMode.AWAKENING_MONTAGE,
                        startingTier = room.tier,
                        montageProgress = 0f,
                        velocity = initialV0
                    )
                )
            }
        }
    }

    fun skipAwakeningMontage() {
        _uiState.update { state ->
            if (state.runPhase != RunPhase.AWAKENING_MONTAGE) return@update state
            state.copy(
                runPhase = RunPhase.DAY_EXPEDITION,
                montageProgress = 1f,
                sceneState = state.sceneState.copy(
                    mode = SceneMode.BIOME_EXPEDITION,
                    montageProgress = 1f
                )
            )
        }
    }

    // --- Phase 3: Zero-Confirmation Behavior Logging & Ad-Hoc Creation ---

    fun logBehavior(behavior: BehaviorEntity) {
        viewModelScope.launch {
            val state = _uiState.value
            val run = state.activeRun ?: return@launch
            val category = BehaviorCategory.fromCode(behavior.category)
            val modality = EnergyModality.fromCode(run.energyModality)

            val result = MomentumPhysicsEngine.applyBehaviorImpulse(
                currentVelocity = state.velocity,
                category = category,
                baseWeight = behavior.baseWeight,
                modality = modality
            )

            val isVice = category == BehaviorCategory.VICE || behavior.baseWeight < 0
            val nextWeather = if (isVice) {
                listOf(WeatherDragState.MIST, WeatherDragState.OVERCAST, WeatherDragState.LIGHT_RAIN).random()
            } else {
                WeatherDragState.CLEAR
            }
            val nextDragSec = if (isVice) 12f else 0f

            val nextDistance = state.totalDistance + result.distanceGain
            val sign = if (result.impulseApplied >= 0) "+" else ""
            val label = buildString {
                append(sign)
                append(String.format("%.1f", result.impulseApplied))
                if (result.recoveryBoostTriggered) append(" CARE 1.5x!")
                else if (result.stabilizationTriggered && modality == EnergyModality.FIRE) append(" STEADY")
            }

            val particle = FloatingParticle(
                id = ++particleSeq,
                label = label,
                isPositive = !isVice,
                isRecoveryBoost = result.recoveryBoostTriggered,
                xFraction = 0.22f + (Random.nextFloat() * 0.48f),
                progress = 0f
            )

            _uiState.update { cur ->
                cur.copy(
                    velocity = result.newVelocity,
                    totalDistance = nextDistance,
                    activeRun = cur.activeRun?.copy(totalDistance = nextDistance),
                    fireStabilized = cur.fireStabilized || result.stabilizationTriggered,
                    viceDragSecondsRemaining = nextDragSec,
                    weatherDrag = nextWeather,
                    sceneState = cur.sceneState.copy(
                        velocity = result.newVelocity,
                        weatherDrag = nextWeather,
                        particles = cur.sceneState.particles + particle
                    )
                )
            }

            withContext(Dispatchers.IO) {
                dao.insertBehaviorLog(
                    BehaviorLogEntity(
                        id = UUID.randomUUID().toString(),
                        runDate = run.date,
                        behaviorId = behavior.id,
                        loggedAt = System.currentTimeMillis(),
                        impulseApplied = result.impulseApplied
                    )
                )
                dao.incrementBehaviorUsage(behavior.id)
                dao.updateRunDistance(run.date, nextDistance)
                recomputeAnalyticsInBackground()
            }
        }
    }

    fun createAndMaybeLogBehavior(
        title: String,
        category: BehaviorCategory,
        saveToLibrary: Boolean,
        logImmediately: Boolean
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return

        viewModelScope.launch {
            val weight = when (category) {
                BehaviorCategory.SELF_CARE -> 1.2
                BehaviorCategory.EXECUTION -> 1.2
                BehaviorCategory.PLAY -> 1.1
                BehaviorCategory.VICE -> -1.2
            }
            val newBehavior = BehaviorEntity(
                id = "custom_${UUID.randomUUID()}",
                title = cleanTitle,
                category = category.code,
                baseWeight = weight,
                usageCount = 0,
                createdAt = System.currentTimeMillis()
            )
            if (saveToLibrary || logImmediately) {
                withContext(Dispatchers.IO) {
                    dao.upsertBehavior(newBehavior)
                }
            }
            if (logImmediately && _uiState.value.activeRun != null) {
                logBehavior(newBehavior)
            }
            _uiState.update {
                it.copy(
                    showCreateBehaviorDialog = false,
                    statusBannerMessage = if (logImmediately) "Logged '$cleanTitle'" else "Added '$cleanTitle' to library"
                )
            }
        }
    }

    fun removeOneTodayLogForBehavior(behaviorId: String) {
        viewModelScope.launch {
            val state = _uiState.value
            val date = state.activeRun?.date ?: state.currentLogicalDate.ifEmpty { return@launch }
            val removedInfo = withContext(Dispatchers.IO) {
                val latest = dao.getLatestLogForBehaviorOnDate(date, behaviorId) ?: return@withContext null
                val behavior = dao.getBehaviorById(behaviorId)
                dao.deleteBehaviorLogById(latest.id)
                dao.decrementBehaviorUsage(behaviorId)
                recomputeAnalyticsInBackground()
                latest to (behavior?.title ?: "habit")
            } ?: return@launch

            val (removedLog, title) = removedInfo
            val adjustedVelocity = (state.velocity - (removedLog.impulseApplied * 0.55))
                .coerceIn(MomentumPhysicsEngine.V_MIN, MomentumPhysicsEngine.V_MAX)
            _uiState.update { cur ->
                cur.copy(
                    velocity = adjustedVelocity,
                    sceneState = cur.sceneState.copy(velocity = adjustedVelocity),
                    statusBannerMessage = "Removed 1x '$title' from today."
                )
            }
        }
    }

    fun undoLastTodayLog() {
        viewModelScope.launch {
            val state = _uiState.value
            val date = state.activeRun?.date ?: state.currentLogicalDate.ifEmpty { return@launch }
            val removedInfo = withContext(Dispatchers.IO) {
                val latest = dao.getLatestLogOnDate(date) ?: return@withContext null
                val behavior = dao.getBehaviorById(latest.behaviorId)
                dao.deleteBehaviorLogById(latest.id)
                dao.decrementBehaviorUsage(latest.behaviorId)
                recomputeAnalyticsInBackground()
                latest to (behavior?.title ?: "entry")
            } ?: return@launch

            val (removedLog, title) = removedInfo
            val adjustedVelocity = (state.velocity - (removedLog.impulseApplied * 0.55))
                .coerceIn(MomentumPhysicsEngine.V_MIN, MomentumPhysicsEngine.V_MAX)
            _uiState.update { cur ->
                cur.copy(
                    velocity = adjustedVelocity,
                    sceneState = cur.sceneState.copy(velocity = adjustedVelocity),
                    statusBannerMessage = "Undid '$title'."
                )
            }
        }
    }

    fun togglePinToQuickBar(behaviorId: String) {
        val current = pinnedQuickBarIdsFlow.value.toMutableList()
        val added = if (behaviorId in current) {
            current.remove(behaviorId)
            false
        } else {
            current.add(behaviorId)
            true
        }
        savePinnedQuickBarIds(current)
        val title = _uiState.value.allBehaviors.firstOrNull { it.id == behaviorId }?.title ?: "Habit"
        _uiState.update { cur ->
            cur.copy(
                statusBannerMessage = if (added) {
                    "Pinned '$title' to Daily Quick Bar (hidden from suggestions)."
                } else {
                    "Removed '$title' from Daily Quick Bar."
                }
            )
        }
    }

    fun toggleQuickBarBehavior(behavior: BehaviorEntity) {
        logBehavior(behavior)
    }

    fun deleteBehaviorFromLibrary(behaviorId: String) {
        viewModelScope.launch {
            val title = withContext(Dispatchers.IO) {
                val existing = dao.getBehaviorById(behaviorId)
                dao.deleteBehaviorCompletely(behaviorId)
                recomputeAnalyticsInBackground()
                existing?.title ?: "habit"
            }
            if (behaviorId in pinnedQuickBarIdsFlow.value) {
                savePinnedQuickBarIds(pinnedQuickBarIdsFlow.value.filter { it != behaviorId })
            }
            _uiState.update { cur ->
                cur.copy(statusBannerMessage = "Deleted '$title' from library.")
            }
        }
    }

    fun mergeBehaviorsInLibrary(sourceBehaviorId: String, targetBehaviorId: String) {
        if (sourceBehaviorId == targetBehaviorId) return
        viewModelScope.launch {
            val names = withContext(Dispatchers.IO) {
                val sourceTitle = dao.getBehaviorById(sourceBehaviorId)?.title
                val targetTitle = dao.getBehaviorById(targetBehaviorId)?.title
                dao.mergeBehaviorInto(sourceBehaviorId, targetBehaviorId)
                recomputeAnalyticsInBackground()
                if (sourceTitle != null && targetTitle != null) sourceTitle to targetTitle else null
            } ?: return@launch

            val curPinned = pinnedQuickBarIdsFlow.value
            if (sourceBehaviorId in curPinned) {
                val updated = curPinned.mapNotNull { id ->
                    when {
                        id == sourceBehaviorId && targetBehaviorId in curPinned -> null
                        id == sourceBehaviorId -> targetBehaviorId
                        else -> id
                    }
                }
                savePinnedQuickBarIds(updated)
            }

            _uiState.update { cur ->
                cur.copy(statusBannerMessage = "Merged '${names.first}' into '${names.second}'.")
            }
        }
    }

    // --- Phase 4: Castle Study Lounge, Journaling/Bulk-Log, Bedtime Transition & Sleep ---

    fun returnToCastleStudy() {
        viewModelScope.launch {
            val state = _uiState.value
            val activeRun = state.activeRun ?: return@launch

            withContext(Dispatchers.IO) {
                dao.updateRunDistance(activeRun.date, state.totalDistance)
                recomputeAnalyticsInBackground()
            }

            val windowTod = WindowTimeOfDay.fromHour(LocalTime.now().hour)
            _uiState.update {
                it.copy(
                    activeRun = activeRun.copy(totalDistance = state.totalDistance),
                    runPhase = RunPhase.CASTLE_STUDY,
                    showEveningReturnDialog = false,
                    showStudyJournalSheet = false,
                    sceneState = it.sceneState.copy(
                        mode = SceneMode.CASTLE_STUDY_LOUNGE,
                        windowTimeOfDay = windowTod
                    ),
                    statusBannerMessage = "Returned to Castle Study. Rest, journal, or head back out anytime."
                )
            }
        }
    }

    fun resumeTrailFromStudy() {
        val state = _uiState.value
        val activeRun = state.activeRun ?: return
        val windowTod = WindowTimeOfDay.fromHour(LocalTime.now().hour)
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertRun(activeRun.copy(isCompleted = 0, autoClosed = 0, totalDistance = state.totalDistance))
        }
        _uiState.update {
            it.copy(
                activeRun = activeRun.copy(isCompleted = 0, autoClosed = 0, totalDistance = state.totalDistance),
                runPhase = RunPhase.DAY_EXPEDITION,
                showStudyJournalSheet = false,
                sceneState = it.sceneState.copy(
                    mode = SceneMode.BIOME_EXPEDITION,
                    windowTimeOfDay = windowTod
                ),
                statusBannerMessage = "Stepped back onto the trail."
            )
        }
    }

    fun bulkLogBehaviorsInStudy(countsByBehaviorId: Map<String, Int>, journalNotes: String) {
        viewModelScope.launch {
            val state = _uiState.value
            val activeRun = state.activeRun ?: return@launch
            val cleanNotes = journalNotes.trim().ifEmpty { null }
            val nonZeroEntries = countsByBehaviorId.filterValues { it != 0 }

            val bulkOutcome = withContext(Dispatchers.IO) {
                dao.updateSleepNotes(activeRun.date, cleanNotes)
                val behaviorsById = dao.getAllBehaviors().associateBy { it.id }
                val modality = EnergyModality.fromCode(activeRun.energyModality)
                var curVel = state.velocity
                var curDist = state.totalDistance
                var stabilized = state.fireStabilized
                var loggedCount = 0
                var removedCount = 0
                val nowMs = System.currentTimeMillis()

                for ((bId, delta) in nonZeroEntries) {
                    if (delta > 0) {
                        val behavior = behaviorsById[bId] ?: continue
                        val cat = BehaviorCategory.fromCode(behavior.category)
                        repeat(delta) { idx ->
                            val step = MomentumPhysicsEngine.applyBehaviorImpulse(
                                currentVelocity = curVel,
                                category = cat,
                                baseWeight = behavior.baseWeight,
                                modality = modality
                            )
                            curVel = step.newVelocity
                            curDist += step.distanceGain
                            stabilized = stabilized || step.stabilizationTriggered
                            dao.insertBehaviorLog(
                                BehaviorLogEntity(
                                    id = UUID.randomUUID().toString(),
                                    runDate = activeRun.date,
                                    behaviorId = behavior.id,
                                    loggedAt = nowMs + loggedCount + idx,
                                    impulseApplied = step.impulseApplied
                                )
                            )
                            dao.incrementBehaviorUsage(behavior.id)
                            loggedCount++
                        }
                    } else if (delta < 0) {
                        repeat(-delta) {
                            val latest = dao.getLatestLogForBehaviorOnDate(activeRun.date, bId) ?: return@repeat
                            dao.deleteBehaviorLogById(latest.id)
                            dao.decrementBehaviorUsage(bId)
                            curVel = (curVel - (latest.impulseApplied * 0.55))
                                .coerceIn(MomentumPhysicsEngine.V_MIN, MomentumPhysicsEngine.V_MAX)
                            removedCount++
                        }
                    }
                }
                dao.updateRunDistance(activeRun.date, curDist)
                recomputeAnalyticsInBackground()
                BulkLogOutcome(curVel, curDist, stabilized, loggedCount, removedCount)
            }

            _uiState.update { cur ->
                cur.copy(
                    activeRun = cur.activeRun?.copy(sleepNotes = cleanNotes, totalDistance = bulkOutcome.newDistance),
                    velocity = bulkOutcome.newVelocity,
                    totalDistance = bulkOutcome.newDistance,
                    fireStabilized = bulkOutcome.stabilized,
                    showStudyJournalSheet = false,
                    sceneState = cur.sceneState.copy(velocity = bulkOutcome.newVelocity),
                    statusBannerMessage = when {
                        bulkOutcome.loggedCount > 0 && bulkOutcome.removedCount > 0 ->
                            "Saved journal: +${bulkOutcome.loggedCount} / -${bulkOutcome.removedCount} events."
                        bulkOutcome.loggedCount > 0 && cleanNotes != null ->
                            "Saved journal & logged ${bulkOutcome.loggedCount} event(s) to today."
                        bulkOutcome.loggedCount > 0 ->
                            "Logged ${bulkOutcome.loggedCount} behavior event(s) to today."
                        bulkOutcome.removedCount > 0 ->
                            "Removed ${bulkOutcome.removedCount} event(s) from today."
                        else -> "Updated today's Castle Study journal."
                    }
                )
            }
        }
    }

    fun startBedtimeTransition() {
        val state = _uiState.value
        val activeRun = state.activeRun ?: return
        val windowTod = WindowTimeOfDay.fromHour(LocalTime.now().hour)

        viewModelScope.launch(Dispatchers.IO) {
            dao.updateRunDistance(activeRun.date, state.totalDistance)
        }

        _uiState.update {
            it.copy(
                runPhase = RunPhase.BEDTIME_MONTAGE,
                bedtimeProgress = 0f,
                showStudyJournalSheet = false,
                showEveningReturnDialog = false,
                sceneState = it.sceneState.copy(
                    mode = SceneMode.BEDTIME_TRANSITION,
                    bedtimeProgress = 0f,
                    windowTimeOfDay = windowTod
                )
            )
        }
    }

    fun skipBedtimeMontage() {
        val state = _uiState.value
        if (state.runPhase != RunPhase.BEDTIME_MONTAGE) return
        _uiState.update { cur ->
            cur.copy(
                runPhase = RunPhase.SLEEPING_QUARTERS,
                bedtimeProgress = 1f,
                sceneState = cur.sceneState.copy(
                    mode = SceneMode.SLEEPING_BEDROOM,
                    bedtimeProgress = 1f
                )
            )
        }
        viewModelScope.launch { finalizeBedtimeSeal() }
    }

    private suspend fun finalizeBedtimeSeal() {
        finalizeBedtimeMutex.withLock {
            val state = _uiState.value
            val date = state.currentLogicalDate.ifEmpty { currentLogicalDate().toString() }

            val (resolvedTile, completedRun) = withContext(Dispatchers.IO) {
                val latestRun = dao.getRunByDate(date) ?: state.activeRun ?: return@withContext null to null
                val existingTiles = dao.getAllMapTiles()
                val resolvedTile = if (latestRun.exploredTileId == null) {
                    val modality = EnergyModality.fromCode(latestRun.energyModality)
                    val unlocked = RegionalMapGenerator.uncoverNextTile(
                        existingTiles = existingTiles,
                        modality = modality,
                        unlockedOnDate = latestRun.date
                    )
                    dao.upsertMapTile(unlocked)
                    unlocked
                } else {
                    existingTiles.firstOrNull { it.id == latestRun.exploredTileId }
                }

                val sealed = latestRun.copy(
                    exploredTileId = resolvedTile?.id ?: latestRun.exploredTileId,
                    returnHomeTimestamp = latestRun.returnHomeTimestamp ?: System.currentTimeMillis(),
                    totalDistance = _uiState.value.totalDistance,
                    isCompleted = 1,
                    autoClosed = 0
                )
                dao.upsertRun(sealed)
                recomputeAnalyticsInBackground()
                resolvedTile to sealed
            }

            if (completedRun != null) {
                val poiNote = if (resolvedTile?.hasPoi == 1) " & discovered ${resolvedTile.poiTitle}!" else ""
                val tileBanner = if (resolvedTile != null) {
                    "Uncovered (${resolvedTile.gridX}, ${resolvedTile.gridY})$poiNote"
                } else {
                    "Chronicle updated"
                }
                _uiState.update { cur ->
                    cur.copy(
                        activeRun = completedRun,
                        runPhase = RunPhase.SLEEPING_QUARTERS,
                        lastUnlockedTile = resolvedTile ?: cur.lastUnlockedTile,
                        sceneState = cur.sceneState.copy(mode = SceneMode.SLEEPING_BEDROOM),
                        statusBannerMessage = "Asleep in Sanctuary. $tileBanner"
                    )
                }
            }
        }
    }

    fun getBackUpToStudy() {
        viewModelScope.launch {
            val state = _uiState.value
            val activeRun = state.activeRun ?: return@launch
            val awakeRun = activeRun.copy(isCompleted = 0, autoClosed = 0)
            withContext(Dispatchers.IO) {
                dao.upsertRun(awakeRun)
            }
            val windowTod = WindowTimeOfDay.fromHour(LocalTime.now().hour)
            _uiState.update { cur ->
                cur.copy(
                    activeRun = awakeRun,
                    runPhase = RunPhase.CASTLE_STUDY,
                    sceneState = cur.sceneState.copy(
                        mode = SceneMode.CASTLE_STUDY_LOUNGE,
                        windowTimeOfDay = windowTod
                    ),
                    statusBannerMessage = "Stepped back into the Castle Study."
                )
            }
        }
    }

    private data class BulkLogOutcome(
        val newVelocity: Double,
        val newDistance: Double,
        val stabilized: Boolean,
        val loggedCount: Int,
        val removedCount: Int
    )

    /**
     * Temporary testing helper: seals the current logical day (uncovering a Regional Map
     * tile if needed and recomputing analytics) and advances the simulated date by +1 day
     * straight into the next morning's Sanctuary Check-In.
     */
    fun advanceToNextDayForTesting() {
        viewModelScope.launch {
            finalizeBedtimeMutex.withLock {
                val state = _uiState.value
                val currentDateStr = state.currentLogicalDate.ifEmpty { currentLogicalDate().toString() }

                withContext(Dispatchers.IO) {
                    val existingRun = dao.getRunByDate(currentDateStr) ?: state.activeRun
                    val tierForCalc = existingRun?.startingTier ?: 3
                    val finalDistance = when {
                        state.totalDistance > 0.0 -> state.totalDistance
                        (existingRun?.totalDistance ?: 0.0) > 0.0 -> existingRun!!.totalDistance
                        else -> MomentumPhysicsEngine.computeInitialDistance(LocalTime.now(), tierForCalc)
                    }
                    val baseRun = existingRun ?: DailyRunEntity(
                        date = currentDateStr,
                        dawnTimestamp = System.currentTimeMillis(),
                        restednessRating = state.draftRestedness,
                        energyModality = state.draftModality.code,
                        energyStrength = state.draftStrength,
                        startingTier = 3,
                        sleepNotes = state.draftSleepNotes.trim().ifEmpty { null }
                    )
                    val existingTiles = dao.getAllMapTiles()
                    val resolvedTileId = baseRun.exploredTileId ?: run {
                        val modality = EnergyModality.fromCode(baseRun.energyModality)
                        val unlocked = RegionalMapGenerator.uncoverNextTile(
                            existingTiles = existingTiles,
                            modality = modality,
                            unlockedOnDate = baseRun.date
                        )
                        dao.upsertMapTile(unlocked)
                        unlocked.id
                    }
                    val sealedRun = baseRun.copy(
                        exploredTileId = resolvedTileId,
                        returnHomeTimestamp = baseRun.returnHomeTimestamp ?: System.currentTimeMillis(),
                        totalDistance = finalDistance,
                        isCompleted = 1,
                        autoClosed = 0
                    )
                    dao.upsertRun(sealedRun)
                    recomputeAnalyticsInBackground()
                }

                testDayOffsetDays += 1L
                val newTodayDate = currentLogicalDate().toString()
                val newYesterdayDate = currentLogicalDate().minusDays(1).toString()
                observeDatabaseStreams(newTodayDate, newYesterdayDate)
                loadInitialRunState(newTodayDate, newYesterdayDate)
                _uiState.update {
                    it.copy(
                        draftSleepNotes = "",
                        montageProgress = 0f,
                        bedtimeProgress = 0f,
                        showMorningCatchUpSheet = false,
                        showStudyJournalSheet = false,
                        showBehaviorLibrarySheet = false,
                        showQuickBarEditorSheet = false,
                        statusBannerMessage = "Ended $currentDateStr -> Moved to $newTodayDate (test +${testDayOffsetDays}d)"
                    )
                }
            }
        }
    }

    private suspend fun recomputeAnalyticsInBackground() {
        val runs = dao.getAllRunsAsc()
        val behaviors = dao.getAllBehaviors()
        val logs = dao.getAllBehaviorLogs()
        val metrics = PredictiveAnalyticsEngine.computeAllBehaviorMetrics(runs, behaviors, logs)
        dao.upsertPredictiveMetrics(metrics)
    }

    // --- JSON / CSV Data Portability & Demo Seeding ---

    suspend fun generateJsonExport(): String = withContext(Dispatchers.IO) {
        val snapshot = DayTodayBackupSnapshot(
            runs = dao.getAllRunsAsc(),
            behaviors = dao.getAllBehaviors(),
            logs = dao.getAllBehaviorLogs(),
            tiles = dao.getAllMapTiles(),
            metrics = dao.getAllPredictiveMetrics()
        )
        DataPortabilityService.exportToJson(snapshot)
    }

    suspend fun generateRunsCsv(): String = withContext(Dispatchers.IO) {
        DataPortabilityService.exportDailyRunsCsv(dao.getAllRunsAsc())
    }

    suspend fun generateLogsCsv(): String = withContext(Dispatchers.IO) {
        val behaviorsById = dao.getAllBehaviors().associateBy { it.id }
        DataPortabilityService.exportBehaviorLogsCsv(dao.getAllBehaviorLogs(), behaviorsById)
    }

    fun importJsonBackup(jsonString: String) {
        viewModelScope.launch {
            val outcome = withContext(Dispatchers.IO) {
                runCatching {
                    val snapshot = DataPortabilityService.importFromJson(jsonString)
                    dao.restoreFullSnapshot(
                        runs = snapshot.runs,
                        behaviors = snapshot.behaviors,
                        logs = snapshot.logs,
                        tiles = snapshot.tiles,
                        metrics = snapshot.metrics
                    )
                    recomputeAnalyticsInBackground()
                    snapshot.runs.size
                }
            }
            outcome.onSuccess { count ->
                val todayDate = currentLogicalDate().toString()
                val yesterdayDate = currentLogicalDate().minusDays(1).toString()
                loadInitialRunState(todayDate, yesterdayDate)
                _uiState.update {
                    it.copy(
                        showPortabilityDialog = false,
                        statusBannerMessage = "Imported $count daily runs from JSON backup."
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = "Import failed: ${err.message ?: "Invalid JSON"}")
                }
            }
        }
    }

    /**
     * Populates 10 days of realistic ADHD expedition history (T-10..T-1) so the user can
     * immediately inspect contiguous World Map expansion, POIs, and multi-day lagged analytics.
     */
    fun seedTenDayDemoHistory() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                DayTodayDatabase.seedIfEmpty(dao)
                val today = currentLogicalDate()
                val existingRuns = dao.getAllRunsAsc().associateBy { it.date }
                val tiles = dao.getAllMapTiles().toMutableList()
                val rooms = dao.getAllCastleRooms()
                val rng = Random(42L)

                for (daysAgo in 10 downTo 1) {
                    val date = today.minusDays(daysAgo.toLong())
                    val dateStr = date.toString()
                    if (dateStr in existingRuns) continue

                    // Create realistic cycles where wind_down & fresh_air precede higher restedness/tiers
                    val goodYesterday = daysAgo % 3 != 0
                    val modality = when {
                        daysAgo % 4 == 0 -> EnergyModality.ICE
                        daysAgo % 3 == 0 -> EnergyModality.FIRE
                        else -> EnergyModality.CENTERED
                    }
                    val restedness = if (goodYesterday) rng.nextInt(3, 6) else rng.nextInt(1, 3)
                    val tier = if (goodYesterday) rng.nextInt(3, 6) else rng.nextInt(0, 3)
                    val strength = if (modality == EnergyModality.CENTERED) rng.nextInt(2, 4) else rng.nextInt(3, 6)
                    val chosenRoom = rooms.firstOrNull { it.tier == tier }

                    val tile = RegionalMapGenerator.uncoverNextTile(
                        existingTiles = tiles,
                        modality = modality,
                        unlockedOnDate = dateStr,
                        random = rng
                    )
                    tiles.add(tile)
                    dao.upsertMapTile(tile)

                    val dawnMs = date.atTime(8, rng.nextInt(0, 50))
                        .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    val closeMs = date.atTime(22, 15)
                        .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

                    dao.upsertRun(
                        DailyRunEntity(
                            date = dateStr,
                            dawnTimestamp = dawnMs,
                            restednessRating = restedness,
                            energyModality = modality.code,
                            energyStrength = strength,
                            startingTier = tier,
                            startingRoomId = chosenRoom?.id,
                            exploredTileId = tile.id,
                            returnHomeTimestamp = closeMs,
                            totalDistance = 16.0 + rng.nextDouble() * 22.0,
                            isCompleted = 1,
                            autoClosed = 0,
                            sleepNotes = if (goodYesterday) "Screen-free evening helped wind down." else "Late scroll delayed sleep."
                        )
                    )

                    // Log correlated habits on that day
                    val habitsToLog = if (daysAgo % 3 != 1) {
                        listOf("seed_water", "seed_fresh_air", "seed_wind_down", "seed_focus_sprint")
                    } else {
                        listOf("seed_water", "seed_doomscrolling", "seed_bedtime_procrastination")
                    }

                    habitsToLog.forEachIndexed { idx, bId ->
                        dao.insertBehaviorLog(
                            BehaviorLogEntity(
                                id = UUID.randomUUID().toString(),
                                runDate = dateStr,
                                behaviorId = bId,
                                loggedAt = dawnMs + ((idx + 1) * 3_600_000L),
                                impulseApplied = if (bId.contains("doom") || bId.contains("bedtime")) -1.2 else 1.2
                            )
                        )
                        dao.incrementBehaviorUsage(bId)
                    }
                }
                recomputeAnalyticsInBackground()
            }
            val todayDate = currentLogicalDate().toString()
            val yesterdayDate = currentLogicalDate().minusDays(1).toString()
            loadInitialRunState(todayDate, yesterdayDate)
            _uiState.update {
                it.copy(statusBannerMessage = "Seeded 10 days of demo runs, map tiles & analytics!")
            }
        }
    }
}
