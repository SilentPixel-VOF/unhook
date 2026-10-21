---
name: run-android
description: Run Unhook on the connected Android phone to see a change working - install the debug build, wake the phone, run a scan, read the screen as text, screenshot light and dark, read crashes, and check the numbers against the raw package data. Use when asked to run, screenshot or check the app on a device, and before calling a screen done.
---

# Run Unhook on the Android phone

Learned on the OPPO CPH1951 (Android 11), 2026-09-30, the same phone as `../tailmeds`'
run-android skill; two more phones have their own sections below. Run the commands in the Bash tool (Git Bash). Put screenshots and copies in the
scratchpad directory, never in the repository: a screenshot of a scan shows which apps are on the
phone.

## Traps first

- **Git Bash rewrites paths.** `export MSYS_NO_PATHCONV=1` before any adb command with a
  `/sdcard/...` or `/data/...` path, or it becomes `C:/Program Files/Git/sdcard/...`.
- **The app runs in the phone's Test profile, user 11,** the current user; the owner (user 0) is
  in the background. So the scan sees user 11's apps (about 300), not the owner's (about 450). Check
  with `adb shell pm list users` and `adb shell am get-current-user` if this changes.
- **Android 11 refuses the list of Android modules to a secondary user** (a SecurityException from
  `getInstalledModules`). The scan survives it on purpose; do not "fix" it by catching less.
- **The phone has no PIN.** Wake and unlock with `adb shell input keyevent KEYCODE_WAKEUP` then
  `adb shell wm dismiss-keyguard`. `am start -W` hangs while the screen sleeps, and a screenshot of
  a locked screen is black.
- **Android's file picker ignores a tapped file** on the Oppo (2026-10-01): the drawer and
  folders open, but tapping a file picks nothing. Move to it with `KEYCODE_DPAD_DOWN` and press
  `KEYCODE_ENTER`. To put a test file in a profile whose storage adb cannot list, insert a row in
  `content://media/external/downloads` (`_display_name`, `mime_type`, `relative_path`
  `Download/`) and `content write` to it.
