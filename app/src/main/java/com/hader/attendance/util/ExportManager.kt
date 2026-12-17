package com.hader.attendance.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.hader.attendance.data.local.entity.AttendanceEntity
import com.hader.attendance.data.local.entity.CampaignEntity
import com.hader.attendance.data.local.entity.PersonEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

object ExportManager {

    private fun exportDir(context: Context): File {
        return File(context.cacheDir, "exports").apply { mkdirs() }
    }

    fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    private fun csvEscape(value: String): String {
        return "\"" + value.replace("\"", "\"\"") + "\""
    }

    fun exportAttendanceCsv(
        context: Context,
        campaign: CampaignEntity,
        records: List<AttendanceEntity>
    ): File {
        val file = File(exportDir(context), "hader_attendance_${TimeAndGamification.todayDateString()}.csv")
        val sb = StringBuilder()
        sb.append('\uFEFF') // BOM لدعم العربية داخل Excel
        sb.appendLine("الحملة,الاسم,التاريخ,وقت الدخول,الحالة,دقائق التأخير,الطريقة,المسجل بواسطة")
        records.forEach { r ->
            val statusAr = if (r.status == "ON_TIME") "في الموعد" else "متأخر"
            val row = listOf(
                csvEscape(campaign.name),
                csvEscape(r.personNameSnapshot),
                r.attendanceDate,
                TimeAndGamification.formatTime(r.checkInTimeMillis),
                statusAr,
                r.lateMinutes.toString(),
                r.method,
                csvEscape(r.recordedByName)
            ).joinToString(",")
            sb.appendLine(row)
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    fun exportMemberCardPdf(
        context: Context,
        campaign: CampaignEntity,
        person: PersonEntity
    ): File {
        val file = File(exportDir(context), "card_${person.qrCode}.pdf")
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(400, 600, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val bgPaint = Paint().apply { color = Color.parseColor("#F0FDFA") }
        canvas.drawRect(0f, 0f, 400f, 600f, bgPaint)

        val headerPaint = Paint().apply { color = Color.parseColor("#064E3B") }
        canvas.drawRect(0f, 0f, 400f, 110f, headerPaint)

        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 24f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
            isAntiAlias = true
        }
        canvas.drawText("حاضر — ${campaign.name}", 200f, 55f, titlePaint)

        val subPaint = Paint().apply {
            color = Color.parseColor("#A7F3D0")
            textSize = 15f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("بطاقة ${campaign.memberLabel}", 200f, 88f, subPaint)

        val qrBmp = QrGenerator.createQrBitmap(person.qrCode, 260)
        canvas.drawBitmap(qrBmp, 70f, 150f, null)

        val namePaint = Paint().apply {
            color = Color.parseColor("#064E3B")
            textSize = 22f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
            isAntiAlias = true
        }
        canvas.drawText(person.fullName, 200f, 455f, namePaint)

        val codePaint = Paint().apply {
            color = Color.parseColor("#334155")
            textSize = 16f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("QR: ${person.qrCode}", 200f, 490f, codePaint)

        val footerPaint = Paint().apply {
            color = Color.parseColor("#64748B")
            textSize = 13f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("نقاط الالتزام (XP): ${person.xpPoints}", 200f, 535f, footerPaint)

        doc.finishPage(page)
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    fun exportJsonBackup(
        context: Context,
        campaign: CampaignEntity,
        people: List<PersonEntity>,
        records: List<AttendanceEntity>
    ): File {
        val root = JSONObject().apply {
            put("app", "حاضر (Hader)")
            put("exported_at", System.currentTimeMillis())
            put("campaign", JSONObject().apply {
                put("id", campaign.id)
                put("name", campaign.name)
                put("memberLabel", campaign.memberLabel)
                put("startTimeHhmm", campaign.startTimeHhmm)
                put("graceMinutes", campaign.graceMinutes)
            })
            put("people", JSONArray().apply {
                people.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("qrCode", p.qrCode)
                        put("firstName", p.firstName)
                        put("fatherName", p.fatherName)
                        put("familyName", p.familyName)
                        put("nationalId", p.nationalId)
                        put("phone", p.phone)
                        put("isPlaceholder", p.isPlaceholder)
                        put("xpPoints", p.xpPoints)
                    })
                }
            })
            put("attendance", JSONArray().apply {
                records.forEach { a ->
                    put(JSONObject().apply {
                        put("id", a.id)
                        put("personId", a.personId)
                        put("personNameSnapshot", a.personNameSnapshot)
                        put("attendanceDate", a.attendanceDate)
                        put("checkInTimeMillis", a.checkInTimeMillis)
                        put("status", a.status)
                        put("lateMinutes", a.lateMinutes)
                        put("method", a.method)
                        put("recordedByName", a.recordedByName)
                    })
                }
            })
        }
        val file = File(exportDir(context), "hader_backup_${TimeAndGamification.todayDateString()}.json")
        file.writeText(root.toString(2), Charsets.UTF_8)
        return file
    }
}
