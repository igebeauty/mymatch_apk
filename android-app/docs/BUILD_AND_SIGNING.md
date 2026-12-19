# Local Build & Signing Instructions

Use these steps on a local machine (macOS, Linux, or Windows) with at least **8 GB RAM** to compile, test, sign, and verify every Play Store and F-Droid deliverable from `android-app/`.

## 1. Prerequisites
- **JDK 17** (`openjdk-17` or JetBrains/Temurin 17; `java -version`)
- **Android Studio** (or Android SDK Command-Line Tools) with:
  - `platforms;android-35`
  - `build-tools;35.0.0`
  - `platform-tools` (`adb`)
- Optional (only if you edit website `translate/*.js` or `signs/zodiac-data.js`): **Node.js 18+** (`node android-app/scripts/export-data.mjs`)

Make sure `ANDROID_HOME` (or `android-app/local.properties` pointing to your local SDK path, never committed) is configured:
```bash
# macOS default: ~/Library/Android/sdk
# Linux default: ~/Android/Sdk
# Windows default: %LOCALAPPDATA%\Android\Sdk
echo "sdk.dir=$HOME/Android/Sdk" > android-app/local.properties
```

## 2. Optional: Boost Gradle Speed on >=8 GB Machines
`android-app/gradle.properties` defaults to conservative memory settings (`-Xmx1024m`, `daemon=false`) for small containers. Locally you may run with `--daemon` or raise `-Xmx2048m` for faster builds.

## 3. Create Your Production Upload Keystore
Store your keystore outside the git repository:
```bash
mkdir -p ~/keystores
keytool -genkeypair -v \
  -keystore ~/keystores/my-match-upload.jks \
  -alias mymatch \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -dname "CN=My Match, OU=Mobile, O=ige.beauty, C=NL"
```

Then either configure `android-app/signing/keystore.properties` (git-ignored):
```bash
cp android-app/signing/keystore.properties.example android-app/signing/keystore.properties
# Edit storeFile, storePassword, keyAlias, keyPassword
```
Or export environment variables in your shell:
```bash
export MYMATCH_KEYSTORE_PATH="$HOME/keystores/my-match-upload.jks"
export MYMATCH_KEYSTORE_PASSWORD="YOUR_STORE_PASSWORD"
export MYMATCH_KEY_ALIAS="mymatch"
export MYMATCH_KEY_PASSWORD="YOUR_KEY_PASSWORD"
```

## 4. Run Tests, Lint & Build Deliverables
From inside `android-app/` (use `.\gradlew.bat` on Windows):

```bash
# 1) JVM Unit Tests (16 languages, 12 signs, compatibility scoring, birthday lookup, deep links)
./gradlew testPlayDebugUnitTest testFdroidDebugUnitTest

# 2) Android Lint
./gradlew lintPlayRelease lintFdroidRelease

# 3) Debug APK (Google Play flavor)
./gradlew assemblePlayDebug

# 4) Signed Release APK (Google Play flavor — for sideloading/QA)
./gradlew assemblePlayRelease

# 5) Signed Android App Bundle (.aab — upload this to Google Play Console)
./gradlew bundlePlayRelease

# 6) Release APK (F-Droid FOSS flavor — clean unsigned/reproducible or signed for local testing)
./gradlew assembleFdroidRelease
```

## 5. Locate & Verify Outputs
Generated artifacts are written under `android-app/app/build/outputs/`:
- Play Debug APK: `app/build/outputs/apk/play/debug/app-play-debug.apk`
- Play Release APK: `app/build/outputs/apk/play/release/app-play-release.apk`
- Play Release AAB: `app/build/outputs/bundle/playRelease/app-play-release.aab`
- F-Droid Release APK: `app/build/outputs/apk/fdroid/release/app-fdroid-release.apk`

Verify signatures and inspect AAB/APK certificates:
```bash
# Verify APK v2/v3 signature
$ANDROID_HOME/build-tools/35.0.0/apksigner verify --verbose --print-certs \
  app/build/outputs/apk/play/release/app-play-release.apk

# Verify AAB signature
jarsigner -verify -verbose -certs \
  app/build/outputs/bundle/playRelease/app-play-release.aab
```

## 6. Install & Smoke-Test via ADB
Connect an Android phone (USB Debugging enabled) or launch an Android 12+ Emulator in Android Studio:
```bash
adb install -r app/build/outputs/apk/play/release/app-play-release.apk
adb shell am start -n beauty.ige.mymatch/.MainActivity

# Test deep link routing directly:
adb shell am start -a android.intent.action.VIEW \
  -d "https://partner.ige.beauty/?view=partner&sign=aries&partner=leo" \
  beauty.ige.mymatch
```
