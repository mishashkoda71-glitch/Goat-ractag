# GOAT RACTAG

Android display-profile utility and floating crosshair for Standoff 2 / other games.

## Current features

- Compose UI with 4:3, 16:9, 16:10 and 20:9 profile selectors.
- Stretch / Normal / Squeeze profile selection (these are saved UI profiles; they do not themselves alter the game's renderer).
- Floating crosshair overlay with a separate drag handle. The crosshair layer is not touchable, so normal game touches at the dot position can pass through.
- Saved crosshair and display profile settings.
- Shizuku UserService integration for applying a 4:3 logical display-size override and restoring the previous override.
- GitHub Actions debug APK build.

## Important display limitation

Android's `wm size` changes the logical display size for the whole device, not only Standoff 2. On Samsung firmware this may result in letterboxing, clipping, UI scaling changes, or no true stretched output. A normal third-party app cannot force a per-game GPU stretch mode. Test carefully and use **Reset display size** to restore the previous override.

The 4:3 profile currently applies a logical portrait size of 1080 × 1440; when a game rotates to landscape, its logical dimensions become 1440 × 1080. This is an experiment, not a guarantee of full-panel stretched rendering.

## Shizuku setup

1. Install and start Shizuku.
2. On Android 11+, Shizuku can be started using Wireless debugging on the phone itself.
3. Open GOAT RACTAG and tap **Connect Shizuku**.
4. Approve the Shizuku permission request.
5. Apply 4:3. Use **Reset display size** to restore the exact previous custom override (or the device default if there was none).

ADB-mode permissions can vary by Android version and manufacturer. If the command is denied, use the reset button and do not keep retrying.

## Build

Open the project in Android Studio and sync Gradle, or use the GitHub Actions workflow. The debug APK is uploaded as the `goat-ractag-debug` artifact after a successful build.

- Kotlin
- Jetpack Compose / Material 3
- minSdk 26 (Android 8.0+)
- Shizuku API 13.1.5
