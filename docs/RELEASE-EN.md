# PanoramaTV for Mi Box 4 · 1.0.0

[Overview](../README-EN.md) · [Русский](RELEASE.md) · [Verify the APK signature](../SECURITY-EN.md#verify)

## Build

Use JDK 17, Android SDK Platform 34 and Build Tools 34.0.0. Set `ANDROID_HOME` to your SDK directory. On Windows, use `gradlew.bat`.

```sh
./gradlew :app:testDebugUnitTest
./gradlew :app:lintRelease
./gradlew :app:assembleRelease
```

Look in `app/build/outputs/apk/release/` for the output. The package is `org.panoramatv.androidtv`, version 1.0.0, version code 2. After signing, name the APK `PanoramaTV-1.0.0.apk` and generate `SHA256SUMS.txt`. Increase the version code for the next update.

## Identify build 2

The signed APK was built from [`1cb9da6`](https://github.com/lyaminivan/PanoramaTV-MiBox4/commit/1cb9da6a1547a9cc1d3fe09d65d1cecc60baf92a). The `PanoramaTV-source.zip` asset contains the app source and build files at that revision. We updated the guides and test results in the repository afterwards. The release includes the file checksums in `SHA256SUMS.txt`.

## Release checks for maintainers

The [build 2 results](RESULTS-EN.md#build2) describe which on-device checks have been completed.

- Review application and build dependencies, licensing and secret scan results. Check external code in isolation with no access to the signing key.
- Sign the reviewed APK outside the repository. Verify the certificate, manifest and checksum. Test key recovery from a protected backup.
- On Mi Box 4 running Android TV 9, test installation, updates, navigation, removal of a test app, both languages, offline and online photos, sleep and reboot. Test recovery of the previous launcher separately.
- Test both shortcut buttons from the launcher and another app. For [Prime Video](REMOTE-EN.md#prime), get the owner’s approval and check both modes, sleep, update, reboot, duplicate launches, reset and access revocation.
- Confirm a private security reporting channel and review screenshots for personal information.