- **Since 2026-10-02 the Oppo's Test profile holds the signed release build** (sent as a tester
  would get it). A debug build will not install over it (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`), and
  removing it loses its scan history: ask before uninstalling. On 2026-10-11 the current user was
  the owner (0), not the Test profile.
- **To try a change over that release build without losing its history** (2026-10-19): the
  signing key is set up on this machine (`docs/release-signing.md`), so `./gradlew -q
  assembleRelease` then `adb install -r app/build/outputs/apk/release/app-release.apk` updates it
  in place. A release build has no `ScanDump`, so read the numbers from the screen.
- **ColorOS refuses `settings put system font_scale`** from adb (no WRITE_SETTINGS for the shell,
  2026-10-19). Look at 200% text by asking the user to set the font size on the phone.
- **ColorOS greys out Disable on every preinstalled app**, Google's and Oppo's own, for the owner
  too (checked 2026-10-11 on YouTube, Gmail, Chrome, Digital Wellbeing, Oppo's Music). It is not
  the profile and not a user restriction.
- **Google's "Location Accuracy" prompt** can come up over any app on the Oppo; "No, thanks".
- **Every scan result depends on what is installed.** An emulator with a clean image proves little
  (CLAUDE.md, "Checking a change").

## The second phone: Motorola edge 60 fusion (Android 16)

The user's own phone, stock and locked, added 2026-09-30. It differs from the Oppo in ways that
matter:

- **The app runs as the owner, user 0,** among the user's real apps and data (539 packages). Leave
  everything but Unhook alone: no disabling a package to watch an item tick off, no opening
  Messages or Contacts, no install or default-app change without asking first.
- **Bedtime mode forces dark at night** (a bed icon in the status bar; `dumpsys uimode` shows
  `mAttentionModeThemeOverlay=1001`): `night no` then changes nothing. Look at light in the day
  rather than touching the user's Bedtime setting.
- **It is normally in dark mode.** Look at light with `adb shell cmd uimode night no`, then put it
  back with `night yes` (the opposite of the Oppo).
- **Play Protect stops every install** with "Send app for a security check?". `./gradlew
  installDebug` hangs on it for four minutes and then fails, although the app does get installed
  once the dialog is answered. Build with `./gradlew -q assembleDebug`, run
  `adb install -r app/build/outputs/apk/debug/app-debug.apk` in the background, and tap "Don't
  send" (read its bounds with the dump below): it keeps the build on the phone and changes no
  setting.
- **The screen is 1220x2712**, shown at 900x2000: multiply by 1.36. "Scan this phone" is
  `[136,699][450,756]`.
- **A scan takes about 32 seconds**, and `uiautomator dump` fails with "could not get idle state"
  while the progress bar moves: poll until the dump contains "apps checked".
- **Numbers on 2026-09-30:** 539 apps, 428 points over 168 items, 64 Google apps (10 disabled, so
  54 on the checklist), 114 other apps, 29 parts of Android, with Google's Messages and Phone as
  the default SMS and phone apps at 8 points each. Later that day the user had Fossify Messages,
  Phone and Contacts installed and the first two made default (542 apps, 424 points), then
  Google's Messages, Phone and Contacts disabled: 406 points, 51 on the checklist. The browser is
  Brave and the keyboard FUTO, so nothing scores 10. Then 407 over 166 items, once an app that
  relies on the Play Store alone was listed (the Pydroid repository plugin, 1 point), and 403 over
  165 once ReVanced's GmsCore (4 points for "trackers") became a replacement.
  Then 410 over 165 with the 33 cards of 2026-09-30: seven apps with a new swap went from 3
  points to 6, seven "leave it" apps from 3 to 1; only Android Developer Verifier has no advice.
  Then 395 once only apps that keep data in the Google account weigh 6: Calculator, Clock,
  Files by Google, Translate and Remote Desktop back to 3; Docs and Sheets stay at 6.
- Android 16 gives the app all 542 packages, so there is no note on left-out apps.
- **Play services verdicts on 2026-09-30:** 132 apps in the section: 14 may not work, 101 parts
  may not work, 17 no sign, none cannot tell (the lines under the section's intro must add up to
  the heading's count). GmsCore is under "Replacements", by the push permission it declares. The 14 are the apps with `com.android.vending.CHECK_LICENSE`,
  one of them without any of Play services. The export shows only enabled apps, so its "Without
  Google" lines add up to less. To
  compare with the raw data, `adb shell dumpsys package <package>` lists the requested
  permissions; the all-packages dump leaves them out for an app that shares a user id.
- **Other apps' screens hold the user's messages, calls and contacts.** Open a settings screen
  directly (`am start -n <package>/<activity>`) where one exists, and read a list by counting its
  row ids, not by printing its texts.
- **The export.** "Save as a file" opens the file picker in Downloads with the name filled in:
  tap SAVE, then read the file with `adb shell cat /sdcard/Download/unhook-scan-<date>.txt`
  (adb adds a CR to every line on Windows; the file itself has LF). Add up its points like the
  screen's. "Share as text" opens Android's share sheet, which shows the user's recent contacts:
  check that it opened with `dumpsys window`, press Back, and do not pick an app or dump it.
- **The results list is about 105 screens long**, and walking it takes ten minutes: read the
  numbers from the scan report instead (below), and scroll only to the screens a change touches.

## The third phone: Redmi Note 8T (MIUI 12.5, Android 11)

Added 2026-10-21. It runs as the owner, user 0, with the user's own apps (394 packages), so the
Motorola's rule holds: leave everything but Unhook alone. MIUI locks adb down further than the
other two:

- **The first connection shows as `unauthorized`** until the user accepts the "Allow USB
  debugging?" prompt on the phone. No drivers are needed: adb works once it is accepted.
- **MIUI optimization is off** (the user turned it off in Developer options on 2026-10-21;
  `getprop persist.sys.miui_optimization` says `false`). That lets
  `adb install -r` work without the Xiaomi account "Install via USB" otherwise needs. If it is
  ever back on, installs fail with `INSTALL_FAILED_USER_RESTRICTED`: push the APK to
  `/sdcard/Download/` and ask the user to install it from the File Manager app.
- **Restarting it turns USB debugging off** (seen once, after the optimization change): the phone
  then shows in Windows as a file-transfer device only, and the user has to switch USB debugging
  on again. Avoid `adb reboot`.
- **MIUI refuses taps, swipes and key events from adb** ("Injecting to another application
  requires INJECT_EVENTS permission") unless "USB debugging (Security settings)" is on, which
  needs a Xiaomi account and a SIM in the phone. Turning MIUI optimization off and restarting
  did not lift it, and the user will not put their SIM in for it (2026-10-21): do not ask again.
  So wake, unlock, scan and scroll are the user's: ask them to tap. What
  still works: `am start`, `uiautomator dump`, `screencap`, `run-as` (the scan report),
  `cmd uimode night` and logcat. `uiautomator dump` prints a MIUI stack trace about
  `theme_compatibility.xml` and works anyway.
- **To catch the report after the user taps**, delete the old one and run the `until ... ls
  files/last-scan.txt` loop in the background before asking them to tap.
- **It is normally in dark mode.** Look at light with `cmd uimode night no`, then `night yes`.
- **A scan takes about 62 seconds**, a little over the "up to a minute" the running screen says.
- **Numbers on 2026-10-21:** 394 apps (none left out), 337 points over 109 items: 44 Google apps
  on the checklist (22 to deal with), 65 other apps, 9 Android modules. Google's Messages and
  Phone are the default SMS and phone apps at 8 points each; the browser is Firefox and the
  keyboard Xiaomi's Facemoji, so Chrome scores 6 and Gboard 3. Play services: 67 apps, 4 may not
  work, 52 parts may not work, 11 no sign, none cannot tell. Three Google apps have no advice:
  Play Music, Play Books and the Calendar sync adapter. Check the defaults with
  `adb shell dumpsys role` (this Android has no `cmd role get-role-holders`).

## Start

```bash
export MSYS_NO_PATHCONV=1
./gradlew -q installDebug
adb shell input keyevent KEYCODE_WAKEUP; adb shell wm dismiss-keyguard
adb logcat -c
adb shell am start -S -n net.silentpixel.unhook/.MainActivity
```

## Read, touch, scan

- **Read the screen as text, with tap targets** (better than guessing from a screenshot):
  ```bash
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null && adb shell cat /sdcard/ui.xml \
    | grep -oE 'text="[^"]+"[^>]*bounds="[^"]+"' | sed -E 's/text="([^"]+)".*bounds="([^"]+)"/\1  \2/'
  adb shell rm /sdcard/ui.xml
  ```
  Tap the middle of a bounds box: "Scan this phone" is `[387,1038][693,1098]` since the app bar
  came (2026-10-01), so `adb shell input tap 540 1068`. Read the Motorola's again before tapping.
- **Screenshot:** `adb exec-out screencap -p > "$SCRATCH/name.png"`, then Read it. It is shown at
  923x2000 for a 1080x2340 screen: multiply what you read by 1.17 for tap coordinates.
- **Catch the running state:** screenshot immediately after the tap; a scan of 300 apps takes about
  five seconds. Wait 8 seconds for the results.
- **Scroll:** `adb shell input swipe 540 1900 540 400 150` moves down about one screen; repeat to
  reach the end. Reverse the numbers to go up.

## Both themes

```bash
adb shell cmd uimode night yes   # dark; the app follows the system
adb shell cmd uimode night no    # back to light, which is how the phone is normally set
```

Walk the screen you changed in both before calling it done: idle, running, results top and bottom.

## Check the numbers, not only the look

A scan that looks right can still be wrong. Compare its counts with what PackageManager reports.

**Read the whole result in one command.** A debug build writes every finished scan to
`files/last-scan.txt` in its private storage (`ScanDump`, debug source set only; a release build
has none): every count, checklist item, verdict and evidence mark, with enum names, one fact to a
line. Delete the old one, scan, wait for the new one, read it:

```bash
adb shell run-as net.silentpixel.unhook --user 11 rm -f files/last-scan.txt   # --user 0 on the Motorola
adb shell input tap 540 1068                                                 # Scan (the Motorola: read its bounds first)
until adb shell run-as net.silentpixel.unhook --user 11 ls files/last-scan.txt 2>/dev/null | grep -q last; do sleep 1; done
adb shell run-as net.silentpixel.unhook --user 11 cat files/last-scan.txt | tr -d '\r' > "$SCRATCH/report.txt"
awk '/^CHECKLIST|^OTHER APPS/{on=1;next} /^[A-Z]/{on=0} on{s+=$1;n++} END{print s" points over "n" items"}' "$SCRATCH/report.txt"
```

The points must equal the `score` line, and each `PLAY SERVICES` count its rows. It lists the
phone's apps: keep copies in the scratchpad only. It says nothing about how the screen looks, so
the screens a change touches are still looked at in both themes.

- Total packages for the user: `adb shell pm list packages --user 11 | wc -l`. It must equal the
  scan's count. ColorOS leaves `com.coloros.phonemanager` and `com.coloros.safecenter` out of the
  list it hands an app (304 of 306); the scan finds them by app ID and names them in a note at the
  end of the results. To see what the app itself is given:
  `adb shell run-as net.silentpixel.unhook --user 11 pm list packages --user 11 | wc -l`.
- On 2026-09-30 the scan showed 306 apps, 29 Google apps, 9 apps declaring Play services, 4 apps
  with trackers and 16 Android modules. Installs and updates change these; a big jump without a
  reason is a defect to explain.
- Play services verdicts on 2026-09-30: 10 apps in the section, 1 may not work (Phone Manager,
  the one with `com.android.vending.CHECK_LICENSE`), 6 parts may not work, 1 no sign (Lock
  Screen Magazine: ads, measurement and the app set ID) and 2 cannot tell. On 2026-10-01 the
  gallery (Photos) moved to parts, by Google Photos' backup kit: 7 parts, 1 cannot tell
  (OplusExSystemService, renamed code). The permissions
  in the evidence matched each app's `requested permissions` in `dumpsys package <package>`; read
  only that block, because `install permissions` lists the whole shared user's.
- The score was 148 points on the same day (152 before the four "leave it" apps went from 3 points
  to 1, then 144 until Phone Manager was found, at 4), with Chrome and Gboard at 10 as the default browser and keyboard. After the walks of the new
  swaps' steps the Test profile held six more apps (312) and no default browser (a link opens the
  chooser), so Chrome fell to 6 and the score to 140 over 39 items. Add up the points on the checklist: they must equal the number at the top. Check the
  defaults with `adb shell settings get --user 11 secure default_input_method` and
  `adb shell cmd package resolve-activity --user 11 --brief -a android.intent.action.VIEW -c android.intent.category.BROWSABLE -d http://example.com`.
- To see an item tick off without swapping anything: `adb shell pm disable-user --user 11 <package>`,
  scan, then `adb shell pm enable --user 11 <package>` and scan again. Always enable it again.
- To see every package's raw facts, add a temporary `Log.i("UNHOOKDUMP", ...)` loop over
  `AndroidPackageSource.load` in `MainActivity`, read it with
  `adb logcat -d -s UNHOOKDUMP:I -v raw`, and **remove it before committing** (it writes the app
  list to the log).

## Crashes and logs

```bash
adb logcat -d -b crash                  # the crash buffer only
adb logcat -d | grep -E "AndroidRuntime|FATAL"
```

## Refreshing the Google certificate list

`app/src/main/assets/google-certificates.json` only knows certificates read from apps whose origin
is confirmed. To add some from another phone:

0. On Android 13 and later PackageManager's signing history already includes the rotated keys,
   so the `UNHOOKDUMP` loop above (log each app's `signers`) gives every digest without pulling
   an APK; go straight to step 3. The steps below are for an older phone.
1. Pull an app: `adb shell pm path --user 0 <package>` then `adb pull <path> "$SCRATCH/x.apk"`.
2. Print every signer, including the ones key rotation adds for Android 13 and later:
   `cmd //c "$(cygpath -w $ANDROID_HOME/build-tools/36.0.0/apksigner.bat)" verify --print-certs --verbose "$(cygpath -w "$SCRATCH/x.apk")"`.
   Ignore the "Source Stamp Signer": it marks the store, it does not sign the app.
3. Confirm the origin: the package is Google's by name (`com.google.`, Chrome, the Play Store),
   and it is a system app or `adb shell pm list packages -i --user 0` shows
   `installer=com.android.vending`. A subject that says "Google" is not evidence: Play's app
   signing gives other companies' apps "O=Google Inc." certificates (18 of them on the Motorola,
   one of those preinstalled).
4. Add the digest with `seenIn`, update `_source`, and run `./gradlew testDebugUnitTest`.

For an app no phone at hand carries (Pixel-only apps), the user allowed reading the digest from
APKMirror's download page ("APK certificate fingerprints", no APK downloaded), with
`"mirror": "APKMirror"` on the entry so the card and export say so (2026-10-12). Split bundles
show no fingerprint. Leave out an app whose releases carry several certificates (Pixel Launcher):
that looks like a platform key, which would mark every system app Google's. When a Pixel is at
hand, read these on it and drop `mirror` from the ones that match.

## Clean up

- `adb shell cmd uimode night no` if you switched themes.
- Delete pulled APKs from the scratchpad; they are large (the owner's Google apps came to 1.3 GB).
