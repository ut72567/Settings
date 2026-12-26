package com.shivansh.settings.core.capabilities

import com.shivansh.settings.core.model.CapabilityDescriptor
import com.shivansh.settings.core.model.CapabilityId
import com.shivansh.settings.core.model.SpecialPermission

object CapabilityRegistry {
    private const val FEAT_WIFI = "android.hardware.wifi"
    private const val FEAT_BLUETOOTH = "android.hardware.bluetooth"
    private const val FEAT_TELEPHONY = "android.hardware.telephony"
    private const val FEAT_ETHERNET = "android.hardware.ethernet"

    private const val PERM_ACCESS_WIFI_STATE = "android.permission.ACCESS_WIFI_STATE"
    private const val PERM_CHANGE_WIFI_STATE = "android.permission.CHANGE_WIFI_STATE"
    private const val PERM_ACCESS_FINE_LOCATION = "android.permission.ACCESS_FINE_LOCATION"
    private const val PERM_READ_PHONE_STATE = "android.permission.READ_PHONE_STATE"
    private const val PERM_BLUETOOTH = "android.permission.BLUETOOTH"
    private const val PERM_BLUETOOTH_CONNECT = "android.permission.BLUETOOTH_CONNECT"
    private const val PERM_POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS"
    private const val PERM_ACCESS_NETWORK_STATE = "android.permission.ACCESS_NETWORK_STATE"

    val descriptors: Map<CapabilityId, CapabilityDescriptor> = buildRegistry(currentSdk = 35)

    fun descriptorsForSdk(sdkInt: Int): Map<CapabilityId, CapabilityDescriptor> = buildRegistry(sdkInt)

