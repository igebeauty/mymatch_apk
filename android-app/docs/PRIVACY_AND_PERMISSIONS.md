# Privacy & Permissions Report

## Manifest Permissions
`AndroidManifest.xml` declares **only one** permission:
- `android.permission.ACCESS_NETWORK_STATE` (normal/non-dangerous permission, no runtime dialog).
  - **Exact purpose:** Checked in `MainActivity.isNetworkAvailable()` solely when the user explicitly taps one of the footer external links (`X`, `Bluesky`, `ige.beauty`), so the app displays a clear offline notice instead of failing silently when offline.

Notably, **`android.permission.INTERNET` is NOT declared**. The Android app cannot initiate background network requests, phone home, download remote code, or transmit telemetry.

## Data Storage & Processing
- **On-device only (`SharedPreferences`, `MODE_PRIVATE`):**
  - `sunsigns_lang`: User's chosen UI language code (`en`, `ar`, `nl`, etc.).
  - `sunsigns_theme`: User's chosen theme (`system`, `light`, `dark`).
- **Collected / Shared Data:** **None.** Zero accounts, zero analytics SDKs, zero crash-reporting SDKs, zero advertising SDKs, zero location/camera/storage/contacts permissions.
- **Website Preservation:** The original static website (`index.html`, `js/ads.js`) remains untouched; this permission isolation applies strictly to the native Android app.

## Draft Privacy Policy Copy (For `https://partner.ige.beauty/privacy.html`)
> **Privacy Policy — My Match Android App**
> My Match works 100% offline. The Android application does not collect, store, transmit, or share any personal information, usage analytics, device identifiers, or crash logs. Your chosen language and appearance theme are saved strictly locally on your device using Android SharedPreferences and are never sent anywhere. The app contains no advertisements and no third-party tracking SDKs. Tapping external social links (X, Bluesky, or ige.beauty) opens your device's web browser, which is governed by those websites' own privacy policies. Contact: `info@ige.beauty`.
