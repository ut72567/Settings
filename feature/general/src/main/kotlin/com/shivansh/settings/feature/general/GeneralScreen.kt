package com.shivansh.settings.feature.general

import android.os.Build
import android.provider.Settings
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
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
import com.shivansh.settings.core.data.repository.GeneralRepository
import com.shivansh.settings.core.designsystem.ErrorStateCard
import com.shivansh.settings.core.designsystem.LoadingStateCard
import com.shivansh.settings.core.designsystem.SettingsCategoryHeroCard
import com.shivansh.settings.core.designsystem.SettingsConfirmationDialog
import com.shivansh.settings.core.designsystem.SettingsGroupedCard
import com.shivansh.settings.core.designsystem.SettingsHairlineDivider
import com.shivansh.settings.core.designsystem.SettingsInfoRow
import com.shivansh.settings.core.designsystem.SettingsNavigationRow
import com.shivansh.settings.core.designsystem.SettingsScaffold
import com.shivansh.settings.core.designsystem.SettingsSectionHeader
import com.shivansh.settings.core.model.DeveloperInfo
import com.shivansh.settings.core.model.GeneralOverview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GeneralViewModel(
    private val repository: GeneralRepository,
) : ViewModel() {

    private val _generalState = MutableStateFlow<UiState<GeneralOverview>>(UiState.Loading)
    val generalState: StateFlow<UiState<GeneralOverview>> = _generalState.asStateFlow()

    private val _developerState = MutableStateFlow<UiState<DeveloperInfo>>(UiState.Loading)
    val developerState: StateFlow<UiState<DeveloperInfo>> = _developerState.asStateFlow()

    init {
        refreshGeneral()
        refreshDeveloper()
    }

    fun refreshGeneral() {
        viewModelScope.launch {
            _generalState.value = UiState.Loading
            runCatching { repository.getGeneralOverview() }
                .onSuccess { _generalState.value = UiState.Success(it) }
                .onFailure { _generalState.value = UiState.Error(it.message ?: "Unable to read general settings.") }
        }
    }

    fun refreshDeveloper() {
        viewModelScope.launch {
            _developerState.value = UiState.Loading
            runCatching { repository.getDeveloperInfo() }
                .onSuccess { _developerState.value = UiState.Success(it) }
                .onFailure { _developerState.value = UiState.Error(it.message ?: "Unable to read developer info.") }
        }
    }

    class Factory(
        private val repository: GeneralRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GeneralViewModel(repository) as T
        }
    }
}

