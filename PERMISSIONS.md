# Permissions

**Settings** declares only permissions directly required by visible user features.

## Standalone Variant (`app/src/main/AndroidManifest.xml`)

| Permission | Purpose | Scope |
|---|---|---|
| `ACCESS_NETWORK_STATE` | Active transport, VPN, Ethernet, DNS diagnostics | Normal |
| `ACCESS_WIFI_STATE` / `CHANGE_WIFI_STATE` | Read Wi-Fi state; toggle only when privileged | Normal |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | Read connected Wi-Fi SSID on Android 10+ | Runtime |
| `BLUETOOTH` / `BLUETOOTH_ADMIN` (<= API 30) | Legacy Bluetooth inspection | Normal |
| `BLUETOOTH_CONNECT` (API 31+) | Read Bluetooth adapter name & paired devices | Runtime |
| `READ_PHONE_STATE` | SIM slot details & cellular network generation | Runtime |
| `POST_NOTIFICATIONS` (API 33+) | App notification permission status | Runtime |
| `ACCESS_NOTIFICATION_POLICY` | Toggle Do Not Disturb / Focus interruption filter | Special |
| `WRITE_SETTINGS` | Adjust brightness, timeout, rotation, font scale, haptics, ringtones | Special |
| `PACKAGE_USAGE_STATS` | Query `UsageStatsManager` & `StorageStatsManager` | Special |
| `USE_BIOMETRIC` | Trigger `BiometricPrompt` verification in Security | Normal |
| `REQUEST_DELETE_PACKAGES` | Launch user-confirmed uninstall prompt in App Manager | Normal |
| `QUERY_ALL_PACKAGES` | List installed apps, permissions, and notification channels | Manifest |

## Privileged Variant (`app/src/privileged/AndroidManifest.xml`)

Adds system/signature-or-privapp declarations used only in AOSP ROM integration:
- `WRITE_SECURE_SETTINGS`
- `MODIFY_PHONE_STATE`
- `FORCE_STOP_PACKAGES`
- `CHANGE_COMPONENT_ENABLED_STATE`
- `MANAGE_USERS`

These permissions are NOT automatically granted just by placing an APK in `/system/priv-app` — see [AOSP_INTEGRATION.md](AOSP_INTEGRATION.md).
