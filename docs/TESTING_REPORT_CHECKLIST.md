# Vivo Y83 Testing Report & Verification Checklist

Because this web workspace cannot execute APK builds or attach to physical hardware, run these verification checks on your **Vivo Y83 (Android 8.1 Oreo / Funtouch OS 4.0, non-rooted)** after building the APK in Android Studio.

## Test Cases

| ID | Area | Procedure | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| T-01 | Runtime Detection | Open Dashboard on Vivo Y83 | Displays real `Build.MODEL`, API level, and `Build.SUPPORTED_ABIS[0]` | Pending Device |
| T-02 | App Scanner | Open My Applications | Lists user apps, excludes System UI / Dialer / Launcher / Play Services | Pending Device |
| T-03 | Search & Sort | Filter by text; sort A–Z, Recently Used, Size | Instant filtering with smooth scroll on 4 GB RAM | Pending Device |
| T-04 | Multi-Select | Tap Select All Eligible | Selects only non-system eligible apps | Pending Device |
| T-05 | Battery Restriction | Tap FREEZE SELECTED → open battery step | Launches Vivo High Background Power or standard App Info | Pending Device |
| T-06 | Mobile Data Step | Follow background mobile data shortcut | Opens App Info → Data usage; waits for manual confirmation | Pending Device |
| T-07 | Wi-Fi Honesty | Check Wi-Fi step on Funtouch OS 4.0 | Clearly reports unsupported if OS lacks public toggle | Pending Device |
| T-08 | Notifications | Open Notification Settings shortcut | Launches `ACTION_APP_NOTIFICATION_SETTINGS` for target package | Pending Device |
| T-09 | Status Accuracy | Confirm only 1 of 4 steps | Records `PARTIALLY RESTRICTED`, never `FROZEN` | Pending Device |
| T-10 | Unfreeze Restore | Select restricted app → UNFREEZE SELECTED | Guides user to revert settings; preserves all accounts/data | Pending Device |
| T-11 | Data Preservation | Check WhatsApp / Facebook after test | Login sessions, chats, and local files remain untouched | Pending Device |
| T-12 | Self Battery Use | Check Android Settings → Battery after 24h | Deep Freeze uses negligible idle battery (<1% typical) | Pending Device |
| T-13 | Delete Local Data | Settings → Delete Deep Freeze Data | Clears all local preferences & groups cleanly | Pending Device |
| T-14 | Offline Privacy | Inspect APK manifest | Zero `INTERNET` permission; zero outbound requests | Pending Device |

## Known Limitations Without Root / Special Privileges
1. Background power, mobile data, and notification toggles cannot be flipped silently by a standard app on Android 8.1 Oreo.
2. Process force-stop cannot be executed programmatically by non-system apps.
3. True icon-greying app suspension (`FROZEN`) requires an authorized Work Profile / Managed Profile owner.
