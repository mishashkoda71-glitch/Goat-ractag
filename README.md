# GOAT RACTAG

Android utility for display layout experiments and a customizable on-screen crosshair.

## Planned features

- Display aspect-ratio presets (including 4:3)
- Stretch / Normal / Squeeze layout profiles
- Custom crosshair preview and overlay settings
- Save and restore user profiles

## Important Android limitation

Changing the device's display resolution or scaling other apps is not available to an ordinary Android app. Those controls require an explicitly granted system-level mechanism (for example, ADB/Shizuku where supported) and may affect the whole device. The initial app provides the settings UI and local profile model; device-level application will be implemented only with clear permission checks and a reliable reset path.

## Build

Open this repository in Android Studio and sync the Gradle project. The app uses Kotlin, Jetpack Compose, and Material 3.
