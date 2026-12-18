# Vivo Y83 Compatibility Report (Android 8.1 / Funtouch OS 4.0)

## Target Device Profile
- **Model**: Vivo Y83 (vivo 1802 / PD1803F)
- **OS**: Android 8.1 Oreo (API 27) — detected at runtime, never assumed
- **Skin**: Funtouch OS 4.0
- **RAM / SoC**: 4 GB RAM · MediaTek Helio P22 (MT6762)
- **Privilege Mode**: Standard non-rooted user (no root, no ADB required)

## Feature Feasibility Matrix

| Capability | Status on Non-Root Vivo Y83 | Mechanism Used | Honest User Note |
| :--- | :--- | :--- | :--- |
| Scan installed user apps | Fully Supported | `PackageManager.getInstalledApplications()` | Essential system packages are excluded automatically. |
| Detect app size | Supported (with permission) | `StorageStatsManager.queryStatsForPackage()` (API 26+) | Requires Usage Access permission; shows `Unknown` otherwise. |
| Detect recent usage | Supported (with permission) | `UsageStatsManager.queryUsageStats()` | Optional; user sees explanation before opening settings. |
| Restrict background battery | Guided (Manual Confirm) | Deep-link to App Info & Vivo iManager High Background Power | Non-root apps cannot silently toggle another app's power flag. |
| Restrict background mobile data | Guided (Manual Confirm) | Deep-link to App Info → Data usage → Background data | Android 8.1 forbids silent toggling without Device Owner or VPN. |
| Restrict background Wi-Fi | Device-Dependent | Vivo Funtouch OS Data / Network Control (where exposed) | Not exposed by public AOSP API on API 27; marked `NOT SUPPORTED` if absent. |
| Disable notifications | Guided (Manual Confirm) | `Settings.ACTION_APP_NOTIFICATION_SETTINGS` (API 26+) | Deep Freeze never claims disabled until user confirms. |
| Force-stop / kill processes | Not Allowed (Standard App) | None | `am force-stop` requires system privilege/root. Never faked. |
| True app suspension (`FROZEN`) | Optional Managed Profile Only | `DevicePolicyManager.setPackagesSuspended()` | Requires optional Work Profile setup; never required for standard use. |
| Preserve app data & logins | Guaranteed | Never uninstalls, never clears storage or cache | Accounts, chats, files, and settings remain intact. |

## Funtouch OS 4.0 Specific Behavior
Vivo Y83's Funtouch OS moves background power management into **Settings → Battery → High background power consumption** (sometimes handled by `com.iqoo.secure`). Because Vivo occasionally changes internal activity names across OTA builds, Deep Freeze wraps every OEM intent in `resolveActivity()` checks and falls back smoothly to standard Android `ACTION_APPLICATION_DETAILS_SETTINGS`.

## Resource Footprint Target
- Uses XML layouts + `RecyclerView` with `DiffUtil` instead of a heavy Compose runtime.
- Zero persistent background services, zero wake-lock loops, zero continuous polling.
- Zero network requests: all restriction records remain strictly local in `SharedPreferences`.
