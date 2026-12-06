package com.example.streetset.presentation.freeworkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streetset.audio.AppAudio
import com.example.streetset.data.dao.SessionDao
import com.example.streetset.data.dao.SessionLogDao
import com.example.streetset.data.entities.Session
import com.example.streetset.data.entities.SessionLog
import com.example.streetset.presentation.training.model.ActiveProtocolState
import com.example.streetset.presentation.training.timer.EMOMTimer
import com.example.streetset.presentation.training.timer.HoldTimer
import com.example.streetset.presentation.training.timer.MetronomeTimer
import com.example.streetset.presentation.training.timer.RestTimer
import com.example.streetset.ui.components.training.EmomUiState
import com.example.streetset.ui.components.training.HoldUiState
import com.example.streetset.ui.components.training.MetronomeUiState
import com.example.streetset.util.Time
import com.example.streetset.util.shortDisplay
import io.github.aakira.napier.Napier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Instant

/**
 * State holder for the free workout.
 *
 * A free workout is ephemeral until it is finished: when the user confirms the
 * end, a [Session] + [SessionLog] pair is written so it shows up in Stats and
 * History with the name "Free Workout <day>". It reuses the training timers,
 * which are configured with the values chosen in the tool panel instead of a
 * [com.example.streetset.presentation.training.model.WorkoutStep].
 */
class FreeWorkoutViewModel : ViewModel(), KoinComponent {

    private val sessionDao: SessionDao by inject()
    private val sessionLogDao: SessionLogDao by inject()

    private val restTimer = RestTimer()
    private val emomTimer = EMOMTimer(viewModelScope)
    private val holdTimer = HoldTimer(viewModelScope)
    private val metronomeTimer = MetronomeTimer(viewModelScope)

    private var restJob: Job? = null
    private var stopwatchJob: Job? = null
    private var stopwatchStartedAtMillis: Long? = null
    private var insertLogJob: Job? = null
    private var notesUpdateJob: Job? = null
    private var sessionLogId: Int? = null
    private var finishedAtMillis: Long = 0L

    private val _uiState = MutableStateFlow(FreeWorkoutUiState())
    val uiState: StateFlow<FreeWorkoutUiState> = _uiState.asStateFlow()

    init {
        AppAudio.init()
        emomTimer.onAllRoundsCompleted = ::markToolCompleted
        holdTimer.onCompleted = ::markToolCompleted
        observeTimers()
        // The total workout clock starts the moment the screen is opened.
        ensureStopwatchStarted()
    }

    // region Timer observation

    private fun observeTimers() {
        viewModelScope.launch {
            emomTimer.state.collect(::applyEmomState)
        }
        viewModelScope.launch {
            holdTimer.state.collect(::applyHoldState)
        }
        viewModelScope.launch {
            metronomeTimer.state.collect(::applyMetronomeState)
        }
    }

    private fun applyEmomState(state: ActiveProtocolState) {
        if (state !is ActiveProtocolState.Emom || state.uiState == EmomUiState.IDLE) return
        _uiState.update { current ->
            val emom = current.running as? FreeWorkoutRunning.Emom ?: return@update current
            current.copy(
                running = emom.copy(
                    uiState = state.uiState,
                    currentRound = state.currentRound,
                    totalRounds = state.totalRounds,
                    secondsLeft = state.secondsLeft,
                    prepareSecondsLeft = state.prepareSecondsLeft,
                    intervalSeconds = state.intervalSeconds,
                ),
                toolCompleted = state.uiState == EmomUiState.COMPLETED,
            )
        }
    }

    private fun applyHoldState(state: ActiveProtocolState) {
        if (state !is ActiveProtocolState.Hold || state.uiState == HoldUiState.IDLE) return
        _uiState.update { current ->
            val hold = current.running as? FreeWorkoutRunning.Hold ?: return@update current
            current.copy(
                running = hold.copy(
                    uiState = state.uiState,
                    secondsLeft = state.secondsLeft,
                    targetSeconds = state.targetSeconds,
                    prepareSecondsLeft = state.prepareSecondsLeft,
                ),
                toolCompleted = state.uiState == HoldUiState.COMPLETED,
            )
        }
    }

