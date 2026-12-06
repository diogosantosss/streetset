package com.example.streetset.presentation.training.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.composables.icons.lucide.Activity
import com.composables.icons.lucide.Dumbbell
import com.composables.icons.lucide.Flame
import com.composables.icons.lucide.Hourglass
import com.composables.icons.lucide.Layers
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Repeat
import com.example.streetset.presentation.sessiondetail.label
import com.example.streetset.presentation.sessiondetail.model.TrainingProtocol
import com.example.streetset.ui.components.training.ProtocolChip as SharedProtocolChip
import com.example.streetset.ui.components.training.ProtocolVisual
import com.example.streetset.ui.theme.LocalAppColors
import com.example.streetset.ui.theme.TrainingProtocolColors

/** Icon used for each protocol across the training session. */
fun protocolIcon(protocol: TrainingProtocol): ImageVector = when (protocol) {
    TrainingProtocol.WARM_UP -> Lucide.Flame
    TrainingProtocol.TOP_SET, TrainingProtocol.BACK_OFF, TrainingProtocol.NORMAL -> Lucide.Dumbbell
    TrainingProtocol.EMOM -> Lucide.Repeat
    TrainingProtocol.HOLD -> Lucide.Hourglass
    TrainingProtocol.CIRCUIT -> Lucide.Repeat
    TrainingProtocol.SUPERSET -> Lucide.Layers
    TrainingProtocol.METRONOME -> Lucide.Activity
}

/** Maps a training protocol to the shared visual model (label, accent, icon). */
@Composable
internal fun TrainingProtocol.visual(): ProtocolVisual {
    val colors = LocalAppColors.current
    return ProtocolVisual(
        label = label,
        accent = TrainingProtocolColors.colorFor(name, colors.accent),
        icon = protocolIcon(this),
    )
}

/**
 * Training-friendly adapter over the shared [SharedProtocolChip], so the
 * training screens can keep passing a [TrainingProtocol] while the rendering
 * lives in `ui/components/training`.
 */
@Composable
fun ProtocolChip(
    protocol: TrainingProtocol,
    modifier: Modifier = Modifier,
    label: String = protocol.label,
) {
    SharedProtocolChip(
        visual = protocol.visual(),
        modifier = modifier,
        label = label,
    )
}
