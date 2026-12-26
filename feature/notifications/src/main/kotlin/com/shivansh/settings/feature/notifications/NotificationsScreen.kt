package com.shivansh.settings.feature.notifications

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shivansh.settings.core.capabilities.CapabilityEngine
import com.shivansh.settings.core.common.SystemIntentLauncher
import com.shivansh.settings.core.common.UiState
import com.shivansh.settings.core.data.repository.NotificationRepository
import com.shivansh.settings.core.designsystem.CapabilityBanner
import com.shivansh.settings.core.designsystem.ErrorStateCard
import com.shivansh.settings.core.designsystem.LoadingStateCard
import com.shivansh.settings.core.designsystem.SettingsColors
import com.shivansh.settings.core.designsystem.SettingsGroupedCard
import com.shivansh.settings.core.designsystem.SettingsHairlineDivider
import com.shivansh.settings.core.designsystem.SettingsInfoRow
import com.shivansh.settings.core.designsystem.SettingsNavigationRow
import com.shivansh.settings.core.designsystem.SettingsScaffold
import com.shivansh.settings.core.designsystem.SettingsSectionHeader
import com.shivansh.settings.core.designsystem.SettingsToggleRow
import com.shivansh.settings.core.model.CapabilityId
import com.shivansh.settings.core.model.CapabilityState
import com.shivansh.settings.core.model.CapabilityStatus
import com.shivansh.settings.core.model.NotificationOverview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NotificationsScreenData(
    val overview: NotificationOverview,
    val appNotifCap: CapabilityStatus,
    val historyCap: CapabilityStatus,
    val lockScreenCap: CapabilityStatus,
)

class NotificationsViewModel(
    private val repository: NotificationRepository,
    private val capabilityEngine: CapabilityEngine,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<NotificationsScreenData>>(UiState.Loading)
    val uiState: StateFlow<UiState<NotificationsScreenData>> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching {
                NotificationsScreenData(
                    overview = repository.getOverview(),
                    appNotifCap = capabilityEngine.evaluate(CapabilityId.APP_NOTIFICATIONS_LIST),
                    historyCap = capabilityEngine.evaluate(CapabilityId.NOTIFICATION_HISTORY),
                    lockScreenCap = capabilityEngine.evaluate(CapabilityId.LOCK_SCREEN_NOTIFICATIONS),
                )
            }.onSuccess {
                _uiState.value = UiState.Success(it)
            }.onFailure {
                _uiState.value = UiState.Error(it.message ?: "Unable to read notification settings.")
            }
        }
    }

    fun toggleFocusProfile(id: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleFocusProfile(id, enabled)
            refresh()
        }
    }

    class Factory(
        private val repository: NotificationRepository,
        private val capabilityEngine: CapabilityEngine,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NotificationsViewModel(repository, capabilityEngine) as T
        }
    }
}

@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {
        viewModel.refresh()
    }

    SettingsScaffold(
        title = "Notifications & Focus",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        },
    ) {
        when (val current = state) {
            is UiState.Loading -> item { LoadingStateCard("Loading notification status...") }
            is UiState.Error -> item { ErrorStateCard(current.message, onRetry = viewModel::refresh) }
            is UiState.Success -> {
                val ov = current.data.overview

                if (current.data.appNotifCap.state == CapabilityState.PERMISSION_REQUIRED &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ) {
                    item {
                        CapabilityBanner(
                            status = current.data.appNotifCap,
                            actionLabel = "Allow",
                            onAction = {
                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                        )
                    }
                }

                item {
                    SettingsSectionHeader("System Controls")
                    SettingsGroupedCard {
                        SettingsInfoRow(
                            label = "Do Not Disturb",
                            value = ov.dndStatusLabel,
                            icon = Icons.Rounded.DoNotDisturbOn,
                            iconColor = SettingsColors.Purple,
                            onClick = {
                                SystemIntentLauncher.openNotificationPolicyAccessSettings(context)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Lock Screen Notifications",
                            subtitle = ov.lockScreenVisibilityLabel,
                            icon = Icons.Rounded.Lock,
                            iconColor = SettingsColors.Slate,
                            capabilityState = current.data.lockScreenCap.state,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_NOTIFICATION_ASSISTANT_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Notification History",
                            subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                "Open system notification history"
                            } else {
                                "Requires Android 11+"
                            },
                            icon = Icons.Rounded.History,
                            iconColor = SettingsColors.Blue,
                            capabilityState = current.data.historyCap.state,
                            onClick = {
                                SystemIntentLauncher.launchAction(
                                    context,
                                    "android.settings.NOTIFICATION_HISTORY",
                                )
                            },
                        )
                    }
                }

                item {
                    SettingsSectionHeader("Focus Profiles")
                    SettingsGroupedCard {
                        ov.focusProfiles.forEachIndexed { idx, profile ->
                            SettingsToggleRow(
                                title = profile.name,
                                subtitle = "${profile.scheduleSummary} • ${profile.description}",
                                checked = profile.isEnabled,
                                icon = Icons.Rounded.Notifications,
                                iconColor = SettingsColors.Indigo,
                                onCheckedChange = { enabled ->
                                    viewModel.toggleFocusProfile(profile.id, enabled)
                                },
                            )
                            if (idx < ov.focusProfiles.lastIndex) {
                                SettingsHairlineDivider()
                            }
                        }
                    }
                }

                item {
                    SettingsSectionHeader("App Notification Channels (${ov.apps.size})")
                    SettingsGroupedCard {
                        ov.apps.take(40).forEachIndexed { idx, app ->
                            SettingsNavigationRow(
                                title = app.appName,
                                subtitle = app.packageName,
                                value = "Channels",
                                icon = Icons.Rounded.Apps,
                                iconColor = if (app.isSystemApp) SettingsColors.Slate else SettingsColors.Red,
                                onClick = {
                                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                        putExtra(Settings.EXTRA_APP_PACKAGE, app.packageName)
                                    }
                                    SystemIntentLauncher.launchIntent(context, intent)
                                },
                            )
                            if (idx < minOf(ov.apps.size, 40) - 1) {
                                SettingsHairlineDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}
