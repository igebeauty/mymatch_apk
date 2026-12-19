# Google Play Data Safety & Policy Compliance Checklist

## Data Safety Questionnaire Answers
Based strictly on the `beauty.ige.mymatch` codebase:

- **Does your app collect or share any of the required user data types?** `No`
- **Is all of the user data collected by your app encrypted in transit?** `N/A — no user data is collected or transmitted`
- **Data stored locally on-device only:**
  - Language preference (`sunsigns_lang`) and theme preference (`sunsigns_theme`) stored privately inside Android `SharedPreferences` (`Context.MODE_PRIVATE`). Never leaves the device.
- **Third-party SDKs / Analytics / Ad Networks:** None. Only AndroidX, Material Components, and Kotlin Standard Library are compiled.
- **Permissions declared:** `ACCESS_NETWORK_STATE` only (used strictly to show an offline notice before launching external social links in the user's browser). Notice `android.permission.INTERNET` is **not** declared.
- **Ads declaration in Play Console:** **No, my app does not contain ads.** *(The website's `js/ads.js` remote HTML/script loader was intentionally removed from the Android app.)*

## Items Requiring Owner Action Before Submission

1. **Privacy Policy URL (`https://partner.ige.beauty/privacy.html`)**:
   - Google Play requires a live, publicly accessible Privacy Policy URL even for zero-collection apps.
   - Use the summary in `android-app/docs/PRIVACY_AND_PERMISSIONS.md` to publish a short static privacy page on `partner.ige.beauty`.
2. **Support / Contact Email**:
   - Confirm `info@ige.beauty` is monitored for Play Console user support and policy notices.
3. **Target Audience & Content Rating (IARC)**:
   - Complete the Play Console Content Rating questionnaire honestly (General / Teen lifestyle & relationship horoscope reading; no user-generated content, no real-money transactions, no gambling).
4. **Play App Signing & Production Upload Key**:
   - Re-build `bundlePlayRelease` using your private upload keystore (`signing/README.md`) rather than any debug/test key.
5. **Android App Links Verification (Optional Enhancement)**:
   - `AndroidManifest.xml` handles `https://partner.ige.beauty` links. To make Android auto-open the app without showing a domain chooser dialog, upload `https://partner.ige.beauty/.well-known/assetlinks.json` containing your Play App Signing SHA-256 certificate fingerprint.
6. **Real Device Screenshots**:
   - Capture at least 4 screenshots from a physical Android device or Android Studio Emulator (minimum 320px side, recommended 1080×2400 phone + tablet landscape) following `fastlane/metadata/android/en-US/images/phoneScreenshots/README.md`.
