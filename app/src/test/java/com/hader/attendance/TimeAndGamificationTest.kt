package com.hader.attendance

import com.hader.attendance.util.TimeAndGamification
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class TimeAndGamificationTest {

    @Test
    fun evaluateStatus_onTimeWithinGrace() {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 5)
            set(Calendar.SECOND, 0)
        }
        val (status, lateMin) = TimeAndGamification.evaluateStatus(cal.timeInMillis, "08:00", 10)
        assertEquals("ON_TIME", status)
        assertEquals(0, lateMin)
    }

    @Test
    fun evaluateStatus_lateAfterGrace() {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 25)
            set(Calendar.SECOND, 0)
        }
        val (status, lateMin) = TimeAndGamification.evaluateStatus(cal.timeInMillis, "08:00", 10)
        assertEquals("LATE", status)
        assertEquals(15, lateMin)
    }
}
