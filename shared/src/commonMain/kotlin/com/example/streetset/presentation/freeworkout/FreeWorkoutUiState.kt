package com.example.streetset.presentation.freeworkout

import com.example.streetset.ui.components.training.EmomUiState
import com.example.streetset.ui.components.training.HoldUiState
import com.example.streetset.ui.components.training.MetronomeUiState

/** Fixed values used by the free workout tools and their steppers. */
object FreeWorkoutDefaults {
    const val RestSeconds = 60
    const val RestStepSeconds = 30
    const val RestMinSeconds = 30
    const val RestMaxSeconds = 30 * 60

    const val HoldSeconds = 30
    const val HoldStepSeconds = 15
    const val HoldMinSeconds = 5
    const val HoldMaxSeconds = 10 * 60

    const val EmomRounds = 5
    const val EmomMinRounds = 1
    const val EmomMaxRounds = 50
    const val EmomIntervalSeconds = 60

    const val MetronomeBpm = 60
    const val MetronomeStepBpm = 5
    const val MetronomeMinBpm = 40
    const val MetronomeMaxBpm = 220
}

/** User-editable configuration of every tool, kept while navigating the screen. */
data class FreeWorkoutConfig(
    val restSeconds: Int = FreeWorkoutDefaults.RestSeconds,
    val holdSeconds: Int = FreeWorkoutDefaults.HoldSeconds,
    val emomRounds: Int = FreeWorkoutDefaults.EmomRounds,
    val emomIntervalSeconds: Int = FreeWorkoutDefaults.EmomIntervalSeconds,
    val metronomeBpm: Int = FreeWorkoutDefaults.MetronomeBpm,
)

/**
 * What the screen is doing right now.
 *
 * The tool selector stays on screen for every stage except [Finished], so
 * picking another tool only updates the body in place instead of navigating
 * away from the screen.
 */
sealed interface FreeWorkoutStage {
    data class Configure(val tool: FreeWorkoutTool) : FreeWorkoutStage
    data class Running(val tool: FreeWorkoutTool) : FreeWorkoutStage
    data object Finished : FreeWorkoutStage
}

/** Snapshot of the timer that is currently running, typed by tool. */
sealed interface FreeWorkoutRunning {
    data class Rest(
        val secondsLeft: Long,
        val totalSeconds: Int,
    ) : FreeWorkoutRunning

    data class Hold(
        val uiState: HoldUiState,
        val secondsLeft: Int,
        val targetSeconds: Int,
        val prepareSecondsLeft: Int,
    ) : FreeWorkoutRunning

    data class Emom(
        val uiState: EmomUiState,
        val currentRound: Int,
        val totalRounds: Int,
        val secondsLeft: Int,
        val prepareSecondsLeft: Int,
        val intervalSeconds: Int,
    ) : FreeWorkoutRunning

    data class Metronome(
        val uiState: MetronomeUiState,
        val bpm: Int,
        val beatCount: Int,
    ) : FreeWorkoutRunning
}

data class FreeWorkoutUiState(
    val stage: FreeWorkoutStage = FreeWorkoutStage.Configure(FreeWorkoutTool.REST),
    val config: FreeWorkoutConfig = FreeWorkoutConfig(),
    val running: FreeWorkoutRunning? = null,
    /** True when the running tool reached its natural end (shows Again / Finish). */
    val toolCompleted: Boolean = false,
    /** Seconds spent in this free workout, shared across every tool. */
    val elapsedSeconds: Int = 0,
    /** True once the first tool has started, so the stopwatch is running. */
    val isTiming: Boolean = false,
    /** True once a tool has actually been started (enables the finish action). */
    val hasStartedTool: Boolean = false,
    val startedAtMillis: Long = 0L,
    val finishedAtMillis: Long = 0L,
    /** Name used for the session log, e.g. "Free Workout 5 Dec". */
    val sessionName: String = "",
    val notes: String = "",
) {
    val activeTool: FreeWorkoutTool?
        get() = when (stage) {
            is FreeWorkoutStage.Configure -> stage.tool
            is FreeWorkoutStage.Running -> stage.tool
            FreeWorkoutStage.Finished -> null
        }
}
