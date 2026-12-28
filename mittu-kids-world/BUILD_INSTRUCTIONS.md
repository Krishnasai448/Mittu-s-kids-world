# Build Instructions — Mittu Kids World

## Requirements
- **JDK**: 17 or newer (Temurin recommended)
- **Android Studio**: Ladybug / Meerkat or newer with AGP 9.x support
- **Android SDK**: `compileSdk 36`, `targetSdk 36`, `minSdk 24`

## Local CLI Builds

### 1. Run Unit & Robolectric Tests
```bash
./gradlew :app:testDebugUnitTest
```

### 2. Build Debug APK
```bash
./gradlew :app:assembleDebug
```
Output APK:
`app/build/outputs/apk/debug/app-debug.apk`

### 3. Build Signed Release APK
Never commit keystores or passwords to Git. Create your own upload key locally:
```bash
keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```
Then build with environment variables:
```bash
export KEYSTORE_PATH="$(pwd)/my-upload-key.jks"
export STORE_PASSWORD="your-store-password"
export KEY_PASSWORD="your-key-password"
./gradlew :app:assembleRelease
```
Output APK:
`app/build/outputs/apk/release/app-release.apk`

## Automated GitHub Actions Build
The workflow `.github/workflows/android-build.yml` runs on every push/pull request and builds:
- Debug APK artifact (`MittuKidsWorld-debug-apk`)
- Signed Release APK artifact (`MittuKidsWorld-release-apk`) when the following repository secrets are configured:
  - `KEYSTORE_BASE64` — base64-encoded `.jks` keystore file
  - `STORE_PASSWORD` — keystore password
  - `KEY_PASSWORD` — key password

## Selected Core Dependencies
Managed centrally in `gradle/libs.versions.toml`:
- Kotlin `2.4.21` / AGP `9.1.1`
- Compose BOM `2026.06.01` + Material 3
- Navigation Compose `2.8.9`
- Room `2.7.0` with KSP `2.3.14`
- DataStore Preferences `1.1.7`
- Coil Compose `2.7.0`
- Robolectric `4.16.1` (pinned to `@Config(sdk = [36])`)
