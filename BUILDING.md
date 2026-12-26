# Building

All official builds run automatically on **GitHub Actions** so you never need a local PC or Android Studio.

## GitHub Actions Workflows

1. **Android CI (`.github/workflows/android-ci.yml`)**
   - Triggers on push/PR to `main` and manual `workflow_dispatch`.
   - Runs `ktlintCheck`, unit & Robolectric Compose UI tests, Android Lint (`lintStandaloneDebug`, `lintPrivilegedDebug`), and assembles both debug APKs.
   - Uploads test reports, lint HTML reports, and downloadable APK artifacts.

2. **Build APKs (`.github/workflows/build-apks.yml`)**
   - Triggers on push to `main` and `workflow_dispatch` (choose `all`, `debug`, or `release`).
   - Produces both `standalone` and `privileged` APKs.
   - If release signing secrets are configured (`SIGNING_KEYSTORE_BASE64`, `SIGNING_KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`), signs release APKs; otherwise outputs clearly labeled `release-unsigned` APKs alongside debug-signed APKs.

3. **Release (`.github/workflows/release.yml`)**
   - Triggers on version tags (`v*`) or manual `workflow_dispatch`.
   - Verifies tests & lint, builds all variants, and publishes a GitHub Release with APK and AOSP integration assets.

## Build Variants

- `standaloneDebug` / `standaloneRelease` — Ordinary installable APK using public Android APIs.
- `privilegedDebug` / `privilegedRelease` — Privileged AOSP ROM integration APK with system permission declarations.

## Local Build (Optional)

With JDK 17 and Android SDK Platform 35 + Build Tools 35.0.0 installed:

```bash
./gradlew ktlintCheck
./gradlew testStandaloneDebugUnitTest testPrivilegedDebugUnitTest
./gradlew :app:lintStandaloneDebug :app:lintPrivilegedDebug
./gradlew :app:assembleStandaloneDebug :app:assemblePrivilegedDebug
```
