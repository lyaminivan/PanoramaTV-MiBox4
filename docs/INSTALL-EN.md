# Install PanoramaTV on Mi Box 4

[Русский](INSTALL.md) · [Overview](../README-EN.md) · [Prepare with an agent](AGENT-EN.md#prepare) · [Restore](#restore)

**One file — `PanoramaTV-1.0.0.apk`.** Open it as an app first. You can decide later whether to use it as your launcher. Disabling Xiaomi components is optional.

## 1. Prepare the box

1. Check device information in Settings. We tested the preparation steps on **MIBOX4, Android TV 9, PI.3933**. Avoid applying this package list to other devices or builds.
2. Confirm you can reach Settings and return to the original launcher using the Home button. Record the current launcher and how to restore it.
3. To reproduce [our measurements](RESULTS-EN.md), use the [preparation guide](AGENT-EN.md#prepare). The agent checks access, saves the initial state, offers five optional changes individually, measures again and stops before installation. Otherwise continue to step 2.

<a name="download"></a>

## 2. Get and verify the APK

Open **[Releases](https://github.com/lyaminivan/PanoramaTV-MiBox4/releases)** in this repository and find **PanoramaTV 1.0.0, build 2**. Under **Assets**, download `PanoramaTV-1.0.0.apk` and `SHA256SUMS.txt`. If the release or either file is missing, wait for the release to be published.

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

The signing certificate is unchanged. We updated a Mi Box 4 from build 1 to build 2 without clearing app data. A clean install of build 2 is still untested. [See the checks for this build](RESULTS-EN.md#build2).

## 3. Install and try

Use a USB drive and a trusted file manager to open the APK. Restore any temporary installation permission afterwards.

Press Home immediately after installation. If Android asks for a launcher again, choose your usual one for now.

1. Open PanoramaTV from Apps. Move to a nearby tile, press <kbd>OK</kbd> and check that the app opens. Return to PanoramaTV.
2. Press <kbd>Up</kbd> on the first row, then <kbd>OK</kbd> on the gear **⚙️** beside Wi-Fi. Control Center should open. Press <kbd>Back</kbd> to close it.
3. Press <kbd>Back</kbd> again on the first row. PanoramaTV should close if it is not the default launcher. Check that the Home button returns to your usual screen.

**Installation is complete.** Optionally, [set up Netflix using just the remote](REMOTE-EN.md#netflix). The first [Prime Video setup with an agent](AGENT-EN.md#prime-agent) requires firmware PI.3933, a computer and separate permission to read system logs. Installation needs no log access.

## 4. Optionally change the default

If Android offers a launcher picker in Default apps or when you press the Home button, try PanoramaTV once before saving the choice. Test the button from Settings and another app, then check sleep and reboot.

On PI.3933 Google retained priority during an early test. Switching required separately disabling the stock launcher for the user and testing recovery. The preparation prompt excludes this risky step. **If no picker appears or Google still opens, leave it enabled.** You can still open PanoramaTV from Apps.

<a name="restore"></a>

## Restore and update

1. Restore the original launcher in Android or clear PanoramaTV’s default action and choose again. Test the Home button from Settings and another app. If recovery fails, keep PanoramaTV installed.
2. If you changed your remote, [reset Netflix](REMOTE-EN.md#netflix) and turn off the [Prime Video handler](REMOTE-EN.md#prime). Reset its action too if you want to remove the shortcut. Changing launchers or resetting the button leaves log access in place. If you granted `READ_LOGS`, follow the [revocation guide](AGENT-EN.md#undo) and check the Home button again.
3. To undo cleanup, follow the agent’s log in reverse. Restore only packages changed in this session. Use `default-state` for original state `0` and `enable` for `1`. Recheck each feature. Removing PanoramaTV does not restore packages.
4. To remove PanoramaTV, confirm that Home opens your previous launcher. In Android Settings, go to **Apps → PanoramaTV → Uninstall**. This erases the app’s settings, history and cache.

**To update**, skip the restore steps. Check the [new file and its signature](#download). Install it over the existing app with the same signing certificate and a higher version code.
