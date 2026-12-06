package com.example.streetset.ui.components.training

/**
 * UI-only state of the EMOM timer.
 *
 * Kept in the shared UI layer so both the training session and the free workout
 * can render the same phase without depending on training models.
 */
enum class EmomUiState {
    IDLE,
    PREPARE_COUNTDOWN,
    RUNNING,
    COMPLETED,
}

/** UI-only state of the isometric hold timer. */
enum class HoldUiState {
    IDLE,
    RUNNING,
    PREPARE_COUNTDOWN,
    COMPLETED,
}

/** UI-only state of the metronome. */
enum class MetronomeUiState {
    IDLE,
    RUNNING,
}
