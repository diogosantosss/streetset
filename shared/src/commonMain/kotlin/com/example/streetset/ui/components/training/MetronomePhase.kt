package com.example.streetset.ui.components.training

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Activity
import com.composables.icons.lucide.Lucide
import com.example.streetset.ui.theme.AppTheme
import com.example.streetset.ui.theme.LocalAppColors

/**
 * Metronome phase shared by the training session and the free workout.
 *
 * The beat counter, BPM chip and pulse animation are identical in both places;
 * only the optional header extras, metrics and "up next" card differ.
 */
@Composable
internal fun MetronomePhase(
    bpm: Int,
    beatCount: Int,
    isRunning: Boolean,
    title: String?,
    visual: ProtocolVisual,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
    highlight: String? = null,
    headerExtra: (@Composable () -> Unit)? = null,
    metrics: (@Composable () -> Unit)? = null,
    nextUp: (@Composable () -> Unit)? = null,
) {
    val colors = LocalAppColors.current
    val beatIntervalMillis = if (bpm > 0) 60_000L / bpm else 0L

    // Locked to the beat: it restarts whenever the beat count changes,
    // instead of free-running and drifting away from the sound.
    val pulse = remember { Animatable(0f) }
    LaunchedEffect(beatCount) {
        if (beatCount > 0) {
            pulse.snapTo(1f)
            pulse.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = beatIntervalMillis.coerceIn(120L, 450L).toInt()),
            )
        }
    }

    TimedProtocolScaffold(
        title = title,
        visual = visual,
        highlight = highlight,
        progress = if (isRunning) 1f else 0f,
        progressLabel = "metronome_clock",
        ringSize = 200.dp,
        ringStroke = 6.dp,
        pulse = if (isRunning) pulse.value else null,
        modifier = modifier,
        headerExtra = headerExtra,
        belowRing = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 16.dp),
            ) {
                MetaChip(icon = Lucide.Activity, text = "$bpm BPM")
            }
        },
        metrics = metrics,
        nextUp = nextUp,
    ) {
        ProtocolCenterAnimated(
            targetState = isRunning,
            label = "metronome_center",
        ) { running ->
            if (!running) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(128.dp)
                        .clip(CircleShape)
                        .background(visual.accent)
                        .clickable(onClick = onStart),
                ) {
                    Text(
                        text = "START",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                        color = colors.background,
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        val scale = 1f + 0.08f * pulse.value
                        scaleX = scale
                        scaleY = scale
                    },
                ) {
                    ProtocolKicker("BEAT")
                    Text(
                        text = "$beatCount",
                        fontSize = 64.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = visual.accent,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "MetronomePhase - Idle")
@Composable
private fun MetronomePhaseIdlePreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(modifier = Modifier.background(LocalAppColors.current.background).padding(24.dp)) {
            MetronomePhase(
                bpm = 60,
                beatCount = 0,
                isRunning = false,
                title = "Tempo Push-ups",
                visual = PreviewMetronomeVisual,
                onStart = {},
            )
        }
    }
}

@Preview(showBackground = true, name = "MetronomePhase - Running")
@Composable
private fun MetronomePhaseRunningPreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(modifier = Modifier.background(LocalAppColors.current.background).padding(24.dp)) {
            MetronomePhase(
                bpm = 60,
                beatCount = 3,
                isRunning = true,
                title = "Tempo Push-ups",
                visual = PreviewMetronomeVisual,
                onStart = {},
            )
        }
    }
}
