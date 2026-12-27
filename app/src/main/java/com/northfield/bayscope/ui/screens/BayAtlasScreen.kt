package com.northfield.bayscope.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.northfield.bayscope.BayScopeUiState
import com.northfield.bayscope.domain.BayAtlasMode
import com.northfield.bayscope.domain.BayVisualAtlasCatalog
import com.northfield.bayscope.domain.BeltWearCondition
import com.northfield.bayscope.domain.FluidLeakProfile
import com.northfield.bayscope.domain.SeverityLevel
import com.northfield.bayscope.domain.SparkPlugCondition
import com.northfield.bayscope.ui.components.FluidLeakWheelComparator
import com.northfield.bayscope.ui.components.SparkPlugVisualComparator

@Composable
fun BayAtlasScreen(
    state: BayScopeUiState,
    onSelectMode: (BayAtlasMode) -> Unit,
    onSelectFluid: (String) -> Unit,
    onSelectPlug: (String) -> Unit,
    onSelectBelt: (String) -> Unit,
    onJumpToDtc: (String) -> Unit,
    onSaveInspection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "ENGINE-BAY VISUAL WEAR ATLAS",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            BayAtlasMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = state.atlasMode == mode,
                    onClick = { onSelectMode(mode) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = BayAtlasMode.entries.size,
                    ),
                    modifier = Modifier.testTag("atlas_mode_${mode.name}"),
                ) {
                    Text(mode.label, maxLines = 1)
                }
            }
        }

        when (state.atlasMode) {
            BayAtlasMode.LEAK_WHEEL -> {
                val selected = BayVisualAtlasCatalog.fluidLeaks.first { it.id == state.selectedFluidId }
                FluidLeakWheelComparator(
                    fluids = BayVisualAtlasCatalog.fluidLeaks,
                    selectedId = state.selectedFluidId,
                    onSelectFluid = onSelectFluid,
                )
                FluidLeakDetailCard(fluid = selected)
            }
            BayAtlasMode.SPARK_PLUGS -> {
                val selected = BayVisualAtlasCatalog.sparkPlugConditions.first { it.id == state.selectedPlugId }
                SparkPlugVisualComparator(
                    conditions = BayVisualAtlasCatalog.sparkPlugConditions,
                    selectedId = state.selectedPlugId,
                    onSelectCondition = onSelectPlug,
                )
                SparkPlugDetailCard(
                    condition = selected,
                    onJumpToDtc = onJumpToDtc,
                )
            }
            BayAtlasMode.SERPENTINE_BELT -> {
                val selected = BayVisualAtlasCatalog.beltWearConditions.first { it.id == state.selectedBeltId }
                BeltWearSelector(
                    conditions = BayVisualAtlasCatalog.beltWearConditions,
                    selectedId = state.selectedBeltId,
                    onSelectBelt = onSelectBelt,
                )
                BeltWearDetailCard(condition = selected)
            }
        }

        Button(
            onClick = onSaveInspection,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_inspection_btn"),
        ) {
            Icon(Icons.Default.AddTask, contentDescription = null)
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text("Log Visual Check to Garage")
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun FluidLeakDetailCard(fluid: FluidLeakProfile) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SeverityBannerRow(label = "LEAK PROFILE", severity = fluid.severity)
            Text(
                text = fluid.smellAndFeel,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "COMMON ORIGIN POINTS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            fluid.commonOrigins.forEach { origin ->
                Text(
                    text = "• $origin",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Action: ${fluid.immediateAction}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SparkPlugDetailCard(
    condition: SparkPlugCondition,
    onJumpToDtc: (String) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SeverityBannerRow(label = "DEPOSIT DIAGNOSIS", severity = condition.severity)
            Text(
                text = condition.diagnosis,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (condition.linkedDtcs.isNotEmpty()) {
                Text(
                    text = "LINKED OBD-II CODES (TAP TO DECODE)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    condition.linkedDtcs.forEach { dtc ->
                        FilterChip(
                            selected = false,
                            onClick = { onJumpToDtc(dtc) },
                            label = { Text(dtc) },
                        )
                    }
                }
            }
            Text(
                text = "VERIFICATION & REPAIR STEPS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            condition.correctiveSteps.forEachIndexed { index, step ->
                Text(
                    text = "${index + 1}. $step",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BeltWearSelector(
    conditions: List<BeltWearCondition>,
    selectedId: String,
    onSelectBelt: (String) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        conditions.forEach { belt ->
            FilterChip(
                selected = belt.id == selectedId,
                onClick = { onSelectBelt(belt.id) },
                label = { Text(belt.name) },
                modifier = Modifier.testTag("belt_chip_${belt.id}"),
            )
        }
    }
}

@Composable
private fun BeltWearDetailCard(condition: BeltWearCondition) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SeverityBannerRow(label = "BELT WEAR TREE", severity = condition.severity)
            Text(
                text = condition.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Visual Cue: ${condition.visualCue}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Root Cause: ${condition.rootCause}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            condition.actionChecklist.forEachIndexed { idx, step ->
                Text(
                    text = "${idx + 1}. $step",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun SeverityBannerRow(
    label: String,
    severity: SeverityLevel,
) {
    val bg = when (severity) {
        SeverityLevel.CRITICAL -> MaterialTheme.colorScheme.error
        SeverityLevel.CAUTION -> MaterialTheme.colorScheme.primaryContainer
        SeverityLevel.ADVISORY -> MaterialTheme.colorScheme.secondaryContainer
    }
    val fg = when (severity) {
        SeverityLevel.CRITICAL -> MaterialTheme.colorScheme.onError
        SeverityLevel.CAUTION -> MaterialTheme.colorScheme.onPrimaryContainer
        SeverityLevel.ADVISORY -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(color = bg, shape = MaterialTheme.shapes.small) {
            Text(
                text = severity.label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}
