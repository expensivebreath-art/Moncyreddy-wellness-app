# Moncy Reddy Wellness — Android
Independent Android project, version 1.0.0. The original website and Supabase data are unchanged. This initial app uses a restricted WebView to access the original website; it is not yet a fully independent frontend. WebView has its own login and local storage.

Build with JDK 17, Android SDK 35, Gradle 8.9 and AGP 8.7.3. Run gradle :app:assembleDebug or use Android Studio. GitHub Actions builds a test APK on main pushes and manual dispatch. Download the artifact from Actions. Debug builds are for testing only; use a stable private release signing key for production.

The repository is private. Check for updates opens its Releases page in the browser, where the user can authenticate; no GitHub token is embedded in the APK. A native update manifest and consistently signed releases are pending. Offline synchronization, direct Supabase access, native push, independent redesigned screens and device tests are also pending. The website is a runtime dependency.
