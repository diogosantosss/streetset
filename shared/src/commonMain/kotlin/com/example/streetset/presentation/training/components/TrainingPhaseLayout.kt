package com.example.streetset.presentation.training.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.streetset.presentation.sessiondetail.model.TrainingProtocol
import com.example.streetset.ui.components.training.SetProgressBar
import com.example.streetset.ui.theme.LocalAppColors
import com.example.streetset.ui.theme.TrainingProtocolColors

/**
 * Header shared by the manual phases (normal sets and group rounds): protocol
 * chip, exercise title and a per-set progress bar.
 */
@Composable
internal fun PhaseWorkingHeader(
    protocol: TrainingProtocol,
    trailing: String,
    title: String,
    current: Int,
    total: Int,
    modifier: Modifier = Modifier,
    ellipsizeTitle: Boolean = true,
) {
    val colors = LocalAppColors.current
    val accent = TrainingProtocolColors.colorFor(protocol.name, colors.accent)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProtocolChip(protocol = protocol)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = trailing,
                fontSize = 13.sp,
                color = colors.textSecondary,
            )
        }

        Text(
            text = title,
            fontSize = 30.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            maxLines = if (ellipsizeTitle) 2 else Int.MAX_VALUE,
            overflow = if (ellipsizeTitle) TextOverflow.Ellipsis else TextOverflow.Clip,
            modifier = Modifier.padding(top = 12.dp),
        )

        SetProgressBar(
            current = current,
            total = total,
            color = accent,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}
