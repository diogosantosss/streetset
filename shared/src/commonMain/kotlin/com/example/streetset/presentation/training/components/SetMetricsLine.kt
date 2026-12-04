package com.example.streetset.presentation.training.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.streetset.presentation.training.model.formatRestSecondsShort
import com.example.streetset.ui.theme.LocalAppColors

private data class MetricData(
    val label: String,
    val value: String,
    val unit: String? = null,
)

/**
 * Equal-weight stat row for the set metrics. BW / missing load is omitted on purpose.
 */
@Composable
fun SetMetricsLine(
    reps: String,
    loadValue: String,
    loadUnit: String?,
    restSeconds: Int,
    rpe: Int?,
    modifier: Modifier = Modifier,
) {
    val repsText = reps.trim().takeUnless { it.isEmpty() || it == "-" }
    val loadText = loadValue.trim().takeUnless {
        it.isEmpty() || it == "-" || it.equals("BW", ignoreCase = true)
    }
    val restText = if (restSeconds > 0) formatRestSecondsShort(restSeconds) else null

    val metrics = mutableListOf<MetricData>()
    repsText?.let { metrics.add(MetricData(label = "REPS", value = it)) }
    loadText?.let { metrics.add(MetricData(label = "LOAD", value = it, unit = loadUnit)) }
    restText?.let { metrics.add(MetricData(label = "REST", value = it)) }
    rpe?.let { metrics.add(MetricData(label = "RPE", value = "$it")) }

    if (metrics.isEmpty()) return

    val colors = LocalAppColors.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        metrics.forEachIndexed { index, metric ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(32.dp)
                        .background(colors.border.copy(alpha = 0.55f)),
                )
            }
            MetricColumn(
                metric = metric,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MetricColumn(
    metric: MetricData,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAppColors.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier,
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = metric.value,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.3).sp,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            metric.unit?.let { unit ->
                Text(
                    text = unit,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 2.dp, bottom = 2.dp),
                )
            }
        }
        Text(
            text = metric.label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.8.sp,
            color = colors.textTertiary,
            maxLines = 1,
        )
    }
}
