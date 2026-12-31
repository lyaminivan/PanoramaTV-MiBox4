# Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) before and after setup

[Русский](RESULTS.md) · [Overview](../README-EN.md) · [Install and restore](INSTALL-EN.md) · [Remote buttons](REMOTE-EN.md) · [Gallery](GALLERY-EN.md) · [Download PDF](media/PanoramaTV-MiBox4-EN.pdf)

**Open PanoramaTV to see your favorite apps.** Our Mi Box used to show rows of film picks and PatchWall suggestions below the apps. Now a mountain lake fills the screen. Move one tile from VLC to mpv and the lake gives way to an autumn forest.

| Before · Android TV | After · PanoramaTV |
|---|---|
| [![Diagram of the stock launcher](media/stock-en.svg)](media/stock-en.svg) | [![The first row against a mountain lake](media/home-en.jpg)](media/home-en.jpg) |
| Search, apps, favorites and PatchWall suggestions | Six favorites in the foreground. Press **Down** to see the rest |

The left image is a diagram without our personal recommendations. The right shows a [sample layout](MEDIA.md). Your own apps will appear on your TV.

<a name="build2"></a>

## What’s new in build 2

**The Prime Video button can open YouTube, another app or Recent apps.** On Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) with Android TV 9 and PI.3933, look for **Prime Video** under Remote buttons.

The shortcut is off by default. Save an app, then use a computer to grant log access. Return to the Prime Video menu, select **Turn on** and choose a mode. Try **Until reboot** for a trial. Revoke log access separately.

[Five steps with an agent](AGENT-EN.md#prime-agent) · [Choose a mode and undo the change](REMOTE-EN.md#prime-enable)

**Build 2 checks.** All 188 automated tests passed, including 26 for Prime Video. Android Lint reported no errors or warnings. Gitleaks found no secrets. APK signatures v2 and v3 were verified with the previous signing certificate.

**Tested on a Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) with Android TV 9 and PI.3933.** We updated from build 1 without clearing app data. The installed APK matched the verified file and signing certificate. In “Until reboot” mode, we pressed Prime Video once in PanoramaTV and once in Android Settings. YouTube opened immediately and only once each time. We did not need to reboot the box. We then stopped the handler and revoked log access.

The stock Prime Video app was already disabled. We paused another handler for the test. The physical Netflix button and the Prime Video handler after sleep or restart remain untested on build 2.

