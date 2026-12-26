package com.shivansh.settings.feature.connectivity

import android.Manifest
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Wifi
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
import com.shivansh.settings.core.common.Formatters
import com.shivansh.settings.core.common.SystemIntentLauncher
import com.shivansh.settings.core.common.UiState
import com.shivansh.settings.core.data.repository.ConnectivityRepository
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
import com.shivansh.settings.core.model.ConnectivityOverview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ConnectivityScreenData(
    val overview: ConnectivityOverview,
    val wifiToggleCap: CapabilityStatus,
    val bluetoothToggleCap: CapabilityStatus,
    val airplaneToggleCap: CapabilityStatus,
    val hotspotCap: CapabilityStatus,
)

class ConnectivityViewModel(
    private val repository: ConnectivityRepository,
    private val capabilityEngine: CapabilityEngine,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<ConnectivityScreenData>>(UiState.Loading)
    val uiState: StateFlow<UiState<ConnectivityScreenData>> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching {
                ConnectivityScreenData(
                    overview = repository.getOverview(),
                    wifiToggleCap = capabilityEngine.evaluate(CapabilityId.WIFI_TOGGLE),
                    bluetoothToggleCap = capabilityEngine.evaluate(CapabilityId.BLUETOOTH_TOGGLE),
                    airplaneToggleCap = capabilityEngine.evaluate(CapabilityId.AIRPLANE_MODE_TOGGLE),
                    hotspotCap = capabilityEngine.evaluate(CapabilityId.HOTSPOT_TETHERING),
                )
            }.onSuccess {
                _uiState.value = UiState.Success(it)
            }.onFailure {
                _uiState.value = UiState.Error(it.message ?: "Failed to read connectivity state.")
            }
        }
    }

    fun toggleWifiDirect(enabled: Boolean) {
        if (repository.setWifiEnabledPrivileged(enabled)) {
            refresh()
        }
    }

    fun toggleBluetoothLegacy(enabled: Boolean) {
        if (repository.setBluetoothEnabledLegacy(enabled)) {
            refresh()
        }
    }

    class Factory(
        private val repository: ConnectivityRepository,
        private val capabilityEngine: CapabilityEngine,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ConnectivityViewModel(repository, capabilityEngine) as T
        }
    }
}

