package com.deepfreeze.vivoy83.core

import android.app.AppOpsManager
import android.app.usage.StorageStatsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.os.storage.StorageManager
import com.deepfreeze.vivoy83.model.AppEntry
import com.deepfreeze.vivoy83.model.StatusCalculator
import com.deepfreeze.vivoy83.storage.FreezePreferences

class AppScanner(
    private val context: Context,
    private val prefs: FreezePreferences
) {
    private val essentialPackages = setOf(
        "android",
        "com.android.systemui",
        "com.android.settings",
        "com.android.dialer",
        "com.android.phone",
        "com.android.mms",
        "com.android.providers.settings",
        "com.android.providers.telephony",
        "com.bbk.launcher2",
        "com.vivo.permissionmanager",
        "com.iqoo.secure",
        "com.google.android.gms",
        "com.google.android.gsf",
        context.packageName
    )

    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun scanInstalledApps(includeSystemApps: Boolean = false): List<AppEntry> {
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        val hasUsageAccess = hasUsageStatsPermission()
        val usageMap = if (hasUsageAccess) queryRecentUsage() else emptyMap()
        val storageStats = if (hasUsageAccess) {
            context.getSystemService(Context.STORAGE_STATS_SERVICE) as? StorageStatsManager
        } else {
            null
        }

        val results = ArrayList<AppEntry>(apps.size)
        for (info in apps) {
            val isSystemFlag = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isEssential = isSystemFlag || essentialPackages.contains(info.packageName)

            if (isSystemFlag && !includeSystemApps) continue
            if (info.packageName == context.packageName) continue

            val label = pm.getApplicationLabel(info).toString()
            val saved = prefs.loadRestrictions(info.packageName)
            val sizeBytes = queryPackageSize(storageStats, info.packageName)
            val lastUsed = usageMap[info.packageName]
            val status = StatusCalculator.compute(isEssential, saved)

            results.add(
                AppEntry(
                    packageName = info.packageName,
                    label = label,
                    sizeBytes = sizeBytes,
                    lastUsedTimestampMs = lastUsed,
                    isSystemEssential = isEssential,
                    restrictions = saved,
                    status = status
                )
            )
        }

        return results.sortedBy { it.label.lowercase() }
    }

    private fun queryRecentUsage(): Map<String, Long> {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return emptyMap()
        val now = System.currentTimeMillis()
        val sevenDaysAgo = now - (7L * 24L * 60L * 60L * 1000L)
        return usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, sevenDaysAgo, now)
            ?.associate { it.packageName to it.lastTimeUsed }
            ?: emptyMap()
    }

    private fun queryPackageSize(
        storageStats: StorageStatsManager?,
        packageName: String
    ): Long? {
        if (storageStats == null) return null
        return try {
            val stats = storageStats.queryStatsForPackage(
                StorageManager.UUID_DEFAULT,
                packageName,
                Process.myUserHandle()
            )
            stats.appBytes + stats.dataBytes + stats.cacheBytes
        } catch (_: Exception) {
            null
        }
    }
}
