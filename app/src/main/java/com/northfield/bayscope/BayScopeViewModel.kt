package com.northfield.bayscope

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.northfield.bayscope.data.ai.BayAiRepository
import com.northfield.bayscope.data.ai.BayTriageRequest
import com.northfield.bayscope.data.ai.BayTriageResult
import com.northfield.bayscope.data.billing.EntitlementRepository
import com.northfield.bayscope.data.billing.EntitlementState
import com.northfield.bayscope.data.billing.PlanOption
import com.northfield.bayscope.data.cloud.CloudSyncState
import com.northfield.bayscope.data.cloud.GarageCloudSyncRepository
import com.northfield.bayscope.data.export.MechanicHandoffExporter
import com.northfield.bayscope.data.local.BayInspectionEntity
import com.northfield.bayscope.data.local.BayScopeDao
import com.northfield.bayscope.data.local.DiagnosticSessionEntity
import com.northfield.bayscope.data.local.RecurringCodeCount
import com.northfield.bayscope.data.local.ThemeMode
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
import com.northfield.bayscope.domain.DtcDefinition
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
    val catalogSearchQuery: String = "",
    val catalogMatches: List<DtcDefinition> = ObdDtcCatalog.catalog,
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
    val catalogSearchQuery: String = "",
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

class BayScopeViewModel(
    application: Application,
    private val dao: BayScopeDao,
    private val preferencesRepository: UserPreferencesRepository,
    private val entitlementRepository: EntitlementRepository,
    private val aiRepository: BayAiRepository,
    private val cloudSyncRepository: GarageCloudSyncRepository,
    private val exporter: MechanicHandoffExporter,
) : AndroidViewModel(application) {

    private val workState = MutableStateFlow(LocalWorkState())

    private val dbCombinedFlow = combine(
        dao.observeVehicles(),
        dao.observeAllSessions(),
        dao.observeRecurringCodes(),
        preferencesRepository.preferencesFlow,
    ) { vehicles, sessions, recurring, prefs ->
        DbSnapshot(vehicles, sessions, recurring, prefs)
    }

    private val allInspectionsFlow = MutableStateFlow<List<BayInspectionEntity>>(emptyList())

    val uiState: StateFlow<BayScopeUiState> = combine(
        workState,
        dbCombinedFlow,
        allInspectionsFlow,
        entitlementRepository.entitlementState,
        cloudSyncRepository.syncState,
    ) { work, db, inspections, entitlement, cloudSync ->
        val activeVehicle = db.vehicles.firstOrNull { it.id == db.prefs.activeVehicleId }
            ?: db.vehicles.firstOrNull()
        val vehicleSessions = if (activeVehicle != null) {
            db.sessions.filter { it.vehicleId == activeVehicle.id }
        } else {
            db.sessions
        }
        val vehicleInspections = if (activeVehicle != null) {
            inspections.filter { it.vehicleId == activeVehicle.id }
        } else {
            inspections
        }
        BayScopeUiState(
            dtcInput = work.dtcInput,
            decodeResult = work.decodeResult,
            catalogSearchQuery = work.catalogSearchQuery,
            catalogMatches = ObdDtcCatalog.search(work.catalogSearchQuery),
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
            dao.observeInspectionsForVehicle(UserPreferencesState.DEFAULT_VEHICLE_ID).collect {
                allInspectionsFlow.value = dao.getAllInspectionsOnce()
            }
        }
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                dao.observeInspectionsForVehicle(prefs.activeVehicleId).collect {
                    allInspectionsFlow.value = dao.getAllInspectionsOnce()
                }
            }
        }
    }

    private suspend fun ensureDefaultVehicle() {
        val existing = dao.getVehiclesOnce()
        if (existing.isEmpty()) {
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

    fun onDtcInputChanged(value: String) {
        val cleaned = value.uppercase().take(6)
        workState.update {
            it.copy(
                dtcInput = cleaned,
                decodeResult = ObdDtcCatalog.decode(cleaned),
                triageDtcInput = cleaned,
            )
        }
    }

    fun selectPresetDtc(code: String) {
        workState.update {
            it.copy(
                dtcInput = code,
                decodeResult = ObdDtcCatalog.decode(code),
                triageDtcInput = code,
            )
        }
    }

    fun onCatalogSearchChanged(query: String) {
        workState.update { it.copy(catalogSearchQuery = query) }
    }

    fun updateFreezeFrame(transform: (FreezeFrameInput) -> FreezeFrameInput) {
        workState.update { it.copy(freezeFrameInput = transform(it.freezeFrameInput)) }
    }

    fun onSessionNoteChanged(note: String) {
        workState.update { it.copy(sessionNoteInput = note.take(400)) }
    }

    fun saveCurrentDiagnosticSession() {
        val snapshot = uiState.value
        val vehicle = snapshot.activeVehicle ?: return
        val decoded = (snapshot.decodeResult as? DtcDecodeResult.Decoded)?.definition
        if (decoded == null) {
            setBanner("Enter a valid 5-character OBD-II code before saving.")
            return
        }
        val report = snapshot.freezeFrameReport
        val ff = snapshot.freezeFrameInput
        viewModelScope.launch {
            val session = DiagnosticSessionEntity(
                id = UUID.randomUUID().toString(),
                vehicleId = vehicle.id,
                dtcCode = decoded.code,
                dtcTitle = decoded.title,
                severity = decoded.severity.label,
                stftB1Pct = ff.stftBank1Pct,
                ltftB1Pct = ff.ltftBank1Pct,
                coolantWarmC = ff.coolantWarmC,
                chargingV = ff.alternatorChargingV,
                healthScore = report.healthScore,
                notes = snapshot.sessionNoteInput.trim(),
                createdAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertSession(session)
            preferencesRepository.updateWidgetSummary(
                dtcCode = decoded.code,
                dtcTitle = decoded.title,
                vehicleName = vehicle.name,
                healthScore = report.healthScore,
            )
            BayScopeGlanceWidget.refreshAll(getApplication())
            workState.update {
                it.copy(
                    sessionNoteInput = "",
                    bannerMessage = "Saved ${decoded.code} session to ${vehicle.name}.",
                )
            }
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            dao.deleteSession(sessionId)
            setBanner("Diagnostic session removed.")
        }
    }

    fun setAtlasMode(mode: BayAtlasMode) {
        workState.update { it.copy(atlasMode = mode) }
    }

    fun selectFluidLeak(id: String) {
        workState.update { it.copy(selectedFluidId = id) }
    }

    fun selectSparkPlug(id: String) {
        workState.update { it.copy(selectedPlugId = id) }
    }

    fun selectBeltWear(id: String) {
        workState.update { it.copy(selectedBeltId = id) }
    }

    fun saveCurrentAtlasInspection() {
        val snapshot = uiState.value
        val vehicle = snapshot.activeVehicle ?: return
        val (findingName, severity, summary) = when (snapshot.atlasMode) {
            BayAtlasMode.LEAK_WHEEL -> {
                val fluid = BayVisualAtlasCatalog.fluidLeaks.first { it.id == snapshot.selectedFluidId }
                Triple(fluid.name, fluid.severity.label, fluid.immediateAction)
            }
            BayAtlasMode.SPARK_PLUGS -> {
                val plug = BayVisualAtlasCatalog.sparkPlugConditions.first { it.id == snapshot.selectedPlugId }
                Triple(plug.name, plug.severity.label, plug.diagnosis)
            }
            BayAtlasMode.SERPENTINE_BELT -> {
                val belt = BayVisualAtlasCatalog.beltWearConditions.first { it.id == snapshot.selectedBeltId }
                Triple(belt.name, belt.severity.label, belt.rootCause)
            }
        }

        viewModelScope.launch {
            val entity = BayInspectionEntity(
                id = UUID.randomUUID().toString(),
                vehicleId = vehicle.id,
                mode = snapshot.atlasMode.label,
                findingName = findingName,
                severity = severity,
                notes = summary,
                createdAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertInspection(entity)
            allInspectionsFlow.value = dao.getAllInspectionsOnce()
            setBanner("Logged $findingName to ${vehicle.name}.")
        }
    }

    fun deleteInspection(inspectionId: String) {
        viewModelScope.launch {
            dao.deleteInspection(inspectionId)
            allInspectionsFlow.value = dao.getAllInspectionsOnce()
            setBanner("Inspection entry removed.")
        }
    }

    fun selectActiveVehicle(vehicleId: String) {
        viewModelScope.launch {
            preferencesRepository.setActiveVehicleId(vehicleId)
        }
    }

    fun addVehicle(name: String, year: Int, makeModel: String, engineCode: String, odometer: Int) {
        val snapshot = uiState.value
        if (!snapshot.entitlement.isPro && snapshot.vehicles.isNotEmpty()) {
            workState.update {
                it.copy(
                    showPaywall = true,
                    bannerMessage = "Free tier supports 1 vehicle. Upgrade to Pro for unlimited fleet vehicles.",
                )
            }
            return
        }
        if (name.isBlank() || makeModel.isBlank()) {
            setBanner("Vehicle name and make/model are required.")
            return
        }
        viewModelScope.launch {
            val newVehicle = VehicleEntity(
                id = UUID.randomUUID().toString(),
                name = name.trim().take(48),
                year = year.coerceIn(1980, 2030),
                makeModel = makeModel.trim().take(64),
                engineCode = engineCode.trim().take(32),
                odometerMiles = odometer.coerceAtLeast(0),
                createdAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertVehicle(newVehicle)
            preferencesRepository.setActiveVehicleId(newVehicle.id)
            setBanner("Added ${newVehicle.name} to garage.")
        }
    }

    fun onLogFilterChanged(query: String) {
        workState.update { it.copy(logFilterQuery = query) }
    }

    fun exportPlainTextHandoff() {
        val snapshot = uiState.value
        val vehicleName = snapshot.activeVehicle?.name ?: "Primary Shop Bay"
        val text = ExportSanitizer.buildPlainTextHandoff(
            vehicleName = vehicleName,
            sessions = snapshot.sessions.map { it.toBackup() },
            inspections = snapshot.inspections.map { it.toBackup() },
        )
        exporter.launchShareText(text, "BayScope Mechanic Handoff — $vehicleName")
    }

    fun exportCsvHandoff() {
        val snapshot = uiState.value
        val vehicleName = snapshot.activeVehicle?.name ?: "Primary Shop Bay"
        viewModelScope.launch {
            runCatching {
                val uri = exporter.writeCsvFile(vehicleName, snapshot.sessions.map { it.toBackup() })
                exporter.launchShareUri(uri, "text/csv", "BayScope CSV Log")
            }.onFailure { err ->
                setBanner("CSV export failed: ${err.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun exportProPdfHandoff() {
        val snapshot = uiState.value
        if (!snapshot.entitlement.isPro) {
            openPaywall()
            return
        }
        val vehicleName = snapshot.activeVehicle?.name ?: "Primary Shop Bay"
        viewModelScope.launch {
            runCatching {
                val uri = exporter.writePdfHandoffBrief(
                    vehicleName = vehicleName,
                    sessions = snapshot.sessions.map { it.toBackup() },
                    inspections = snapshot.inspections.map { it.toBackup() },
                )
                exporter.launchShareUri(uri, "application/pdf", "BayScope Mechanic Brief PDF")
            }.onFailure { err ->
                setBanner("PDF export failed: ${err.localizedMessage ?: "Unknown error"}")
            }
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

    fun importBackupJson(rawJson: String) {
        val parsed = ExportSanitizer.parseAndValidateImportJson(rawJson)
        parsed.onFailure { err ->
            setBanner("Import rejected: ${err.localizedMessage ?: "Invalid JSON"}")
            return
        }
        val payload = parsed.getOrThrow()
        viewModelScope.launch {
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
                dao.upsertSession(
                    DiagnosticSessionEntity(
                        id = s.id,
                        vehicleId = s.vehicleId,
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
                dao.upsertInspection(
                    BayInspectionEntity(
                        id = ins.id,
                        vehicleId = ins.vehicleId,
                        mode = ins.mode,
                        findingName = ins.findingName,
                        severity = ins.severity,
                        notes = ins.notes,
                        createdAtEpochMs = ins.createdAtEpochMs,
                    ),
                )
            }
            allInspectionsFlow.value = dao.getAllInspectionsOnce()
            setBanner(
                "Imported ${payload.vehicles.size} vehicles and ${payload.sessions.size} sessions.",
            )
        }
    }

    fun onTriageDtcChanged(code: String) {
        workState.update { it.copy(triageDtcInput = code.uppercase().take(6)) }
    }

    fun onTriageObservationChanged(text: String) {
        workState.update { it.copy(triageObservation = text.take(400)) }
    }

    fun setTriagePhoto(bitmap: Bitmap?) {
        workState.update { it.copy(triagePhoto = bitmap) }
    }

    fun runAiBayTriage() {
        val snapshot = uiState.value
        if (!snapshot.entitlement.isPro) {
            openPaywall()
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
            workState.update {
                it.copy(
                    isTriageLoading = false,
                    triageResult = result,
                )
            }
        }
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSyncRepository.signInWithGoogle(activity)
        }
    }

    fun signOutGoogle() {
        viewModelScope.launch {
            cloudSyncRepository.signOut()
        }
    }

    fun syncGarageToCloud() {
        if (!uiState.value.entitlement.isPro) {
            openPaywall()
            return
        }
        viewModelScope.launch {
            cloudSyncRepository.syncLocalGarageToCloud()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDynamicColor(enabled) }
    }

    fun setUseFahrenheit(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setUseFahrenheit(enabled) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        entitlementRepository.setDebugProPreview(enabled)
    }

    fun openPaywall() {
        workState.update { it.copy(showPaywall = true) }
    }

    fun dismissPaywall() {
        workState.update { it.copy(showPaywall = false) }
    }

    fun launchBillingPurchase(activity: Activity, plan: PlanOption) {
        entitlementRepository.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        entitlementRepository.restorePurchases()
    }

    fun refreshPurchasesOnResume() {
        entitlementRepository.refreshPurchases()
    }

    fun clearBanner() {
        workState.update { it.copy(bannerMessage = null) }
    }

    private fun setBanner(msg: String) {
        workState.update { it.copy(bannerMessage = msg) }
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

    private data class DbSnapshot(
        val vehicles: List<VehicleEntity>,
        val sessions: List<DiagnosticSessionEntity>,
        val recurring: List<RecurringCodeCount>,
        val prefs: UserPreferencesState,
    )
}

class BayScopeViewModelFactory(private val application: BayScopeApplication) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val c = application.container
        return BayScopeViewModel(
            application = application,
            dao = c.database.bayScopeDao(),
            preferencesRepository = c.preferencesRepository,
            entitlementRepository = c.entitlementRepository,
            aiRepository = c.aiRepository,
            cloudSyncRepository = c.cloudSyncRepository,
            exporter = c.exporter,
        ) as T
    }
}