A separate run covered [clean installation, switching and restoring Google](#home-test) without log access and with the Prime Video handler off. [Compare memory use](#performance).

<details>
<summary>Identify build 2</summary>

PanoramaTV 1.0.0 · version code 2 · `org.panoramatv.androidtv` · [Check the file](INSTALL-EN.md) · [Signing certificate](../SECURITY-EN.md#verify)

Source commit `1cb9da6a1547a9cc1d3fe09d65d1cecc60baf92a`. APK size 9.6 MB. File SHA-256 for `PanoramaTV-1.0.0.apk`

`6345d50e04cd26d57b62affa179c896268bc86866a706eecbc5f7a478110cdfe`

</details>

<a name="home-test"></a>

## What Home opens on build 2

We tested both paths on one Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) · Android TV 9 · PI.3933. The downloaded and installed APKs had matching SHA-256 digests. The first install attempt succeeded.

1. **App mode.** We opened PanoramaTV from Google, browsed three rows, opened VLC and Control Center, then returned to Google.
2. **Launcher selection.** No Android chooser appeared. Android accepted the command and saved PanoramaTV. With Google enabled, simulated Home presses via ADB from Settings and VLC both opened Google.
3. **Switch.** After saving the original state and checking recovery, we disabled only the stock Google launcher for the current profile with the owner's approval. Both apps and their data stayed installed. We did not have to repeat the selection. Switching without a saved preference was not tested.
4. **Return.** We restored Google's original state. Pressing Home opened Google again. Android retained the PanoramaTV preference. PanoramaTV remained available from Apps.

| Physical Home press | From Android Settings | From VLC |
|---|---|---|
| After switching | PanoramaTV | PanoramaTV |
| After wake | PanoramaTV | PanoramaTV |
| After reboot | PanoramaTV | PanoramaTV |
| After restoring Google | Google | Google |
| After another reboot | Google | Google |

**10 verified presses.** We checked the owner's observation against the active window and Android's resolved launcher each time. We repeated one attempt with an unconfirmed starting window. The expected screen appeared automatically after wake and both boots. Xiaomi's update service ran. We did not install updates.

The computer was already trusted and five Xiaomi services were already disabled. First-time authorization and downloads by an outside visitor remain untested. Recovery restores the launcher. An APK backup cannot restore settings from a removed installation.

[Try the app](INSTALL-EN.md#try) · [Replace Google](INSTALL-EN.md#google) · [Restore Google](INSTALL-EN.md#restore)

<a name="performance"></a>

## 41.8 MiB less launcher memory after reboot

| After separate reboots | Google | PanoramaTV · build 2 |
|---|---:|---:|
| Process memory (PSS) | 59.7 MiB | **17.9 MiB** |
| Available system RAM | 1,078.7 MiB | 1,132.4 MiB |
| Idle process CPU | 0.000% | 0.021% |
| System CPU | 6.80% | 6.63% |
| Median frame time | 5 ms | 6 ms |
| 95th percentile frame time | 6 ms | 9 ms |
| Android janky frames | 0 of 344 | 0 of 533 |

**Why 70%?** We subtracted 17.9 from 59.7 and divided by 59.7. PSS includes a proportional share of shared memory. Separately, available system RAM was 53.7 MiB higher. Background processes and launcher states differed. The difference is no guarantee of memory available to a player. We saw no rendering speedup.

**Method.** We rebooted with PanoramaTV first, restored Google, then rebooted again. At idle we used the median of five PSS samples about one second apart and six available RAM readings five seconds apart. CPU covers all cores over about 25 seconds. Zero means no counter increase during that interval. We moved three tiles right and three left three times with a 350 ms pause between keys. Frame times come from the Android histogram. We did not measure remote latency.

Before reboot Android flagged 3 of 533 frames for PanoramaTV and 0 of 533 on repeat. In app mode PSS was 18.2 MiB. [All nine runs in CSV](build2.csv) include the two compared here, `panorama_reboot` and `google_restored_reboot`. Empty cells mean no measurement.

## Everyday use

Press **Down** to see all apps. Hold **OK** to choose a background or move an app into the first row. Press <kbd>Up</kbd> on the first row, then <kbd>OK</kbd> on the gear **⚙️** to open Control Center. Leave the launcher idle for three minutes and Places starts by default. Its first 14 captioned photos work offline.

| Next tile · another landscape | Screensaver |
|---|---|
| [![Autumn forest behind mpv](media/music-en.jpg)](media/music-en.jpg) | [![Kuang Si Falls in Laos](media/places-en.jpg)](media/places-en.jpg) |

**One press to open a favorite app.** In Control Center choose **Remote buttons → Netflix**, pick an installed app and press **Save**. Support depends on your firmware.

On PI.3933, button learning cannot detect Prime Video. Use [the dedicated Prime Video entry](REMOTE-EN.md#prime) in build 2.

## Archive · earlier build 1 checks

**PanoramaTV 1.0.0, build 1.** We tested one Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) running Android TV 9 with firmware PI.3933. Other models and firmware versions may behave differently.

1. **Opened the app from the list.** Down expanded the grid. The first press of Back collapsed it and a second press returned us to the previous launcher.
2. **Selected PanoramaTV as the default using ADB.** The Home button opened PanoramaTV from Settings and from a test app. Back on the first row now kept the launcher open.
3. **Installed one empty test app.** A fourth row appeared without a restart. After launch, the app appeared in Recent apps. The first option in the removal dialog was Cancel. We tried cancelling, then confirmed removal in Android. The tile disappeared. The previous launcher had no removal option.
4. **Opened all ten gallery options.** With online photos enabled, Places showed Lake Constance with a Russian caption. We switched the app to English, saw English descriptions, and restored the original language. Both scheduled jobs disappeared when we disabled downloads.
5. **Left the remote alone.** With a one-minute timer, the tiles were still visible at 50 seconds. By 62 seconds the screensaver was running. A waterfall in Laos gave way to a forest in Germany. We restored the original three-minute timer.
6. **Installed the same APK again.** The previous launcher appeared temporarily. Home opened PanoramaTV without asking us to choose again. We later tested the [upgrade from build 1 to build 2](#build2) separately.
7. **Checked sleep and reboot.** The PanoramaTV tiles reappeared after wake. A full reboot brought up PanoramaTV without prompting or requiring a key press.
8. **Restored the previous launcher.** We pressed Home on the physical remote from Settings and our usual launcher opened straight away. We then reopened PanoramaTV from Apps and checked both Back and Home.

Google was already disabled during that early test. [Build 2 testing](#home-test) covers replacing the stock launcher.

### Earlier measurements · build 1 only

| Metric | Google | PanoramaTV, build 1 | Build 1 after reboot |
|---|---:|---:|---:|
| Process memory, median PSS | 63.1 MiB | 23.2 MiB | 19.9 MiB |
| Median frame time | 17 ms | 6 ms | 6 ms |
| 95th percentile frame time | 36 ms | 9 ms | 12 ms |
| Frames marked as janky | 188 of 372 | 0 of 532 | 1 of 534 |
| High input latency flags | 219 of 372 | 532 of 532 | 107 of 534 |

These earlier runs used the same box on different days. For this release see [build 2 measurements](#performance).

Both launchers were measured after the optional service changes. The measurements cover the launcher process and transitions between tiles. They do not predict how much faster a movie will start or how much RAM a player will receive.

**With the home screen idle**, PanoramaTV (build 1) used about **0.02%** of total CPU time across all cores over 26.1 seconds. We have no comparable CPU reading for Google. We didn’t measure how quickly films started or the TV responded to remote presses.

<details>
<summary>How to repeat the test and read the data</summary>

We measured Google after setup on December 30, 2026. On December 31, we tested PanoramaTV before and after a reboot. The installed apps and system conditions changed between tests. We have no frame timing or Google process memory readings from before the initial setup. The Android interface ran at 1920 × 1080 and 320 dpi. These figures alone cannot establish HDMI video quality.

We took five [process memory readings](https://developer.android.com/tools/dumpsys) about one second apart on each launcher. PSS includes a proportional share of memory shared with other processes. We pressed Right three times and Left three times, repeating the sequence three times with a 350 ms pause after each command.

The last row of the table shows a separate Android counter. In [Android 9](https://android.googlesource.com/platform/frameworks/base/+/android-9.0.0_r1/libs/hwui/JankTracker.cpp#131) this flag relates to frame buffering. It cannot tell us how many milliseconds elapsed between pressing a key and seeing a response on the TV.

[Memory samples](measurements.csv) · [Frame statistics](frames.csv) · [Idle CPU samples](cpu.csv)

The `public_100` rows refer to build 1 and `public_100_after_boot` to the same build after reboot. The `prototype` rows refer to an earlier prototype. The `system` suffix indicates memory available to the entire system.

</details>

<a name="services"></a>

## Do I need to disable Xiaomi services?

**No.** If you use PatchWall or Xiaomi channels, keep them enabled. We disabled features we didn’t use in a separate test while Google was still the launcher. Before each change, we recorded how to undo it.

- **Xiaomi Analytics.** We stopped the background analytics service. It used **15.2 MiB** of RAM before we disabled it.
- **Alphonso.** We disabled the background service and its consent prompt. We have no reliable memory reading for this service.
- **PatchWall.** We turned off Xiaomi’s recommendation catalog. Its process used **25.7 MiB**.
- **Mi Channel.** We turned off Xiaomi channels. They were idle when we measured memory.
- **Xiaomi Web Content.** We disabled Xiaomi web panels, which were also idle. We kept the system WebView used by other apps enabled.

All five components stayed disabled after reboot. The Xiaomi update service kept running. We did not test installing an update. We didn’t test whether all data collection stopped.

**How much RAM did that free up?** We measured 15.2 MiB for analytics and 25.7 MiB for PatchWall in separate tests. Android reallocates memory among apps and its cache. Adding those two numbers would overstate what we can promise a player. We saw no consistent increase in available RAM from disabling the services.

### Did we gain space for apps?

We started with **1.6 GiB free out of 5.0 GiB** for apps and their data. Disabled components and their data remained on the drive. The PanoramaTV installer was **9.6 MB**. We have no follow-up storage reading under the same conditions.

### How much RAM was available?

The system had 1,022.3 MiB available before the first change, 1,013.9 MiB during the PanoramaTV test (build 1) and 1,091.7 MiB after rebooting with the same launcher. Android uses RAM for caching and background tasks. A video player may receive only part of the memory saved by the launcher.

<details>
<summary>What we measured when disabling services</summary>

We compared the [CleanYourTV](https://github.com/Gathin23/cleanyourtv/blob/bd19f087e7cad689bceea9c2f1d95c7c92c11d82/examples/xiaomi-mi-box-s/debloat.txt) and [TV Makeover](https://github.com/paisanos-io/tv-makeover/blob/5291d022c741327cb8777a1963e309b7e5df2f68/tvs/xiaomi-mi-box-s/debloat.txt) lists. We measured the last three components together. The intermediate reading after disabling PatchWall alone was 916.3 MiB.

| Change | Available RAM before | After |
|---|---:|---:|
| Disabled Xiaomi Analytics | 1,022.3 MiB | 1,005.0 MiB |
| Disabled Alphonso | 900.6 MiB | 907.0 MiB |
| Disabled PatchWall, Mi Channel and Xiaomi Web Content | 916.2 MiB | 922.5 MiB |
| Rebooted after 62 days of uptime | 923.4 MiB | 1,097.1 MiB |

Each row compares the medians of six MemAvailable readings on either side of that step. Each baseline is different, so do not add the differences. All 29 checks over five minutes after reboot showed that the services stayed disabled. We didn’t test re-enabling them in this run.

The [optional preparation prompt](AGENT-EN.md#prepare) asks for approval before each change and stops before installation.

</details>

<details>
<summary>Identify build 1 used for the measurements</summary>

PanoramaTV 1.0.0 · version code 1 · package `org.panoramatv.androidtv` · [verify the signature](../SECURITY-EN.md#verify)

Source commit `234fc80469d5660f6c21458150e1d95057972ff1`. All 162 local tests passed. Android Lint reported no errors or warnings.

The installed file matched the SHA-256 digest of `PanoramaTV-1.0.0.apk`.

`73ec72d64cabb68d453837adc0bfc1864d800550df15c7ac2cfb7334e0c61895`

</details>

[Install and switch back](INSTALL-EN.md) · [FAQ](FAQ-EN.md) · [Credits](../THANKS-EN.md)
