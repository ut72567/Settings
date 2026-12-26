package com.shivansh.settings.core.model

import kotlinx.serialization.Serializable

data class WifiStatus(
    val isSupported: Boolean,
    val isEnabled: Boolean,
    val isConnected: Boolean,
    val ssid: String?,
    val bssid: String?,
    val linkSpeedMbps: Int?,
    val frequencyMhz: Int?,
    val rssiDbm: Int?,
    val ipAddress: String?,
    val permissionMissing: Boolean = false,
)

data class BluetoothStatus(
    val isSupported: Boolean,
    val isEnabled: Boolean,
    val adapterName: String?,
    val bondedDeviceCount: Int,
    val bondedDeviceNames: List<String>,
    val permissionMissing: Boolean = false,
)

data class SimSlotInfo(
    val slotIndex: Int,
    val displayName: String,
    val carrierName: String,
    val countryIso: String,
    val isEmbedded: Boolean,
)

data class MobileNetworkStatus(
    val isSupported: Boolean,
    val networkOperatorName: String?,
    val networkTypeLabel: String,
    val simStateLabel: String,
    val isDataEnabled: Boolean?,
    val simSlots: List<SimSlotInfo>,
    val permissionMissing: Boolean = false,
)

data class VpnStatus(
    val isActive: Boolean,
    val transportLabel: String?,
)

data class EthernetStatus(
    val isSupported: Boolean,
    val isConnected: Boolean,
    val interfaceName: String?,
    val ipAddress: String?,
)

data class NetworkDiagnosticsResult(
    val activeTransport: String,
    val hasInternetCapability: Boolean,
    val hasValidatedInternet: Boolean,
    val dnsServers: List<String>,
    val gatewayAddress: String?,
    val linkDownstreamKbps: Int?,
    val linkUpstreamKbps: Int?,
    val isMetered: Boolean,
)

data class ConnectivityOverview(
    val wifi: WifiStatus,
    val bluetooth: BluetoothStatus,
    val mobile: MobileNetworkStatus,
    val isAirplaneModeOn: Boolean,
    val vpn: VpnStatus,
    val ethernet: EthernetStatus,
    val diagnostics: NetworkDiagnosticsResult,
)

enum class ThemeModeOption(val label: String) {
    SYSTEM("Automatic (System)"),
    LIGHT("Light"),
    DARK("Dark"),
}

data class DisplayInfo(
    val brightness: Int,
    val maxBrightness: Int,
    val isAdaptiveBrightness: Boolean,
    val screenTimeoutMs: Int,
    val fontScale: Float,
    val densityDpi: Int,
    val smallestWidthDp: Int,
    val themeMode: ThemeModeOption,
    val isAutoRotationEnabled: Boolean,
    val isNightLightActive: Boolean?,
    val isColorCorrectionEnabled: Boolean?,
    val isColorInversionEnabled: Boolean?,
    val refreshRateHz: Float,
    val supportedRefreshRatesHz: List<Float>,
    val resolutionLabel: String,
    val isAlwaysOnDisplayEnabled: Boolean?,
    val windowAnimationScale: Float?,
    val transitionAnimationScale: Float?,
    val animatorDurationScale: Float?,
    val canWriteSystemSettings: Boolean,
)

enum class RingerModeOption(val label: String) {
    NORMAL("Ring"),
    VIBRATE("Vibrate"),
    SILENT("Silent"),
}

data class VolumeStreamInfo(
    val streamKey: String,
    val label: String,
    val currentLevel: Int,
    val maxLevel: Int,
    val isFixedVolume: Boolean,
)

data class SoundState(
    val streams: List<VolumeStreamInfo>,
    val ringerMode: RingerModeOption,
    val ringtoneTitle: String,
    val notificationSoundTitle: String,
    val alarmSoundTitle: String,
    val isHapticFeedbackEnabled: Boolean,
    val isTouchSoundsEnabled: Boolean,
    val dndFilterLabel: String,
    val hasDndPolicyAccess: Boolean,
    val canWriteSystemSettings: Boolean,
)

data class AppNotificationSummary(
    val packageName: String,
    val appName: String,
    val areNotificationsEnabled: Boolean,
    val isSystemApp: Boolean,
)

data class FocusProfile(
    val id: String,
    val name: String,
    val description: String,
    val scheduleSummary: String,
    val isEnabled: Boolean,
)

data class NotificationOverview(
    val areAppNotificationsEnabled: Boolean,
    val hasNotificationPolicyAccess: Boolean,
    val hasNotificationListenerAccess: Boolean,
    val dndStatusLabel: String,
    val lockScreenVisibilityLabel: String,
    val apps: List<AppNotificationSummary>,
    val focusProfiles: List<FocusProfile>,
)

data class PermissionCategorySummary(
    val id: String,
    val title: String,
    val permissionName: String,
    val grantedAppCount: Int,
    val totalRequestingAppCount: Int,
    val apps: List<AppPermissionStatus>,
)

data class AppPermissionStatus(
    val packageName: String,
    val appName: String,
    val isGranted: Boolean,
)

data class SecurityOverview(
    val isDeviceSecure: Boolean,
    val biometricStatusLabel: String,
    val canAuthenticateBiometrics: Boolean,
    val encryptionStatusLabel: String,
    val activeDeviceAdmins: List<String>,
    val isDeveloperOptionsEnabled: Boolean,
    val isUsbDebuggingEnabled: Boolean,
)

