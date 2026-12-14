package com.noviya.app.data.usage

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Process
import android.provider.Settings
import java.util.Calendar

data class InstalledAppInfo(
    val packageName: String,
    val appName: String
)

object UsageStatsHelper {
    const val TOKENS_PER_MINUTE = 5L

    fun hasUsageAccessPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun openUsageAccessSettings(context: Context) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun getLaunchableInstalledApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
        return resolveInfos
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.trim() ?: pkg
                InstalledAppInfo(packageName = pkg, appName = label)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }
    }

    /**
     * Uses UsageEvents (ACTIVITY_RESUMED / ACTIVITY_PAUSED) for real-time second-accurate
     * foreground tracking today, falling back to queryUsageStats if needed.
     */
    fun getTodayForegroundSecondsByPackage(context: Context): Map<String, Long> {
        if (!hasUsageAccessPermission(context)) return emptyMap()
        val usageManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startMillis = calendar.timeInMillis
        val endMillis = System.currentTimeMillis()

        val events = usageManager.queryEvents(startMillis, endMillis)
        val event = UsageEvents.Event()
        val openStartByPkg = mutableMapOf<String, Long>()
        val totalMillisByPkg = mutableMapOf<String, Long>()

        while (events != null && events.hasNextEvent()) {
            events.getNextEvent(event)
            val pkg = event.packageName ?: continue
            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    if (!openStartByPkg.containsKey(pkg)) {
                        openStartByPkg[pkg] = event.timeStamp
                    }
                }
                UsageEvents.Event.ACTIVITY_PAUSED,
                UsageEvents.Event.ACTIVITY_STOPPED -> {
                    val start = openStartByPkg.remove(pkg)
                    if (start != null && event.timeStamp > start) {
                        totalMillisByPkg[pkg] = (totalMillisByPkg[pkg] ?: 0L) + (event.timeStamp - start)
                    }
                }
            }
        }

        // Include currently active foreground app up to now
        for ((pkg, start) in openStartByPkg) {
            if (endMillis > start) {
                totalMillisByPkg[pkg] = (totalMillisByPkg[pkg] ?: 0L) + (endMillis - start)
            }
        }

        if (totalMillisByPkg.isEmpty()) {
            val stats = usageManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                startMillis,
                endMillis
            ) ?: emptyList()
            for (stat in stats) {
                if (stat.totalTimeInForeground > 0L) {
                    totalMillisByPkg[stat.packageName] =
                        (totalMillisByPkg[stat.packageName] ?: 0L) + stat.totalTimeInForeground
                }
            }
        }

        return totalMillisByPkg.mapValues { (_, ms) -> ms / 1000L }
    }
}
