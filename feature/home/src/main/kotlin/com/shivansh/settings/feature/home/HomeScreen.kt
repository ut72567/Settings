package com.shivansh.settings.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shivansh.settings.core.common.Formatters
import com.shivansh.settings.core.data.repository.BatteryRepository
import com.shivansh.settings.core.data.repository.ConnectivityRepository
import com.shivansh.settings.core.data.repository.DeviceInfoRepository
import com.shivansh.settings.core.data.repository.DisplayRepository
import com.shivansh.settings.core.data.repository.StorageRepository
import com.shivansh.settings.core.designsystem.LocalSettingsExtendedColors
import com.shivansh.settings.core.designsystem.SettingsColors
import com.shivansh.settings.core.designsystem.SettingsGroupedCard
import com.shivansh.settings.core.designsystem.SettingsHairlineDivider
import com.shivansh.settings.core.designsystem.SettingsNavigationRow
import com.shivansh.settings.core.designsystem.SettingsRadii
import com.shivansh.settings.core.designsystem.SettingsScaffold
import com.shivansh.settings.core.designsystem.SettingsSearchBar
import com.shivansh.settings.core.designsystem.SettingsSectionFooter
import com.shivansh.settings.core.designsystem.SettingsSectionHeader
import com.shivansh.settings.core.model.SettingsCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val deviceDisplayName: String = "Android Device",
    val deviceOsSummary: String = "",
    val isCustomProfileActive: Boolean = false,
    val connectivitySummary: String = "Wi-Fi, Bluetooth, SIM",
    val displaySummary: String = "Theme & brightness",
    val batterySummary: String = "Checking...",
    val storageSummary: String = "Checking...",
)

