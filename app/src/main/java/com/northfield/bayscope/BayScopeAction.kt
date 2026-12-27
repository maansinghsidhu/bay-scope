package com.northfield.bayscope

import android.app.Activity
import android.graphics.Bitmap
import com.northfield.bayscope.data.billing.PlanOption
import com.northfield.bayscope.data.local.ThemeMode
import com.northfield.bayscope.domain.BayAtlasMode
import com.northfield.bayscope.domain.FreezeFrameInput



sealed interface BayScopeAction {
    data class DtcInputChanged(val value: String) : BayScopeAction
    data class SelectPresetDtc(val code: String) : BayScopeAction
    data class UpdateFreezeFrame(val transform: (FreezeFrameInput) -> FreezeFrameInput) : BayScopeAction
    data class SessionNoteChanged(val note: String) : BayScopeAction
    data object SaveDiagnosticSession : BayScopeAction
    data class DeleteSession(val sessionId: String) : BayScopeAction

    data class SetAtlasMode(val mode: BayAtlasMode) : BayScopeAction
    data class SelectFluidLeak(val id: String) : BayScopeAction
    data class SelectSparkPlug(val id: String) : BayScopeAction
    data class SelectBeltWear(val id: String) : BayScopeAction
    data object SaveAtlasInspection : BayScopeAction
    data class DeleteInspection(val inspectionId: String) : BayScopeAction

    data class SelectVehicle(val vehicleId: String) : BayScopeAction
    data class AddVehicle(
        val name: String,
        val year: Int,
        val makeModel: String,
        val engineCode: String,
        val odometer: Int,
    ) : BayScopeAction
    data class LogFilterChanged(val query: String) : BayScopeAction
    data object ExportTextHandoff : BayScopeAction
    data object ExportCsvHandoff : BayScopeAction
    data object ExportPdfHandoff : BayScopeAction
    data class ImportBackupJson(val rawJson: String) : BayScopeAction

    data class TriageDtcChanged(val code: String) : BayScopeAction
    data class TriageObservationChanged(val text: String) : BayScopeAction
    data class TriagePhotoSelected(val bitmap: Bitmap?) : BayScopeAction
    data object RunAiBayTriage : BayScopeAction

    data class SignInGoogle(val activity: Activity) : BayScopeAction
    data object SignOutGoogle : BayScopeAction
    data object SyncGarageToCloud : BayScopeAction

    data class SetThemeMode(val mode: ThemeMode) : BayScopeAction
    data class SetDynamicColor(val enabled: Boolean) : BayScopeAction
    data class SetUseFahrenheit(val enabled: Boolean) : BayScopeAction
    data class SetDebugProPreview(val enabled: Boolean) : BayScopeAction

    data object OpenPaywall : BayScopeAction
    data object DismissPaywall : BayScopeAction
    data class LaunchBillingPurchase(val activity: Activity, val plan: PlanOption) : BayScopeAction
    data object RestorePurchases : BayScopeAction
    data object RefreshPurchasesOnResume : BayScopeAction
    data object ClearBanner : BayScopeAction
    data class ShowBanner(val message: String) : BayScopeAction
}
