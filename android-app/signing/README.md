# Android App Signing Guide

`app/build.gradle.kts` reads release signing credentials either from:
1. `android-app/signing/keystore.properties` (git-ignored), or
2. Environment variables (`MYMATCH_KEYSTORE_PATH`, `MYMATCH_KEYSTORE_PASSWORD`, `MYMATCH_KEY_ALIAS`, `MYMATCH_KEY_PASSWORD`).

If neither is provided, Gradle produces an unsigned release APK/AAB without failing the build (ideal for F-Droid reproducible/signing servers).

## Generate a Production Upload Keystore (Run Locally)

Keep the `.jks` file and passwords outside the repository (or verify they match `.gitignore` before running `git status`).

```bash
keytool -genkeypair -v \
  -keystore ~/keystores/my-match-upload.jks \
  -alias mymatch \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -dname "CN=My Match, OU=Mobile, O=ige.beauty, C=NL"
```

## Configure Local Signing

Option A — properties file:
```bash
cp signing/keystore.properties.example signing/keystore.properties
# Edit signing/keystore.properties with your local path and passwords
```

Option B — environment variables (recommended in CI):
```bash
export MYMATCH_KEYSTORE_PATH="$HOME/keystores/my-match-upload.jks"
export MYMATCH_KEYSTORE_PASSWORD="your-store-password"
export MYMATCH_KEY_ALIAS="mymatch"
export MYMATCH_KEY_PASSWORD="your-key-password"
```

## Verify Signatures

```bash
$ANDROID_HOME/build-tools/35.0.0/apksigner verify --verbose --print-certs \
  app/build/outputs/apk/play/release/app-play-release.apk
```
