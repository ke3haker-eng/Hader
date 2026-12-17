package com.hader.attendance.util

import com.hader.attendance.data.local.entity.AttendanceEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TimeAndGamification {
    fun todayDateString(nowMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(nowMillis))
    }

    fun formatTime(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.US)
        return sdf.format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        return sdf.format(Date(millis))
    }

    /**
     * يحسب حالة الحضور (في الموعد / متأخر) وعدد دقائق التأخير
     */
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

    /**
     * يحسب سلسلة الأيام المتتالية (Streak) من سجل الحضور الفعلي
     */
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
        xp >= 500 -> "شارة التميز الذهبية"
        xp >= 250 -> "شارة الالتزام الفضية"
        xp >= 100 -> "شارة المواظبة البرونزية"
        xp >= 10 -> "عضو نشط"
        else -> "بداية الطريق"
    }
}
