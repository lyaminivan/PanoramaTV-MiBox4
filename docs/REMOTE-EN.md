# Netflix and Prime Video buttons on Xiaomi Mi Box S (MIBOX4, MDZ-22-AB)

[Русский](REMOTE.md) · [Overview](../README-EN.md) · [Before and after](RESULTS-EN.md) · [FAQ](FAQ-EN.md)

[Set up Netflix](#netflix) · [Turn on Prime Video](#prime) · [Turn off and revoke access](#prime-off) · [Map a spare button](#spare)

<a name="menu"></a>

## Find Remote buttons

1. Open **PanoramaTV**. Highlight any tile in the first row and press <kbd>Up</kbd> once.
2. When the gear **⚙️** next to Wi-Fi in the top right is highlighted, briefly press <kbd>OK</kbd>.
3. In **Control Center**, find **Remote buttons** with the subtitle “Actions and gestures” and press <kbd>OK</kbd>. It is just below Settings. “Remotes & accessories” opens Bluetooth settings.

| 1 · Find ⚙️ at the top right | 2 · Open Remote buttons |
|---|---|
| [![Gear beside Wi-Fi on the home screen](media/home-en.jpg)](media/home-en.jpg) | [![Remote buttons below Settings in Control Center](media/center-en.jpg)](media/center-en.jpg) |

**Choose the button by name in the menu.** Netflix and Prime Video each have their own entry. Only press the physical button when you are ready to test. “Map a button” is for [other keys](#spare).

The screenshot below shows the build 2 menu for a compatible Mi Box. [See the Prime Video setup screens](GALLERY-EN.md#prime).

<a name="netflix"></a>

## Open a favorite app with the Netflix button

1. Install the app you want to open and check that its tile works.
2. Open [Remote buttons](#menu) and select **Netflix**. All you need is the remote.
3. Pick an app or **Recent apps** and press **Save**. We use VLC below.
4. Close the menu and press the Netflix button once. If Android asks which app should open the link, choose **PanoramaTV**. Try the one-time option first if available.
5. Repeat from Android Settings. One press should open your target once. If prompted again, you can save the choice.

| 1 · Choose Netflix | 2 · Check the action and save |
|---|---|
| [![Netflix in Remote buttons](media/buttons-en.jpg)](media/buttons-en.jpg) | [![Save Netflix to VLC](media/netflix-en.jpg)](media/netflix-en.jpg) |

**Change apps** by selecting a different target and saving it. **Undo** with **Netflix → Reset action**. If you also changed an Android link preference, review it in the relevant app’s system settings.

<details>
<summary>Why does the button still open Netflix or do nothing?</summary>

On compatible firmware the remote opens `nflx://www.netflix.com/`. Once enabled, PanoramaTV can handle this link even from another app. A regular link can also trigger the action. If you select Recent apps, that can display your launch history.

If another app already owns the link, check its Android default settings. Clear the association only if you want to change it. If the firmware opens Netflix directly, the shortcut may not work. Netflix mapping needs no system log permission.

</details>

<a name="prime"></a>

## Open YouTube with the Prime Video button

You can also choose another installed app or Recent apps. Have your remote and a computer ready. The shortcut and autostart are off by default.

### 1. Choose the app on your TV

Open [Remote buttons](#menu) in PanoramaTV and select **Prime Video**. If the button already opens Prime Video or another app before you set up PanoramaTV, stop. Two apps could open at once. Leave system apps as they are.

- **Prime Video missing?** This entry is available in PanoramaTV 1.0.0 build 2 only on Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) · `oneday` running Android TV 9 with firmware `PI.3933 release-keys`. Leave permissions unchanged. You can [map a spare button](#spare).
- **Prime Video listed?** Select **Choose action**, highlight **YouTube** and press <kbd>OK</kbd>. Its name appears under “Choose action”. This saves your choice. The shortcut stays off.
- **YouTube already selected?** Skip this step. Saving even the same app again turns off the shortcut and autostart.

### 2. If you see “READ_LOGS required”, use your computer

Already see **Turn on**? [Go to step 3](#prime-enable). If you see **Turn off**, [test the button](#prime-test).

**Shortcut disabled** with **READ_LOGS required** means Android needs a separate permission. You cannot grant it with the remote. ADB is the tool that connects your computer to your box.

**Decide whether to allow access.** [READ_LOGS](https://developer.android.com/reference/android/Manifest.permission#READ_LOGS) lets the entire app read system logs that can include private information from other apps. Access remains after the trial ends. If you prefer to keep logs private, leave the shortcut off.

**With an agent.** [Follow the five steps](AGENT-EN.md#prime-agent). If the agent cannot find the box, [check the connection](AGENT-EN.md#connect). Copy the entire file below into a private chat with Codex or another agent with terminal access on your computer. Add a request such as “Open YouTube with Prime Video until reboot.” Approve log access separately.

[Prime Video setup prompt](Prime-Video-EN.txt)

**On your own.** If you already use ADB, [open the commands and checks](#prime-adb). The first grant requires a new PanoramaTV process. Wait for confirmation that the app has restarted. Never stop your only working launcher.

<a name="prime-enable"></a>

### 3. Return to your remote and select Turn on

Reopen [Remote buttons](#menu), then **Prime Video**. Check that YouTube appears under “Choose action”. Highlight **Turn on** and press <kbd>OK</kbd>. The **System log access** screen opens with **Cancel** selected. Pressing OK now leaves the shortcut off.

| Goal | Starting from Cancel | Duration |
|---|---|---|
| Try it | Press <kbd>Down</kbd> once, highlight **Until reboot**, then press <kbd>OK</kbd> | Until the app process stops, the box reboots or PanoramaTV updates. |
| Keep it on | Press <kbd>Down</kbd> twice, highlight **Enable autostart**, then press <kbd>OK</kbd> | Resumes after a reboot or PanoramaTV update while the permission and assignment remain in place. |

To switch from a trial to autostart, select **Turn off**. Reopen Prime Video and select **Turn on** again. Your app choice stays saved. Log reading pauses during sleep and resumes on wake if the service is still running.

<a name="prime-test"></a>

### 4. Test the result

After activation, Control Center opens. Open **Remote buttons**. Look for **On · YouTube** under Prime Video. Close the menu and press the physical Prime Video button once. If YouTube opened exactly once, repeat the test from Android Settings.

If nothing happens, two apps launch or Prime Video itself opens, stop testing. [Turn off the shortcut and separately revoke any access granted for the trial](#prime-off). Leave system apps alone.

[Our Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) test](RESULTS-EN.md#build2) opened YouTube once per press in Until reboot mode. The stock Prime Video app was already disabled. Some Russian hints were cut off on our TV. The table above gives the full mode names.

<a name="prime-off"></a>

### Turn off the shortcut and remove access

- **Keep your app choice.** Select **Turn off** in the Prime Video menu. This also turns off autostart.
- **Clear your choice.** Select **Reset shortcut**.
- **Revoke log access.** Both actions above leave permission in place. Use your computer to [revoke it with an agent](AGENT-EN.md#undo) or use the commands below. First test another working home screen. Android may stop PanoramaTV during revocation.

<a name="prime-adb"></a>

<details>
<summary>Grant or revoke system log access via ADB</summary>

[READ_LOGS](https://developer.android.com/reference/android/Manifest.permission#READ_LOGS) gives **the entire app** access to system logs that may contain private data from other apps. The handler looks for the system button event without saving or sending logs.

**Before granting or revoking access**, record the initial developer options, USB and network debugging settings. Use a trusted computer. Replace `SERIAL` with your own device identifier listed as `device` in `adb devices -l`. Verify model, firmware, Android profile (ID 0), package `org.panoramatv.androidtv`, version 1.0.0, code 2 and the [installed APK signature](../SECURITY-EN.md#verify). Step 2 of the [agent prompt](Prime-Video-EN.txt) explains how to verify the installed `base.apk` and current process.

Use `adb -s SERIAL shell dumpsys package org.panoramatv.androidtv` to check that the app declares `READ_LOGS`. Separately check the actual grant by looking for `android.permission.READ_LOGS: granted=true`. Stop if the version or signature differs or any result is unclear.

**Grant** only with the owner's explicit approval and only if missing.

```sh
adb -s SERIAL shell pm grant --user 0 org.panoramatv.androidtv android.permission.READ_LOGS
```

Recheck `granted=true`. A new grant requires a fresh PanoramaTV process. Compare the PID before and after the grant as described in the agent prompt. Never stop the current or only working launcher. Our test box did not need a reboot. Before rebooting, verify a working fallback launcher and finish playback. After rebooting, check the device, Home button and permission.

**Revocation** may stop PanoramaTV. Turn off the handler and autostart first. Confirm that access is still granted. Use the remote to verify another working launcher. If PanoramaTV is the only working launcher or the fallback is unverified, stop. Otherwise get separate owner approval for revocation.

```sh
adb -s SERIAL shell pm revoke --user 0 org.panoramatv.androidtv android.permission.READ_LOGS
```

After revocation, check `dumpsys package` again. The `READ_LOGS` permission should no longer show `granted=true`. Test the Home button. If the old process remains, follow the restart safeguards in the agent prompt. Restore developer options and debugging settings changed during the session, even if you stopped early.

</details>

<a name="spare"></a>

## Three actions on one spare button

In [Remote buttons](#menu), choose **Map a button** and press an available color key. F1–F12 on a connected keyboard can also work. Repeat for each gesture. Pressing OK on an action saves it immediately. For example, a short press opens YouTube, holding for at least 0.5 seconds opens VLC and a double press within 0.3 seconds opens Recent apps.

| Learn a button | Choose a gesture |
|---|---|
| [![Waiting for a button](media/learn-en.jpg)](media/learn-en.jpg) | [![Available gestures for the red button](media/gestures-en.jpg)](media/gestures-en.jpg) |

These mappings apply on the main screen outside menus and screensavers. To remove one gesture, select its saved entry and choose **Reset action**. Arrows, OK, Home, Back, power, volume and voice search keep their usual functions.

<details>
<summary><a name="agent"></a>Prompt for a guided remote setup</summary>

Replace the examples with your preferred apps. Only the remote is needed for this check.

```text
Walk me through remote setup in PanoramaTV 1.0.0 one step at a time.
Wait for my reply. Do not connect to my box, install anything, disable
any apps or grant permissions.

Ask which apps I want to open and what is currently assigned.
For Netflix, use VLC as an example. Start on the first row and press Up.
Press OK on the gear beside Wi-Fi. In Control Center, open Remote buttons,
select Netflix, choose the app, then Save.
Explain the Android link picker. Test one press from the main screen
and another from Settings. If the app opens twice, help me undo the change.

For Prime Video, ask about the build and firmware. Explain where to
choose an action in build 2 on Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) with Android TV 9 and PI.3933.
Saving does not start the handler. Explain that enabling it requires
separate approval for READ_LOGS via ADB. For remote-only setup, offer
a spare color key or a tile in the first row.
Explain how to change or reset each shortcut.
```

</details>

[Try PanoramaTV](INSTALL-EN.md) · [Data and permissions](../SECURITY-EN.md) · [About the images](MEDIA.md)
