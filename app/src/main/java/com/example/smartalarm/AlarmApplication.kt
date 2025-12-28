// AlarmApplication.kt
package com.example.smartalarm

import android.app.Application
import com.example.smartalarm.utils.NotificationHelper

class AlarmApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize notification channel
        NotificationHelper.createNotificationChannel(this)
    }
}