package com.example.streetset.ui.components.training

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.streetset.ui.theme.AppTheme
import com.example.streetset.ui.theme.LocalAppColors

/** Primary start button drawn in the middle of the protocol ring. */
@Composable
internal fun ProtocolStartButton(
    onStart: () -> Unit,
    modifier: Modifier = Modifier.size(140.dp),
) {
    val colors = LocalAppColors.current
    Button(
        onClick = onStart,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.accent,
            contentColor = colors.onAccent,
        ),
        modifier = modifier,
    ) {
        Text(
            text = "START",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
        )
    }
}

/** Cross-fades and scales the ring content whenever the phase changes. */
@Composable
internal fun <T> ProtocolCenterAnimated(
    targetState: T,
    label: String,
    content: @Composable (T) -> Unit,
) {
    AnimatedContent(
        targetState = targetState,
        transitionSpec = {
            (scaleIn(tween(220)) + fadeIn(tween(220)))
                .togetherWith(scaleOut(tween(180)) + fadeOut(tween(180)))
        },
        label = label,
        content = { content(it) },
    )
}

/** "GET READY" countdown shown before a timed protocol starts. */
@Composable
internal fun ProtocolGetReady(secondsLeft: Int, label: String) {
    val colors = LocalAppColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ProtocolKicker("GET READY")
        SlidingNumber(
            value = secondsLeft,
            label = label,
            slideDivisor = 4,
            letterSpacing = TextUnit.Unspecified,
            color = colors.textPrimary,
        )
    }
}

/** Large seconds counter shown while a timed protocol is running. */
@Composable
internal fun ProtocolRunningSeconds(
    secondsLeft: Int,
    label: String,
    kicker: String? = null,
) {
    val colors = LocalAppColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (kicker != null) {
            ProtocolKicker(kicker)
        }
        SlidingNumber(
            value = secondsLeft,
            label = label,
            padStart = 2,
            slideDivisor = 6,
            letterSpacing = (-2).sp,
            color = colors.textPrimary,
        )
    }
}

/** "DONE" confirmation shown inside the ring when a protocol completes. */
@Composable
internal fun ProtocolDoneCenter(
    subtitle: String,
    accent: Color,
) {
    val colors = LocalAppColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ProtocolKicker(
            text = "DONE",
            color = accent,
            letterSpacing = 1.6.sp,
        )
        Text(
            text = subtitle,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

/** Small uppercase label used above counters and values. */
@Composable
internal fun ProtocolKicker(
    text: String,
    color: Color = LocalAppColors.current.textTertiary,
    letterSpacing: TextUnit = 1.4.sp,
    fontSize: TextUnit = 11.sp,
) {
    Text(
        text = text,
        fontSize = fontSize,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = letterSpacing,
        color = color,
    )
}

@Composable
private fun SlidingNumber(
    value: Int,
    label: String,
    slideDivisor: Int,
    letterSpacing: TextUnit,
    color: Color,
    padStart: Int? = null,
) {
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            (fadeIn(tween(240)) + slideInVertically(tween(240), initialOffsetY = { -it / slideDivisor }))
                .togetherWith(fadeOut(tween(200)) + slideOutVertically(tween(200), targetOffsetY = { it / slideDivisor }))
        },
        label = label,
    ) { number ->
        Text(
            text = padStart?.let { number.toString().padStart(it, '0') } ?: "$number",
            fontSize = 86.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = letterSpacing,
            color = color,
        )
    }
}

@Preview(showBackground = true, name = "ProtocolCenter - Running")
@Composable
private fun ProtocolCenterPreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .background(LocalAppColors.current.background)
                .padding(24.dp),
        ) {
            ProtocolStartButton(onStart = {})
            ProtocolGetReady(secondsLeft = 3, label = "preview_prepare")
            ProtocolRunningSeconds(secondsLeft = 36, label = "preview_running")
            ProtocolDoneCenter(subtitle = "ALL ROUNDS", accent = PreviewEmomVisual.accent)
        }
    }
}
