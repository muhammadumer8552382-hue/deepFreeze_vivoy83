# Permission Setup Guide

Deep Freeze follows a strict **minimum-privilege policy**. No contacts, SMS, call logs, location, camera, microphone, storage, Accessibility Service, or VPN permissions are requested.

## 1. Installed App Listing (Standard / Normal)
- Android 8.1 (API 27) allows listing installed applications without a runtime popup.
- On Android 11+ (API 30+), `QUERY_ALL_PACKAGES` is declared in `AndroidManifest.xml` solely to display your apps for local restriction management.

## 2. Usage Access (`PACKAGE_USAGE_STATS`) — Optional
- **Why it is requested**: Reads approximate app storage sizes via `StorageStatsManager` and recently used timestamps via `UsageStatsManager`.
- **How to enable**: Deep Freeze displays an explanation card first. Tap **Open Usage Access**, locate **Deep Freeze**, and enable **Permit usage access**.
- **If skipped**: App scanning, selection, custom groups, and settings shortcuts still work fully; app size and last-used columns show `Unknown`.

## 3. Notification Posting — Reminders Only (Android 13+)
- On Android 8.1 Oreo, notification permission is granted at install time (no prompt needed).
- Used solely for optional daily review reminders and battery-level alerts you explicitly enable.

## 4. Optional Managed Profile (Device Admin / Profile Owner)
- **Default**: Disabled. Not required for normal use.
- **When needed**: Only if you want genuine OS-level `FROZEN` app suspension via `DevicePolicyManager.setPackagesSuspended()`.
- **Note**: Setting up a Work Profile separates apps inside a dedicated work container and requires explicit user consent during provisioning.

## What Deep Freeze Intentionally Does NOT Request
- No Root (`su`) commands
- No ADB / Wireless Debugging requirement
- No Accessibility Service access
- No VPN service (`VpnService`)
- No `INTERNET` permission (zero data leaves the phone)
- No Contacts, SMS, Call Logs, Files, or Location
