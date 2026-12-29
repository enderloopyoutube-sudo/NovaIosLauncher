# Nova iOS Launcher

An original, production-quality Android launcher (Android 8.0 / API 26+) built with **Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM**, **Room**, **DataStore**, and **Coil**, featuring a Liquid Glass UI aesthetic.

## Download APK (Android 8.0+)
- **Direct APK Download**: [Nova-iOS-Launcher-v1.0.0-debug.apk](https://github.com/enderloopyoutube-sudo/NovaIosLauncher/raw/main/releases/Nova-iOS-Launcher-v1.0.0-debug.apk) (`22 MB` — ready to install directly on Android 8.0+ devices)
- **Unsigned Release AAB**: [Nova-iOS-Launcher-v1.0.0-unsigned.aab](https://github.com/enderloopyoutube-sudo/NovaIosLauncher/raw/main/releases/Nova-iOS-Launcher-v1.0.0-unsigned.aab) (`5.3 MB` — R8 minified & shrunk Android App Bundle ready for Play Store signing)

## Key Features
- **Home Screen & Dock**: Paged icon grid (`3–6` columns, `4–7` rows), customizable frosted dock (`4–5` apps), folders, move/swap & folder creation, long-press app menus, swipe & double-tap gestures.
- **App Library (App Drawer)**: Real-time `PackageManager` loading, search, alphabetical/usage sorting, category chips, recently used apps, hidden apps manager.
- **Control Center**: Wi-Fi & Bluetooth settings panels, brightness & media volume sliders, flashlight toggle, auto-rotation toggle, battery details, media transport keys.
- **Widget System**: Built-in Clock, Calendar, Weather, Battery, and Music widgets plus Android `AppWidgetHost` support.
- **Wallpaper Studio**: **56 original procedural wallpaper designs** (Nature, Abstract, Gradient, Dark) with full-screen preview and Home/Lock Screen apply via `WallpaperManager`.
- **Nova Lock Screen**: Large digital clock, date, customizable wallpaper, flashlight shortcut, and authorized `NotificationListenerService` previews (never bypasses Android OS lock-screen security).
- **Themes, Customization & Backup**: Light/Dark/System modes, 7 accent colors, 4 icon shapes, icon size/label/badge toggles, blur intensity, animation feel, portable JSON backup & restore.
- **Onboarding & Privacy**: Guided welcome flow, default launcher setup, and opt-in permission explanations.

## Package Structure
`ui`, `home`, `appdrawer`, `widgets`, `wallpaper`, `controlcenter`, `lockscreen`, `settings`, `customization`, `data`, `domain`, `services`.

## Build & Signed Release AAB
1. Debug APK & unit tests:
   ```bash
   gradle testDebugUnitTest assembleDebug
   ```
2. Generate a release keystore (keep it private, never commit):
   ```bash
   keytool -genkeypair -v -keystore release-keystore.jks \
     -alias nova_release -keyalg RSA -keysize 2048 -validity 10000
   ```
3. Copy `keystore.properties.example` to `keystore.properties` (or export `NOVA_KEYSTORE_PATH`, `NOVA_KEYSTORE_PASSWORD`, `NOVA_KEY_ALIAS`, `NOVA_KEY_PASSWORD`) and run:
   ```bash
   gradle bundleRelease
   ```
   The release bundle is written to `app/build/outputs/bundle/release/app-release.aab`.
