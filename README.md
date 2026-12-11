# MatKey Pro 3.0

Android keyboard project with Persian/English typing, emoji panel, symbols, themes, key sizing, font family, background image selection, key opacity, corner radius, borders, sound, haptics, and settings screen.

## Build
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- Java 17
- Run `gradle assembleDebug`
- APK: `app/build/outputs/apk/debug/app-debug.apk`

## GitHub Actions
The workflow at `.github/workflows/build-apk.yml` builds the debug APK and uploads it as an artifact.

## Privacy
The manifest intentionally does not request INTERNET permission. The keyboard sends input to the currently focused text field as required for an input method. It does not implement text logging or network transmission.

## Important
This is a full source project for testing and release preparation. Before publishing to Google Play, perform device/Android-version testing, accessibility review, and signed release build.


Launcher icon: custom adaptive and legacy launcher icons are included. The app appears in the app drawer and can be added to the home screen like any Android app. The in-app setup button checks whether the keyboard is enabled; Android still requires the user to confirm enabling it in system settings for security, then the same button opens the keyboard picker.
