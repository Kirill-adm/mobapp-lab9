package com.example.tasks

import com.example.tasks.data.addDays
import com.example.tasks.data.formatTime
import com.example.tasks.data.todayStartMillis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DateUtilsTest {

    private val today = todayStartMillis()

    @Test
    fun formatTime_24Hour() {
        assertEquals("09:05", formatTime(9 * 60 + 5))
        assertEquals("23:59", formatTime(23 * 60 + 59))
    }

    @Test
    fun addDays_shiftsMidnightByOneDay() {
        val tomorrow = addDays(today, 1)

        assertNotEquals(today, tomorrow)
        assertTrue(tomorrow > today)
    }
}
