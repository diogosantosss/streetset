package com.example.streetset.ui.components.training

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Minus
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.Plus
import com.example.streetset.ui.components.ActionButton
import com.example.streetset.ui.theme.AppTheme
import com.example.streetset.ui.theme.LocalAppColors

/**
 * Configuration panel shared by the free workout tools.
 *
 * It intentionally stays free of any domain model: the caller passes the
 * formatted value, the unit and the callbacks, so each tool only owns its own
 * limits and step size.
 */
@Composable
internal fun ProtocolSetupPanel(
    visual: ProtocolVisual,
    valueText: String,
    unitLabel: String,
    decrementLabel: String,
    incrementLabel: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    startLabel: String = "START",
    presets: List<Int> = emptyList(),
    presetLabel: (Int) -> String = { it.toString() },
    onPresetClick: (Int) -> Unit = {},
) {
    val colors = LocalAppColors.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ProtocolChip(visual = visual)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            StepperButton(
                icon = Lucide.Minus,
                contentDescription = decrementLabel,
                accent = visual.accent,
                onClick = onDecrement,
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedContent(
                    targetState = valueText,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically(tween(220), initialOffsetY = { -it / 3 }))
                            .togetherWith(fadeOut(tween(180)) + slideOutVertically(tween(180), targetOffsetY = { it / 3 }))
                    },
                    label = "setup_value",
                ) { value ->
                    Text(
                        text = value,
                        fontSize = 72.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-2).sp,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(min = 132.dp),
                    )
                }
                Text(
                    text = unitLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp,
                    color = colors.textTertiary,
                )
            }

            StepperButton(
                icon = Lucide.Plus,
                contentDescription = incrementLabel,
                accent = visual.accent,
                onClick = onIncrement,
            )
        }

        if (presets.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                presets.forEach { preset ->
                    PresetChip(
                        text = presetLabel(preset),
                        accent = visual.accent,
                        onClick = { onPresetClick(preset) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        ActionButton(
            text = startLabel,
            onClick = onStart,
            icon = Lucide.Play,
            containerColor = visual.accent,
            contentColor = colors.onAccent,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun StepperButton(
    icon: ImageVector,
    contentDescription: String,
    accent: Color,
    onClick: () -> Unit,
) {
    val colors = LocalAppColors.current

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(colors.surfaceHigh.copy(alpha = 0.55f))
            .border(1.dp, colors.border.copy(alpha = 0.5f), CircleShape)
            .clickable(onClick = onClick),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = accent,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun PresetChip(
    text: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAppColors.current

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.3f), CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = accent,
        )
    }
}

@Preview(showBackground = true, name = "ProtocolSetupPanel - Rest")
@Composable
private fun ProtocolSetupPanelRestPreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(modifier = Modifier.background(LocalAppColors.current.background).padding(24.dp)) {
            ProtocolSetupPanel(
                visual = PreviewRestVisual,
                valueText = "1:00",
                unitLabel = "SECONDS",
                decrementLabel = "Decrease 30 seconds",
                incrementLabel = "Increase 30 seconds",
                onDecrement = {},
                onIncrement = {},
                onStart = {},
                subtitle = "Time to recover between efforts",
            )
        }
    }
}

@Preview(showBackground = true, name = "ProtocolSetupPanel - EMOM")
@Composable
private fun ProtocolSetupPanelEmomPreview() {
    AppTheme(theme = AppTheme.Graphite) {
        Column(modifier = Modifier.background(LocalAppColors.current.background).padding(24.dp)) {
            ProtocolSetupPanel(
                visual = PreviewEmomVisual,
                valueText = "5",
                unitLabel = "ROUNDS",
                decrementLabel = "Remove a round",
                incrementLabel = "Add a round",
                onDecrement = {},
                onIncrement = {},
                onStart = {},
                subtitle = "60s between rounds",
            )
        }
    }
}
