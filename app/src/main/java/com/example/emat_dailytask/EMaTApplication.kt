package com.example.emat_dailytask

import android.app.Application
import com.example.emat_dailytask.data.QuestionDataProvider
import com.example.emat_dailytask.notification.NotificationHelper

class EMaTApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        QuestionDataProvider.init(this)
        NotificationHelper.createNotificationChannel(this)
    }
}
