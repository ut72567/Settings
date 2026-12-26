package com.shivansh.settings.core.data.repository

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.Display
import com.shivansh.settings.core.common.DispatcherProvider
import com.shivansh.settings.core.common.Formatters
import com.shivansh.settings.core.data.local.PreferencesRepository
import com.shivansh.settings.core.model.AboutDevicePresentation
import com.shivansh.settings.core.model.DeviceHardwareInfo
import com.shivansh.settings.core.model.IdentityProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.io.File

class DeviceInfoRepository(
    private val context: Context,
    private val preferencesRepository: PreferencesRepository,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun readRealHardwareInfo(): DeviceHardwareInfo = withContext(dispatchers.io) {
        val am = context.getSystemService(ActivityManager::class.java)
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)

        val statFs = StatFs(Environment.getDataDirectory().path)
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        val mode = display?.mode
        val resolution = if (mode != null) {
            "${mode.physicalWidth} × ${mode.physicalHeight}"
        } else {
            val dm = context.resources.displayMetrics
            "${dm.widthPixels} × ${dm.heightPixels}"
        }

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale) else 0
        val health = when (batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> null
        }

        val deviceName = runCatching {
            Settings.Global.getString(context.contentResolver, Settings.Global.DEVICE_NAME)
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: Build.MODEL

        val kernel = readKernelVersion()
        val processor = readProcessorInfo()

        DeviceHardwareInfo(
            manufacturer = Build.MANUFACTURER,
            brand = Build.BRAND,
            model = Build.MODEL,
            deviceName = deviceName,
            board = Build.BOARD,
            hardware = Build.HARDWARE,
            androidVersion = Build.VERSION.RELEASE,
            sdkInt = Build.VERSION.SDK_INT,
            buildNumber = Build.DISPLAY,
            securityPatch = Build.VERSION.SECURITY_PATCH,
            kernelVersion = kernel,
            cpuArchitecture = Build.SUPPORTED_ABIS.firstOrNull() ?: System.getProperty("os.arch") ?: "Unknown",
            processorInfo = processor,
            totalRamBytes = memInfo.totalMem,
            availableRamBytes = memInfo.availMem,
            totalStorageBytes = statFs.totalBytes,
            freeStorageBytes = statFs.availableBytes,
            displayResolution = resolution,
            displayRefreshRateHz = display?.refreshRate ?: 60f,
            batteryLevelPercent = batteryPct,
            batteryHealthLabel = health,
        )
    }

    fun observeAboutPresentation(): Flow<AboutDevicePresentation> {
        val hardwareFlow = flow { emit(readRealHardwareInfo()) }
        return combine(hardwareFlow, preferencesRepository.identityProfile) { real, profile ->
            resolvePresentation(real, profile)
        }
    }

    companion object {
        fun resolvePresentation(
            real: DeviceHardwareInfo,
            profile: IdentityProfile,
        ): AboutDevicePresentation {
            val active = profile.enabled && profile.modelDisplayName.isNotBlank()
            return if (active) {
                AboutDevicePresentation(
                    realHardwareInfo = real,
                    customProfile = profile,
                    displayDeviceName = profile.deviceName.ifBlank { profile.modelDisplayName },
                    displayModelName = profile.modelDisplayName,
                    displayModelNumber = profile.modelNumberLabel.ifBlank { real.model },
                    displayOsLabel = profile.osDisplayLabel.ifBlank { "Android ${real.androidVersion}" },
                    displaySoftwareVersion = profile.softwareVersionLabel.ifBlank { real.androidVersion },
                    displayStorageLabel = profile.storageLabel.ifBlank {
                        Formatters.formatBytes(real.totalStorageBytes)
                    },
                    isCustomProfileActive = true,
                )
            } else {
                AboutDevicePresentation(
                    realHardwareInfo = real,
                    customProfile = profile,
                    displayDeviceName = real.deviceName,
                    displayModelName = "${real.manufacturer} ${real.model}",
                    displayModelNumber = real.model,
                    displayOsLabel = "Android ${real.androidVersion}",
                    displaySoftwareVersion = real.androidVersion,
                    displayStorageLabel = Formatters.formatBytes(real.totalStorageBytes),
                    isCustomProfileActive = false,
                )
            }
        }
    }

    private fun readKernelVersion(): String {
        val procVersion = runCatching { File("/proc/version").readText().trim() }.getOrNull()
        if (!procVersion.isNullOrBlank()) {
            return procVersion.substringBefore(" (").take(80)
        }
        return System.getProperty("os.version") ?: "Unknown"
    }

    private fun readProcessorInfo(): String {
        val cpuInfo = runCatching {
            File("/proc/cpuinfo").readLines()
                .firstOrNull { line ->
                    line.startsWith("Hardware", ignoreCase = true) ||
                        line.startsWith("model name", ignoreCase = true)
                }
                ?.substringAfter(':')
                ?.trim()
        }.getOrNull()
        if (!cpuInfo.isNullOrBlank()) return cpuInfo
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MODEL.takeIf { it != Build.UNKNOWN } ?: Build.HARDWARE
        } else {
            Build.HARDWARE
        }
    }
}
