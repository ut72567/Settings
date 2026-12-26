package com.shivansh.settings.core.data.repository

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.provider.Settings
import android.view.Display
import com.shivansh.settings.core.common.DispatcherProvider
import com.shivansh.settings.core.data.local.PreferencesRepository
import com.shivansh.settings.core.model.DisplayInfo
import com.shivansh.settings.core.model.ThemeModeOption
import com.shivansh.settings.core.permissions.PermissionChecker
import com.shivansh.settings.core.model.SpecialPermission
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class DisplayRepository(
    private val context: Context,
    private val permissionChecker: PermissionChecker,
    private val preferencesRepository: PreferencesRepository,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun getDisplayInfo(): DisplayInfo = withContext(dispatchers.io) {
        val cr = context.contentResolver
        val brightness = runCatching {
            Settings.System.getInt(cr, Settings.System.SCREEN_BRIGHTNESS, 128)
        }.getOrDefault(128).coerceIn(0, 255)

        val brightnessMode = runCatching {
            Settings.System.getInt(
                cr,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
            )
        }.getOrDefault(Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)

        val timeoutMs = runCatching {
            Settings.System.getInt(cr, Settings.System.SCREEN_OFF_TIMEOUT, 60_000)
        }.getOrDefault(60_000)

        val fontScale = runCatching {
            Settings.System.getFloat(cr, Settings.System.FONT_SCALE, 1.0f)
        }.getOrDefault(context.resources.configuration.fontScale)

        val autoRotate = runCatching {
            Settings.System.getInt(cr, Settings.System.ACCELEROMETER_ROTATION, 1) == 1
        }.getOrDefault(true)

        val nightLight = readSecureBool("night_display_activated")
        val colorCorrection = readSecureBool("accessibility_display_daltonizer_enabled")
        val colorInversion = readSecureBool("accessibility_display_inversion_enabled")
        val aodEnabled = readSecureBool("doze_always_on")

        val windowAnim = readGlobalFloat(Settings.Global.WINDOW_ANIMATION_SCALE)
        val transitionAnim = readGlobalFloat(Settings.Global.TRANSITION_ANIMATION_SCALE)
        val animatorDur = readGlobalFloat(Settings.Global.ANIMATOR_DURATION_SCALE)

        val displayManager = context.getSystemService(DisplayManager::class.java)
        val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        val refreshRate = display?.refreshRate ?: 60f
        val supportedRates = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && display != null) {
            display.supportedModes.map { it.refreshRate }.distinct().sorted()
        } else {
            listOf(refreshRate)
        }
        val mode = display?.mode
        val resolution = if (mode != null) {
            "${mode.physicalWidth} × ${mode.physicalHeight}"
        } else {
            val dm = context.resources.displayMetrics
            "${dm.widthPixels} × ${dm.heightPixels}"
        }

        val config = context.resources.configuration
        val themeMode = preferencesRepository.themeMode.first()

        DisplayInfo(
            brightness = brightness,
            maxBrightness = 255,
            isAdaptiveBrightness = brightnessMode == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC,
            screenTimeoutMs = timeoutMs,
            fontScale = fontScale,
            densityDpi = config.densityDpi,
            smallestWidthDp = config.smallestScreenWidthDp,
            themeMode = themeMode,
            isAutoRotationEnabled = autoRotate,
            isNightLightActive = nightLight,
            isColorCorrectionEnabled = colorCorrection,
            isColorInversionEnabled = colorInversion,
            refreshRateHz = refreshRate,
            supportedRefreshRatesHz = supportedRates,
            resolutionLabel = resolution,
            isAlwaysOnDisplayEnabled = aodEnabled,
            windowAnimationScale = windowAnim,
            transitionAnimationScale = transitionAnim,
            animatorDurationScale = animatorDur,
            canWriteSystemSettings = permissionChecker.hasSpecialPermission(SpecialPermission.WRITE_SETTINGS),
        )
    }

    fun setBrightness(value: Int): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
            )
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                value.coerceIn(1, 255),
            )
        }.getOrDefault(false)
    }

    fun setAdaptiveBrightness(enabled: Boolean): Boolean {
        if (!Settings.System.canWrite(context)) return false
        val mode = if (enabled) {
            Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
        } else {
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        }
        return runCatching {
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, mode)
        }.getOrDefault(false)
    }

    fun setScreenTimeout(timeoutMs: Int): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, timeoutMs)
        }.getOrDefault(false)
    }

    fun setAutoRotation(enabled: Boolean): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                if (enabled) 1 else 0,
            )
        }.getOrDefault(false)
    }

    fun setFontScale(scale: Float): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putFloat(context.contentResolver, Settings.System.FONT_SCALE, scale)
        }.getOrDefault(false)
    }

    suspend fun setThemeMode(mode: ThemeModeOption) {
        preferencesRepository.setThemeMode(mode)
    }

    private fun readSecureBool(key: String): Boolean? {
        return runCatching {
            val v = Settings.Secure.getInt(context.contentResolver, key, -1)
            if (v == -1) null else v == 1
        }.getOrNull()
    }

    private fun readGlobalFloat(key: String): Float? {
        return runCatching {
            Settings.Global.getFloat(context.contentResolver, key)
        }.getOrNull()
    }
}
