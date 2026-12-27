package com.northfield.bayscope.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


/**
 * Portable record models for bounded JSON backup and restore.
 */
@Serializable
data class BackupVehicleRecord(
    val id: String,
    val name: String,
    val year: Int,
    val makeModel: String,
    val engineCode: String = "",
    val odometerMiles: Int = 0,
)

@Serializable
data class BackupSessionRecord(
    val id: String,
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

@Serializable
data class BackupInspectionRecord(
    val id: String,
    val vehicleId: String,
    val mode: String,
    val findingName: String,
    val severity: String,
    val notes: String,
    val createdAtEpochMs: Long,
)

@Serializable
data class BayScopeBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val vehicles: List<BackupVehicleRecord>,
    val sessions: List<BackupSessionRecord>,
    val inspections: List<BackupInspectionRecord>,
)

/**
 * Security-hardened export & import serializer:
 * - Escapes spreadsheet formula injection prefixes (=, +, -, @, \t, \r)
 * - Enforces hard size and record-count bounds on JSON restore
 */
object ExportSanitizer {

    const val MAX_IMPORT_BYTES = 1_048_576
    const val MAX_VEHICLES = 50
    const val MAX_SESSIONS = 500
    const val MAX_INSPECTIONS = 500

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    /**
     * Neutralizes leading spreadsheet formula tokens and applies RFC-4180 CSV quoting.
     */
    fun sanitizeCsvCell(raw: String): String {
        val trimmedForCheck = raw.trimStart(' ')
        val neutralized = if (trimmedForCheck.isNotEmpty() &&
            trimmedForCheck[0] in charArrayOf('=', '+', '-', '@', '\t', '\r')
        ) {
            "'$raw"
        } else {
            raw
        }
        val needsQuotes = neutralized.contains(',') ||
            neutralized.contains('"') ||
            neutralized.contains('\n') ||
            neutralized.contains('\r')
        return if (needsQuotes) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun buildCsvExport(
        vehicleName: String,
        sessions: List<BackupSessionRecord>,
    ): String {
        val header = listOf(
            "Timestamp",
            "Vehicle",
            "DTC Code",
            "Fault Title",
            "Severity",
            "STFT B1 %",
            "LTFT B1 %",
            "Coolant C",
            "Charging V",
            "Health Score",
            "Mechanic Notes",
        ).joinToString(",") { sanitizeCsvCell(it) }

        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val rows = sessions.map { s ->
            val dateStr = fmt.format(Date(s.createdAtEpochMs))
            listOf(
                dateStr,
                vehicleName,
                s.dtcCode,
                s.dtcTitle,
                s.severity,
                String.format(Locale.US, "%.1f", s.stftB1Pct),
                String.format(Locale.US, "%.1f", s.ltftB1Pct),
                String.format(Locale.US, "%.1f", s.coolantWarmC),
                String.format(Locale.US, "%.1f", s.chargingV),
                s.healthScore.toString(),
                s.notes,
            ).joinToString(",") { sanitizeCsvCell(it) }
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun buildPlainTextHandoff(
        vehicleName: String,
        sessions: List<BackupSessionRecord>,
        inspections: List<BackupInspectionRecord>,
    ): String = buildString {
        appendLine("BAYSCOPE MECHANIC HANDOFF BRIEF")
        appendLine("Vehicle: $vehicleName")
        appendLine("========================================")
        if (sessions.isEmpty()) {
            appendLine("No logged OBD-II sessions yet.")
        } else {
            sessions.forEach { s ->
                appendLine("[${s.dtcCode}] ${s.dtcTitle} (${s.severity})")
                appendLine(
                    "  Trims: STFT ${s.stftB1Pct}% / LTFT ${s.ltftB1Pct}% | " +
                        "ECT: ${s.coolantWarmC} C | Alt: ${s.chargingV} V | Score: ${s.healthScore}/100",
                )
                if (s.notes.isNotBlank()) {
                    appendLine("  Notes: ${s.notes}")
                }
            }
        }
        if (inspections.isNotEmpty()) {
            appendLine()
            appendLine("ENGINE-BAY VISUAL CHECKS")
            inspections.forEach { ins ->
                appendLine("- ${ins.mode}: ${ins.findingName} (${ins.severity})")
                if (ins.notes.isNotBlank()) {
                    appendLine("  Notes: ${ins.notes}")
                }
            }
        }
    }

    fun encodeBackupJson(payload: BayScopeBackupPayload): String = json.encodeToString(payload)

    fun parseAndValidateImportJson(rawJson: String): Result<BayScopeBackupPayload> {
        val bytes = rawJson.toByteArray(Charsets.UTF_8)
        if (bytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(
                IllegalArgumentException("Backup file exceeds 1 MB limit (${bytes.size} bytes)."),
            )
        }
        return runCatching {
            val payload = json.decodeFromString<BayScopeBackupPayload>(rawJson)
            require(payload.vehicles.size <= MAX_VEHICLES) {
                "Too many vehicles (${payload.vehicles.size} > $MAX_VEHICLES)."
            }
            require(payload.sessions.size <= MAX_SESSIONS) {
                "Too many diagnostic sessions (${payload.sessions.size} > $MAX_SESSIONS)."
            }
            require(payload.inspections.size <= MAX_INSPECTIONS) {
                "Too many bay inspections (${payload.inspections.size} > $MAX_INSPECTIONS)."
            }
            payload
        }
    }
}
