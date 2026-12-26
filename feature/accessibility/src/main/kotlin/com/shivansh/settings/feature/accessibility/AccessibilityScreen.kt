package com.shivansh.settings.feature.accessibility

import android.provider.Settings
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shivansh.settings.core.common.Formatters
import com.shivansh.settings.core.common.SystemIntentLauncher
import com.shivansh.settings.core.common.UiState
import com.shivansh.settings.core.data.repository.AccessibilityRepository
import com.shivansh.settings.core.designsystem.EmptyStateCard
import com.shivansh.settings.core.designsystem.ErrorStateCard
import com.shivansh.settings.core.designsystem.LoadingStateCard
import com.shivansh.settings.core.designsystem.SettingsColors
import com.shivansh.settings.core.designsystem.SettingsGroupedCard
import com.shivansh.settings.core.designsystem.SettingsHairlineDivider
import com.shivansh.settings.core.designsystem.SettingsInfoRow
import com.shivansh.settings.core.designsystem.SettingsNavigationRow
import com.shivansh.settings.core.designsystem.SettingsScaffold
import com.shivansh.settings.core.designsystem.SettingsSectionHeader
import com.shivansh.settings.core.model.AccessibilityOverview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AccessibilityViewModel(
    private val repository: AccessibilityRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<AccessibilityOverview>>(UiState.Loading)
    val uiState: StateFlow<UiState<AccessibilityOverview>> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching { repository.getOverview() }
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onFailure { _uiState.value = UiState.Error(it.message ?: "Unable to read accessibility state.") }
        }
    }

    class Factory(
        private val repository: AccessibilityRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AccessibilityViewModel(repository) as T
        }
    }
}

@Composable
fun AccessibilityScreen(
    viewModel: AccessibilityViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    SettingsScaffold(
        title = "Accessibility",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        },
    ) {
        when (val current = state) {
            is UiState.Loading -> item { LoadingStateCard("Inspecting accessibility services...") }
            is UiState.Error -> item { ErrorStateCard(current.message, onRetry = viewModel::refresh) }
            is UiState.Success -> {
                val ov = current.data

                item {
                    SettingsSectionHeader("Vision & Display")
                    SettingsGroupedCard {
                        SettingsNavigationRow(
                            title = "TalkBack & Screen Reader",
                            subtitle = "Touch exploration and spoken feedback",
                            value = if (ov.isTouchExplorationEnabled) "Active" else "Off",
                            icon = Icons.Rounded.RecordVoiceOver,
                            iconColor = SettingsColors.Blue,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Font & Display Scaling",
                            subtitle = "Density ${ov.densityDpi} dpi",
                            value = Formatters.formatFontScale(ov.fontScale),
                            icon = Icons.Rounded.FormatSize,
                            iconColor = SettingsColors.Indigo,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_DISPLAY_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Magnification",
                            value = ov.isMagnificationEnabled?.let { if (it) "On" else "Off" } ?: "System",
                            icon = Icons.Rounded.ZoomIn,
                            iconColor = SettingsColors.Teal,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Color Correction & Inversion",
                            subtitle = "Correction: ${ov.isColorCorrectionEnabled?.let { if (it) "On" else "Off" } ?: "System"} • Inversion: ${ov.isColorInversionEnabled?.let { if (it) "On" else "Off" } ?: "System"}",
                            icon = Icons.Rounded.Palette,
                            iconColor = SettingsColors.Purple,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            },
                        )
                    }
                }

                item {
                    SettingsSectionHeader("Hearing & Interaction")
                    SettingsGroupedCard {
                        SettingsNavigationRow(
                            title = "Captions",
                            value = if (ov.isCaptionsEnabled) "On" else "Off",
                            icon = Icons.Rounded.ClosedCaption,
                            iconColor = SettingsColors.Orange,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_CAPTIONING_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Hearing Accessibility",
                            subtitle = "Mono audio, balance, and hearing aids",
                            icon = Icons.Rounded.Hearing,
                            iconColor = SettingsColors.Pink,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Interaction Controls",
                            subtitle = "Timing, switch access, and physical controls",
                            icon = Icons.Rounded.TouchApp,
                            iconColor = SettingsColors.Green,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            },
                        )
                    }
                }

                item {
                    SettingsSectionHeader("Installed Accessibility Services (${ov.services.size})")
                    if (ov.services.isEmpty()) {
                        EmptyStateCard(
                            title = "No Accessibility Services Installed",
                            message = "Accessibility services can only be enabled by explicit user action in Android Accessibility Settings.",
                        )
                    } else {
                        SettingsGroupedCard {
                            ov.services.forEachIndexed { idx, svc ->
                                SettingsInfoRow(
                                    label = svc.label,
                                    value = if (svc.isEnabled) "Enabled" else "Off",
                                    subtitle = svc.packageName,
                                    icon = Icons.Rounded.AccessibilityNew,
                                    iconColor = if (svc.isEnabled) SettingsColors.Green else SettingsColors.Slate,
                                    onClick = {
                                        SystemIntentLauncher.launchAction(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                    },
                                )
                                if (idx < ov.services.lastIndex) {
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
