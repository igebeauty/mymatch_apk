# Testing & Verification Report

## Automated Checks Verified in Workspace
1. **Offline Data Bundle Export (`node android-app/scripts/export-data.mjs`):**
   - Verified 16 languages and 12 sun signs exported cleanly into `android-app/app/src/main/assets/data/zodiac_bundle.json` (354 KB).
2. **JVM Unit Tests (`./gradlew testPlayDebugUnitTest testFdroidDebugUnitTest`):**
   - **Passed (5/5 test suites in `ZodiacRepositoryTest.kt` across both `play` and `fdroid` flavors):**
     - `all16LanguagesAnd12SignsPresentWithCompleteData`: verifies all 16 languages, localized months/elements/qualities/theme labels, 5 positive traits, and 5 negative traits for all 12 signs.
     - `birthdayLookupMatchesWebsiteDateRangesExactly`: verifies Aries–Pisces date boundaries including year-boundary Capricorn (`12/25` and `1/5`).
     - `compatibilityPercentageAndReadingsMatchWebsiteLogic`: verifies match % parity (`98%`, `94%`, `90%`, `85%`, `81%`, `74%`) and template variable substitution.
     - `dateRangeFormattingFollowsLocaleConventions`: verifies English, German, Japanese, and Dutch date formatting.
     - `deepLinkParsingAndFallbacksAreSafe`: verifies `partner`, `matches`, `home`, case-insensitivity, and invalid sign fallbacks.
3. **Graphic Assets Inspection:**
   - Visually verified `ophiuchus-emblem-512.png`, `app-icon-512.png`, `splash-icon-512.png`, `feature-graphic-1024x500.png` (`1024 × 500`), and legacy launcher mipmaps (`48px`–`192px`).
4. **Root Web App (`npm run build`, `npm run lint`, Vite dev server on port 3000):**
   - Confirmed original website remains untouched, compiles cleanly, passes `tsc --noEmit`, and serves HTTP 200 on port 3000.

## Known Environment Limitations (Requires Local Run)
- **Full APK/AAB Packaging & Android Lint (`assemblePlayDebug`, `assemblePlayRelease`, `bundlePlayRelease`, `assembleFdroidRelease`, `lintPlayRelease`):**
  - The cloud sandbox was capped at **4 GB RAM with 0 swap**, causing AGP DEX/R8/Lint processes to time out (`RPC::DEADLINE_EXCEEDED`). Run those Gradle tasks locally following `docs/BUILD_AND_SIGNING.md` (or via `.github/workflows/android-build.yml`).
- **On-Device / Emulator Runtime & UI Screenshots:**
  - The headless sandbox had no Android Emulator / KVM hardware. Perform manual QA on an Android device or emulator before release:
    - Android 12+ and Android 7–11 splash screen transition
    - Home wheel vertical drag inertia, up/down steppers, haptics (`CLOCK_TICK`), and TalkBack labels
    - Portrait, landscape, split-screen, and tablet layout responsiveness
    - Light / Dark / System theme toggling without state loss
    - Arabic (`ar`) RTL mirroring across top bar, wheel card, horizontal sign strip, match meter, and traits
    - Airplane-mode offline notice when tapping footer links (`X`, `Bluesky`, `ige.beauty`)
    - Native Android Share sheet (`Intent.ACTION_SEND`) and deep links (`https://partner.ige.beauty/?view=partner&sign=aries&partner=leo`)
    - Capture 4 real screenshots for Play Store & Fastlane (`fastlane/metadata/android/en-US/images/phoneScreenshots/README.md`)
