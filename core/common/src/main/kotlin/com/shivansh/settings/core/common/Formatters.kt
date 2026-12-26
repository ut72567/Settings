package com.shivansh.settings.core.common

import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow

object Formatters {
    fun formatBytes(bytes: Long): String {
        if (bytes < 0L) return "Unknown"
        if (bytes < 1024L) return "$bytes B"
        val units = arrayOf("KB", "MB", "GB", "TB")
        val exp = (ln(bytes.toDouble()) / ln(1024.0)).toInt().coerceIn(1, units.size)
        val value = bytes / 1024.0.pow(exp.toDouble())
        return String.format(Locale.US, "%.1f %s", value, units[exp - 1])
    }

    fun formatTimeoutMs(timeoutMs: Int): String {
        return when {
            timeoutMs <= 0 -> "Never"
            timeoutMs < 60_000 -> "${timeoutMs / 1000} seconds"
            timeoutMs == 60_000 -> "1 minute"
            timeoutMs < 3_600_000 -> "${timeoutMs / 60_000} minutes"
            else -> "${timeoutMs / 3_600_000} hour(s)"
        }
    }

    fun formatFrequencyMhz(mhz: Int?): String {
        if (mhz == null || mhz <= 0) return "Unknown"
        return if (mhz >= 4900) {
            "5 GHz ($mhz MHz)"
        } else if (mhz >= 2400) {
            "2.4 GHz ($mhz MHz)"
        } else {
            "$mhz MHz"
        }
    }

    fun formatRefreshRate(hz: Float): String {
        return String.format(Locale.US, "%.0f Hz", hz)
    }

    fun formatFontScale(scale: Float): String {
        return String.format(Locale.US, "%.0f%%", scale * 100f)
    }
}
