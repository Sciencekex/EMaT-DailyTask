package com.example.emat_dailytask

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.emat_dailytask.data.database.AppDatabase
import com.example.emat_dailytask.data.repository.TaskRepository
import com.example.emat_dailytask.ui.navigation.AppNavigation
import com.example.emat_dailytask.ui.theme.EMaTDailyTaskTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val taskRepository = TaskRepository(database.taskRecordDao())

        setContent {
            EMaTDailyTaskTheme {
                AppNavigation(
                    taskRepository = taskRepository,
                    application = application
                )
            }
        }
    }
}
