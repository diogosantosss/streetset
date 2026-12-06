package com.example.streetset.ui.components.training

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.streetset.ui.theme.AppTheme
import com.example.streetset.ui.theme.LocalAppColors

/**
 * EMOM phase shared by the training session and the free workout.
 *
 * The exercise title, protocol chip, metrics and "up next" card all come from
 * the caller, so the free workout can reuse the exact same timer visuals.
 */
@Composable
internal fun EmomPhase(
    uiState: EmomUiState,
    currentRound: Int,
    totalRounds: Int,
    secondsLeft: Int,
    prepareSecondsLeft: Int,
    title: String?,
    visual: ProtocolVisual,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
    intervalSeconds: Int = 60,
    metrics: (@Composable () -> Unit)? = null,
    nextUp: (@Composable () -> Unit)? = null,
) {
    val colors = LocalAppColors.current

    val progress = when (uiState) {
        EmomUiState.RUNNING -> if (secondsLeft >= 0 && intervalSeconds > 0) {
            (secondsLeft.toFloat() / intervalSeconds.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        EmomUiState.PREPARE_COUNTDOWN -> if (prepareSecondsLeft >= 0) {
            (prepareSecondsLeft.toFloat() / 5f).coerceIn(0f, 1f)
        } else {
            0f
        }
        else -> 1f
    }

    TimedProtocolScaffold(
        title = title,
        visual = visual,
        highlight = "Round ${currentRound + 1} of $totalRounds",
        progress = progress,
        progressLabel = "emom_progress",
        footer = "Every Minute On the Minute",
        modifier = modifier,
        belowRing = {
            if (uiState == EmomUiState.RUNNING) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 26.dp),
                ) {
                    repeat(totalRounds) { index ->
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index <= currentRound) {
                                        visual.accent
                                    } else {
                                        colors.textTertiary.copy(alpha = 0.3f)
                                    },
                                ),
                        )
                    }
                }
            }
        },
        metrics = metrics,
        nextUp = nextUp,
    ) {
        ProtocolCenterAnimated(
            targetState = uiState,
            label = "emom_center",
        ) { state ->
            when (state) {
                EmomUiState.IDLE -> ProtocolStartButton(onStart = onStart)
                EmomUiState.PREPARE_COUNTDOWN -> ProtocolGetReady(
                    secondsLeft = prepareSecondsLeft,
                    label = "prepare_count",
                )
                EmomUiState.RUNNING -> ProtocolRunningSeconds(
                    secondsLeft = secondsLeft,
                    label = "emom_seconds",
                )
                EmomUiState.COMPLETED -> ProtocolDoneCenter(
                    subtitle = "ALL ROUNDS",
                    accent = visual.accent,
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "EmomPhase - Idle")
@Composable
private fun EmomPhaseIdlePreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(modifier = Modifier.background(LocalAppColors.current.background).padding(24.dp)) {
            EmomPhase(
                uiState = EmomUiState.IDLE,
                currentRound = 0,
                totalRounds = 5,
                secondsLeft = 60,
                prepareSecondsLeft = 5,
                title = "Clean & Jerk",
                visual = PreviewEmomVisual,
                onStart = {},
            )
        }
    }
}

@Preview(showBackground = true, name = "EmomPhase - Running")
@Composable
private fun EmomPhaseRunningPreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(modifier = Modifier.background(LocalAppColors.current.background).padding(24.dp)) {
            EmomPhase(
                uiState = EmomUiState.RUNNING,
                currentRound = 2,
                totalRounds = 5,
                secondsLeft = 36,
                prepareSecondsLeft = 0,
                title = "Clean & Jerk",
                visual = PreviewEmomVisual,
                onStart = {},
            )
        }
    }
}

@Preview(showBackground = true, name = "EmomPhase - Complete")
@Composable
private fun EmomPhaseCompletePreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(modifier = Modifier.background(LocalAppColors.current.background).padding(24.dp)) {
            EmomPhase(
                uiState = EmomUiState.COMPLETED,
                currentRound = 4,
                totalRounds = 5,
                secondsLeft = 0,
                prepareSecondsLeft = 0,
                title = "Clean & Jerk",
                visual = PreviewEmomVisual,
                onStart = {},
            )
        }
    }
}
