package com.shivansh.settings.feature.applications

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shivansh.settings.core.capabilities.CapabilityEngine
import com.shivansh.settings.core.common.Formatters
import com.shivansh.settings.core.common.SystemIntentLauncher
import com.shivansh.settings.core.common.UiState
import com.shivansh.settings.core.data.repository.ApplicationsRepository
import com.shivansh.settings.core.designsystem.CapabilityBanner
import com.shivansh.settings.core.designsystem.EmptyStateCard
import com.shivansh.settings.core.designsystem.ErrorStateCard
import com.shivansh.settings.core.designsystem.LoadingStateCard
import com.shivansh.settings.core.designsystem.LocalSettingsExtendedColors
import com.shivansh.settings.core.designsystem.SettingsColors
import com.shivansh.settings.core.designsystem.SettingsConfirmationDialog
import com.shivansh.settings.core.designsystem.SettingsGroupedCard
import com.shivansh.settings.core.designsystem.SettingsHairlineDivider
import com.shivansh.settings.core.designsystem.SettingsInfoRow
import com.shivansh.settings.core.designsystem.SettingsNavigationRow
import com.shivansh.settings.core.designsystem.SettingsScaffold
import com.shivansh.settings.core.designsystem.SettingsSearchBar
import com.shivansh.settings.core.designsystem.SettingsSectionHeader
import com.shivansh.settings.core.model.AppDetailInfo
import com.shivansh.settings.core.model.CapabilityId
import com.shivansh.settings.core.model.CapabilityStatus
import com.shivansh.settings.core.model.InstalledAppInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ApplicationsViewModel(
    private val repository: ApplicationsRepository,
    private val capabilityEngine: CapabilityEngine,
) : ViewModel() {

    private val _appsState = MutableStateFlow<UiState<List<InstalledAppInfo>>>(UiState.Loading)
    val appsState: StateFlow<UiState<List<InstalledAppInfo>>> = _appsState.asStateFlow()

    private val _detailState = MutableStateFlow<UiState<AppDetailInfo>?>(null)
    val detailState: StateFlow<UiState<AppDetailInfo>?> = _detailState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _appsState.value = UiState.Loading
            runCatching { repository.getInstalledApps() }
                .onSuccess { _appsState.value = UiState.Success(it) }
                .onFailure { _appsState.value = UiState.Error(it.message ?: "Unable to list installed apps.") }
        }
    }

    fun selectApp(packageName: String) {
        viewModelScope.launch {
            _detailState.value = UiState.Loading
            val detail = repository.getAppDetail(packageName)
            _detailState.value = if (detail != null) {
                UiState.Success(detail)
            } else {
                UiState.Error("Package $packageName not found.")
            }
        }
    }

    fun clearSelection() {
        _detailState.value = null
    }

    fun loadIcon(packageName: String): Drawable? = repository.loadAppIcon(packageName)

    fun forceStopCapability(): CapabilityStatus = capabilityEngine.evaluate(CapabilityId.APP_FORCE_STOP)
    fun enableDisableCapability(): CapabilityStatus = capabilityEngine.evaluate(CapabilityId.APP_ENABLE_DISABLE)

    class Factory(
        private val repository: ApplicationsRepository,
        private val capabilityEngine: CapabilityEngine,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ApplicationsViewModel(repository, capabilityEngine) as T
        }
    }
}

