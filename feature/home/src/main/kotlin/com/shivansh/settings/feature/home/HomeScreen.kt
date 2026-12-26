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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(ext.accentTonalContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = "About Device",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = state.deviceDisplayName,
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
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
                            text = state.deviceOsSummary.ifBlank { "Device identity, OS & specs" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = ext.tertiaryLabel,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Group 1: Connectivity & Power (matches ref1/ref3 top group — single-line, no headers)
        item {
            SettingsGroupedCard {
                SettingsNavigationRow(
                    title = "Connectivity",
                    value = state.connectivitySummary,
                    icon = Icons.Rounded.Wifi,
                    iconColor = SettingsColors.Blue,
                    onClick = { onCategoryClick(SettingsCategory.CONNECTIVITY) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "Battery",
                    value = state.batterySummary,
                    icon = Icons.Rounded.BatteryChargingFull,
                    iconColor = SettingsColors.Green,
                    onClick = { onCategoryClick(SettingsCategory.BATTERY) },
                )
            }
        }

        // Group 2: General, Accessibility, Display, Storage & About (matches ref3/ref4 main group)
        item {
            SettingsGroupedCard {
                SettingsNavigationRow(
                    title = "General",
                    icon = Icons.Rounded.Settings,
                    iconColor = SettingsColors.Slate,
                    onClick = { onCategoryClick(SettingsCategory.GENERAL) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "Accessibility",
                    icon = Icons.Rounded.AccessibilityNew,
                    iconColor = SettingsColors.Blue,
                    onClick = { onCategoryClick(SettingsCategory.ACCESSIBILITY) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "Display & Appearance",
                    value = state.displaySummary,
                    icon = Icons.Rounded.Brightness6,
                    iconColor = SettingsColors.Blue,
                    onClick = { onCategoryClick(SettingsCategory.DISPLAY) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "Storage",
                    value = state.storageSummary,
                    icon = Icons.Rounded.Storage,
                    iconColor = SettingsColors.Graphite,
                    onClick = { onCategoryClick(SettingsCategory.STORAGE) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "About Device",
                    icon = Icons.Rounded.Info,
                    iconColor = SettingsColors.Slate,
                    onClick = { onCategoryClick(SettingsCategory.ABOUT) },
                )
            }
        }

        // Group 3: Notifications & Sound (matches ref4 second group)
        item {
            SettingsGroupedCard {
                SettingsNavigationRow(
                    title = "Notifications & Focus",
                    icon = Icons.Rounded.Notifications,
                    iconColor = SettingsColors.Red,
                    onClick = { onCategoryClick(SettingsCategory.NOTIFICATIONS) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "Sound & Haptics",
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    iconColor = SettingsColors.Pink,
                    onClick = { onCategoryClick(SettingsCategory.SOUND) },
                )
            }
        }

        // Group 4: Privacy, Security & Applications (matches ref4 third group)
        item {
            SettingsGroupedCard {
                SettingsNavigationRow(
                    title = "Privacy",
                    icon = Icons.Rounded.PrivacyTip,
                    iconColor = SettingsColors.Blue,
                    onClick = { onCategoryClick(SettingsCategory.PRIVACY) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "Security",
                    icon = Icons.Rounded.Lock,
                    iconColor = SettingsColors.Green,
                    onClick = { onCategoryClick(SettingsCategory.SECURITY) },
                )
                SettingsHairlineDivider()
                SettingsNavigationRow(
                    title = "Applications",
                    icon = Icons.Rounded.Apps,
                    iconColor = SettingsColors.Indigo,
                    onClick = { onCategoryClick(SettingsCategory.APPLICATIONS) },
                )
            }
        }
    }
}
