---
name: run-android
description: Run Unhook on the connected Android phone to see a change working - install the debug build, wake the phone, run a scan, read the screen as text, screenshot light and dark, read crashes, and check the numbers against the raw package data. Use when asked to run, screenshot or check the app on a device, and before calling a screen done.
---

# Run Unhook on the Android phone

Learned on the OPPO CPH1951 (Android 11), 2026-09-30, the same phone as `../tailmeds`'
run-android skill. Run the commands in the Bash tool (Git Bash). Put screenshots and copies in the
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
- **Every scan result depends on what is installed.** An emulator with a clean image proves little
  (CLAUDE.md, "Checking a change").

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
  Tap the middle of a bounds box: "Scan this phone" is `[144,774][450,834]`, so
  `adb shell input tap 297 804`.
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

A scan that looks right can still be wrong. Compare its counts with what PackageManager reports:

- Total packages for the user: `adb shell pm list packages --user 11 | wc -l`.
- On 2026-09-30 the scan showed 304 apps, 29 Google apps, 8 apps declaring Play services and 16
  Android modules, and each matched the raw data. Installs and updates change these; a big jump
  without a reason is a defect to explain.
- The score was 144 points on the same day (152 before the four "leave it" apps went from 3 points
  to 1), with Chrome and Gboard at 10 as the default browser and keyboard. Add up the points on the checklist: they must equal the number at the top. Check the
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

1. Pull an app: `adb shell pm path --user 0 <package>` then `adb pull <path> "$SCRATCH/x.apk"`.
2. Print every signer, including the ones key rotation adds for Android 13 and later:
   `cmd //c "$(cygpath -w $ANDROID_HOME/build-tools/36.0.0/apksigner.bat)" verify --print-certs --verbose "$(cygpath -w "$SCRATCH/x.apk")"`.
   Ignore the "Source Stamp Signer": it marks the store, it does not sign the app.
3. Confirm the origin: the package is a system app, or `adb shell pm list packages -i --user 0`
   shows `installer=com.android.vending`. A subject that says "Google" is not evidence.
4. Add the digest with `seenIn`, update `_source`, and run `./gradlew testDebugUnitTest`.

## Clean up

- `adb shell cmd uimode night no` if you switched themes.
- Delete pulled APKs from the scratchpad; they are large (the owner's Google apps came to 1.3 GB).
