# PanoramaTV security and privacy · Mi Box 4

[Русский](SECURITY.md) · [Install and restore](docs/INSTALL-EN.md) · [Report a problem](#feedback)

<a name="verify"></a>

## Verify the APK signature

Compare the SHA-256 digest of your APK with its entry in `SHA256SUMS.txt`. Use [apksigner](https://developer.android.com/tools/apksigner) from Android SDK Build Tools.

```sh
apksigner verify -Werr --verbose --print-certs PanoramaTV-1.0.0.apk
```

Expect a single signer. The value of `Signer #1 certificate SHA-256 digest` must match this fingerprint. Stop if the check fails.

```text
a24be41cf1274f1dffe6c4bda52c3aba2157a19828aec5c4d5651aa10550bcb8
```

## Data and permissions

- The layout and the last 12 app launches stay on the box. Anyone using the TV can see that history. Automatic app backups are off.
- PanoramaTV requests network access and network status. Online photos are off by default. When enabled, the app contacts Wikipedia and Wikimedia Commons over HTTPS. Both languages share a cache of up to 24 photos and 48 MiB. Cached photos may remain after downloads stop.
- Android asks you to confirm app removal. Uninstalling erases the selected app’s data. System apps and launchers are protected.
- The Netflix handler is off by default. After you assign it, any app can open `nflx://www.netflix.com/`. Choosing Recent apps can expose your launch history on the TV. Reset the shortcut to disable it.
- In build 2 the [Prime Video shortcut](docs/REMOTE-EN.md#prime) is off by default. This is the only feature that requires the owner to grant `READ_LOGS` separately through ADB. The entire app then has access to system logs, which may contain private information from other apps. The handler filters button events locally without saving or transmitting logs.
- The manifest declares `FOREGROUND_SERVICE` and `RECEIVE_BOOT_COMPLETED` for the service with a notification and for startup after reboot. These two permissions and `READ_LOGS` have `maxSdkVersion=28`. Autostart is optional. It allows the handler to resume after a reboot or an app update. Turning off or resetting the shortcut and ending a temporary session all leave log access in place. [Revoke it separately via ADB](docs/REMOTE-EN.md#prime).
- Keep the stock launcher enabled. Before uninstalling PanoramaTV, confirm that Home opens your previous launcher.

<a name="feedback"></a>

## Report a problem

**Interface or remote issue.** In the [bug report form](https://github.com/lyaminivan/PanoramaTV-MiBox4/issues/new?template=bug_report.md), include your device model, Android version, firmware and PanoramaTV build number. Describe the steps, the expected result and what happened. For a shortcut, say which app was on screen and how many times the target opened.

**Possible vulnerability.** If the **Security** tab offers **Report a vulnerability**, use it to contact the maintainer privately. Otherwise, request a private contact method without sharing details of the vulnerability. Wait for a reply before sending details.

Keep full logs, network addresses, device serial numbers, keys and screenshots containing personal information out of public reports.
