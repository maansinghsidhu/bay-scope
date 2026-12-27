package com.northfield.bayscope.data.cloud

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.WriteBatch
import com.northfield.bayscope.BuildConfig
import com.northfield.bayscope.data.local.BayInspectionDao
import com.northfield.bayscope.data.local.BayInspectionEntity
import com.northfield.bayscope.data.local.BayScopeDao
import com.northfield.bayscope.data.local.DiagnosticSessionEntity
import com.northfield.bayscope.data.local.VehicleEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext



sealed interface CloudSyncState {
    data object UnavailableUnprovisioned : CloudSyncState
    data object SignedOut : CloudSyncState
    data class SignedIn(
        val email: String,
        val uid: String,
        val isSyncing: Boolean = false,
        val lastMessage: String = "Connected to BayScope tenant garage.",
    ) : CloudSyncState

    data class Error(val message: String) : CloudSyncState
}

interface GarageCloudSyncRepository {
    val syncState: StateFlow<CloudSyncState>
    suspend fun refreshAuthState()
    suspend fun signInWithGoogle(activity: Activity)
    suspend fun signOut()
    suspend fun syncLocalGarageToCloud()
}

/**
 * Optional multi-device cloud backup using Google Credential Manager +
 * tenant-locked FirebaseAuth + named Cloud Firestore DB ("bay-scope").
 */
