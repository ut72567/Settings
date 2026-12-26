package com.shivansh.settings.core.data.repository

import android.app.NotificationManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import com.shivansh.settings.core.common.DispatcherProvider
import com.shivansh.settings.core.data.local.FocusProfileEntity
import com.shivansh.settings.core.data.local.SettingsDao
import com.shivansh.settings.core.model.AppNotificationSummary
import com.shivansh.settings.core.model.FocusProfile
import com.shivansh.settings.core.model.NotificationOverview
import com.shivansh.settings.core.model.PermissionChecker
import com.shivansh.settings.core.model.SpecialPermission
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class NotificationRepository(
    private val context: Context,
    private val permissionChecker: PermissionChecker,
    private val dao: SettingsDao,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun getOverview(): NotificationOverview = withContext(dispatchers.io) {
        ensureDefaultFocusProfiles()
        val nm = context.getSystemService(NotificationManager::class.java)
        val pm = context.packageManager

        val installed = getInstalledPackages(pm)
            .filter { it.applicationInfo != null }
            .map { pkg ->
                val appInfo = pkg.applicationInfo!!
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                AppNotificationSummary(
                    packageName = pkg.packageName,
                    appName = appInfo.loadLabel(pm).toString(),
                    areNotificationsEnabled = true,
                    isSystemApp = isSystem,
                )
            }
            .sortedWith(
                compareBy<AppNotificationSummary> { it.isSystemApp }
                    .thenBy { it.appName.lowercase() },
            )

        val lockScreenMode = runCatching {
            val showAll = Settings.Secure.getInt(context.contentResolver, "lock_screen_show_notifications", 1)
            val allowPrivate = Settings.Secure.getInt(context.contentResolver, "lock_screen_allow_private_notifications", 1)
            when {
                showAll == 0 -> "Hidden on lock screen"
                allowPrivate == 0 -> "Hide sensitive content"
                else -> "Show all notifications"
            }
        }.getOrDefault("System managed")

        val dndStatus = when (nm?.currentInterruptionFilter) {
            NotificationManager.INTERRUPTION_FILTER_NONE -> "Total Silence"
            NotificationManager.INTERRUPTION_FILTER_PRIORITY -> "Priority Only"
            NotificationManager.INTERRUPTION_FILTER_ALARMS -> "Alarms Only"
            NotificationManager.INTERRUPTION_FILTER_ALL -> "Off"
            else -> "Unavailable"
        }

        val focusProfiles = dao.observeFocusProfiles().first().map {
            FocusProfile(
                id = it.id,
                name = it.name,
                description = it.description,
                scheduleSummary = it.scheduleSummary,
                isEnabled = it.isEnabled,
            )
        }

        NotificationOverview(
            areAppNotificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled(),
            hasNotificationPolicyAccess = permissionChecker.hasSpecialPermission(SpecialPermission.NOTIFICATION_POLICY_ACCESS),
            hasNotificationListenerAccess = permissionChecker.hasSpecialPermission(SpecialPermission.NOTIFICATION_LISTENER),
            dndStatusLabel = dndStatus,
            lockScreenVisibilityLabel = lockScreenMode,
            apps = installed,
            focusProfiles = focusProfiles,
        )
    }

    suspend fun toggleFocusProfile(profileId: String, enabled: Boolean): Boolean = withContext(dispatchers.io) {
        val current = dao.observeFocusProfiles().first()
        val target = current.firstOrNull { it.id == profileId } ?: return@withContext false
        dao.upsertFocusProfile(target.copy(isEnabled = enabled))

        val nm = context.getSystemService(NotificationManager::class.java)
        if (nm != null && nm.isNotificationPolicyAccessGranted) {
            val anyActive = current.any { if (it.id == profileId) enabled else it.isEnabled }
            runCatching {
                nm.setInterruptionFilter(
                    if (anyActive) {
                        NotificationManager.INTERRUPTION_FILTER_PRIORITY
                    } else {
                        NotificationManager.INTERRUPTION_FILTER_ALL
                    },
                )
            }
        }
        true
    }

    private suspend fun ensureDefaultFocusProfiles() {
        if (dao.countFocusProfiles() == 0) {
            dao.upsertFocusProfile(
                FocusProfileEntity(
                    id = "work",
                    name = "Work Focus",
                    description = "Silence non-priority interruptions during work hours",
                    scheduleSummary = "Weekdays 09:00 - 18:00",
                    isEnabled = false,
                ),
            )
            dao.upsertFocusProfile(
                FocusProfileEntity(
                    id = "sleep",
                    name = "Sleep Focus",
                    description = "Priority interruptions only overnight",
                    scheduleSummary = "Daily 23:00 - 07:00",
                    isEnabled = false,
                ),
            )
            dao.upsertFocusProfile(
                FocusProfileEntity(
                    id = "reading",
                    name = "Reading Focus",
                    description = "Minimize distractions while reading",
                    scheduleSummary = "Manual",
                    isEnabled = false,
                ),
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun getInstalledPackages(pm: PackageManager) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0L))
        } else {
            pm.getInstalledPackages(0)
        }
}
