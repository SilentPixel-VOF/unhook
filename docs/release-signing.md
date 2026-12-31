# Release signing

How a release APK is signed, for sending to testers now and to F-Droid, IzzyOnDroid or Play later.
Set up 2026-10-02.

## The one rule

**Every release is signed with the same key, for as long as the app exists.** Android installs an
update only over an app signed by the same key, so a lost key means every user uninstalls (and
loses their scan history) to get the next version. Keep the keystore and its password in two places
that are not this machine, for example a password manager and an offline copy.

The keystore never enters the repository (`.gitignore` refuses `*.jks` and `*.keystore`).

## Making the key (once)

Run this yourself, so you choose the password. The file goes on X:, outside the repository:

```bash
keytool -genkeypair -v -keystore X:/Android/keys/unhook-release.jks -alias unhook -keyalg RSA -keysize 4096 -validity 36500
```

`keytool` asks for a password and a name. Leave the organisation blank or use "SilentPixel V.O.F.",
written exactly so (`../handbook/company.md`).
The certificate's fields are visible to anyone who inspects the APK.

## Telling Gradle where it is

Add these lines to `gradle.properties` in the Gradle user home (`X:\Android\.gradle\gradle.properties`
on this machine, since `GRADLE_USER_HOME` points there), never to the project's own
`gradle.properties`:

```properties
unhook.signing.storeFile=X:/Android/keys/unhook-release.jks
unhook.signing.storePassword=...
unhook.signing.keyAlias=unhook
unhook.signing.keyPassword=...
```

Without them, `assembleRelease` still works and produces an unsigned APK (which CI and F-Droid's
reproducible build use), while `bundleRelease` fails before it packages, so an unsigned Play bundle cannot
be built by mistake.

## Building a release

1. Raise `versionCode` in `app/build.gradle.kts` (and `versionName` when it means something):
   Android refuses an update with the same or a lower code.
2. `./gradlew assembleRelease`
3. The APK is `app/build/outputs/apk/release/app-release.apk`. Check its signer with
   `apksigner verify --print-certs` (in `$ANDROID_HOME/build-tools/<version>/`).
4. Before it goes to anyone, scan that APK with MobSF as `../handbook/mobile-security-scan.md`
   says (since 2026-11-16), and record the outcome in `PROGRESS.md`.

A release build has no `ScanDump`: it writes nothing about the phone's apps to a file. Send testers
only a release build, never a debug one.
