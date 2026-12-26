# Roadmap

## Completed (v1.0.0)
- Clean Architecture + MVVM across 23 Gradle modules.
- Original iOS 27-inspired grouped design system (light, dark, dynamic colors, zero emojis).
- Centralized `CapabilityEngine` with 5 runtime capability states.
- Full implementation of Connectivity, Display, Sound, Notifications & Focus, Privacy, Security, Battery, Storage, Applications, Accessibility, General, Developer Info, About Device, and Search.
- Hidden 7-tap Identity Presentation profile customization (`Settings -> General -> About -> Model Number`) with verified model-matched storage catalog, persistence, and reset.
- Standalone and Privileged build variants + AOSP integration templates.
- GitHub Actions CI, APK build, and Release pipelines.

## Planned
- Privileged direct toggles for Airplane Mode, Hotspot, Night Light, and App Force-Stop backed by platform-signed AOSP service bindings.
- Extended per-channel notification preview and DND schedule time-pickers.
- Tablet dual-pane master-detail navigation layout for `sw600dp+` screens.
- Automated instrumentation tests on GitHub Actions Android Emulator (`reactivecircus/android-emulator-runner`).
