package com.northfield.bayscope.domain

/**
 * Offline SAE J2012 P/B/C/U fault-code decoder with curated real-world definitions
 * and deterministic structural decoding for any valid 5-character code.
 */
object ObdDtcCatalog {

    private val dtcRegex = Regex("^[PBCU][0-3][0-9A-F]{3}$")

    val featuredCodes: List<String> = listOf(
        "P0171",
        "P0300",
        "P0420",
        "P0128",
        "P0455",
        "C0035",
        "B0100",
        "U0100",
    )

    val catalog: List<DtcDefinition> = curatedDtcCatalog

    private val catalogMap: Map<String, DtcDefinition> = catalog.associateBy { it.code }

    /**
     * Normalizes user input and returns a structured decode result.
     */
    fun decode(rawInput: String): DtcDecodeResult {
        val normalized = rawInput.trim().uppercase().replace(" ", "")
        if (normalized.isEmpty()) {
            return DtcDecodeResult.Invalid("Enter a 5-character SAE J2012 code such as P0171 or U0100.")
        }
        if (!dtcRegex.matches(normalized)) {
            return DtcDecodeResult.Invalid(
                "Format must be [P/B/C/U] + [0-3] + 3 hex characters (example: P0171, C0035, B0100, U0100).",
            )
        }
        val exact = catalogMap[normalized]
        if (exact != null) {
            return DtcDecodeResult.Decoded(definition = exact, isExactCatalogMatch = true)
        }
        return DtcDecodeResult.Decoded(
            definition = buildStructuralFallback(normalized),
            isExactCatalogMatch = false,
        )
    }

    /**
     * Filters curated catalog entries by code prefix or symptom keyword.
     */
    fun search(query: String): List<DtcDefinition> {
        val q = query.trim()
        if (q.isEmpty()) return catalog
        val lower = q.lowercase()
        return catalog.filter { def ->
            def.code.lowercase().contains(lower) ||
                def.title.lowercase().contains(lower) ||
                def.subsystem.lowercase().contains(lower) ||
                def.summary.lowercase().contains(lower)
        }
    }

    private fun buildStructuralFallback(code: String): DtcDefinition {
        val system = DtcSystem.entries.first { it.prefix == code[0] }
        val digit2 = code[1]
        val isGenericIso = digit2 == '0' || digit2 == '2'
        val originLabel = if (isGenericIso) "ISO/SAE Standardized" else "Manufacturer-Specific"
        val subsystem = resolveSubsystem(system, code[2])

        return DtcDefinition(
            code = code,
            system = system,
            subsystem = "$subsystem ($originLabel)",
            title = "${system.label} $originLabel Fault ($code)",
            summary = "Decoded via SAE J2012 structure: ${system.label} domain, $subsystem group, " +
                "${if (isGenericIso) "generic OBD-II standard" else "OEM-extended"} definition.",
            severity = when (system) {
                DtcSystem.POWERTRAIN -> SeverityLevel.CAUTION
                DtcSystem.NETWORK, DtcSystem.BODY -> SeverityLevel.CAUTION
                DtcSystem.CHASSIS -> SeverityLevel.ADVISORY
            },
            drivableGuidance = "Check vehicle driveability symptoms, warning lamps, " +
                "and freeze-frame data before travel.",
            likelyCauses = listOf(
                LikelyCause(
                    component = "$subsystem Sensor or Actuator",
                    probabilityPercent = 45,
                    inspectionHint = "Inspect connector locking tabs, pin tension, and fluid contamination.",
                ),
                LikelyCause(
                    component = "Wiring Harness / Ground Integrity",
                    probabilityPercent = 35,
                    inspectionHint = "Check harness routing near hot exhaust or moving brackets for chafe.",
                ),
                LikelyCause(
                    component = "Mechanical / Vacuum / Fluid Prerequisite",
                    probabilityPercent = 20,
                    inspectionHint = "Verify supply voltage, fluid level, and OEM TSBs for $code.",
                ),
            ),
            verificationSteps = listOf(
                "Inspect the $subsystem circuit connector and clean corrosion.",
                "Verify battery resting (>= 12.4 V) and charging (13.6-14.7 V) stability.",
                "Check OEM service bulletin for $code on your exact engine/chassis.",
            ),
            freezeFrameFocus = "Battery V, Engine RPM, ECT, Fuel Trims",
            isGenericIso = isGenericIso,
        )
    }

    private fun resolveSubsystem(system: DtcSystem, digit3: Char): String {
        if (system != DtcSystem.POWERTRAIN) {
            return when (system) {
                DtcSystem.CHASSIS -> "Braking, Steering & Suspension"
                DtcSystem.BODY -> "Restraints, HVAC & Cabin Electronics"
                DtcSystem.NETWORK -> "CAN / LIN Module Communication"
                DtcSystem.POWERTRAIN -> "General Powertrain"
            }
        }
        return when (digit3) {
            '0', '1', '2' -> "Fuel & Air Metering"
            '3' -> "Ignition System & Misfire"
            '4' -> "Auxiliary Emission Controls"
            '5' -> "Vehicle Speed, Idle & Auxiliary Inputs"
            '6' -> "Computer & Output Circuits"
            '7', '8', '9' -> "Transmission & Driveline"
            else -> "Extended Powertrain Subsystems"
        }
    }
}