    private fun applyMetronomeState(state: ActiveProtocolState) {
        if (state !is ActiveProtocolState.Metronome || !state.isRunning) return
        _uiState.update { current ->
            val metronome = current.running as? FreeWorkoutRunning.Metronome ?: return@update current
            current.copy(
                running = metronome.copy(
                    uiState = state.uiState,
                    bpm = state.bpm,
                    beatCount = state.beatCount,
                ),
            )
        }
    }

    // endregion

    // region Tool selection

    /**
     * Switches the tool shown in the body without leaving the screen. The total
     * stopwatch keeps running so the workout time is shared across tools.
     */
    fun selectTool(tool: FreeWorkoutTool) {
        if (_uiState.value.activeTool == tool) return
        stopAll()
        _uiState.update {
            it.copy(
                stage = FreeWorkoutStage.Configure(tool),
                running = null,
                toolCompleted = false,
            )
        }
    }

    // endregion

    // region Configuration

    fun adjustRest(deltaSeconds: Int) {
        val next = _uiState.value.config.restSeconds + deltaSeconds
        setRestSeconds(next)
    }

    fun setRestSeconds(seconds: Int) {
        _uiState.update {
            it.copy(
                config = it.config.copy(
                    restSeconds = seconds.coerceIn(
                        FreeWorkoutDefaults.RestMinSeconds,
                        FreeWorkoutDefaults.RestMaxSeconds,
                    ),
                ),
            )
        }
    }

    fun adjustHold(deltaSeconds: Int) {
        val next = _uiState.value.config.holdSeconds + deltaSeconds
        setHoldSeconds(next)
    }

    fun setHoldSeconds(seconds: Int) {
        _uiState.update {
            it.copy(
                config = it.config.copy(
                    holdSeconds = seconds.coerceIn(
                        FreeWorkoutDefaults.HoldMinSeconds,
                        FreeWorkoutDefaults.HoldMaxSeconds,
                    ),
                ),
            )
        }
    }

    fun adjustEmomRounds(deltaRounds: Int) {
        val next = _uiState.value.config.emomRounds + deltaRounds
        setEmomRounds(next)
    }

    fun setEmomRounds(rounds: Int) {
        _uiState.update {
            it.copy(
                config = it.config.copy(
                    emomRounds = rounds.coerceIn(
                        FreeWorkoutDefaults.EmomMinRounds,
                        FreeWorkoutDefaults.EmomMaxRounds,
                    ),
                ),
            )
        }
    }

    fun adjustMetronomeBpm(deltaBpm: Int) {
        val next = _uiState.value.config.metronomeBpm + deltaBpm
        setMetronomeBpm(next)
    }

    fun setMetronomeBpm(bpm: Int) {
        _uiState.update {
            it.copy(
                config = it.config.copy(
                    metronomeBpm = bpm.coerceIn(
                        FreeWorkoutDefaults.MetronomeMinBpm,
                        FreeWorkoutDefaults.MetronomeMaxBpm,
                    ),
                ),
            )
        }
    }

    // endregion

    // region Running

    /** Starts the tool currently being configured. */
    fun start() {
        val stage = _uiState.value.stage as? FreeWorkoutStage.Configure ?: return
        val config = _uiState.value.config
        stopAll()
        ensureStopwatchStarted()
        _uiState.update {
            it.copy(
                stage = FreeWorkoutStage.Running(stage.tool),
                running = null,
                toolCompleted = false,
                hasStartedTool = true,
            )
        }
        launchTool(stage.tool, config)
    }

    /** Restarts the current tool with the same configuration. */
    fun again() {
        val stage = _uiState.value.stage as? FreeWorkoutStage.Running ?: return
        val config = _uiState.value.config
        stopAll()
        _uiState.update { it.copy(running = null, toolCompleted = false) }
        launchTool(stage.tool, config)
    }

    /**
     * Stops the running tool and returns to its configuration, keeping the
     * total workout stopwatch running so the user can start another tool.
     */
    fun stopTool() {
        val tool = _uiState.value.activeTool ?: return
        stopAll()
        _uiState.update {
            it.copy(
                stage = FreeWorkoutStage.Configure(tool),
                running = null,
                toolCompleted = false,
            )
        }
    }

