package com.shivansh.settings.feature.sound

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import com.shivansh.settings.core.common.SystemIntentLauncher
import com.shivansh.settings.core.common.UiState
import com.shivansh.settings.core.data.repository.SoundRepository
import com.shivansh.settings.core.designsystem.CapabilityBanner
import com.shivansh.settings.core.designsystem.ErrorStateCard
import com.shivansh.settings.core.designsystem.LoadingStateCard
import com.shivansh.settings.core.designsystem.SettingsColors
import com.shivansh.settings.core.designsystem.SettingsGroupedCard
import com.shivansh.settings.core.designsystem.SettingsHairlineDivider
import com.shivansh.settings.core.designsystem.SettingsNavigationRow
import com.shivansh.settings.core.designsystem.SettingsScaffold
import com.shivansh.settings.core.designsystem.SettingsSectionHeader
import com.shivansh.settings.core.designsystem.SettingsSliderRow
import com.shivansh.settings.core.designsystem.SettingsToggleRow
import com.shivansh.settings.core.model.CapabilityId
import com.shivansh.settings.core.model.CapabilityState
import com.shivansh.settings.core.model.CapabilityStatus
import com.shivansh.settings.core.model.RingerModeOption
import com.shivansh.settings.core.model.SoundState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SoundScreenData(
    val sound: SoundState,
    val dndCap: CapabilityStatus,
    val hapticsCap: CapabilityStatus,
)

class SoundViewModel(
    private val repository: SoundRepository,
    private val capabilityEngine: CapabilityEngine,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<SoundScreenData>>(UiState.Loading)
    val uiState: StateFlow<UiState<SoundScreenData>> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching {
                SoundScreenData(
                    sound = repository.getSoundState(),
                    dndCap = capabilityEngine.evaluate(CapabilityId.DO_NOT_DISTURB),
                    hapticsCap = capabilityEngine.evaluate(CapabilityId.VIBRATION_HAPTICS),
                )
            }.onSuccess {
                _uiState.value = UiState.Success(it)
            }.onFailure {
                _uiState.value = UiState.Error(it.message ?: "Unable to read audio configuration.")
            }
        }
    }

    fun setStreamVolume(streamKey: String, level: Int) {
        if (repository.setStreamVolume(streamKey, level)) {
            refresh()
        }
    }

    fun setRingerMode(option: RingerModeOption) {
        if (repository.setRingerMode(option)) {
            refresh()
        }
    }

    fun setHaptics(enabled: Boolean) {
        if (repository.setHapticFeedback(enabled)) {
            refresh()
        }
    }

    fun setTouchSounds(enabled: Boolean) {
        if (repository.setTouchSounds(enabled)) {
            refresh()
        }
    }

    fun setDnd(enabled: Boolean) {
        if (repository.setDoNotDisturb(enabled)) {
            refresh()
        }
    }

    class Factory(
        private val repository: SoundRepository,
        private val capabilityEngine: CapabilityEngine,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SoundViewModel(repository, capabilityEngine) as T
        }
    }
}

