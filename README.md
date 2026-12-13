# Moncy Wellness Android — 1.1.0
Separate native home and settings. Online diary, health and planner currently use the existing website via restricted WebView. Native theme changes the home background only. Original website and Supabase records are unchanged. Direct native synchronization requires an authenticated API and review of database policies.

## Build
Actions → Android debug APK → Artifacts. Debug signing keys may differ between builds. Save drafts before uninstalling any incompatible debug build.

## Permanent signing (one-time owner setup)
On a trusted PC with JDK 17:
```
keytool -genkeypair -v -keystore moncy-release.jks -alias moncy -keyalg RSA -keysize 2048 -validity 10000
```
Keep a secure backup of the key. In PowerShell:
```
[Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path .\moncy-release.jks)))
```
Set repository Actions secrets MONCY_KEYSTORE_BASE64, MONCY_STORE_PASSWORD, MONCY_KEY_ALIAS (moncy), MONCY_KEY_PASSWORD. Never commit the keystore or passwords. Run the manual Publish signed Android release workflow on main. It builds, verifies and publishes Moncy-Wellness.apk. Future releases must use the same key and increment versionCode and versionName. Android must approve updates. Check for updates uses public GitHub Releases API and displays the download link for a newer version. No GitHub token is embedded.

Pending: actual device tests, authenticated native sync, offline synchronization, native push, premium independent online screens.