    /** Adjusts the running rest (±30s) without leaving the timer. */
    fun adjustRunningRest(deltaSeconds: Int) {
        val running = _uiState.value.running as? FreeWorkoutRunning.Rest ?: return
        val now = Time.nowMillis()
        val endsAt = (now + running.secondsLeft * 1000L + deltaSeconds * 1000L)
            .coerceAtLeast(now + FreeWorkoutDefaults.RestStepSeconds * 1000L)
        val total = (running.totalSeconds + deltaSeconds)
            .coerceAtLeast(FreeWorkoutDefaults.RestStepSeconds)
        val left = ((endsAt - now + 999L) / 1000L).coerceAtLeast(1L)

        _uiState.update {
            it.copy(
                running = running.copy(secondsLeft = left, totalSeconds = total),
                toolCompleted = false,
            )
        }
        startRestCountdown(endsAt)
    }

    private fun launchTool(tool: FreeWorkoutTool, config: FreeWorkoutConfig) {
        when (tool) {
            FreeWorkoutTool.REST -> startRest(config.restSeconds)
            FreeWorkoutTool.HOLD -> startHold(config.holdSeconds)
            FreeWorkoutTool.EMOM -> startEmom(config.emomRounds, config.emomIntervalSeconds)
            FreeWorkoutTool.METRONOME -> startMetronome(config.metronomeBpm)
        }
    }

    private fun startRest(totalSeconds: Int) {
        val total = totalSeconds.coerceAtLeast(1)
        val endsAt = Time.nowMillis() + total * 1000L
        _uiState.update {
            it.copy(
                running = FreeWorkoutRunning.Rest(total.toLong(), total),
                toolCompleted = false,
            )
        }
        startRestCountdown(endsAt)
    }

