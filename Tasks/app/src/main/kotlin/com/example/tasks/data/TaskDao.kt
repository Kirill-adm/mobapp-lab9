package com.example.tasks.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    /** onConflict=IGNORE: повторный ввод того же id не ломает базу — insert пропускается. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("SELECT * FROM tasks WHERE id = :id")
    fun getTask(id: Long): Flow<Task?>

    /** Задачи выбранного дня; время по возрастанию — базовый порядок в базе. */
    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY timeMinutes ASC")
    fun getTasksForDate(date: Long): Flow<List<Task>>
}
