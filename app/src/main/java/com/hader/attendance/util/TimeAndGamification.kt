package com.hader.attendance.util

import com.hader.attendance.data.local.entity.AttendanceEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TimeAndGamification {
    fun todayDateString(nowMillis: Long = System.currentTimeMillis()): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))
    }

    fun formatTime(millis: Long): String {
        return SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(millis))
    }

    /**
     * يحوّل yyyy-MM-dd إلى اسم اليوم بالعربية (مثل: الخميس)
     */
    fun arabicDayName(dateStr: String): String {
        return try {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateStr) ?: return ""
            val cal = Calendar.getInstance().apply { time = date }
            when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SATURDAY -> "السبت"
                Calendar.SUNDAY -> "الأحد"
                Calendar.MONDAY -> "الاثنين"
                Calendar.TUESDAY -> "الثلاثاء"
                Calendar.WEDNESDAY -> "الأربعاء"
                Calendar.THURSDAY -> "الخميس"
                Calendar.FRIDAY -> "الجمعة"
                else -> ""
            }
        } catch (_: Exception) {
            ""
        }
    }

    fun dateWithArabicDay(dateStr: String): String {
        val day = arabicDayName(dateStr)
        return if (day.isNotBlank()) "$day، $dateStr" else dateStr
    }

    fun evaluateStatus(
        checkInMillis: Long,
        startTimeHhmm: String,
        graceMinutes: Int
    ): Pair<String, Int> {
        val parts = startTimeHhmm.split(":")
        val startHour = parts.getOrNull(0)?.toIntOrNull() ?: 8
        val startMin = parts.getOrNull(1)?.toIntOrNull() ?: 0

        val checkCal = Calendar.getInstance().apply { timeInMillis = checkInMillis }
        val startCal = Calendar.getInstance().apply {
            timeInMillis = checkInMillis
            set(Calendar.HOUR_OF_DAY, startHour)
            set(Calendar.MINUTE, startMin)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMinutes = ((checkCal.timeInMillis - startCal.timeInMillis) / 60_000L).toInt()
        return if (diffMinutes <= graceMinutes) {
            "ON_TIME" to 0
        } else {
            "LATE" to (diffMinutes - graceMinutes).coerceAtLeast(1)
        }
    }

    fun computeStreakDays(records: List<AttendanceEntity>): Int {
        if (records.isEmpty()) return 0
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dates = records.map { it.attendanceDate }.toSortedSet(compareByDescending { it })
        var streak = 0
        val cal = Calendar.getInstance()
        val today = sdf.format(cal.time)
        if (!dates.contains(today)) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        while (dates.contains(sdf.format(cal.time))) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun badgeForXp(xp: Int): String = when {
        xp >= 500 -> "شارة التميز الذهبية 🥇"
        xp >= 250 -> "شارة الالتزام الفضية 🥈"
        xp >= 100 -> "شارة المواظبة البرونزية 🥉"
        xp >= 10 -> "عضو نشط ⭐"
        else -> "بداية الطريق 🌱"
    }

    fun nextBadgeProgress(xp: Int): Pair<Float, String> = when {
        xp < 10 -> (xp / 10f) to "الهدف القادم: عضو نشط (10 XP)"
        xp < 100 -> ((xp - 10) / 90f) to "الهدف القادم: الشارة البرونزية (100 XP)"
        xp < 250 -> ((xp - 100) / 150f) to "الهدف القادم: الشارة الفضية (250 XP)"
        xp < 500 -> ((xp - 250) / 250f) to "الهدف القادم: الشارة الذهبية (500 XP)"
        else -> 1f to "أنت في القمة الذهبية! 🏆"
    }

    fun normalizeArabicSearch(input: String): String {
        var s = input.trim().lowercase()
        s = s.replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "") // إزالة التشكيل والتطويل
        s = s.replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ٱ', 'ا')
        s = s.replace('ة', 'ه').replace('ى', 'ي').replace('ؤ', 'و').replace('ئ', 'ي')
        s = s.replace(Regex("\\s+"), " ")
        s = s.replace(Regex("\\bعبد\\s+"), "عبد")
        s = s.replace(Regex("\\bابو\\s+"), "ابو")
        return s.trim()
    }
}
