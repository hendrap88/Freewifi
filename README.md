# FreeWifiBle Android Project

Package: `com.example.freewifible`
minSdk: 26 | targetSdk: 35

## Build APK Locally (Android Studio)
1. Extract this archive and open the folder in Android Studio.
2. Wait for Gradle sync to complete.
3. Click **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Find the output at `app/build/outputs/apk/debug/app-debug.apk`.

## Build APK via Command Line
```bash
gradle assembleDebug
```

## Build APK Automatically on GitHub (No Local Android Studio Needed)
1. Push this folder to a GitHub repository.
2. Open the **Actions** tab and run **Build Android Debug APK**.
3. Download `freewifible-debug-apk` from the workflow artifacts.
