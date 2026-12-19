# Capturing Real Android Screenshots

This folder holds real Android screenshots used by **Google Play Console** and **F-Droid Fastlane** (`1.png`–`4.png` or descriptive names).

Because the cloud container used during generation did not include KVM/Android Emulator hardware acceleration, no screenshots were fabricated. After building and installing the app on your local phone or Android Studio Emulator, capture the 4 core screens directly with `adb`:

```bash
# 1. Home Zodiac Wheel (Light or Dark theme)
adb exec-out screencap -p > 01_home_wheel.png

# 2. Tap "See Aries's Matches" -> Matches Discovery Screen
adb exec-out screencap -p > 02_matches_discovery.png

# 3. Tap "Leo" -> Partner Detail & Two Sides Screen
adb exec-out screencap -p > 03_partner_detail.png

# 4. Open Settings / Birthday Finder or Switch to Dark Theme
adb exec-out screencap -p > 04_settings_or_dark.png
```

Recommended sizes:
- Phone: `1080 × 2400` (minimum 4 images, PNG or JPEG, <= 8 MB each)
- Tablet (7-inch / 10-inch, optional but recommended): `1600 × 2560` or `2560 × 1600` (`sevenInchScreenshots/`, `tenInchScreenshots/`)
