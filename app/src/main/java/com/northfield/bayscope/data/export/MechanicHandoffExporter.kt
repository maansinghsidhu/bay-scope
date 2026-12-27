package com.northfield.bayscope.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.bayscope.domain.BackupInspectionRecord
import com.northfield.bayscope.domain.BackupSessionRecord
import com.northfield.bayscope.domain.ExportSanitizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream


/**
 * Generates shareable CSV, plain-text, JSON, and Pro Branded Mechanic Handoff PDF briefs.
 */
class MechanicHandoffExporter(private val context: Context) {

    private fun exportsDir(): File = File(context.cacheDir, "exports").apply { mkdirs() }

    suspend fun writeCsvFile(
        vehicleName: String,
        sessions: List<BackupSessionRecord>,
    ): Uri = withContext(Dispatchers.IO) {
        val csv = ExportSanitizer.buildCsvExport(vehicleName, sessions)
        val outFile = File(exportsDir(), "bayscope_diagnostic_log.csv")
        outFile.writeText(csv, Charsets.UTF_8)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }

    suspend fun writePdfHandoffBrief(
        vehicleName: String,
        sessions: List<BackupSessionRecord>,
        inspections: List<BackupInspectionRecord>,
    ): Uri = withContext(Dispatchers.IO) {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val headerPaint = Paint().apply {
            color = Color.rgb(16, 18, 20)
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, 595f, 92f, headerPaint)

        val titlePaint = Paint().apply {
            color = Color.rgb(224, 122, 22)
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("BAYSCOPE MECHANIC HANDOFF BRIEF", 32f, 44f, titlePaint)

        val subPaint = Paint().apply {
            color = Color.WHITE
            textSize = 12f
            isAntiAlias = true
        }
        canvas.drawText("Vehicle: $vehicleName", 32f, 70f, subPaint)

        val bodyPaint = Paint().apply {
            color = Color.rgb(24, 28, 32)
            textSize = 11f
            isAntiAlias = true
        }
        val boldBodyPaint = Paint().apply {
            color = Color.rgb(17, 20, 24)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        var y = 128f
        canvas.drawText("OBD-II DIAGNOSTIC SESSIONS", 32f, y, boldBodyPaint)
        y += 20f
        if (sessions.isEmpty()) {
            canvas.drawText("No diagnostic sessions recorded for this vehicle yet.", 32f, y, bodyPaint)
            y += 22f
        } else {
            sessions.take(12).forEach { s ->
                if (y > 760f) return@forEach
                canvas.drawText("[${s.dtcCode}] ${s.dtcTitle.take(54)} (${s.severity})", 32f, y, boldBodyPaint)
                y += 16f
                canvas.drawText(
                    "STFT: ${s.stftB1Pct}% | LTFT: ${s.ltftB1Pct}% | ECT: ${s.coolantWarmC} C | " +
                        "Alt: ${s.chargingV} V | Score: ${s.healthScore}/100",
                    40f,
                    y,
                    bodyPaint,
                )
                y += 16f
                if (s.notes.isNotBlank()) {
                    canvas.drawText("Note: ${s.notes.take(72)}", 40f, y, bodyPaint)
                    y += 16f
                }
                y += 6f
            }
        }

        if (inspections.isNotEmpty() && y < 740f) {
            y += 8f
            canvas.drawText("ENGINE-BAY VISUAL CHECKS", 32f, y, boldBodyPaint)
            y += 18f
            inspections.take(8).forEach { ins ->
                if (y > 790f) return@forEach
                canvas.drawText("- ${ins.mode}: ${ins.findingName} (${ins.severity})", 32f, y, bodyPaint)
                y += 16f
            }
        }

        pdf.finishPage(page)
        val outFile = File(exportsDir(), "bayscope_mechanic_handoff.pdf")
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()

        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }

    fun launchShareText(text: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun launchShareUri(uri: Uri, mimeType: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
