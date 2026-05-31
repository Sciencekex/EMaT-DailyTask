package com.example.emat_dailytask.data.repository

import com.example.emat_dailytask.data.dao.TaskRecordDao
import com.example.emat_dailytask.data.model.TaskRecord
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import java.util.TimeZone

class TaskRepository(private val dao: TaskRecordDao) {

    suspend fun insert(record: TaskRecord): Long {
        return dao.insert(record)
    }

    suspend fun delete(record: TaskRecord) {
        dao.delete(record)
    }

    suspend fun getTodayCount(): Int {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfToday = calendar.timeInMillis
        return dao.getRecordCountByDate(startOfToday)
    }

    fun getAllRecordsFlow(): Flow<List<TaskRecord>> {
        return dao.getAllRecords()
    }

    suspend fun getRecordsByYearCategory(year: Int, category: String): List<TaskRecord> {
        return dao.getRecordsByYearAndCategory(year, category)
    }

    suspend fun findOneByYearCategoryQuestion(year: Int, category: String, qNum: Int): TaskRecord? {
        return dao.findOneByYearCategoryQuestion(year, category, qNum)
    }
}
