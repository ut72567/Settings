package com.shivansh.settings.feature.battery

import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shivansh.settings.core.capabilities.CapabilityEngine
import com.shivansh.settings.core.common.SystemIntentLauncher
import com.shivansh.settings.core.common.UiState
import com.shivansh.settings.core.data.repository.BatteryRepository
import com.shivansh.settings.core.designsystem.CapabilityBanner
import com.shivansh.settings.core.designsystem.EmptyStateCard
import com.shivansh.settings.core.designsystem.ErrorStateCard
import com.shivansh.settings.core.designsystem.LoadingStateCard
import com.shivansh.settings.core.designsystem.LocalSettingsExtendedColors
import com.shivansh.settings.core.designsystem.SettingsColors
import com.shivansh.settings.core.designsystem.SettingsGroupedCard
import com.shivansh.settings.core.designsystem.SettingsHairlineDivider
import com.shivansh.settings.core.designsystem.SettingsInfoRow
import com.shivansh.settings.core.designsystem.SettingsNavigationRow
import com.shivansh.settings.core.designsystem.SettingsScaffold
import com.shivansh.settings.core.designsystem.SettingsSectionHeader
import com.shivansh.settings.core.model.AppBatteryUsageItem
import com.shivansh.settings.core.model.BatteryInfo
import com.shivansh.settings.core.model.CapabilityId
import com.shivansh.settings.core.model.CapabilityState
import com.shivansh.settings.core.model.CapabilityStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BatteryScreenData(
    val info: BatteryInfo,
    val appUsage: List<AppBatteryUsageItem>,
    val usageCap: CapabilityStatus,
    val saverCap: CapabilityStatus,
)

class BatteryViewModel(
    private val repository: BatteryRepository,
    private val capabilityEngine: CapabilityEngine,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<BatteryScreenData>>(UiState.Loading)
    val uiState: StateFlow<UiState<BatteryScreenData>> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching {
                BatteryScreenData(
                    info = repository.getBatteryInfo(),
                    appUsage = repository.getAppUsageEstimates(),
                    usageCap = capabilityEngine.evaluate(CapabilityId.APP_BATTERY_USAGE),
                    saverCap = capabilityEngine.evaluate(CapabilityId.BATTERY_SAVER),
                )
            }.onSuccess {
                _uiState.value = UiState.Success(it)
            }.onFailure {
                _uiState.value = UiState.Error(it.message ?: "Unable to read battery telemetry.")
            }
        }
    }

    class Factory(
        private val repository: BatteryRepository,
        private val capabilityEngine: CapabilityEngine,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BatteryViewModel(repository, capabilityEngine) as T
        }
    }
}

@Composable
fun BatteryScreen(
    viewModel: BatteryViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val ext = LocalSettingsExtendedColors.current

    SettingsScaffold(
        title = "Battery",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        },
    ) {
        when (val current = state) {
            is UiState.Loading -> item { LoadingStateCard("Reading battery status...") }
            is UiState.Error -> item { ErrorStateCard(current.message, onRetry = viewModel::refresh) }
            is UiState.Success -> {
                val info = current.data.info

                item {
                    SettingsGroupedCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${info.levelPercent}%",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "${info.statusLabel} • ${info.chargingSourceLabel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.secondaryLabel,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (info.levelPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(),
                                color = if (info.isPowerSaveMode) SettingsColors.Orange else SettingsColors.Green,
                            )
                        }
                    }
                }

                item {
                    SettingsSectionHeader("Battery Telemetry")
                    SettingsGroupedCard {
                        SettingsNavigationRow(
                            title = "Battery Saver",
                            subtitle = "System-managed low power mode",
                            value = if (info.isPowerSaveMode) "Active" else "Off",
                            icon = Icons.Rounded.BatterySaver,
                            iconColor = SettingsColors.Orange,
                            capabilityState = current.data.saverCap.state,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_BATTERY_SAVER_SETTINGS)
                            },
                        )
                        info.healthLabel?.let { health ->
                            SettingsHairlineDivider()
                            SettingsInfoRow(
                                label = "Reported Health",
                                value = health,
                                icon = Icons.Rounded.BatteryChargingFull,
                                iconColor = SettingsColors.Green,
                            )
                        }
                        info.temperatureCelsius?.let { temp ->
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow("Temperature", String.format("%.1f °C", temp))
                        }
                        info.voltageMillivolts?.let { mv ->
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow("Voltage", "$mv mV")
                        }
                        info.technology?.let { tech ->
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow("Technology", tech)
                        }
                    }
                }

                item {
                    SettingsSectionHeader("App Activity (Last 24h)")
                    if (current.data.usageCap.state != CapabilityState.AVAILABLE) {
                        CapabilityBanner(
                            status = current.data.usageCap,
                            actionLabel = "Grant Access",
                            onAction = { SystemIntentLauncher.openUsageAccessSettings(context) },
                        )
                    } else if (current.data.appUsage.isEmpty()) {
                        EmptyStateCard(
                            title = "No Usage Data",
                            message = "No significant foreground app usage recorded in the past 24 hours.",
                        )
                    } else {
                        SettingsGroupedCard {
                            current.data.appUsage.forEachIndexed { idx, item ->
                                SettingsInfoRow(
                                    label = item.appName,
                                    value = "${item.foregroundTimeMinutes} min",
                                    subtitle = item.packageName,
                                    onClick = {
                                        SystemIntentLauncher.openAppSystemSettings(context, item.packageName)
                                    },
                                )
                                if (idx < current.data.appUsage.lastIndex) {
                                    SettingsHairlineDivider(hasLeadingIcon = false)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
