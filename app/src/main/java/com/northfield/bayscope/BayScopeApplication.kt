package com.northfield.bayscope

import android.app.Application
import com.northfield.bayscope.data.ai.BayAiRepository
import com.northfield.bayscope.data.ai.FirebaseBayAiRepository
import com.northfield.bayscope.data.billing.EntitlementRepository
import com.northfield.bayscope.data.billing.PlayBillingEntitlementRepository
import com.northfield.bayscope.data.cloud.FirebaseGarageCloudSyncRepository
import com.northfield.bayscope.data.cloud.GarageCloudSyncRepository
import com.northfield.bayscope.data.export.MechanicHandoffExporter
import com.northfield.bayscope.data.local.BayScopeDatabase
import com.northfield.bayscope.data.local.UserPreferencesRepository



class AppContainer(application: Application) {
    val database: BayScopeDatabase by lazy { BayScopeDatabase.getInstance(application) }
    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(application)
    }
    val entitlementRepository: EntitlementRepository by lazy {
        PlayBillingEntitlementRepository(application, preferencesRepository)
    }
    val aiRepository: BayAiRepository by lazy {
        FirebaseBayAiRepository(application)
    }
    val cloudSyncRepository: GarageCloudSyncRepository by lazy {
        FirebaseGarageCloudSyncRepository(
            application,
            database.bayScopeDao(),
            database.bayInspectionDao(),
        )
    }
    val exporter: MechanicHandoffExporter by lazy {
        MechanicHandoffExporter(application)
    }
}

class BayScopeApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
