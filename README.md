# Defendroid

**A security and privacy advisory tool that reviews installed apps and device settings entirely on the device, with no network access.**

[![Get it on Google Play](https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png)](https://play.google.com/store/apps/details?id=com.pikcn.defendroid)

| Field                      | Value                                                                                                                        |
|----------------------------|------------------------------------------------------------------------------------------------------------------------------|
| Application ID             | `com.pikcn.defendroid`                                                                                                       |
| Supported Android versions | Android 11 (API 30) through Android 17 (API 37)                                                                              |
| Internet access            | Not requested. The app does not declare `android.permission.INTERNET`.                                                       |
| Data collected             | None                                                                                                                         |
| Data shared                | None                                                                                                                         |
| Advertising and tracking   | None. The app has no advertising, analytics, or crash-reporting dependency.                                                  |
| Primary permissions        | Query all packages, to list the installed apps under review, and read-only Wi-Fi state. Full detail is in Permissions below. |

## Features

- App advisories for installed apps: apps built for older Android versions, installation source, hidden or unlaunchable apps, internet access, manifest-level cleartext policy, declared accessibility services and legacy device-administrator components, permission to install apps from unknown sources, granted sensitive permissions, and third-party keyboards.
- Settings advisories for the device: security patch age, secure screen lock and password visibility, possible root indicators, automatic date, time and time zone, screen timeout, Bluetooth status, additional user profiles, and Wi-Fi scanning while Wi-Fi is off.
- Selected recommendations from the CIS Google Android Benchmark v1.6.0, applied wherever Android exposes a public, read-only way to inspect the related state.
- Advisory only: every finding is reported for review, and the app never changes an app or a device setting.
- A shortcut from each app advisory to that app's system settings screen.
- An option to include system apps in the app advisory scan.
- Disabled and suspended apps are reviewed and marked as such in the app advisory, with an option to exclude disabled apps from the scan.
- Light, dark, and follow-system themes.
- Layouts for phones, tablets, and large-screen windows.
- The privacy policy and open-source license notices are bundled and open offline in the app.

## Privacy at a glance

The app declares no network permission, so it cannot transmit anything. It
requests the query-all-packages permission to enumerate the installed apps it
reviews, and read-only Wi-Fi state to answer one question: whether Wi-Fi
scanning remains available while Wi-Fi is off. It requests no location,
storage, contacts, telephone, camera, microphone, account, or
advertising-identifier access. Scan results are held in the process's memory
only and are never written to a file or database. The theme choice, the
system-apps scan option, the skip-disabled-apps option, and the agreement
acceptance are the only stored preferences, held in the app's private storage.
Cloud backup, device-to-device transfer, and cleartext traffic are disabled in
the manifest.

The privacy policy is bundled in the app and opens offline from Preferences,
along with the license text for every component in the build. The same policy is
published at <https://www.pikcn.com/documents/defendroid-privacy-policy.html>.

## Permissions

| Permission                              | Why it's used                                                                                                                                                                                  |
|-----------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `android.permission.QUERY_ALL_PACKAGES` | Enumerates every installed package so the app advisory can review each one's declared components, permissions, and installation source.                                                        |
| `android.permission.ACCESS_WIFI_STATE`  | Performs a single read-only query of whether Wi-Fi scanning stays available while Wi-Fi is off. The app never starts a Wi-Fi scan and never reads network names, scan results, or credentials. |

The app deliberately does not request `INTERNET`, `ACCESS_NETWORK_STATE`,
`CHANGE_WIFI_STATE`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`,
`BLUETOOTH_CONNECT`, `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`,
`READ_PHONE_STATE`, `READ_CONTACTS`, `GET_ACCOUNTS`, `CAMERA`, `RECORD_AUDIO`,
`POST_NOTIFICATIONS`, or `com.google.android.gms.permission.AD_ID`. The
declared list above is the complete list of `<uses-permission>` entries in
`ospa/src/main/AndroidManifest.xml` and can be checked against the installed
app in Android's app info screen.

The manifest also removes the
`com.pikcn.defendroid.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` declaration
that the `androidx.core` library would otherwise merge in, together with the
`androidx.startup` initialization provider and the profile-install receiver, so
a built package carries only the two permissions listed above.

## Building the app

### Requirements

| Component             | Version                                                                                      |
|-----------------------|----------------------------------------------------------------------------------------------|
| JDK                   | 21, resolved through the Gradle daemon toolchain; Java source and target compatibility is 21 |
| Android Studio        | Any version compatible with Android Gradle Plugin 9.5.3                                      |
| Android Gradle Plugin | 9.5.3                                                                                        |
| Gradle wrapper        | 9.9.3                                                                                        |
| Compile SDK           | 37.2                                                                                         |
| Target SDK            | 37                                                                                           |
| Minimum SDK           | 30                                                                                           |
| Build Tools           | 37.0.0                                                                                       |

The Gradle daemon JVM is pinned to a JetBrains Runtime 21 toolchain in
`gradle/gradle-daemon-jvm.properties`, which the Foojay resolver downloads on
first use if no matching JDK is installed. The wrapper script itself still
needs a Java launcher to start; point `JAVA_HOME` at Android Studio's bundled
runtime when it is not already configured.

### Build

Open the project directory in Android Studio and use Build > Make Project, then
Run to install the debug build on a connected device.

From a terminal:

```bash
./gradlew :ospa:assembleDebug
./gradlew :ospa:installDebug
```

### Lint

Lint runs with `checkAllWarnings`, `checkTestSources`, and `warningsAsErrors`
enabled, and `javac` runs with `-Xlint:all` and `-Werror`, so any new warning
fails the build.

```bash
./gradlew :ospa:lintDebug :ospa:lintRelease
```

### Test

The project ships no automated test sources. `ospa/src` contains only the
`main` and `debug` source sets, so the unit- and instrumented-test tasks the
Android Gradle Plugin creates, such as `testDebugUnitTest` and
`connectedDebugAndroidTest`, exist but have nothing to run.

### Verify

Debuggable builds substitute an application subclass that installs
`StrictMode` thread and VM policies with `detectAll()` and `penaltyLog()`
before the rest of application startup, including the newer detectors that
Android 12, 14, 16, and 17 add; release builds install no policy. Exercising a
debug build while watching logcat for `StrictMode` reports any violation
directly.

The dependency graph is scanned for published vulnerabilities with the OWASP
Dependency-Check plugin. Setting the `NVD_API_KEY` environment variable to a
National Vulnerability Database API key speeds up the feed update but is not
required. The report is written to `build/reports/dependency-check-report.html`.

```bash
./gradlew dependencyCheckUpdate dependencyCheckAggregate
```

The license report for every component in the release build is generated in
`ospa/build/reports/dependency-licenses/` and copied, with each library's own
license and NOTICE texts embedded, to `ospa/src/main/assets/open-source-licenses.html`,
the page shown on the Open-source licenses screen. Regenerate it whenever a
dependency changes.

```bash
./gradlew :ospa:generateLicenseReport
```

### Continuous integration

`.gitlab-ci.yml` defines two GitLab CI jobs. `debugBuild` runs on every push
and executes the dependency-check update, `lintDebug`, `assembleDebug`, the
dependency-check aggregate, and the license report, publishing the debug APK
and the reports as artifacts. `releaseBuild` is a manual job that runs the same
sequence for the release variant and additionally produces the unsigned release
APK, the release bundle, and the R8 mapping file. Both jobs read the
`NVD_API_KEY` CI/CD variable described under Verify.

### Release build and signing

No signing key or signing configuration is committed to this repository.

```bash
./gradlew :ospa:assembleRelease
./gradlew :ospa:bundleRelease
```

Release builds are minified and resource-shrunk by R8 using Android's
optimized default rules. `ospa/proguard-rules.pro` adds only `-dontobfuscate`,
so class and method names stay readable in a stack trace from a shipped binary;
the mapping file at `ospa/build/outputs/mapping/release/mapping.txt` maps
optimized line numbers back to the source.

## Project layout

The project is a single Gradle module, `ospa`, named for the app's original
title, Open Security and Privacy Advisory.

```text
ospa/src/main/java/com/pikcn/defendroid/        application class and theme preference
ospa/src/main/java/com/pikcn/defendroid/app/    app and settings scanners, scan worker, result models
ospa/src/main/java/com/pikcn/defendroid/ui/     activity, fragments, adapters and view model
ospa/src/main/res/                              resources, with layouts for phone, 600dp and 1240dp widths
ospa/src/main/assets/                           bundled privacy policy and open-source license notices
ospa/src/debug/                                 debug-only application subclass that installs StrictMode
```

## Contributing

Issues and merge requests are accepted at
https://gitlab.com/pikcn-apps/defendroid. Please include the app version, the
Android version, and the device model when reporting a defect.

## Security reports

Report suspected vulnerabilities privately to info@pikcn.com rather than in a
public issue. Include the app version and enough detail to reproduce the
problem.

## License and notices

Released under the Apache License, Version 2.0. The full text is in the
`LICENSE` file in this repository. Releases up to version 1.0.0 were
distributed under the GNU Affero General Public License, Version 3.0. The
copyright line and the attributions for bundled third-party components are in
the `NOTICE` file.

CIS Benchmarks is a trademark of the Center for Internet Security, Inc.
Defendroid is not affiliated with or endorsed by the Center for Internet
Security.

Published by Pikcn Technologies (OPC) Private Limited · https://www.pikcn.com
