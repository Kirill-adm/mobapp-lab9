package com.example.tasks

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.tasks.data.Task
import com.example.tasks.data.TaskDatabase
import com.example.tasks.data.TaskDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDaoTest {

    private lateinit var taskDao: TaskDao
    private lateinit var database: TaskDatabase

    private val task1 = Task(1, "Купить хлеб", "", 0L, 9 * 60)
    private val task2 = Task(2, "Позвонить маме", "", 0L, 14 * 60)

    @Before
    fun createDb() {
        val context: Context = ApplicationProvider.getApplicationContext()
        // База в памяти: чистая схема на каждый тест, файл не нужен.
        database = Room.inMemoryDatabaseBuilder(context, TaskDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        taskDao = database.taskDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun daoInsert_insertsTaskIntoDB() = runBlocking {
        taskDao.insert(task1)
        assertEquals(listOf(task1), taskDao.getTasksForDate(0L).first())
    }

    @Test
    fun daoGetTasksForDate_returnsOnlyThatDay() = runBlocking {
        taskDao.insert(task1.copy(date = 100L))
        taskDao.insert(task2.copy(date = 200L))
        assertEquals(listOf(task1.copy(date = 100L)), taskDao.getTasksForDate(100L).first())
    }

    @Test
    fun daoDelete_deletesTaskFromDB() = runBlocking {
        taskDao.insert(task1)
        taskDao.delete(task1)
        assertEquals(emptyList<Task>(), taskDao.getTasksForDate(0L).first())
    }

    @Test
    fun daoUpdate_updatesTaskInDB() = runBlocking {
        taskDao.insert(task1)
        taskDao.update(task1.copy(title = "Купить молоко"))
        assertEquals("Купить молоко", taskDao.getTask(task1.id).first()!!.title)
    }
}
