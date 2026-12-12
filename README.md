# DataCheck

DataCheck is an Android mobile data companion app built with Kotlin and Jetpack Compose.

## Current V1.0 features
- Requests Android phone-state permission to list active SIM subscriptions.
- Displays carrier and SIM slot information exposed by Android.
- Displays total device-wide mobile + Wi-Fi traffic counters since reboot.
- Does not invent carrier package balances.

## Supported network targets
Hutch Prepaid, Dialog and Mobitel. Actual package balance retrieval requires a carrier-approved API or a supported user-initiated carrier balance flow.

## Build
GitHub Actions builds a debug APK on every push to `main` and on manual workflow dispatch.

Open **Actions**, select **Build DataCheck Android APK**, and download the `DataCheck-debug-apk` artifact from a successful run.

## Technical notes
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Compose BOM 2024.12.01
- JDK 17
- Android SDK 35
- Minimum Android API 26

Device traffic counters are total device traffic since reboot, not carrier billing-cycle usage and not per-SIM usage.
