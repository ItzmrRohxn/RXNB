# RXNB — Fire TV desktop-style browser

Android Studio project for an older Fire TV Stick (Fire OS 5 / Android 5.1 class device).

## Features
- Desktop-style User-Agent request (not a full desktop operating system)
- Address/search bar with Google search
- Multiple tabs and tab switching
- Back, forward, refresh and home
- Bookmarks
- WebView zoom controls
- D-pad/remote focusable controls, plus mouse and keyboard input

## Build the installable APK with GitHub Actions

1. Open the repository's **Actions** tab.
2. Select **Build RXNB APK**.
3. Wait for the workflow to finish successfully.
4. Open the completed workflow run and download the **RXNB-FireTV-APK** artifact.
5. Extract the downloaded ZIP; it contains `app-debug.apk`.
6. Transfer the APK to your Fire TV Stick and install it using your preferred sideloading method.

The workflow builds a debug APK for personal sideload testing. It is not a Play Store release-signed APK.

## Compatibility notes
- `minSdk 22` is intended to include Android 5.1-era Fire TV devices.
- `targetSdk 28` keeps the app compatible with older Fire OS behavior.
- WebView uses the engine supplied by Fire OS. Some modern websites may fail because the device's system WebView/Chromium and TLS support are old; changing the user-agent cannot upgrade that engine.
- Desktop mode requests desktop pages, but individual websites may still serve mobile layouts or require newer browser features.
