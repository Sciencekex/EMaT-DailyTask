package com.example.emat_dailytask.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.emat_dailytask.data.dao.TaskRecordDao
import com.example.emat_dailytask.data.model.TaskRecord

@Database(entities = [TaskRecord::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskRecordDao(): TaskRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "emat_dailytask.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
