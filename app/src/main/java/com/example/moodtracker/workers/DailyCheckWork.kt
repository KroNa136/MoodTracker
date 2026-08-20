package com.example.moodtracker.workers

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.moodtracker.R
import com.example.moodtracker.activities.MainActivity
import com.example.moodtracker.database.Api
import java.io.IOException

class DailyCheckWork(
    private val api: Api,
    private val applicationContext: Context
) {
    private val notificationId = 1001

    fun perform() {
        Thread {
            if (noEntriesForToday()) {
                showNotification()
            }
        }.start()
    }

    private fun noEntriesForToday(): Boolean {
        return try {
            val entriesForToday = api.getAllEntriesFromUserForToday()
            entriesForToday.isEmpty()
        } catch (e: IOException) {
            false
        }
    }

    private fun showNotification() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            val intent = Intent(applicationContext, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                applicationContext,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(applicationContext, MainActivity.NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_mood)
                .setContentTitle(applicationContext.getString(R.string.push_reminder_title))
                .setContentText(applicationContext.getString(R.string.push_reminder_text))
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()

            NotificationManagerCompat.from(applicationContext).notify(notificationId, notification)
        }
    }
}