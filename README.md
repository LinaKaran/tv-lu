# Shinchanxbgmi RGB Gaming Launcher v3

Android TV home launcher with a gaming-style interface and built-in visual editor.

## Features
- Installed Android apps shown in a TV-friendly grid
- D-pad/remote focus navigation
- RGB rainbow colour cycling on screen, with ON/OFF control
- RGB speed presets: Slow, Medium, Fast
- RGB brightness control
- Background presets and accent colour presets
- 3–6 app columns and show/hide clock
- Settings saved locally on the TV

**RGB note:** This build creates RGB effects on the TV screen. It does not control external LED strips or the TV's physical backlight. The visual editor is built into the launcher; changing wallpaper images and rearranging individual apps are not included yet.

## Build APK with GitHub Actions
1. Extract this ZIP and upload all its contents (including the hidden `.github` folder) to a GitHub repository.
2. Open the repository's **Actions** tab.
3. Run **Build Shinchanxbgmi RGB Launcher APK**.
4. Download the artifact `Shinchanxbgmi-RGB-Gaming-Launcher-v3`.
5. Extract `app-debug.apk` and install it on your Android TV.

Build requirements: JDK 17, Gradle 8.9, Android Gradle Plugin 8.7.3, Android SDK 35.
