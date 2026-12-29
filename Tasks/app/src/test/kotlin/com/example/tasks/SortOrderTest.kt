package com.example.tasks

import com.example.tasks.data.SortOrder
import com.example.tasks.data.Task
import com.example.tasks.data.sortedWithOrder
import org.junit.Assert.assertEquals
import org.junit.Test

class SortOrderTest {

    private val tasks = listOf(
        Task(1, "Банан", "", 0L, 12 * 60),
        Task(2, "Абрикос", "", 0L, 9 * 60),
        Task(3, "Яблоко", "", 0L, 14 * 60)
    )

    @Test
    fun sortedByDateAsc_earlierTimeFirst() {
        assertEquals(listOf(9 * 60, 12 * 60, 14 * 60),
            tasks.sortedWithOrder(SortOrder.DATE_ASC).map { it.timeMinutes })
    }

    @Test
    fun sortedByDateDesc_laterTimeFirst() {
        assertEquals(listOf(14 * 60, 12 * 60, 9 * 60),
            tasks.sortedWithOrder(SortOrder.DATE_DESC).map { it.timeMinutes })
    }

    @Test
    fun sortedByTitleAsc_caseInsensitive() {
        assertEquals(listOf("Абрикос", "Банан", "Яблоко"),
            tasks.sortedWithOrder(SortOrder.TITLE_ASC).map { it.title })
    }
}
