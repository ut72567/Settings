package com.shivansh.settings.core.data.repository

import android.app.role.RoleManager
import android.app.usage.StorageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Process
import android.os.storage.StorageManager
import com.shivansh.settings.core.common.DispatcherProvider
import com.shivansh.settings.core.model.AppDetailInfo
import com.shivansh.settings.core.model.InstalledAppInfo
import com.shivansh.settings.core.model.PermissionChecker
import com.shivansh.settings.core.model.SpecialPermission
import kotlinx.coroutines.withContext

class ApplicationsRepository(
    private val context: Context,
    private val permissionChecker: PermissionChecker,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun getInstalledApps(): List<InstalledAppInfo> = withContext(dispatchers.io) {
        val pm = context.packageManager
        val packages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledPackages(0)
        }

        packages.mapNotNull { pkg ->
            val appInfo = pkg.applicationInfo ?: return@mapNotNull null
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkg.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkg.versionCode.toLong()
            }
            InstalledAppInfo(
                packageName = pkg.packageName,
                appName = appInfo.loadLabel(pm).toString(),
                versionName = pkg.versionName ?: "Unknown",
                versionCode = versionCode,
                isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                isEnabled = appInfo.enabled,
                targetSdk = appInfo.targetSdkVersion,
            )
        }.sortedWith(
            compareBy<InstalledAppInfo> { it.isSystemApp }
                .thenBy { it.appName.lowercase() },
        )
    }

    suspend fun getAppDetail(packageName: String): AppDetailInfo? = withContext(dispatchers.io) {
        val pm = context.packageManager
        val pkg = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()),
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
            }
        }.getOrNull() ?: return@withContext null

        val appInfo = pkg.applicationInfo ?: return@withContext null
        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pkg.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            pkg.versionCode.toLong()
        }

        val summary = InstalledAppInfo(
            packageName = pkg.packageName,
            appName = appInfo.loadLabel(pm).toString(),
            versionName = pkg.versionName ?: "Unknown",
            versionCode = versionCode,
            isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
            isEnabled = appInfo.enabled,
            targetSdk = appInfo.targetSdkVersion,
        )

        val permissions = pkg.requestedPermissions.orEmpty().mapIndexed { idx, perm ->
            val flags = pkg.requestedPermissionsFlags
            val granted = flags != null &&
                idx < flags.size &&
                (flags[idx] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
            perm to granted
        }

        var appBytes: Long? = null
        var dataBytes: Long? = null
        var cacheBytes: Long? = null
        if (permissionChecker.hasSpecialPermission(SpecialPermission.PACKAGE_USAGE_STATS)) {
            val ssm = context.getSystemService(StorageStatsManager::class.java)
            if (ssm != null) {
                runCatching {
                    val stats = ssm.queryStatsForPackage(
                        StorageManager.UUID_DEFAULT,
                        packageName,
                        Process.myUserHandle(),
                    )
                    appBytes = stats.appBytes
                    dataBytes = stats.dataBytes
                    cacheBytes = stats.cacheBytes
                }
            }
        }

        val canOpen = pm.getLaunchIntentForPackage(packageName) != null
        val roles = resolveHeldRoles(packageName)

        AppDetailInfo(
            summary = summary,
            requestedPermissions = permissions,
            appSizeBytes = appBytes,
            dataSizeBytes = dataBytes,
            cacheSizeBytes = cacheBytes,
            canOpenApp = canOpen,
            defaultRoles = roles,
        )
    }

    fun loadAppIcon(packageName: String): Drawable? {
        return runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull()
    }

    private fun resolveHeldRoles(packageName: String): List<String> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return emptyList()
        val rm = context.getSystemService(RoleManager::class.java) ?: return emptyList()
        val candidateRoles = listOf(
            RoleManager.ROLE_BROWSER to "Default Browser",
            RoleManager.ROLE_DIALER to "Default Phone App",
            RoleManager.ROLE_SMS to "Default SMS App",
            RoleManager.ROLE_HOME to "Default Home Launcher",
            RoleManager.ROLE_ASSISTANT to "Default Assistant",
        )
        return candidateRoles.mapNotNull { (role, label) ->
            val held = runCatching {
                if (rm.isRoleAvailable(role)) {
                    val pm = context.packageManager
                    val intent = when (role) {
                        RoleManager.ROLE_BROWSER -> android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse("https://example.org"),
                        )
                        RoleManager.ROLE_HOME -> android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
                            addCategory(android.content.Intent.CATEGORY_HOME)
                        }
                        else -> null
                    }
                    val resolved = intent?.let {
                        pm.resolveActivity(it, PackageManager.MATCH_DEFAULT_ONLY)
                    }
                    resolved?.activityInfo?.packageName == packageName
                } else {
                    false
                }
            }.getOrDefault(false)
            if (held) label else null
        }
    }
}
