package com.northfield.bayscope

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.northfield.bayscope.data.ai.BayAiRepository
import com.northfield.bayscope.data.ai.BayTriageRequest
import com.northfield.bayscope.data.ai.BayTriageResult
import com.northfield.bayscope.data.billing.EntitlementRepository
import com.northfield.bayscope.data.billing.EntitlementState
import com.northfield.bayscope.data.cloud.CloudSyncState
import com.northfield.bayscope.data.cloud.GarageCloudSyncRepository
import com.northfield.bayscope.data.export.MechanicHandoffExporter
import com.northfield.bayscope.data.local.BayInspectionDao
import com.northfield.bayscope.data.local.BayInspectionEntity
import com.northfield.bayscope.data.local.BayScopeDao
import com.northfield.bayscope.data.local.DiagnosticSessionEntity
import com.northfield.bayscope.data.local.RecurringCodeCount
import com.northfield.bayscope.data.local.UserPreferencesRepository
import com.northfield.bayscope.data.local.UserPreferencesState
import com.northfield.bayscope.data.local.VehicleEntity
import com.northfield.bayscope.domain.BackupInspectionRecord
import com.northfield.bayscope.domain.BackupSessionRecord
import com.northfield.bayscope.domain.BackupVehicleRecord
import com.northfield.bayscope.domain.BayAtlasMode
import com.northfield.bayscope.domain.BayScopeBackupPayload
import com.northfield.bayscope.domain.BayVisualAtlasCatalog
import com.northfield.bayscope.domain.DtcDecodeResult
import com.northfield.bayscope.domain.ExportSanitizer
import com.northfield.bayscope.domain.FreezeFrameInput
import com.northfield.bayscope.domain.FreezeFramePlausibilityEngine
import com.northfield.bayscope.domain.FreezeFrameReport
import com.northfield.bayscope.domain.ObdDtcCatalog
import com.northfield.bayscope.widget.BayScopeGlanceWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class BayScopeUiState(
    val dtcInput: String = "P0171",
    val decodeResult: DtcDecodeResult = ObdDtcCatalog.decode("P0171"),
    val freezeFrameInput: FreezeFrameInput = FreezeFrameInput(),
    val freezeFrameReport: FreezeFrameReport = FreezeFramePlausibilityEngine.evaluate(FreezeFrameInput()),
    val sessionNoteInput: String = "",
    val atlasMode: BayAtlasMode = BayAtlasMode.LEAK_WHEEL,
    val selectedFluidId: String = BayVisualAtlasCatalog.fluidLeaks.first().id,
    val selectedPlugId: String = BayVisualAtlasCatalog.sparkPlugConditions.first().id,
    val selectedBeltId: String = BayVisualAtlasCatalog.beltWearConditions.first().id,
    val vehicles: List<VehicleEntity> = emptyList(),
    val activeVehicle: VehicleEntity? = null,
    val sessions: List<DiagnosticSessionEntity> = emptyList(),
    val inspections: List<BayInspectionEntity> = emptyList(),
    val recurringCodes: List<RecurringCodeCount> = emptyList(),
    val logFilterQuery: String = "",
    val triageDtcInput: String = "P0171",
    val triageObservation: String = "",
    val triagePhoto: Bitmap? = null,
    val triageResult: BayTriageResult? = null,
    val isTriageLoading: Boolean = false,
    val preferences: UserPreferencesState = UserPreferencesState(),
    val entitlement: EntitlementState = EntitlementState(),
    val cloudSync: CloudSyncState = CloudSyncState.SignedOut,
    val showPaywall: Boolean = false,
    val bannerMessage: String? = null,
)

private data class LocalWorkState(
    val dtcInput: String = "P0171",
    val decodeResult: DtcDecodeResult = ObdDtcCatalog.decode("P0171"),
    val freezeFrameInput: FreezeFrameInput = FreezeFrameInput(),
    val sessionNoteInput: String = "",
    val atlasMode: BayAtlasMode = BayAtlasMode.LEAK_WHEEL,
    val selectedFluidId: String = BayVisualAtlasCatalog.fluidLeaks.first().id,
    val selectedPlugId: String = BayVisualAtlasCatalog.sparkPlugConditions.first().id,
    val selectedBeltId: String = BayVisualAtlasCatalog.beltWearConditions.first().id,
    val logFilterQuery: String = "",
    val triageDtcInput: String = "P0171",
    val triageObservation: String = "",
    val triagePhoto: Bitmap? = null,
    val triageResult: BayTriageResult? = null,
    val isTriageLoading: Boolean = false,
    val showPaywall: Boolean = false,
    val bannerMessage: String? = null,
)

