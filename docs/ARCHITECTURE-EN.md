# How PanoramaTV works

[Русский](ARCHITECTURE.md) · [Overview](../README-EN.md) · [Build and test](RELEASE-EN.md) · [Data and permissions](../SECURITY-EN.md)

The [`:app` module](../app/build.gradle) produces one APK. Android sees the package `org.panoramatv.androidtv`. The main Java classes live in [`com.gathin.tvhome`](../app/src/main/java/com/gathin/tvhome/). The [manifest](../app/src/main/AndroidManifest.xml) routes both the apps list and Home to the same `PanoramaActivity`. Android determines which launcher handles Home.

```mermaid
flowchart TD
    Entry["Apps list or Home"] --> Main["PanoramaActivity"]
    Keys["Remote"] --> Main
    Main -->|Tile selection| Launch["Android launches an app"]
    Main -->|Control Center| Gallery["SeasonGallery"]
    Main -->|Idle timer| Scene["ClockActivity"]
    Gallery -->|Preview| Scene
    Scene --> Slides["PanoramaSlides"]
    Scene --> Live["Koi pond, orrery or winter cabin"]
    Photos["Bundled photos"] --> Slides
    Job["PlacesJob and Places"] -->|Opt in| Cache["Wikimedia cache"]
    Cache --> Slides
```

## From a button press to an app launch

1. [PanoramaActivity](../app/src/main/java/com/gathin/tvhome/PanoramaActivity.java) calls `scan()` when it resumes and when packages change. It queries `PackageManager` for `LEANBACK_LAUNCHER` and `LAUNCHER` activities, preserves the order of existing tiles and appends new ones.
2. [GridNavigation](../app/src/main/java/com/gathin/tvhome/GridNavigation.java) checks row boundaries as you move between tiles. [LauncherKeys](../app/src/main/java/com/gathin/tvhome/LauncherKeys.java) recognizes mapped gestures on the PanoramaTV main screen. When opened from Apps with another launcher as the default, PanoramaTV exits on Back from the first row.
3. `launchPackage()` checks the target and calls the shared [NetflixLinkActivity.launch()](../app/src/main/java/com/gathin/tvhome/NetflixLinkActivity.java) method. It requests a launch intent from Android and updates a history of up to 12 distinct apps. This history does not track running processes.
4. For app removal, `userApp()` excludes system apps, persistent apps and launchers. After confirmation in PanoramaTV, the code checks the package again and opens Android’s uninstall dialog or App info. The [uninstall tests](../app/src/test/java/com/gathin/tvhome/UninstallTest.java) cover package replacement during confirmation.

## Screensavers and photos

[SeasonGallery](../app/src/main/java/com/gathin/tvhome/SeasonGallery.java) previews the selected scene. [Saver](../app/src/main/java/com/gathin/tvhome/Saver.java) stores the default and picks the season by date. The idle timer runs only inside the launcher. [ClockActivity](../app/src/main/java/com/gathin/tvhome/ClockActivity.java) starts an animation or [PanoramaSlides](../app/src/main/java/com/gathin/tvhome/PanoramaSlides.java). [PhotoDeck](../app/src/main/java/com/gathin/tvhome/PhotoDeck.java) controls the photo sequence.

Places includes 14 offline photos. With online photos enabled and a slideshow selected, [PlacesJob](../app/src/main/java/com/gathin/tvhome/PlacesJob.java) schedules background updates through `JobScheduler`. After a successful refresh, the next one is normally due a day later. [Places](../app/src/main/java/com/gathin/tvhome/Places.java) fetches descriptions from Wikipedia and images from Wikimedia Commons over HTTPS. Requests exclude the app list and launch history. The bundled photos remain available if a request fails.

## What stays on the device

| Data | Where to look |
|---|---|
| Tile order, backgrounds, shortcuts and history | Private `SharedPreferences` named `layout`, `backgrounds` and `shortcuts` |
| Language and screensaver preferences | [LauncherLocale](../app/src/main/java/com/gathin/tvhome/LauncherLocale.java) uses `panorama.language`. `Saver` uses `panorama.saver` |
| Downloaded photos and captions | JPEG and JSON files in `cacheDir`. Both languages share a limit of 24 photos and 48 MiB. Turning off downloads leaves the cache in place |

Automatic backups are disabled. The [transfer rules](../app/src/main/res/xml/data_extraction_rules.xml) exclude app data from cloud backup and device transfer.

## Two special remote buttons

- **Netflix.** Once assigned, Android can send [NetflixLinkActivity](../app/src/main/java/com/gathin/tvhome/NetflixLinkActivity.java) the `nflx://www.netflix.com/` link. Another app can open that link too. The target comes from local preferences. Resetting the shortcut disables the handler.
- **Prime Video.** [PrimeFeature](../app/src/main/java/com/gathin/tvhome/PrimeFeature.java) checks the device, firmware, action and permission. [PrimeService](../app/src/main/java/com/gathin/tvhome/PrimeService.java) reads logs locally. [PrimeFilter](../app/src/main/java/com/gathin/tvhome/PrimeFilter.java) rejects unrelated, stale and duplicate events. If autostart is enabled, [PrimeBootReceiver](../app/src/main/java/com/gathin/tvhome/PrimeBootReceiver.java) restores the service after boot or an app update. Only a button press triggers the target app.

The Prime Video handler and autostart are off by default. Granting `READ_LOGS` gives the entire app access to logs that can contain data from other apps. Turning off the handler leaves the permission in place. [Requirements and revocation](REMOTE-EN.md#prime).
