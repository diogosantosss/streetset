package com.example.streetset.ui.components.training

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.streetset.ui.theme.AppTheme
import com.example.streetset.ui.theme.LocalAppColors

/**
 * Rest countdown shared by the training session and the free workout.
 *
 * @param adjustStepSeconds how much the −/+ buttons move the timer. The training
 *   session uses 15s; the free workout uses 30s.
 * @param minAdjustableSeconds floor for the − button so it can never reach zero.
 * @param nextUp optional slot so the training session can inject its "up next"
 *   card. The free workout leaves it empty.
 */
@Composable
internal fun RestPhase(
    restSecondsLeft: Long,
    restTotalSeconds: Int,
    onAdjust: (Int) -> Unit,
    modifier: Modifier = Modifier,
    adjustStepSeconds: Int = 15,
    minAdjustableSeconds: Long = 5L,
    accent: Color? = null,
    nextUp: (@Composable () -> Unit)? = null,
) {
    val colors = LocalAppColors.current
    val accentColor = accent ?: colors.accent

    val progress = if (restTotalSeconds <= 0) {
        0f
    } else {
        (restSecondsLeft.toFloat() / restTotalSeconds.toFloat()).coerceIn(0f, 1f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
    ) {
        // REST, the dial and its total read as one compact timer block.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ProtocolKicker(
                text = "REST",
                color = colors.textSecondary,
                letterSpacing = 1.2.sp,
                fontSize = 13.sp,
            )

            TrainingClock(
                progress = progress,
                accent = accentColor,
                label = "rest_progress",
                modifier = Modifier.size(248.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    val time = formatRest(restSecondsLeft)
                    val parts = time.split(":")
                    val minutes = parts.getOrNull(0) ?: "00"
                    val secondsPart = parts.getOrNull(1) ?: "00"

                    DigitFlip(value = minutes)
                    Text(
                        text = ":",
                        fontSize = 72.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp),
                    )
                    DigitFlip(value = secondsPart)
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.surfaceHigh.copy(alpha = 0.45f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "Total ${formatTotalSeconds(restTotalSeconds)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary,
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RestAdjustButton(
                label = "−${adjustStepSeconds}s",
                enabled = restSecondsLeft > minAdjustableSeconds,
                onClick = { onAdjust(-adjustStepSeconds) },
            )
            RestAdjustButton(
                label = "+${adjustStepSeconds}s",
                enabled = true,
                onClick = { onAdjust(adjustStepSeconds) },
            )
        }

        nextUp?.invoke()
    }
}

@Composable
private fun RestAdjustButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalAppColors.current
    val contentAlpha = if (enabled) 1f else 0.4f

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .widthIn(min = 96.dp)
            .clip(CircleShape)
            .background(colors.surfaceHigh.copy(alpha = 0.35f))
            .border(1.dp, colors.border.copy(alpha = 0.35f), CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textSecondary.copy(alpha = contentAlpha),
        )
    }
}

private fun formatRest(seconds: Long): String {
    val m = (seconds / 60).toString().padStart(2, '0')
    val s = (seconds % 60).toString().padStart(2, '0')
    return "$m:$s"
}

private fun formatTotalSeconds(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return if (m > 0 && s > 0) "${m}m ${s}s" else if (m > 0) "${m}m" else "${s}s"
}

@Preview(showBackground = true, name = "RestPhase - Training")
@Composable
private fun RestPhasePreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(modifier = Modifier.background(LocalAppColors.current.background).padding(24.dp)) {
            RestPhase(
                restSecondsLeft = 90,
                restTotalSeconds = 90,
                onAdjust = {},
            )
        }
    }
}

@Preview(showBackground = true, name = "RestPhase - Free workout")
@Composable
private fun RestPhaseFreePreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(modifier = Modifier.background(LocalAppColors.current.background).padding(24.dp)) {
            RestPhase(
                restSecondsLeft = 120,
                restTotalSeconds = 120,
                adjustStepSeconds = 30,
                minAdjustableSeconds = 30L,
                accent = PreviewRestVisual.accent,
                onAdjust = {},
            )
        }
    }
}
