# AOSP Custom ROM Integration

The `privileged` product flavor (`:app:assemblePrivilegedRelease` / `:app:assemblePrivilegedDebug`) is prepared for legitimate integration into AOSP-based custom ROMs.

## Important Platform Requirements

1. **Installing into `/system/priv-app` alone is NOT sufficient.** Android enforces two separate checks:
   - **Privileged Permission Allowlist**: Every `signature|privileged` permission declared in `app/src/privileged/AndroidManifest.xml` must be allowlisted in `/system/etc/permissions/` (or `/system_ext/etc/permissions/`).
   - **Platform Signature**: `signature`-only permissions (such as `MODIFY_PHONE_STATE`, `FORCE_STOP_PACKAGES`, or `CHANGE_COMPONENT_ENABLED_STATE` depending on AOSP API level) require the APK to be signed with the ROM's `platform` key (`LOCAL_CERTIFICATE := platform` / `certificate: "platform"`).

2. **Included Integration Templates (`aosp/`)**:
   - `aosp/privapp-permissions-com.shivansh.settings.xml` — Privapp permission allowlist XML.
   - `aosp/Android.bp` — Soong build definition (`android_app_import` + `prebuilt_etc`).
   - `aosp/Android.mk` — Legacy Make build definition.

## Integrating into an AOSP Source Tree

1. Copy the privileged APK (`Settings-privileged-release.apk`) and `aosp/*` into `packages/apps/ShivanshSettings/` in your ROM tree.
2. Add `ShivanshSettings` and `privapp-permissions-com.shivansh.settings.xml` to `PRODUCT_PACKAGES` in your device/product `.mk` file.
3. If replacing the stock AOSP Settings app, `Android.bp` includes `overrides: ["Settings"]`. Ensure your ROM's intents (`android.settings.SETTINGS`) and `privapp-permissions` pass `privapp_permissions.py` validation during build.
4. Keep `com.shivansh.settings` cleanly signed with your ROM's `platform` certificate during the AOSP build.
