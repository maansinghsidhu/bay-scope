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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.bayscope.BayScopeAction
import com.northfield.bayscope.BayScopeUiState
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
            label = { Text("Filter sessions by code or note") },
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
            text = "GARAGE FLEET & HANDOFF LOG",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        OutlinedButton(onClick = onOpenAddVehicle, modifier = Modifier.testTag("add_vehicle_btn")) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.padding(horizontal = 2.dp))
            Text(if (state.entitlement.isPro) "Add Vehicle" else "Add Vehicle (Pro)")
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
                    text = "PRO RECURRING FAULT CORRELATION",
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
                text = "MECHANIC HANDOFF EXPORTS",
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
                    Text("Text Note")
                }
                OutlinedButton(
                    onClick = { onAction(BayScopeAction.ExportCsvHandoff) },
                    modifier = Modifier.testTag("export_csv_btn"),
                ) {
                    Text("CSV Log")
                }
                Button(
                    onClick = { onAction(BayScopeAction.ExportPdfHandoff) },
                    modifier = Modifier.testTag("export_pdf_btn"),
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(if (isPro) "Handoff PDF" else "PDF (Pro)")
                }
                OutlinedButton(
                    onClick = onOpenJsonBackup,
                    modifier = Modifier.testTag("export_json_btn"),
                ) {
                    Text("JSON Backup")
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
                text = "No saved diagnostic sessions yet. Decode a fault code in the Command Deck and tap Save.",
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
            text = "VISUAL ATLAS CHECKS",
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
                Icon(Icons.Default.Delete, contentDescription = "Delete session")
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
                Icon(Icons.Default.Delete, contentDescription = "Delete inspection")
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
        title = { Text("Delete Diagnostic Session?") },
        text = { Text("This removes the saved fault snapshot from your local log.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Delete") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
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
        title = { Text("Add Garage Vehicle") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Bay / Vehicle Nickname") },
                    singleLine = true,
                    modifier = Modifier.testTag("vehicle_name_field"),
                )
                OutlinedTextField(
                    value = makeModel,
                    onValueChange = { makeModel = it },
                    label = { Text("Make & Model (e.g. Civic Si)") },
                    singleLine = true,
                    modifier = Modifier.testTag("vehicle_make_field"),
                )
                OutlinedTextField(
                    value = yearText,
                    onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Model Year") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = engineCode,
                    onValueChange = { engineCode = it },
                    label = { Text("Engine / Trim (optional)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = odometerText,
                    onValueChange = { odometerText = it.filter(Char::isDigit).take(7) },
                    label = { Text("Odometer Miles") },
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
                Text("Save Vehicle")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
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
        title = { Text("JSON Garage Backup / Restore") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Copy JSON to back up, or paste a BayScope JSON payload (max 1 MB) to restore.",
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
        confirmButton = { Button(onClick = { onImport(payloadText) }) { Text("Restore JSON") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}
