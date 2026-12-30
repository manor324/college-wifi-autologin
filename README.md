# College Wi-Fi Auto Login (Android App)

A standalone, out-of-the-box Android app for students to automatically log in to the college Sophos/Cyberoam Wi-Fi captive portal (`http://172.16.16.16:8090`).

## Features
- **Zero configuration for students:** Portal URL (`172.16.16.16:8090`) is built in.
- **Auto-login on Wi-Fi connect:** Detects Wi-Fi connection and binds the login request directly to the Wi-Fi network (so Mobile Data does not interfere).
- **1-Tap Connect Now:** Manual button with live status feedback.

## How to Build the `.apk` (No Android Studio Needed)
1. Create a new GitHub repository and push this folder (`college-wifi-autologin-app`) to `main`.
2. Open the **Actions** tab in your GitHub repository.
3. Click the **Build Android APK** workflow run and download **`CollegeWifiAutoLogin-debug-apk`** from **Artifacts**.
4. Unzip it and share `app-debug.apk` with students.