private data class DbSnapshot(
    val vehicles: List<VehicleEntity>,
    val sessions: List<DiagnosticSessionEntity>,
    val inspections: List<BayInspectionEntity>,
    val recurring: List<RecurringCodeCount>,
    val prefs: UserPreferencesState,
)

class BayScopeViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle,
    private val dao: BayScopeDao,
    private val inspectionDao: BayInspectionDao,
    private val preferencesRepository: UserPreferencesRepository,
    private val entitlementRepository: EntitlementRepository,
    private val aiRepository: BayAiRepository,
    private val cloudSyncRepository: GarageCloudSyncRepository,
    private val exporter: MechanicHandoffExporter,
) : AndroidViewModel(application) {

    private val initialDtc = savedStateHandle.get<String>(KEY_DTC_INPUT) ?: "P0171"
    private val initialModeName = savedStateHandle.get<String>(KEY_ATLAS_MODE)
    private val workState = MutableStateFlow(
        LocalWorkState(
            dtcInput = initialDtc,
            decodeResult = ObdDtcCatalog.decode(initialDtc),
            sessionNoteInput = savedStateHandle.get<String>(KEY_SESSION_NOTE) ?: "",
            atlasMode = BayAtlasMode.entries.firstOrNull { it.name == initialModeName }
                ?: BayAtlasMode.LEAK_WHEEL,
            selectedFluidId = savedStateHandle.get<String>(KEY_FLUID_ID)
                ?: BayVisualAtlasCatalog.fluidLeaks.first().id,
            selectedPlugId = savedStateHandle.get<String>(KEY_PLUG_ID)
                ?: BayVisualAtlasCatalog.sparkPlugConditions.first().id,
            selectedBeltId = savedStateHandle.get<String>(KEY_BELT_ID)
                ?: BayVisualAtlasCatalog.beltWearConditions.first().id,
            logFilterQuery = savedStateHandle.get<String>(KEY_LOG_FILTER) ?: "",
            triageDtcInput = savedStateHandle.get<String>(KEY_TRIAGE_DTC) ?: initialDtc,
            triageObservation = savedStateHandle.get<String>(KEY_TRIAGE_OBS) ?: "",
            showPaywall = savedStateHandle.get<Boolean>(KEY_SHOW_PAYWALL) ?: false,
        ),
    )

    private val dbCombinedFlow = combine(
        dao.observeVehicles(),
        dao.observeAllSessions(),
        inspectionDao.observeAllInspections(),
        dao.observeRecurringCodes(),
        preferencesRepository.preferencesFlow,
    ) { vehicles, sessions, inspections, recurring, prefs ->
        DbSnapshot(vehicles, sessions, inspections, recurring, prefs)
    }

    val uiState: StateFlow<BayScopeUiState> = combine(
        workState,
        dbCombinedFlow,
        entitlementRepository.entitlementState,
        cloudSyncRepository.syncState,
    ) { work, db, entitlement, cloudSync ->
        val activeVehicle = db.vehicles.firstOrNull { it.id == db.prefs.activeVehicleId }
            ?: db.vehicles.firstOrNull()
        val vehicleSessions = if (activeVehicle != null) {
            db.sessions.filter { it.vehicleId == activeVehicle.id }
        } else {
            db.sessions
        }
        val vehicleInspections = if (activeVehicle != null) {
            db.inspections.filter { it.vehicleId == activeVehicle.id }
        } else {
            db.inspections
        }
        BayScopeUiState(
            dtcInput = work.dtcInput,
            decodeResult = work.decodeResult,
            freezeFrameInput = work.freezeFrameInput,
            freezeFrameReport = FreezeFramePlausibilityEngine.evaluate(work.freezeFrameInput),
            sessionNoteInput = work.sessionNoteInput,
            atlasMode = work.atlasMode,
            selectedFluidId = work.selectedFluidId,
            selectedPlugId = work.selectedPlugId,
            selectedBeltId = work.selectedBeltId,
            vehicles = db.vehicles,
            activeVehicle = activeVehicle,
            sessions = vehicleSessions,
            inspections = vehicleInspections,
            recurringCodes = db.recurring,
            logFilterQuery = work.logFilterQuery,
            triageDtcInput = work.triageDtcInput,
            triageObservation = work.triageObservation,
            triagePhoto = work.triagePhoto,
            triageResult = work.triageResult,
            isTriageLoading = work.isTriageLoading,
            preferences = db.prefs,
            entitlement = entitlement,
            cloudSync = cloudSync,
            showPaywall = work.showPaywall,
            bannerMessage = work.bannerMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BayScopeUiState(),
    )

    init {
        viewModelScope.launch {
            ensureDefaultVehicle()
            cloudSyncRepository.refreshAuthState()
            entitlementRepository.startConnection()
        }
    }

    fun dispatch(action: BayScopeAction) {
        when (action) {
            is BayScopeAction.DtcInputChanged,
            is BayScopeAction.SelectPresetDtc,
            is BayScopeAction.UpdateFreezeFrame,
            is BayScopeAction.SessionNoteChanged,
            BayScopeAction.SaveDiagnosticSession,
            is BayScopeAction.DeleteSession,
            -> handleDeckAction(action)

            is BayScopeAction.SetAtlasMode,
            is BayScopeAction.SelectFluidLeak,
            is BayScopeAction.SelectSparkPlug,
            is BayScopeAction.SelectBeltWear,
            BayScopeAction.SaveAtlasInspection,
            is BayScopeAction.DeleteInspection,
            is BayScopeAction.SelectVehicle,
            is BayScopeAction.AddVehicle,
            is BayScopeAction.LogFilterChanged,
            BayScopeAction.ExportTextHandoff,
            BayScopeAction.ExportCsvHandoff,
            BayScopeAction.ExportPdfHandoff,
            is BayScopeAction.ImportBackupJson,
            -> handleAtlasAndLogAction(action)

            is BayScopeAction.TriageDtcChanged,
            is BayScopeAction.TriageObservationChanged,
            is BayScopeAction.TriagePhotoSelected,
            BayScopeAction.RunAiBayTriage,
            is BayScopeAction.SignInGoogle,
            BayScopeAction.SignOutGoogle,
            BayScopeAction.SyncGarageToCloud,
            -> handleAiAndCloudAction(action)

            is BayScopeAction.SetThemeMode,
            is BayScopeAction.SetDynamicColor,
            is BayScopeAction.SetUseFahrenheit,
            is BayScopeAction.SetDebugProPreview,
            BayScopeAction.OpenPaywall,
            BayScopeAction.DismissPaywall,
            is BayScopeAction.LaunchBillingPurchase,
            BayScopeAction.RestorePurchases,
            BayScopeAction.RefreshPurchasesOnResume,
            BayScopeAction.ClearBanner,
            is BayScopeAction.ShowBanner,
            -> handleSettingsAndBillingAction(action)
        }
    }

    private fun handleDeckAction(action: BayScopeAction) {
        when (action) {
            is BayScopeAction.DtcInputChanged -> {
                val cleaned = action.value.uppercase().take(6)
                savedStateHandle[KEY_DTC_INPUT] = cleaned
                savedStateHandle[KEY_TRIAGE_DTC] = cleaned
                workState.update {
                    it.copy(
                        dtcInput = cleaned,
                        decodeResult = ObdDtcCatalog.decode(cleaned),
                        triageDtcInput = cleaned,
                    )
                }
            }
            is BayScopeAction.SelectPresetDtc -> {
                savedStateHandle[KEY_DTC_INPUT] = action.code
                savedStateHandle[KEY_TRIAGE_DTC] = action.code
                workState.update {
                    it.copy(
                        dtcInput = action.code,
                        decodeResult = ObdDtcCatalog.decode(action.code),
                        triageDtcInput = action.code,
                    )
                }
            }
            is BayScopeAction.UpdateFreezeFrame ->
                workState.update { it.copy(freezeFrameInput = action.transform(it.freezeFrameInput)) }
            is BayScopeAction.SessionNoteChanged -> {
                val clipped = action.note.take(400)
                savedStateHandle[KEY_SESSION_NOTE] = clipped
                workState.update { it.copy(sessionNoteInput = clipped) }
            }
            BayScopeAction.SaveDiagnosticSession -> saveCurrentDiagnosticSession()
            is BayScopeAction.DeleteSession ->
                viewModelScope.launch { dao.deleteSession(action.sessionId) }
            else -> Unit
        }
    }

    private fun handleAtlasAndLogAction(action: BayScopeAction) {
        when (action) {
            is BayScopeAction.SetAtlasMode -> {
                savedStateHandle[KEY_ATLAS_MODE] = action.mode.name
                workState.update { it.copy(atlasMode = action.mode) }
            }
            is BayScopeAction.SelectFluidLeak -> {
                savedStateHandle[KEY_FLUID_ID] = action.id
                workState.update { it.copy(selectedFluidId = action.id) }
            }
            is BayScopeAction.SelectSparkPlug -> {
                savedStateHandle[KEY_PLUG_ID] = action.id
                workState.update { it.copy(selectedPlugId = action.id) }
            }
            is BayScopeAction.SelectBeltWear -> {
                savedStateHandle[KEY_BELT_ID] = action.id
                workState.update { it.copy(selectedBeltId = action.id) }
            }
            BayScopeAction.SaveAtlasInspection -> saveCurrentAtlasInspection()
            is BayScopeAction.DeleteInspection ->
                viewModelScope.launch { inspectionDao.deleteInspection(action.inspectionId) }
            is BayScopeAction.SelectVehicle ->
                viewModelScope.launch { preferencesRepository.setActiveVehicleId(action.vehicleId) }
            is BayScopeAction.AddVehicle -> addVehicle(action)
            is BayScopeAction.LogFilterChanged -> {
                savedStateHandle[KEY_LOG_FILTER] = action.query
                workState.update { it.copy(logFilterQuery = action.query) }
            }
            BayScopeAction.ExportTextHandoff -> exportPlainTextHandoff()
            BayScopeAction.ExportCsvHandoff -> exportFileHandoff(isPdf = false)
            BayScopeAction.ExportPdfHandoff -> exportFileHandoff(isPdf = true)
            is BayScopeAction.ImportBackupJson -> importBackupJson(action.rawJson)
            else -> Unit
        }
    }

    private fun handleAiAndCloudAction(action: BayScopeAction) {
        when (action) {
            is BayScopeAction.TriageDtcChanged -> {
                val cleaned = action.code.uppercase().take(6)
                savedStateHandle[KEY_TRIAGE_DTC] = cleaned
                workState.update { it.copy(triageDtcInput = cleaned) }
            }
            is BayScopeAction.TriageObservationChanged -> {
                val clipped = action.text.take(400)
                savedStateHandle[KEY_TRIAGE_OBS] = clipped
                workState.update { it.copy(triageObservation = clipped) }
            }
            is BayScopeAction.TriagePhotoSelected ->
                workState.update { it.copy(triagePhoto = action.bitmap) }
            BayScopeAction.RunAiBayTriage -> runAiBayTriage()
            is BayScopeAction.SignInGoogle ->
                viewModelScope.launch { cloudSyncRepository.signInWithGoogle(action.activity) }
            BayScopeAction.SignOutGoogle ->
                viewModelScope.launch { cloudSyncRepository.signOut() }
            BayScopeAction.SyncGarageToCloud -> syncGarageToCloud()
            else -> Unit
        }
    }

    private fun handleSettingsAndBillingAction(action: BayScopeAction) {
        when (action) {
            is BayScopeAction.SetThemeMode ->
                viewModelScope.launch { preferencesRepository.setThemeMode(action.mode) }
            is BayScopeAction.SetDynamicColor ->
                viewModelScope.launch { preferencesRepository.setDynamicColor(action.enabled) }
            is BayScopeAction.SetUseFahrenheit ->
                viewModelScope.launch { preferencesRepository.setUseFahrenheit(action.enabled) }
            is BayScopeAction.SetDebugProPreview ->
                entitlementRepository.setDebugProPreview(action.enabled)
            BayScopeAction.OpenPaywall -> {
                savedStateHandle[KEY_SHOW_PAYWALL] = true
                workState.update { it.copy(showPaywall = true) }
            }
            BayScopeAction.DismissPaywall -> {
                savedStateHandle[KEY_SHOW_PAYWALL] = false
                workState.update { it.copy(showPaywall = false) }
            }
            is BayScopeAction.LaunchBillingPurchase ->
                entitlementRepository.launchPurchase(action.activity, action.plan)
            BayScopeAction.RestorePurchases ->
                entitlementRepository.restorePurchases()
            BayScopeAction.RefreshPurchasesOnResume ->
                entitlementRepository.refreshPurchases()
            BayScopeAction.ClearBanner ->
                workState.update { it.copy(bannerMessage = null) }
            is BayScopeAction.ShowBanner -> setBanner(action.message)
            else -> Unit
        }
    }

    fun buildBackupJson(): String {
        val snapshot = uiState.value
        val payload = BayScopeBackupPayload(
            exportedAtEpochMs = System.currentTimeMillis(),
            vehicles = snapshot.vehicles.map {
                BackupVehicleRecord(
                    id = it.id,
                    name = it.name,
                    year = it.year,
                    makeModel = it.makeModel,
                    engineCode = it.engineCode,
                    odometerMiles = it.odometerMiles,
                )
            },
            sessions = snapshot.sessions.map { it.toBackup() },
            inspections = snapshot.inspections.map { it.toBackup() },
        )
        return ExportSanitizer.encodeBackupJson(payload)
    }

    private suspend fun ensureDefaultVehicle() {
        if (dao.getVehiclesOnce().isEmpty()) {
            val defaultVehicle = VehicleEntity(
                id = UserPreferencesState.DEFAULT_VEHICLE_ID,
                name = "Primary Shop Bay",
                year = 2019,
                makeModel = "2.0L Turbo Gasoline",
                engineCode = "OBD-II CAN",
                odometerMiles = 64200,
                createdAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertVehicle(defaultVehicle)
            preferencesRepository.setActiveVehicleId(defaultVehicle.id)
        }
    }

    private fun saveCurrentDiagnosticSession() {
        val snapshot = uiState.value
        val vehicle = snapshot.activeVehicle ?: return
        val decoded = (snapshot.decodeResult as? DtcDecodeResult.Decoded)?.definition
        if (decoded == null) {
            setBanner("Enter a valid 5-character OBD-II code before saving.")
            return
        }
        val ff = snapshot.freezeFrameInput
        val score = snapshot.freezeFrameReport.healthScore
        viewModelScope.launch {
            dao.upsertSession(
                DiagnosticSessionEntity(
                    id = UUID.randomUUID().toString(),
                    vehicleId = vehicle.id,
                    dtcCode = decoded.code,
                    dtcTitle = decoded.title,
                    severity = decoded.severity.label,
                    stftB1Pct = ff.stftBank1Pct,
                    ltftB1Pct = ff.ltftBank1Pct,
                    coolantWarmC = ff.coolantWarmC,
                    chargingV = ff.alternatorChargingV,
                    healthScore = score,
                    notes = snapshot.sessionNoteInput.trim(),
                    createdAtEpochMs = System.currentTimeMillis(),
                ),
            )
            savedStateHandle[KEY_SESSION_NOTE] = ""
            preferencesRepository.updateWidgetSummary(decoded.code, decoded.title, vehicle.name, score)
            BayScopeGlanceWidget.refreshAll(getApplication())
            workState.update {
                it.copy(
                    sessionNoteInput = "",
                    bannerMessage = "Saved ${decoded.code} session to ${vehicle.name}.",
                )
            }
        }
    }

    private fun saveCurrentAtlasInspection() {
        val snapshot = uiState.value
        val vehicle = snapshot.activeVehicle ?: return
        val (findingName, severity, summary) = when (snapshot.atlasMode) {
            BayAtlasMode.LEAK_WHEEL -> {
                val f = BayVisualAtlasCatalog.fluidLeaks.first { it.id == snapshot.selectedFluidId }
                Triple(f.name, f.severity.label, f.immediateAction)
            }
            BayAtlasMode.SPARK_PLUGS -> {
                val p = BayVisualAtlasCatalog.sparkPlugConditions.first { it.id == snapshot.selectedPlugId }
                Triple(p.name, p.severity.label, p.diagnosis)
            }
            BayAtlasMode.SERPENTINE_BELT -> {
                val b = BayVisualAtlasCatalog.beltWearConditions.first { it.id == snapshot.selectedBeltId }
                Triple(b.name, b.severity.label, b.rootCause)
            }
        }
        viewModelScope.launch {
            inspectionDao.upsertInspection(
                BayInspectionEntity(
                    id = UUID.randomUUID().toString(),
                    vehicleId = vehicle.id,
                    mode = snapshot.atlasMode.label,
                    findingName = findingName,
                    severity = severity,
                    notes = summary,
                    createdAtEpochMs = System.currentTimeMillis(),
                ),
            )
            setBanner("Logged $findingName to ${vehicle.name}.")
        }
    }

    private fun addVehicle(action: BayScopeAction.AddVehicle) {
        val snapshot = uiState.value
        if (!snapshot.entitlement.isPro && snapshot.vehicles.isNotEmpty()) {
            savedStateHandle[KEY_SHOW_PAYWALL] = true
            workState.update {
                it.copy(
                    showPaywall = true,
                    bannerMessage = "Free tier supports 1 vehicle. Upgrade to Pro for unlimited fleet vehicles.",
                )
            }
            return
        }
        if (action.name.isBlank() || action.makeModel.isBlank()) {
            setBanner("Vehicle name and make/model are required.")
            return
        }
        viewModelScope.launch {
            val newVehicle = VehicleEntity(
                id = UUID.randomUUID().toString(),
                name = action.name.trim().take(48),
                year = action.year.coerceIn(1980, 2030),
                makeModel = action.makeModel.trim().take(64),
                engineCode = action.engineCode.trim().take(32),
                odometerMiles = action.odometer.coerceAtLeast(0),
                createdAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertVehicle(newVehicle)
            preferencesRepository.setActiveVehicleId(newVehicle.id)
            setBanner("Added ${newVehicle.name} to garage.")
        }
    }

    private fun exportPlainTextHandoff() {
        val snapshot = uiState.value
        val vehicleName = snapshot.activeVehicle?.name ?: "Primary Shop Bay"
        val text = ExportSanitizer.buildPlainTextHandoff(
            vehicleName = vehicleName,
            sessions = snapshot.sessions.map { it.toBackup() },
            inspections = snapshot.inspections.map { it.toBackup() },
        )
        exporter.launchShareText(text, "BayScope Mechanic Handoff — $vehicleName")
    }

    private fun exportFileHandoff(isPdf: Boolean) {
        val snapshot = uiState.value
        if (isPdf && !snapshot.entitlement.isPro) {
            savedStateHandle[KEY_SHOW_PAYWALL] = true
            workState.update { it.copy(showPaywall = true) }
            return
        }
        val vehicleName = snapshot.activeVehicle?.name ?: "Primary Shop Bay"
        viewModelScope.launch {
            runCatching {
                if (isPdf) {
                    val uri = exporter.writePdfHandoffBrief(
                        vehicleName,
                        snapshot.sessions.map { it.toBackup() },
                        snapshot.inspections.map { it.toBackup() },
                    )
                    exporter.launchShareUri(uri, "application/pdf", "BayScope Mechanic Brief PDF")
                } else {
                    val uri = exporter.writeCsvFile(vehicleName, snapshot.sessions.map { it.toBackup() })
                    exporter.launchShareUri(uri, "text/csv", "BayScope CSV Log")
                }
            }.onFailure { err ->
                setBanner("Export failed: ${err.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    private fun importBackupJson(rawJson: String) {
        val parsed = ExportSanitizer.parseAndValidateImportJson(rawJson)
        parsed.onFailure { err ->
            setBanner("Import rejected: ${err.localizedMessage ?: "Invalid JSON"}")
            return
        }
        val payload = parsed.getOrThrow()
        viewModelScope.launch {
            runCatching {
                val existingIds = dao.getVehiclesOnce().map { it.id }.toSet()
                val knownVehicleIds = existingIds + payload.vehicles.map { it.id }.toSet()
                val fallbackVehicleId = existingIds.firstOrNull() ?: UserPreferencesState.DEFAULT_VEHICLE_ID

                payload.vehicles.forEach { v ->
                    dao.upsertVehicle(
                        VehicleEntity(
                            id = v.id,
                            name = v.name,
                            year = v.year,
                            makeModel = v.makeModel,
                            engineCode = v.engineCode,
                            odometerMiles = v.odometerMiles,
                            createdAtEpochMs = System.currentTimeMillis(),
                        ),
                    )
                }
                payload.sessions.forEach { s ->
                    val targetVehicleId = if (s.vehicleId in knownVehicleIds) s.vehicleId else fallbackVehicleId
                    dao.upsertSession(
                        DiagnosticSessionEntity(
                            id = s.id,
                            vehicleId = targetVehicleId,
                            dtcCode = s.dtcCode,
                            dtcTitle = s.dtcTitle,
                            severity = s.severity,
                            stftB1Pct = s.stftB1Pct,
                            ltftB1Pct = s.ltftB1Pct,
                            coolantWarmC = s.coolantWarmC,
                            chargingV = s.chargingV,
                            healthScore = s.healthScore,
                            notes = s.notes,
                            createdAtEpochMs = s.createdAtEpochMs,
                        ),
                    )
                }
                payload.inspections.forEach { ins ->
                    val targetVehicleId = if (ins.vehicleId in knownVehicleIds) ins.vehicleId else fallbackVehicleId
                    inspectionDao.upsertInspection(
                        BayInspectionEntity(
                            id = ins.id,
                            vehicleId = targetVehicleId,
                            mode = ins.mode,
                            findingName = ins.findingName,
                            severity = ins.severity,
                            notes = ins.notes,
                            createdAtEpochMs = ins.createdAtEpochMs,
                        ),
                    )
                }
            }.onSuccess {
                setBanner("Imported ${payload.vehicles.size} vehicles and ${payload.sessions.size} sessions.")
            }.onFailure { err ->
                setBanner("Import failed: ${err.localizedMessage ?: "Database constraint error"}")
            }
        }
    }

    private fun runAiBayTriage() {
        val snapshot = uiState.value
        if (!snapshot.entitlement.isPro) {
            savedStateHandle[KEY_SHOW_PAYWALL] = true
            workState.update { it.copy(showPaywall = true) }
            return
        }
        val ff = snapshot.freezeFrameInput
        workState.update { it.copy(isTriageLoading = true) }
        viewModelScope.launch {
            val result = aiRepository.analyzeEngineBay(
                BayTriageRequest(
                    dtcCode = snapshot.triageDtcInput,
                    stftB1Pct = ff.stftBank1Pct,
                    ltftB1Pct = ff.ltftBank1Pct,
                    coolantWarmC = ff.coolantWarmC,
                    chargingV = ff.alternatorChargingV,
                    visualObservation = snapshot.triageObservation,
                    bayPhoto = snapshot.triagePhoto,
                ),
            )
            workState.update { it.copy(isTriageLoading = false, triageResult = result) }
        }
    }

    private fun syncGarageToCloud() {
        if (!uiState.value.entitlement.isPro) {
            savedStateHandle[KEY_SHOW_PAYWALL] = true
            workState.update { it.copy(showPaywall = true) }
            return
        }
        viewModelScope.launch { cloudSyncRepository.syncLocalGarageToCloud() }
    }

    private fun setBanner(msg: String) {
        workState.update { it.copy(bannerMessage = msg) }
    }

    companion object {
        private const val KEY_DTC_INPUT = "dtc_input"
        private const val KEY_SESSION_NOTE = "session_note"
        private const val KEY_ATLAS_MODE = "atlas_mode"
        private const val KEY_FLUID_ID = "fluid_id"
        private const val KEY_PLUG_ID = "plug_id"
        private const val KEY_BELT_ID = "belt_id"
        private const val KEY_LOG_FILTER = "log_filter"
        private const val KEY_TRIAGE_DTC = "triage_dtc"
        private const val KEY_TRIAGE_OBS = "triage_obs"
        private const val KEY_SHOW_PAYWALL = "show_paywall"
    }
}

private fun DiagnosticSessionEntity.toBackup() = BackupSessionRecord(
    id = id,
    vehicleId = vehicleId,
    dtcCode = dtcCode,
    dtcTitle = dtcTitle,
    severity = severity,
    stftB1Pct = stftB1Pct,
    ltftB1Pct = ltftB1Pct,
    coolantWarmC = coolantWarmC,
    chargingV = chargingV,
    healthScore = healthScore,
    notes = notes,
    createdAtEpochMs = createdAtEpochMs,
)

private fun BayInspectionEntity.toBackup() = BackupInspectionRecord(
    id = id,
    vehicleId = vehicleId,
    mode = mode,
    findingName = findingName,
    severity = severity,
    notes = notes,
    createdAtEpochMs = createdAtEpochMs,
)

class BayScopeViewModelFactory(private val application: BayScopeApplication) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val c = application.container
        return BayScopeViewModel(
            application = application,
            savedStateHandle = extras.createSavedStateHandle(),
            dao = c.database.bayScopeDao(),
            inspectionDao = c.database.bayInspectionDao(),
            preferencesRepository = c.preferencesRepository,
            entitlementRepository = c.entitlementRepository,
            aiRepository = c.aiRepository,
            cloudSyncRepository = c.cloudSyncRepository,
            exporter = c.exporter,
        ) as T
    }
}
