# CypherSync

CypherSync is a two-way recording coordinator for OBS Studio on Windows and Samsung Camera on Android.

## What is in this repository

- Android helper app: foreground TCP bridge on port **8765** and an AccessibilityService that watches Samsung Camera.
- Windows PowerShell controller: OBS WebSocket v5 client plus Android bridge client.
- VBS launcher: starts OBS and the PowerShell controller.
- GitHub Actions: builds a debug APK and publishes it as a downloadable workflow artifact.

## Current verification status

The code is implemented as a first integration build, but **it is not yet verified on the Galaxy M53**. Samsung Camera's accessibility labels vary by One UI version and language. The monitor deliberately reports only states it can recognize. A successful APK build does not prove all four synchronization directions work on the physical phone.

## Build and download the APK

1. Open the repository's **Actions** tab.
2. Open the latest **Build CypherSync Android APK** run.
3. Download **CypherSync-PhoneHelper-debug** for the APK and **CypherSync-Windows-Controller** for the two Windows launcher files.
4. Extract both ZIPs. Keep CypherSync.ps1 and START_CYPHERSYNC.vbs in the same folder; the APK ZIP contains app-debug.apk.

The workflow runs automatically after Android source changes and can also be started manually from Actions.

## Phone setup

1. Install app-debug.apk (or update the existing CypherSync helper).
2. Open CypherSync and tap **Open Accessibility Settings**.
3. Enable **Cypher Sync Camera Monitor**.
4. Opening CypherSync starts the phone bridge automatically. Keep its notification visible while recording.

The phone and PC must be connected to the same phone hotspot. The phone bridge listens on TCP port **8765**.

## Windows setup

1. Keep the existing ADB and scrcpy installations in the paths configured at the top of windows/CypherSync.ps1. If they are elsewhere, edit those two path lines.
2. Ensure OBS WebSocket is enabled on 127.0.0.1:4455 and note its password.
3. Run windows/START_CYPHERSYNC.vbs.
4. Enter the phone hotspot IP and OBS WebSocket password when prompted.

The controller starts ADB/scrcpy when their configured paths exist, opens Samsung Camera, connects to the phone bridge and OBS, then mirrors recording-state changes in both directions. It does not change phone orientation.

## Important

- Start the phone bridge before launching the Windows controller.
- Keep OBS WebSocket bound to localhost and use a trusted private hotspot; the phone bridge currently has no pairing token.
- Camera control relies on Samsung Camera accessibility labels such as "Record video" and "Stop recording". If those labels differ on the device, the app may report unknown or fail to click the correct control. Do not rely on it for an important recording until tested.
- Command receipt is not proof that a recording actually started. Verify both resulting files and playback.
- See docs/TEST_PLAN.md before treating synchronization as reliable.