class HomeViewModel(
    private val deviceInfoRepository: DeviceInfoRepository,
    private val connectivityRepository: ConnectivityRepository,
    private val displayRepository: DisplayRepository,
    private val batteryRepository: BatteryRepository,
    private val storageRepository: StorageRepository,
) : ViewModel() {

    private val summariesFlow = MutableStateFlow(HomeSummaries())

    val uiState: StateFlow<HomeUiState> = combine(
        deviceInfoRepository.observeAboutPresentation(),
        summariesFlow,
    ) { about, summaries ->
        HomeUiState(
            deviceDisplayName = about.displayDeviceName,
            deviceOsSummary = "${about.displayModelName} • ${about.displayOsLabel}",
            isCustomProfileActive = about.isCustomProfileActive,
            connectivitySummary = summaries.connectivity,
            displaySummary = summaries.display,
            batterySummary = summaries.battery,
            storageSummary = summaries.storage,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val conn = runCatching { connectivityRepository.getOverview() }.getOrNull()
            val disp = runCatching { displayRepository.getDisplayInfo() }.getOrNull()
            val batt = runCatching { batteryRepository.getBatteryInfo() }.getOrNull()
            val stor = runCatching { storageRepository.getStorageOverview() }.getOrNull()

            val connSummary = when {
                conn == null -> "Wi-Fi, Bluetooth, Mobile"
                conn.isAirplaneModeOn -> "Airplane Mode On"
                conn.wifi.isConnected && !conn.wifi.ssid.isNullOrBlank() -> "Wi-Fi: ${conn.wifi.ssid}"
                conn.wifi.isEnabled -> "Wi-Fi On"
                else -> "Wi-Fi Off"
            }

            val dispSummary = disp?.themeMode?.label ?: "Theme & brightness"
            val battSummary = if (batt != null) {
                if (batt.isCharging) "${batt.levelPercent}% • Charging" else "${batt.levelPercent}%"
            } else {
                "Battery & usage"
            }
            val primaryVol = stor?.volumes?.firstOrNull()
            val storSummary = if (primaryVol != null) {
                "${Formatters.formatBytes(primaryVol.freeBytes)} free"
            } else {
                "Storage & cleanup"
            }

            summariesFlow.value = HomeSummaries(
                connectivity = connSummary,
                display = dispSummary,
                battery = battSummary,
                storage = storSummary,
            )
        }
    }

    private data class HomeSummaries(
        val connectivity: String = "Wi-Fi, Bluetooth, SIM",
        val display: String = "Theme & brightness",
        val battery: String = "Checking...",
        val storage: String = "Checking...",
    )

    class Factory(
        private val deviceInfoRepository: DeviceInfoRepository,
        private val connectivityRepository: ConnectivityRepository,
        private val displayRepository: DisplayRepository,
        private val batteryRepository: BatteryRepository,
        private val storageRepository: StorageRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(
                deviceInfoRepository,
                connectivityRepository,
                displayRepository,
                batteryRepository,
                storageRepository,
            ) as T
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onSearchClick: () -> Unit,
    onCategoryClick: (SettingsCategory) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = LocalSettingsExtendedColors.current

    SettingsScaffold(title = "Settings") {
        item {
            SettingsSearchBar(
                query = "",
                placeholder = "Search settings, permissions, or device info",
                onQueryChange = {},
                onClick = onSearchClick,
                readOnly = true,
            )
        }

        item {
            SettingsGroupedCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCategoryClick(SettingsCategory.ABOUT) }
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(ext.accentTonalContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = "About Device",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = state.deviceDisplayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (state.isCustomProfileActive) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(SettingsRadii.Pill))
                                        .background(ext.warningContainer)
                                        .padding(horizontal = 7.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = "Custom",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.warningContent,
                                    )
                                }
                            }
                        }
                        Text(
                            text = state.deviceOsSummary.ifBlank { "Device identity and system details" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryLabel,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = ext.tertiaryLabel,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        item {
            SettingsSectionHeader("Connectivity")
            SettingsGroupedCard {
                SettingsNavigationRow(
                    title = "Connectivity",
                    subtitle = "Wi-Fi, Bluetooth, mobile network, VPN and diagnostics",
                    value = state.connectivitySummary,
                    icon = Icons.Rounded.Wifi,
                    iconColor = SettingsColors.Blue,
                    onClick = { onCategoryClick(SettingsCategory.CONNECTIVITY) },
                )
            }
        }

        item {
            SettingsSectionHeader("Display & Audio")
            SettingsGroupedCard {
                SettingsNavigationRow(
                    title = "Display & Appearance",
                    subtitle = "Brightness, appearance, scaling and refresh rate",
                    value = state.displaySummary,
                    icon = Icons.Rounded.Brightness6,
                    iconColor = SettingsColors.Indigo,
                    onClick = { onCategoryClick(SettingsCategory.DISPLAY) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "Sound & Haptics",
                    subtitle = "Volumes, ringtones, haptics and Do Not Disturb",
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    iconColor = SettingsColors.Pink,
                    onClick = { onCategoryClick(SettingsCategory.SOUND) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "Notifications & Focus",
                    subtitle = "App alerts, channels and focus profiles",
                    icon = Icons.Rounded.Notifications,
                    iconColor = SettingsColors.Red,
                    onClick = { onCategoryClick(SettingsCategory.NOTIFICATIONS) },
                )
            }
        }

        item {
            SettingsSectionHeader("Device & Resources")
            SettingsGroupedCard {
                SettingsNavigationRow(
                    title = "Battery",
                    subtitle = "Charging status, health and power saver",
                    value = state.batterySummary,
                    icon = Icons.Rounded.BatteryChargingFull,
                    iconColor = SettingsColors.Green,
                    onClick = { onCategoryClick(SettingsCategory.BATTERY) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "Storage",
                    subtitle = "Volumes, breakdown and cleanup advisor",
                    value = state.storageSummary,
                    icon = Icons.Rounded.Storage,
                    iconColor = SettingsColors.Orange,
                    onClick = { onCategoryClick(SettingsCategory.STORAGE) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "Applications",
                    subtitle = "Installed apps, permissions and storage usage",
                    icon = Icons.Rounded.Apps,
                    iconColor = SettingsColors.Teal,
                    onClick = { onCategoryClick(SettingsCategory.APPLICATIONS) },
                )
            }
        }

        item {
            SettingsSectionHeader("Privacy & Access")
            SettingsGroupedCard {
                SettingsNavigationRow(
                    title = "Privacy",
                    subtitle = "Permission overview and Privacy Dashboard",
                    icon = Icons.Rounded.PrivacyTip,
                    iconColor = SettingsColors.Cyan,
                    onClick = { onCategoryClick(SettingsCategory.PRIVACY) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "Security",
                    subtitle = "Screen lock, biometrics, encryption and admins",
                    icon = Icons.Rounded.Lock,
                    iconColor = SettingsColors.Slate,
                    onClick = { onCategoryClick(SettingsCategory.SECURITY) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "Accessibility",
                    subtitle = "TalkBack, captions, display scaling and services",
                    icon = Icons.Rounded.AccessibilityNew,
                    iconColor = SettingsColors.Blue,
                    onClick = { onCategoryClick(SettingsCategory.ACCESSIBILITY) },
                )
            }
        }

        item {
            SettingsSectionHeader("System")
            SettingsGroupedCard {
                SettingsNavigationRow(
                    title = "General",
                    subtitle = "Language, date and time, defaults and developer info",
                    icon = Icons.Rounded.Settings,
                    iconColor = SettingsColors.Slate,
                    onClick = { onCategoryClick(SettingsCategory.GENERAL) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "About Device",
                    subtitle = "Device identity, OS version, build and hardware specs",
                    icon = Icons.Rounded.Info,
                    iconColor = SettingsColors.Purple,
                    onClick = { onCategoryClick(SettingsCategory.ABOUT) },
                )
            }
            SettingsSectionFooter("Device controls adapt automatically to Android permissions and system capabilities.")
        }
    }
}
