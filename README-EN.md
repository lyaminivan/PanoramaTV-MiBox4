![PanoramaTV — Mi Box 4. Panorama over a mountain lake](docs/media/banner-en.jpg)

[Русский](README.md) · [Start here](docs/INSTALL-EN.md) · [Gallery](docs/GALLERY-EN.md) · [Video · 24 s](docs/media/demo-en.mp4) · [Before and after](docs/RESULTS-EN.md) · [Remote buttons](docs/REMOTE-EN.md) · [FAQ](docs/FAQ-EN.md) · [Feedback](https://github.com/lyaminivan/PanoramaTV-MiBox4/issues/new/choose)

## A lighter home screen for Mi Box 4

**In our test, PanoramaTV used 70% less RAM than the Google launcher.** Your six favorites appear first, with no ads or recommendation rows. Move one tile over and the mountain lake gives way to an autumn forest. Press <kbd>Down</kbd> for all apps.

| After reboot | Google | PanoramaTV · build 2 |
|---|---:|---:|
| Launcher process memory | 59.7 MiB | **17.9 MiB** |
| Median frame time while browsing | 5 ms | **6 ms** |

The launcher used **41.8 MiB less memory** in separate runs on the same Mi Box 4. Android flagged zero janky frames in both post-reboot runs. We saw no rendering speedup. [Measurements and conditions](docs/RESULTS-EN.md#performance).

**Two ways to use it.** Open PanoramaTV from Apps and keep Google, or [make it your home screen](docs/INSTALL-EN.md#home). On our PI.3933 box we had to disable the Google launcher. You can [bring it back without reinstalling](docs/INSTALL-EN.md#restore).

**[Start from scratch](docs/INSTALL-EN.md)** · [Download PanoramaTV 1.0.0, build 2](https://github.com/lyaminivan/PanoramaTV-MiBox4/releases) · [PDF overview](docs/media/PanoramaTV-MiBox4-EN.pdf)

![First row on PanoramaTV](docs/media/home-en.jpg)

## How I set up my Mi Box 4

I wanted my favorite apps to be the first thing I saw when I turned on the TV. I put six tiles in the first row and chose a different background for each. When I put the remote down, the screen can turn into a koi pond or a snowy cabin.

| Koi pond | Winter cabin |
|---|---|
| [![Koi pond on Mi Box 4](docs/gallery/mibox-pond.png)](docs/GALLERY-EN.md#device) | [![A snowy evening on Mi Box 4](docs/gallery/mibox-cabin.png)](docs/GALLERY-EN.md#device) |

**[Browse all 40 screenshots](docs/GALLERY-EN.md)** · [My remote setup](docs/GALLERY-EN.md#remote) · [All screensavers](docs/GALLERY-EN.md#savers)

I captured these two scenes on the box. The menus in the gallery use sample tiles.

<a name="first-run"></a>

## From first connection to the Home button

For Mi Box 4 running Android TV 9 with firmware PI.3933. Have your computer, remote and home Wi-Fi ready. The agent runs commands for you and asks before each change.

1. **Download two files.** Open **Assets** in [Releases](https://github.com/lyaminivan/PanoramaTV-MiBox4/releases). Save `PanoramaTV-1.0.0.apk` and `SHA256SUMS.txt` in the same folder.
2. **Connect your box.** Put your computer and Mi Box on the same Wi-Fi network. Open Codex or another agent with terminal access on your computer. [Copy the full first-time setup instructions](docs/Start-EN.txt) into a new private chat. Add the folder location and send the message. [How to approve the connection on your TV](docs/INSTALL-EN.md#connect).
3. **Choose what to keep.** The agent saves a recovery plan, then asks about five background services one by one. Use PatchWall or Xiaomi channels? Keep them on. [You can skip all five changes](docs/INSTALL-EN.md#services).
4. **Try PanoramaTV.** Once the agent verifies the file, approve installation. Keep your current home screen for now. Open PanoramaTV from Apps, browse the tiles and launch a favorite streaming app.
5. **Choose what Home opens.** You can stop here. To replace Google, [follow the remote checks](docs/INSTALL-EN.md#home). Only approve disabling the stock launcher once you have verified your recovery plan. [Finish setup](docs/INSTALL-EN.md#finish) either way.

**Just want a look?** [Install from a USB drive](docs/INSTALL-EN.md#manual) without an agent or service changes. Press <kbd>Down</kbd> to see all apps. With your current launcher still the default, press <kbd>Back</kbd> on the first row to leave PanoramaTV.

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
