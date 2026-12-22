# CypherSync

Two-way recording synchronization for Windows OBS Studio and Samsung Camera on Android.

## Project status

This repository is the new project home. The first milestone is the Android-to-Windows bridge and a verified Samsung Camera recording-state detector. The second milestone is bidirectional OBS control with loop suppression.

**Not yet a verified synchronized recorder.** Accessibility monitoring alone does not prove camera recording state. The four start/stop directions must be tested on the Galaxy M53 before this is called complete.

## Target setup

- Windows 10, OBS Studio 33.x, OBS WebSocket v5 on port 4455
- Samsung Galaxy M53 5G, Android 16, Samsung Camera package `com.sec.android.app.camera`
- Wireless ADB and scrcpy remain external installed dependencies
- Android bridge TCP port: 8765 (must be confirmed against the running build)

## Milestones

1. Detect Samsung Camera recording state reliably.
2. Establish and test Android ↔ Windows TCP communication.
3. Add OBS WebSocket event handling and camera command handling.
4. Suppress feedback loops and reconcile state after reconnect.
5. Build APK in GitHub Actions and package the Windows launcher.
6. Test all four start/stop directions and measure the start-time gap.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) and [docs/TEST_PLAN.md](docs/TEST_PLAN.md).
