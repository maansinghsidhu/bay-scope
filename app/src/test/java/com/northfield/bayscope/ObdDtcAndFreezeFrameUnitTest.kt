package com.northfield.bayscope

import com.northfield.bayscope.domain.DtcDecodeResult
import com.northfield.bayscope.domain.DtcSystem
import com.northfield.bayscope.domain.FreezeFrameInput
import com.northfield.bayscope.domain.FreezeFramePlausibilityEngine
import com.northfield.bayscope.domain.ObdDtcCatalog
import com.northfield.bayscope.domain.SeverityLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test



class ObdDtcAndFreezeFrameUnitTest {

    @Test
    fun `decode normalizes whitespace and lowercase for exact catalog code`() {
        val result = ObdDtcCatalog.decode(" p0171 ")
        assertTrue(result is DtcDecodeResult.Decoded)
        val decoded = result as DtcDecodeResult.Decoded
        assertTrue(decoded.isExactCatalogMatch)
        assertEquals("P0171", decoded.definition.code)
        assertEquals(DtcSystem.POWERTRAIN, decoded.definition.system)
        assertTrue(decoded.definition.likelyCauses.isNotEmpty())
    }

    @Test
    fun `decode provides structural SAE J2012 fallback for unlisted valid code`() {
        val result = ObdDtcCatalog.decode("P0299")
        assertTrue(result is DtcDecodeResult.Decoded)
        val decoded = result as DtcDecodeResult.Decoded
        assertFalse(decoded.isExactCatalogMatch)
        assertEquals("P0299", decoded.definition.code)
        assertEquals(DtcSystem.POWERTRAIN, decoded.definition.system)
    }

    @Test
    fun `decode rejects invalid format and empty input`() {
        assertTrue(ObdDtcCatalog.decode("") is DtcDecodeResult.Invalid)
        assertTrue(ObdDtcCatalog.decode("P9999") is DtcDecodeResult.Invalid)
        assertTrue(ObdDtcCatalog.decode("XYZ12") is DtcDecodeResult.Invalid)
    }

    @Test
    fun `freeze frame plausibility flags severe lean trim and drops health score`() {
        val report = FreezeFramePlausibilityEngine.evaluate(
            FreezeFrameInput(
                stftBank1Pct = 11f,
                ltftBank1Pct = 13f,
                coolantStartC = 20f,
                coolantWarmC = 90f,
                warmUpMinutes = 10f,
                batteryRestingV = 12.6f,
                alternatorChargingV = 14.2f,
            ),
        )
        assertEquals(24f, report.bank1TotalTrimPct, 0.01f)
        assertTrue(report.healthScore <= 70)
        assertTrue(report.findings.any { it.severity == SeverityLevel.CRITICAL })
    }

    @Test
    fun `freeze frame plausibility detects stuck open thermostat and weak alternator`() {
        val report = FreezeFramePlausibilityEngine.evaluate(
            FreezeFrameInput(
                stftBank1Pct = 1f,
                ltftBank1Pct = 2f,
                coolantStartC = 22f,
                coolantWarmC = 66f,
                warmUpMinutes = 12f,
                batteryRestingV = 11.9f,
                alternatorChargingV = 12.5f,
            ),
        )
        assertTrue(report.findings.any { it.category == "Thermostat Warm-Up" })
        assertTrue(report.findings.any { it.category == "Alternator Output" })
        assertTrue(report.findings.any { it.category == "Resting Battery" })
    }

    @Test
    fun `freeze frame plausibility detects bank imbalance on dual bank engine`() {
        val report = FreezeFramePlausibilityEngine.evaluate(
            FreezeFrameInput(
                stftBank1Pct = 6f,
                ltftBank1Pct = 8f,
                stftBank2Pct = -1f,
                ltftBank2Pct = 0f,
                hasDualBank = true,
            ),
        )
        assertTrue(report.findings.any { it.category == "Bank Imbalance" })
    }
}
