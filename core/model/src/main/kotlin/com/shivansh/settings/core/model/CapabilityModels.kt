package com.shivansh.settings.core.model

enum class CapabilityState {
    AVAILABLE,
    PERMISSION_REQUIRED,
    PRIVILEGED_REQUIRED,
    UNSUPPORTED,
    UNAVAILABLE,
}

enum class SpecialPermission {
    WRITE_SETTINGS,
    PACKAGE_USAGE_STATS,
    NOTIFICATION_POLICY_ACCESS,
    NOTIFICATION_LISTENER,
    MANAGE_EXTERNAL_STORAGE,
}

enum class CapabilityId {
    // Connectivity
    WIFI_STATE,
    WIFI_TOGGLE,
    BLUETOOTH_STATE,
    BLUETOOTH_TOGGLE,
    MOBILE_NETWORK_INFO,
    SIM_INFO,
    AIRPLANE_MODE_STATE,
    AIRPLANE_MODE_TOGGLE,
    HOTSPOT_TETHERING,
    VPN_STATE,
    ETHERNET_STATE,
    NETWORK_DIAGNOSTICS,

    // Display
    BRIGHTNESS_CONTROL,
    ADAPTIVE_BRIGHTNESS,
    SCREEN_TIMEOUT,
    FONT_SIZE,
    DISPLAY_SIZE,
    DARK_MODE,
    AUTO_THEME_SCHEDULE,
    SCREEN_ROTATION,
    NIGHT_LIGHT,
    COLOR_CORRECTION,
    COLOR_INVERSION,
    REFRESH_RATE_INFO,
    RESOLUTION_INFO,
    ALWAYS_ON_DISPLAY_INFO,
    ANIMATION_SCALES,
    WALLPAPER_PICKER,

    // Sound & Haptics
    MEDIA_VOLUME,
    RING_VOLUME,
    NOTIFICATION_VOLUME,
    ALARM_VOLUME,
    CALL_VOLUME,
    RINGTONE_PICKER,
    NOTIFICATION_SOUND_PICKER,
    ALARM_SOUND_PICKER,
    VIBRATION_HAPTICS,
    TOUCH_SOUNDS,
    DO_NOT_DISTURB,

    // Notifications & Focus
    APP_NOTIFICATIONS_LIST,
    NOTIFICATION_CHANNELS,
    NOTIFICATION_HISTORY,
    LOCK_SCREEN_NOTIFICATIONS,
    FOCUS_MODES,

    // Privacy & Security
    PERMISSION_OVERVIEW,
    PRIVACY_DASHBOARD,
    SPECIAL_APP_ACCESS,
    SCREEN_LOCK_INFO,
    BIOMETRIC_AUTH,
    ENCRYPTION_INFO,
    DEVICE_ADMINS_INFO,

    // Battery
    BATTERY_DETAILS,
    BATTERY_SAVER,
    APP_BATTERY_USAGE,

    // Storage
    INTERNAL_STORAGE_INFO,
    EXTERNAL_STORAGE_INFO,
    STORAGE_CATEGORIES,
    STORAGE_CLEANUP,

    // Applications
    INSTALLED_APPS_LIST,
    APP_UNINSTALL,
    APP_ENABLE_DISABLE,
    APP_FORCE_STOP,

    // Accessibility
    ACCESSIBILITY_SERVICES_INFO,
    CAPTIONS_SETTINGS,
    MAGNIFICATION_INFO,
    TALKBACK_INTEGRATION,

    // General & Developer
    LANGUAGE_REGION,
    DATE_TIME,
    KEYBOARD_SETTINGS,
    DEFAULT_APPS,
    NAVIGATION_GESTURES,
    SYSTEM_UPDATE_INFO,
    BACKUP_INFO,
    RESET_OPTIONS,
    DEVELOPER_OPTIONS_INFO,

    // About & Identity
    ABOUT_DEVICE,
    IDENTITY_CUSTOMIZATION,
}

data class CapabilityDescriptor(
    val id: CapabilityId,
    val title: String,
    val description: String,
    val minSdk: Int = 29,
    val requiredPermissions: List<String> = emptyList(),
    val requiredSpecialPermission: SpecialPermission? = null,
    val requiredHardware: List<String> = emptyList(),
    val requiresSystemPrivilege: Boolean = false,
    val worksInStandalone: Boolean = true,
    val requiresUserConfirmation: Boolean = false,
)

data class CapabilityStatus(
    val descriptor: CapabilityDescriptor,
    val state: CapabilityState,
    val reason: String,
    val actionHint: String? = null,
)
