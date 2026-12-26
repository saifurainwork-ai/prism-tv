# Prism TV — Google TV Launcher Wrapper

A lightweight Android TV / Google TV WebView launcher configured for:
https://ais-dev-3yuz3t7selhuuikqfrwxav-1042900131676.asia-northeast1.run.app

## Option A: Build APK without installing Android Studio (GitHub Actions)
1. Push this folder to a new GitHub repository.
2. Open the **Actions** tab and run **Build Prism TV APK**.
3. Download the `prism-tv-launcher-debug` artifact and extract `app-debug.apk`.

## Option B: Build locally in Android Studio
1. Open the `prism-tv-launcher` folder in Android Studio.
2. Choose **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**.

## Sideload onto Google TV via ADB
1. On your Google TV go to **Settings -> System -> About** and click **Android TV OS build** 7 times.
2. Go to **Settings -> System -> Developer options -> Wireless debugging** and note the IP & pairing port.
3. On your computer run:
   ```bash
   adb pair <TV_IP>:<PAIRING_PORT>
   adb connect <TV_IP>:<CONNECT_PORT>
   adb install -r app-debug.apk
   ```
4. Press the Home button on your remote and choose **Prism TV** (or set it explicitly):
   ```bash
   adb shell cmd package set-home-activity tv.prism.launcher/.MainActivity
   ```

## Restore Original Google TV Home Anytime
```bash
adb shell cmd package set-home-activity com.google.android.apps.tv.launcherx/.HomeActivity
```
