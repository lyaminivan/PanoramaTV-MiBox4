# Agent guides for Xiaomi Mi Box S (MIBOX4, MDZ-22-AB)

[Русский](AGENT.md) · [Overview](../README-EN.md) · [Before and after](RESULTS-EN.md) · [Install and restore](INSTALL-EN.md)

**First time here?** Follow the [five setup steps](INSTALL-EN.md). Download the APK and checksum file to one folder. Open the folder in Codex or another agent with terminal access, then send the entire [first-time setup text](Start-EN.txt) in a private chat. The agent asks before changing anything.

One first-time prompt covers both paths. Stop after the trial or continue in the same chat. Step 7B requires separate approval to [replace Google](INSTALL-EN.md#google). Save the [recovery steps](INSTALL-EN.md#restore) on your computer first. For preparation alone, use the separate text below.

| Goal | Prompt to use |
|---|---|
| Connect, choose services, install and check Home | [Start from scratch](INSTALL-EN.md). You can keep Google and all five services. |
| Check the box and optionally disable up to five background components | [Before installation](#prepare). The agent records how to restore the initial state, asks before each change, compares measurements and stops before installing the APK. |
| Assign Netflix or a spare button | [Remote-only guide](REMOTE-EN.md#agent). No log access needed. |
| Set up Prime Video or revoke log access | [Dedicated build 2 guide](#prime-agent). Requires supported firmware, a computer with ADB and your approval. |

<a name="prime-agent"></a>

## Set up Prime Video with an agent

On Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) with Android TV 9 and PI.3933, start with the remote. [Prime Video missing or already opens an app?](REMOTE-EN.md#prime)

**Before you start.** This shortcut needs `READ_LOGS`. It lets the entire app read system logs that may contain private information. Access stays in place until you revoke it separately. The home screen and Netflix shortcut work without it.

1. **On your TV**, open [Remote buttons](REMOTE-EN.md#menu), then **Prime Video** and **Choose action**. Select YouTube and press <kbd>OK</kbd>. Skip the selection if YouTube is already listed. If you see **Turn on**, go straight to step 5.
2. **Connect your computer and Mi Box to the same home Wi-Fi network.** Keep the remote handy.
3. **On your computer**, open Codex or another agent that can run commands. [Open the agent instructions](Prime-Video-EN.txt), copy the whole file and send it in a new private chat along with “Help me connect my Mi Box and open YouTube with the Prime Video button. Take me through one step at a time.”
4. **Follow the prompts.** If the agent asks for the IP address, open network settings on your box and select your Wi-Fi network. Only approve your own computer on the TV. If you agree, approve log access separately. Wait for the agent to confirm that PanoramaTV has restarted.
5. **Reopen the Prime Video menu** and select **Turn on**. Starting from Cancel, press <kbd>Down</kbd> once for a trial (**Until reboot**) or twice for regular use (**Enable autostart**). Press <kbd>OK</kbd>.

**Test it** by closing the menu and pressing Prime Video once. YouTube should open exactly once. [If something goes wrong](REMOTE-EN.md#prime-off), stop testing.

[Agent cannot find the box](#connect) · [Test results](RESULTS-EN.md#build2)

<a name="undo"></a>

### Undo the setup

- Use **Turn off** to stop the shortcut and autostart. To clear the app selection too, choose **Reset shortcut**. Both work with the remote.
- Log access remains after either action or a reboot. To revoke access, send [the same file](Prime-Video-EN.txt) to the agent and add “Turn off the Prime Video shortcut and help me revoke log access.”
- The agent must follow step 2 in the file, then step 5 **from the beginning**. Revocation can stop PanoramaTV. First use the remote to test another working home screen. If you have no fallback, stop. Otherwise approve revocation separately. Ask the agent to confirm that access is gone and the Home button works.

Restore your original developer options and debugging settings after setup or cancellation. [Full button guide](REMOTE-EN.md#prime).

<a name="connect"></a>

## If the agent cannot find your box

The agent uses a tool called **ADB** to connect to the box. Even on the same Wi-Fi network, the box must allow the connection. You can be in different rooms as long as you can see the TV and use the remote.

1. **On your computer**, open Codex or another agent with terminal access. Ask “Check whether ADB is installed. If it is missing, help me get it from Android’s website.” ADB is part of [Platform Tools](https://developer.android.com/tools/releases/platform-tools). The agent will also need [apksigner from Build Tools](https://developer.android.com/tools/apksigner) to verify PanoramaTV.
2. **On your box**, open Android Settings, then **Device Preferences** and **About**. Record the initial state of developer options and debugging. If Developer options is hidden, highlight **Build** and press <kbd>OK</kbd> seven times. Go back one screen. Under **Developer options**, enable **USB debugging** only if you agree. Menu names can vary.
3. **Open network settings** and select the connected Wi-Fi network. If the box already accepts ADB over Wi-Fi, give its IP address and port to the agent only in your private chat. Keep them out of GitHub.
4. **Watch the TV.** If a debugging prompt appears, approve only your own computer. Ask the agent to check the connection. Android 9 may require USB for the first connection. If the connection fails, stop. Never forward a port on your router.
5. **When done**, restore developer options, USB debugging and network debugging to their previous settings, even if the connection failed. Disconnecting the agent can leave debugging enabled on the box.

[Back to setup](INSTALL-EN.md#connect) · [Back to Prime Video](#prime-agent) · [Go to preparation](#prepare) · [About ADB](https://developer.android.com/tools/adb)

<a name="prepare"></a>

## Only check the box before installation

This is optional. To repeat our measurements on Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) with Android TV 9 and PI.3933, follow these steps.

1. Turn on the box and connect it to the same home Wi-Fi network as your computer.
2. On your computer, open a new chat with Codex or another agent that can run commands on your computer.
3. Copy **the entire block below** into the chat and send it. The agent runs the commands for you.
4. Approve your own computer on the TV. [If it cannot connect](#connect), check debugging. The agent records the initial state and offers up to five changes. You can decline any of them.
5. Save the measurements and undo instructions. The agent stops before [installing PanoramaTV](INSTALL-EN.md). Restore your previous debugging settings.

In the commands, `0` means the main Android profile. No new account is needed. If you only want Prime Video, [skip this block](#prime-agent).

## Agent instructions for preparation

```text
Help me prepare my Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) for PanoramaTV. Do not install anything
or change the launcher. Begin with a read-only inspection. Explain the effect
and the way back before every change. Wait for my explicit approval for that
step. No change is required for installation. I may skip any package.
Never disable or stop a launcher. No bulk scripts, uninstalls, data clearing,
root, router changes, special grants or accessibility changes.

1. Connect
Use official Android Platform Tools on my computer. If you lack terminal
access or adb, explain what is needed and stop. Do not scan the network.
For Wi-Fi use only my trusted local network and the address and port I give
you. Record the initial state of developer options, USB and network debugging.
Help enable the required settings with the remote only with my approval.
Never open a network port.
If the box already accepts network ADB, run adb connect SERIAL,
where SERIAL is my address:port. For USB use the agreed serial. Check
adb devices -l. I verify my computer key on the television. Stop unless
the exact device is clear and its status is device. Target adb -s SERIAL.
Run the Android commands below via adb -s SERIAL shell. Never publish
addresses, keys, logs or the inventory of installed apps.

2. Check compatibility
Read ro.product.model, ro.product.device, ro.build.version.release,
ro.build.version.sdk, ro.build.display.id and ro.build.fingerprint with
getprop individually. Check am get-current-user. This profile covers only
MIBOX4, oneday, Android TV 9, API 28, PI.3933 release-keys,
Xiaomi/oneday/oneday:9/PI/3933:user/release-keys, primary Android profile (ID 0).
If anything differs, stay read-only. Ask me to check the remote, Settings
and the Home button. Resolve the default launcher with
cmd package resolve-activity --brief --user 0 -a android.intent.action.MAIN -c android.intent.category.HOME
Compare it with dumpsys window windows and my reply after pressing Home.
Stop without changing packages unless the original Google launcher
(com.google.android.tvlauncher) is unambiguous and works.

3. Record the initial state and recovery plan
In a new private folder outside Git, save the model, build, user, current
launcher and its state, available storage and screensaver timeout. Save
pm list packages --user 0 and pm list packages -d --user 0. For every
step 5 package, save version, UID and the installed, enabled, hidden and
suspended fields from User 0 in dumpsys package PACKAGE. Record recovery
commands. Check support using pm help. Separately offer to back up readable
user-installed APKs, including every split from pm path. No passwords or
databases. Check readability and file SHA-256 checksums. Explain that this
snapshot cannot recover firmware, app data or signed-in sessions.
Do not proceed without a verified snapshot and rollback plan.

4. Establish a baseline
With the original launcher idle and no playback, record /proc/uptime and
six MemAvailable readings from /proc/meminfo at 5-second intervals. Keep
the raw readings and median in MiB (KiB / 1024). If available, measure
launcher PSS via dumpsys meminfo and CPU separately with a consistent
method. Record duration and conditions. Missing data is not zero.

5. Optional changes in order
For each candidate complete step 6 before proceeding to the next. Explain
what could stop working and ask if I use the feature.
1) com.miui.tv.analytics — Xiaomi Analytics, Xiaomi usage analytics.
2) tv.alphonso.alphonso_eula — Alphonso background service and consent UI.
3) com.mitv.tvhome.atv — PatchWall storefront and recommendations.
4) com.mitv.tvhome.michannel — Mi Channel, Xiaomi channels.
5) com.xm.webcontent — Xiaomi Web Content, Xiaomi web panels.
The last three support visible features. Skip anything I use. Preserve
Google, updates, downloads, TV services, voice, casting, Bluetooth, system
WebView, networking, DRM, the remote and all other packages.

6. One package at a time
PACKAGE is one exact name from step 5. Recheck the device, user, system
origin, purpose and previous state. Skip missing, disabled, hidden, suspended,
essential or ambiguous packages and all launcher handlers. Only consider
installed=true, enabled=0 or 1 packages that are actually enabled.
Record the correct undo command first. For original enabled=0 use
pm default-state --user 0 PACKAGE. For 1 use pm enable --user 0 PACKAGE.
After my approval for this specific package, verify its status again.
Stop if it changed. Otherwise run
pm disable-user --user 0 PACKAGE
Confirm installed=true, enabled=3 and exactly this addition to the disabled
list. Check processes and services by name and UID. Ask me to check the
remote, Home, Settings, Wi-Fi and launching a familiar app. Return to the
original launcher and repeat measurements. Recheck state after 5 minutes.
On failure stop further changes. Offer to undo the last step, wait for
approval, then verify the restored state and feature. Do not bypass Android
restrictions or retry a package re-enabled by Android.

7. Reboot
Explain the interruption and ask separately. Only after explicit approval
run adb -s SERIAL reboot on the computer. Wait for the same device and
getprop sys.boot_completed to return 1. Check model, build, user and
launcher again. Report and stop if it does not reconnect or complete boot
within 5 minutes. For the next 5 minutes recheck the disabled list roughly
every 10 seconds. Verify the five targets, previously disabled packages,
Google launcher, updater and remote. Repeat measurements. If skipped,
state that persistence after reboot is untested.

8. STOP BEFORE INSTALLATION
Show a table with Before / After changes / After reboot. Include readings,
accepted and skipped steps, reasons and checks. Explain the visible changes
and which background services were stopped. Use feature names and describe
what each change means for me. Report process memory, available system RAM
and storage space separately when measured. Never add process sizes to
estimate free space. Tell me which features still work after reboot.
Keep package counts out of the summary. Separate observations
from assumptions. Do not promise higher performance or elimination of all
telemetry. Provide the snapshot location and exact reverse-order rollback
commands for our changes only. Do not execute them without permission.

If I supplied an APK, only verify it locally. Match its SHA-256 by filename
against a trusted SHA256SUMS.txt. Use Android SDK Build Tools to run
apksigner verify -Werr --verbose --print-certs PanoramaTV-1.0.0.apk
Require one signer, certificate SHA-256
a24be41cf1274f1dffe6c4bda52c3aba2157a19828aec5c4d5651aa10550bcb8
aapt dump badging PanoramaTV-1.0.0.apk
aapt dump xmltree PanoramaTV-1.0.0.apk AndroidManifest.xml
aapt dump permissions PanoramaTV-1.0.0.apk
Verify package org.panoramatv.androidtv, version 1.0.0, code 2, support
for API 28, HOME and LEANBACK_LAUNCHER filters and a non-debuggable release.
Check all six android.permission.* declarations in the manifest. Expect
ACCESS_NETWORK_STATE, INTERNET, REQUEST_DELETE_PACKAGES and three more
with maxSdkVersion=28 on each of them — FOREGROUND_SERVICE, READ_LOGS
and RECEIVE_BOOT_COMPLETED. Declaring READ_LOGS in the APK does not
confirm a grant. Do not grant permissions or read system logs.
Report mismatches, missing tools or an existing installation. Do not install.

On any exit close only the network connection you opened, using
adb disconnect SERIAL. Help restore any developer options, USB and network
debugging settings changed during this session using the remote.
Disconnecting the client alone does not close network access.
End the task here. Do not install an APK or change the launcher.
```

[Next step · Install from USB without repeating preparation](INSTALL-EN.md#manual)

[ADB](https://developer.android.com/tools/adb) · [Android 9 package commands](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-9.0.0_r1/services/core/java/com/android/server/pm/PackageManagerShellCommand.java#L199) · [Package states](https://developer.android.com/reference/android/content/pm/PackageManager#COMPONENT_ENABLED_STATE_DISABLED_USER)
