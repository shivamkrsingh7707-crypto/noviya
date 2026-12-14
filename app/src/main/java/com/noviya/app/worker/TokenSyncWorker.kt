package com.noviya.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.noviya.app.data.local.NoviyaDatabase
import com.noviya.app.data.local.TokenPreferences
import com.noviya.app.data.remote.LeaderboardRepository
import com.noviya.app.data.usage.UsageStatsHelper
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class TokenSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return runCatching {
            syncStudyTokens(applicationContext)
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "noviya_token_periodic_sync"
        private val syncMutex = Mutex()

        suspend fun syncStudyTokens(context: Context): Long = syncMutex.withLock {
            if (!UsageStatsHelper.hasUsageAccessPermission(context)) return@withLock 0L

            val db = NoviyaDatabase.getInstance(context)
            val dao = db.trackedAppDao()
            val prefs = TokenPreferences(context)
            val repo = LeaderboardRepository(context)

            val trackedApps = dao.getAllOnce()
            if (trackedApps.isEmpty()) return@withLock 0L

            val todaySeconds = UsageStatsHelper.getTodayForegroundSecondsByPackage(context)
            var totalDeltaSeconds = 0L

            for (app in trackedApps) {
                val currentSeconds = todaySeconds[app.packageName] ?: 0L
                val deltaSeconds = when {
                    currentSeconds > app.lastRecordedSeconds -> currentSeconds - app.lastRecordedSeconds
                    currentSeconds < app.lastRecordedSeconds -> currentSeconds
                    else -> 0L
                }
                if (deltaSeconds > 0L) {
                    totalDeltaSeconds += deltaSeconds
                }
                if (currentSeconds != app.lastRecordedSeconds || deltaSeconds > 0L) {
                    dao.upsert(
                        app.copy(
                            lastRecordedSeconds = currentSeconds,
                            totalEarnedSeconds = app.totalEarnedSeconds + deltaSeconds
                        )
                    )
                }
            }

            val earnedTokens = prefs.addStudySecondsAndConvertToTokens(totalDeltaSeconds)
            prefs.setLastSyncTimestamp(System.currentTimeMillis())
            repo.syncUserTokens(prefs.displayName.value, prefs.totalTokens.value)
            return@withLock earnedTokens
        }
    }
}
