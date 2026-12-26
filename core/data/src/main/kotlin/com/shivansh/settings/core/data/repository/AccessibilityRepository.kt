package com.shivansh.settings.core.data.repository

import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.view.accessibility.CaptioningManager
import com.shivansh.settings.core.common.DispatcherProvider
import com.shivansh.settings.core.model.AccessibilityOverview
import com.shivansh.settings.core.model.AccessibilityServiceSummary
import kotlinx.coroutines.withContext

class AccessibilityRepository(
    private val context: Context,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun getOverview(): AccessibilityOverview = withContext(dispatchers.io) {
        val am = context.getSystemService(AccessibilityManager::class.java)
        val cm = context.getSystemService(CaptioningManager::class.java)
        val pm = context.packageManager

        val enabledIds = am
            ?.getEnabledAccessibilityServiceList(android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            ?.map { it.id }
            ?.toSet()
            .orEmpty()

        val services = am?.installedAccessibilityServiceList.orEmpty().map { info ->
            val label = runCatching { info.resolveInfo.loadLabel(pm).toString() }
                .getOrDefault(info.id)
            AccessibilityServiceSummary(
                id = info.id,
                label = label,
                packageName = info.resolveInfo.serviceInfo.packageName,
                isEnabled = info.id in enabledIds,
            )
        }.sortedWith(
            compareByDescending<AccessibilityServiceSummary> { it.isEnabled }
                .thenBy { it.label.lowercase() },
        )

        val fontScale = runCatching {
            Settings.System.getFloat(context.contentResolver, Settings.System.FONT_SCALE, 1.0f)
        }.getOrDefault(context.resources.configuration.fontScale)

        val colorInversion = readSecureBool("accessibility_display_inversion_enabled")
        val colorCorrection = readSecureBool("accessibility_display_daltonizer_enabled")
        val magnification = readSecureBool("accessibility_display_magnification_enabled")

        AccessibilityOverview(
            isAccessibilityEnabled = am?.isEnabled == true,
            isTouchExplorationEnabled = am?.isTouchExplorationEnabled == true,
            isCaptionsEnabled = cm?.isEnabled == true,
            fontScale = fontScale,
            densityDpi = context.resources.configuration.densityDpi,
            isColorInversionEnabled = colorInversion,
            isColorCorrectionEnabled = colorCorrection,
            isMagnificationEnabled = magnification,
            services = services,
        )
    }

    private fun readSecureBool(key: String): Boolean? {
        return runCatching {
            val v = Settings.Secure.getInt(context.contentResolver, key, -1)
            if (v == -1) null else v == 1
        }.getOrNull()
    }
}
