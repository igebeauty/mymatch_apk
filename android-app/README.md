# My Match — Native Android App (`beauty.ige.mymatch`)

Native Kotlin Android application for **My Match** (`https://partner.ige.beauty/`), built for both **Google Play Store** (`play` product flavor) and **F-Droid** (`fdroid` product flavor) using the **13th zodiac sign (Ophiuchus)** as the central brand identity.

## Directory Structure

- `app/` — Native Android app source (`minSdk 24`, `targetSdk 35`, Kotlin + AndroidX + Material 3)
  - `src/main/assets/data/zodiac_bundle.json` — Offline data bundle exported from the website JS sources (16 languages, 12 signs, 100% deterministic)
  - `src/main/java/beauty/ige/mymatch/` — `MyMatchApp`, `MainActivity`, `data/ZodiacModels`, `data/ZodiacRepository`, `ui/ZodiacWheelView`, `ui/CompatRingView`, `ui/CompatBarView`, `ui/Modals`
  - `src/test/java/beauty/ige/mymatch/ZodiacRepositoryTest.kt` — JVM unit tests covering all 16 languages, 12 signs, compatibility scoring, birthday lookup, date formatting, and deep links
- `scripts/export-data.mjs` — Regenerates `zodiac_bundle.json` from `translate/*.js` and `signs/zodiac-data.js`
- `assets/` — Scalable vector & PNG source artwork (13th sign Ophiuchus emblem, splash icon, monochrome icon, legacy mipmaps, Play Store 512×512 icon, 1024×500 feature graphic, F-Droid 512×512 icon)
- `fastlane/metadata/android/en-US/` — Fastlane / F-Droid store descriptions, changelog, icon, feature graphic, and screenshot capture instructions
- `metadata/fdroid/beauty.ige.mymatch.yml` — F-Droid metadata recipe
- `metadata/playstore/` — Google Play Store listing & Data Safety compliance checklist
- `signing/` — Release keystore template and signing instructions (no secrets committed)
- `docs/` — Architecture audit, privacy/permissions, dependencies/licenses, local build & signing guide, testing report, and store publishing checklist

## Quick Start on Your Local Machine

See [`docs/BUILD_AND_SIGNING.md`](docs/BUILD_AND_SIGNING.md) for complete setup, unit tests, lint, debug/release APKs, Play AAB bundle, and ADB installation commands.
