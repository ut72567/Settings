# Feature Support Matrix

| Feature | Standalone Mode | Privileged Mode (ROM Integrated) | Notes |
|---|---|---|---|
| Home & Search (aliases/keywords) | Available | Available | Room recent search history |
| Wi-Fi Status & Diagnostics | Available (Location perm for SSID) | Available | Direct toggle requires privileged; standalone opens `Settings.Panel.ACTION_WIFI` |
| Bluetooth Status & Paired List | Available (`BLUETOOTH_CONNECT` API 31+) | Available | Direct toggle works < API 33 or privileged; API 33+ opens system Bluetooth |
| Mobile Network & SIM Info | Available (`READ_PHONE_STATE`) | Available | Read-only hardware & carrier telemetry |
| Airplane Mode / Hotspot | Read state + system screen | Direct capable | Android blocks third-party direct toggles |
| VPN & Ethernet Status | Available | Available | Active transport, interface, IPv4, DNS, gateway |
| Brightness / Adaptive / Timeout / Rotation / Font Scale | Available (`WRITE_SETTINGS`) | Available | Genuine `Settings.System` writes |
| Dark / Light / Auto Theme & Dynamic Color | Available | Available | Persisted in DataStore; system schedule launches system Display |
| Display Hardware Info (Refresh rate, Resolution, DPI) | Available | Available | Read from `DisplayManager` & `Configuration` |
| Night Light / Color Correction / Inversion / AOD | Read state + system screen | Direct capable | Honest capability banners |
| Volume Sliders & Ringer Mode | Available | Available | Genuine `AudioManager` stream controls |
| Ringtones / Notification / Alarm Pickers | Available (`WRITE_SETTINGS`) | Available | `RingtoneManager.ACTION_RINGTONE_PICKER` |
| Do Not Disturb & Focus Profiles | Available (`NOTIFICATION_POLICY_ACCESS`) | Available | Integrated with `NotificationManager` & Room |
| App Notification Channels | Available | Available | Launches per-app system channel settings |
| Notification History | API 30+ system screen | Available | Unsupported on API 29 |
| Privacy Audit & Dashboard | Available | Available | Audits granted permissions across installed user apps |
| Security & Biometrics | Available | Available | Live `BiometricPrompt`, encryption, lock & device admins |
| Battery Telemetry & App Usage | Available (`PACKAGE_USAGE_STATS` for per-app) | Available | Real `BatteryManager` sticky broadcast |
| Storage Volumes, Breakdown & Cleanup Advisor | Available (`PACKAGE_USAGE_STATS` for categories) | Available | Explicit confirmation required; zero auto-deletion |
| Application Manager | Available | Available (+ force-stop/disable) | Search, filter, inspect, open, uninstall |
| Accessibility Overview | Available | Available | Never silently enables any accessibility service |
| General & Developer Info | Available | Available | Read-only ADB/build/OpenGL/ABI info |
| About Device & 7-Tap Identity Presentation | Available | Available | Visual in-app presentation only; hardware specs kept separate |
