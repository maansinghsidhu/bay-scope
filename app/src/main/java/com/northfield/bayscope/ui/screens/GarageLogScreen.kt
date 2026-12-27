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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.bayscope.BayScopeAction
import com.northfield.bayscope.BayScopeUiState
import com.northfield.bayscope.R
import com.northfield.bayscope.data.local.BayInspectionEntity
import com.northfield.bayscope.data.local.DiagnosticSessionEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun GarageLogScreen(
    state: BayScopeUiState,
    onAction: (BayScopeAction) -> Unit,
    onBuildBackupJson: () -> String,
    modifier: Modifier = Modifier,
) {
    var showAddVehicleDialog by rememberSaveable { mutableStateOf(false) }
    var showJsonBackupDialog by rememberSaveable { mutableStateOf(false) }
    var pendingDeleteSessionId by rememberSaveable { mutableStateOf<String?>(null) }

    val filteredSessions = remember(state.sessions, state.logFilterQuery) {
        val q = state.logFilterQuery.trim().lowercase()
        if (q.isEmpty()) {
            state.sessions
        } else {
            state.sessions.filter {
                it.dtcCode.lowercase().contains(q) ||
                    it.dtcTitle.lowercase().contains(q) ||
                    it.notes.lowercase().contains(q)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        VehicleFleetHeader(
            state = state,
            onSelectVehicle = { onAction(BayScopeAction.SelectVehicle(it)) },
            onOpenAddVehicle = { showAddVehicleDialog = true },
        )
        MechanicExportsCard(
            isPro = state.entitlement.isPro,
            onAction = onAction,
            onOpenJsonBackup = { showJsonBackupDialog = true },
        )
        OutlinedTextField(
            value = state.logFilterQuery,
            onValueChange = { onAction(BayScopeAction.LogFilterChanged(it)) },
            label = { Text(stringResource(R.string.log_filter_label)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("log_filter_field"),
        )
        SessionLogSection(
            sessions = filteredSessions,
            inspections = state.inspections,
            onRequestDeleteSession = { pendingDeleteSessionId = it },
            onDeleteInspection = { onAction(BayScopeAction.DeleteInspection(it)) },
        )
        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showAddVehicleDialog) {
        AddVehicleDialog(
            onDismiss = { showAddVehicleDialog = false },
            onConfirm = { name, year, make, engine, odo ->
                showAddVehicleDialog = false
                onAction(BayScopeAction.AddVehicle(name, year, make, engine, odo))
            },
        )
    }
    if (showJsonBackupDialog) {
        JsonBackupDialog(
            initialExportJson = onBuildBackupJson(),
            onDismiss = { showJsonBackupDialog = false },
            onImport = { raw ->
                showJsonBackupDialog = false
                onAction(BayScopeAction.ImportBackupJson(raw))
            },
        )
    }
    pendingDeleteSessionId?.let { targetId ->
        DeleteSessionConfirmDialog(
            onConfirm = {
                onAction(BayScopeAction.DeleteSession(targetId))
                pendingDeleteSessionId = null
            },
            onDismiss = { pendingDeleteSessionId = null },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VehicleFleetHeader(
    state: BayScopeUiState,
    onSelectVehicle: (String) -> Unit,
    onOpenAddVehicle: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.log_section_header),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        OutlinedButton(onClick = onOpenAddVehicle, modifier = Modifier.testTag("add_vehicle_btn")) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.padding(horizontal = 2.dp))
            Text(
                stringResource(
                    if (state.entitlement.isPro) R.string.log_add_vehicle else R.string.log_add_vehicle_pro,
                ),
            )
        }
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        state.vehicles.forEach { vehicle ->
            FilterChip(
                selected = vehicle.id == state.activeVehicle?.id,
                onClick = { onSelectVehicle(vehicle.id) },
                leadingIcon = { Icon(Icons.Default.DirectionsCar, contentDescription = null) },
                label = { Text("${vehicle.name} (${vehicle.year})") },
            )
        }
    }
    if (state.entitlement.isPro && state.recurringCodes.isNotEmpty()) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = stringResource(R.string.log_pro_recurring_header),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = state.recurringCodes.joinToString(" • ") { "${it.dtcCode} (${it.occurrences}x)" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MechanicExportsCard(
    isPro: Boolean,
    onAction: (BayScopeAction) -> Unit,
    onOpenJsonBackup: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.log_exports_header),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { onAction(BayScopeAction.ExportTextHandoff) },
                    modifier = Modifier.testTag("export_text_btn"),
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(stringResource(R.string.log_export_text))
                }
                OutlinedButton(
                    onClick = { onAction(BayScopeAction.ExportCsvHandoff) },
                    modifier = Modifier.testTag("export_csv_btn"),
                ) {
                    Text(stringResource(R.string.log_export_csv))
                }
                Button(
                    onClick = { onAction(BayScopeAction.ExportPdfHandoff) },
                    modifier = Modifier.testTag("export_pdf_btn"),
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(stringResource(if (isPro) R.string.log_export_pdf else R.string.log_export_pdf_pro))
                }
                OutlinedButton(
                    onClick = onOpenJsonBackup,
                    modifier = Modifier.testTag("export_json_btn"),
                ) {
                    Text(stringResource(R.string.log_export_json))
                }
            }
        }
    }
}

