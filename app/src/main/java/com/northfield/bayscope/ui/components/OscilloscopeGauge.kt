package com.northfield.bayscope.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.bayscope.R
import com.northfield.bayscope.ui.theme.BayBrandAmber
import com.northfield.bayscope.ui.theme.BaySignalGreenDark
import com.northfield.bayscope.ui.theme.BaySignalGreenLight
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

/**
 * Garage oscilloscope telemetry bar reflecting plausibility health score and fuel trim stability.
 */
@Composable
fun OscilloscopeHealthStrip(
    healthScore: Int,
    bank1TotalTrimPct: Float,
    warmUpSlopeCPerMin: Float,
    modifier: Modifier = Modifier,
) {
    val isLightSurface = MaterialTheme.colorScheme.surfaceContainer.luminance() > 0.5f
    val greenText = if (isLightSurface) BaySignalGreenLight else BaySignalGreenDark
    val textColor = when {
        healthScore >= 80 -> greenText
        healthScore >= 55 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.error
    }
    val strokeColor = when {
        healthScore >= 80 -> greenText
        healthScore >= 55 -> BayBrandAmber
        else -> MaterialTheme.colorScheme.error
    }
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.osc_plausibility_header),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.osc_health_score_fmt, healthScore),
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor,
                    modifier = Modifier.testTag("health_score_value"),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
            ) {
                drawOscilloscopeWaveform(
                    healthScore = healthScore,
                    strokeColor = strokeColor,
                    gridColor = gridColor,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val trimStr = String.format(Locale.US, "%+.1f%%", bank1TotalTrimPct)
                val slopeStr = String.format(Locale.US, "%.1f C/min", warmUpSlopeCPerMin)
                Text(
                    text = stringResource(R.string.osc_b1_trim_fmt, trimStr),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.osc_ect_slope_fmt, slopeStr),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun DrawScope.drawOscilloscopeWaveform(
    healthScore: Int,
    strokeColor: Color,
    gridColor: Color,
) {
    val midY = size.height / 2f
    drawLine(
        color = gridColor,
        start = Offset(0f, midY),
        end = Offset(size.width, midY),
        strokeWidth = 1.dp.toPx(),
    )
    val stepX = size.width / 4f
    for (i in 1..3) {
        drawLine(
            color = gridColor,
            start = Offset(stepX * i, 0f),
            end = Offset(stepX * i, size.height),
            strokeWidth = 1.dp.toPx(),
        )
    }

    val ampFactor = ((100 - healthScore).coerceIn(8, 85) / 85f) * (size.height * 0.38f)
    val path = Path()
    val samples = 72
    for (i in 0..samples) {
        val x = (i / samples.toFloat()) * size.width
        val phase = (i / samples.toFloat()) * 4f * 2f * PI.toFloat()
        val harmonic = sin(phase) + 0.35f * sin(phase * 2.4f)
        val y = midY - harmonic * ampFactor
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(
        path = path,
        color = strokeColor,
        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
