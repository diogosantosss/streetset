package com.example.streetset.ui.components.training

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Presentation data for a timed protocol, independent of the training models.
 *
 * The training screens build one from a `TrainingProtocol`; the free workout
 * builds one from its own tools. The shared phase composables only need this
 * small value object to draw the chip and pick the accent color.
 */
internal data class ProtocolVisual(
    val label: String,
    val accent: Color,
    val icon: ImageVector,
)
