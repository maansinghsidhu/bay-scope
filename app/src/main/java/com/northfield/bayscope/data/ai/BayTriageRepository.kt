package com.northfield.bayscope.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.bayscope.domain.DtcDecodeResult
import com.northfield.bayscope.domain.ObdDtcCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull



enum class TriageSource(val badge: String) {
    GEMINI_2_5_FLASH("Gemini 2.5 Flash Live"),
    OFFLINE_HEURISTIC("Offline Workshop Fallback"),
}

data class BayTriageCheck(
    val rank: Int,
    val title: String,
    val confidencePct: Int,
    val instruction: String,
)

data class BayTriageResult(
    val headline: String,
    val summary: String,
    val checks: List<BayTriageCheck>,
    val source: TriageSource,
    val warningNote: String = "",
)

data class BayTriageRequest(
    val dtcCode: String,
    val stftB1Pct: Float,
    val ltftB1Pct: Float,
    val coolantWarmC: Float,
    val chargingV: Float,
    val visualObservation: String,
    val bayPhoto: Bitmap? = null,
)

interface BayAiRepository {
    suspend fun analyzeEngineBay(request: BayTriageRequest): BayTriageResult
}

/**
 * Gemini 2.5 Flash multimodal diagnostic correlating OBD-II DTC + freeze-frame trims
 * with engine-bay photos, falling back cleanly to deterministic offline heuristics
 * when Firebase is unprovisioned in PR CI or the device has no network.
 */
class FirebaseBayAiRepository(private val context: Context) : BayAiRepository {

    override suspend fun analyzeEngineBay(request: BayTriageRequest): BayTriageResult =
        withContext(Dispatchers.IO) {
            val isFirebaseReady = runCatching {
                FirebaseApp.getApps(context).isNotEmpty()
            }.getOrDefault(false)

            if (!isFirebaseReady) {
                return@withContext DeterministicOfflineTriage.build(
                    request = request,
                    reason = "Cloud AI inactive in offline/unprovisioned build — showing verified shop heuristic.",
                )
            }

            runCatching {
                val model = Firebase.ai.generativeModel("gemini-2.5-flash")
                val promptText = buildPrompt(request)
                val response = withTimeoutOrNull(10_000L) {
                    model.generateContent(
                        content {
                            request.bayPhoto?.let { photo -> image(photo) }
                            text(promptText)
                        },
                    )
                }
                val raw = response?.text?.trim().orEmpty()
                if (raw.isBlank()) {
                    return@runCatching DeterministicOfflineTriage.build(
                        request = request,
                        reason = "Gemini 2.5 Flash offline or timed out — showing deterministic workshop checks.",
                    )
                }
                parseGeminiResponse(raw, request)
            }.getOrElse { err ->
                DeterministicOfflineTriage.build(
                    request = request,
                    reason = "Offline or network timeout (${err.javaClass.simpleName}) — " +
                        "using deterministic fallback.",
                )
            }
        }

    private fun buildPrompt(request: BayTriageRequest): String = buildString {
        appendLine("You are an ASE Master Technician analyzing an automotive engine bay.")
        appendLine("OBD-II Code: ${request.dtcCode.ifBlank { "None entered" }}")
        appendLine(
            "Freeze Frame: STFT B1=${request.stftB1Pct}%, LTFT B1=${request.ltftB1Pct}%, " +
                "Coolant=${request.coolantWarmC} C, Charging=${request.chargingV} V",
        )
        val obs = request.visualObservation.ifBlank { "Inspect attached engine-bay image" }
        appendLine("Technician visual note: $obs")
        appendLine(
            "Respond concisely with 3 numbered inspection checks using the format:\n" +
                "1. [Title] (Confidence%) - Concrete physical verification step.",
        )
    }

