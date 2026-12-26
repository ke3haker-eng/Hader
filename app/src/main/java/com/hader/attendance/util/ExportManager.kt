package com.hader.attendance.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.hader.attendance.data.local.entity.AttendanceEntity
import com.hader.attendance.data.local.entity.CampaignEntity
import com.hader.attendance.data.local.entity.PersonEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class ImportedBackupData(
    val campaign: CampaignEntity?,
    val people: List<PersonEntity>,
    val attendance: List<AttendanceEntity>
)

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
        sb.append('﻿')
        sb.appendLine("الحملة,الاسم,التاريخ,اليوم,وقت الدخول,الحالة,دقائق التأخير,الطريقة,المسجل بواسطة")
        records.forEach { r ->
            val statusAr = if (r.status == "ON_TIME") "في الموعد" else "متأخر"
            val row = listOf(
                csvEscape(campaign.name),
                csvEscape(r.personNameSnapshot),
                r.attendanceDate,
                TimeAndGamification.arabicDayName(r.attendanceDate),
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
        canvas.drawText(campaign.name, 200f, 55f, titlePaint)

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
            put("version", "1.8.3")
            put("exported_at", System.currentTimeMillis())
            put("campaign", JSONObject().apply {
                put("id", campaign.id)
                put("name", campaign.name)
                put("memberLabel", campaign.memberLabel)
                put("ownerEmail", campaign.ownerEmail)
                put("startTimeHhmm", campaign.startTimeHhmm)
                put("graceMinutes", campaign.graceMinutes)
                put("faceRecognitionEnabled", campaign.faceRecognitionEnabled)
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
                        put("email", p.email)
                        put("faceSignature", p.faceSignature)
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

    fun parseJsonBackup(context: Context, uri: Uri): ImportedBackupData? {
        return try {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: return null
            val root = JSONObject(text)
            val campObj = root.optJSONObject("campaign")
            val campaign = campObj?.let {
                CampaignEntity(
                    id = it.optString("id", "default-campaign"),
                    name = it.optString("name", "حملة حاضر"),
                    memberLabel = it.optString("memberLabel", "مشاركون"),
                    ownerEmail = it.optString("ownerEmail").ifBlank { null },
                    startTimeHhmm = it.optString("startTimeHhmm", "08:00"),
                    graceMinutes = it.optInt("graceMinutes", 10),
                    faceRecognitionEnabled = it.optBoolean("faceRecognitionEnabled", true)
                )
            }
            val campId = campaign?.id ?: "default-campaign"
            val peopleList = mutableListOf<PersonEntity>()
            val pArr = root.optJSONArray("people") ?: JSONArray()
            for (i in 0 until pArr.length()) {
                val o = pArr.getJSONObject(i)
                peopleList.add(
                    PersonEntity(
                        id = o.optString("id"),
                        campaignId = campId,
                        qrCode = o.optString("qrCode"),
                        firstName = o.optString("firstName"),
                        fatherName = o.optString("fatherName"),
                        familyName = o.optString("familyName"),
                        nationalId = o.optString("nationalId").ifBlank { null },
                        phone = o.optString("phone").ifBlank { null },
                        email = o.optString("email").ifBlank { null },
                        faceSignature = o.optString("faceSignature").ifBlank { null },
                        isPlaceholder = o.optBoolean("isPlaceholder", false),
                        xpPoints = o.optInt("xpPoints", 0),
                        synced = false
                    )
                )
            }
            val attList = mutableListOf<AttendanceEntity>()
            val aArr = root.optJSONArray("attendance") ?: JSONArray()
            for (i in 0 until aArr.length()) {
                val o = aArr.getJSONObject(i)
                attList.add(
                    AttendanceEntity(
                        id = o.optString("id"),
                        campaignId = campId,
                        personId = o.optString("personId"),
                        personNameSnapshot = o.optString("personNameSnapshot"),
                        attendanceDate = o.optString("attendanceDate"),
                        checkInTimeMillis = o.optLong("checkInTimeMillis"),
                        status = o.optString("status", "ON_TIME"),
                        lateMinutes = o.optInt("lateMinutes", 0),
                        method = o.optString("method", "MANUAL"),
                        recordedByUserId = "imported",
                        recordedByName = o.optString("recordedByName", "مستورد"),
                        synced = false
                    )
                )
            }
            ImportedBackupData(campaign, peopleList, attList)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * يولّد ملف PDF بحجم A4 مرتّب للطباعة يضم جميع بطاقات QR (8 بطاقات في كل صفحة: 2×4).
     * للطلاب المسجلين: يعرض الاسم الكامل تحت الباركود.
     * للبطاقات الفارغة: يترك سطراً فارغاً مرتّباً لكتابة الاسم يدوياً عند التوزيع.
     */
    fun exportAllQrSheetPdf(
        context: Context,
        campaign: CampaignEntity,
        people: List<PersonEntity>
    ): File {
        val file = File(exportDir(context), "hader_all_qr_cards_${TimeAndGamification.todayDateString()}.pdf")
        val doc = PdfDocument()

        val pageWidth = 595 // A4 width in pt
        val pageHeight = 842 // A4 height in pt
        val marginX = 28f
        val marginTop = 58f
        val gapX = 16f
        val gapY = 14f
        val cols = 2
        val rows = 4
        val perPage = cols * rows

        val cardW = (pageWidth - (marginX * 2) - gapX) / cols
        val cardH = (pageHeight - marginTop - 28f - (gapY * (rows - 1))) / rows

        val borderPaint = Paint().apply {
            color = Color.parseColor("#0F766E")
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
            isAntiAlias = true
        }
        val bgPaint = Paint().apply { color = Color.parseColor("#F4FBF9") }
        val headerBarPaint = Paint().apply { color = Color.parseColor("#064E3B") }
        val pageTitlePaint = Paint().apply {
            color = Color.parseColor("#064E3B")
            textSize = 15f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
            isAntiAlias = true
        }
        val cardHeaderPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
            textSize = 11f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
            isAntiAlias = true
        }
        val namePaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 12f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
            isAntiAlias = true
        }
        val codePaint = Paint().apply {
            color = Color.parseColor("#0F766E")
            textSize = 9.5f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#64748B")
            strokeWidth = 1f
            isAntiAlias = true
        }

        val sorted = people.sortedWith(compareBy({ it.isPlaceholder }, { it.firstName }))
        val totalPages = if (sorted.isEmpty()) 1 else ((sorted.size + perPage - 1) / perPage)

        for (pageIdx in 0 until totalPages) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIdx + 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            canvas.drawText(
                "${campaign.name} | بطاقات ${campaign.memberLabel} (صفحة ${pageIdx + 1} من $totalPages)",
                pageWidth / 2f,
                34f,
                pageTitlePaint
            )

            val slice = sorted.drop(pageIdx * perPage).take(perPage)
            slice.forEachIndexed { i, person ->
                val c = i % cols
                val r = i / cols
                val left = marginX + c * (cardW + gapX)
                val top = marginTop + r * (cardH + gapY)
                val right = left + cardW
                val bottom = top + cardH
                val cx = (left + right) / 2f

                canvas.drawRect(left, top, right, bottom, bgPaint)
                canvas.drawRect(left, top, right, top + 24f, headerBarPaint)
                canvas.drawRect(left, top, right, bottom, borderPaint)

                canvas.drawText(campaign.name, cx, top + 16f, cardHeaderPaint)

                val qrSize = 104
                val qrBmp = QrGenerator.createQrBitmap(person.qrCode, qrSize)
                canvas.drawBitmap(qrBmp, cx - qrSize / 2f, top + 30f, null)

                canvas.drawText(person.qrCode, cx, top + 146f, codePaint)

                if (person.isPlaceholder || person.firstName.isBlank()) {
                    // مساحة فارغة لكتابة الاسم يدوياً
                    canvas.drawText("الاسم:", right - 26f, top + 166f, codePaint)
                    canvas.drawLine(left + 16f, top + 170f, right - 44f, top + 170f, linePaint)
                } else {
                    canvas.drawText(person.fullName, cx, top + 166f, namePaint)
                }
            }
            doc.finishPage(page)
        }

        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }


    fun exportAttendanceReportPdf(
        context: Context,
        campaign: CampaignEntity,
        records: List<AttendanceEntity>
    ): File {
        val file = File(exportDir(context), "hader_report_${TimeAndGamification.todayDateString()}.pdf")
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val rowHeight = 26f
        val rowsPerPage = 24
        val pages = if (records.isEmpty()) 1 else ((records.size + rowsPerPage - 1) / rowsPerPage)

        val headerBg = Paint().apply { color = Color.parseColor("#064E3B") }
        val zebraBg = Paint().apply { color = Color.parseColor("#F0FDFA") }
        val titlePaint = Paint().apply {
            color = Color.WHITE; textSize = 16f; textAlign = Paint.Align.CENTER; isFakeBoldText = true; isAntiAlias = true
        }
        val summaryPaint = Paint().apply {
            color = Color.parseColor("#064E3B"); textSize = 11f; textAlign = Paint.Align.CENTER; isFakeBoldText = true; isAntiAlias = true
        }
        val cellPaint = Paint().apply {
            color = Color.parseColor("#0F172A"); textSize = 10f; textAlign = Paint.Align.RIGHT; isAntiAlias = true
        }

        val onTimeTotal = records.count { it.status == "ON_TIME" }
        val lateTotal = records.count { it.status == "LATE" }

        for (p in 0 until pages) {
            val info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, p + 1).create()
            val page = doc.startPage(info)
            val c = page.canvas

            c.drawRect(0f, 0f, pageWidth.toFloat(), 60f, headerBg)
            c.drawText("تقرير حضور ${campaign.name} (صفحة ${p + 1}/$pages)", pageWidth / 2f, 38f, titlePaint)
            c.drawText("الإجمالي: ${records.size}  |  في الموعد: $onTimeTotal  |  متأخر: $lateTotal", pageWidth / 2f, 84f, summaryPaint)

            var y = 112f
            val slice = records.drop(p * rowsPerPage).take(rowsPerPage)
            slice.forEachIndexed { idx, r ->
                if (idx % 2 == 0) c.drawRect(24f, y - 16f, pageWidth - 24f, y + 8f, zebraBg)
                val statusAr = if (r.status == "ON_TIME") "في الموعد" else "متأخر ${r.lateMinutes} د"
                val line = "${r.personNameSnapshot}  —  ${TimeAndGamification.dateWithArabicDay(r.attendanceDate)}  (${TimeAndGamification.formatTime(r.checkInTimeMillis)})  —  $statusAr"
                c.drawText(line, pageWidth - 34f, y, cellPaint)
                y += rowHeight
            }
            doc.finishPage(page)
        }
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }


    fun exportSupervisorCardsPdf(
        context: Context,
        campaign: CampaignEntity,
        supervisors: List<com.hader.attendance.data.local.entity.UserEntity>
    ): File {
        val asPeople = supervisors.map { u ->
            PersonEntity(
                id = u.accessCode.ifBlank { u.id },
                campaignId = campaign.id,
                qrCode = u.accessCode.ifBlank { u.id },
                firstName = u.fullName,
                fatherName = "مشرف",
                familyName = "",
                phone = u.phone,
                email = u.email,
                isPlaceholder = false
            )
        }
        return exportAllQrSheetPdf(context, campaign, asPeople).let { tmp ->
            val out = File(exportDir(context), "hader_supervisor_cards_${TimeAndGamification.todayDateString()}.pdf")
            tmp.copyTo(out, overwrite = true)
            out
        }
    }
}
