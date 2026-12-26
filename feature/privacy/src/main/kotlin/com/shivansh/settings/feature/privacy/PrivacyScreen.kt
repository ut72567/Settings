package com.shivansh.settings.feature.privacy

import android.os.Build
import android.provider.Settings
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shivansh.settings.core.common.SystemIntentLauncher
import com.shivansh.settings.core.common.UiState
import com.shivansh.settings.core.data.repository.PrivacySecurityRepository
import com.shivansh.settings.core.designsystem.ErrorStateCard
import com.shivansh.settings.core.designsystem.LoadingStateCard
import com.shivansh.settings.core.designsystem.SettingsColors
import com.shivansh.settings.core.designsystem.SettingsGroupedCard
import com.shivansh.settings.core.designsystem.SettingsHairlineDivider
import com.shivansh.settings.core.designsystem.SettingsInfoRow
import com.shivansh.settings.core.designsystem.SettingsNavigationRow
import com.shivansh.settings.core.designsystem.SettingsScaffold
import com.shivansh.settings.core.designsystem.SettingsSectionHeader
import com.shivansh.settings.core.model.PermissionCategorySummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PrivacyScreenData(
    val categories: List<PermissionCategorySummary>,
    val specialAccess: Map<String, Boolean>,
)

class PrivacyViewModel(
    private val repository: PrivacySecurityRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<PrivacyScreenData>>(UiState.Loading)
    val uiState: StateFlow<UiState<PrivacyScreenData>> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching {
                PrivacyScreenData(
                    categories = repository.getPermissionCategories(),
                    specialAccess = repository.getSpecialAccessSummary(),
                )
            }.onSuccess {
                _uiState.value = UiState.Success(it)
            }.onFailure {
                _uiState.value = UiState.Error(it.message ?: "Unable to inspect privacy permissions.")
            }
        }
    }

    class Factory(
        private val repository: PrivacySecurityRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PrivacyViewModel(repository) as T
        }
    }
}

@Composable
fun PrivacyScreen(
    viewModel: PrivacyViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var expandedCategoryId by remember { mutableStateOf<String?>(null) }

    SettingsScaffold(
        title = "Privacy",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        },
    ) {
        when (val current = state) {
            is UiState.Loading -> item { LoadingStateCard("Auditing app permissions...") }
            is UiState.Error -> item { ErrorStateCard(current.message, onRetry = viewModel::refresh) }
            is UiState.Success -> {
                val data = current.data

                item {
                    SettingsSectionHeader("System Privacy")
                    SettingsGroupedCard {
                        SettingsNavigationRow(
                            title = "Privacy Dashboard",
                            subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                "Inspect recent camera, mic, and location access timeline"
                            } else {
                                "Open system privacy controls"
                            },
                            icon = Icons.Rounded.PrivacyTip,
                            iconColor = SettingsColors.Cyan,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_PRIVACY_SETTINGS)
                            },
                        )
                    }
                }

                item {
                    SettingsSectionHeader("Permission Audit (User Apps)")
                    SettingsGroupedCard {
                        data.categories.forEachIndexed { idx, cat ->
                            val icon = when (cat.id) {
                                "camera" -> Icons.Rounded.CameraAlt
                                "microphone" -> Icons.Rounded.Mic
                                "location" -> Icons.Rounded.LocationOn
                                "contacts" -> Icons.Rounded.Contacts
                                "storage" -> Icons.Rounded.Folder
                                else -> Icons.Rounded.Notifications
                            }
                            SettingsNavigationRow(
                                title = cat.title,
                                subtitle = "${cat.grantedAppCount} granted out of ${cat.totalRequestingAppCount} requesting apps",
                                value = "${cat.grantedAppCount}/${cat.totalRequestingAppCount}",
                                icon = icon,
                                iconColor = SettingsColors.Blue,
                                onClick = {
                                    expandedCategoryId = if (expandedCategoryId == cat.id) null else cat.id
                                },
                            )
                            if (expandedCategoryId == cat.id && cat.apps.isNotEmpty()) {
                                cat.apps.take(15).forEach { app ->
                                    SettingsHairlineDivider(hasLeadingIcon = false)
                                    SettingsInfoRow(
                                        label = app.appName,
                                        value = if (app.isGranted) "Allowed" else "Denied",
                                        subtitle = app.packageName,
                                        onClick = {
                                            SystemIntentLauncher.openAppSystemSettings(context, app.packageName)
                                        },
                                    )
                                }
                            }
                            if (idx < data.categories.lastIndex) {
                                SettingsHairlineDivider()
                            }
                        }
                    }
                }

                item {
                    SettingsSectionHeader("Special App Access (This App)")
                    SettingsGroupedCard {
                        val entries = data.specialAccess.entries.toList()
                        entries.forEachIndexed { idx, (label, granted) ->
                            SettingsNavigationRow(
                                title = label,
                                value = if (granted) "Granted" else "Not granted",
                                icon = Icons.Rounded.AdminPanelSettings,
                                iconColor = if (granted) SettingsColors.Green else SettingsColors.Orange,
                                onClick = {
                                    when (label) {
                                        "Modify System Settings" ->
                                            SystemIntentLauncher.openWriteSettingsScreen(context)
                                        "Usage Access" ->
                                            SystemIntentLauncher.openUsageAccessSettings(context)
                                        "Do Not Disturb Access" ->
                                            SystemIntentLauncher.openNotificationPolicyAccessSettings(context)
                                        "Notification Listener" ->
                                            SystemIntentLauncher.launchAction(
                                                context,
                                                Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,
                                            )
                                        else ->
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                                SystemIntentLauncher.launchAction(
                                                    context,
                                                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                                    packageUri = true,
                                                )
                                            }
                                    }
                                },
                            )
                            if (idx < entries.lastIndex) {
                                SettingsHairlineDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}
