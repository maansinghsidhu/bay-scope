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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.northfield.bayscope.BayScopeUiState
import com.northfield.bayscope.domain.DtcDecodeResult
import com.northfield.bayscope.domain.DtcDefinition
import com.northfield.bayscope.domain.FreezeFrameInput
import com.northfield.bayscope.domain.ObdDtcCatalog
import com.northfield.bayscope.domain.SeverityLevel
import com.northfield.bayscope.ui.components.OscilloscopeHealthStrip
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommandDeckScreen(
    state: BayScopeUiState,
    onDtcInputChanged: (String) -> Unit,
    onSelectPresetDtc: (String) -> Unit,
    onUpdateFreezeFrame: ((FreezeFrameInput) -> FreezeFrameInput) -> Unit,
    onSessionNoteChanged: (String) -> Unit,
    onSaveSession: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboard = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "SAE J2012 OBD-II DECODER",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        OutlinedTextField(
            value = state.dtcInput,
            onValueChange = onDtcInputChanged,
            label = { Text("Enter Fault Code (e.g. P0171, C0035, U0100)") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (state.dtcInput.isNotEmpty()) {
                    IconButton(onClick = { onDtcInputChanged("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear fault code")
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { keyboard?.hide() }),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dtc_input_field"),
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ObdDtcCatalog.featuredCodes.forEach { code ->
                FilterChip(
                    selected = state.dtcInput.equals(code, ignoreCase = true),
                    onClick = { onSelectPresetDtc(code) },
                    label = { Text(code) },
                    modifier = Modifier.testTag("dtc_sample_$code"),
                )
            }
        }

        when (val res = state.decodeResult) {
            is DtcDecodeResult.Decoded -> DecodedFaultCard(
                definition = res.definition,
                isExactMatch = res.isExactCatalogMatch,
            )
            is DtcDecodeResult.Invalid -> Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = res.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        FreezeFrameSection(
            state = state,
            onUpdateFreezeFrame = onUpdateFreezeFrame,
        )

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "LOG SESSION TO ${state.activeVehicle?.name?.uppercase() ?: "SHOP BAY"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = state.sessionNoteInput,
                    onValueChange = onSessionNoteChanged,
                    label = { Text("Symptom or test note (optional)") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("session_note_field"),
                )
                Button(
                    onClick = onSaveSession,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_session_btn"),
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text("Save Diagnostic Snapshot")
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun DecodedFaultCard(
    definition: DtcDefinition,
    isExactMatch: Boolean,
) {
    val severityBg = when (definition.severity) {
        SeverityLevel.CRITICAL -> MaterialTheme.colorScheme.error
        SeverityLevel.CAUTION -> MaterialTheme.colorScheme.primaryContainer
        SeverityLevel.ADVISORY -> MaterialTheme.colorScheme.secondaryContainer
    }
    val severityFg = when (definition.severity) {
        SeverityLevel.CRITICAL -> MaterialTheme.colorScheme.onError
        SeverityLevel.CAUTION -> MaterialTheme.colorScheme.onPrimaryContainer
        SeverityLevel.ADVISORY -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dtc_decode_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = definition.code,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("dtc_decoded_code"),
                    )
                    Text(
                        text = "${definition.system.label} • ${definition.subsystem}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(color = severityBg, shape = MaterialTheme.shapes.small) {
                    Text(
                        text = definition.severity.label.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = severityFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = definition.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("dtc_decoded_title"),
            )
            Text(
                text = definition.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!isExactMatch) {
                Text(
                    text = "Decoded offline via SAE J2012 structural specification.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Driveability: ${definition.drivableGuidance}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp),
                )
            }

            Text(
                text = "LIKELY ROOT CAUSES",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            definition.likelyCauses.forEach { cause ->
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = cause.component,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${cause.probabilityPercent}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { cause.probabilityPercent / 100f },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = cause.inspectionHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text = "BAY VERIFICATION STEPS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            definition.verificationSteps.forEachIndexed { index, step ->
                Text(
                    text = "${index + 1}. $step",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = "Freeze-Frame Focus: ${definition.freezeFrameFocus}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@Composable
private fun FreezeFrameSection(
    state: BayScopeUiState,
    onUpdateFreezeFrame: ((FreezeFrameInput) -> FreezeFrameInput) -> Unit,
) {
    val ff = state.freezeFrameInput
    val report = state.freezeFrameReport
    val useF = state.preferences.useFahrenheit

    OscilloscopeHealthStrip(
        healthScore = report.healthScore,
        bank1TotalTrimPct = report.bank1TotalTrimPct,
        warmUpSlopeCPerMin = report.warmUpSlopeCPerMin,
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "FREEZE-FRAME PLAUSIBILITY LAB",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = report.overallVerdict,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("ff_verdict_text"),
            )

            TrimSliderRow(
                label = "STFT Bank 1",
                value = ff.stftBank1Pct,
                valueRange = -25f..25f,
                unit = "%",
                tag = "ff_stft_slider",
                onValueChange = { v -> onUpdateFreezeFrame { it.copy(stftBank1Pct = v) } },
            )
            TrimSliderRow(
                label = "LTFT Bank 1",
                value = ff.ltftBank1Pct,
                valueRange = -25f..25f,
                unit = "%",
                tag = "ff_ltft_slider",
                onValueChange = { v -> onUpdateFreezeFrame { it.copy(ltftBank1Pct = v) } },
            )

            val displayTemp = if (useF) (ff.coolantWarmC * 9f / 5f + 32f) else ff.coolantWarmC
            val tempUnit = if (useF) " F" else " C"
            TrimSliderRow(
                label = "Warmed Coolant Temp",
                value = ff.coolantWarmC,
                displayOverride = "${displayTemp.roundToInt()}$tempUnit",
                valueRange = 40f..120f,
                unit = tempUnit,
                tag = "ff_coolant_slider",
                onValueChange = { v -> onUpdateFreezeFrame { it.copy(coolantWarmC = v) } },
            )
            TrimSliderRow(
                label = "Alternator Charging Voltage",
                value = ff.alternatorChargingV,
                displayOverride = String.format(Locale.US, "%.1f V", ff.alternatorChargingV),
                valueRange = 11.5f..15.8f,
                unit = " V",
                tag = "ff_voltage_slider",
                onValueChange = { v -> onUpdateFreezeFrame { it.copy(alternatorChargingV = v) } },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Dual-Bank V6/V8 Trim Comparison",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Switch(
                    checked = ff.hasDualBank,
                    onCheckedChange = { checked ->
                        onUpdateFreezeFrame { it.copy(hasDualBank = checked) }
                    },
                )
            }

            if (ff.hasDualBank) {
                TrimSliderRow(
                    label = "LTFT Bank 2",
                    value = ff.ltftBank2Pct,
                    valueRange = -25f..25f,
                    unit = "%",
                    tag = "ff_ltft_b2_slider",
                    onValueChange = { v -> onUpdateFreezeFrame { it.copy(ltftBank2Pct = v) } },
                )
            }

            report.findings.forEach { finding ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = finding.category,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = finding.metricReadout,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = finding.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrimSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    unit: String,
    tag: String,
    onValueChange: (Float) -> Unit,
    displayOverride: String? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = displayOverride ?: "${String.format(Locale.US, "%+.1f", value)}$unit",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.testTag(tag),
        )
    }
}
