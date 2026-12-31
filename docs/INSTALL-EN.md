# Set up Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) from scratch

[Русский](INSTALL.md) · [Overview](../README-EN.md) · [Try it first](#manual) · [Home button](#home) · [Restore](#restore) · [Update](#update)

**Try it first** in steps 1–4. Home stays with Google. **To replace Google**, continue to [step 5](#home). Our box required disabling the Google launcher. Its app and data stayed on the box. Save the [recovery instructions](#restore) on your computer first.

This first-time agent guide is for **Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) with Android TV 9 and PI.3933**, a working Google launcher, a remote and a computer. To try the interface on its own, [use a USB drive](#manual). Already have PanoramaTV? [Go to updates](#update).

<a name="download"></a>

## 1. Download two files on your computer

1. Open [Releases on GitHub](https://github.com/lyaminivan/PanoramaTV-MiBox4/releases) and find **PanoramaTV 1.0.0, build 2**. Expand **Assets** below the description.
2. Create a folder called `PanoramaTV`. Save **`PanoramaTV-1.0.0.apk`** (the app) and **`SHA256SUMS.txt`** (verification data) in it. Leave both files as they are.
3. Open that folder in Codex or another agent that can run commands on your computer. If you do not have one, [use a USB drive](#manual). Your agent needs ADB from [Platform Tools](https://developer.android.com/tools/releases/platform-tools) and apksigner and aapt from [Android SDK Build Tools](https://developer.android.com/tools/releases/build-tools).

If the release or either file is missing, wait for publication. The **Source code** archive cannot install the app.

<a name="connect"></a>

## 2. Connect your box to the agent

1. Turn on the TV and Mi Box. Connect the box and your computer to the same home Wi-Fi network. Keep the remote handy.
2. [Open the first-time setup instructions](Start-EN.txt). Copy **the entire text** into a new private chat with the agent and send it as one message. Add the folder location if needed. Stay in that chat for the remaining steps.
3. The agent will check the files and explain which buttons to press. If it asks for the IP address, open Android Settings on the box, then **Network & Internet** and your Wi-Fi network. Share the address only in the private chat.
4. If the TV shows a debugging request, approve **only your own computer**. Press <kbd>Home</kbd> from Android Settings and tell the agent which screen opened.

**How do I know it worked?** The agent should confirm the box model, Android version, firmware and current launcher. If they differ from those listed above, leave all services enabled.

<details>
<summary>The computer cannot find the box or there is no prompt on the TV</summary>

The agent uses a program called [ADB](https://developer.android.com/tools/adb). Being on the same Wi-Fi network may be insufficient. Ask the agent to check ADB, then [follow the connection steps](AGENT-EN.md#connect). Android 9 may require USB for the initial connection. Keep router ports closed. If the box cannot connect, restore your debugging settings and use a USB drive.

</details>

<a name="services"></a>

## 3. Decide which services to keep

Ask the agent to show you **where it saved the initial settings and recovery plan**. The folder records what was enabled and how to restore it. It cannot restore firmware, passwords or app data.

After the first measurements, the agent will ask about each feature separately. If unsure, say **“Keep it.”** You can also say **“Skip all service changes and go to installation.”**

| What the agent asks about | What changes if you turn it off |
|---|---|
| Xiaomi Analytics | This Xiaomi analytics service stops. |
| Alphonso | The background service and its consent prompt stop. |
| PatchWall | Xiaomi’s recommendation storefront disappears. Keep it if you use it. |
| Mi Channel | Xiaomi channels disappear. |
| Xiaomi Web Content | Xiaomi web panels turn off. Android System WebView stays enabled. |

After each change, check Wi-Fi, Settings, Home and a favorite app. The agent repeats the measurements and checks again after five minutes. If something breaks, say **“Stop. Help me undo the last change.”**

The apps stay installed. We saw no sustained gain in available RAM from these five changes. [See the measurements](RESULTS-EN.md#services). Google’s launcher and system updates are outside this list.

<a name="try"></a>

## 4. Install and try PanoramaTV

1. Once the agent has verified the file and signature and asks to proceed, say **“Yes, install PanoramaTV. Keep my current home screen for now.”** [What the agent checks](#verify).
2. Press <kbd>Home</kbd> after installation. If Android asks what to open, choose your usual launcher first. Ask the agent to confirm that Home still opens your usual launcher before testing.
3. Open **Apps → PanoramaTV**. Press <kbd>Down</kbd> and launch an app. Use <kbd>Back</kbd> to leave it. If Google opens, reopen PanoramaTV from Apps. If the grid is expanded, press <kbd>Back</kbd> once to collapse it.
4. Press <kbd>Up</kbd> on the first row. When the gear **⚙️** next to Wi-Fi is highlighted, press <kbd>OK</kbd>. Control Center should open. Press <kbd>Back</kbd> to close it.
5. Press <kbd>Back</kbd> on the first row. PanoramaTV should close while another launcher is the default. Check that <kbd>Home</kbd> returns to your usual screen.

**Want to stop here?** Tell the agent “Keep my previous home screen and finish setup.” [Restore your debugging settings](#finish). PanoramaTV stays in Apps. Installation and Home selection need no access to system logs.

<a name="home"></a>

## 5. Choose what Home opens

**Keep Google.** You are done. Tell the agent “Keep Google and finish setup.” [Close the connection](#finish).

**Switch to PanoramaTV.** Keep your computer nearby and continue in the same chat.

1. Say **“Check how to make PanoramaTV my home screen. Keep Google enabled at first.”** The agent checks both launchers and your recovery plan.
2. If Android offers a choice, try PanoramaTV once. Confirm Always for a permanent selection. Our PI.3933 box had no menu. The agent asked separately to save the selection from the computer.
3. Open Android Settings and press <kbd>Home</kbd> on the remote. Repeat from another app such as VLC. If both open PanoramaTV, [finish setup](#finish). Leave Google enabled.

<a name="google"></a>

### If both presses open Google

This happened on our Xiaomi Mi Box S (MIBOX4, MDZ-22-AB). Android returned `Success` and saved PanoramaTV, but Home still opened Google. [Test results](RESULTS-EN.md#home-test).

1. If opening PanoramaTV from Apps suits you, [finish setup](#finish). For full replacement ask **“Show the recovery plan and check step 7B. Do not disable anything yet.”**
2. Confirm PanoramaTV opens from its tile and launches apps. Save the recovery plan on your computer, including how to reconnect. If you cannot reconnect after a failure, keep Google.
3. Only after these checks confirm **“Disable only the Google home screen for my profile. Do not uninstall anything.”** PanoramaTV will be your remaining launcher. You may need a computer with ADB to recover if it stops working.
4. Repeat the two remote checks. Both should open PanoramaTV. On failure [restore Google immediately](#restore). Never uninstall PanoramaTV or clear its data while Google is disabled.

<a name="finish"></a>

### Before closing the chat

- If you want to test sleep, approve that separately. Wake the box with the remote and test Home. Wi-Fi can disconnect during sleep.
- To test a reboot, finish watching and approve the restart separately. Check which screen appears without pressing a button.
- Save the agent’s report and recovery folder location. Restore USB debugging, network debugging and developer options to their original state even after a failure. Closing the chat alone will not do this.

Next you can [configure Netflix and Prime Video](REMOTE-EN.md) or [choose a screensaver](FAQ-EN.md#saver).

<a name="manual"></a>

## Try it with a USB drive

1. [Download both files](#download) and [verify the APK](#verify). Check that Home opens your usual launcher.
2. Copy only `PanoramaTV-1.0.0.apk` to a USB drive. Plug it into the box. Open the APK in a trusted file manager and select **Install**.
3. Restore the original installation permission for the file manager if you changed it.
4. [Check the remote and app launches](#try), starting with the second item. You can keep all Xiaomi services enabled.

<a name="verify"></a>

## Verify the download

If you use an agent, it does this on your computer. To verify the file yourself, follow the steps below.

**Only the APK goes on the TV.** `PanoramaTV-source.zip` contains [the app source and build files for that APK](RELEASE-EN.md). GitHub generates the **Source code** archives from the release tag. Those archives also include later documentation updates. The checksum for `PanoramaTV-source.zip` applies only to that file.

The public release uses package `org.panoramatv.androidtv`, version 1.0.0, version code `2`. Run the command for your computer in the download folder.

| System | Command |
|---|---|
| macOS | `shasum -a 256 PanoramaTV-1.0.0.apk` |
| Linux | `sha256sum PanoramaTV-1.0.0.apk` |
| Windows PowerShell | `Get-FileHash .\PanoramaTV-1.0.0.apk -Algorithm SHA256` |

Compare your result with the `PanoramaTV-1.0.0.apk` line in `SHA256SUMS.txt`. The source archive has its own checksum. Verify the [signing certificate](../SECURITY-EN.md#verify). Stop on any mismatch.

**How to identify build 2.** Both builds use the filename `PanoramaTV-1.0.0.apk`. Build 2 has version code `2` and the following file SHA-256.

`6345d50e04cd26d57b62affa179c896268bc86866a706eecbc5f7a478110cdfe`

We verified both an update from build 1 retaining app data and a separate clean install of build 2 on one Xiaomi Mi Box S (MIBOX4, MDZ-22-AB). The certificate is unchanged. The agent also checks the installed APK against the downloaded SHA-256. [Results](RESULTS-EN.md#build2).

<a name="restore"></a>

## Restore your original launcher

**If you disabled the Google launcher**, restore it first. Use your computer, saved plan and the same private chat. If debugging was turned off, [reconnect](#connect) using the saved plan without repeating installation.

If the chat is gone, start a new private chat. Point the agent to your saved plan and send the [instructions](Start-EN.txt) with **“Only recover via step 7C. Do not repeat installation. Check my saved plan first.”**

1. Say **“Restore the Google launcher using the saved plan from step 7C. Leave PanoramaTV installed.”** If Google stayed enabled, restore it in the launcher menu or ask the agent to use the saved component.
2. After confirmation press <kbd>Home</kbd> from Settings and from another app. Both must open Google. The current window may stay visible until the first press. If Google fails, keep both launchers installed, stay connected and stop further changes.
3. Open PanoramaTV from Apps and exit with Back. Optionally approve a reboot separately and check Google again. [Finish the connection](#finish) after all changes.

**Other optional changes to undo**

- If you changed your remote, [reset Netflix](REMOTE-EN.md#netflix) and turn off the [Prime Video handler](REMOTE-EN.md#prime). Reset its action too if you want to remove the shortcut. Changing launchers or resetting the button leaves log access in place. If you granted `READ_LOGS`, follow the [revocation guide](AGENT-EN.md#undo) and check the Home button again.
- To restore Xiaomi services, tell the agent **“Use our saved plan to restore only the services we turned off. Ask about each one separately.”** Test each feature as you go. Removing PanoramaTV will not restore those services.
- To remove PanoramaTV, confirm that Home opens your previous launcher. In Android Settings, go to **Apps → PanoramaTV → Uninstall**. This erases the app’s settings, history and cache.

<a name="update"></a>

## Already have PanoramaTV?

Skip the first-time setup and service changes. Save your old APK and check that another home screen works. [Verify the new file and signature](#verify). Only install over the existing version if the signing certificate matches and the version code is higher. Test Home after the update. If anything fails, keep the app installed.
