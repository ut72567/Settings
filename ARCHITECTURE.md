# Architecture

**Settings** follows **Clean Architecture + MVVM** across a modular Gradle multi-project layout targeting Android 10 (API 29) through Android 15 (API 35).

## Module Graph

```
:app
 ├── :core:model          (Pure Kotlin domain models, CapabilityId/State, PermissionChecker interface)
 ├── :core:common         (Dispatchers, formatters, SystemIntentLauncher, UiState)
 ├── :core:permissions    (AndroidPermissionChecker runtime & special permission checks)
 ├── :core:capabilities   (CapabilityRegistry & CapabilityEngine resolving runtime availability)
 ├── :core:data           (Room database, DataStore preferences, ModelCatalog, 11 Android repositories)
 ├── :core:domain         (SearchSettingsUseCase, ManageIdentityProfileUseCase)
 ├── :core:designsystem   (iOS 27-inspired grouped cards, hairline dividers, squircle badges, themes)
 └── :feature:*           (13 independent Jetpack Compose feature modules + ViewModels)
```

## Feature Modules

- `:feature:home` — Main Settings entry screen with live summaries and search bar.
- `:feature:search` — Alias/keyword-aware search engine with Room-backed recent queries.
- `:feature:connectivity` — Wi-Fi, Bluetooth, Mobile/SIM, Airplane Mode, Hotspot, VPN, Ethernet, Diagnostics.
- `:feature:display` — Brightness, Adaptive Brightness, Timeout, Rotation, Font Size, Theme, Panel specs.
- `:feature:sound` — Stream volumes, Ringer mode, Ringtone/Notification/Alarm pickers, Haptics, DND.
- `:feature:notifications` — App notification channels, DND status, Lock screen, History, Focus profiles.
- `:feature:privacy` — Permission audit across user apps, Privacy Dashboard, Special App Access.
- `:feature:security` — Screen lock, BiometricPrompt verification, Encryption, Device Admins.
- `:feature:battery` — Telemetry (%, charging, temperature, voltage, tech, health), Battery Saver, App usage.
- `:feature:storage` — Internal/External volumes, StorageStatsManager categories, Cleanup Advisor.
- `:feature:applications` — Installed app list, search, filter, app details, open, uninstall, permissions.
- `:feature:accessibility` — TalkBack, Captions, Magnification, Color Correction/Inversion, Services list.
- `:feature:general` — Language, Date & Time, Keyboards, Default Apps, Gestures, Reset, Developer Info.
- `:feature:about` — Real hardware/OS specs + 7-tap `Model Number` trigger.
- `:feature:identity` — Hidden visual presentation profile editor with model-matched storage catalog.

## Capability Engine

Every system feature registers a `CapabilityDescriptor` in `CapabilityRegistry` specifying:
- Minimum Android SDK (`minSdk`)
- Runtime permissions (`requiredPermissions`)
- Special app access (`SpecialPermission`)
- Required hardware (`requiredHardware`)
- Privileged requirement (`requiresSystemPrivilege`, `worksInStandalone`)
- User confirmation requirement (`requiresUserConfirmation`)

`CapabilityEngine.evaluate(CapabilityId)` returns `AVAILABLE`, `PERMISSION_REQUIRED`, `PRIVILEGED_REQUIRED`, `UNSUPPORTED`, or `UNAVAILABLE`, driving honest UI banners and controls.