    private fun startRestCountdown(endsAt: Long) {
        restJob?.cancel()
        restJob = viewModelScope.launch {
            try {
                restTimer.countdown(endsAt).collect { left ->
                    _uiState.update { current ->
                        val rest = current.running as? FreeWorkoutRunning.Rest
                            ?: return@update current
                        current.copy(
                            running = rest.copy(secondsLeft = left),
                            toolCompleted = left <= 0,
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    private fun startHold(targetSeconds: Int) {
        val target = targetSeconds.coerceAtLeast(1)
        holdTimer.configure(target)
        _uiState.update {
            it.copy(
                running = FreeWorkoutRunning.Hold(
                    uiState = HoldUiState.PREPARE_COUNTDOWN,
                    secondsLeft = target,
                    targetSeconds = target,
                    prepareSecondsLeft = 5,
                ),
                toolCompleted = false,
            )
        }
        holdTimer.start()
    }

    private fun startEmom(rounds: Int, intervalSeconds: Int) {
        val safeRounds = rounds.coerceAtLeast(1)
        val interval = intervalSeconds.coerceAtLeast(1)
        emomTimer.configure(safeRounds, interval)
        _uiState.update {
            it.copy(
                running = FreeWorkoutRunning.Emom(
                    uiState = EmomUiState.PREPARE_COUNTDOWN,
                    currentRound = 0,
                    totalRounds = safeRounds,
                    secondsLeft = interval,
                    prepareSecondsLeft = 5,
                    intervalSeconds = interval,
                ),
                toolCompleted = false,
            )
        }
        emomTimer.start()
    }

    private fun startMetronome(bpm: Int) {
        val safeBpm = bpm.coerceAtLeast(1)
        metronomeTimer.configure(safeBpm)
        _uiState.update {
            it.copy(
                running = FreeWorkoutRunning.Metronome(
                    uiState = MetronomeUiState.RUNNING,
                    bpm = safeBpm,
                    beatCount = 0,
                ),
                toolCompleted = false,
            )
        }
        metronomeTimer.start()
    }

    private fun markToolCompleted() {
        _uiState.update { it.copy(toolCompleted = true) }
    }

    /**
     * Starts the session-wide stopwatch on the first tool start and keeps it
     * running across tools, so the screen always shows the total workout time.
     */
    private fun ensureStopwatchStarted() {
        if (stopwatchStartedAtMillis != null) return
        val startedAt = Time.nowMillis()
        stopwatchStartedAtMillis = startedAt
        _uiState.update { it.copy(isTiming = true, startedAtMillis = startedAt) }
        stopwatchJob = viewModelScope.launch {
            while (isActive) {
                val elapsed = ((Time.nowMillis() - startedAt) / 1000L).toInt()
                _uiState.update { current ->
                    if (current.elapsedSeconds == elapsed) current else current.copy(elapsedSeconds = elapsed)
                }
                delay(1000L)
            }
        }
    }

    // endregion

    // region Finishing + persistence

    /** Freezes the clock and opens the finish/notes screen. */
    fun finish() {
        if (_uiState.value.stage is FreeWorkoutStage.Finished) return

        val now = Time.nowMillis()
        val startedAt = stopwatchStartedAtMillis
        val elapsed = if (startedAt != null) {
            ((now - startedAt) / 1000L).toInt()
        } else {
            _uiState.value.elapsedSeconds
        }

        stopAll()
        stopwatchJob?.cancel()
        stopwatchJob = null
        finishedAtMillis = now

        val name = "Free Workout ${localDateTime(now).date.shortDisplay()}"

        _uiState.update {
            it.copy(
                stage = FreeWorkoutStage.Finished,
                running = null,
                toolCompleted = false,
                elapsedSeconds = elapsed,
                isTiming = false,
                finishedAtMillis = now,
                sessionName = name,
            )
        }

        insertSessionLog()
    }

    /** Inserts the session + log once the workout is finished. */
    private fun insertSessionLog() {
        if (sessionLogId != null || insertLogJob?.isActive == true) return

        val state = _uiState.value
        val completedAt = localDateTime(finishedAtMillis)
        val date = completedAt.date
        val name = state.sessionName.ifBlank { "Free Workout ${date.shortDisplay()}" }

        insertLogJob = viewModelScope.launch {
            try {
                val sessionId = sessionDao.findIdByDateAndName(date, name) ?: run {
                    val position = sessionDao.nextPosition(date)
                    sessionDao.insert(
                        Session(date = date, position = position, name = name),
                    ).toInt()
                }

                sessionLogId = sessionLogDao.insert(
                    SessionLog(
                        sessionId = sessionId,
                        completedAt = completedAt,
                        durationSeconds = state.elapsedSeconds,
                        notes = state.notes.ifBlank { null },
                        startedAt = stopwatchStartedAtMillis?.let(::localDateTime),
                    ),
                ).toInt()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Napier.e("Failed to insert free workout log", e, TAG)
            }
        }
    }

    fun onNotesChange(notes: String) {
        _uiState.update { it.copy(notes = notes) }
        scheduleNotesUpdate()
    }

    private fun scheduleNotesUpdate() {
        notesUpdateJob?.cancel()
        notesUpdateJob = viewModelScope.launch {
            delay(NOTES_UPDATE_DELAY_MILLIS)
            persistNotes()
        }
    }

    /** Persists the latest notes, waiting for the initial insert if needed. */
    private suspend fun persistNotes() {
        insertLogJob?.join()

        val logId = sessionLogId ?: return
        try {
            sessionLogDao.updateNotes(logId, _uiState.value.notes.ifBlank { null })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Napier.e("Failed to update free workout notes", e, TAG)
        }
    }

    /**
     * Flushes the notes and only leaves the screen after the write has been
     * attempted, so the last keystrokes are not lost on navigation.
     */
    fun saveAndExit(onExit: () -> Unit) {
        notesUpdateJob?.cancel()
        notesUpdateJob = null

        viewModelScope.launch {
            try {
                persistNotes()
            } finally {
                onExit()
            }
        }
    }

    private fun localDateTime(epochMillis: Long): LocalDateTime =
        Instant.fromEpochMilliseconds(epochMillis)
            .toLocalDateTime(TimeZone.currentSystemDefault())

    // endregion

    private fun stopAll() {
        restJob?.cancel()
        restJob = null
        emomTimer.cancel()
        holdTimer.cancel()
        metronomeTimer.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        stopwatchJob?.cancel()
        insertLogJob?.cancel()
        notesUpdateJob?.cancel()
        stopAll()
    }

    companion object {
        private const val TAG = "FreeWorkoutViewModel"
        private const val NOTES_UPDATE_DELAY_MILLIS = 400L
    }
}
