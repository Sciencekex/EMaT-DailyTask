package com.example.emat_dailytask.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.emat_dailytask.data.database.AppDatabase
import java.util.Calendar

class DailyCheckWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getInstance(applicationContext)
        val dao = database.taskRecordDao()

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val todayStart = calendar.timeInMillis

        val count = dao.getRecordCountByDate(todayStart)

        if (count < 3) {
            NotificationHelper.sendReminderNotification(applicationContext, count)
        }

        return Result.success()
    }
}
