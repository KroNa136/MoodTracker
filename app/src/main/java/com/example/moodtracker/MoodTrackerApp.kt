package com.example.moodtracker

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import java.util.concurrent.TimeUnit
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.edit
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.moodtracker.activities.MainActivity.Companion.NOTIFICATION_CHANNEL_ID
import com.example.moodtracker.workers.DailyCheckWorker
import java.util.Calendar

class MoodTrackerApp : Application() {
    private val hasBeenLaunchedPrefsKey = "has_been_launched_before"

    override fun onCreate() {
        super.onCreate()

        if (isFirstLaunch()) {
            onFirstLaunch()
        }
    }

    private fun isFirstLaunch(): Boolean {
        val prefs = getSharedPreferences(getString(R.string.shared_preferences_name), MODE_PRIVATE)
        val hasBeenLaunchedBefore = prefs.getBoolean(hasBeenLaunchedPrefsKey, false)
        return !hasBeenLaunchedBefore
    }

    private fun onFirstLaunch() {
        val prefs = getSharedPreferences(getString(R.string.shared_preferences_name), MODE_PRIVATE)
        prefs.edit(true) {
            putBoolean(hasBeenLaunchedPrefsKey, true)
        }

        createNotificationChannel()
        createDailyCheckReminder()
    }

    private fun createNotificationChannel() {
        val notificationManager = NotificationManagerCompat.from(applicationContext)

        val name = getString(R.string.notification_channel_name)
        val description = getString(R.string.notification_channel_description)
        val importance = NotificationManager.IMPORTANCE_DEFAULT

        val channel = NotificationChannel(NOTIFICATION_CHANNEL_ID, name, importance)
        channel.description = description

        notificationManager.createNotificationChannel(channel)
    }

    private fun createDailyCheckReminder() {
        val workRequest = PeriodicWorkRequestBuilder<DailyCheckWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(calculateInitialDelayTillMidday(), TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "daily_check_reminder",
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    private fun calculateInitialDelayTillMidday(): Long {
        val now = Calendar.getInstance()
        val nextRun = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)

            if (before(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return nextRun.timeInMillis - now.timeInMillis
    }
}