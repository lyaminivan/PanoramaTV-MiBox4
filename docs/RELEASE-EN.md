# PanoramaTV for Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) · 1.0.0

[Overview](../README-EN.md) · [Русский](RELEASE.md) · [Architecture](ARCHITECTURE-EN.md) · [Install a prebuilt APK](INSTALL-EN.md)

Start with a **debug** build. The Android Gradle Plugin signs the APK with a local debug key. You can run the tests and build the APK without a TV.

## 1. Prepare the environment

1. Clone the repository or extract `PanoramaTV-source.zip` from [Releases](https://github.com/lyaminivan/PanoramaTV-MiBox4/releases). Open a terminal in the directory containing `gradlew` and [settings.gradle](../settings.gradle). In Windows PowerShell, use `.\gradlew.bat` in place of `./gradlew`.
2. Install JDK 17 and set `JAVA_HOME` to its directory. In [SDK Manager](https://developer.android.com/studio/intro/update#sdk-manager), install Android SDK Platform 34, Build Tools 34.0.0 and Platform Tools. Accept the required licenses. Set `ANDROID_HOME` to your SDK directory. Add the SDK’s `platform-tools` and `build-tools/34.0.0` directories to `PATH`.
3. The first run needs access to Gradle downloads, Google Maven, Maven Central and the Gradle Plugin Portal. Robolectric fetches its Android test artifacts from Maven Central. Cloning a private repository requires access.

The [Gradle Wrapper](../gradle/wrapper/gradle-wrapper.properties) pins Gradle 8.14.9 and its distribution SHA-256. The [root build script](../build.gradle) sets Android Gradle Plugin 8.5.2. The [app module](../app/build.gradle) uses Java 17, `minSdk 26`, `compileSdk 34` and `targetSdk 34`. Dependencies include ExifInterface 1.4.2, Annotation 1.8.1 at compile time, JUnit 4.13.2 and Robolectric 4.14.1 for tests.

## 2. Build and verify

Check the Gradle and JVM versions. In a clean environment, expect Gradle 8.14.9 and Java 17.

```sh
./gradlew --version
./gradlew :app:testDebugUnitTest
./gradlew :app:lintRelease
./gradlew :app:assembleDebug
```

Wait for `BUILD SUCCESSFUL` after each task. Compare your results with the [build 2 checks](RESULTS-EN.md#build2).

| Result | Where to check |
|---|---|
| 188 tests, including 26 for Prime Video | `app/build/reports/tests/testDebugUnitTest/index.html` |
| Android Lint with no errors or warnings | `app/build/reports/lint-results-release.xml` |
| Debug APK | `app/build/outputs/apk/debug/app-debug.apk` |

```sh
aapt dump badging app/build/outputs/apk/debug/app-debug.apk
apksigner verify --verbose --print-certs app/build/outputs/apk/debug/app-debug.apk
```

For build 2, check for `org.panoramatv.androidtv`, `versionName='1.0.0'`, `versionCode='2'` and successful signature verification. The local certificate fingerprint and debug APK checksum will differ from the published release.

If Gradle cannot find the SDK, check `ANDROID_HOME` and the `platforms/android-34` directory. If dependency downloads fail, check access to the repositories above and retry the task. Use `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` to compare resolved versions against the [library inventory](../app/src/main/assets/RUNTIME.txt). The project does not lock transitive dependencies.

## 3. Try it on a separate device

Use a fresh Android TV emulator or a dedicated test box with a single profile. **Debug and release share a package name but use different signing keys.** If PanoramaTV is already installed, switch to another device. Keep the existing launcher and its settings intact. For a physical device, [connect via ADB](AGENT-EN.md) and confirm your computer’s key.

Run `adb devices -l`. Replace `SERIAL` with the identifier of your test device in the `device` state. Check that the package is absent and record the component of the current launcher.

```sh
adb -s SERIAL shell am get-current-user
adb -s SERIAL shell pm list packages -u org.panoramatv.androidtv
adb -s SERIAL shell cmd package resolve-activity --brief --user 0 -a android.intent.action.MAIN -c android.intent.category.HOME
```

Proceed only if the commands succeed, the active user is `0`, the package is absent and **Home** opens the launcher you identified. Install the APK. If Android prompts for a launcher, keep the previous one.

```sh
adb -s SERIAL install --user 0 app/build/outputs/apk/debug/app-debug.apk
```

After `Success`, open PanoramaTV from Apps. Press <kbd>Up</kbd> on the first row and <kbd>OK</kbd> on the gear **⚙️**. Close Control Center with **Back**. If there are more than six tiles, press **Down** to expand the grid, then **Back** to collapse it. On the first row, press **Back** to return to the previous launcher. You can complete this check without switching launchers or granting log access.

Before removing the app, repeat `resolve-activity` and press **Home** from Settings. If another screen or a picker appears, [restore your previous launcher](INSTALL-EN.md#restore) first. Stop if uncertain.

Only after confirming the original launcher works, uninstall the test copy you installed. This erases its data.

```sh
adb -s SERIAL uninstall org.panoramatv.androidtv
adb -s SERIAL shell pm list packages org.panoramatv.androidtv
```

Confirm the package is absent and **Home** still works. Restore any temporary debugging settings.

## 4. Sign a release

`./gradlew :app:assembleRelease` produces `app/build/outputs/apk/release/app-release-unsigned.apk`. The [release configuration](../app/build.gradle) sets `signingConfig null`.

For your own distribution, check APK alignment with `zipalign -c 4 app/build/outputs/apk/release/app-release-unsigned.apk`. Once it passes, sign the reviewed file using [apksigner](https://developer.android.com/tools/apksigner) and your own key outside the repository. Save the result as `PanoramaTV-1.0.0.apk`. Verify the signature and match it to your own certificate. Compute the [final file’s SHA-256](INSTALL-EN.md#verify) for `SHA256SUMS.txt` after signing.

Your own key cannot update an official installation. Keep your key for your own updates and increase `versionCode` each time. Use the [project certificate](../SECURITY-EN.md#verify) to verify the prebuilt release.

## Identify build 2

The signed APK was built from [`1cb9da6`](https://github.com/lyaminivan/PanoramaTV-MiBox4/commit/1cb9da6a1547a9cc1d3fe09d65d1cecc60baf92a). The `PanoramaTV-source.zip` asset contains the app source and build files at that revision. We updated the guides and test results in the repository afterwards. The release includes the file checksums in `SHA256SUMS.txt`.

## Release checks for maintainers

The [build 2 results](RESULTS-EN.md#build2) describe which on-device checks have been completed.

- Review application and build dependencies, licensing and secret scan results. Check external code in isolation with no access to the signing key.
- Sign the reviewed APK outside the repository. Verify the certificate, manifest and checksum. Test key recovery from a protected backup.
- On Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) running Android TV 9, test installation, updates, navigation, removal of a test app, both languages, offline and online photos, sleep and reboot. Test recovery of the previous launcher separately.
- Test both shortcut buttons from the launcher and another app. For [Prime Video](REMOTE-EN.md#prime), get the owner’s approval and check both modes, sleep, update, reboot, duplicate launches, reset and access revocation.
- Confirm a private security reporting channel and review screenshots for personal information.

For build 2 on PI.3933 see the [launcher switch and recovery record](RESULTS-EN.md#home-test). Repeat this test for each new version. Preserve both APKs and record the stock launcher state. Check the remote before and after sleep and reboot, then restore Google and reboot again.
