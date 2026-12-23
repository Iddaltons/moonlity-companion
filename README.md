# Moonlit Companion — source project v0.2

Standalone Android companion dashboard for a Meta Quest headset.

## Included
- Midnight/violet/cyan dashboard UI
- Home, Game Library, Controls, Device, Diagnostics and Settings pages
- Add/remove/search a personal game list
- Explicit unverified compatibility labels (does not invent Moonlit's supported-game list)
- Feature status panels and honest offline device/diagnostic states

## Not included
- Compiled APK
- ADB pairing/transport or background ADB service
- Automatic installed-game discovery
- Verified Moonlit compatibility database
- Game-specific control integrations

The uploaded Moonlit APK is compiled software. Its presence does not provide Moonlit's source code or a documented API, so this project does not claim to reproduce its internal service or game features. A real integration requires a supported interface and verified compatibility information.

## Build
1. Extract this ZIP.
2. Open the `MoonlitCompanion` folder in Android Studio.
3. Allow Gradle to sync and install the Android SDK components if prompted.
4. Choose Build > Build Bundle(s) / APK(s) > Build APK(s).

Uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Jetpack Compose, compile SDK 35, minimum SDK 26.
