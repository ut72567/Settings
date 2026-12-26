# Installation

## Option 1: Standalone APK (Ordinary Android Devices)

Requires Android 10 (API 29) or higher.

1. Open the repository on GitHub (`https://github.com/ut72567/Settings`).
2. Go to **Actions** -> select the latest successful **Build APKs** or **Android CI** workflow run (or go to **Releases** for tagged releases).
3. Download `Settings-standalone-debug.apk` (or `Settings-standalone-release-signed.apk` if signed).
4. Extract the `.zip` artifact if downloaded from Actions Artifacts, then tap the `.apk` file on your Android device and confirm **Install** (allow installation from your browser/files app if prompted).

### Recommended Optional Permissions on Standalone

After launching **Settings**, you may grant optional permissions depending on which features you want to inspect/control directly:
- **Location** (`ACCESS_FINE_LOCATION`): Allows reading the connected Wi-Fi SSID.
- **Nearby Devices / Bluetooth** (`BLUETOOTH_CONNECT` on Android 12+): Allows listing paired Bluetooth devices.
- **Phone** (`READ_PHONE_STATE`): Allows reading SIM slot details and cellular network generation.
- **Modify System Settings** (`WRITE_SETTINGS`): Allows changing screen brightness, timeout, auto-rotate, font scale, haptics, touch sounds, and default ringtones directly.
- **Usage Access** (`PACKAGE_USAGE_STATS`): Allows viewing per-app foreground time and storage category breakdowns.
- **Do Not Disturb Access** (`NOTIFICATION_POLICY_ACCESS`): Allows toggling Do Not Disturb and Focus profiles.

## Option 2: Privileged APK (Custom AOSP ROMs)

See [AOSP_INTEGRATION.md](AOSP_INTEGRATION.md) for platform signing, `/system/priv-app` placement, and `privapp-permissions` allowlisting.
