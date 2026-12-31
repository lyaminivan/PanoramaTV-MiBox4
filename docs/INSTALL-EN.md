# Install PanoramaTV on Mi Box 4

[Русский](INSTALL.md) · [Overview](../README-EN.md) · [Agent prompt](AGENT-EN.md) · [Restore](#restore)

**One file — `PanoramaTV-1.0.0.apk`.** Open it as an app first. You can decide later whether to use it as your launcher. Disabling Xiaomi components is optional.

## 1. Prepare the box

1. Check device information in Settings. We tested the preparation steps on **MIBOX4, Android TV 9, PI.3933**. Avoid applying this package list to other devices or builds.
2. Confirm you can reach Settings and return to the original launcher using the Home button. Record the current launcher and how to restore it.
3. To reproduce [our measurements](RESULTS-EN.md), use the [agent prompt](AGENT-EN.md). The agent checks access, saves the initial state, offers five optional changes individually, measures again and stops before installation. Otherwise continue to step 2.

## 2. Verify the APK

The public release uses package `org.panoramatv.androidtv`, version 1.0.0, version code `2`. Download `PanoramaTV-1.0.0.apk` and `SHA256SUMS.txt` from the same entry in [Releases](https://github.com/lyaminivan/PanoramaTV-MiBox4/releases). Run the command for your computer in the download folder.

| System | Command |
|---|---|
| macOS | `shasum -a 256 PanoramaTV-1.0.0.apk` |
| Linux | `sha256sum PanoramaTV-1.0.0.apk` |
| Windows PowerShell | `Get-FileHash .\PanoramaTV-1.0.0.apk -Algorithm SHA256` |

Compare your result with the `PanoramaTV-1.0.0.apk` line in `SHA256SUMS.txt`. The source archive has its own checksum. Verify the [signing certificate](../SECURITY.md#проверка-подписи). Stop on any mismatch.

**How to identify build 2.** Both builds use the filename `PanoramaTV-1.0.0.apk`. Build 2 has version code `2` and the following file SHA-256.

`6345d50e04cd26d57b62affa179c896268bc86866a706eecbc5f7a478110cdfe`

The signing certificate is unchanged. We updated a Mi Box 4 from build 1 to build 2 without clearing app data. A clean install of build 2 is still untested. [See the checks for this build](RESULTS-EN.md#build2).

## 3. Install and try

Use a USB drive and a trusted file manager to open the APK. Restore any temporary installation permission afterwards.

Press Home immediately after installation. If Android asks for a launcher again, choose your usual one for now.

Open PanoramaTV from Apps. Test the arrows, OK, Settings and launching an app. Back on the first row, press Back. PanoramaTV should close if it is not the default launcher. Press the Home button and keep your usual launcher selected for now.

[Set up the remote](REMOTE-EN.md) if you want to change any shortcuts. Netflix requires no log access. Only the optional [Prime Video shortcut](REMOTE-EN.md#prime) on PI.3933 requires a separate `READ_LOGS` grant via ADB. Skip this during installation.

## 4. Optionally change the default

If Android offers a launcher picker in Default apps or when you press the Home button, try PanoramaTV once before saving the choice. Test the button from Settings and another app, then check sleep and reboot.

On PI.3933 Google retained priority during an early test. Switching required separately disabling the stock launcher for the user and testing recovery. The preparation prompt excludes this risky step. **If no picker appears or Google still opens, leave it enabled.** You can still open PanoramaTV from Apps.

<a name="restore"></a>

## Restore and update

1. Restore the original launcher in Android or clear PanoramaTV’s default action and choose again. Test the Home button from Settings and another app. If recovery fails, keep PanoramaTV installed.
2. To undo cleanup, follow the agent’s log in reverse. Restore only packages changed in this session. Use `default-state` for original state `0` and `enable` for `1`. Recheck each feature. Removing PanoramaTV does not restore packages.
3. Update in place with the same signing certificate and a higher version code. Uninstalling erases preferences, history and cache.
