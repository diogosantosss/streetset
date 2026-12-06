package com.example.streetset.ui.components.training

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.streetset.ui.theme.AppTheme
import com.example.streetset.ui.theme.LocalAppColors

/**
 * Shared skeleton for the timed protocols (EMOM, Hold, Metronome).
 *
 * Everything protocol-specific is passed in through [visual] and composable
 * slots: the training session injects its metrics and "up next" card, while the
 * free workout leaves those slots empty.
 */
@Composable
internal fun TimedProtocolScaffold(
    title: String?,
    visual: ProtocolVisual,
    modifier: Modifier = Modifier,
    highlight: String? = null,
    progress: Float = 0f,
    progressLabel: String = "protocol_progress",
    footer: String? = null,
    ringSize: Dp = 248.dp,
    ringStroke: Dp = 8.dp,
    pulse: Float? = null,
    headerExtra: (@Composable () -> Unit)? = null,
    belowRing: (@Composable () -> Unit)? = null,
    metrics: (@Composable () -> Unit)? = null,
    nextUp: (@Composable () -> Unit)? = null,
    ringContent: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalAppColors.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            ProtocolChip(visual = visual)
            if (highlight != null) {
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = highlight,
                    fontSize = 13.sp,
                    color = colors.textSecondary,
                )
            }
        }

        if (title != null) {
            Text(
                text = title,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .padding(horizontal = 12.dp),
            )
        }

        headerExtra?.invoke()

        TrainingClock(
            progress = progress,
            accent = visual.accent,
            stroke = ringStroke,
            pulse = pulse,
            label = progressLabel,
            modifier = Modifier
                .padding(top = 32.dp)
                .size(ringSize),
            content = ringContent,
        )

        belowRing?.invoke()

        metrics?.invoke()

        if (footer != null) {
            Text(
                text = footer,
                fontSize = 13.sp,
                color = colors.textTertiary,
                modifier = Modifier.padding(top = 20.dp),
            )
        }

        nextUp?.invoke()
    }
}

/** Thin bar with one segment per set, used by grouped and metronome protocols. */
@Composable
internal fun SetProgressBar(
    current: Int,
    total: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    if (total <= 1) return
    val track = LocalAppColors.current.textTertiary.copy(alpha = 0.25f)

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        repeat(total) { index ->
            val number = index + 1
            val isCurrent = number == current
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(if (isCurrent) 4.dp else 3.dp)
                    .then(
                        if (isCurrent) {
                            Modifier.shadow(
                                elevation = 10.dp,
                                shape = RoundedCornerShape(2.dp),
                                clip = false,
                                ambientColor = color,
                                spotColor = color,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        when {
                            number < current -> color.copy(alpha = 0.45f)
                            isCurrent -> color
                            else -> track
                        },
                    ),
            )
        }
    }
}

@Preview(showBackground = true, name = "TimedProtocolScaffold")
@Composable
private fun TimedProtocolScaffoldPreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(
            modifier = Modifier
                .background(LocalAppColors.current.background)
                .padding(24.dp),
        ) {
            TimedProtocolScaffold(
                title = "Clean & Jerk",
                visual = PreviewEmomVisual,
                highlight = "Round 2 of 5",
                progress = 0.6f,
                footer = "Every Minute On the Minute",
                belowRing = {
                    Text(
                        text = "10 reps · 40 kg",
                        fontSize = 13.sp,
                        color = LocalAppColors.current.textSecondary,
                        modifier = Modifier.padding(top = 20.dp),
                    )
                },
            ) {
                ProtocolRunningSeconds(secondsLeft = 36, label = "scaffold_preview")
            }
        }
    }
}
