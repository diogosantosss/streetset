package com.example.streetset.presentation.freeworkout

import androidx.compose.runtime.Composable
import com.composables.icons.lucide.Activity
import com.composables.icons.lucide.Hourglass
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Repeat
import com.composables.icons.lucide.Timer
import com.example.streetset.ui.components.training.ProtocolVisual
import com.example.streetset.ui.theme.TrainingProtocolColors

/**
 * The four standalone tools of a free workout. They intentionally mirror the
 * timed training protocols so both features can share the exact same visuals.
 */
enum class FreeWorkoutTool {
    REST,
    METRONOME,
    HOLD,
    EMOM;

    val title: String
        get() = when (this) {
            REST -> "Rest"
            METRONOME -> "Metronome"
            HOLD -> "Hold"
            EMOM -> "EMOM"
        }

    val description: String
        get() = when (this) {
            REST -> "Recover between efforts"
            METRONOME -> "Keep a steady tempo"
            HOLD -> "Time an isometric hold"
            EMOM -> "One round per minute"
        }
}

/** Visual identity of each tool, reusing the training protocol colors. */
@Composable
internal fun FreeWorkoutTool.visual(): ProtocolVisual = when (this) {
    FreeWorkoutTool.REST -> ProtocolVisual(
        label = "REST",
        accent = TrainingProtocolColors.warmUp,
        icon = Lucide.Timer,
    )
    FreeWorkoutTool.METRONOME -> ProtocolVisual(
        label = "METRONOME",
        accent = TrainingProtocolColors.metronome,
        icon = Lucide.Activity,
    )
    FreeWorkoutTool.HOLD -> ProtocolVisual(
        label = "HOLD",
        accent = TrainingProtocolColors.hold,
        icon = Lucide.Hourglass,
    )
    FreeWorkoutTool.EMOM -> ProtocolVisual(
        label = "EMOM",
        accent = TrainingProtocolColors.emom,
        icon = Lucide.Repeat,
    )
}
