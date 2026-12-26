# Security Policy

## Scope & Guarantees

**Settings** (`com.shivansh.settings`) is an independent, open-source Android Settings application licensed under GPL-3.0.

### Privacy & Security Commitments

- **Zero Telemetry**: No analytics, crash reporters, ads, or background network services.
- **No Hidden Privilege Escalation**: Never silently enables Accessibility Services, Device Administrators, USB/Wireless Debugging, or resets user data.
- **Explicit User Confirmation**: Destructive actions (app uninstallation, storage cleanup review, reset screens) require explicit user confirmation and delegate to authorized Android system flows.
- **Local Presentation Profile Isolation**: The hidden Identity Presentation feature (`Settings -> General -> About -> Model Number`, 7 taps) strictly alters visual presentation inside this app's UI only. It never modifies `Build.*` properties, system properties, device identifiers, other apps, websites, or Play Integrity / hardware attestation.

### Signing & Secrets

- No signing keystores, passwords, or API keys are stored in source control.
- Release signing in GitHub Actions uses repository Secrets (`SIGNING_KEYSTORE_BASE64`, `SIGNING_KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`).

### Reporting Vulnerabilities

Please open a private security advisory on the GitHub repository (`https://github.com/ut72567/Settings/security/advisories`) with reproduction steps and affected Android version / variant (`standalone` vs `privileged`).
