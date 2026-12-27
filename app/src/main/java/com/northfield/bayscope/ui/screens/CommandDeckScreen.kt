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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.northfield.bayscope.BayScopeAction
import com.northfield.bayscope.BayScopeUiState
import com.northfield.bayscope.R
import com.northfield.bayscope.domain.DtcDecodeResult
import com.northfield.bayscope.domain.DtcDefinition
import com.northfield.bayscope.domain.ObdDtcCatalog
import com.northfield.bayscope.domain.SeverityLevel
import com.northfield.bayscope.ui.components.OscilloscopeHealthStrip
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommandDeckScreen(
    state: BayScopeUiState,
    onAction: (BayScopeAction) -> Unit,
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
            text = stringResource(R.string.deck_section_header),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = state.dtcInput,
            onValueChange = { onAction(BayScopeAction.DtcInputChanged(it)) },
            label = { Text(stringResource(R.string.deck_dtc_input_label)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (state.dtcInput.isNotEmpty()) {
                    IconButton(onClick = { onAction(BayScopeAction.DtcInputChanged("")) }) {
                        Icon(
                            Icons.Default.Clear,
                            contentDescription = stringResource(R.string.deck_clear_dtc_cd),
                        )
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { keyboard?.hide() }),
            modifier = Modifier.fillMaxWidth().testTag("dtc_input_field"),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ObdDtcCatalog.featuredCodes.forEach { code ->
                FilterChip(
                    selected = state.dtcInput.equals(code, ignoreCase = true),
                    onClick = { onAction(BayScopeAction.SelectPresetDtc(code)) },
                    label = { Text(code) },
                    modifier = Modifier.testTag("dtc_sample_$code"),
                )
            }
        }
        DtcResultSection(decodeResult = state.decodeResult)
        FreezeFrameSection(state = state, onAction = onAction)
        SessionLoggerCard(state = state, onAction = onAction)
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun DtcResultSection(decodeResult: DtcDecodeResult) {
    when (decodeResult) {
        is DtcDecodeResult.Decoded -> DecodedFaultCard(
            definition = decodeResult.definition,
            isExactMatch = decodeResult.isExactCatalogMatch,
        )
        is DtcDecodeResult.Invalid -> Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = decodeResult.reason,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}

@Composable
private fun DecodedFaultCard(
    definition: DtcDefinition,
    isExactMatch: Boolean,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("dtc_decode_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DecodedFaultHeader(definition = definition)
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
                    text = stringResource(R.string.deck_offline_j2012_note),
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
                    text = stringResource(R.string.deck_driveability_fmt, definition.drivableGuidance),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp),
                )
            }
            LikelyCausesAndSteps(definition = definition)
        }
    }
}

@Composable
private fun DecodedFaultHeader(definition: DtcDefinition) {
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
}

@Composable
private fun LikelyCausesAndSteps(definition: DtcDefinition) {
    Text(
        text = stringResource(R.string.deck_likely_causes_header),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    definition.likelyCauses.forEach { cause ->
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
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
        text = stringResource(R.string.deck_verification_steps_header),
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
        text = stringResource(R.string.deck_freeze_frame_focus_fmt, definition.freezeFrameFocus),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.secondary,
    )
}

@Composable
private fun FreezeFrameSection(
    state: BayScopeUiState,
    onAction: (BayScopeAction) -> Unit,
) {
    val ff = state.freezeFrameInput
    val report = state.freezeFrameReport
    val useF = state.preferences.useFahrenheit
    val displayTemp = if (useF) (ff.coolantWarmC * 9f / 5f + 32f) else ff.coolantWarmC
    val tempUnit = if (useF) " F" else " C"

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
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.ff_section_header),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = report.overallVerdict,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("ff_verdict_text"),
            )
            TrimSliderRow(stringResource(R.string.ff_stft_b1), ff.stftBank1Pct, -25f..25f, "%", "ff_stft_slider") { v ->
                onAction(BayScopeAction.UpdateFreezeFrame { it.copy(stftBank1Pct = v) })
            }
            TrimSliderRow(stringResource(R.string.ff_ltft_b1), ff.ltftBank1Pct, -25f..25f, "%", "ff_ltft_slider") { v ->
                onAction(BayScopeAction.UpdateFreezeFrame { it.copy(ltftBank1Pct = v) })
            }
            TrimSliderRow(
                label = stringResource(R.string.ff_coolant_temp),
                value = ff.coolantWarmC,
                valueRange = 40f..120f,
                unit = tempUnit,
                tag = "ff_coolant_slider",
                displayOverride = "${displayTemp.roundToInt()}$tempUnit",
            ) { v -> onAction(BayScopeAction.UpdateFreezeFrame { it.copy(coolantWarmC = v) }) }
            TrimSliderRow(
                label = stringResource(R.string.ff_alternator_voltage),
                value = ff.alternatorChargingV,
                valueRange = 11.5f..15.8f,
                unit = " V",
                tag = "ff_voltage_slider",
                displayOverride = String.format(Locale.US, "%.1f V", ff.alternatorChargingV),
            ) { v -> onAction(BayScopeAction.UpdateFreezeFrame { it.copy(alternatorChargingV = v) }) }
            DualBankAndFindings(state = state, onAction = onAction)
        }
    }
}

@Composable
private fun DualBankAndFindings(
    state: BayScopeUiState,
    onAction: (BayScopeAction) -> Unit,
) {
    val ff = state.freezeFrameInput
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.ff_dual_bank_toggle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = ff.hasDualBank,
            onCheckedChange = { checked ->
                onAction(BayScopeAction.UpdateFreezeFrame { it.copy(hasDualBank = checked) })
            },
        )
    }
    if (ff.hasDualBank) {
        TrimSliderRow(stringResource(R.string.ff_ltft_b2), ff.ltftBank2Pct, -25f..25f, "%", "ff_ltft_b2_slider") { v ->
            onAction(BayScopeAction.UpdateFreezeFrame { it.copy(ltftBank2Pct = v) })
        }
    }
    state.freezeFrameReport.findings.forEach { finding ->
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = finding.category,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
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

@Composable
private fun SessionLoggerCard(
    state: BayScopeUiState,
    onAction: (BayScopeAction) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val vehicleCaps = state.activeVehicle?.name?.uppercase()
                ?: stringResource(R.string.session_default_bay_caps)
            Text(
                text = stringResource(R.string.session_log_to_fmt, vehicleCaps),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = state.sessionNoteInput,
                onValueChange = { onAction(BayScopeAction.SessionNoteChanged(it)) },
                label = { Text(stringResource(R.string.session_note_label)) },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("session_note_field"),
            )
            Button(
                onClick = { onAction(BayScopeAction.SaveDiagnosticSession) },
                modifier = Modifier.fillMaxWidth().testTag("save_session_btn"),
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(stringResource(R.string.session_save_btn))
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
    displayOverride: String? = null,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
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
