package com.shivansh.settings.feature.display

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import com.shivansh.settings.core.data.local.PreferencesRepository
import com.shivansh.settings.core.data.repository.DisplayRepository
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
import com.shivansh.settings.core.designsystem.SettingsSliderRow
import com.shivansh.settings.core.designsystem.SettingsToggleRow
import com.shivansh.settings.core.model.CapabilityId
import com.shivansh.settings.core.model.CapabilityState
import com.shivansh.settings.core.model.CapabilityStatus
import com.shivansh.settings.core.model.DisplayInfo
import com.shivansh.settings.core.model.ThemeModeOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DisplayScreenData(
    val info: DisplayInfo,
    val useDynamicColor: Boolean,
    val brightnessCap: CapabilityStatus,
    val nightLightCap: CapabilityStatus,
)

class DisplayViewModel(
    private val repository: DisplayRepository,
    private val preferencesRepository: PreferencesRepository,
    private val capabilityEngine: CapabilityEngine,
) : ViewModel() {

    private val rawInfo = MutableStateFlow<UiState<DisplayInfo>>(UiState.Loading)

    val uiState: StateFlow<UiState<DisplayScreenData>> = combine(
        rawInfo,
        preferencesRepository.useDynamicColor,
        preferencesRepository.themeMode,
    ) { state, dynamicColor, themeMode ->
        when (state) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> UiState.Error(state.message)
            is UiState.Success -> UiState.Success(
                DisplayScreenData(
                    info = state.data.copy(themeMode = themeMode),
                    useDynamicColor = dynamicColor,
                    brightnessCap = capabilityEngine.evaluate(CapabilityId.BRIGHTNESS_CONTROL),
                    nightLightCap = capabilityEngine.evaluate(CapabilityId.NIGHT_LIGHT),
                ),
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            rawInfo.value = UiState.Loading
            runCatching { repository.getDisplayInfo() }
                .onSuccess { rawInfo.value = UiState.Success(it) }
                .onFailure { rawInfo.value = UiState.Error(it.message ?: "Unable to read display state.") }
        }
    }

    fun setThemeMode(mode: ThemeModeOption) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setUseDynamicColor(enabled)
        }
    }

    fun setBrightness(level: Int) {
        if (repository.setBrightness(level)) {
            refresh()
        }
    }

    fun setAdaptiveBrightness(enabled: Boolean) {
        if (repository.setAdaptiveBrightness(enabled)) {
            refresh()
        }
    }

    fun setAutoRotation(enabled: Boolean) {
        if (repository.setAutoRotation(enabled)) {
            refresh()
        }
    }

    fun setScreenTimeout(timeoutMs: Int) {
        if (repository.setScreenTimeout(timeoutMs)) {
            refresh()
        }
    }

    fun setFontScale(scale: Float) {
        if (repository.setFontScale(scale)) {
            refresh()
        }
    }

    class Factory(
        private val repository: DisplayRepository,
        private val preferencesRepository: PreferencesRepository,
        private val capabilityEngine: CapabilityEngine,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DisplayViewModel(repository, preferencesRepository, capabilityEngine) as T
        }
    }
}

