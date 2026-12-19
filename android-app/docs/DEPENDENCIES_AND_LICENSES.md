# Dependencies & Open-Source Licenses

All runtime dependencies in `android-app/app/build.gradle.kts` are open-source and identical across both `play` and `fdroid` product flavors, with zero proprietary Google Play Services, Firebase, AdMob, or analytics blobs.

| Artifact | Version | License | Usage in App |
| :--- | :--- | :--- | :--- |
| `androidx.core:core-ktx` | `1.15.0` | Apache-2.0 | Edge-to-edge WindowCompat, ViewCompat insets, ContextCompat |
| `androidx.appcompat:appcompat` | `1.7.0` | Apache-2.0 | `AppCompatActivity`, `AppCompatDelegate` DayNight theme switching |
| `com.google.android.material:material` | `1.12.0` | Apache-2.0 | Material 3 base theme (`Theme.Material3.DayNight.NoActionBar`), `Snackbar` |
| `androidx.core:core-splashscreen` | `1.0.1` | Apache-2.0 | Official Android 12+ & backward-compatible SplashScreen API (`installSplashScreen`) |
| `androidx.activity:activity-ktx` | `1.9.3` | Apache-2.0 | `OnBackPressedCallback` back stack integration |
| `androidx.recyclerview:recyclerview` | `1.3.2` | Apache-2.0 | AndroidX UI dependency |
| `androidx.constraintlayout:constraintlayout` | `2.2.0` | Apache-2.0 | AndroidX UI dependency |
| `junit:junit` *(testImplementation)* | `4.13.2` | EPL-1.0 | JVM unit tests only (not packaged in APK/AAB) |
| `org.json:json` *(testImplementation)* | `20240303` | JSON License *(test-only)* | Parses `zodiac_bundle.json` inside JVM unit tests (not packaged in APK/AAB; runtime uses Android framework `org.json`) |

## Build & Reproducibility Settings
- **Project License:** MIT (`android-app/LICENSE`)
- **Gradle Dependency Signing Metadata Disabled:** `dependenciesInfo { includeInApk = false; includeInBundle = false }` in `app/build.gradle.kts` prevents encrypted Google dependency signing blocks from being embedded, meeting F-Droid's reproducible build requirement.