@Composable
fun SoundScreen(
    viewModel: SoundViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var pendingToneType by remember { mutableIntStateOf(RingtoneManager.TYPE_RINGTONE) }

    val ringtoneLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            if (Settings.System.canWrite(context)) {
                runCatching {
                    RingtoneManager.setActualDefaultRingtoneUri(context, pendingToneType, uri)
                }
            }
            viewModel.refresh()
        }
    }

    fun launchTonePicker(type: Int, title: String) {
        if (!Settings.System.canWrite(context)) {
            SystemIntentLauncher.openWriteSettingsScreen(context)
            return
        }
        pendingToneType = type
        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, type)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, title)
            putExtra(
                RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                RingtoneManager.getActualDefaultRingtoneUri(context, type),
            )
        }
        ringtoneLauncher.launch(intent)
    }

    SettingsScaffold(
        title = "Sound & Haptics",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        },
    ) {
        when (val current = state) {
            is UiState.Loading -> item { LoadingStateCard("Reading audio streams...") }
            is UiState.Error -> item { ErrorStateCard(current.message, onRetry = viewModel::refresh) }
            is UiState.Success -> {
                val sound = current.data.sound

                // Volume Sliders
                item {
                    SettingsSectionHeader("Volume Levels")
                    SettingsGroupedCard {
                        sound.streams.forEachIndexed { idx, stream ->
                            var sliderVal by remember(stream.streamKey, stream.currentLevel) {
                                mutableFloatStateOf(stream.currentLevel.toFloat())
                            }
                            SettingsSliderRow(
                                title = stream.label,
                                valueLabel = "${sliderVal.toInt()} / ${stream.maxLevel}",
                                value = sliderVal,
                                valueRange = 0f..stream.maxLevel.toFloat().coerceAtLeast(1f),
                                enabled = !stream.isFixedVolume && stream.maxLevel > 0,
                                onValueChange = { sliderVal = it },
                                onValueChangeFinished = {
                                    viewModel.setStreamVolume(stream.streamKey, sliderVal.toInt())
                                },
                            )
                            if (idx < sound.streams.lastIndex) {
                                SettingsHairlineDivider(hasLeadingIcon = false)
                            }
                        }
                    }
                }

                // Ringer Mode
                item {
                    SettingsSectionHeader("Ringer Mode")
                    SettingsGroupedCard {
                        RingerModeOption.entries.forEachIndexed { idx, option ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.setRingerMode(option) }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(text = option.label, style = MaterialTheme.typography.bodyLarge)
                                RadioButton(
                                    selected = sound.ringerMode == option,
                                    onClick = { viewModel.setRingerMode(option) },
                                )
                            }
                            if (idx < RingerModeOption.entries.lastIndex) {
                                SettingsHairlineDivider(hasLeadingIcon = false)
                            }
                        }
                    }
                }

                // Sound Pickers
                item {
                    SettingsSectionHeader("Tones & Alerts")
                    SettingsGroupedCard {
                        SettingsNavigationRow(
                            title = "Phone Ringtone",
                            value = sound.ringtoneTitle,
                            icon = Icons.Rounded.MusicNote,
                            iconColor = SettingsColors.Pink,
                            onClick = { launchTonePicker(RingtoneManager.TYPE_RINGTONE, "Select Ringtone") },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Notification Sound",
                            value = sound.notificationSoundTitle,
                            icon = Icons.Rounded.NotificationsActive,
                            iconColor = SettingsColors.Red,
                            onClick = {
                                launchTonePicker(RingtoneManager.TYPE_NOTIFICATION, "Select Notification Sound")
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Alarm Sound",
                            value = sound.alarmSoundTitle,
                            icon = Icons.Rounded.Alarm,
                            iconColor = SettingsColors.Orange,
                            onClick = { launchTonePicker(RingtoneManager.TYPE_ALARM, "Select Alarm Sound") },
                        )
                    }
                }

                // Haptics, Touch Sounds, DND
                item {
                    SettingsSectionHeader("Haptics & Do Not Disturb")
                    SettingsGroupedCard {
                        SettingsToggleRow(
                            title = "Haptic Feedback",
                            subtitle = "System vibration on touch interactions",
                            checked = sound.isHapticFeedbackEnabled,
                            enabled = sound.canWriteSystemSettings,
                            icon = Icons.Rounded.Vibration,
                            iconColor = SettingsColors.Indigo,
                            onCheckedChange = viewModel::setHaptics,
                        )
                        SettingsHairlineDivider()
                        SettingsToggleRow(
                            title = "Touch Sounds",
                            subtitle = "Play sound when tapping screen controls",
                            checked = sound.isTouchSoundsEnabled,
                            enabled = sound.canWriteSystemSettings,
                            icon = Icons.Rounded.TouchApp,
                            iconColor = SettingsColors.Teal,
                            onCheckedChange = viewModel::setTouchSounds,
                        )
                        SettingsHairlineDivider()
                        val dndOn = sound.dndFilterLabel != "Off" && sound.dndFilterLabel != "Unknown"
                        SettingsToggleRow(
                            title = "Do Not Disturb",
                            subtitle = "Current filter: ${sound.dndFilterLabel}",
                            checked = dndOn,
                            enabled = sound.hasDndPolicyAccess,
                            icon = Icons.Rounded.DoNotDisturbOn,
                            iconColor = SettingsColors.Purple,
                            onCheckedChange = viewModel::setDnd,
                        )
                    }
                }

                if (current.data.dndCap.state != CapabilityState.AVAILABLE) {
                    item {
                        CapabilityBanner(
                            status = current.data.dndCap,
                            actionLabel = "Grant Access",
                            onAction = { SystemIntentLauncher.openNotificationPolicyAccessSettings(context) },
                        )
                    }
                }
                if (current.data.hapticsCap.state != CapabilityState.AVAILABLE) {
                    item {
                        CapabilityBanner(
                            status = current.data.hapticsCap,
                            actionLabel = "Grant",
                            onAction = { SystemIntentLauncher.openWriteSettingsScreen(context) },
                        )
                    }
                }
            }
        }
    }
}
