package com.northfield.bayscope.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext



private val Context.bayScopeDataStore: DataStore<Preferences> by preferencesDataStore(name = "bayscope_prefs")

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Dark Bay"),
    LIGHT("Daylight"),
}

data class UserPreferencesState(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val dynamicColor: Boolean = false,
    val useFahrenheit: Boolean = false,
    val activeVehicleId: String = DEFAULT_VEHICLE_ID,
    val debugProPreview: Boolean = false,
    val lastDtcCode: String = "P0171",
    val lastDtcTitle: String = "System Too Lean (Bank 1)",
    val lastVehicleName: String = "Primary Shop Bay",
    val lastHealthScore: Int = 88,
) {
    companion object {
        const val DEFAULT_VEHICLE_ID = "vehicle-default-01"
    }
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val USE_FAHRENHEIT = booleanPreferencesKey("use_fahrenheit")
        val ACTIVE_VEHICLE_ID = stringPreferencesKey("active_vehicle_id")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val LAST_DTC_CODE = stringPreferencesKey("last_dtc_code")
        val LAST_DTC_TITLE = stringPreferencesKey("last_dtc_title")
        val LAST_VEHICLE_NAME = stringPreferencesKey("last_vehicle_name")
        val LAST_HEALTH_SCORE = intPreferencesKey("last_health_score")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.bayScopeDataStore.data
        .map { prefs -> mapPrefs(prefs) }
        .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): UserPreferencesState = withContext(Dispatchers.IO) {
        mapPrefs(context.bayScopeDataStore.data.first())
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        withContext(Dispatchers.IO) {
            context.bayScopeDataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.bayScopeDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setUseFahrenheit(useFahrenheit: Boolean) {
        withContext(Dispatchers.IO) {
            context.bayScopeDataStore.edit { it[Keys.USE_FAHRENHEIT] = useFahrenheit }
        }
    }

    suspend fun setActiveVehicleId(vehicleId: String) {
        withContext(Dispatchers.IO) {
            context.bayScopeDataStore.edit { it[Keys.ACTIVE_VEHICLE_ID] = vehicleId }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.bayScopeDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun updateWidgetSummary(
        dtcCode: String,
        dtcTitle: String,
        vehicleName: String,
        healthScore: Int,
    ) {
        withContext(Dispatchers.IO) {
            context.bayScopeDataStore.edit { prefs ->
                prefs[Keys.LAST_DTC_CODE] = dtcCode
                prefs[Keys.LAST_DTC_TITLE] = dtcTitle
                prefs[Keys.LAST_VEHICLE_NAME] = vehicleName
                prefs[Keys.LAST_HEALTH_SCORE] = healthScore
            }
        }
    }

    private fun mapPrefs(prefs: Preferences): UserPreferencesState {
        val rawTheme = prefs[Keys.THEME_MODE]
        val theme = ThemeMode.entries.firstOrNull { it.name == rawTheme } ?: ThemeMode.DARK
        return UserPreferencesState(
            themeMode = theme,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            useFahrenheit = prefs[Keys.USE_FAHRENHEIT] ?: false,
            activeVehicleId = prefs[Keys.ACTIVE_VEHICLE_ID] ?: UserPreferencesState.DEFAULT_VEHICLE_ID,
            debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
            lastDtcCode = prefs[Keys.LAST_DTC_CODE] ?: "P0171",
            lastDtcTitle = prefs[Keys.LAST_DTC_TITLE] ?: "System Too Lean (Bank 1)",
            lastVehicleName = prefs[Keys.LAST_VEHICLE_NAME] ?: "Primary Shop Bay",
            lastHealthScore = prefs[Keys.LAST_HEALTH_SCORE] ?: 88,
        )
    }
}
