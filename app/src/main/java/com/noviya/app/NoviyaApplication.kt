package com.noviya.app

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.noviya.app.worker.TokenSyncWorker
import java.util.concurrent.TimeUnit

class NoviyaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        scheduleTokenSync()
    }

    private fun scheduleTokenSync() {
        val workRequest = PeriodicWorkRequestBuilder<TokenSyncWorker>(
            15, TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            TokenSyncWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
