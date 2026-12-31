![PanoramaTV — Mi Box 4. Panorama over a mountain lake](docs/media/banner-en.jpg)

[Русский](README.md) · [Video · 24 s](docs/media/demo-en.mp4) · [Before and after](docs/RESULTS-EN.md) · [Install and restore](docs/INSTALL-EN.md) · [Agent guides](docs/AGENT-EN.md) · [Remote buttons](docs/REMOTE-EN.md) · [FAQ](docs/FAQ-EN.md) · [Feedback](https://github.com/lyaminivan/PanoramaTV-MiBox4/issues/new/choose)

**PanoramaTV 1.0.0 · Build 2** is a launcher for Xiaomi Mi Box 4 running Android TV 9. We tested it on firmware PI.3933.

**First visit?** [Install and try PanoramaTV](docs/INSTALL-EN.md) · [Download the APK and checksums](https://github.com/lyaminivan/PanoramaTV-MiBox4/releases) · [PDF overview](docs/media/PanoramaTV-MiBox4-EN.pdf)

Install `PanoramaTV-1.0.0.apk` and open PanoramaTV from Apps. You can keep your current home screen, remote shortcuts and background services as they are.

## Your favorite apps, one press away

Open PanoramaTV to see six favorite apps against a mountain lake. Move to the next tile and autumn trees fill the screen. Press <kbd>Down</kbd> for the rest. No ads or recommendation rows on the PanoramaTV launcher.

![First row on PanoramaTV](docs/media/home-en.jpg)

If Android asks you to choose a home screen, keep your current one for now. You can then press <kbd>Back</kbd> on the first row to leave PanoramaTV.

<a name="shortcuts"></a>

## Two shortcuts for your favorite apps

Want to open VLC with the Netflix button and YouTube with Prime Video?

1. Highlight any app in the first row of PanoramaTV and press <kbd>Up</kbd> once.
2. Look for the highlighted gear **⚙️** next to Wi-Fi in the top right. Press <kbd>OK</kbd>.
3. In **Control Center**, open **Remote buttons**, just below Settings.

### Netflix · all you need is the remote

In Remote buttons, select **Netflix**, choose VLC or another installed app and select **Save**. Close the menu and press the Netflix button. If Android asks how to open the link, choose **PanoramaTV**. [What if Netflix itself opens?](docs/REMOTE-EN.md#netflix)

### Open YouTube with the Prime Video button

On Mi Box 4 with Android TV 9 and PI.3933, start with the remote. [Prime Video missing or already opens an app?](docs/REMOTE-EN.md#prime)

**Before you start.** This shortcut needs `READ_LOGS`. It lets the entire app read system logs that may contain private information. Access stays in place until you revoke it separately. The home screen and Netflix shortcut work without it.

1. **On your TV**, open [Remote buttons](docs/REMOTE-EN.md#menu), then **Prime Video** and **Choose action**. Select YouTube and press <kbd>OK</kbd>. Skip the selection if YouTube is already listed. If you see **Turn on**, go straight to step 5.
2. **Connect your computer and Mi Box to the same home Wi-Fi network.** Keep the remote handy.
3. **On your computer**, open Codex or another agent that can run commands. [Open the agent instructions](docs/Prime-Video-EN.txt), copy the whole file and send it in a new private chat along with “Help me connect my Mi Box and open YouTube with the Prime Video button. Take me through one step at a time.”
4. **Follow the prompts.** If the agent asks for the IP address, open network settings on your box and select your Wi-Fi network. Only approve your own computer on the TV. If you agree, approve log access separately. Wait for the agent to confirm that PanoramaTV has restarted.
5. **Reopen the Prime Video menu** and select **Turn on**. Starting from Cancel, press <kbd>Down</kbd> once for a trial (**Until reboot**) or twice for regular use (**Enable autostart**). Press <kbd>OK</kbd>.

**Test it** by closing the menu and pressing Prime Video once. YouTube should open exactly once. [If something goes wrong](docs/REMOTE-EN.md#prime-off), stop testing.

[Five steps with an agent](docs/AGENT-EN.md#prime-agent) · [Agent cannot find the box](docs/AGENT-EN.md#connect) · [Turn on is missing](docs/REMOTE-EN.md#prime) · [Turn off and revoke access](docs/AGENT-EN.md#undo) · [Test results](docs/RESULTS-EN.md#build2)

## From the original screen to PanoramaTV

How much memory does the home screen use? On the same Mi Box 4, Google’s launcher used **63.1 MiB** of RAM and PanoramaTV 1.0.0 (build 1) used **23.2 MiB**. After a reboot, PanoramaTV opened automatically and used **19.9 MiB**. The memory available for video playback also depends on other apps.

We also turned off background analytics, the PatchWall storefront and Xiaomi channels. They stayed off after a reboot and the Xiaomi update service kept running. **This step is optional.**

[Before and after on Mi Box 4](docs/RESULTS-EN.md) · [Optional preparation with an agent](docs/AGENT-EN.md#prepare)

## Using the remote

| <kbd>Down</kbd> · All apps | **Hold OK** · Edit tile |
|---|---|
| [![Expanded app grid](docs/media/grid-en.jpg)](docs/media/grid-en.jpg) | [![Change the background, icon or position, or request an uninstall](docs/media/edit-en.jpg)](docs/media/edit-en.jpg) |
| **⚙️** · Control Center | **Screensaver** · Gallery |
| [![Settings, remote buttons, recent apps and language](docs/media/center-en.jpg)](docs/media/center-en.jpg) | [![Ten screensaver options](docs/media/gallery-en.jpg)](docs/media/gallery-en.jpg) |

Places includes 14 captioned photos. [Online photos from Wikimedia](docs/FAQ-EN.md#privacy) are off by default.

The screenshots and video show a [sample layout](docs/MEDIA.md). On your TV, PanoramaTV displays the apps you have installed. Third-party apps are not bundled.

## Feedback

[Report a bug](https://github.com/lyaminivan/PanoramaTV-MiBox4/issues/new?template=bug_report.md) · [Suggest an improvement](https://github.com/lyaminivan/PanoramaTV-MiBox4/issues/new?template=feature_request.md) · [Ask a question](https://github.com/lyaminivan/PanoramaTV-MiBox4/issues/new?template=question.md)

Check [open issues](https://github.com/lyaminivan/PanoramaTV-MiBox4/issues) first. If you have the same problem, leave a comment there. Otherwise, choose a form and write in English or Russian. Replies appear in the same thread.

Hide personal details in screenshots and leave out system logs. [Report potential vulnerabilities privately](SECURITY-EN.md#feedback).

## Support PanoramaTV

If you enjoy PanoramaTV, you can [support Lyamin Studio with a one-time donation on Boosty](https://boosty.to/lyaminstudio/donate).

Thank you for supporting the project and sharing your feedback!

---

[@lyaminivan](https://github.com/lyaminivan) maintains the PanoramaTV adaptation for Mi Box 4. It builds on CleanYourTV by Gathin and contributors. [Credits](THANKS-EN.md) · [MIT code license](LICENSE) · [Third-party notices](THIRD_PARTY.md)

**For developers** · [Architecture](docs/ARCHITECTURE-EN.md) · [Build and verify](docs/RELEASE-EN.md) · [Security](SECURITY-EN.md)
