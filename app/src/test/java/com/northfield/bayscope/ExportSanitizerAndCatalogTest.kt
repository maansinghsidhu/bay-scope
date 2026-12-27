package com.northfield.bayscope

import com.northfield.bayscope.data.ai.BayTriageRequest
import com.northfield.bayscope.data.ai.DeterministicOfflineTriage
import com.northfield.bayscope.data.ai.TriageSource
import com.northfield.bayscope.domain.BackupInspectionRecord
import com.northfield.bayscope.domain.BackupSessionRecord
import com.northfield.bayscope.domain.BackupVehicleRecord
import com.northfield.bayscope.domain.BayScopeBackupPayload
import com.northfield.bayscope.domain.BayVisualAtlasCatalog
import com.northfield.bayscope.domain.DtcDecodeResult
import com.northfield.bayscope.domain.ExportSanitizer
import com.northfield.bayscope.domain.ObdDtcCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test



class ExportSanitizerAndCatalogTest {

    @Test
    fun `sanitizeCsvCell neutralizes spreadsheet formula injection prefixes cleanly`() {
        assertEquals("'=CMD()", ExportSanitizer.sanitizeCsvCell("=CMD()"))
        assertEquals("'+1+1", ExportSanitizer.sanitizeCsvCell("+1+1"))
        assertEquals("'-2+3", ExportSanitizer.sanitizeCsvCell("-2+3"))
        assertEquals("'@SUM(A1)", ExportSanitizer.sanitizeCsvCell("@SUM(A1)"))
        assertEquals("\"'=A1,B1\"", ExportSanitizer.sanitizeCsvCell("=A1,B1"))
        assertEquals("Normal Note", ExportSanitizer.sanitizeCsvCell("Normal Note"))
    }

    @Test
    fun `backup json round-trip succeeds within bounds and rejects oversized payload`() {
        val payload = BayScopeBackupPayload(
            exportedAtEpochMs = 1735300000000L,
            vehicles = listOf(
                BackupVehicleRecord(
                    id = "v1",
                    name = "Shop Civic",
                    year = 2018,
                    makeModel = "Honda Civic",
                ),
            ),
            sessions = listOf(
                BackupSessionRecord(
                    id = "s1",
                    vehicleId = "v1",
                    dtcCode = "P0171",
                    dtcTitle = "System Too Lean (Bank 1)",
                    severity = "Caution",
                    stftB1Pct = 5f,
                    ltftB1Pct = 14f,
                    coolantWarmC = 90f,
                    chargingV = 14.1f,
                    healthScore = 82,
                    notes = "Smoke test pending",
                    createdAtEpochMs = 1735300000000L,
                ),
            ),
            inspections = listOf(
                BackupInspectionRecord(
                    id = "i1",
                    vehicleId = "v1",
                    mode = "Fluid Leaks",
                    findingName = "Coolant / Antifreeze",
                    severity = "Critical",
                    notes = "Dry crust near thermostat",
                    createdAtEpochMs = 1735300000000L,
                ),
            ),
        )
        val encoded = ExportSanitizer.encodeBackupJson(payload)
        val decoded = ExportSanitizer.parseAndValidateImportJson(encoded)
        assertTrue(decoded.isSuccess)
        assertEquals(1, decoded.getOrThrow().sessions.size)

        val oversized = "{\"vehicles\":[],\"sessions\":[],\"inspections\":[],\"pad\":\"" +
            "A".repeat(ExportSanitizer.MAX_IMPORT_BYTES + 100) + "\"}"
        val rejected = ExportSanitizer.parseAndValidateImportJson(oversized)
        assertFalse(rejected.isSuccess)
    }

    @Test
    fun `visual atlas catalog linked DTCs decode cleanly`() {
        assertEquals(7, BayVisualAtlasCatalog.fluidLeaks.size)
        assertEquals(6, BayVisualAtlasCatalog.sparkPlugConditions.size)
        assertEquals(5, BayVisualAtlasCatalog.beltWearConditions.size)

        BayVisualAtlasCatalog.sparkPlugConditions.flatMap { it.linkedDtcs }.forEach { code ->
            assertTrue("Expected $code to decode", ObdDtcCatalog.decode(code) is DtcDecodeResult.Decoded)
        }
    }

    @Test
    fun `deterministic offline triage builds ranked checks`() {
        val result = DeterministicOfflineTriage.build(
            request = BayTriageRequest(
                dtcCode = "P0171",
                stftB1Pct = 8f,
                ltftB1Pct = 14f,
                coolantWarmC = 90f,
                chargingV = 12.8f,
                visualObservation = "cracked intake boot",
            ),
            reason = "Offline test",
        )
        assertEquals(TriageSource.OFFLINE_HEURISTIC, result.source)
        assertTrue(result.checks.size >= 3)
        assertEquals(1, result.checks.first().rank)
    }
}
