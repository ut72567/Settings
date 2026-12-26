# Contributing to Settings

Thank you for your interest in contributing to **Settings** (`com.shivansh.settings`).

## Principles

1. **Genuine Functionality Only**: Never add fake toggles, mock hardware readings, or placeholder controls. If Android restricts an API for third-party apps, register it in `:core:capabilities` with the appropriate `CapabilityState` (`PERMISSION_REQUIRED`, `PRIVILEGED_REQUIRED`, `UNSUPPORTED`, or `UNAVAILABLE`).
2. **Privacy First**: No advertisements, no analytics SDKs, no telemetry, and no unnecessary network permissions.
3. **Clean Modular Architecture**: Keep UI screens in `:feature:*` modules, domain logic in `:core:domain`, system adapters in `:core:data`, and shared design tokens in `:core:designsystem`.
4. **No Proprietary Assets**: Do not copy Apple assets, proprietary icons, or AOSP private/hidden API hacks.

## Local & CI Verification

All official APK builds and checks run in GitHub Actions:
- Formatting: `./gradlew ktlintCheck`
- Unit & UI Tests: `./gradlew test testStandaloneDebugUnitTest testPrivilegedDebugUnitTest`
- Android Lint: `./gradlew :app:lintStandaloneDebug :app:lintPrivilegedDebug`
- Standalone & Privileged APKs: `./gradlew :app:assembleStandaloneDebug :app:assemblePrivilegedDebug`

## Pull Request Checklist

- Ensure `ktlintCheck` passes with zero errors.
- Add unit tests for new capability descriptors, repositories, or ViewModels.
- Update `FEATURE_SUPPORT.md` and `PERMISSIONS.md` if adding permissions or capabilities.
- Never commit keystores, passwords, or secrets.
