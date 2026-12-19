# Publishing Guide: Google Play Store & F-Droid

## 1. Google Play Store Submission
1. **Publish a Static Privacy Policy Page** on `https://partner.ige.beauty/privacy.html` using the copy in `docs/PRIVACY_AND_PERMISSIONS.md`.
2. **Build & Sign Production AAB** on your local machine (`./gradlew bundlePlayRelease` -> `app/build/outputs/bundle/playRelease/app-play-release.aab`).
3. **Upload Store Graphics & Listing Copy** from `metadata/playstore/listing-en-US.md`:
   - App Icon (`512 × 512`): `assets/playstore/app-icon-512.png`
   - Feature Graphic (`1024 × 500`): `assets/playstore/feature-graphic-1024x500.png`
   - Phone Screenshots (at least 4 real captures): captured locally using `fastlane/metadata/android/en-US/images/phoneScreenshots/README.md`.
4. **Complete Play Console Declarations**:
   - **Data Safety:** Select "No" to user data collection/sharing (details in `metadata/playstore/DATA_SAFETY_AND_COMPLIANCE.md`).
   - **Ads:** Select "No, my app does not contain ads."
   - **App Access:** All functionality works offline without login credentials.
   - **Content Rating (IARC):** Complete questionnaire for Lifestyle / Astrology.
   - **Contact Email:** Confirm `info@ige.beauty`.
5. **Optional App Links Verification:** Once Play App Signing generates your SHA-256 fingerprint, publish `https://partner.ige.beauty/.well-known/assetlinks.json` so web URLs open directly in the app.

## 2. F-Droid Submission
1. **Push to a Public Git Repository** (include `android-app/`, `LICENSE`, `fastlane/`, and exclude `local.properties` and any keystores).
2. **Update `android-app/metadata/fdroid/beauty.ige.mymatch.yml`:**
   - Replace `OWNER_TBD` in `SourceCode`, `IssueTracker`, `Changelog`, and `Repo` with your repository URL.
   - Add your 4 captured screenshots into `fastlane/metadata/android/en-US/images/phoneScreenshots/`.
3. **Tag Release `v1.0.0`:**
   ```bash
   git tag v1.0.0 && git push origin v1.0.0
   ```
4. **Verify FOSS Cleanliness:**
   - Run `./gradlew assembleFdroidRelease` and confirm the build succeeds with **no** `signing/keystore.properties` present, and that `fdroid` APK includes zero proprietary SDKs or encrypted `dependenciesInfo` blocks (`dependenciesInfo { includeInApk = false }`).
5. **Submit Merge Request to `fdroid/fdroiddata`** adding `beauty.ige.mymatch.yml` (verify locally with `fdroid lint beauty.ige.mymatch` if `fdroidserver` is installed).