@Composable
fun ConnectivityScreen(
    viewModel: ConnectivityViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.refresh()
    }

    SettingsScaffold(
        title = "Connectivity",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        },
    ) {
        when (val current = state) {
            is UiState.Loading -> item { LoadingStateCard("Inspecting network interfaces...") }
            is UiState.Error -> item { ErrorStateCard(current.message, onRetry = viewModel::refresh) }
            is UiState.Success -> {
                val data = current.data
                val ov = data.overview

                // Wi-Fi Section
                item {
                    SettingsSectionHeader("Wi-Fi")
                    SettingsGroupedCard {
                        if (data.wifiToggleCap.state == CapabilityState.AVAILABLE) {
                            SettingsToggleRow(
                                title = "Wi-Fi",
                                subtitle = if (ov.wifi.isEnabled) "Enabled" else "Disabled",
                                checked = ov.wifi.isEnabled,
                                icon = Icons.Rounded.Wifi,
                                iconColor = SettingsColors.Blue,
                                onCheckedChange = viewModel::toggleWifiDirect,
                            )
                        } else {
                            SettingsNavigationRow(
                                title = "Wi-Fi Panel",
                                subtitle = if (ov.wifi.isConnected) {
                                    "Connected${ov.wifi.ssid?.let { " to $it" } ?: ""}"
                                } else if (ov.wifi.isEnabled) {
                                    "On • Not connected"
                                } else {
                                    "Off"
                                },
                                value = if (ov.wifi.isEnabled) "On" else "Off",
                                icon = Icons.Rounded.Wifi,
                                iconColor = SettingsColors.Blue,
                                onClick = {
                                    SystemIntentLauncher.launchAction(context, Settings.Panel.ACTION_WIFI)
                                },
                            )
                        }
                        if (ov.wifi.isConnected) {
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow("Network Name (SSID)", ov.wifi.ssid ?: "Location permission needed")
                            ov.wifi.frequencyMhz?.let {
                                SettingsHairlineDivider(hasLeadingIcon = false)
                                SettingsInfoRow("Band", Formatters.formatFrequencyMhz(it))
                            }
                            ov.wifi.linkSpeedMbps?.let {
                                SettingsHairlineDivider(hasLeadingIcon = false)
                                SettingsInfoRow("Link Speed", "$it Mbps")
                            }
                            ov.wifi.rssiDbm?.let {
                                SettingsHairlineDivider(hasLeadingIcon = false)
                                SettingsInfoRow("Signal Strength", "$it dBm")
                            }
                            ov.wifi.ipAddress?.let {
                                SettingsHairlineDivider(hasLeadingIcon = false)
                                SettingsInfoRow("IPv4 Address", it)
                            }
                        }
                        if (ov.wifi.permissionMissing) {
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsNavigationRow(
                                title = "Grant Location Access for SSID",
                                subtitle = "Android requires Fine Location permission to read connected Wi-Fi SSID",
                                onClick = {
                                    permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION))
                                },
                            )
                        }
                    }
                }

                // Bluetooth Section
                item {
                    SettingsSectionHeader("Bluetooth")
                    SettingsGroupedCard {
                        if (data.bluetoothToggleCap.state == CapabilityState.AVAILABLE &&
                            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                        ) {
                            SettingsToggleRow(
                                title = "Bluetooth",
                                subtitle = ov.bluetooth.adapterName ?: if (ov.bluetooth.isEnabled) "On" else "Off",
                                checked = ov.bluetooth.isEnabled,
                                icon = Icons.Rounded.Bluetooth,
                                iconColor = SettingsColors.Indigo,
                                onCheckedChange = viewModel::toggleBluetoothLegacy,
                            )
                        } else {
                            SettingsNavigationRow(
                                title = "Bluetooth",
                                subtitle = ov.bluetooth.adapterName ?: "Open system Bluetooth settings",
                                value = if (!ov.bluetooth.isSupported) {
                                    "Unsupported"
                                } else if (ov.bluetooth.isEnabled) {
                                    "On"
                                } else {
                                    "Off"
                                },
                                icon = Icons.Rounded.Bluetooth,
                                iconColor = SettingsColors.Indigo,
                                onClick = {
                                    SystemIntentLauncher.launchAction(context, Settings.ACTION_BLUETOOTH_SETTINGS)
                                },
                            )
                        }
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "Paired Devices",
                            value = if (ov.bluetooth.permissionMissing) {
                                "Permission required"
                            } else {
                                "${ov.bluetooth.bondedDeviceCount}"
                            },
                            subtitle = ov.bluetooth.bondedDeviceNames.take(3).joinToString(", ").ifBlank { null },
                        )
                        if (ov.bluetooth.permissionMissing) {
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsNavigationRow(
                                title = "Grant Bluetooth Permission",
                                subtitle = "Allow reading paired device names and adapter details",
                                onClick = {
                                    val perm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        Manifest.permission.BLUETOOTH_CONNECT
                                    } else {
                                        Manifest.permission.BLUETOOTH
                                    }
                                    permissionLauncher.launch(arrayOf(perm))
                                },
                            )
                        }
                    }
                }

                // Mobile & SIM Section
                item {
                    SettingsSectionHeader("Mobile Network & SIM")
                    SettingsGroupedCard {
                        SettingsNavigationRow(
                            title = "Mobile Network",
                            subtitle = "${ov.mobile.networkOperatorName ?: "No carrier"} • ${ov.mobile.networkTypeLabel}",
                            value = ov.mobile.simStateLabel,
                            icon = Icons.Rounded.CellTower,
                            iconColor = SettingsColors.Green,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_NETWORK_OPERATOR_SETTINGS)
                            },
                        )
                        ov.mobile.isDataEnabled?.let { enabled ->
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow("Mobile Data", if (enabled) "Enabled" else "Disabled")
                        }
                        ov.mobile.simSlots.forEach { slot ->
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow(
                                label = "SIM ${slot.slotIndex} (${if (slot.isEmbedded) "eSIM" else "Physical"})",
                                value = slot.carrierName,
                                subtitle = "${slot.displayName} • ${slot.countryIso}",
                            )
                        }
                        if (ov.mobile.permissionMissing) {
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsNavigationRow(
                                title = "Grant Phone State Permission",
                                subtitle = "Required to read SIM slot details and cellular network type",
                                onClick = {
                                    permissionLauncher.launch(arrayOf(Manifest.permission.READ_PHONE_STATE))
                                },
                            )
                        }
                    }
                }

                // Airplane, Hotspot, VPN, Ethernet
                item {
                    SettingsSectionHeader("Radios, Tunnels & Tethering")
                    SettingsGroupedCard {
                        SettingsNavigationRow(
                            title = "Airplane Mode",
                            subtitle = "System-owned setting on standard Android",
                            value = if (ov.isAirplaneModeOn) "On" else "Off",
                            icon = Icons.Rounded.AirplanemodeActive,
                            iconColor = SettingsColors.Orange,
                            capabilityState = data.airplaneToggleCap.state,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_AIRPLANE_MODE_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Hotspot & Tethering",
                            subtitle = "Configure Wi-Fi hotspot and USB/Bluetooth tethering",
                            icon = Icons.Rounded.Router,
                            iconColor = SettingsColors.Teal,
                            capabilityState = data.hotspotCap.state,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_WIRELESS_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "VPN",
                            subtitle = ov.vpn.transportLabel ?: "Manage virtual private networks",
                            value = if (ov.vpn.isActive) "Connected" else "Off",
                            icon = Icons.Rounded.VpnKey,
                            iconColor = SettingsColors.Slate,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_VPN_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsInfoRow(
                            label = "Ethernet",
                            value = when {
                                !ov.ethernet.isSupported -> "Not supported"
                                ov.ethernet.isConnected -> ov.ethernet.ipAddress ?: "Connected"
                                else -> "Disconnected"
                            },
                            subtitle = ov.ethernet.interfaceName,
                            icon = Icons.Rounded.Lan,
                            iconColor = SettingsColors.Slate,
                        )
                    }
                }

                // Network Diagnostics
                item {
                    SettingsSectionHeader("Network Diagnostics")
                    SettingsGroupedCard {
                        SettingsInfoRow(
                            label = "Active Transport",
                            value = ov.diagnostics.activeTransport,
                            icon = Icons.Rounded.NetworkCheck,
                            iconColor = SettingsColors.Cyan,
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "Internet Validation",
                            value = when {
                                ov.diagnostics.hasValidatedInternet -> "Validated"
                                ov.diagnostics.hasInternetCapability -> "Unvalidated"
                                else -> "Offline"
                            },
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "Metered Connection",
                            value = if (ov.diagnostics.isMetered) "Yes" else "No",
                        )
                        if (ov.diagnostics.dnsServers.isNotEmpty()) {
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow(
                                label = "DNS Servers",
                                value = ov.diagnostics.dnsServers.joinToString(", "),
                            )
                        }
                        ov.diagnostics.gatewayAddress?.let { gw ->
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow("Default Gateway", gw)
                        }
                        ov.diagnostics.linkDownstreamKbps?.let { down ->
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow("Estimated Downstream", "$down kbps")
                        }
                    }
                }

                if (data.wifiToggleCap.state != CapabilityState.AVAILABLE) {
                    item {
                        CapabilityBanner(
                            status = data.wifiToggleCap,
                            actionLabel = "Open Panel",
                            onAction = {
                                SystemIntentLauncher.launchAction(context, Settings.Panel.ACTION_WIFI)
                            },
                        )
                    }
                }
            }
        }
    }
}