    private fun buildRegistry(currentSdk: Int): Map<CapabilityId, CapabilityDescriptor> {
        val btPermissions = if (currentSdk >= 31) {
            listOf(PERM_BLUETOOTH_CONNECT)
        } else {
            listOf(PERM_BLUETOOTH)
        }
        val notifPermissions = if (currentSdk >= 33) {
            listOf(PERM_POST_NOTIFICATIONS)
        } else {
            emptyList()
        }

        val list = listOf(
            // Connectivity
            CapabilityDescriptor(
                id = CapabilityId.WIFI_STATE,
                title = "Wi-Fi Status",
                description = "Read Wi-Fi radio and connected network state",
                minSdk = 29,
                requiredPermissions = listOf(PERM_ACCESS_WIFI_STATE, PERM_ACCESS_FINE_LOCATION),
                requiredHardware = listOf(FEAT_WIFI),
            ),
            CapabilityDescriptor(
                id = CapabilityId.WIFI_TOGGLE,
                title = "Wi-Fi Radio Toggle",
                description = "Directly toggle Wi-Fi radio without system panel",
                minSdk = 29,
                requiredPermissions = listOf(PERM_CHANGE_WIFI_STATE),
                requiredHardware = listOf(FEAT_WIFI),
                requiresSystemPrivilege = true,
                worksInStandalone = false,
            ),
            CapabilityDescriptor(
                id = CapabilityId.BLUETOOTH_STATE,
                title = "Bluetooth Status",
                description = "Read Bluetooth adapter state and paired devices",
                minSdk = 29,
                requiredPermissions = btPermissions,
                requiredHardware = listOf(FEAT_BLUETOOTH),
            ),
            CapabilityDescriptor(
                id = CapabilityId.BLUETOOTH_TOGGLE,
                title = "Bluetooth Toggle",
                description = "Directly enable or disable Bluetooth radio",
                minSdk = 29,
                requiredPermissions = btPermissions,
                requiredHardware = listOf(FEAT_BLUETOOTH),
                requiresSystemPrivilege = currentSdk >= 33,
                worksInStandalone = currentSdk < 33,
            ),
            CapabilityDescriptor(
                id = CapabilityId.MOBILE_NETWORK_INFO,
                title = "Mobile Network",
                description = "Read carrier name, network type, and cellular data status",
                minSdk = 29,
                requiredPermissions = listOf(PERM_READ_PHONE_STATE),
                requiredHardware = listOf(FEAT_TELEPHONY),
            ),
            CapabilityDescriptor(
                id = CapabilityId.SIM_INFO,
                title = "SIM Information",
                description = "Read active SIM slot and carrier details",
                minSdk = 29,
                requiredPermissions = listOf(PERM_READ_PHONE_STATE),
                requiredHardware = listOf(FEAT_TELEPHONY),
            ),
            CapabilityDescriptor(
                id = CapabilityId.AIRPLANE_MODE_STATE,
                title = "Airplane Mode Status",
                description = "Read current Airplane Mode state",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.AIRPLANE_MODE_TOGGLE,
                title = "Airplane Mode Control",
                description = "Toggle Airplane Mode directly",
                minSdk = 29,
                requiresSystemPrivilege = true,
                worksInStandalone = false,
                requiresUserConfirmation = true,
            ),
            CapabilityDescriptor(
                id = CapabilityId.HOTSPOT_TETHERING,
                title = "Hotspot & Tethering",
                description = "Configure Wi-Fi hotspot and tethering",
                minSdk = 29,
                requiredHardware = listOf(FEAT_WIFI),
                requiresSystemPrivilege = true,
                worksInStandalone = false,
            ),
            CapabilityDescriptor(
                id = CapabilityId.VPN_STATE,
                title = "VPN Status",
                description = "Detect active VPN transport and open VPN settings",
                minSdk = 29,
                requiredPermissions = listOf(PERM_ACCESS_NETWORK_STATE),
            ),
            CapabilityDescriptor(
                id = CapabilityId.ETHERNET_STATE,
                title = "Ethernet",
                description = "Inspect wired Ethernet link state",
                minSdk = 29,
                requiredPermissions = listOf(PERM_ACCESS_NETWORK_STATE),
                requiredHardware = listOf(FEAT_ETHERNET),
            ),
            CapabilityDescriptor(
                id = CapabilityId.NETWORK_DIAGNOSTICS,
                title = "Network Diagnostics",
                description = "Inspect active transport, DNS servers, gateway, and validation",
                minSdk = 29,
                requiredPermissions = listOf(PERM_ACCESS_NETWORK_STATE),
            ),

            // Display
            CapabilityDescriptor(
                id = CapabilityId.BRIGHTNESS_CONTROL,
                title = "Screen Brightness",
                description = "Adjust manual screen brightness level",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.WRITE_SETTINGS,
            ),
            CapabilityDescriptor(
                id = CapabilityId.ADAPTIVE_BRIGHTNESS,
                title = "Adaptive Brightness",
                description = "Toggle automatic brightness adjustment",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.WRITE_SETTINGS,
            ),
            CapabilityDescriptor(
                id = CapabilityId.SCREEN_TIMEOUT,
                title = "Screen Timeout",
                description = "Configure screen sleep delay",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.WRITE_SETTINGS,
            ),
            CapabilityDescriptor(
                id = CapabilityId.FONT_SIZE,
                title = "Font Size",
                description = "Adjust system font scaling",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.WRITE_SETTINGS,
            ),
            CapabilityDescriptor(
                id = CapabilityId.DISPLAY_SIZE,
                title = "Display Size",
                description = "Adjust display density scaling via system screen",
                minSdk = 29,
                requiresSystemPrivilege = true,
                worksInStandalone = false,
            ),
            CapabilityDescriptor(
                id = CapabilityId.DARK_MODE,
                title = "Dark Mode",
                description = "Configure app/system night mode preference",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.AUTO_THEME_SCHEDULE,
                title = "Automatic Theme Schedule",
                description = "Schedule light and dark theme transitions",
                minSdk = 29,
                requiresSystemPrivilege = true,
                worksInStandalone = false,
            ),
            CapabilityDescriptor(
                id = CapabilityId.SCREEN_ROTATION,
                title = "Auto-Rotate Screen",
                description = "Control automatic screen orientation lock",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.WRITE_SETTINGS,
            ),
            CapabilityDescriptor(
                id = CapabilityId.NIGHT_LIGHT,
                title = "Night Light",
                description = "Read Night Light state and open display tint settings",
                minSdk = 29,
                requiresSystemPrivilege = true,
                worksInStandalone = false,
            ),
            CapabilityDescriptor(
                id = CapabilityId.COLOR_CORRECTION,
                title = "Color Correction",
                description = "Inspect color correction state and open accessibility display",
                minSdk = 29,
                requiresSystemPrivilege = true,
                worksInStandalone = false,
            ),
            CapabilityDescriptor(
                id = CapabilityId.COLOR_INVERSION,
                title = "Color Inversion",
                description = "Inspect color inversion state and open accessibility display",
                minSdk = 29,
                requiresSystemPrivilege = true,
                worksInStandalone = false,
            ),
            CapabilityDescriptor(
                id = CapabilityId.REFRESH_RATE_INFO,
                title = "Refresh Rate",
                description = "Inspect active and supported display refresh rates",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.RESOLUTION_INFO,
                title = "Display Resolution",
                description = "Inspect display pixel dimensions and density",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.ALWAYS_ON_DISPLAY_INFO,
                title = "Always-On Display",
                description = "Inspect Always-On Display availability",
                minSdk = 29,
                requiresSystemPrivilege = true,
                worksInStandalone = false,
            ),
            CapabilityDescriptor(
                id = CapabilityId.ANIMATION_SCALES,
                title = "Animation Scales",
                description = "Inspect system window, transition, and animator scales",
                minSdk = 29,
                requiresSystemPrivilege = true,
                worksInStandalone = false,
            ),
            CapabilityDescriptor(
                id = CapabilityId.WALLPAPER_PICKER,
                title = "Wallpaper",
                description = "Launch system wallpaper chooser",
                minSdk = 29,
            ),

            // Sound & Haptics
            CapabilityDescriptor(
                id = CapabilityId.MEDIA_VOLUME,
                title = "Media Volume",
                description = "Adjust media playback volume",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.RING_VOLUME,
                title = "Ring Volume",
                description = "Adjust incoming call ringtone volume",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.NOTIFICATION_VOLUME,
                title = "Notification Volume",
                description = "Adjust notification alert volume",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.ALARM_VOLUME,
                title = "Alarm Volume",
                description = "Adjust alarm volume",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.CALL_VOLUME,
                title = "Call Volume",
                description = "Adjust voice call volume",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.RINGTONE_PICKER,
                title = "Ringtone Picker",
                description = "Choose default ringtone via system picker",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.WRITE_SETTINGS,
            ),
            CapabilityDescriptor(
                id = CapabilityId.NOTIFICATION_SOUND_PICKER,
                title = "Notification Sound",
                description = "Choose default notification sound via system picker",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.WRITE_SETTINGS,
            ),
            CapabilityDescriptor(
                id = CapabilityId.ALARM_SOUND_PICKER,
                title = "Alarm Sound",
                description = "Choose default alarm sound via system picker",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.WRITE_SETTINGS,
            ),
            CapabilityDescriptor(
                id = CapabilityId.VIBRATION_HAPTICS,
                title = "Vibration & Haptics",
                description = "Control haptic feedback and ringer vibration",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.WRITE_SETTINGS,
            ),
            CapabilityDescriptor(
                id = CapabilityId.TOUCH_SOUNDS,
                title = "Touch Sounds",
                description = "Toggle touch feedback sounds",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.WRITE_SETTINGS,
            ),
            CapabilityDescriptor(
                id = CapabilityId.DO_NOT_DISTURB,
                title = "Do Not Disturb",
                description = "Manage Do Not Disturb interruption filter",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.NOTIFICATION_POLICY_ACCESS,
            ),

            // Notifications & Focus
            CapabilityDescriptor(
                id = CapabilityId.APP_NOTIFICATIONS_LIST,
                title = "App Notification Settings",
                description = "Inspect app notification availability and launch per-app controls",
                minSdk = 29,
                requiredPermissions = notifPermissions,
            ),
            CapabilityDescriptor(
                id = CapabilityId.NOTIFICATION_CHANNELS,
                title = "Notification Channels",
                description = "Open system notification channel controls per app",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.NOTIFICATION_HISTORY,
                title = "Notification History",
                description = "Access system notification history (Android 11+)",
                minSdk = 30,
                requiredSpecialPermission = SpecialPermission.NOTIFICATION_LISTENER,
            ),
            CapabilityDescriptor(
                id = CapabilityId.LOCK_SCREEN_NOTIFICATIONS,
                title = "Lock Screen Notifications",
                description = "Inspect lock screen notification policy",
                minSdk = 29,
                requiresSystemPrivilege = true,
                worksInStandalone = false,
            ),
            CapabilityDescriptor(
                id = CapabilityId.FOCUS_MODES,
                title = "Focus Profiles",
                description = "Configure Do Not Disturb and focus preferences",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.NOTIFICATION_POLICY_ACCESS,
            ),

            // Privacy & Security
            CapabilityDescriptor(
                id = CapabilityId.PERMISSION_OVERVIEW,
                title = "Permission Overview",
                description = "Audit granted permissions across installed apps",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.PRIVACY_DASHBOARD,
                title = "Privacy Dashboard",
                description = "Launch Android Privacy Dashboard (Android 12+)",
                minSdk = 31,
            ),
            CapabilityDescriptor(
                id = CapabilityId.SPECIAL_APP_ACCESS,
                title = "Special App Access",
                description = "Manage Usage Access, Write Settings, and All Files permissions",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.SCREEN_LOCK_INFO,
                title = "Screen Lock",
                description = "Inspect screen lock security status",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.BIOMETRIC_AUTH,
                title = "Biometric Authentication",
                description = "Verify biometric hardware and authenticate user",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.ENCRYPTION_INFO,
                title = "Device Encryption",
                description = "Inspect device storage encryption status",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.DEVICE_ADMINS_INFO,
                title = "Device Administrators",
                description = "Inspect active device administrators",
                minSdk = 29,
            ),

            // Battery
            CapabilityDescriptor(
                id = CapabilityId.BATTERY_DETAILS,
                title = "Battery Details",
                description = "Read battery level, charging state, temperature, voltage, and health",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.BATTERY_SAVER,
                title = "Battery Saver",
                description = "Read Battery Saver state and launch system toggle",
                minSdk = 29,
                requiresSystemPrivilege = true,
                worksInStandalone = false,
            ),
            CapabilityDescriptor(
                id = CapabilityId.APP_BATTERY_USAGE,
                title = "Per-App Battery & Usage",
                description = "Inspect per-app foreground time and standby buckets",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.PACKAGE_USAGE_STATS,
            ),

            // Storage
            CapabilityDescriptor(
                id = CapabilityId.INTERNAL_STORAGE_INFO,
                title = "Internal Storage",
                description = "Read total, used, and free internal storage",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.EXTERNAL_STORAGE_INFO,
                title = "External Storage",
                description = "Inspect removable SD/USB storage volumes",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.STORAGE_CATEGORIES,
                title = "Storage Categories",
                description = "Query app and media storage categories",
                minSdk = 29,
                requiredSpecialPermission = SpecialPermission.PACKAGE_USAGE_STATS,
            ),
            CapabilityDescriptor(
                id = CapabilityId.STORAGE_CLEANUP,
                title = "Storage Cleanup Advisor",
                description = "Review cleanup options with explicit confirmation",
                minSdk = 29,
                requiresUserConfirmation = true,
            ),

            // Applications
            CapabilityDescriptor(
                id = CapabilityId.INSTALLED_APPS_LIST,
                title = "Installed Applications",
                description = "List and inspect installed applications",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.APP_UNINSTALL,
                title = "Uninstall Application",
                description = "Request user-confirmed app uninstallation",
                minSdk = 29,
                requiresUserConfirmation = true,
            ),
            CapabilityDescriptor(
                id = CapabilityId.APP_ENABLE_DISABLE,
                title = "Enable / Disable Apps",
                description = "Change enabled state of third-party or system packages",
                minSdk = 29,
                requiresSystemPrivilege = true,
                worksInStandalone = false,
                requiresUserConfirmation = true,
            ),
            CapabilityDescriptor(
                id = CapabilityId.APP_FORCE_STOP,
                title = "Force Stop Application",
                description = "Force-stop background packages directly",
                minSdk = 29,
                requiresSystemPrivilege = true,
                worksInStandalone = false,
                requiresUserConfirmation = true,
            ),

            // Accessibility
            CapabilityDescriptor(
                id = CapabilityId.ACCESSIBILITY_SERVICES_INFO,
                title = "Accessibility Services",
                description = "List installed and active accessibility services",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.CAPTIONS_SETTINGS,
                title = "Captions",
                description = "Inspect system captioning preference and open caption settings",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.MAGNIFICATION_INFO,
                title = "Magnification",
                description = "Inspect display magnification state",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.TALKBACK_INTEGRATION,
                title = "TalkBack",
                description = "Inspect screen reader status and open accessibility controls",
                minSdk = 29,
            ),

            // General & Developer
            CapabilityDescriptor(
                id = CapabilityId.LANGUAGE_REGION,
                title = "Language & Region",
                description = "View active locale and open system language settings",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.DATE_TIME,
                title = "Date & Time",
                description = "View timezone, 24-hour state, and open date/time settings",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.KEYBOARD_SETTINGS,
                title = "Keyboards",
                description = "List enabled input methods and launch keyboard picker",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.DEFAULT_APPS,
                title = "Default Applications",
                description = "Inspect default browser, dialer, SMS, and launcher roles",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.NAVIGATION_GESTURES,
                title = "Navigation & Gestures",
                description = "Detect gesture vs 3-button navigation mode",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.SYSTEM_UPDATE_INFO,
                title = "System Update",
                description = "View build patch info and open system updater",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.BACKUP_INFO,
                title = "Backup",
                description = "Open device backup settings",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.RESET_OPTIONS,
                title = "Reset Options",
                description = "Launch system reset screen after explicit user confirmation",
                minSdk = 29,
                requiresUserConfirmation = true,
            ),
            CapabilityDescriptor(
                id = CapabilityId.DEVELOPER_OPTIONS_INFO,
                title = "Developer Options",
                description = "Read developer options, ADB, build, and graphics info",
                minSdk = 29,
            ),

            // About & Identity
            CapabilityDescriptor(
                id = CapabilityId.ABOUT_DEVICE,
                title = "About Device",
                description = "Display verified hardware and Android OS specifications",
                minSdk = 29,
            ),
            CapabilityDescriptor(
                id = CapabilityId.IDENTITY_CUSTOMIZATION,
                title = "Identity Presentation",
                description = "Customize local in-app device presentation profile",
                minSdk = 29,
            ),
        )

        return list.associateBy { it.id }
    }
}