@Composable
fun DisplayScreen(
    viewModel: DisplayViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    SettingsScaffold(
        title = "Display & Appearance",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        },
    ) {
        when (val current = state) {
            is UiState.Loading -> item { LoadingStateCard("Reading display parameters...") }
            is UiState.Error -> item { ErrorStateCard(current.message, onRetry = viewModel::refresh) }
            is UiState.Success -> {
                val data = current.data
                val info = data.info

                if (data.brightnessCap.state != CapabilityState.AVAILABLE) {
                    item {
                        CapabilityBanner(
                            status = data.brightnessCap,
                            actionLabel = "Grant",
                            onAction = { SystemIntentLauncher.openWriteSettingsScreen(context) },
                        )
                    }
                }

                // Theme & Dynamic Color
                item {
                    SettingsSectionHeader("Appearance")
                    SettingsGroupedCard {
                        ThemeModeOption.entries.forEachIndexed { idx, option ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.setThemeMode(option) }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(text = option.label, style = MaterialTheme.typography.bodyLarge)
                                RadioButton(
                                    selected = info.themeMode == option,
                                    onClick = { viewModel.setThemeMode(option) },
                                )
                            }
                            if (idx < ThemeModeOption.entries.lastIndex) {
                                SettingsHairlineDivider(hasLeadingIcon = false)
                            }
                        }
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsToggleRow(
                            title = "Dynamic Color",
                            subtitle = "Use wallpaper accent palette on Android 12+",
                            checked = data.useDynamicColor,
                            icon = Icons.Rounded.AutoAwesome,
                            iconColor = SettingsColors.Purple,
                            onCheckedChange = viewModel::setDynamicColor,
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "System Dark Theme & Schedule",
                            subtitle = "Configure system-wide dark mode schedule",
                            icon = Icons.Rounded.DarkMode,
                            iconColor = SettingsColors.Slate,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_DISPLAY_SETTINGS)
                            },
                        )
                    }
                }

                // Brightness
                item {
                    SettingsSectionHeader("Brightness")
                    SettingsGroupedCard {
                        var sliderVal by remember(info.brightness) {
                            mutableFloatStateOf(info.brightness.toFloat())
                        }
                        SettingsSliderRow(
                            title = "Screen Brightness",
                            valueLabel = "${(sliderVal / 255f * 100).toInt()}%",
                            value = sliderVal,
                            valueRange = 1f..255f,
                            enabled = info.canWriteSystemSettings,
                            onValueChange = { sliderVal = it },
                            onValueChangeFinished = { viewModel.setBrightness(sliderVal.toInt()) },
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsToggleRow(
                            title = "Adaptive Brightness",
                            subtitle = "Adjust brightness automatically for ambient light",
                            checked = info.isAdaptiveBrightness,
                            enabled = info.canWriteSystemSettings,
                            icon = Icons.Rounded.BrightnessAuto,
                            iconColor = SettingsColors.Amber,
                            onCheckedChange = viewModel::setAdaptiveBrightness,
                        )
                    }
                }

                // Timeout, Rotation, Font Size
                item {
                    SettingsSectionHeader("Screen & Text")
                    SettingsGroupedCard {
                        val timeouts = listOf(15_000, 30_000, 60_000, 120_000, 300_000, 600_000)
                        val nextTimeout = timeouts.firstOrNull { it > info.screenTimeoutMs } ?: timeouts.first()
                        SettingsNavigationRow(
                            title = "Screen Timeout",
                            subtitle = if (info.canWriteSystemSettings) {
                                "Tap to cycle sleep delay"
                            } else {
                                "Grant Modify System Settings to edit"
                            },
                            value = Formatters.formatTimeoutMs(info.screenTimeoutMs),
                            icon = Icons.Rounded.Timer,
                            iconColor = SettingsColors.Blue,
                            onClick = {
                                if (info.canWriteSystemSettings) {
                                    viewModel.setScreenTimeout(nextTimeout)
                                } else {
                                    SystemIntentLauncher.openWriteSettingsScreen(context)
                                }
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsToggleRow(
                            title = "Auto-Rotate Screen",
                            checked = info.isAutoRotationEnabled,
                            enabled = info.canWriteSystemSettings,
                            icon = Icons.Rounded.ScreenRotation,
                            iconColor = SettingsColors.Teal,
                            onCheckedChange = viewModel::setAutoRotation,
                        )
                        SettingsHairlineDivider()
                        val scales = listOf(0.85f, 1.0f, 1.15f, 1.30f)
                        val nextScale = scales.firstOrNull { it > info.fontScale + 0.05f } ?: scales.first()
                        SettingsNavigationRow(
                            title = "Font Size",
                            subtitle = if (info.canWriteSystemSettings) {
                                "Tap to cycle text scaling"
                            } else {
                                "Grant Modify System Settings to edit"
                            },
                            value = Formatters.formatFontScale(info.fontScale),
                            icon = Icons.Rounded.FormatSize,
                            iconColor = SettingsColors.Indigo,
                            onClick = {
                                if (info.canWriteSystemSettings) {
                                    viewModel.setFontScale(nextScale)
                                } else {
                                    SystemIntentLauncher.openWriteSettingsScreen(context)
                                }
                            },
                        )
                    }
                }

                // Display Hardware & System Display Options
                item {
                    SettingsSectionHeader("Color, Motion & Panel Info")
                    SettingsGroupedCard {
                        SettingsInfoRow("Resolution", info.resolutionLabel)
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow(
                            label = "Refresh Rate",
                            value = Formatters.formatRefreshRate(info.refreshRateHz),
                            subtitle = if (info.supportedRefreshRatesHz.size > 1) {
                                "Supported: ${info.supportedRefreshRatesHz.joinToString { Formatters.formatRefreshRate(it) }}"
                            } else {
                                null
                            },
                        )
                        SettingsHairlineDivider(hasLeadingIcon = false)
                        SettingsInfoRow("Display Density", "${info.densityDpi} dpi (sw${info.smallestWidthDp}dp)")
                        info.isNightLightActive?.let { active ->
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsNavigationRow(
                                title = "Night Light",
                                value = if (active) "On" else "Off",
                                icon = Icons.Rounded.NightlightRound,
                                iconColor = SettingsColors.Orange,
                                capabilityState = data.nightLightCap.state,
                                onClick = {
                                    SystemIntentLauncher.launchAction(context, Settings.ACTION_NIGHT_DISPLAY_SETTINGS)
                                },
                            )
                        }
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Color Correction & Inversion",
                            subtitle = buildString {
                                append("Correction: ")
                                append(info.isColorCorrectionEnabled?.let { if (it) "On" else "Off" } ?: "System")
                                append(" • Inversion: ")
                                append(info.isColorInversionEnabled?.let { if (it) "On" else "Off" } ?: "System")
                            },
                            icon = Icons.Rounded.Palette,
                            iconColor = SettingsColors.Pink,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            },
                        )
                        info.isAlwaysOnDisplayEnabled?.let { aod ->
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow("Always-On Display", if (aod) "Enabled" else "Disabled")
                        }
                        info.windowAnimationScale?.let { scale ->
                            SettingsHairlineDivider(hasLeadingIcon = false)
                            SettingsInfoRow(
                                label = "Animation Scales",
                                value = "${scale}x / ${info.transitionAnimationScale ?: scale}x / ${info.animatorDurationScale ?: scale}x",
                                subtitle = "Window / Transition / Animator",
                            )
                        }
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Wallpaper",
                            subtitle = "Open system wallpaper chooser",
                            icon = Icons.Rounded.Wallpaper,
                            iconColor = SettingsColors.Cyan,
                            onClick = {
                                SystemIntentLauncher.launchIntent(context, Intent(Intent.ACTION_SET_WALLPAPER))
                            },
                        )
                    }
                }
            }
        }
    }
}
