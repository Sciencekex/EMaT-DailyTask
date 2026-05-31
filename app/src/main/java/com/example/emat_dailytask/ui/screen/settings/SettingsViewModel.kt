package com.example.emat_dailytask.ui.screen.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.emat_dailytask.notification.NotificationScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsViewModel(
    application: Application
) : AndroidViewModel(application) {

    companion object {
        const val PREFS_NAME = "emat_settings"
        const val KEY_NOTIFICATION_HOUR = "notification_hour"
        const val KEY_NOTIFICATION_MINUTE = "notification_minute"
        const val KEY_NOTIFICATION_ENABLED = "notification_enabled"
    }

    private val prefs = application.getSharedPreferences(PREFS_NAME, Application.MODE_PRIVATE)

    private val _notificationHour = MutableStateFlow(22)
    val notificationHour: StateFlow<Int> = _notificationHour.asStateFlow()

    private val _notificationMinute = MutableStateFlow(0)
    val notificationMinute: StateFlow<Int> = _notificationMinute.asStateFlow()

    private val _notificationEnabled = MutableStateFlow(true)
    val notificationEnabled: StateFlow<Boolean> = _notificationEnabled.asStateFlow()

    init {
        loadSettings()
    }

    fun setNotificationHour(hour: Int) {
        _notificationHour.value = hour
    }

    fun setNotificationMinute(minute: Int) {
        _notificationMinute.value = minute
    }

    fun setNotificationEnabled(enabled: Boolean) {
        _notificationEnabled.value = enabled
    }

    fun saveSettings() {
        prefs.edit().apply {
            putInt(KEY_NOTIFICATION_HOUR, _notificationHour.value)
            putInt(KEY_NOTIFICATION_MINUTE, _notificationMinute.value)
            putBoolean(KEY_NOTIFICATION_ENABLED, _notificationEnabled.value)
            apply()
        }

        if (_notificationEnabled.value) {
            NotificationScheduler.scheduleDailyCheck(
                getApplication(),
                _notificationHour.value,
                _notificationMinute.value
            )
        } else {
            NotificationScheduler.cancelDailyCheck(getApplication())
        }
    }

    private fun loadSettings() {
        _notificationHour.value = prefs.getInt(KEY_NOTIFICATION_HOUR, 22)
        _notificationMinute.value = prefs.getInt(KEY_NOTIFICATION_MINUTE, 0)
        _notificationEnabled.value = prefs.getBoolean(KEY_NOTIFICATION_ENABLED, true)
    }
}
