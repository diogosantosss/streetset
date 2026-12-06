package com.example.streetset.ui.components.training

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.streetset.ui.theme.AppTheme
import com.example.streetset.ui.theme.LocalAppColors

/**
 * Isometric hold phase shared by the training session and the free workout.
 *
 * For the hold the ring fills up as time passes (progress), instead of counting
 * down like the other protocols.
 */
@Composable
internal fun HoldPhase(
    uiState: HoldUiState,
    secondsLeft: Int,
    targetSeconds: Int,
    prepareSecondsLeft: Int,
    title: String?,
    visual: ProtocolVisual,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
    metrics: (@Composable () -> Unit)? = null,
    nextUp: (@Composable () -> Unit)? = null,
) {
    val progress = when (uiState) {
        HoldUiState.RUNNING -> if (targetSeconds > 0) {
            (1f - secondsLeft.toFloat() / targetSeconds.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        HoldUiState.PREPARE_COUNTDOWN -> if (prepareSecondsLeft in 0..5) {
            (1f - prepareSecondsLeft.toFloat() / 5f).coerceIn(0f, 1f)
        } else {
            0f
        }
        HoldUiState.COMPLETED -> 1f
        HoldUiState.IDLE -> 0f
    }

    TimedProtocolScaffold(
        title = title,
        visual = visual,
        highlight = "Target ${targetSeconds}s",
        progress = progress,
        progressLabel = "hold_progress",
        footer = "Hold for ${targetSeconds}s",
        modifier = modifier,
        metrics = metrics,
        nextUp = nextUp,
    ) {
        ProtocolCenterAnimated(
            targetState = uiState,
            label = "hold_center",
        ) { state ->
            when (state) {
                HoldUiState.IDLE -> ProtocolStartButton(onStart = onStart)
                HoldUiState.PREPARE_COUNTDOWN -> ProtocolGetReady(
                    secondsLeft = prepareSecondsLeft,
                    label = "hold_prepare",
                )
                HoldUiState.RUNNING -> ProtocolRunningSeconds(
                    kicker = "HOLD",
                    secondsLeft = secondsLeft,
                    label = "hold_seconds",
                )
                HoldUiState.COMPLETED -> ProtocolDoneCenter(
                    subtitle = "HOLD COMPLETE",
                    accent = visual.accent,
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "HoldPhase - Idle")
@Composable
private fun HoldPhaseIdlePreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(modifier = Modifier.background(LocalAppColors.current.background).padding(24.dp)) {
            HoldPhase(
                uiState = HoldUiState.IDLE,
                secondsLeft = 45,
                targetSeconds = 45,
                prepareSecondsLeft = 5,
                title = "Plank",
                visual = PreviewHoldVisual,
                onStart = {},
            )
        }
    }
}

@Preview(showBackground = true, name = "HoldPhase - Prepare")
@Composable
private fun HoldPhasePreparePreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(modifier = Modifier.background(LocalAppColors.current.background).padding(24.dp)) {
            HoldPhase(
                uiState = HoldUiState.PREPARE_COUNTDOWN,
                secondsLeft = 45,
                targetSeconds = 45,
                prepareSecondsLeft = 3,
                title = "Plank",
                visual = PreviewHoldVisual,
                onStart = {},
            )
        }
    }
}

@Preview(showBackground = true, name = "HoldPhase - Running")
@Composable
private fun HoldPhaseRunningPreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(modifier = Modifier.background(LocalAppColors.current.background).padding(24.dp)) {
            HoldPhase(
                uiState = HoldUiState.RUNNING,
                secondsLeft = 18,
                targetSeconds = 45,
                prepareSecondsLeft = 0,
                title = "Plank",
                visual = PreviewHoldVisual,
                onStart = {},
            )
        }
    }
}

@Preview(showBackground = true, name = "HoldPhase - Complete")
@Composable
private fun HoldPhaseCompletePreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(modifier = Modifier.background(LocalAppColors.current.background).padding(24.dp)) {
            HoldPhase(
                uiState = HoldUiState.COMPLETED,
                secondsLeft = 0,
                targetSeconds = 45,
                prepareSecondsLeft = 0,
                title = "Plank",
                visual = PreviewHoldVisual,
                onStart = {},
            )
        }
    }
}
