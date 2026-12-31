# Netflix and Prime Video buttons on Mi Box

[Русский](REMOTE.md) · [Overview](../README-EN.md) · [Before and after](RESULTS-EN.md) · [FAQ](FAQ-EN.md)

**Choose what Netflix and Prime Video open.** From the first row press **Up → OK → Remote buttons**. Either button can open an installed app or Recent apps.

[Set up Netflix](#netflix) · [Set up Prime Video](#prime) · [Prime Video agent prompt](Prime-Video-EN.txt)

| Button | What works today | Requirements |
|---|---|---|
| Netflix | A single press opens an app or Recent apps | Compatible firmware. Set it up with the remote |
| Prime Video | Build 2 lets you choose an app or Recent apps | Mi Box 4, Android TV 9, PI.3933. Requires system log access via ADB |
| Spare button | Short, long and double presses on the main screen | Android must pass the button to PanoramaTV |

The menu screenshots below show build 1. Build 2 adds a dedicated **Prime Video** entry on compatible boxes. On a Mi Box 4 running PI.3933, we updated from build 1 and used the physical Prime Video button to open YouTube from PanoramaTV and Android Settings.

<a name="netflix"></a>

## Netflix → your favorite app

1. Install the app you want to open and check that its tile works.
2. On the first row press **Up**, then **OK**. In Control Center choose **Remote buttons → Netflix**. Netflix has its own entry.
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

## Prime Video → YouTube or another app

In **PanoramaTV 1.0.0, build 2**, open **Control Center → Remote buttons → Prime Video**. The entry appears only on Mi Box 4 (`MIBOX4`, `oneday`) running Android TV 9, firmware `PI.3933 release-keys`. If it is missing, leave permissions unchanged. You can map a spare key or move an app to the first row.

**The shortcut and autostart are off by default.** Activation requires a computer and separate approval for `READ_LOGS` via ADB. The entire app then has access to system logs that may contain private data from other apps. Netflix mapping does not need this permission.

[Agent prompt to set up or turn off the Prime Video shortcut](Prime-Video-EN.txt)

**[On-device test](RESULTS-EN.md#build2).** After granting access, the agent checks whether the app process has changed. Our Mi Box did not need a reboot. The temporary mode worked from PanoramaTV and Android Settings.

**Truncated Russian text.** Some Russian hints were cut off on our test TV. The full mode descriptions and revocation steps are below.

### Which mode should I choose?

| Mode | When it works |
|---|---|
| **Until reboot** | Try the shortcut until the process stops, the box reboots or PanoramaTV updates. It resumes after sleep if the process survives. |
| **Enable autostart** | For regular use. The service can resume after a reboot or PanoramaTV update if permission and the assignment are still in place. |

Log reading pauses during sleep. On wake, the service processes new presses if it is still running.

### Setup

1. Stop if another app or PanoramaTV installation already handles this button. Leave system apps alone. Select **Choose action → YouTube → OK** or pick a different app. Saving an action leaves the service off. Changing the target turns off the handler and autostart.
2. Decide which mode you want. If you agree to log access, use the agent prompt above or the ADB instructions below. The first grant requires a new PanoramaTV process.
3. Open **Prime Video → Turn on** and select the mode. **Cancel** is selected by default. If you change your mind, cancel. Follow all safeguards below to revoke new log access.
4. Press Prime Video once from Home. Repeat from another app only if the first press launched the target exactly once. Both Netflix and Prime Video apps were already disabled on our test device.

**Undo.** Choose **Turn off** to stop the service and autostart while keeping your selection. **Reset shortcut** also clears your selection. Both options and the end of a temporary session **leave log access in place**. Use ADB to revoke it.

Stop testing immediately on a failure or double launch, including the stock Prime Video app opening too. Ask the agent to confirm each step before turning off the handler and revoking access granted for the test. [Agent instructions](AGENT-EN.md#prime-agent).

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

## Three actions on one spare button

Choose **Map a button** and press an available color key. F1–F12 on a connected keyboard can also work. Repeat for each gesture. Pressing OK on an action saves it immediately. For example, a short press opens YouTube, holding for at least 0.5 seconds opens VLC and a double press within 0.3 seconds opens Recent apps.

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
For Netflix, use VLC as an example. Start on the first row, press Up,
OK, Remote buttons, Netflix, choose the app, then Save.
Explain the Android link picker. Test one press from the main screen
and another from Settings. If the app opens twice, help me undo the change.

For Prime Video, ask about the build and firmware. Explain where to
choose an action in build 2 on Mi Box 4 with Android TV 9 and PI.3933.
Saving does not start the handler. Explain that enabling it requires
separate approval for READ_LOGS via ADB. For remote-only setup, offer
a spare color key or a tile in the first row.
Explain how to change or reset each shortcut.
```

</details>

[Try PanoramaTV](INSTALL-EN.md) · [Data and permissions](../SECURITY-EN.md) · [About the images](MEDIA.md)