@Composable
fun ApplicationsScreen(
    viewModel: ApplicationsViewModel,
    onBack: () -> Unit,
) {
    val detailState by viewModel.detailState.collectAsStateWithLifecycle()
    val detail = detailState
    if (detail != null) {
        AppDetailScreen(
            detailState = detail,
            forceStopCap = viewModel.forceStopCapability(),
            enableDisableCap = viewModel.enableDisableCapability(),
            loadIcon = viewModel::loadIcon,
            onBack = viewModel::clearSelection,
        )
        return
    }

    val appsState by viewModel.appsState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var includeSystemApps by remember { mutableStateOf(false) }

    SettingsScaffold(
        title = "Applications",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        },
    ) {
        item {
            SettingsSearchBar(
                query = query,
                placeholder = "Search installed apps or package name",
                onQueryChange = { query = it },
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !includeSystemApps,
                    onClick = { includeSystemApps = false },
                    label = { Text("User Apps") },
                )
                FilterChip(
                    selected = includeSystemApps,
                    onClick = { includeSystemApps = true },
                    label = { Text("All (incl. System)") },
                )
            }
        }

        when (val current = appsState) {
            is UiState.Loading -> item { LoadingStateCard("Loading installed packages...") }
            is UiState.Error -> item { ErrorStateCard(current.message, onRetry = viewModel::refresh) }
            is UiState.Success -> {
                val filtered = current.data.filter { app ->
                    (includeSystemApps || !app.isSystemApp) &&
                        (
                            query.isBlank() ||
                                app.appName.contains(query, ignoreCase = true) ||
                                app.packageName.contains(query, ignoreCase = true)
                            )
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Apps Found",
                            message = "Try clearing the search query or enabling system apps.",
                        )
                    }
                } else {
                    item {
                        SettingsSectionHeader("Installed (${filtered.size})")
                        SettingsGroupedCard {
                            filtered.forEachIndexed { idx, app ->
                                AppListRow(
                                    app = app,
                                    drawable = remember(app.packageName) { viewModel.loadIcon(app.packageName) },
                                    onClick = { viewModel.selectApp(app.packageName) },
                                )
                                if (idx < filtered.lastIndex) {
                                    SettingsHairlineDivider()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppListRow(
    app: InstalledAppInfo,
    drawable: Drawable?,
    onClick: () -> Unit,
) {
    val ext = LocalSettingsExtendedColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val bitmap = remember(drawable) { drawable?.toBitmapOrNull() }
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = app.appName,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.appName,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${app.packageName} • v${app.versionName}",
                style = MaterialTheme.typography.bodyMedium,
                color = ext.secondaryLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = ext.secondaryLabel,
        )
    }
}

@Composable
private fun AppDetailScreen(
    detailState: UiState<AppDetailInfo>,
    forceStopCap: CapabilityStatus,
    enableDisableCap: CapabilityStatus,
    loadIcon: (String) -> Drawable?,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var showUninstallConfirm by remember { mutableStateOf(false) }

    SettingsScaffold(title = "App Details", onBack = onBack) {
        when (detailState) {
            is UiState.Loading -> item { LoadingStateCard("Loading app metadata...") }
            is UiState.Error -> item { ErrorStateCard(detailState.message) }
            is UiState.Success -> {
                val detail = detailState.data
                val app = detail.summary

                if (showUninstallConfirm) {
                    SettingsConfirmationDialog(
                        title = "Uninstall ${app.appName}?",
                        message = "Android will prompt you to confirm removing ${app.packageName}.",
                        confirmLabel = "Continue",
                        onConfirm = {
                            showUninstallConfirm = false
                            val intent = Intent(Intent.ACTION_DELETE).apply {
                                data = Uri.fromParts("package", app.packageName, null)
                            }
                            SystemIntentLauncher.launchIntent(context, intent)
                        },
                        onDismiss = { showUninstallConfirm = false },
                    )
                }

                item {
                    SettingsGroupedCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val bmp = remember(app.packageName) { loadIcon(app.packageName)?.toBitmapOrNull() }
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = app.appName,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                            }
                            Column {
                                Text(text = app.appName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = app.packageName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LocalSettingsExtendedColors.current.secondaryLabel,
                                )
                            }
                        }
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Version", "${app.versionName} (${app.versionCode})")
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Target SDK", "API ${app.targetSdk}")
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Type", if (app.isSystemApp) "System" else "User Installed")
                        if (detail.defaultRoles.isNotEmpty()) {
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow("Default Roles", detail.defaultRoles.joinToString(", "))
                        }
                    }
                }

                item {
                    SettingsSectionHeader("Actions")
                    SettingsGroupedCard {
                        if (detail.canOpenApp) {
                            SettingsNavigationRow(
                                title = "Open Application",
                                icon = Icons.Rounded.OpenInNew,
                                iconColor = SettingsColors.Blue,
                                onClick = {
                                    context.packageManager.getLaunchIntentForPackage(app.packageName)?.let {
                                        SystemIntentLauncher.launchIntent(context, it)
                                    }
                                },
                            )
                            SettingsHairlineDivider()
                        }
                        SettingsNavigationRow(
                            title = "Notifications",
                            subtitle = "Configure system notification channels",
                            icon = Icons.Rounded.Notifications,
                            iconColor = SettingsColors.Red,
                            onClick = {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, app.packageName)
                                }
                                SystemIntentLauncher.launchIntent(context, intent)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "System App Info",
                            subtitle = "Open Android App Info for force-stop, defaults, and storage",
                            icon = Icons.Rounded.Info,
                            iconColor = SettingsColors.Slate,
                            onClick = { SystemIntentLauncher.openAppSystemSettings(context, app.packageName) },
                        )
                        if (!app.isSystemApp) {
                            SettingsHairlineDivider()
                            SettingsNavigationRow(
                                title = "Uninstall",
                                subtitle = "Remove application via Android package installer",
                                icon = Icons.Rounded.DeleteOutline,
                                iconColor = SettingsColors.Red,
                                onClick = { showUninstallConfirm = true },
                            )
                        }
                    }
                }

                if (detail.appSizeBytes != null) {
                    item {
                        SettingsSectionHeader("Storage Usage")
                        SettingsGroupedCard {
                            SettingsInfoRow("App Size", Formatters.formatBytes(detail.appSizeBytes!!))
                            detail.dataSizeBytes?.let {
                                SettingsHairlineDivider(hasLeadingIcon = false)
                                SettingsInfoRow("User Data", Formatters.formatBytes(it))
                            }
                            detail.cacheSizeBytes?.let {
                                SettingsHairlineDivider(hasLeadingIcon = false)
                                SettingsInfoRow("Cache", Formatters.formatBytes(it))
                            }
                        }
                    }
                }

                item {
                    SettingsSectionHeader("Privileged Controls")
                    CapabilityBanner(
                        status = forceStopCap,
                        actionLabel = "App Info",
                        onAction = { SystemIntentLauncher.openAppSystemSettings(context, app.packageName) },
                    )
                }

                if (detail.requestedPermissions.isNotEmpty()) {
                    item {
                        SettingsSectionHeader("Requested Permissions (${detail.requestedPermissions.size})")
                        SettingsGroupedCard {
                            detail.requestedPermissions.take(25).forEachIndexed { idx, (perm, granted) ->
                                SettingsInfoRow(
                                    label = perm.substringAfterLast('.'),
                                    value = if (granted) "Granted" else "Denied",
                                    subtitle = perm,
                                )
                                if (idx < minOf(detail.requestedPermissions.size, 25) - 1) {
                                    SettingsHairlineDivider(hasLeadingIcon = false)
                                }
                            }
                        }
                    }
                }

                item {
                    CapabilityBanner(
                        status = enableDisableCap,
                        actionLabel = "App Info",
                        onAction = { SystemIntentLauncher.openAppSystemSettings(context, app.packageName) },
                    )
                }
            }
        }
    }
}

private fun Drawable.toBitmapOrNull(): Bitmap? {
    if (this is BitmapDrawable && bitmap != null) return bitmap
    val w = intrinsicWidth.takeIf { it > 0 } ?: 72
    val h = intrinsicHeight.takeIf { it > 0 } ?: 72
    return runCatching {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        bmp
    }.getOrNull()
}
