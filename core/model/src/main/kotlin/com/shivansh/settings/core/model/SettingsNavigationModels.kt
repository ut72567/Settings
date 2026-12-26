package com.shivansh.settings.core.model

enum class SettingsCategory(
    val title: String,
    val route: String,
) {
    CONNECTIVITY("Connectivity", "connectivity"),
    DISPLAY("Display & Appearance", "display"),
    SOUND("Sound & Haptics", "sound"),
    NOTIFICATIONS("Notifications & Focus", "notifications"),
    BATTERY("Battery", "battery"),
    STORAGE("Storage", "storage"),
    PRIVACY("Privacy", "privacy"),
    SECURITY("Security", "security"),
    APPLICATIONS("Applications", "applications"),
    ACCESSIBILITY("Accessibility", "accessibility"),
    GENERAL("General", "general"),
    ABOUT("About Device", "about"),
    DEVELOPER("Developer Options", "developer"),
    IDENTITY("Identity Presentation", "identity"),
}

data class SearchableSetting(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: SettingsCategory,
    val route: String,
    val keywords: List<String> = emptyList(),
    val aliases: List<String> = emptyList(),
    val capabilityId: CapabilityId? = null,
)

data class SearchResultItem(
    val setting: SearchableSetting,
    val score: Int,
    val capabilityState: CapabilityState? = null,
)
