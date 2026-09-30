# Unhook: board archive

The record behind `PROGRESS.md`: full decision write-ups and finished history. It only grows. The
board carries a one-line summary of each; `node scripts/check-board.mjs` fails if a decision dated
on the board has no write-up here.

## 📝 Decisions

- **2026-09-30 · How the scan decides what is Google's.** Read on the test phone first: Chrome's
  package is `com.android.chrome` (no "google" in it), fourteen Oppo overlays carry
  `com.google.android.*` names with Oppo's certificate, and microG builds use Google's package names
  with their own. So the signing certificate decides, and a package name never does on its own.
  A certificate's subject can say "Google" whoever made it, so the bundled list
  (`app/src/main/assets/google-certificates.json`, 39 entries) holds only certificates read from
  apps whose origin Android confirms: preinstalled on the stock system image, or installed by Google
  Play (`pm list packages -i` checked for every source app). Key rotation matters: Gmail, YouTube,
  Photos, Docs and others carry an original certificate for Android 12 and older and a newer one for
  13 and later, and Play services' own lineage runs from `f0fd6c5b…` to `7ce83c1b…`; the scan
  matches any certificate in the app's signing history, and apksigner supplied the 13+ ones this
  Android 11 phone never reports. Google-signed Android modules (network stack, permission
  controller and 14 more) are set apart as part of the operating system, not swaps. Android's own
  module list is the first source, but Android 11 refuses it with a SecurityException to an app
  running as a secondary user (this phone runs the session as user 11), so a name list from the
  phone is the fallback, applied only to packages that are also Google-signed. Apps under the
  package names of Play services, the Services Framework or the Play Store without a Google
  certificate are listed as replacements (microG). The Play services bucket is, for now, apps whose
  manifest declares `com.google.android.gms.version`; class-level evidence comes with the tracker
  scan's DEX pass. The known gap: a Google app signed with a certificate not yet on the list is
  missed without a word, so the list is read again on an Android 13+ phone and a Pixel (board).
  The scan runs as a coroutine in a ViewModel rather than WorkManager, which `Planning.md` named:
  it reads PackageManager for a few seconds while the user watches, and nothing has to survive the
  app closing; `Planning.md` is corrected to match. Seen on the phone: 304 apps, 29 Google apps,
  8 apps declaring Play services (TailMeds Dev and Battery Passport among them), 16 modules.

- **2026-09-30 · Toolchain for the scaffold.** The newest stable release of each, checked against
  Google Maven, Maven Central and services.gradle.org on the day: Android Gradle plugin 9.4.1,
  which compiles Kotlin itself, so there is no `org.jetbrains.kotlin.android` plugin; the Compose
  compiler plugin at Kotlin 2.4.20, whose version also pins the Kotlin compiler; Compose BOM
  2026.09.00 with Material 3 and activity-compose 1.13.0; the Gradle wrapper at 9.8.0 with its
  distribution checksum, so a tampered download fails. compileSdk and targetSdk 37 (Android 17, the
  newest stable platform). minSdk 26 (Android 8.0): adaptive icons and `java.time` without
  workarounds, and below Android 11 every installed app is visible without `QUERY_ALL_PACKAGES`, so
  older phones need no separate scan path. Java 17 bytecode, built on JDK 21. All versions live in
  `gradle/libs.versions.toml`. Two manifest findings on reading the merged release manifest:
  androidx.core declares `net.silentpixel.unhook.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, a
  signature permission only this app can hold, which the manifest check will allow by name; and
  emoji2 (pulled in by Compose) registers an initializer that loads its emoji font through the
  Google Play Services font provider, which the app's manifest now removes, so the app never calls
  into Google at start-up. `allowBackup` is off: a scan history is nobody's cloud backup. The theme
  uses Material's baseline colour schemes, not dynamic colour, so the coming contrast test has fixed
  colours to hold to WCAG 2.2 AA. Checked on the test phone (Oppo CPH1951, Android 11): installs,
  starts, no errors in logcat, text readable in light and dark.

- **2026-09-30 · Published under SilentPixel, as the private repository `SilentPixel-B-V/unhook`.** The user
  decided where the repository lives and, with it, who publishes the app. Private, default branch
  `main`, with `dev` as the working branch: the same shape as battery-passport, pawmeds
  (TailMeds) and silentpixel-site, all private in the same organization. Publishing under
  SilentPixel makes the siblings' rule binding rather than conditional: the company is not
  registered, so no "B.V.", "VOF", KVK number or address anywhere the app, its listing or its
  installer shows, and what changes on registration day belongs on
  `../battery-passport/docs/registration-checklist.md`. The user also decided that the toolchains
  are installed in a later session in this folder, not in this one.

- **2026-09-29 · The repository starts from the siblings' practices, before any code.** The three
  existing SilentPixel repositories each reached their quality bar by retrofitting: battery-passport
  swept 3,065 em dashes and wrote its board check after the board had re-bloated, TailMeds wrote its
  `CLAUDE.md` and quality baseline in its fifth month. Starting with them costs a few files and
  saves the sweeps. What was set up: the Claude Docs spec moved in as `Planning.md` (em dashes
  reworded, a ⬜/✅/➖ marker on every MVP feature, as in the product's `Planning.md`); this board and
  archive with battery-passport's `check-board.mjs`; TailMeds' `check-no-em-dash.mjs`; a pre-commit
  hook running both; LF line endings; a CI job on `main` and pull requests only, because Actions
  minutes come from the organization's shared pool. The stack's own gates (Android Lint, a
  formatter, unit tests, and a check that the merged release manifest never gains `INTERNET`) are
  deliberately not stubbed: each lands in the commit that scaffolds the app, so no gate ever
  pretends to check code that does not exist. `docs/quality-baseline.md` has the order.

## ✅ Done (archived)

_Nothing yet._
