# LibrePods Max for Android

This fork starts from [tobomobo’s AirPods Max RC6](https://github.com/tobomobo/librepods/releases/tag/android-max-rc6) at commit `46bb4dadcb4484517869a0fbf115555c457ed09c`. Its Android package is `me.kavishdevar.librepods.maxfix`. The original app retains its data. Force-stop the original before using this version so both services do not compete for the headset.

## Behavior

- The three Max models have no charging-case lid. Both BLE parsers skip lid events for these devices, including after address rotation or a scan interruption.
- The connected island can appear once per Max Bluetooth session. Wearing the headset again or reconnecting the control channel does not reset this limit. A matching Classic Bluetooth disconnect does. Device transfer notices retain their original behavior.
- On the Max 2 settings page, choose **Headphone color** below the device name. Automatic keeps the last recognized color for the device. Blue and Midnight take precedence over BLE reports and use the existing Sky Blue and Space Gray images. Automatic recognizes Blue (BLE 0x14, observed on A3454) and Midnight (0x12) for Max 2. This changes the app artwork only.
- The battery widget uses a separate, untinted headset image. The phone and earbud icons retain their own tint.

## Build

Use JDK 21, Android SDK 37, NDK 30.0.14904198 and CMake 3.22.1. Run from the Android directory.

```sh
./gradlew testFossDebugUnitTest assembleFossRelease -PblueMax2=true
```

Omit `-PblueMax2=true` to start in Automatic mode. A saved manual choice always takes priority. Use the same private signing key for updates. The APK is unsigned unless you configure release signing or sign the artifact afterward.

## Device checks

1. In the new app, complete onboarding and grant Nearby devices. Allow display over other apps to test the island. Keep both popup toggles enabled.
2. Connect a Max 2, start playback and remove and wear it several times. Check for a single connected island and no charging-case sheet. Disconnect and reconnect in Android Bluetooth settings to check the next session.
3. Select Blue, reopen the app and verify the image on the device page, next island and battery widget. Change to Midnight, then back to Blue. The optional phone icon should stay unchanged.
4. With a case-equipped pair active, open the lid to verify the normal case sheet.
