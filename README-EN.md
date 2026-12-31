![PanoramaTV — Mi Box 4. Panorama over a mountain lake](docs/media/banner-en.jpg)

[Русский](README.md) · [Video · 24 s](docs/media/demo-en.mp4) · [Before and after](docs/RESULTS-EN.md) · [Install and restore](docs/INSTALL-EN.md) · [AI prompt](docs/AGENT-EN.md) · [Remote buttons](docs/REMOTE-EN.md) · [FAQ](docs/FAQ-EN.md)

**[Download the APK and checksums](https://github.com/lyaminivan/PanoramaTV-MiBox4/releases)** · Version 1.0.0, build 2 · Tested on Xiaomi Mi Box 4 with Android TV 9 (PI.3933).

## Your favorite apps, one press away

Press Home. Six favorite apps appear against a mountain lake. Move to the next tile and autumn trees fill the screen. Press **Down** for the rest. No ads or recommendation rows on the PanoramaTV launcher.

![First row on PanoramaTV](docs/media/home-en.jpg)

**Try it without replacing your launcher.** [Install PanoramaTV 1.0.0](docs/INSTALL-EN.md) on Xiaomi Mi Box 4 with Android TV 9 and open it from Apps. Press Back on the first row to leave while your usual launcher is still the default. If Android asks for a launcher after installation, keep your current one for now.

## Two shortcuts for your favorite apps

Want to open VLC with Netflix and YouTube with Prime Video? **PanoramaTV 1.0.0, build 2** lets you choose both actions in Control Center. From the first row, press **Up → OK → Remote buttons**.

- [Netflix](docs/REMOTE-EN.md#netflix) — choose an app or Recent apps and press **Save**. On compatible firmware you only need the remote.
- [Prime Video](docs/REMOTE-EN.md#prime) — choose an action and select **Until reboot** or **Enable autostart**. Available on Mi Box 4 running Android TV 9, firmware PI.3933.

The Prime Video shortcut is off by default. Only this shortcut requires a separate `READ_LOGS` grant via ADB. It gives the entire app access to system logs, which may contain private information from other apps.

[Set up or turn off Prime Video with an agent](docs/Prime-Video-EN.txt) · [Build 2 test results](docs/RESULTS-EN.md#build2)

## From the original screen to PanoramaTV

How much memory does the home screen use? On the same Mi Box 4, Google’s launcher used **63.1 MiB** of RAM and PanoramaTV 1.0.0 (build 1) used **23.2 MiB**. After a reboot, PanoramaTV opened automatically and used **19.9 MiB**. The memory available for video playback also depends on other apps.

We also turned off background analytics, the PatchWall storefront and Xiaomi channels. They stayed off after a reboot and the Xiaomi update service kept running. **This step is optional.**

[Before and after on Mi Box 4](docs/RESULTS-EN.md) · [Optional preparation with an agent](docs/AGENT-EN.md)

## Using the remote

| **Down** · All apps | **Hold OK** · Edit tile |
|---|---|
| [![Expanded app grid](docs/media/grid-en.jpg)](docs/media/grid-en.jpg) | [![Change the background, icon or position, or request an uninstall](docs/media/edit-en.jpg)](docs/media/edit-en.jpg) |
| **Up, then OK** · Control Center | **Screensaver** · Gallery |
| [![Settings, remote buttons, recent apps and language](docs/media/center-en.jpg)](docs/media/center-en.jpg) | [![Ten screensaver options](docs/media/gallery-en.jpg)](docs/media/gallery-en.jpg) |

Places includes 14 captioned photos. [Online photos from Wikimedia](docs/FAQ-EN.md#privacy) are off by default.

The screenshots and video show a [sample layout](docs/MEDIA.md). On your TV, Panorama displays your installed apps.

[Acknowledgments](THANKS-EN.md) · [Security](SECURITY.md) · [Build](docs/RELEASE.md) · [Licenses](THIRD_PARTY.md)
