package com.example.moodtracker.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.moodtracker.database.Api

class DailyCheckWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    private val api = Api(context)

    override suspend fun doWork(): Result {
        DailyCheckWork(api, applicationContext).perform()
        return Result.success()
    }
}