package com.northfield.bayscope.domain

import kotlin.math.abs
import kotlinx.serialization.Serializable

/**
 * Inputs captured from an OBD-II freeze-frame snapshot and multimeter check.
 */
@Serializable
data class FreezeFrameInput(
    val stftBank1Pct: Float = 2.0f,
    val ltftBank1Pct: Float = 4.0f,
    val stftBank2Pct: Float = 1.5f,
    val ltftBank2Pct: Float = 3.5f,
    val hasDualBank: Boolean = false,
    val coolantStartC: Float = 22.0f,
    val coolantWarmC: Float = 90.0f,
    val warmUpMinutes: Float = 9.0f,
    val batteryRestingV: Float = 12.6f,
    val alternatorChargingV: Float = 14.1f,
)

/**
 * Structured plausibility diagnostic finding produced by [FreezeFramePlausibilityEngine].
 */
@Serializable
data class PlausibilityFinding(
    val category: String,
    val severity: SeverityLevel,
    val summary: String,
    val metricReadout: String,
)

/**
 * Aggregated plausibility report combining fuel trim, thermal slope, and charging checks.
 */
@Serializable
data class FreezeFrameReport(
    val healthScore: Int,
    val bank1TotalTrimPct: Float,
    val bank2TotalTrimPct: Float,
    val warmUpSlopeCPerMin: Float,
    val overallVerdict: String,
    val findings: List<PlausibilityFinding>,
)

/**
 * Deterministic physics & threshold rules for freeze-frame OBD-II plausibility triage.
 */
object FreezeFramePlausibilityEngine {

    private const val TRIM_WARN_PCT = 10f
    private const val TRIM_CRIT_PCT = 18f
    private const val BANK_DIFF_WARN_PCT = 8f
    private const val THERMOSTAT_MIN_WARM_C = 78f
    private const val OVERHEAT_CRIT_C = 108f
    private const val MIN_WARMUP_SLOPE_C_PER_MIN = 3.5f
    private const val BATTERY_WEAK_V = 12.2f
    private const val ALT_LOW_V = 13.4f
    private const val ALT_HIGH_V = 14.9f

    fun evaluate(input: FreezeFrameInput): FreezeFrameReport {
        val findings = mutableListOf<PlausibilityFinding>()
        var penalty = 0

        val b1Total = input.stftBank1Pct + input.ltftBank1Pct
        val b2Total = input.stftBank2Pct + input.ltftBank2Pct

        penalty += evaluateFuelTrim(
            label = if (input.hasDualBank) "Bank 1 Fuel Trim" else "Fuel Trim",
            totalTrim = b1Total,
            findings = findings,
        )

        if (input.hasDualBank) {
            penalty += evaluateFuelTrim(
                label = "Bank 2 Fuel Trim",
                totalTrim = b2Total,
                findings = findings,
            )
            val bankDelta = abs(b1Total - b2Total)
            if (bankDelta > BANK_DIFF_WARN_PCT) {
                penalty += 15
                findings += PlausibilityFinding(
                    category = "Bank Imbalance",
                    severity = SeverityLevel.CAUTION,
                    summary = "Single-bank divergence points to an isolated intake gasket, O2, or injector fault.",
                    metricReadout = "Delta ${formatSigned(bankDelta)}%",
                )
            }
        }

        val safeMinutes = input.warmUpMinutes.coerceAtLeast(1f)
        val slope = (input.coolantWarmC - input.coolantStartC) / safeMinutes
        penalty += evaluateThermalPlausibility(input, slope, findings)
        penalty += evaluateVoltageWindows(input, findings)

        if (findings.isEmpty()) {
            findings += PlausibilityFinding(
                category = "All Systems Plausible",
                severity = SeverityLevel.ADVISORY,
                summary = "Fuel trims, thermostat warm-up slope, and charging voltages sit in normal OEM windows.",
                metricReadout = "Nominal",
            )
        }

        val score = (100 - penalty).coerceIn(5, 100)
        val verdict = when {
            findings.any { it.severity == SeverityLevel.CRITICAL } ->
                "Critical anomaly detected — verify root cause before highway driving."
            findings.any { it.severity == SeverityLevel.CAUTION } ->
                "Out-of-range telemetry found — inspect highlighted subsystems."
            else -> "Freeze-frame telemetry is consistent and healthy."
        }

        return FreezeFrameReport(
            healthScore = score,
            bank1TotalTrimPct = b1Total,
            bank2TotalTrimPct = b2Total,
            warmUpSlopeCPerMin = slope,
            overallVerdict = verdict,
            findings = findings,
        )
    }

