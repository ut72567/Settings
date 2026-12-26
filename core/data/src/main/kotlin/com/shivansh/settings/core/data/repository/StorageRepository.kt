package com.shivansh.settings.core.data.repository

import android.app.usage.StorageStatsManager
import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.os.UserHandle
import android.os.storage.StorageManager
import com.shivansh.settings.core.common.DispatcherProvider
import com.shivansh.settings.core.model.CleanupRecommendation
import com.shivansh.settings.core.model.SpecialPermission
import com.shivansh.settings.core.model.StorageCategoryBreakdown
import com.shivansh.settings.core.model.StorageOverview
import com.shivansh.settings.core.model.StorageVolumeInfo
import com.shivansh.settings.core.permissions.PermissionChecker
import kotlinx.coroutines.withContext

class StorageRepository(
    private val context: Context,
    private val permissionChecker: PermissionChecker,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun getStorageOverview(): StorageOverview = withContext(dispatchers.io) {
        val sm = context.getSystemService(StorageManager::class.java)
        val hasUsage = permissionChecker.hasSpecialPermission(SpecialPermission.PACKAGE_USAGE_STATS)
        val hasAllFiles = permissionChecker.hasSpecialPermission(SpecialPermission.MANAGE_EXTERNAL_STORAGE)

        val volumes = mutableListOf<StorageVolumeInfo>()
        val dataDir = Environment.getDataDirectory()
        val dataStat = StatFs(dataDir.path)
        val totalInternal = dataStat.totalBytes
        val freeInternal = dataStat.availableBytes
        volumes += StorageVolumeInfo(
            label = "Internal Shared Storage",
            path = dataDir.path,
            isRemovable = false,
            totalBytes = totalInternal,
            usedBytes = (totalInternal - freeInternal).coerceAtLeast(0L),
            freeBytes = freeInternal,
        )

        sm?.storageVolumes?.forEach { vol ->
            if (vol.isRemovable) {
                val dir = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                    vol.directory
                } else {
                    null
                }
                if (dir != null && dir.exists()) {
                    val stat = runCatching { StatFs(dir.path) }.getOrNull()
                    if (stat != null) {
                        val total = stat.totalBytes
                        val free = stat.availableBytes
                        volumes += StorageVolumeInfo(
                            label = vol.getDescription(context) ?: "External Storage",
                            path = dir.path,
                            isRemovable = true,
                            totalBytes = total,
                            usedBytes = (total - free).coerceAtLeast(0L),
                            freeBytes = free,
                        )
                    }
                }
            }
        }

        val breakdown = computeBreakdown(totalInternal, freeInternal, hasUsage)

        val recommendations = buildList {
            add(
                CleanupRecommendation(
                    id = "system_storage_manager",
                    title = "Review Android Storage Manager",
                    description = "Inspect large files, unused apps, and cached data safely via Android's built-in storage manager.",
                    actionLabel = "Open Storage Manager",
                    requiresConfirmation = true,
                ),
            )
            if (freeInternal < totalInternal * 0.15f) {
                add(
                    CleanupRecommendation(
                        id = "low_space_apps",
                        title = "Low Free Space Detected",
                        description = "Review installed applications sorted by size to free space with explicit confirmation.",
                        actionLabel = "Review Apps",
                        requiresConfirmation = true,
                    ),
                )
            }
        }

        StorageOverview(
            volumes = volumes,
            breakdown = breakdown,
            hasUsageStatsAccess = hasUsage,
            hasAllFilesAccess = hasAllFiles,
            recommendations = recommendations,
        )
    }

    private fun computeBreakdown(
        totalInternal: Long,
        freeInternal: Long,
        hasUsage: Boolean,
    ): StorageCategoryBreakdown? {
        if (!hasUsage) return null
        val ssm = context.getSystemService(StorageStatsManager::class.java) ?: return null
        return runCatching {
            val uuid = StorageManager.UUID_DEFAULT
            val user: UserHandle = android.os.Process.myUserHandle()
            val externalStats = ssm.queryExternalStatsForUser(uuid, user)
            val appBytes = externalStats.appBytes
            val mediaBytes = (externalStats.audioBytes + externalStats.videoBytes + externalStats.imageBytes)
            val usedBytes = (totalInternal - freeInternal).coerceAtLeast(0L)
            val systemBytes = (usedBytes - appBytes - mediaBytes).coerceAtLeast(0L)
            StorageCategoryBreakdown(
                appsBytes = appBytes,
                mediaAndOtherBytes = mediaBytes,
                systemAndOsBytes = systemBytes,
                availableBytes = freeInternal,
            )
        }.getOrNull()
    }
}
