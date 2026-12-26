package com.shivansh.settings.feature.storage

import android.os.storage.StorageManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shivansh.settings.core.capabilities.CapabilityEngine
import com.shivansh.settings.core.common.Formatters
import com.shivansh.settings.core.common.SystemIntentLauncher
import com.shivansh.settings.core.common.UiState
import com.shivansh.settings.core.data.repository.StorageRepository
import com.shivansh.settings.core.designsystem.CapabilityBanner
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
import com.shivansh.settings.core.designsystem.SettingsSectionHeader
import com.shivansh.settings.core.model.CapabilityId
import com.shivansh.settings.core.model.CapabilityState
import com.shivansh.settings.core.model.CapabilityStatus
import com.shivansh.settings.core.model.CleanupRecommendation
import com.shivansh.settings.core.model.StorageOverview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StorageScreenData(
    val overview: StorageOverview,
    val categoriesCap: CapabilityStatus,
)

class StorageViewModel(
    private val repository: StorageRepository,
    private val capabilityEngine: CapabilityEngine,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<StorageScreenData>>(UiState.Loading)
    val uiState: StateFlow<UiState<StorageScreenData>> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching {
                StorageScreenData(
                    overview = repository.getStorageOverview(),
                    categoriesCap = capabilityEngine.evaluate(CapabilityId.STORAGE_CATEGORIES),
                )
            }.onSuccess {
                _uiState.value = UiState.Success(it)
            }.onFailure {
                _uiState.value = UiState.Error(it.message ?: "Unable to read storage volumes.")
            }
        }
    }

    class Factory(
        private val repository: StorageRepository,
        private val capabilityEngine: CapabilityEngine,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StorageViewModel(repository, capabilityEngine) as T
        }
    }
}

@Composable
fun StorageScreen(
    viewModel: StorageViewModel,
    onBack: () -> Unit,
    onOpenApplications: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val ext = LocalSettingsExtendedColors.current
    var pendingRecommendation by remember { mutableStateOf<CleanupRecommendation?>(null) }

    pendingRecommendation?.let { rec ->
        SettingsConfirmationDialog(
            title = rec.title,
            message = "${rec.description}\n\nNo files will be deleted automatically.",
            confirmLabel = rec.actionLabel,
            onConfirm = {
                pendingRecommendation = null
                if (rec.id == "low_space_apps") {
                    onOpenApplications()
                } else {
                    SystemIntentLauncher.launchAction(context, StorageManager.ACTION_MANAGE_STORAGE)
                }
            },
            onDismiss = { pendingRecommendation = null },
        )
    }

    SettingsScaffold(
        title = "Storage",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        },
    ) {
        when (val current = state) {
            is UiState.Loading -> item { LoadingStateCard("Inspecting storage volumes...") }
            is UiState.Error -> item { ErrorStateCard(current.message, onRetry = viewModel::refresh) }
            is UiState.Success -> {
                val ov = current.data.overview

                item {
                    SettingsSectionHeader("Volumes")
                    SettingsGroupedCard {
                        ov.volumes.forEachIndexed { idx, vol ->
                            val ratio = if (vol.totalBytes > 0) {
                                (vol.usedBytes.toFloat() / vol.totalBytes.toFloat()).coerceIn(0f, 1f)
                            } else {
                                0f
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(text = vol.label, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${Formatters.formatBytes(vol.usedBytes)} / ${Formatters.formatBytes(vol.totalBytes)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.secondaryLabel,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = SettingsColors.Orange,
                                )
                                Text(
                                    text = "${Formatters.formatBytes(vol.freeBytes)} available",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.secondaryLabel,
                                )
                            }
                            if (idx < ov.volumes.lastIndex) {
                                SettingsHairlineDivider(hasLeadingIcon = false)
                            }
                        }
                    }
                }

                item {
                    SettingsSectionHeader("Storage Categories")
                    if (current.data.categoriesCap.state != CapabilityState.AVAILABLE) {
                        CapabilityBanner(
                            status = current.data.categoriesCap,
                            actionLabel = "Grant Access",
                            onAction = { SystemIntentLauncher.openUsageAccessSettings(context) },
                        )
                    } else if (ov.breakdown != null) {
                        val b = ov.breakdown!!
                        SettingsGroupedCard {
                            SettingsInfoRow(
                                label = "Applications",
                                value = Formatters.formatBytes(b.appsBytes),
                                icon = Icons.Rounded.Storage,
                                iconColor = SettingsColors.Blue,
                            )
                            SettingsHairlineDivider()
                            SettingsInfoRow(
                                label = "Media & Shared Files",
                                value = Formatters.formatBytes(b.mediaAndOtherBytes),
                                icon = Icons.Rounded.SdStorage,
                                iconColor = SettingsColors.Purple,
                            )
                            SettingsHairlineDivider()
                            SettingsInfoRow("System & Other", Formatters.formatBytes(b.systemAndOsBytes))
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow("Free Space", Formatters.formatBytes(b.availableBytes))
                        }
                    }
                }

                item {
                    SettingsSectionHeader("Cleanup Advisor")
                    SettingsGroupedCard {
                        ov.recommendations.forEachIndexed { idx, rec ->
                            SettingsNavigationRow(
                                title = rec.title,
                                subtitle = rec.description,
                                icon = Icons.Rounded.CleaningServices,
                                iconColor = SettingsColors.Green,
                                onClick = { pendingRecommendation = rec },
                            )
                            if (idx < ov.recommendations.lastIndex) {
                                SettingsHairlineDivider()
                            }
                        }
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "System Storage Settings",
                            subtitle = "Open Android internal storage details",
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
                            },
                        )
                    }
                }
            }
        }
    }
}
