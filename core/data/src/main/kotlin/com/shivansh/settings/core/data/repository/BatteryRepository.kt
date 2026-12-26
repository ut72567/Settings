package com.shivansh.settings.core.data.repository

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import com.shivansh.settings.core.common.DispatcherProvider
import com.shivansh.settings.core.model.AppBatteryUsageItem
import com.shivansh.settings.core.model.BatteryInfo
import com.shivansh.settings.core.model.SpecialPermission
import com.shivansh.settings.core.permissions.PermissionChecker
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class BatteryRepository(
    private val context: Context,
    private val permissionChecker: PermissionChecker,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun getBatteryInfo(): BatteryInfo = withContext(dispatchers.io) {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val pm = context.getSystemService(PowerManager::class.java)

        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) (level * 100 / scale) else 0

        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
            ?: BatteryManager.BATTERY_STATUS_UNKNOWN
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val statusLabel = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not charging"
            else -> "Unknown"
        }

        val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val sourceLabel = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Adapter"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            BatteryManager.BATTERY_PLUGGED_DOCK -> "Dock"
            else -> "On Battery"
        }

        val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE
        val tempC = if (tempTenths != Int.MIN_VALUE && tempTenths > -500) tempTenths / 10f else null

        val voltage = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)?.takeIf { it > 0 }
        val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.takeIf { it.isNotBlank() }

        val healthCode = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
        val healthLabel = when (healthCode) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> null
        }

        BatteryInfo(
            levelPercent = percent,
            isCharging = isCharging,
            chargingSourceLabel = sourceLabel,
            statusLabel = statusLabel,
            temperatureCelsius = tempC,
            voltageMillivolts = voltage,
            technology = tech,
            healthLabel = healthLabel,
            isPowerSaveMode = pm?.isPowerSaveMode == true,
            hasUsageStatsAccess = permissionChecker.hasSpecialPermission(SpecialPermission.PACKAGE_USAGE_STATS),
        )
    }

    suspend fun getAppUsageEstimates(): List<AppBatteryUsageItem> = withContext(dispatchers.io) {
        if (!permissionChecker.hasSpecialPermission(SpecialPermission.PACKAGE_USAGE_STATS)) {
            return@withContext emptyList()
        }
        val usm = context.getSystemService(UsageStatsManager::class.java) ?: return@withContext emptyList()
        val end = System.currentTimeMillis()
        val start = end - TimeUnit.HOURS.toMillis(24)
        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end).orEmpty()
        val pm = context.packageManager

        stats
            .filter { it.totalTimeInForeground > 60_000L }
            .groupBy { it.packageName }
            .mapNotNull { (pkg, entries) ->
                val totalMs = entries.sumOf { it.totalTimeInForeground }
                val label = runCatching {
                    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0L))
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getApplicationInfo(pkg, 0)
                    }
                    info.loadLabel(pm).toString()
                }.getOrNull() ?: return@mapNotNull null

                AppBatteryUsageItem(
                    packageName = pkg,
                    appName = label,
                    foregroundTimeMinutes = TimeUnit.MILLISECONDS.toMinutes(totalMs),
                    standbyBucketLabel = "Last 24h foreground",
                )
            }
            .sortedByDescending { it.foregroundTimeMinutes }
            .take(25)
    }
}
