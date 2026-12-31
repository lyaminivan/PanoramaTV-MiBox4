# Agent guides for Mi Box 4

[Русский](AGENT.md) · [Overview](../README-EN.md) · [Before and after](RESULTS-EN.md) · [Install and restore](INSTALL-EN.md)

**Choose one task.** To try PanoramaTV, go straight to [installation](INSTALL-EN.md). You can do that without an agent.

| Goal | Prompt to use |
|---|---|
| Check the box and optionally disable up to five background components | [Before installation](#prepare). The agent records how to restore the initial state, asks before each change, compares measurements and stops before installing the APK. |
| Assign Netflix or a spare button | [Remote-only guide](REMOTE-EN.md#agent). No log access needed. |
| Set up Prime Video or revoke log access | [Dedicated build 2 guide](#prime-agent). Requires supported firmware, a computer with ADB and your approval. |

<a name="prepare"></a>

## Before installation

Tested on **Mi Box 4 with Android TV 9 and PI.3933 release-keys**. The number `0` in the commands identifies the primary Android profile. No new account is needed.

Copy the block below into Codex or another agent with terminal access on your computer. Have your remote ready. No APK is needed for measurements. The agent grants no app permissions. All five changes are optional.

<details>
<summary>Connect the box to a computer</summary>

1. Use the same trusted home network. Install [Android Platform Tools](https://developer.android.com/tools/releases/platform-tools) on the computer and [Android SDK Build Tools](https://developer.android.com/tools/releases/build-tools) to check the APK.
2. Before making changes, record the state of developer options, USB debugging and network debugging if available. Open Settings → Device Preferences → About. If developer options are hidden, press OK on Build seven times. Enable USB debugging under Developer options. The menu names can vary.
3. Look up the address in network settings. If the box already accepts ADB over Wi-Fi, share its address and port with the agent only in a private session. Confirm your own computer’s key on the TV. If refused, stop. Android 9 may require an initial USB connection. Never forward a port on the router.
4. Restore any developer options and debugging settings you changed, even if the check was interrupted. Disconnecting an ADB client does not disable network debugging on the box.

</details>

## Copy this prompt

```text
Help me prepare my Xiaomi Mi Box 4 for PanoramaTV. Do not install anything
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

[Next step · Verify and install the APK](INSTALL-EN.md)

<a name="prime-agent"></a>

## After installation · Optional Prime Video setup

In **PanoramaTV 1.0.0, build 2**, the handler and autostart are off by default. This option is available only on `MIBOX4` (`oneday`), Android TV 9, `PI.3933 release-keys`. Skip this step if **Prime Video** is missing from **Remote buttons**.

**Log access requires separate approval.** The entire PanoramaTV app gets `READ_LOGS`. System logs can contain private data from other apps. Turning off the handler or resetting the shortcut leaves access in place. Revoking access through ADB also requires your approval and may stop the app. Check that you have a working fallback launcher first.

**[Open the Prime Video prompt](Prime-Video-EN.txt)**

Copy the entire text into a private chat with an agent that can use your computer’s terminal. Say whether you want to set up the button, turn it off or revoke access.

1. Turning off or resetting the button only requires the remote. Before using ADB, record your original developer options and debugging settings. The agent checks your device, firmware, installed version, signature and actual grant status.
2. Skip setup if another app already handles the button. Otherwise, choose an action and mode. After the first grant, the agent checks whether the PanoramaTV process has changed. Our test box needed no reboot.
3. In “Until reboot” mode we pressed the button in PanoramaTV and in Android Settings. YouTube opened once per press. Stop testing immediately on a failure or double launch. Approve turning off the handler and revoking access granted for the test as separate actions.
4. To revoke access after verification in step 2, follow step 5 **from the beginning**. Turn off the handler and autostart. If PanoramaTV is your only working launcher, stop. Approve revocation separately only once you have tested a fallback launcher. Verify the grant status and Home button.

Restore any developer options and debugging settings changed during the session, even if you stopped early.

[Mi Box 4 test results](RESULTS-EN.md#build2) · [Modes and undo steps](REMOTE-EN.md#prime)

[ADB](https://developer.android.com/tools/adb) · [Android 9 package commands](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-9.0.0_r1/services/core/java/com/android/server/pm/PackageManagerShellCommand.java#L199) · [Package states](https://developer.android.com/reference/android/content/pm/PackageManager#COMPONENT_ENABLED_STATE_DISABLED_USER)
