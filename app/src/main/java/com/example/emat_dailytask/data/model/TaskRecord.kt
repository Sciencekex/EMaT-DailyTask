package com.example.emat_dailytask.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_records")
data class TaskRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Long,
    val year: Int,
    val category: String,
    val questionNumber: Int
)
