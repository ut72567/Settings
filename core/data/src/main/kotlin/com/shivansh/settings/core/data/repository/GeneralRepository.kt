package com.shivansh.settings.core.data.repository

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import android.view.inputmethod.InputMethodManager
import com.shivansh.settings.core.common.DispatcherProvider
import com.shivansh.settings.core.model.DefaultAppEntry
import com.shivansh.settings.core.model.DeveloperInfo
import com.shivansh.settings.core.model.GeneralOverview
import com.shivansh.settings.core.model.KeyboardEntry
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone

class GeneralRepository(
    private val context: Context,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun getGeneralOverview(): GeneralOverview = withContext(dispatchers.io) {
        val locales = context.resources.configuration.locales
        val primaryLocale = if (!locales.isEmpty) locales[0] else Locale.getDefault()

        val autoTime = readGlobalBool(Settings.Global.AUTO_TIME)
        val autoTz = readGlobalBool(Settings.Global.AUTO_TIME_ZONE)
        val is24Hour = DateFormat.is24HourFormat(context)

        val imm = context.getSystemService(InputMethodManager::class.java)
        val pm = context.packageManager
        val enabledIds = imm?.enabledInputMethodList.orEmpty().map { it.id }.toSet()
        val keyboards = imm?.inputMethodList.orEmpty().map { imi ->
            KeyboardEntry(
                id = imi.id,
                label = imi.loadLabel(pm).toString(),
                packageName = imi.packageName,
                isEnabled = imi.id in enabledIds,
            )
        }

        val defaultApps = listOf(
            resolveDefaultHandler(
                roleLabel = "Browser",
                intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.org")),
                settingsAction = Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
            ),
            resolveDefaultHandler(
                roleLabel = "Home Launcher",
                intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
                settingsAction = Settings.ACTION_HOME_SETTINGS,
            ),
            resolveDefaultHandler(
                roleLabel = "Phone Dialer",
                intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:123")),
                settingsAction = Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
            ),
            resolveDefaultHandler(
                roleLabel = "SMS / Messaging",
                intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:123")),
                settingsAction = Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
            ),
        )

        val navMode = runCatching {
            when (Settings.Secure.getInt(context.contentResolver, "navigation_mode", -1)) {
                2 -> "Gesture navigation"
                1 -> "2-button navigation"
                0 -> "3-button navigation"
                else -> "System managed"
            }
        }.getOrDefault("System managed")

        val devEnabled = Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
            0,
        ) == 1

        GeneralOverview(
            currentLanguageTag = "${primaryLocale.displayLanguage} (${primaryLocale.toLanguageTag()})",
            currentCountry = primaryLocale.displayCountry.ifBlank { primaryLocale.country },
            timeZoneId = TimeZone.getDefault().id,
            isAutoTimeEnabled = autoTime,
            isAutoTimeZoneEnabled = autoTz,
            is24HourFormat = is24Hour,
            keyboards = keyboards,
            defaultApps = defaultApps,
            navigationModeLabel = navMode,
            isDeveloperOptionsEnabled = devEnabled,
        )
    }

    suspend fun getDeveloperInfo(): DeveloperInfo = withContext(dispatchers.io) {
        val cr = context.contentResolver
        val devEnabled = Settings.Global.getInt(cr, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1
        val adbEnabled = Settings.Global.getInt(cr, Settings.Global.ADB_ENABLED, 0) == 1
        val wirelessSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
        val wirelessEnabled = if (wirelessSupported) {
            runCatching { Settings.Global.getInt(cr, "adb_wifi_enabled", -1) }
                .getOrNull()
                ?.takeIf { it != -1 }
                ?.let { it == 1 }
        } else {
            null
        }

        val am = context.getSystemService(ActivityManager::class.java)
        val configInfo = am?.deviceConfigurationInfo
        val glVersion = configInfo?.glEsVersion?.takeIf { it.isNotBlank() }

        @Suppress("DEPRECATION")
        val processCount = runCatching { am?.runningAppProcesses?.size }.getOrNull()

        DeveloperInfo(
            isDeveloperOptionsEnabled = devEnabled,
            isUsbDebuggingEnabled = adbEnabled,
            isWirelessDebuggingSupported = wirelessSupported,
            isWirelessDebuggingEnabled = wirelessEnabled,
            windowAnimationScale = readGlobalFloat(Settings.Global.WINDOW_ANIMATION_SCALE),
            transitionAnimationScale = readGlobalFloat(Settings.Global.TRANSITION_ANIMATION_SCALE),
            animatorDurationScale = readGlobalFloat(Settings.Global.ANIMATOR_DURATION_SCALE),
            buildFingerprint = Build.FINGERPRINT,
            buildType = Build.TYPE,
            buildTags = Build.TAGS,
            abis = Build.SUPPORTED_ABIS.toList(),
            openGlVersion = glVersion,
            runningProcessCount = processCount,
        )
    }

    private fun resolveDefaultHandler(
        roleLabel: String,
        intent: Intent,
        settingsAction: String,
    ): DefaultAppEntry {
        val pm = context.packageManager
        val resolved = runCatching {
            pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }.getOrNull()
        val label = resolved?.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: "Not set"
        return DefaultAppEntry(
            roleLabel = roleLabel,
            currentHandlerLabel = label,
            actionIntentName = settingsAction,
        )
    }

    private fun readGlobalBool(key: String): Boolean? {
        return runCatching {
            val v = Settings.Global.getInt(context.contentResolver, key, -1)
            if (v == -1) null else v == 1
        }.getOrNull()
    }

    private fun readGlobalFloat(key: String): Float? {
        return runCatching { Settings.Global.getFloat(context.contentResolver, key) }.getOrNull()
    }
}
