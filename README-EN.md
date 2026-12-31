![PanoramaTV — Mi Box 4. Panorama over a mountain lake](docs/media/banner-en.jpg)

[Русский](README.md) · [Start here](docs/INSTALL-EN.md) · [Video · 24 s](docs/media/demo-en.mp4) · [Before and after](docs/RESULTS-EN.md) · [Remote buttons](docs/REMOTE-EN.md) · [FAQ](docs/FAQ-EN.md) · [Feedback](https://github.com/lyaminivan/PanoramaTV-MiBox4/issues/new/choose)

## Same Mi Box 4. A home screen that flies

We built **PanoramaTV** to make browsing apps feel smooth even on a box with limited memory. Open PanoramaTV to see six favorites. Move one tile over and the mountain lake gives way to an autumn forest. No ads or recommendation rows on the home screen.

**In our test, PanoramaTV used nearly 40 MiB less RAM than the Google launcher.** The difference stood out when moving between tiles. A typical frame took 6 milliseconds to render instead of 17.

| What we measured | Google | PanoramaTV · build 1 | Change |
|---|---:|---:|---:|
| Launcher memory | 63.1 MiB | **23.2 MiB** | **−63%** |
| Frame time while moving between tiles | 17 ms | **6 ms** | **−65%** |

These are medians from the same box on different days. After a reboot, PanoramaTV used **19.9 MiB** and frame time stayed at **6 ms**. We have not repeated these measurements on build 2 or measured video startup time. [How we calculated the figures](docs/RESULTS-EN.md#performance).

**[Start from scratch](docs/INSTALL-EN.md)** · [Download PanoramaTV 1.0.0, build 2](https://github.com/lyaminivan/PanoramaTV-MiBox4/releases) · [PDF overview](docs/media/PanoramaTV-MiBox4-EN.pdf)

![First row on PanoramaTV](docs/media/home-en.jpg)

<a name="first-run"></a>

## From first connection to the Home button

For Mi Box 4 running Android TV 9 with firmware PI.3933. Have your computer, remote and home Wi-Fi ready. The agent runs commands for you and asks before each change.

1. **Download two files.** Open **Assets** in [Releases](https://github.com/lyaminivan/PanoramaTV-MiBox4/releases). Save `PanoramaTV-1.0.0.apk` and `SHA256SUMS.txt` in the same folder.
2. **Connect your box.** Put your computer and Mi Box on the same Wi-Fi network. Open Codex or another agent with terminal access on your computer. [Copy the full first-time setup instructions](docs/Start-EN.txt) into a new private chat. Add the folder location and send the message. [How to approve the connection on your TV](docs/INSTALL-EN.md#connect).
3. **Choose what to keep.** The agent saves a recovery plan, then asks about five background services one by one. Use PatchWall or Xiaomi channels? Keep them on. [You can skip all five changes](docs/INSTALL-EN.md#services).
4. **Try PanoramaTV.** Once the agent verifies the file, approve installation. Keep your current home screen for now. Open PanoramaTV from Apps, browse the tiles and launch a favorite streaming app.
5. **Set up Home.** If you like it, [choose PanoramaTV as your home screen](docs/INSTALL-EN.md#home). Open Android Settings and press <kbd>Home</kbd>. You should see your tiles. [Finish setup and restore debugging settings](docs/INSTALL-EN.md#finish).

On PI.3933 the Home button may still open Google. Leave it enabled and open PanoramaTV from Apps. [If your choice did not stick](docs/INSTALL-EN.md#google) · [How to undo changes](docs/INSTALL-EN.md#restore).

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