data class BatteryInfo(
    val levelPercent: Int,
    val isCharging: Boolean,
    val chargingSourceLabel: String,
    val statusLabel: String,
    val temperatureCelsius: Float?,
    val voltageMillivolts: Int?,
    val technology: String?,
    val healthLabel: String?,
    val isPowerSaveMode: Boolean,
    val hasUsageStatsAccess: Boolean,
)

data class AppBatteryUsageItem(
    val packageName: String,
    val appName: String,
    val foregroundTimeMinutes: Long,
    val standbyBucketLabel: String,
)

data class StorageVolumeInfo(
    val label: String,
    val path: String,
    val isRemovable: Boolean,
    val totalBytes: Long,
    val usedBytes: Long,
    val freeBytes: Long,
)

data class StorageCategoryBreakdown(
    val appsBytes: Long,
    val mediaAndOtherBytes: Long,
    val systemAndOsBytes: Long,
    val availableBytes: Long,
)

data class CleanupRecommendation(
    val id: String,
    val title: String,
    val description: String,
    val actionLabel: String,
    val requiresConfirmation: Boolean = true,
)

data class StorageOverview(
    val volumes: List<StorageVolumeInfo>,
    val breakdown: StorageCategoryBreakdown?,
    val hasUsageStatsAccess: Boolean,
    val hasAllFilesAccess: Boolean,
    val recommendations: List<CleanupRecommendation>,
)

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val versionCode: Long,
    val isSystemApp: Boolean,
    val isEnabled: Boolean,
    val targetSdk: Int,
)

data class AppDetailInfo(
    val summary: InstalledAppInfo,
    val requestedPermissions: List<Pair<String, Boolean>>,
    val appSizeBytes: Long?,
    val dataSizeBytes: Long?,
    val cacheSizeBytes: Long?,
    val canOpenApp: Boolean,
    val defaultRoles: List<String>,
)

data class AccessibilityServiceSummary(
    val id: String,
    val label: String,
    val packageName: String,
    val isEnabled: Boolean,
)

data class AccessibilityOverview(
    val isAccessibilityEnabled: Boolean,
    val isTouchExplorationEnabled: Boolean,
    val isCaptionsEnabled: Boolean,
    val fontScale: Float,
    val densityDpi: Int,
    val isColorInversionEnabled: Boolean?,
    val isColorCorrectionEnabled: Boolean?,
    val isMagnificationEnabled: Boolean?,
    val services: List<AccessibilityServiceSummary>,
)

data class KeyboardEntry(
    val id: String,
    val label: String,
    val packageName: String,
    val isEnabled: Boolean,
)

data class DefaultAppEntry(
    val roleLabel: String,
    val currentHandlerLabel: String,
    val actionIntentName: String,
)

data class DeveloperInfo(
    val isDeveloperOptionsEnabled: Boolean,
    val isUsbDebuggingEnabled: Boolean,
    val isWirelessDebuggingSupported: Boolean,
    val isWirelessDebuggingEnabled: Boolean?,
    val windowAnimationScale: Float?,
    val transitionAnimationScale: Float?,
    val animatorDurationScale: Float?,
    val buildFingerprint: String,
    val buildType: String,
    val buildTags: String,
    val abis: List<String>,
    val openGlVersion: String?,
    val runningProcessCount: Int?,
)

data class GeneralOverview(
    val currentLanguageTag: String,
    val currentCountry: String,
    val timeZoneId: String,
    val isAutoTimeEnabled: Boolean?,
    val isAutoTimeZoneEnabled: Boolean?,
    val is24HourFormat: Boolean,
    val keyboards: List<KeyboardEntry>,
    val defaultApps: List<DefaultAppEntry>,
    val navigationModeLabel: String,
    val isDeveloperOptionsEnabled: Boolean,
)

data class DeviceHardwareInfo(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val deviceName: String,
    val board: String,
    val hardware: String,
    val androidVersion: String,
    val sdkInt: Int,
    val buildNumber: String,
    val securityPatch: String,
    val kernelVersion: String,
    val cpuArchitecture: String,
    val processorInfo: String,
    val totalRamBytes: Long,
    val availableRamBytes: Long,
    val totalStorageBytes: Long,
    val freeStorageBytes: Long,
    val displayResolution: String,
    val displayRefreshRateHz: Float,
    val batteryLevelPercent: Int,
    val batteryHealthLabel: String?,
)

data class DeviceModelSpec(
    val id: String,
    val displayName: String,
    val defaultModelNumber: String,
    val defaultOsLabel: String,
    val defaultSoftwareVersion: String,
    val storageOptions: List<String>,
)

@Serializable
data class IdentityProfile(
    val enabled: Boolean = false,
    val modelId: String = "",
    val deviceName: String = "",
    val modelDisplayName: String = "",
    val modelNumberLabel: String = "",
    val storageLabel: String = "",
    val osDisplayLabel: String = "",
    val softwareVersionLabel: String = "",
)

data class AboutDevicePresentation(
    val realHardwareInfo: DeviceHardwareInfo,
    val customProfile: IdentityProfile,
    val displayDeviceName: String,
    val displayModelName: String,
    val displayModelNumber: String,
    val displayOsLabel: String,
    val displaySoftwareVersion: String,
    val displayStorageLabel: String,
    val isCustomProfileActive: Boolean,
)
