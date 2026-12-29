# X7c Guardian (starter)

A free, no-root Android diagnostic companion for HONOR X7c / Android 14+.

## Current prototype
- Reads battery percentage and battery temperature when Android exposes them.
- Reads system available RAM and this app's own memory use.
- Lets you manually log freezes, lag, and gaming-session markers.
- No account, analytics, ads, network permission, or paid API.

## Important limits
- It cannot reliably read Free Fire's FPS, internal crash logs, or another app's private memory.
- Android may restrict or vary hardware readings by device/OS version.
- This is a prototype, not a certified diagnostic or repair tool.

## Build APK using GitHub Actions (phone-friendly)
1. Create a free GitHub repository and upload these project files.
2. Open the repository's **Actions** tab.
3. Select **Build X7c Guardian APK** and tap **Run workflow**.
4. When complete, open the workflow run and download the `X7c-Guardian-debug` artifact.
5. Extract the ZIP and install `app-debug.apk`. Android may ask you to allow installation from that browser/file manager.

No root required. The first prototype uses native Android APIs; it is not an HTML wrapper.
