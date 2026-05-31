package com.example.emat_dailytask.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.emat_dailytask.data.model.TaskRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskRecordDao {

    @Insert
    suspend fun insert(record: TaskRecord): Long

    @Delete
    suspend fun delete(record: TaskRecord)

    @Query("SELECT * FROM task_records WHERE date = :date")
    suspend fun getRecordsByDate(date: Long): List<TaskRecord>

    @Query("SELECT COUNT(*) FROM task_records WHERE date = :date")
    suspend fun getRecordCountByDate(date: Long): Int

    @Query("SELECT * FROM task_records ORDER BY date DESC")
    fun getAllRecords(): Flow<List<TaskRecord>>

    @Query("SELECT * FROM task_records ORDER BY date DESC")
    fun getRecordsGroupedByDate(): Flow<List<TaskRecord>>

    @Query("SELECT * FROM task_records WHERE year = :year AND category = :category")
    suspend fun getRecordsByYearAndCategory(year: Int, category: String): List<TaskRecord>

    @Query("SELECT * FROM task_records WHERE year = :year AND category = :category AND questionNumber = :qNum ORDER BY date DESC LIMIT 1")
    suspend fun findOneByYearCategoryQuestion(year: Int, category: String, qNum: Int): TaskRecord?
}
