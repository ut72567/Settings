package com.shivansh.settings.core.data.search

import com.shivansh.settings.core.model.CapabilityId
import com.shivansh.settings.core.model.SearchableSetting
import com.shivansh.settings.core.model.SettingsCategory

object SettingsSearchRegistry {
    val allSettings: List<SearchableSetting> = listOf(
        // Connectivity
        SearchableSetting(
            id = "wifi",
            title = "Wi-Fi",
            subtitle = "Connected network, signal strength, and Wi-Fi panel",
            category = SettingsCategory.CONNECTIVITY,
            route = SettingsCategory.CONNECTIVITY.route,
            keywords = listOf("wifi", "wlan", "wireless", "internet", "ssid"),
            aliases = listOf("wi-fi", "wireless network"),
            capabilityId = CapabilityId.WIFI_STATE,
        ),
        SearchableSetting(
            id = "bluetooth",
            title = "Bluetooth",
            subtitle = "Adapter state, paired devices, and Bluetooth settings",
            category = SettingsCategory.CONNECTIVITY,
            route = SettingsCategory.CONNECTIVITY.route,
            keywords = listOf("bluetooth", "bt", "paired", "headphones", "audio"),
            aliases = listOf("wireless devices"),
            capabilityId = CapabilityId.BLUETOOTH_STATE,
        ),
        SearchableSetting(
            id = "mobile_sim",
            title = "Mobile Network & SIM",
            subtitle = "Carrier, network type, and SIM slot details",
            category = SettingsCategory.CONNECTIVITY,
            route = SettingsCategory.CONNECTIVITY.route,
            keywords = listOf("mobile", "cellular", "sim", "esim", "5g", "lte", "carrier"),
            aliases = listOf("cellular data", "sim card"),
            capabilityId = CapabilityId.MOBILE_NETWORK_INFO,
        ),
        SearchableSetting(
            id = "airplane_mode",
            title = "Airplane Mode",
            subtitle = "Radio disable status and system airplane controls",
            category = SettingsCategory.CONNECTIVITY,
            route = SettingsCategory.CONNECTIVITY.route,
            keywords = listOf("airplane", "flight", "radio"),
            aliases = listOf("flight mode"),
            capabilityId = CapabilityId.AIRPLANE_MODE_STATE,
        ),
        SearchableSetting(
            id = "hotspot_vpn_ethernet",
            title = "Hotspot, VPN & Ethernet",
            subtitle = "Tethering, active VPN state, wired links, and diagnostics",
            category = SettingsCategory.CONNECTIVITY,
            route = SettingsCategory.CONNECTIVITY.route,
            keywords = listOf("hotspot", "tethering", "vpn", "ethernet", "dns", "diagnostics"),
            aliases = listOf("personal hotspot", "network diagnostics"),
            capabilityId = CapabilityId.NETWORK_DIAGNOSTICS,
        ),

        // Display
        SearchableSetting(
            id = "brightness",
            title = "Brightness & Adaptive Brightness",
            subtitle = "Screen brightness level and automatic adjustment",
            category = SettingsCategory.DISPLAY,
            route = SettingsCategory.DISPLAY.route,
            keywords = listOf("brightness", "screen", "adaptive", "auto brightness"),
            aliases = listOf("display brightness", "dim"),
            capabilityId = CapabilityId.BRIGHTNESS_CONTROL,
        ),
        SearchableSetting(
            id = "dark_mode",
            title = "Dark Mode & Theme",
            subtitle = "Light mode, Dark mode, Automatic, and Dynamic Color",
            category = SettingsCategory.DISPLAY,
            route = SettingsCategory.DISPLAY.route,
            keywords = listOf("dark", "light", "theme", "appearance", "night", "dynamic"),
            aliases = listOf("dark mode", "night mode", "appearance"),
            capabilityId = CapabilityId.DARK_MODE,
        ),
        SearchableSetting(
            id = "screen_timeout_rotation",
            title = "Screen Timeout & Auto-Rotate",
            subtitle = "Sleep delay and automatic orientation lock",
            category = SettingsCategory.DISPLAY,
            route = SettingsCategory.DISPLAY.route,
            keywords = listOf("timeout", "sleep", "lock", "rotation", "orientation"),
            aliases = listOf("auto-lock", "screen off"),
            capabilityId = CapabilityId.SCREEN_TIMEOUT,
        ),
        SearchableSetting(
            id = "font_display_size",
            title = "Font Size & Display Scaling",
            subtitle = "Text size, density DPI, refresh rate, and resolution",
            category = SettingsCategory.DISPLAY,
            route = SettingsCategory.DISPLAY.route,
            keywords = listOf("font", "text size", "dpi", "refresh rate", "resolution", "hz", "aod", "wallpaper"),
            aliases = listOf("display size", "always on display", "night light"),
            capabilityId = CapabilityId.FONT_SIZE,
        ),

        // Sound & Haptics
        SearchableSetting(
            id = "volumes",
            title = "Volume & Ringer Mode",
            subtitle = "Media, Ring, Notification, Alarm, and Call volumes",
            category = SettingsCategory.SOUND,
            route = SettingsCategory.SOUND.route,
            keywords = listOf("sound", "volume", "media", "ring", "alarm", "call", "silent", "vibrate"),
            aliases = listOf("ringer", "mute"),
            capabilityId = CapabilityId.MEDIA_VOLUME,
        ),
        SearchableSetting(
            id = "ringtones_haptics",
            title = "Ringtones, Haptics & Touch Sounds",
            subtitle = "Sound pickers, vibration, and touch feedback",
            category = SettingsCategory.SOUND,
            route = SettingsCategory.SOUND.route,
            keywords = listOf("ringtone", "notification sound", "alarm sound", "haptics", "vibration", "touch"),
            aliases = listOf("tones", "feedback"),
            capabilityId = CapabilityId.RINGTONE_PICKER,
        ),
        SearchableSetting(
            id = "do_not_disturb",
            title = "Do Not Disturb",
            subtitle = "Silence interruptions and manage DND policy access",
            category = SettingsCategory.SOUND,
            route = SettingsCategory.SOUND.route,
            keywords = listOf("dnd", "do not disturb", "silence", "interruptions"),
            aliases = listOf("quiet mode"),
            capabilityId = CapabilityId.DO_NOT_DISTURB,
        ),

        // Notifications & Focus
        SearchableSetting(
            id = "notifications",
            title = "Notifications & Focus",
            subtitle = "App notifications, channels, history, lock screen, and focus profiles",
            category = SettingsCategory.NOTIFICATIONS,
            route = SettingsCategory.NOTIFICATIONS.route,
            keywords = listOf("notifications", "alerts", "channels", "history", "lock screen", "focus"),
            aliases = listOf("focus mode", "app notifications"),
            capabilityId = CapabilityId.APP_NOTIFICATIONS_LIST,
        ),

        // Battery
        SearchableSetting(
            id = "battery",
            title = "Battery & Power",
            subtitle = "Battery percentage, charging state, temperature, health, and usage",
            category = SettingsCategory.BATTERY,
            route = SettingsCategory.BATTERY.route,
            keywords = listOf("battery", "percentage", "charging", "power", "saver", "temperature", "health"),
            aliases = listOf("battery percentage", "low power mode", "battery saver"),
            capabilityId = CapabilityId.BATTERY_DETAILS,
        ),

        // Storage
        SearchableSetting(
            id = "storage",
            title = "Storage",
            subtitle = "Internal and external volumes, categories, and cleanup advisor",
            category = SettingsCategory.STORAGE,
            route = SettingsCategory.STORAGE.route,
            keywords = listOf("storage", "space", "disk", "cache", "cleanup", "sd card", "free"),
            aliases = listOf("device storage", "memory space"),
            capabilityId = CapabilityId.INTERNAL_STORAGE_INFO,
        ),

        // Privacy
        SearchableSetting(
            id = "privacy",
            title = "Privacy & Permissions",
            subtitle = "Camera, microphone, location, contacts, storage, and special access",
            category = SettingsCategory.PRIVACY,
            route = SettingsCategory.PRIVACY.route,
            keywords = listOf("privacy", "permissions", "camera", "microphone", "location", "contacts", "dashboard"),
            aliases = listOf("permission manager", "privacy dashboard"),
            capabilityId = CapabilityId.PERMISSION_OVERVIEW,
        ),

        // Security
        SearchableSetting(
            id = "security",
            title = "Security & Biometrics",
            subtitle = "Screen lock, biometric authentication, encryption, and device admins",
            category = SettingsCategory.SECURITY,
            route = SettingsCategory.SECURITY.route,
            keywords = listOf("security", "lock", "biometric", "fingerprint", "face", "encryption", "admin"),
            aliases = listOf("passcode", "screen lock"),
            capabilityId = CapabilityId.BIOMETRIC_AUTH,
        ),

        // Applications
        SearchableSetting(
            id = "applications",
            title = "Applications",
            subtitle = "Installed apps, permissions, storage, open, and uninstall",
            category = SettingsCategory.APPLICATIONS,
            route = SettingsCategory.APPLICATIONS.route,
            keywords = listOf("apps", "applications", "installed", "uninstall", "package", "permissions"),
            aliases = listOf("app manager", "installed apps"),
            capabilityId = CapabilityId.INSTALLED_APPS_LIST,
        ),

        // Accessibility
        SearchableSetting(
            id = "accessibility",
            title = "Accessibility",
            subtitle = "TalkBack, captions, magnification, display scaling, and services",
            category = SettingsCategory.ACCESSIBILITY,
            route = SettingsCategory.ACCESSIBILITY.route,
            keywords = listOf("accessibility", "talkback", "captions", "magnification", "color inversion", "vision"),
            aliases = listOf("screen reader", "subtitles"),
            capabilityId = CapabilityId.ACCESSIBILITY_SERVICES_INFO,
        ),

        // General
        SearchableSetting(
            id = "general",
            title = "General",
            subtitle = "Language, region, date & time, keyboards, defaults, gestures, reset",
            category = SettingsCategory.GENERAL,
            route = SettingsCategory.GENERAL.route,
            keywords = listOf("general", "language", "region", "date", "time", "keyboard", "default apps", "gestures", "update", "backup", "reset"),
            aliases = listOf("system", "date and time", "factory reset"),
            capabilityId = CapabilityId.LANGUAGE_REGION,
        ),

        // Developer Options
        SearchableSetting(
            id = "developer",
            title = "Developer Options",
            subtitle = "Developer status, USB debugging, animation scales, build & graphics",
            category = SettingsCategory.DEVELOPER,
            route = SettingsCategory.DEVELOPER.route,
            keywords = listOf("developer", "adb", "usb debugging", "wireless debugging", "opengl", "build"),
            aliases = listOf("dev options", "debugging"),
            capabilityId = CapabilityId.DEVELOPER_OPTIONS_INFO,
        ),

        // About Device
        SearchableSetting(
            id = "about",
            title = "About Device",
            subtitle = "Model, Android version, kernel, CPU, RAM, storage, and display specs",
            category = SettingsCategory.ABOUT,
            route = SettingsCategory.ABOUT.route,
            keywords = listOf("about", "device", "model", "model number", "android version", "kernel", "cpu", "ram", "build"),
            aliases = listOf("about phone", "device info", "hardware info"),
            capabilityId = CapabilityId.ABOUT_DEVICE,
        ),
    )

