package com.shivansh.settings.feature.about

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shivansh.settings.core.common.Formatters
import com.shivansh.settings.core.common.UiState
import com.shivansh.settings.core.data.local.PreferencesRepository
import com.shivansh.settings.core.data.repository.DeviceInfoRepository
import com.shivansh.settings.core.designsystem.ErrorStateCard
import com.shivansh.settings.core.designsystem.LoadingStateCard
import com.shivansh.settings.core.designsystem.LocalSettingsExtendedColors
import com.shivansh.settings.core.designsystem.SettingsColors
import com.shivansh.settings.core.designsystem.SettingsGroupedCard
import com.shivansh.settings.core.designsystem.SettingsHairlineDivider
import com.shivansh.settings.core.designsystem.SettingsIconBadge
import com.shivansh.settings.core.designsystem.SettingsInfoRow
import com.shivansh.settings.core.designsystem.SettingsRadii
import com.shivansh.settings.core.designsystem.SettingsScaffold
import com.shivansh.settings.core.designsystem.SettingsSectionFooter
import com.shivansh.settings.core.designsystem.SettingsSectionHeader
import com.shivansh.settings.core.designsystem.SettingsSpacing
import com.shivansh.settings.core.model.AboutDevicePresentation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SevenTapDetector(
    private val requiredTaps: Int = REQUIRED_TAPS,
) {
    var tapCount: Int = 0
        private set

    fun registerTap(): Boolean {
        tapCount += 1
        if (tapCount >= requiredTaps) {
            tapCount = 0
            return true
        }
        return false
    }

    fun reset() {
        tapCount = 0
    }

    companion object {
        const val REQUIRED_TAPS = 7
    }
}

class AboutViewModel(
    private val deviceInfoRepository: DeviceInfoRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<UiState<AboutDevicePresentation>> = deviceInfoRepository
        .observeAboutPresentation()
        .map<AboutDevicePresentation, UiState<AboutDevicePresentation>> { UiState.Success(it) }
        .catch { emit(UiState.Error(it.message ?: "Unable to read device information.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    fun refresh() {
        refreshTrigger.value += 1
    }

    fun resetCustomProfile() {
        viewModelScope.launch {
            preferencesRepository.resetIdentityProfile()
        }
    }

    class Factory(
        private val deviceInfoRepository: DeviceInfoRepository,
        private val preferencesRepository: PreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AboutViewModel(deviceInfoRepository, preferencesRepository) as T
        }
    }
}

@Composable
fun AboutScreen(
    viewModel: AboutViewModel,
    onBack: () -> Unit,
    onOpenIdentityCustomization: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = LocalSettingsExtendedColors.current
    val sevenTapDetector = remember { SevenTapDetector() }

    SettingsScaffold(
        title = "About Device",
        onBack = onBack,
        showLargeTitle = false,
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        },
    ) {
        when (val current = state) {
            is UiState.Loading -> item { LoadingStateCard("Reading hardware specifications...") }
            is UiState.Error -> item { ErrorStateCard(current.message, onRetry = viewModel::refresh) }
            is UiState.Success -> {
                val pres = current.data
                val real = pres.realHardwareInfo

                // Clean icon-less key-value identity card matching the iPhone About reference
                item {
                    SettingsGroupedCard {
                        SettingsInfoRow(
                            label = "Device Name",
                            value = pres.displayDeviceName,
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "OS",
                            value = pres.displayOsLabel,
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "Software Version",
                            value = pres.displaySoftwareVersion,
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "Model Name",
                            value = pres.displayModelName,
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "Model Number",
                            value = pres.displayModelNumber,
                            onClick = {
                                if (sevenTapDetector.registerTap()) {
                                    onOpenIdentityCustomization()
                                }
                            },
                            modifier = Modifier.testTag("model_number_row"),
                            monospacedValue = true,
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "Storage Capacity",
                            value = pres.displayStorageLabel,
                        )
                    }
                }

                if (pres.isCustomProfileActive) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(SettingsRadii.Card),
                            color = ext.warningContainer,
                            border = BorderStroke(SettingsSpacing.Hairline, ext.warningBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                SettingsIconBadge(
                                    icon = Icons.Rounded.WarningAmber,
                                    backgroundColor = SettingsColors.Orange,
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "Custom In-App Presentation Active",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ext.warningContent,
                                    )
                                    Text(
                                        text = "Only the top card inside this app reflects your custom profile. Actual Android hardware specs remain unchanged below.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.secondaryLabel,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .clip(RoundedCornerShape(SettingsRadii.Pill))
                                            .background(ext.warningContent.copy(alpha = if (ext.isDark) 0.22f else 0.14f))
                                            .clickable(onClick = viewModel::resetCustomProfile)
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            text = "Restore Hardware Presentation",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = ext.warningContent,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Visually distinct Verified Hardware & Android System card (icon-less rows per reference)
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = ext.successContent,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "VERIFIED HARDWARE & ANDROID SYSTEM",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.secondaryLabel,
                        )
                    }
                    SettingsGroupedCard(inset = true) {
                        SettingsInfoRow("Manufacturer", real.manufacturer)
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Hardware Model", real.model, monospacedValue = true)
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Android Version", "${real.androidVersion} (API ${real.sdkInt})")
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Build Number", real.buildNumber, monospacedValue = true)
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Security Patch Level", real.securityPatch, monospacedValue = true)
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Kernel Version", real.kernelVersion, monospacedValue = true)
                    }
                    SettingsSectionFooter("Read directly from Android system APIs and unaffected by custom in-app presentation profiles.")
                }

                // Metrics group matching reference About's Songs / Videos / Photos / Capacity block
                item {
                    SettingsSectionHeader("Processor, Memory & Display")
                    SettingsGroupedCard(inset = true) {
                        SettingsInfoRow("CPU Architecture", real.cpuArchitecture, monospacedValue = true)
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Processor", real.processorInfo)
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "RAM (Available / Total)",
                            value = "${Formatters.formatBytes(real.availableRamBytes)} / ${Formatters.formatBytes(real.totalRamBytes)}",
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "Internal Storage (Free / Total)",
                            value = "${Formatters.formatBytes(real.freeStorageBytes)} / ${Formatters.formatBytes(real.totalStorageBytes)}",
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "Display",
                            value = "${real.displayResolution} @ ${Formatters.formatRefreshRate(real.displayRefreshRateHz)}",
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "Battery",
                            value = buildString {
                                append("${real.batteryLevelPercent}%")
                                real.batteryHealthLabel?.let { append(" • $it") }
                            },
                        )
                    }
                }
            }
        }
    }
}
