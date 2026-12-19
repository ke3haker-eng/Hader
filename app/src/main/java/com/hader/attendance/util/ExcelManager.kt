package com.hader.attendance.util

import android.content.Context
import android.net.Uri
import android.util.Xml
import com.hader.attendance.data.local.entity.AttendanceEntity
import com.hader.attendance.data.local.entity.CampaignEntity
import com.hader.attendance.data.local.entity.PersonEntity
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class ImportedExcelData(
    val people: List<PersonEntity>,
    val attendance: List<AttendanceEntity>
)

/**
 * محرك Excel (.xlsx) خفيف مدمج بلغة Kotlin نقية بدون أي مكتبات خارجية ضخمة.
 * ينتج ملفات OOXML أصلية متوافقة مع Microsoft Excel وGoogle Sheets باللغة العربية (RTL).
 */
object ExcelManager {

    private fun exportDir(context: Context): File {
        return File(context.cacheDir, "exports").apply { mkdirs() }
    }

    private fun xmlEscape(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    private fun colLetter(indexZeroBased: Int): String {
        var n = indexZeroBased + 1
        val sb = StringBuilder()
        while (n > 0) {
            val rem = (n - 1) % 26
            sb.insert(0, ('A' + rem))
            n = (n - 1) / 26
        }
        return sb.toString()
    }

    private fun buildSheetXml(rows: List<List<String>>, colWidths: List<Double>, rightToLeft: Boolean = true): String {
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
        sb.append("<sheetViews><sheetView workbookViewId=\"0\" rightToLeft=\"${if (rightToLeft) "1" else "0"}\">")
        sb.append("<pane ySplit=\"1\" topLeftCell=\"A2\" activePane=\"bottomLeft\" state=\"frozen\"/>")
        sb.append("</sheetView></sheetViews>")
        sb.append("<cols>")
        colWidths.forEachIndexed { idx, w ->
            val col = idx + 1
            sb.append("<col min=\"$col\" max=\"$col\" width=\"$w\" customWidth=\"1\"/>")
        }
        sb.append("</cols>")
        sb.append("<sheetData>")
        rows.forEachIndexed { rIdx, row ->
            val rowNum = rIdx + 1
            val styleIdx = if (rIdx == 0) 1 else if (rIdx % 2 == 0) 2 else 0
            sb.append("<row r=\"$rowNum\" ht=\"${if (rIdx == 0) 24 else 20}\" customHeight=\"1\">")
            row.forEachIndexed { cIdx, rawValue ->
                val ref = "${colLetter(cIdx)}$rowNum"
                val num = if (rIdx > 0 && rawValue.matches(Regex("^-?\\d+$"))) rawValue else null
                if (num != null && rawValue.length <= 9) {
                    sb.append("<c r=\"$ref\" s=\"$styleIdx\"><v>$num</v></c>")
                } else {
                    sb.append("<c r=\"$ref\" t=\"inlineStr\" s=\"$styleIdx\"><is><t xml:space=\"preserve\">${xmlEscape(rawValue)}</t></is></c>")
                }
            }
            sb.append("</row>")
        }
        sb.append("</sheetData>")
        sb.append("</worksheet>")
        return sb.toString()
    }

    private fun writeWorkbook(file: File, sheets: List<Triple<String, List<List<String>>, List<Double>>>): File {
        ZipOutputStream(FileOutputStream(file)).use { zos ->
            fun addEntry(name: String, xml: String) {
                zos.putNextEntry(ZipEntry(name))
                zos.write(xml.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }

            val contentTypes = buildString {
                append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
                append("<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">")
                append("<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>")
                append("<Default Extension=\"xml\" ContentType=\"application/xml\"/>")
                append("<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>")
                append("<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>")
                sheets.indices.forEach { i ->
                    append("<Override PartName=\"/xl/worksheets/sheet${i + 1}.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>")
                }
                append("</Types>")
            }
            addEntry("[Content_Types].xml", contentTypes)

            val rootRels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
            addEntry("_rels/.rels", rootRels)

            val workbookXml = buildString {
                append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
                append("<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">")
                append("<sheets>")
                sheets.forEachIndexed { i, (title, _, _) ->
                    val safeTitle = xmlEscape(title.take(31).replace(Regex("[\\\\/?*\\[\\]:]"), " "))
                    append("<sheet name=\"$safeTitle\" sheetId=\"${i + 1}\" r:id=\"rId${i + 1}\"/>")
                }
                append("</sheets></workbook>")
            }
            addEntry("xl/workbook.xml", workbookXml)

            val wbRels = buildString {
                append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
                append("<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">")
                sheets.indices.forEach { i ->
                    append("<Relationship Id=\"rId${i + 1}\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet${i + 1}.xml\"/>")
                }
                append("<Relationship Id=\"rId${sheets.size + 1}\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>")
                append("</Relationships>")
            }
            addEntry("xl/_rels/workbook.xml.rels", wbRels)

            // Style 0: normal, Style 1: bold dark-emerald header, Style 2: soft zebra row
            val stylesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font><sz val="11"/><color rgb="FF0F172A"/><name val="Arial"/></font>
    <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Arial"/></font>
  </fonts>
  <fills count="4">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF064E3B"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFF0FDFA"/></patternFill></fill>
  </fills>
  <borders count="2">
    <border><left/><right/><top/><bottom/><diagonal/></border>
    <border>
      <left style="thin"><color rgb="FFCBD5E1"/></left>
      <right style="thin"><color rgb="FFCBD5E1"/></right>
      <top style="thin"><color rgb="FFCBD5E1"/></top>
      <bottom style="thin"><color rgb="FFCBD5E1"/></bottom>
      <diagonal/>
    </border>
  </borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="3">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyBorder="1" applyAlignment="1"><alignment horizontal="right" vertical="center" readingOrder="2"/></xf>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center" readingOrder="2"/></xf>
    <xf numFmtId="0" fontId="0" fillId="3" borderId="1" xfId="0" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="right" vertical="center" readingOrder="2"/></xf>
  </cellXfs>
</styleSheet>"""
            addEntry("xl/styles.xml", stylesXml)

            sheets.forEachIndexed { i, (_, rows, widths) ->
                addEntry("xl/worksheets/sheet${i + 1}.xml", buildSheetXml(rows, widths, rightToLeft = true))
            }
        }
        return file
    }

    /**
     * ملف Excel كامل ومنظم (3 أوراق عمل): بيانات الطلاب + سجل الحضور + الترتيب من الأكثر حضوراً إلى الأقل.
     */
    fun exportFullWorkbookXlsx(
        context: Context,
        campaign: CampaignEntity,
        people: List<PersonEntity>,
        records: List<AttendanceEntity>
    ): File {
        val byPerson = records.groupBy { it.personId }
        val totalDaysInCampaign = records.map { it.attendanceDate }.distinct().size.coerceAtLeast(1)

        val peopleRows = mutableListOf<List<String>>()
        peopleRows.add(
            listOf(
                "رمز QR", "الاسم الكامل", "الاسم الأول", "اسم الأب", "اسم العائلة",
                "رقم الهوية", "رقم الجوال", "Gmail", "بصمة الوجه", "نقاط XP",
                "أيام الحضور", "في الموعد", "متأخر", "بطاقة فارغة"
            )
        )
        people.sortedWith(compareBy({ it.isPlaceholder }, { it.firstName })).forEach { p ->
            val pRecs = byPerson[p.id].orEmpty()
            val onTime = pRecs.count { it.status == "ON_TIME" }
            val late = pRecs.count { it.status == "LATE" }
            peopleRows.add(
                listOf(
                    p.qrCode,
                    if (p.isPlaceholder) "" else p.fullName,
                    p.firstName,
                    p.fatherName,
                    p.familyName,
                    p.nationalId ?: "",
                    p.phone ?: "",
                    p.email ?: "",
                    if (p.faceSignature.isNullOrBlank()) "لا" else "نعم",
                    p.xpPoints.toString(),
                    pRecs.size.toString(),
                    onTime.toString(),
                    late.toString(),
                    if (p.isPlaceholder) "نعم" else "لا"
                )
            )
        }

        val attRows = mutableListOf<List<String>>()
        attRows.add(
            listOf(
                "التاريخ", "اليوم", "الاسم", "رمز QR", "وقت الدخول",
                "الحالة", "دقائق التأخير", "XP", "الطريقة", "المسجل بواسطة"
            )
        )
        val qrById = people.associateBy { it.id }
        records.sortedByDescending { it.checkInTimeMillis }.forEach { r ->
            val statusAr = if (r.status == "ON_TIME") "في الموعد" else "متأخر"
            val xp = if (r.status == "ON_TIME") 15 else 8
            attRows.add(
                listOf(
                    r.attendanceDate,
                    TimeAndGamification.arabicDayName(r.attendanceDate),
                    r.personNameSnapshot,
                    qrById[r.personId]?.qrCode ?: "",
                    TimeAndGamification.formatTime(r.checkInTimeMillis),
                    statusAr,
                    r.lateMinutes.toString(),
                    xp.toString(),
                    r.method,
                    r.recordedByName
                )
            )
        }

        val rankRows = buildRankingRows(people, records, totalDaysInCampaign)

        val safeName = campaign.name.replace(Regex("[^\\p{L}\\p{N}_-]+"), "_").take(24).ifBlank { "hader" }
        val file = File(exportDir(context), "${safeName}_full_${TimeAndGamification.todayDateString()}.xlsx")
        return writeWorkbook(
            file,
            listOf(
                Triple(campaign.memberLabel, peopleRows, listOf(16.0, 24.0, 14.0, 14.0, 14.0, 16.0, 16.0, 24.0, 12.0, 10.0, 12.0, 10.0, 10.0, 12.0)),
                Triple("سجل الحضور", attRows, listOf(14.0, 12.0, 24.0, 16.0, 12.0, 12.0, 12.0, 8.0, 10.0, 18.0)),
                Triple("الأكثر حضوراً", rankRows, listOf(10.0, 26.0, 16.0, 16.0, 14.0, 12.0, 12.0, 10.0, 14.0))
            )
        )
    }

    /**
     * ملف Excel مستقل مرتب من الأكثر حضوراً إلى الأقل حضوراً.
     */
    fun exportRankingXlsx(
        context: Context,
        campaign: CampaignEntity,
        people: List<PersonEntity>,
        records: List<AttendanceEntity>
    ): File {
        val totalDaysInCampaign = records.map { it.attendanceDate }.distinct().size.coerceAtLeast(1)
        val rankRows = buildRankingRows(people, records, totalDaysInCampaign)
        val safeName = campaign.name.replace(Regex("[^\\p{L}\\p{N}_-]+"), "_").take(24).ifBlank { "hader" }
        val file = File(exportDir(context), "${safeName}_ranking_${TimeAndGamification.todayDateString()}.xlsx")
        return writeWorkbook(
            file,
            listOf(
                Triple("الترتيب حسب الحضور", rankRows, listOf(10.0, 26.0, 16.0, 16.0, 14.0, 12.0, 12.0, 10.0, 14.0))
            )
        )
    }

    private fun buildRankingRows(
        people: List<PersonEntity>,
        records: List<AttendanceEntity>,
        totalDaysInCampaign: Int
    ): List<List<String>> {
        val byPerson = records.groupBy { it.personId }
        val rows = mutableListOf<List<String>>()
        rows.add(listOf("الترتيب", "الاسم", "رمز QR", "رقم الجوال", "إجمالي أيام الحضور", "في الموعد", "متأخر", "نقاط XP", "نسبة الالتزام %"))
        val ranked = people
            .filter { !it.isPlaceholder }
            .sortedWith(
                compareByDescending<PersonEntity> { byPerson[it.id]?.size ?: 0 }
                    .thenByDescending { byPerson[it.id]?.count { r -> r.status == "ON_TIME" } ?: 0 }
                    .thenByDescending { it.xpPoints }
                    .thenBy { it.fullName }
            )
        ranked.forEachIndexed { idx, p ->
            val pRecs = byPerson[p.id].orEmpty()
            val total = pRecs.size
            val onTime = pRecs.count { it.status == "ON_TIME" }
            val late = pRecs.count { it.status == "LATE" }
            val pct = ((total * 100.0) / totalDaysInCampaign).toInt().coerceIn(0, 100)
            rows.add(
                listOf(
                    (idx + 1).toString(),
                    p.fullName,
                    p.qrCode,
                    p.phone ?: "",
                    total.toString(),
                    onTime.toString(),
                    late.toString(),
                    p.xpPoints.toString(),
                    "$pct%"
                )
            )
        }
        return rows
    }

    /**
     * قراءة واستيراد ملف Excel (.xlsx) — يدعم استيراد قائمة الطلاب (الورقة الأولى) وسجل الحضور (الورقة الثانية إن وجدت).
     */
    fun importFromXlsx(context: Context, uri: Uri, campaignId: String = "default-campaign"): ImportedExcelData? {
        return try {
            var sharedStrings = emptyList<String>()
            val sheetXmlMap = mutableMapOf<String, ByteArray>()

            context.contentResolver.openInputStream(uri)?.use { stream ->
                ZipInputStream(stream).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        val bytes = zis.readBytes()
                        when {
                            entry.name == "xl/sharedStrings.xml" -> sharedStrings = parseSharedStrings(bytes)
                            entry.name == "xl/worksheets/sheet1.xml" -> sheetXmlMap["sheet1"] = bytes
                            entry.name == "xl/worksheets/sheet2.xml" -> sheetXmlMap["sheet2"] = bytes
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
            } ?: return null

            val s1Bytes = sheetXmlMap["sheet1"] ?: return null
            val peopleRows = parseSheetRows(s1Bytes, sharedStrings)
            val peopleList = mutableListOf<PersonEntity>()

            // نتجاهل صف العناوين (index 0)
            for (i in 1 until peopleRows.size) {
                val r = peopleRows[i]
                if (r.all { it.isBlank() }) continue
                val qr = r.getOrNull(0)?.trim().orEmpty().ifBlank { QrGenerator.generateUniqueCode() }
                val full = r.getOrNull(1)?.trim().orEmpty()
                var first = r.getOrNull(2)?.trim().orEmpty()
                var father = r.getOrNull(3)?.trim().orEmpty()
                var family = r.getOrNull(4)?.trim().orEmpty()
                if (first.isBlank() && full.isNotBlank()) {
                    val parts = full.split(Regex("\\s+")).filter { it.isNotBlank() }
                    first = parts.getOrNull(0) ?: ""
                    father = parts.getOrNull(1) ?: ""
                    family = if (parts.size > 2) parts.drop(2).joinToString(" ") else ""
                }
                val isPlaceholder = (r.getOrNull(13)?.trim() == "نعم") || (first.isBlank() && full.isBlank())
                val xp = r.getOrNull(9)?.trim()?.toIntOrNull() ?: 0
                peopleList.add(
                    PersonEntity(
                        id = qr,
                        campaignId = campaignId,
                        qrCode = qr,
                        firstName = first,
                        fatherName = father,
                        familyName = family,
                        nationalId = r.getOrNull(5)?.trim()?.ifBlank { null },
                        phone = r.getOrNull(6)?.trim()?.ifBlank { null },
                        email = r.getOrNull(7)?.trim()?.ifBlank { null },
                        isPlaceholder = isPlaceholder,
                        xpPoints = xp,
                        synced = false
                    )
                )
            }

            val idByQr = peopleList.associateBy({ it.qrCode }, { it.id })
            val idByName = peopleList.filter { !it.isPlaceholder }.associateBy({ it.fullName }, { it.id })
            val attList = mutableListOf<AttendanceEntity>()

            sheetXmlMap["sheet2"]?.let { s2Bytes ->
                val attRows = parseSheetRows(s2Bytes, sharedStrings)
                for (i in 1 until attRows.size) {
                    val r = attRows[i]
                    val date = r.getOrNull(0)?.trim().orEmpty()
                    val name = r.getOrNull(2)?.trim().orEmpty()
                    val qr = r.getOrNull(3)?.trim().orEmpty()
                    if (date.isBlank() || (qr.isBlank() && name.isBlank())) continue
                    val pId = idByQr[qr] ?: idByName[name] ?: continue
                    val statusRaw = r.getOrNull(5)?.trim().orEmpty()
                    val status = if (statusRaw.contains("متأخر") || statusRaw.equals("LATE", true)) "LATE" else "ON_TIME"
                    val lateMin = r.getOrNull(6)?.trim()?.toIntOrNull() ?: 0
                    val method = r.getOrNull(8)?.trim().orEmpty().ifBlank { "MANUAL" }
                    val recBy = r.getOrNull(9)?.trim().orEmpty().ifBlank { "مستورد Excel" }
                    attList.add(
                        AttendanceEntity(
                            id = UUID.nameUUIDFromBytes("excel_att:$pId:$date".toByteArray()).toString(),
                            campaignId = campaignId,
                            personId = pId,
                            personNameSnapshot = name.ifBlank { qr },
                            attendanceDate = date,
                            checkInTimeMillis = System.currentTimeMillis(),
                            status = status,
                            lateMinutes = lateMin,
                            method = method,
                            recordedByUserId = "imported-excel",
                            recordedByName = recBy,
                            synced = false
                        )
                    )
                }
            }

            ImportedExcelData(peopleList, attList)
        } catch (_: Exception) {
            null
        }
    }

    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val result = mutableListOf<String>()
        val parser = Xml.newPullParser()
        parser.setInput(bytes.inputStream(), "UTF-8")
        var inSi = false
        val current = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> if (parser.name == "si") { inSi = true; current.clear() }
                XmlPullParser.TEXT -> if (inSi) current.append(parser.text)
                XmlPullParser.END_TAG -> if (parser.name == "si") { result.add(current.toString()); inSi = false }
            }
            event = parser.next()
        }
        return result
    }

    private fun parseSheetRows(bytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val parser = Xml.newPullParser()
        parser.setInput(bytes.inputStream(), "UTF-8")
        var currentRow = mutableListOf<String>()
        var cellType = ""
        var cellColIdx = -1
        var inVal = false
        val textBuf = StringBuilder()

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "row" -> currentRow = mutableListOf()
                    "c" -> {
                        cellType = parser.getAttributeValue(null, "t") ?: ""
                        val ref = parser.getAttributeValue(null, "r") ?: ""
                        cellColIdx = colRefToIndex(ref)
                        textBuf.clear()
                    }
                    "v", "t" -> {
                        inVal = true
                        textBuf.clear()
                    }
                }
                XmlPullParser.TEXT -> if (inVal) textBuf.append(parser.text)
                XmlPullParser.END_TAG -> when (parser.name) {
                    "v", "t" -> inVal = false
                    "c" -> {
                        val raw = textBuf.toString()
                        val resolved = if (cellType == "s") {
                            raw.toIntOrNull()?.let { sharedStrings.getOrNull(it) } ?: ""
                        } else raw
                        val targetIdx = if (cellColIdx >= 0) cellColIdx else currentRow.size
                        while (currentRow.size <= targetIdx) currentRow.add("")
                        currentRow[targetIdx] = resolved
                    }
                    "row" -> rows.add(currentRow)
                }
            }
            event = parser.next()
        }
        return rows
    }

    private fun colRefToIndex(ref: String): Int {
        val letters = ref.takeWhile { it.isLetter() }.uppercase()
        if (letters.isEmpty()) return -1
        var col = 0
        for (ch in letters) {
            col = col * 26 + (ch - 'A' + 1)
        }
        return col - 1
    }
}
