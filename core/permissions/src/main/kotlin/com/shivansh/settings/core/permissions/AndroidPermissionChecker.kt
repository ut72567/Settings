package com.shivansh.settings.core.permissions

import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.os.Process
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.shivansh.settings.core.model.PermissionChecker
import com.shivansh.settings.core.model.SpecialPermission

class AndroidPermissionChecker(
    private val context: Context,
) : PermissionChecker {

    override fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) ==
            PackageManager.PERMISSION_GRANTED
    }

    override fun hasSpecialPermission(specialPermission: SpecialPermission): Boolean {
        return when (specialPermission) {
            SpecialPermission.WRITE_SETTINGS -> Settings.System.canWrite(context)
            SpecialPermission.PACKAGE_USAGE_STATS -> hasUsageStatsPermission()
            SpecialPermission.NOTIFICATION_POLICY_ACCESS -> {
                val nm = context.getSystemService(NotificationManager::class.java)
                nm?.isNotificationPolicyAccessGranted == true
            }
            SpecialPermission.NOTIFICATION_LISTENER -> {
                NotificationManagerCompat.getEnabledListenerPackages(context)
                    .contains(context.packageName)
            }
            SpecialPermission.MANAGE_EXTERNAL_STORAGE -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Environment.isExternalStorageManager()
                } else {
                    hasPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    override fun hasHardwareFeature(feature: String): Boolean {
        return context.packageManager.hasSystemFeature(feature)
    }

    override fun isSystemPrivilegedApp(): Boolean {
        val appInfo = context.applicationInfo
        val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
            (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
        if (!isSystem) return false
        val hasWriteSecure = hasPermission("android.permission.WRITE_SECURE_SETTINGS")
        return hasWriteSecure
    }

    override fun currentSdkInt(): Int = Build.VERSION.SDK_INT
}