class FirebaseGarageCloudSyncRepository(
    private val context: Context,
    private val dao: BayScopeDao,
    private val inspectionDao: BayInspectionDao,
) : GarageCloudSyncRepository {

    private val _syncState = MutableStateFlow<CloudSyncState>(CloudSyncState.SignedOut)
    override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()

    private fun isFirebaseAvailable(): Boolean = runCatching {
        FirebaseApp.getApps(context).isNotEmpty()
    }.getOrDefault(false)

    private fun tenantAuth(): FirebaseAuth = FirebaseAuth.getInstance().apply {
        setTenantId(BuildConfig.FIREBASE_TENANT_ID)
    }

    private fun namedFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)

    override suspend fun refreshAuthState() {
        if (!isFirebaseAvailable()) {
            _syncState.value = CloudSyncState.UnavailableUnprovisioned
            return
        }
        val user = runCatching { tenantAuth().currentUser }.getOrNull()
        _syncState.value = if (user != null) {
            CloudSyncState.SignedIn(
                email = user.email ?: "Signed-in Mechanic",
                uid = user.uid,
            )
        } else {
            CloudSyncState.SignedOut
        }
    }

    override suspend fun signInWithGoogle(activity: Activity) {
        if (!isFirebaseAvailable()) {
            _syncState.value = CloudSyncState.UnavailableUnprovisioned
            return
        }
        runCatching {
            val webClientIdRes = context.resources.getIdentifier(
                "default_web_client_id",
                "string",
                context.packageName,
            )
            check(webClientIdRes != 0) {
                "Google OAuth client not configured in google-services.json."
            }
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(context.getString(webClientIdRes))
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = CredentialManager.create(activity).getCredential(activity, request)
            val credential = result.credential
            check(
                credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
            ) { "Unsupported credential type returned." }

            val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
            val authResult = tenantAuth().signInWithCredential(firebaseCred).await()
            val signedUser = authResult.user ?: error("Firebase returned null user.")
            _syncState.value = CloudSyncState.SignedIn(
                email = signedUser.email ?: "Google Mechanic",
                uid = signedUser.uid,
                lastMessage = "Signed in to tenant ${BuildConfig.FIREBASE_TENANT_ID}.",
            )
        }.onFailure { err ->
            _syncState.value = CloudSyncState.Error(
                err.localizedMessage ?: "Google Sign-In failed or was canceled.",
            )
        }
    }

    override suspend fun signOut() {
        if (!isFirebaseAvailable()) {
            _syncState.value = CloudSyncState.UnavailableUnprovisioned
            return
        }
        runCatching { tenantAuth().signOut() }
        _syncState.value = CloudSyncState.SignedOut
    }

    override suspend fun syncLocalGarageToCloud() = withContext(Dispatchers.IO) {
        if (!isFirebaseAvailable()) {
            _syncState.value = CloudSyncState.UnavailableUnprovisioned
            return@withContext
        }
        val user = runCatching { tenantAuth().currentUser }.getOrNull()
        if (user == null) {
            _syncState.value = CloudSyncState.SignedOut
            return@withContext
        }
        _syncState.value = CloudSyncState.SignedIn(
            email = user.email ?: "Signed-in Mechanic",
            uid = user.uid,
            isSyncing = true,
            lastMessage = "Syncing vehicles & sessions to Firestore...",
        )

        runCatching {
            val db = namedFirestore()
            val vehicles = dao.getVehiclesOnce()
            val sessions = dao.getAllSessionsOnce()
            val inspections = inspectionDao.getAllInspectionsOnce()
            val batch = db.batch()
            enqueueVehicles(db, batch, user.uid, vehicles)
            enqueueSessions(db, batch, user.uid, sessions)
            enqueueInspections(db, batch, user.uid, inspections)
            batch.commit().await()
            val total = vehicles.size + sessions.size + inspections.size
            _syncState.value = CloudSyncState.SignedIn(
                email = user.email ?: "Signed-in Mechanic",
                uid = user.uid,
                isSyncing = false,
                lastMessage = "Synced $total garage records to DB '${BuildConfig.FIRESTORE_DATABASE_ID}'.",
            )
        }.onFailure { err ->
            _syncState.value = CloudSyncState.Error(
                "Cloud sync failed: ${err.localizedMessage ?: "Network unavailable"}",
            )
        }
    }

    private fun enqueueVehicles(
        db: FirebaseFirestore,
        batch: WriteBatch,
        uid: String,
        vehicles: List<VehicleEntity>,
    ) {
        vehicles.forEach { v ->
            val ref = db.collection("users").document(uid)
                .collection("records").document("vehicles")
                .collection("items").document(v.id)
            batch.set(
                ref,
                mapOf(
                    "id" to v.id,
                    "name" to v.name,
                    "year" to v.year,
                    "makeModel" to v.makeModel,
                    "engineCode" to v.engineCode,
                    "odometerMiles" to v.odometerMiles,
                    "createdAtEpochMs" to v.createdAtEpochMs,
                ),
                SetOptions.merge(),
            )
        }
    }

    private fun enqueueSessions(
        db: FirebaseFirestore,
        batch: WriteBatch,
        uid: String,
        sessions: List<DiagnosticSessionEntity>,
    ) {
        sessions.forEach { s ->
            val ref = db.collection("users").document(uid)
                .collection("records").document("dtc_sessions")
                .collection("items").document(s.id)
            batch.set(
                ref,
                mapOf(
                    "id" to s.id,
                    "vehicleId" to s.vehicleId,
                    "dtcCode" to s.dtcCode,
                    "dtcTitle" to s.dtcTitle,
                    "severity" to s.severity,
                    "stftB1Pct" to s.stftB1Pct,
                    "ltftB1Pct" to s.ltftB1Pct,
                    "coolantWarmC" to s.coolantWarmC,
                    "chargingV" to s.chargingV,
                    "healthScore" to s.healthScore,
                    "notes" to s.notes,
                    "createdAtEpochMs" to s.createdAtEpochMs,
                ),
                SetOptions.merge(),
            )
        }
    }

    private fun enqueueInspections(
        db: FirebaseFirestore,
        batch: WriteBatch,
        uid: String,
        inspections: List<BayInspectionEntity>,
    ) {
        inspections.forEach { ins ->
            val ref = db.collection("users").document(uid)
                .collection("records").document("bay_inspections")
                .collection("items").document(ins.id)
            batch.set(
                ref,
                mapOf(
                    "id" to ins.id,
                    "vehicleId" to ins.vehicleId,
                    "mode" to ins.mode,
                    "findingName" to ins.findingName,
                    "severity" to ins.severity,
                    "notes" to ins.notes,
                    "createdAtEpochMs" to ins.createdAtEpochMs,
                ),
                SetOptions.merge(),
            )
        }
    }
}
