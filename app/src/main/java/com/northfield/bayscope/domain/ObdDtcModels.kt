package com.northfield.bayscope.domain

import kotlinx.serialization.Serializable



/**
 * Primary SAE J2012 fault system prefix.
 */
@Serializable
enum class DtcSystem(val prefix: Char, val label: String) {
    POWERTRAIN('P', "Powertrain"),
    CHASSIS('C', "Chassis & ABS"),
    BODY('B', "Body & Comfort"),
    NETWORK('U', "Network & CAN"),
}

/**
 * Triage severity level guiding drivable safety.
 */
@Serializable
enum class SeverityLevel(val label: String) {
    ADVISORY("Advisory"),
    CAUTION("Caution"),
    CRITICAL("Critical"),
}

/**
 * Ranked root-cause hypothesis with inspection cue.
 */
@Serializable
data class LikelyCause(
    val component: String,
    val probabilityPercent: Int,
    val inspectionHint: String,
)

/**
 * Complete offline SAE J2012 fault-code definition.
 */
@Serializable
data class DtcDefinition(
    val code: String,
    val system: DtcSystem,
    val subsystem: String,
    val title: String,
    val summary: String,
    val severity: SeverityLevel,
    val drivableGuidance: String,
    val likelyCauses: List<LikelyCause>,
    val verificationSteps: List<String>,
    val freezeFrameFocus: String,
    val isGenericIso: Boolean = true,
)

/**
 * Result of decoding user input into either an exact match, structural SAE decode, or validation error.
 */
sealed interface DtcDecodeResult {
    data class Decoded(
        val definition: DtcDefinition,
        val isExactCatalogMatch: Boolean,
    ) : DtcDecodeResult

    data class Invalid(val reason: String) : DtcDecodeResult
}