    private fun evaluateFuelTrim(
        label: String,
        totalTrim: Float,
        findings: MutableList<PlausibilityFinding>,
    ): Int {
        val absTrim = abs(totalTrim)
        return when {
            totalTrim >= TRIM_CRIT_PCT -> {
                findings += PlausibilityFinding(
                    category = label,
                    severity = SeverityLevel.CRITICAL,
                    summary = "Severe positive trim (+>=18%): strong vacuum leak, MAF under-read, or weak fuel rail.",
                    metricReadout = "${formatSigned(totalTrim)}%",
                )
                30
            }
            totalTrim <= -TRIM_CRIT_PCT -> {
                findings += PlausibilityFinding(
                    category = label,
                    severity = SeverityLevel.CRITICAL,
                    summary = "Severe negative trim (<=-18%): leaking injector, stuck EVAP purge, or over-pressure.",
                    metricReadout = "${formatSigned(totalTrim)}%",
                )
                30
            }
            absTrim >= TRIM_WARN_PCT -> {
                val dir = if (totalTrim > 0f) "Lean bias" else "Rich bias"
                findings += PlausibilityFinding(
                    category = label,
                    severity = SeverityLevel.CAUTION,
                    summary = "$dir exceeds +/-10% normal adaptive band; inspect hoses, MAF, and O2 sensor.",
                    metricReadout = "${formatSigned(totalTrim)}%",
                )
                15
            }
            else -> 0
        }
    }

    private fun evaluateThermalPlausibility(
        input: FreezeFrameInput,
        slope: Float,
        findings: MutableList<PlausibilityFinding>,
    ): Int {
        if (input.coolantWarmC >= OVERHEAT_CRIT_C) {
            findings += PlausibilityFinding(
                category = "Thermal Overheat",
                severity = SeverityLevel.CRITICAL,
                summary = "Coolant reached >= 108 C: stop engine, check coolant level, fan operation, and thermostat.",
                metricReadout = "${input.coolantWarmC.toInt()} C",
            )
            return 35
        }
        if (input.warmUpMinutes >= 8f &&
            (input.coolantWarmC < THERMOSTAT_MIN_WARM_C || slope < MIN_WARMUP_SLOPE_C_PER_MIN)
        ) {
            findings += PlausibilityFinding(
                category = "Thermostat Warm-Up",
                severity = SeverityLevel.CAUTION,
                summary = "Slow warm-up or under-temp (< 78 C after 8+ min) matches stuck-open thermostat (P0128).",
                metricReadout = "${String.format(java.util.Locale.US, "%.1f", slope)} C/min",
            )
            return 18
        }
        return 0
    }

    private fun evaluateVoltageWindows(
        input: FreezeFrameInput,
        findings: MutableList<PlausibilityFinding>,
    ): Int {
        var penalty = 0
        if (input.batteryRestingV < BATTERY_WEAK_V) {
            penalty += 15
            findings += PlausibilityFinding(
                category = "Resting Battery",
                severity = SeverityLevel.CAUTION,
                summary = "Key-off battery below 12.2 V can trigger ghost U-codes and weak coil dwell.",
                metricReadout = "${String.format(java.util.Locale.US, "%.1f", input.batteryRestingV)} V",
            )
        }
        if (input.alternatorChargingV < ALT_LOW_V) {
            penalty += 22
            findings += PlausibilityFinding(
                category = "Alternator Output",
                severity = SeverityLevel.CRITICAL,
                summary = "Running voltage below 13.4 V indicates slipping serpentine belt or failing alternator.",
                metricReadout = "${String.format(java.util.Locale.US, "%.1f", input.alternatorChargingV)} V",
            )
        } else if (input.alternatorChargingV > ALT_HIGH_V) {
            penalty += 22
            findings += PlausibilityFinding(
                category = "Voltage Regulator",
                severity = SeverityLevel.CRITICAL,
                summary = "Running voltage above 14.9 V risks boiling battery and damaging ECU drivers.",
                metricReadout = "${String.format(java.util.Locale.US, "%.1f", input.alternatorChargingV)} V",
            )
        }
        return penalty
    }

    private fun formatSigned(value: Float): String {
        val rounded = String.format(java.util.Locale.US, "%.1f", value)
        return if (value >= 0f) "+$rounded" else rounded
    }
}
