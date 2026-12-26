package com.shivansh.settings.core.data.repository

import android.Manifest
import android.app.KeyguardManager
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.biometric.BiometricManager
import com.shivansh.settings.core.common.DispatcherProvider
import com.shivansh.settings.core.model.AppPermissionStatus
import com.shivansh.settings.core.model.PermissionCategorySummary
import com.shivansh.settings.core.model.PermissionChecker
import com.shivansh.settings.core.model.SecurityOverview
import kotlinx.coroutines.withContext

class PrivacySecurityRepository(
    private val context: Context,
    private val permissionChecker: PermissionChecker,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun getPermissionCategories(): List<PermissionCategorySummary> = withContext(dispatchers.io) {
        val pm = context.packageManager
        val packages = getPackagesWithPermissions(pm)
        val definitions = listOf(
            Triple("camera", "Camera", Manifest.permission.CAMERA),
            Triple("microphone", "Microphone", Manifest.permission.RECORD_AUDIO),
            Triple("location", "Location", Manifest.permission.ACCESS_FINE_LOCATION),
            Triple("contacts", "Contacts", Manifest.permission.READ_CONTACTS),
            Triple(
                "storage",
                "Storage & Media",
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Manifest.permission.READ_MEDIA_IMAGES
                } else {
                    Manifest.permission.READ_EXTERNAL_STORAGE
                },
            ),
            Triple(
                "notifications",
                "Notifications",
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Manifest.permission.POST_NOTIFICATIONS
                } else {
                    "android.permission.POST_NOTIFICATIONS"
                },
            ),
        )

        definitions.map { (id, title, permName) ->
            val requestingApps = packages.mapNotNull { pkg ->
                val appInfo = pkg.applicationInfo ?: return@mapNotNull null
                if ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) return@mapNotNull null
                val requested = pkg.requestedPermissions ?: return@mapNotNull null
                val index = requested.indexOf(permName)
                if (index < 0) return@mapNotNull null
                val flags = pkg.requestedPermissionsFlags
                val granted = flags != null &&
                    index < flags.size &&
                    (flags[index] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
                AppPermissionStatus(
                    packageName = pkg.packageName,
                    appName = appInfo.loadLabel(pm).toString(),
                    isGranted = granted,
                )
            }.sortedWith(
                compareByDescending<AppPermissionStatus> { it.isGranted }
                    .thenBy { it.appName.lowercase() },
            )

            PermissionCategorySummary(
                id = id,
                title = title,
                permissionName = permName,
                grantedAppCount = requestingApps.count { it.isGranted },
                totalRequestingAppCount = requestingApps.size,
                apps = requestingApps,
            )
        }
    }

    suspend fun getSecurityOverview(): SecurityOverview = withContext(dispatchers.io) {
        val kgm = context.getSystemService(KeyguardManager::class.java)
        val dpm = context.getSystemService(DevicePolicyManager::class.java)
        val pm = context.packageManager

        val isSecure = kgm?.isDeviceSecure == true

        val bm = BiometricManager.from(context)
        val bioResult = bm.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK,
        )
        val (bioLabel, canAuth) = when (bioResult) {
            BiometricManager.BIOMETRIC_SUCCESS -> "Enrolled and ready" to true
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "Hardware available, none enrolled" to false
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "No biometric hardware" to false
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> "Hardware unavailable" to false
            else -> "Unavailable" to false
        }

        val encLabel = when (dpm?.storageEncryptionStatus) {
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE -> "Encrypted"
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_PER_USER -> "File-based encryption active"
            DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_DEFAULT_KEY -> "Encrypted (default key)"
            DevicePolicyManager.ENCRYPTION_STATUS_INACTIVE -> "Not encrypted"
            else -> "Unsupported / Unknown"
        }

        val admins = dpm?.activeAdmins.orEmpty().map { component ->
            runCatching {
                val appInfo = pm.getApplicationInfo(component.packageName, 0)
                "${appInfo.loadLabel(pm)} (${component.shortClassName})"
            }.getOrDefault(component.flattenToShortString())
        }

        val devEnabled = Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
            0,
        ) == 1

        val adbEnabled = Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.ADB_ENABLED,
            0,
        ) == 1

        SecurityOverview(
            isDeviceSecure = isSecure,
            biometricStatusLabel = bioLabel,
            canAuthenticateBiometrics = canAuth,
            encryptionStatusLabel = encLabel,
            activeDeviceAdmins = admins,
            isDeveloperOptionsEnabled = devEnabled,
            isUsbDebuggingEnabled = adbEnabled,
        )
    }

    fun getSpecialAccessSummary(): Map<String, Boolean> = mapOf(
        "Modify System Settings" to permissionChecker.hasSpecialPermission(
            com.shivansh.settings.core.model.SpecialPermission.WRITE_SETTINGS,
        ),
        "Usage Access" to permissionChecker.hasSpecialPermission(
            com.shivansh.settings.core.model.SpecialPermission.PACKAGE_USAGE_STATS,
        ),
        "Do Not Disturb Access" to permissionChecker.hasSpecialPermission(
            com.shivansh.settings.core.model.SpecialPermission.NOTIFICATION_POLICY_ACCESS,
        ),
        "Notification Listener" to permissionChecker.hasSpecialPermission(
            com.shivansh.settings.core.model.SpecialPermission.NOTIFICATION_LISTENER,
        ),
        "All Files Access" to permissionChecker.hasSpecialPermission(
            com.shivansh.settings.core.model.SpecialPermission.MANAGE_EXTERNAL_STORAGE,
        ),
    )

    @Suppress("DEPRECATION")
    private fun getPackagesWithPermissions(pm: PackageManager): List<PackageInfo> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledPackages(
                PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()),
            )
        } else {
            pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        }
}