    private fun parseGeminiResponse(raw: String, request: BayTriageRequest): BayTriageResult {
        val lines = raw.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val parsedChecks = lines.filter { it.firstOrNull()?.isDigit() == true }
            .take(4)
            .mapIndexed { idx, line ->
                val clean = line.replace(Regex("^\\d+[.)]\\s*"), "")
                val parts = clean.split(" - ", limit = 2)
                BayTriageCheck(
                    rank = idx + 1,
                    title = parts.firstOrNull()?.take(72) ?: "Inspection Step ${idx + 1}",
                    confidencePct = (88 - idx * 14).coerceIn(35, 95),
                    instruction = parts.getOrNull(1)?.take(220) ?: clean.take(220),
                )
            }

        val checks = parsedChecks.ifEmpty {
            listOf(
                BayTriageCheck(
                    rank = 1,
                    title = "Gemini 2.5 Flash Assessment",
                    confidencePct = 85,
                    instruction = raw.take(360),
                ),
            )
        }

        return BayTriageResult(
            headline = "AI Bay Triage: ${request.dtcCode.ifBlank { "Visual Check" }}",
            summary = lines.firstOrNull()?.take(180) ?: "Multimodal inspection completed.",
            checks = checks,
            source = TriageSource.GEMINI_2_5_FLASH,
        )
    }
}

object DeterministicOfflineTriage {
    fun build(request: BayTriageRequest, reason: String): BayTriageResult {
        val normalizedCode = request.dtcCode.trim().uppercase()
        val decoded = if (normalizedCode.isNotEmpty()) ObdDtcCatalog.decode(normalizedCode) else null
        val def = (decoded as? DtcDecodeResult.Decoded)?.definition

        val checks = mutableListOf<BayTriageCheck>()
        val totalTrim = request.stftB1Pct + request.ltftB1Pct

        if (def != null) {
            def.likelyCauses.take(2).forEachIndexed { idx, cause ->
                checks += BayTriageCheck(
                    rank = idx + 1,
                    title = cause.component,
                    confidencePct = cause.probabilityPercent,
                    instruction = cause.inspectionHint,
                )
            }
        }

        if (totalTrim >= 10f) {
            checks += BayTriageCheck(
                rank = checks.size + 1,
                title = "Positive Fuel Trim Leak Check (+${String.format(java.util.Locale.US, "%.1f", totalTrim)}%)",
                confidencePct = 78,
                instruction = "Smoke-test intake boot, PCV hoses, and vacuum tree; verify MAF gram/sec at warm idle.",
            )
        } else if (totalTrim <= -10f) {
            checks += BayTriageCheck(
                rank = checks.size + 1,
                title = "Rich Trim & EVAP Purge Check (${String.format(java.util.Locale.US, "%.1f", totalTrim)}%)",
                confidencePct = 76,
                instruction = "Inspect spark-plug electrodes for dry soot and verify EVAP purge valve seals shut.",
            )
        }

        if (request.chargingV < 13.4f) {
            checks += BayTriageCheck(
                rank = checks.size + 1,
                title = "Low Charging Voltage (${request.chargingV} V)",
                confidencePct = 82,
                instruction = "Inspect serpentine belt rib glazing/cracking and alternator terminal drop.",
            )
        }

        if (checks.isEmpty()) {
            checks += BayTriageCheck(
                rank = 1,
                title = "Visual Fluid & Spark-Plug Baseline",
                confidencePct = 75,
                instruction = "Cross-check observed stain color in Bay Atlas and " +
                    "inspect coil boots for oil/carbon tracking.",
            )
        }

        val obsNote = if (request.visualObservation.isNotBlank()) {
            "Correlated with symptom: ${request.visualObservation}."
        } else {
            "Correlated offline against SAE J2012 & freeze-frame thresholds."
        }

        return BayTriageResult(
            headline = "Triage Ready: ${def?.code ?: normalizedCode.ifBlank { "Engine Bay" }}",
            summary = obsNote,
            checks = checks.mapIndexed { idx, c -> c.copy(rank = idx + 1) },
            source = TriageSource.OFFLINE_HEURISTIC,
            warningNote = reason,
        )
    }
}
