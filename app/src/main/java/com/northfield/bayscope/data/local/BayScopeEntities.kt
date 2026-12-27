package com.northfield.bayscope.data.local

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey val id: String,
    val name: String,
    val year: Int,
    val makeModel: String,
    val engineCode: String = "",
    val odometerMiles: Int = 0,
    val createdAtEpochMs: Long,
)

@Entity(
    tableName = "diagnostic_sessions",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["vehicleId"]), Index(value = ["dtcCode"])],
)
data class DiagnosticSessionEntity(
    @PrimaryKey val id: String,
    val vehicleId: String,
    val dtcCode: String,
    val dtcTitle: String,
    val severity: String,
    val stftB1Pct: Float,
    val ltftB1Pct: Float,
    val coolantWarmC: Float,
    val chargingV: Float,
    val healthScore: Int,
    val notes: String,
    val createdAtEpochMs: Long,
)

@Entity(
    tableName = "bay_inspections",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["vehicleId"])],
)
data class BayInspectionEntity(
    @PrimaryKey val id: String,
    val vehicleId: String,
    val mode: String,
    val findingName: String,
    val severity: String,
    val notes: String,
    val createdAtEpochMs: Long,
)

data class RecurringCodeCount(
    @ColumnInfo(name = "dtcCode") val dtcCode: String,
    @ColumnInfo(name = "occurrences") val occurrences: Int,
)

@Dao
interface BayScopeDao {
    @Query("SELECT * FROM vehicles ORDER BY createdAtEpochMs ASC")
    fun observeVehicles(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles ORDER BY createdAtEpochMs ASC")
    suspend fun getVehiclesOnce(): List<VehicleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVehicle(vehicle: VehicleEntity)

    @Query("DELETE FROM vehicles WHERE id = :vehicleId")
    suspend fun deleteVehicle(vehicleId: String)

    @Query(
        "SELECT * FROM diagnostic_sessions WHERE vehicleId = :vehicleId " +
            "ORDER BY createdAtEpochMs DESC",
    )
    fun observeSessionsForVehicle(vehicleId: String): Flow<List<DiagnosticSessionEntity>>

    @Query("SELECT * FROM diagnostic_sessions ORDER BY createdAtEpochMs DESC")
    fun observeAllSessions(): Flow<List<DiagnosticSessionEntity>>

    @Query("SELECT * FROM diagnostic_sessions ORDER BY createdAtEpochMs DESC")
    suspend fun getAllSessionsOnce(): List<DiagnosticSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: DiagnosticSessionEntity)

    @Query("DELETE FROM diagnostic_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query(
        "SELECT * FROM bay_inspections WHERE vehicleId = :vehicleId " +
            "ORDER BY createdAtEpochMs DESC",
    )
    fun observeInspectionsForVehicle(vehicleId: String): Flow<List<BayInspectionEntity>>

    @Query("SELECT * FROM bay_inspections ORDER BY createdAtEpochMs DESC")
    suspend fun getAllInspectionsOnce(): List<BayInspectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInspection(inspection: BayInspectionEntity)

    @Query("DELETE FROM bay_inspections WHERE id = :inspectionId")
    suspend fun deleteInspection(inspectionId: String)

    @Query(
        "SELECT dtcCode, COUNT(*) AS occurrences FROM diagnostic_sessions " +
            "GROUP BY dtcCode HAVING COUNT(*) > 1 ORDER BY occurrences DESC",
    )
    fun observeRecurringCodes(): Flow<List<RecurringCodeCount>>
}

@Database(
    entities = [
        VehicleEntity::class,
        DiagnosticSessionEntity::class,
        BayInspectionEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class BayScopeDatabase : RoomDatabase() {
    abstract fun bayScopeDao(): BayScopeDao

    companion object {
        @Volatile
        private var instance: BayScopeDatabase? = null

        fun getInstance(context: Context): BayScopeDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BayScopeDatabase::class.java,
                    "bayscope.db",
                ).build().also { instance = it }
            }
        }
    }
}
