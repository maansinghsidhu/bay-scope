package com.northfield.bayscope.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.bayscope.domain.FluidLeakProfile
import com.northfield.bayscope.domain.SparkPlugCondition
import com.northfield.bayscope.ui.theme.BayBrandAmber
import com.northfield.bayscope.ui.theme.BayBrandCyan
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Signature Interactive Engine-Bay Leak-Color & Viscosity Radial Wheel.
 * Tap any radial sector on the Canvas or select via accessible chip controls below.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FluidLeakWheelComparator(
    fluids: List<FluidLeakProfile>,
    selectedId: String,
    onSelectFluid: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val selectedIndex = fluids.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
    val selectedFluid = fluids[selectedIndex]
    val sweepAngle = 360f / fluids.size.toFloat()

    val targetNeedleAngle by animateFloatAsState(
        targetValue = -90f + selectedIndex * sweepAngle + sweepAngle / 2f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "fluidWheelAngle",
    )

    val outlineColor = MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "RADIAL FLUID-COLOR & VISCOSITY WHEEL",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Canvas(
                    modifier = Modifier
                        .size(230.dp)
                        .testTag("fluid_leak_wheel_canvas")
                        .semantics {
                            contentDescription = "Interactive fluid leak wheel, selected ${selectedFluid.name}"
                        }
                        .pointerInput(fluids) {
                            detectTapGestures { offset ->
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val dx = offset.x - center.x
                                val dy = offset.y - center.y
                                val distance = hypot(dx, dy)
                                val minR = size.minDimension * 0.14f
                                val maxR = size.minDimension * 0.48f
                                if (distance in minR..maxR) {
                                    var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                    deg = (deg + 90f + 360f) % 360f
                                    val idx = (deg / sweepAngle).toInt().coerceIn(0, fluids.lastIndex)
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectFluid(fluids[idx].id)
                                }
                            }
                        },
                ) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerRadius = size.minDimension * 0.44f
                    val innerRadius = size.minDimension * 0.21f

                    // Outer oscilloscope bezel ticks
                    for (tick in 0 until 28) {
                        val rad = (tick * (360f / 28f)) * (PI.toFloat() / 180f)
                        val r1 = outerRadius + 6.dp.toPx()
                        val r2 = outerRadius + if (tick % 4 == 0) 12.dp.toPx() else 9.dp.toPx()
                        drawLine(
                            color = outlineColor,
                            start = Offset(center.x + r1 * cos(rad), center.y + r1 * sin(rad)),
                            end = Offset(center.x + r2 * cos(rad), center.y + r2 * sin(rad)),
                            strokeWidth = if (tick % 4 == 0) 2.dp.toPx() else 1.dp.toPx(),
                        )
                    }

                    // 7 Fluid sectors
                    fluids.forEachIndexed { idx, fluid ->
                        val isSelected = idx == selectedIndex
                        val startDeg = -90f + idx * sweepAngle + 2.5f
                        val sectorSweep = sweepAngle - 5f
                        val radiusOffset = if (isSelected) 7.dp.toPx() else 0f
                        val sectorRadius = outerRadius + radiusOffset
                        val topLeft = Offset(center.x - sectorRadius, center.y - sectorRadius)
                        val arcSize = Size(sectorRadius * 2f, sectorRadius * 2f)

                        drawArc(
                            color = Color(fluid.colorHex),
                            startAngle = startDeg,
                            sweepAngle = sectorSweep,
                            useCenter = true,
                            topLeft = topLeft,
                            size = arcSize,
                        )

                        if (isSelected) {
                            drawArc(
                                color = BayBrandAmber,
                                startAngle = startDeg,
                                sweepAngle = sectorSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
                            )
                        }
                    }

                    // Inner hub obscuring center wedge tips
                    drawCircle(
                        color = surfaceColor,
                        radius = innerRadius + 6.dp.toPx(),
                        center = center,
                    )
                    drawCircle(
                        color = BayBrandCyan,
                        radius = innerRadius + 6.dp.toPx(),
                        center = center,
                        style = Stroke(width = 2.dp.toPx()),
                    )

                    // Needle pointer toward selected wedge
                    val needleRad = targetNeedleAngle * (PI.toFloat() / 180f)
                    val needleStart = Offset(
                        center.x + (innerRadius + 8.dp.toPx()) * cos(needleRad),
                        center.y + (innerRadius + 8.dp.toPx()) * sin(needleRad),
                    )
                    val needleEnd = Offset(
                        center.x + (innerRadius + 20.dp.toPx()) * cos(needleRad),
                        center.y + (innerRadius + 20.dp.toPx()) * sin(needleRad),
                    )
                    drawLine(
                        color = BayBrandAmber,
                        start = needleStart,
                        end = needleEnd,
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round,
                    )

                    // Droplet specimen inside hub
                    val dropPath = Path().apply {
                        moveTo(center.x, center.y - 16.dp.toPx())
                        cubicTo(
                            center.x + 13.dp.toPx(),
                            center.y - 1.dp.toPx(),
                            center.x + 14.dp.toPx(),
                            center.y + 15.dp.toPx(),
                            center.x,
                            center.y + 17.dp.toPx(),
                        )
                        cubicTo(
                            center.x - 14.dp.toPx(),
                            center.y + 15.dp.toPx(),
                            center.x - 13.dp.toPx(),
                            center.y - 1.dp.toPx(),
                            center.x,
                            center.y - 16.dp.toPx(),
                        )
                        close()
                    }
                    drawPath(
                        path = dropPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(selectedFluid.sheenColorHex),
                                Color(selectedFluid.colorHex),
                            ),
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = selectedFluid.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("selected_fluid_title"),
                )
                Text(
                    text = selectedFluid.viscosityLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            fluids.forEach { fluid ->
                val isSelected = fluid.id == selectedId
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectFluid(fluid.id)
                    },
                    label = { Text(fluid.name) },
                    modifier = Modifier.testTag("leak_chip_${fluid.id}"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
            }
        }
    }
}

