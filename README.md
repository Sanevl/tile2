# SIM Network Tile Manager

One Android app that provides **two independent Quick Settings tiles**:

- **SIM 1 Network** — opens Mobile Network Settings for the active SIM in physical slot 1.
- **SIM 2 Network** — opens Mobile Network Settings for the active SIM in physical slot 2.

The app's screen is only a tile manager. It has separate **Add SIM 1 Network tile** and **Add SIM 2 Network tile** buttons. On Android 13 and newer, each button calls Android's official `StatusBarManager.requestAddTileService()` API. Android shows its own confirmation UI; the user must approve the request. The app cannot silently force-add a tile.

If a tile is removed after an OS update, open this app and request that tile again. If Android says it is already added, use Quick Settings Edit to locate/reorder it.

## SIM identification

Each tile looks up the active subscription by physical SIM slot using `SubscriptionManager.getActiveSubscriptionInfoForSimSlotIndex()`. It then passes the returned subscription ID in `android.provider.extra.SUB_ID`; it does not assume subscription IDs are 1 and 2.

The app requests `READ_PHONE_STATE` so it can identify the SIM slot. No root, Accessibility service, ads, or always-running background service is used. The TileServices run when Android invokes them.

## Important limitation

The tiles open the SIM's Mobile Network Settings page. They do **not** directly open the Preferred network type 5G/LTE popup; that popup is an in-page dialog and no public launch intent has been established.

## Build using GitHub Actions (no local JDK or Android Studio needed)

1. Create a new GitHub repository.
2. Extract this ZIP and upload all its contents (including the hidden `.github` folder) to the repository's `main` branch.
3. Open the repository's **Actions** tab.
4. Select **Build SIM Network Tile Manager APK**.
5. Click **Run workflow** and wait for the build to finish.
6. Open the completed workflow run and download the `SIM-Network-Tile-Manager-APK` artifact.
7. Extract `app-debug.apk` from the downloaded artifact.

The workflow installs JDK 17 and Gradle 8.9 on GitHub's runner, then builds the APK with Android Gradle Plugin 8.7.3 and compile SDK 35.

## Install and add the tiles

Install the APK:

```powershell
.\adb install -r .\app-debug.apk
```

Open **SIM Network Tile Manager** on the phone and allow the Phone permission. Tap **Add SIM 1 Network tile** and approve Android's confirmation. Repeat for **Add SIM 2 Network tile**. If Android does not show the request API on a particular OEM build, open Quick Settings Edit and add the corresponding tile manually.

Your current phone previously reported only Jio in physical SIM slot 1. The SIM 1 tile should therefore find Jio. SIM 2 will report unavailable until an active SIM is present in slot 2.

## Build locally (optional)

Requires JDK 17, Android SDK Platform 35, Android Build Tools, and Gradle 8.9:

```bash
gradle assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```
