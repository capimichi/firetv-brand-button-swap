# Brand Button Swap

Fire TV remotes have four branded buttons (Netflix, Prime Video, Disney+, Amazon Music) that always open their own app. **Brand Button Swap** lets you redirect each of them to any app you choose — no root required.

## How it works

Fire OS handles those buttons inside the stock launcher, and third-party apps cannot intercept the key press. Instead of fighting the OS, this app runs an `AccessibilityService` that watches when one of the four source apps comes to the foreground. If you mapped that button to another app, it launches your replacement app and then closes the source app in the background.

Source packages:

| Button | Source app | Package |
|---|---|---|
| Netflix | Netflix | `com.netflix.ninja` |
| Prime Video | Prime Video | `com.amazon.firebat` |
| Disney+ | Disney+ | `com.disney.disneyplus` |
| Amazon Music | Amazon Music | `com.amazon.bueller.music` |

## Limitations

- The original app may flash on screen for a moment (typically well under a second) before the replacement opens.
- The app cannot tell a branded-button press apart from opening the source app by other means. Disable a row to keep the original behaviour.
- Behaviour may vary by Fire OS version and device. Tested on a Fire TV Stick 4K Max running Fire OS 7.7.0.4 (Android 9).
- The source app is closed with `killBackgroundProcesses` once it is in the background; some of its services may remain.

## Requirements

- Fire TV with ADB debugging enabled
- Fire OS 7 / Android 8 or newer

## Build

```sh
./gradlew assembleDebug
```

The APK ends up in `app/build/outputs/apk/debug/app-debug.apk`.

## Install

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Enable the accessibility service

On many Fire TV builds the Accessibility settings screen is hidden. From a computer on the same network:

```sh
adb shell settings put secure enabled_accessibility_services dev.capimichi.firetvbuttonswap/dev.capimichi.firetvbuttonswap.service.SwapAccessibilityService
adb shell settings put secure accessibility_enabled 1
```

If other accessibility services are already enabled, append this one with a colon instead of replacing the value.

## Configure

Open **Brand Button Swap** from the Fire TV app list. For each branded button: tick **Enabled** and pick the replacement app. The service picks up changes immediately.

## Disclaimer

Not affiliated with, endorsed by, or supported by Amazon, Netflix, Disney, or any other company. Fire TV and the app names mentioned are trademarks of their respective owners. This is an unofficial community utility provided as-is, without warranty; use at your own risk. Sideloaded apps are not reviewed by Amazon.

## License

[MIT](LICENSE)