/**
 * Interactive Spark-Plug Insulator & Electrode Deposit Visual Matcher on Compose Canvas.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SparkPlugVisualComparator(
    conditions: List<SparkPlugCondition>,
    selectedId: String,
    onSelectCondition: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val selected = conditions.firstOrNull { it.id == selectedId } ?: conditions.first()
    val shellMetal = MaterialTheme.colorScheme.onSurfaceVariant
    val bgCard = MaterialTheme.colorScheme.surfaceContainer

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            color = bgCard,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "SPARK-PLUG INSULATOR & ELECTRODE MATCHER",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .testTag("spark_plug_canvas")
                        .semantics {
                            contentDescription = "Spark plug electrode comparator showing ${selected.name}"
                        },
                ) {
                    val cx = size.width / 2f
                    val topY = 14.dp.toPx()

                    // Terminal stud
                    drawRoundRect(
                        color = shellMetal,
                        topLeft = Offset(cx - 8.dp.toPx(), topY),
                        size = Size(16.dp.toPx(), 16.dp.toPx()),
                        cornerRadius = CornerRadius(3.dp.toPx()),
                    )

                    // Ribbed white ceramic upper body
                    drawRoundRect(
                        color = Color(0xFFECEFF1),
                        topLeft = Offset(cx - 18.dp.toPx(), topY + 14.dp.toPx()),
                        size = Size(36.dp.toPx(), 42.dp.toPx()),
                        cornerRadius = CornerRadius(5.dp.toPx()),
                    )
                    for (rib in 0 until 3) {
                        val ry = topY + 22.dp.toPx() + rib * 10.dp.toPx()
                        drawLine(
                            color = Color(0xFFB0BEC5),
                            start = Offset(cx - 18.dp.toPx(), ry),
                            end = Offset(cx + 18.dp.toPx(), ry),
                            strokeWidth = 2.dp.toPx(),
                        )
                    }

                    // Hex steel shell + threaded barrel
                    drawRoundRect(
                        color = Color(0xFF5C6672),
                        topLeft = Offset(cx - 26.dp.toPx(), topY + 54.dp.toPx()),
                        size = Size(52.dp.toPx(), 24.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                    )
                    drawRoundRect(
                        color = Color(0xFF454E59),
                        topLeft = Offset(cx - 21.dp.toPx(), topY + 78.dp.toPx()),
                        size = Size(42.dp.toPx(), 36.dp.toPx()),
                        cornerRadius = CornerRadius(3.dp.toPx()),
                    )
                    for (thread in 0 until 4) {
                        val ty = topY + 84.dp.toPx() + thread * 8.dp.toPx()
                        drawLine(
                            color = Color(0xFF282E36),
                            start = Offset(cx - 22.dp.toPx(), ty),
                            end = Offset(cx + 22.dp.toPx(), ty),
                            strokeWidth = 2.5.dp.toPx(),
                        )
                    }

                    // Firing-end ceramic insulator nose (tinted by selected condition!)
                    val nosePath = Path().apply {
                        moveTo(cx - 14.dp.toPx(), topY + 114.dp.toPx())
                        lineTo(cx + 14.dp.toPx(), topY + 114.dp.toPx())
                        lineTo(cx + 9.dp.toPx(), topY + 136.dp.toPx())
                        lineTo(cx - 9.dp.toPx(), topY + 136.dp.toPx())
                        close()
                    }
                    drawPath(
                        path = nosePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(selected.insulatorTintHex),
                                Color(selected.depositHex),
                            ),
                        ),
                    )

                    // Center electrode
                    drawRect(
                        color = Color(0xFFD0D5DD),
                        topLeft = Offset(cx - 3.dp.toPx(), topY + 136.dp.toPx()),
                        size = Size(6.dp.toPx(), 10.dp.toPx()),
                    )

                    // Ground strap (J-hook)
                    val strapPath = Path().apply {
                        moveTo(cx + 15.dp.toPx(), topY + 114.dp.toPx())
                        lineTo(cx + 15.dp.toPx(), topY + 154.dp.toPx())
                        lineTo(cx - 4.dp.toPx(), topY + 154.dp.toPx())
                    }
                    drawPath(
                        path = strapPath,
                        color = Color(selected.depositHex),
                        style = Stroke(
                            width = 5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )

                    // Deposit texture cues around tip
                    val particleOffsets = listOf(
                        Offset(-6f, 124f),
                        Offset(5f, 129f),
                        Offset(-2f, 133f),
                        Offset(8f, 146f),
                        Offset(-7f, 142f),
                    )
                    particleOffsets.forEach { p ->
                        drawCircle(
                            color = Color(selected.depositHex),
                            radius = if (selected.id == "ash_deposits") 3.5.dp.toPx() else 2.2.dp.toPx(),
                            center = Offset(cx + p.x.dp.toPx(), topY + p.y.dp.toPx()),
                        )
                    }

                    // Spark gap callout line
                    drawLine(
                        color = BayBrandAmber,
                        start = Offset(cx + 28.dp.toPx(), topY + 146.dp.toPx()),
                        end = Offset(cx + 56.dp.toPx(), topY + 146.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = selected.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("selected_plug_title"),
                    )
                }
                Text(
                    text = selected.gapAppearance,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            conditions.forEach { plug ->
                FilterChip(
                    selected = plug.id == selectedId,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectCondition(plug.id)
                    },
                    label = { Text(plug.name) },
                    modifier = Modifier.testTag("plug_chip_${plug.id}"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
            }
        }
    }
}
