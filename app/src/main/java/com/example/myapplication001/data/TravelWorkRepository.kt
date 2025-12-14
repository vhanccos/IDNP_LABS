package com.example.myapplication001.data

import android.content.Context
import androidx.lifecycle.asFlow
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.myapplication001.worker.TravelRecommendationWorker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

class TravelWorkRepository(context: Context) {
    private val workManager = WorkManager.getInstance(context)

    val outputWorkInfo: Flow<WorkInfo?> = workManager
        .getWorkInfosForUniqueWorkLiveData(WORK_NAME)
        .asFlow()
        .map { 
            if (it.isNotEmpty()) it.first() else null 
        }

    fun scheduleDailyReminder() {
        // Periodic work every 15 minutes (minimum allowed interval) for demonstration/testing
        // In a real app, this might be 24 hours.
        val workRequest = PeriodicWorkRequestBuilder<TravelRecommendationWorker>(
            15, TimeUnit.MINUTES
        ).build()

        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    fun cancelWork() {
        workManager.cancelUniqueWork(WORK_NAME)
    }

    companion object {
        const val WORK_NAME = "daily_travel_tip"
    }
}