    fun search(query: String): List<SearchableSetting> {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return emptyList()
        val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }

        return allSettings
            .mapNotNull { item ->
                val score = computeScore(item, trimmed, tokens)
                if (score > 0) item to score else null
            }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    fun computeScore(item: SearchableSetting, query: String, tokens: List<String>): Int {
        val title = item.title.lowercase()
        val subtitle = item.subtitle.lowercase()
        val category = item.category.title.lowercase()
        val keywords = item.keywords.map { it.lowercase() }
        val aliases = item.aliases.map { it.lowercase() }

        var score = 0
        if (title == query) score += 120
        if (aliases.any { it == query }) score += 100
        if (title.startsWith(query)) score += 80
        if (title.contains(query)) score += 60
        if (aliases.any { it.contains(query) }) score += 50
        if (keywords.any { it == query }) score += 45
        if (keywords.any { it.contains(query) }) score += 30
        if (subtitle.contains(query)) score += 20
        if (category.contains(query)) score += 15

        val allTokensMatched = tokens.all { token ->
            title.contains(token) ||
                subtitle.contains(token) ||
                category.contains(token) ||
                keywords.any { it.contains(token) } ||
                aliases.any { it.contains(token) }
        }
        if (allTokensMatched && tokens.size > 1) {
            score += 40
        }
        return score
    }
}
