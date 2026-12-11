package com.study.tokenapp.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.study.tokenapp.data.local.StudyDatabase
import com.study.tokenapp.data.local.TokenPreferences
import com.study.tokenapp.data.remote.LeaderboardRepository
import com.study.tokenapp.data.usage.UsageStatsHelper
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
        const val WORK_NAME = "study_token_periodic_sync"
        private val syncMutex = Mutex()

        suspend fun syncStudyTokens(context: Context): Long = syncMutex.withLock {
            if (!UsageStatsHelper.hasUsageAccessPermission(context)) return@withLock 0L

            val db = StudyDatabase.getInstance(context)
            val dao = db.trackedAppDao()
            val prefs = TokenPreferences(context)
            val repo = LeaderboardRepository(context)

            val trackedApps = dao.getAllOnce()
            if (trackedApps.isEmpty()) return@withLock 0L

            val todayUsage = UsageStatsHelper.getTodayForegroundMinutesByPackage(context)
            var newlyEarnedTokens = 0L

            for (app in trackedApps) {
                val currentMinutes = todayUsage[app.packageName] ?: 0L
                val deltaMinutes = when {
                    currentMinutes > app.lastRecordedMinutes -> currentMinutes - app.lastRecordedMinutes
                    currentMinutes < app.lastRecordedMinutes -> currentMinutes // New day reset
                    else -> 0L
                }
                if (deltaMinutes > 0L) {
                    newlyEarnedTokens += deltaMinutes * UsageStatsHelper.TOKENS_PER_MINUTE
                }
                if (currentMinutes != app.lastRecordedMinutes) {
                    dao.upsert(app.copy(lastRecordedMinutes = currentMinutes))
                }
            }

            if (newlyEarnedTokens > 0L) {
                prefs.addTokens(newlyEarnedTokens)
            }
            prefs.setLastSyncTimestamp(System.currentTimeMillis())
            repo.syncUserTokens(prefs.displayName.value, prefs.totalTokens.value)
            return@withLock newlyEarnedTokens
        }
    }
}
