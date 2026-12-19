# Architecture Decision & Website Audit

## 1. Website Audit Summary
Inspected files across the existing web app (`index.html`, `css/style.css`, `js/*.js`, `signs/zodiac-data.js`, `translate/*.js`):
- **Tech Stack:** Pure static HTML/CSS/vanilla JS SPA (bundled/copied via Vite cleanly for static hosting, zero backend server, zero REST APIs, zero database).
- **Views & User Flows:**
  1. **Home Wheel:** Interactive 3D-style 12-sign wheel selector + up/down steppers + active sign readout (`dates · element · planet`) + primary CTA + Birthday Sign Finder modal.
  2. **Matches Discovery:** Horizontal 12-sign top strip + active sign hero profile (icon, name, archetype, dates, element, planet, quality, love essence) + Top 3 ranked partner cards (`01–03. Best Match`, compatibility %, meter bar, concise match summary) + 12-sign `"Curious about another sign?"` explorer grid.
  3. **Partner Detail:** Orbital pair hero (`Self — % — Partner`) + `"Why {mySign} & {partnerSign} Are a Great Match"` + `"Harmony Note"` + `"How {partnerSign} Loves"` + `"The Two Sides of {partnerSign}"` (5 positive + 5 shadow traits) + Partner's 3 Best Matches + cross-navigation actions.
  4. **Settings Modal:** Theme (`System`, `Light`, `Dark`) and 16 languages (`en`, `nl`, `fr`, `es`, `de`, `it`, `pt`, `ru`, `bg`, `pl`, `tr`, `zh`, `hi`, `ar` RTL, `ja`, `ko`) persisted locally.
- **External Integrations & Compatibility Findings:**
  - Social links (`https://x.com/beauty_ige`, `https://bsky.app/profile/ige.bsky.social`, `https://ige.beauty`) open in the user's browser.
  - `js/ads.js` fetches remote HTML from `https://ads.ige.beauty/pp/ads.html` and executes third-party `<script>` tags dynamically.

## 2. Architecture Decision: 100% Native Kotlin Android App
- **Chosen Approach:** Native Kotlin Android application (`AndroidX`, `Material 3`, custom `Canvas` views, `core-splashscreen`) backed by an offline JSON bundle (`zodiac_bundle.json`) deterministically exported from the website JS files via `node scripts/export-data.mjs`.
- **Why Not WebView or TWA?**
  - **TWA:** Requires live internet + Digital Asset Links verification and cannot run offline out-of-the-box; disqualified for F-Droid.
  - **WebView Wrapper:** Feels less responsive, uses heavier memory on rotation/3D wheel rendering, complicates native back stack/haptics/accessibility, and risks Play Store rejection for thin web wrappers.
  - **Native Kotlin + Offline Bundle:** Works 100% offline, uses **zero `INTERNET` permission**, adds native `HapticFeedbackConstants.CLOCK_TICK` wheel feedback, native `Intent.ACTION_SEND` sharing, `OnBackPressedDispatcher` back navigation, `AppCompatDelegate` DayNight switching, RTL mirroring for Arabic, responsive multi-column phone/landscape/tablet layouts, and uses 100% open-source AndroidX libraries (F-Droid compliant).

## 3. Intentionally Adapted Behavior (Android vs. Website)
| Feature | Website | Native Android App | Rationale |
| :--- | :--- | :--- | :--- |
| Data Source | Inline `<script>` globals (`translate/*.js`, `signs/zodiac-data.js`) | `assets/data/zodiac_bundle.json` (354 KB) via `export-data.mjs` | Zero network latency, 100% offline parity across all 16 languages |
| Dynamic Ads (`js/ads.js`) | Fetches `ads.ige.beauty/pp/ads.html` & injects `<script>` | **Omitted** | Fetching/running remote executable JS violates F-Droid policy and Play Store Malicious Behavior / SDK policies |
| Sharing | Browser URL copy | Native Android `Intent.ACTION_SEND` share sheet | Uses localized summary + deep link (`https://partner.ige.beauty/...`) |
| Theme & Language Storage | `localStorage` (`sunsigns_lang`, `sunsigns_theme`) | `SharedPreferences` (`Context.MODE_PRIVATE`) + `AppCompatDelegate` | Instant startup theme without flash |
