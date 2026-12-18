# Build & Install Guide (Android Studio → Vivo Y83 APK)

## Prerequisites
- **Android Studio** (Hedgehog / Iguana / Jellyfish or newer)
- **JDK 17** (bundled with Android Studio)
- **Android SDK Platform 34** (for compilation) with **minSdk 26** / **Android 8.1 (API 27)** compatibility

## Step 1: Open Project
1. Extract `DeepFreeze-VivoY83-AndroidStudio.zip`.
2. Open Android Studio → **File → Open** → select the `DeepFreeze-VivoY83` folder.
3. Wait for Gradle Sync to finish downloading AndroidX and Material dependencies.

## Step 2: Build the Installable APK
1. In the top menu, select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
2. Once compilation finishes, click **locate** in the bottom notification banner.
3. Your debug APK is located at:
   `app/build/outputs/apk/debug/app-debug.apk`
4. For a signed release APK, select **Build → Generate Signed Bundle / APK → APK**, create or select your keystore, and choose the `release` build variant.

## Step 3: Install on Vivo Y83
1. Copy `app-debug.apk` to your Vivo Y83 storage (via USB cable, local transfer, or SD card).
2. On the Vivo Y83, open **File Manager** and tap `app-debug.apk`.
3. If prompted, allow **Install unknown apps** for File Manager (**Settings → Security → Unknown sources / Install unknown apps**).
4. Tap **Install**, then **Open**.

## Step 4: Recommended First-Run Setup
1. Review the **Device Compatibility** summary on the Dashboard.
2. Optionally grant **Usage Access** so Deep Freeze can display app sizes and recently used timestamps.
3. Open **My Applications**, select apps you want to restrict, and tap **FREEZE SELECTED**.
4. Follow each guided system screen and check off **only** the restrictions you actually applied.
5. Note: You do **not** need root, ADB, a PC after copying the APK, or a custom ROM.

## Troubleshooting Funtouch OS 4.0
- If Vivo's iManager screen does not open on a specific regional firmware, Deep Freeze automatically opens standard Android **App Info** so you can restrict **Battery** and **Data Usage** directly.
- To prevent Vivo from showing misleading system warnings, keep Deep Freeze's **Reminders** optional and avoid granting unnecessary permissions.
