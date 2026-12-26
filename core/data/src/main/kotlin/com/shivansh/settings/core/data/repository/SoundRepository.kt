package com.shivansh.settings.core.data.repository

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.media.RingtoneManager
import android.provider.Settings
import com.shivansh.settings.core.common.DispatcherProvider
import com.shivansh.settings.core.model.RingerModeOption
import com.shivansh.settings.core.model.SoundState
import com.shivansh.settings.core.model.SpecialPermission
import com.shivansh.settings.core.model.VolumeStreamInfo
import com.shivansh.settings.core.permissions.PermissionChecker
import kotlinx.coroutines.withContext

class SoundRepository(
    private val context: Context,
    private val permissionChecker: PermissionChecker,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun getSoundState(): SoundState = withContext(dispatchers.io) {
        val am = context.getSystemService(AudioManager::class.java)
        val nm = context.getSystemService(NotificationManager::class.java)

        val streams = if (am != null) {
            listOf(
                buildStream(am, AudioManager.STREAM_MUSIC, "media", "Media"),
                buildStream(am, AudioManager.STREAM_RING, "ring", "Ringtone"),
                buildStream(am, AudioManager.STREAM_NOTIFICATION, "notification", "Notifications"),
                buildStream(am, AudioManager.STREAM_ALARM, "alarm", "Alarm"),
                buildStream(am, AudioManager.STREAM_VOICE_CALL, "call", "Call"),
            )
        } else {
            emptyList()
        }

        val ringerMode = when (am?.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> RingerModeOption.SILENT
            AudioManager.RINGER_MODE_VIBRATE -> RingerModeOption.VIBRATE
            else -> RingerModeOption.NORMAL
        }

        val haptics = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 1
        }.getOrDefault(true)

        val touchSounds = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SOUND_EFFECTS_ENABLED, 1) == 1
        }.getOrDefault(true)

        val dndFilter = when (nm?.currentInterruptionFilter) {
            NotificationManager.INTERRUPTION_FILTER_NONE -> "Total Silence"
            NotificationManager.INTERRUPTION_FILTER_PRIORITY -> "Priority Only"
            NotificationManager.INTERRUPTION_FILTER_ALARMS -> "Alarms Only"
            NotificationManager.INTERRUPTION_FILTER_ALL -> "Off"
            else -> "Unknown"
        }

        SoundState(
            streams = streams,
            ringerMode = ringerMode,
            ringtoneTitle = resolveToneTitle(RingtoneManager.TYPE_RINGTONE),
            notificationSoundTitle = resolveToneTitle(RingtoneManager.TYPE_NOTIFICATION),
            alarmSoundTitle = resolveToneTitle(RingtoneManager.TYPE_ALARM),
            isHapticFeedbackEnabled = haptics,
            isTouchSoundsEnabled = touchSounds,
            dndFilterLabel = dndFilter,
            hasDndPolicyAccess = permissionChecker.hasSpecialPermission(SpecialPermission.NOTIFICATION_POLICY_ACCESS),
            canWriteSystemSettings = permissionChecker.hasSpecialPermission(SpecialPermission.WRITE_SETTINGS),
        )
    }

    private fun buildStream(
        am: AudioManager,
        streamType: Int,
        key: String,
        label: String,
    ): VolumeStreamInfo {
        return VolumeStreamInfo(
            streamKey = key,
            label = label,
            currentLevel = am.getStreamVolume(streamType),
            maxLevel = am.getStreamMaxVolume(streamType),
            isFixedVolume = am.isVolumeFixed,
        )
    }

    fun setStreamVolume(streamKey: String, level: Int): Boolean {
        val am = context.getSystemService(AudioManager::class.java) ?: return false
        val streamType = when (streamKey) {
            "media" -> AudioManager.STREAM_MUSIC
            "ring" -> AudioManager.STREAM_RING
            "notification" -> AudioManager.STREAM_NOTIFICATION
            "alarm" -> AudioManager.STREAM_ALARM
            "call" -> AudioManager.STREAM_VOICE_CALL
            else -> return false
        }
        return runCatching {
            am.setStreamVolume(streamType, level.coerceIn(0, am.getStreamMaxVolume(streamType)), 0)
            true
        }.getOrDefault(false)
    }

    fun setRingerMode(option: RingerModeOption): Boolean {
        val am = context.getSystemService(AudioManager::class.java) ?: return false
        val mode = when (option) {
            RingerModeOption.NORMAL -> AudioManager.RINGER_MODE_NORMAL
            RingerModeOption.VIBRATE -> AudioManager.RINGER_MODE_VIBRATE
            RingerModeOption.SILENT -> AudioManager.RINGER_MODE_SILENT
        }
        return runCatching {
            am.ringerMode = mode
            true
        }.getOrDefault(false)
    }

    fun setHapticFeedback(enabled: Boolean): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.HAPTIC_FEEDBACK_ENABLED,
                if (enabled) 1 else 0,
            )
        }.getOrDefault(false)
    }

    fun setTouchSounds(enabled: Boolean): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SOUND_EFFECTS_ENABLED,
                if (enabled) 1 else 0,
            )
        }.getOrDefault(false)
    }

    fun setDoNotDisturb(enabled: Boolean): Boolean {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return false
        if (!nm.isNotificationPolicyAccessGranted) return false
        return runCatching {
            nm.setInterruptionFilter(
                if (enabled) {
                    NotificationManager.INTERRUPTION_FILTER_PRIORITY
                } else {
                    NotificationManager.INTERRUPTION_FILTER_ALL
                },
            )
            true
        }.getOrDefault(false)
    }

    private fun resolveToneTitle(type: Int): String {
        return runCatching {
            val uri = RingtoneManager.getActualDefaultRingtoneUri(context, type)
                ?: return "Silent / Default"
            val ringtone = RingtoneManager.getRingtone(context, uri)
            ringtone?.getTitle(context)?.takeIf { it.isNotBlank() } ?: "System Default"
        }.getOrDefault("System Default")
    }
}