@Composable
fun GeneralScreen(
    viewModel: GeneralViewModel,
    onBack: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenDeveloper: () -> Unit,
) {
    val state by viewModel.generalState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showResetConfirm by remember { mutableStateOf(false) }

    if (showResetConfirm) {
        SettingsConfirmationDialog(
            title = "Open System Reset Options?",
            message = "This will open Android's system reset settings. No data is modified or deleted by this app.",
            confirmLabel = "Open Reset Screen",
            onConfirm = {
                showResetConfirm = false
                SystemIntentLauncher.launchAction(context, Settings.ACTION_PRIVACY_SETTINGS)
            },
            onDismiss = { showResetConfirm = false },
        )
    }

    SettingsScaffold(
        title = "General",
        onBack = onBack,
        showLargeTitle = false,
        showCompactTitleImmediately = false,
        actions = {
            IconButton(onClick = viewModel::refreshGeneral) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        },
    ) {
        item {
            SettingsCategoryHeroCard(
                icon = Icons.Rounded.Settings,
                title = "General",
                description = "Manage your overall setup and preferences, including software info, language, date and time, defaults, and developer options.",
            )
        }
        when (val current = state) {
            is UiState.Loading -> item { LoadingStateCard("Loading system preferences...") }
            is UiState.Error -> item { ErrorStateCard(current.message, onRetry = viewModel::refreshGeneral) }
            is UiState.Success -> {
                val ov = current.data

                item {
                    SettingsGroupedCard {
                        SettingsNavigationRow(
                            title = "About",
                            icon = Icons.Rounded.Info,
                            neutralIcon = true,
                            onClick = onOpenAbout,
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "System Update",
                            value = "Android ${Build.VERSION.RELEASE}",
                            icon = Icons.Rounded.SystemUpdate,
                            neutralIcon = true,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, "android.settings.SYSTEM_UPDATE_SETTINGS")
                            },
                        )
                    }
                }

                item {
                    SettingsGroupedCard {
                        SettingsNavigationRow(
                            title = "Language & Region",
                            value = ov.currentLanguageTag,
                            icon = Icons.Rounded.Language,
                            neutralIcon = true,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_LOCALE_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Date & Time",
                            value = ov.timeZoneId,
                            icon = Icons.Rounded.Schedule,
                            neutralIcon = true,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_DATE_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Keyboards",
                            value = "${ov.keyboards.count { it.isEnabled }} active",
                            icon = Icons.Rounded.Keyboard,
                            neutralIcon = true,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_INPUT_METHOD_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Navigation & Gestures",
                            value = ov.navigationModeLabel,
                            icon = Icons.Rounded.Gesture,
                            neutralIcon = true,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_DISPLAY_SETTINGS)
                            },
                        )
                    }
                }

                item {
                    SettingsGroupedCard {
                        ov.defaultApps.forEachIndexed { idx, entry ->
                            SettingsNavigationRow(
                                title = entry.roleLabel,
                                value = entry.currentHandlerLabel,
                                icon = Icons.Rounded.Apps,
                                neutralIcon = true,
                                onClick = {
                                    SystemIntentLauncher.launchAction(context, entry.actionIntentName)
                                },
                            )
                            if (idx < ov.defaultApps.lastIndex) {
                                SettingsHairlineDivider()
                            }
                        }
                    }
                }

                item {
                    SettingsGroupedCard {
                        SettingsNavigationRow(
                            title = "Backup",
                            icon = Icons.Rounded.Backup,
                            neutralIcon = true,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_PRIVACY_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Reset Options",
                            icon = Icons.Rounded.RestartAlt,
                            destructive = true,
                            onClick = { showResetConfirm = true },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Developer Options",
                            value = if (ov.isDeveloperOptionsEnabled) "Enabled" else "Off",
                            icon = Icons.Rounded.Code,
                            neutralIcon = true,
                            onClick = onOpenDeveloper,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeveloperOptionsScreen(
    viewModel: GeneralViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.developerState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    SettingsScaffold(
        title = "Developer Options",
        onBack = onBack,
        showLargeTitle = false,
        actions = {
            IconButton(onClick = viewModel::refreshDeveloper) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        },
    ) {
        when (val current = state) {
            is UiState.Loading -> item { LoadingStateCard("Reading developer telemetry...") }
            is UiState.Error -> item { ErrorStateCard(current.message, onRetry = viewModel::refreshDeveloper) }
            is UiState.Success -> {
                val dev = current.data

                item {
                    SettingsSectionHeader("Debugging Status (Read-Only)")
                    SettingsGroupedCard {
                        SettingsInfoRow(
                            label = "Developer Options",
                            value = if (dev.isDeveloperOptionsEnabled) "Enabled" else "Disabled",
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "USB Debugging (ADB)",
                            value = if (dev.isUsbDebuggingEnabled) "Enabled" else "Disabled",
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "Wireless Debugging",
                            value = when {
                                !dev.isWirelessDebuggingSupported -> "Requires Android 11+"
                                dev.isWirelessDebuggingEnabled == true -> "Enabled"
                                dev.isWirelessDebuggingEnabled == false -> "Disabled"
                                else -> "System managed"
                            },
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsNavigationRow(
                            title = "Open System Developer Options",
                            subtitle = "Configure debugging, USB configuration, and bug reports safely",
                            onClick = {
                                SystemIntentLauncher.launchAction(
                                    context,
                                    Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
                                )
                            },
                        )
                    }
                }

                item {
                    SettingsSectionHeader("Animation Scales")
                    SettingsGroupedCard {
                        SettingsInfoRow("Window Animation Scale", dev.windowAnimationScale?.let { "${it}x" } ?: "System")
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Transition Animation Scale", dev.transitionAnimationScale?.let { "${it}x" } ?: "System")
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Animator Duration Scale", dev.animatorDurationScale?.let { "${it}x" } ?: "System")
                    }
                }

                item {
                    SettingsSectionHeader("Build, Graphics & Processes")
                    SettingsGroupedCard {
                        SettingsInfoRow("Build Type / Tags", "${dev.buildType} / ${dev.buildTags}")
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Supported ABIs", dev.abis.joinToString(", "))
                        dev.openGlVersion?.let { gl ->
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow("OpenGL ES Version", gl)
                        }
                        dev.runningProcessCount?.let { count ->
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow("Visible Process Count", count.toString())
                        }
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Build Fingerprint", dev.buildFingerprint)
                    }
                }
            }
        }
    }
}
