# Changelog

All notable changes to **Settings** (`com.shivansh.settings`) are documented in this file.

## [1.0.0] - 2026-12-26

### Added
- Multi-module Clean Architecture + MVVM project structure (`:app`, 7 `:core:*` modules, 15 `:feature:*` modules).
- Original iOS 27-inspired Jetpack Compose design system with light/dark/dynamic themes and responsive grouped cards.
- Centralized `CapabilityEngine` evaluating SDK version, runtime permissions, special access, hardware features, and privileged availability.
- Genuine system integrations across Connectivity, Display, Sound & Haptics, Notifications & Focus, Privacy, Security (`BiometricPrompt`), Battery, Storage, Application Manager, Accessibility, General, Developer Info, and About Device.
- Keyword and alias-aware Search with Room-persisted recent search history.
- Hidden 7-tap `Model Number` Identity Presentation customization screen with verified model-matched storage options, persistent DataStore storage, save-and-close flow, and full reset.
- Separate `standalone` and `privileged` Gradle product flavors plus AOSP integration files (`aosp/`).
- Automated GitHub Actions pipelines for CI verification, APK builds, and tagged releases.