@Composable
private fun SessionLogSection(
    sessions: List<DiagnosticSessionEntity>,
    inspections: List<BayInspectionEntity>,
    onRequestDeleteSession: (String) -> Unit,
    onDeleteInspection: (String) -> Unit,
) {
    val dateFormatter = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.US) }
    if (sessions.isEmpty()) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.log_empty_sessions),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        }
    } else {
        sessions.forEach { session ->
            SessionRowCard(
                session = session,
                formattedDate = dateFormatter.format(Date(session.createdAtEpochMs)),
                onDelete = { onRequestDeleteSession(session.id) },
            )
        }
    }
    if (inspections.isNotEmpty()) {
        Text(
            text = stringResource(R.string.log_visual_checks_header),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        inspections.forEach { ins ->
            InspectionRowCard(inspection = ins, onDelete = { onDeleteInspection(ins.id) })
        }
    }
}

@Composable
private fun SessionRowCard(
    session: DiagnosticSessionEntity,
    formattedDate: String,
    onDelete: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${session.dtcCode} • ${session.dtcTitle}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Score ${session.healthScore}/100 • STFT ${session.stftB1Pct}% / " +
                        "LTFT ${session.ltftB1Pct}% • $formattedDate",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (session.notes.isNotBlank()) {
                    Text(text = session.notes, style = MaterialTheme.typography.bodyMedium)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.log_delete_session_cd))
            }
        }
    }
}

@Composable
private fun InspectionRowCard(
    inspection: BayInspectionEntity,
    onDelete: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${inspection.mode}: ${inspection.findingName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = inspection.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.log_delete_inspection_cd))
            }
        }
    }
}

@Composable
private fun DeleteSessionConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_delete_session_title)) },
        text = { Text(stringResource(R.string.dialog_delete_session_body)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.action_delete)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun AddVehicleDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int, String, String, Int) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var yearText by rememberSaveable { mutableStateOf("2020") }
    var makeModel by rememberSaveable { mutableStateOf("") }
    var engineCode by rememberSaveable { mutableStateOf("") }
    var odometerText by rememberSaveable { mutableStateOf("50000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_add_vehicle_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.dialog_vehicle_name_label)) },
                    singleLine = true,
                    modifier = Modifier.testTag("vehicle_name_field"),
                )
                OutlinedTextField(
                    value = makeModel,
                    onValueChange = { makeModel = it },
                    label = { Text(stringResource(R.string.dialog_vehicle_make_label)) },
                    singleLine = true,
                    modifier = Modifier.testTag("vehicle_make_field"),
                )
                OutlinedTextField(
                    value = yearText,
                    onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                    label = { Text(stringResource(R.string.dialog_vehicle_year_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = engineCode,
                    onValueChange = { engineCode = it },
                    label = { Text(stringResource(R.string.dialog_vehicle_engine_label)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = odometerText,
                    onValueChange = { odometerText = it.filter(Char::isDigit).take(7) },
                    label = { Text(stringResource(R.string.dialog_vehicle_odo_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        name,
                        yearText.toIntOrNull() ?: 2020,
                        makeModel,
                        engineCode,
                        odometerText.toIntOrNull() ?: 0,
                    )
                },
                modifier = Modifier.testTag("confirm_add_vehicle_btn"),
            ) {
                Text(stringResource(R.string.dialog_save_vehicle_btn))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun JsonBackupDialog(
    initialExportJson: String,
    onDismiss: () -> Unit,
    onImport: (String) -> Unit,
) {
    var payloadText by rememberSaveable { mutableStateOf(initialExportJson) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_json_backup_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.dialog_json_backup_hint),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = payloadText,
                    onValueChange = { payloadText = it },
                    minLines = 5,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(onClick = { onImport(payloadText) }) {
                Text(stringResource(R.string.dialog_restore_json_btn))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } },
    )
}
