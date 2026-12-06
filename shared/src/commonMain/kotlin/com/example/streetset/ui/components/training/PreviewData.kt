package com.example.streetset.ui.components.training

import com.composables.icons.lucide.Activity
import com.composables.icons.lucide.Hourglass
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Repeat
import com.composables.icons.lucide.Timer
import com.example.streetset.ui.theme.TrainingProtocolColors

/**
 * Visual fixtures shared by the protocol previews.
 *
 * Keeping them here means every preview uses the same labels, colors and icons
 * the real screens build from their own models.
 */
internal val PreviewRestVisual = ProtocolVisual(
    label = "REST",
    accent = TrainingProtocolColors.warmUp,
    icon = Lucide.Timer,
)

internal val PreviewEmomVisual = ProtocolVisual(
    label = "EMOM",
    accent = TrainingProtocolColors.emom,
    icon = Lucide.Repeat,
)

internal val PreviewHoldVisual = ProtocolVisual(
    label = "HOLD",
    accent = TrainingProtocolColors.hold,
    icon = Lucide.Hourglass,
)

internal val PreviewMetronomeVisual = ProtocolVisual(
    label = "METRONOME",
    accent = TrainingProtocolColors.metronome,
    icon = Lucide.Activity,
)
