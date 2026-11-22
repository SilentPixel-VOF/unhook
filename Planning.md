# Unhook: De-Google Scanner App: spec and tech stack

The product spec and the **source of truth** for scope and rules. Written 2026-09-29 as a Claude Docs
page ([the original](https://claude.ai/artifact/Qoj9C8aRt44CHxg3hwoJWB)) and moved here the same day, so the repository holds its own spec as
`../battery-passport/Planning.md` does. Where a decision in `PROGRESS.md` amends this document, the
decision log wins, and this file is corrected to match.

## Coverage markers

Every MVP and phase 2 feature below carries one of three markers. The markers say what exists; they do not
change what this document asks for.

* ⬜ Not built. Each one is on the board in `PROGRESS.md`.
* ✅ Built, and checked in this repository.
* ➖ Out of scope by a recorded decision (the MVP's non-goals, and anything later decided against).

The core flow, the roadmap and the risks carry no marker: they describe, they are not deliverables.

## Summary

Unhook (working name) is an Android app that scans your phone for Google apps, Google services and Google trackers, then walks you through replacing each one. It turns de-Googling from a list you read into a checklist you finish.

Pitch: *See every Google hook on your phone, and swap them out one at a time.*

## Problem and users

De-Googling today means reading long alternative lists, then guessing which Google pieces your own phone actually depends on. Google shows up in three places at once: preinstalled apps, Google Play Services that other apps rely on, and trackers like Firebase and Google Analytics built into third-party apps.

**Target users:**

- Privacy-curious people on a stock Android phone who want to cut down Google without flashing a new OS
- People planning a move to GrapheneOS, CalyxOS or LineageOS who want to know what will break first
- People who have already switched and want to check what's left

## Competitive landscape

Each existing tool answers one question; none turns the answers into a personal replacement plan.

| Tool | Type | What it does | Gap vs Unhook |
| --- | --- | --- | --- |
| [Plexus](https://apt.izzysoft.de/fdroid/index/apk/tech.techlore.plexus) | Android app (Techlore, GPL-3.0) | Shows whether your apps work without Google Play Services or with microG | Compatibility only; no replacements or tracker scan |
| [ClassyShark3xodus](https://f-droid.org/en/packages/com.oF2pks.classyshark3xodus/) | Android app (F-Droid) | Scans installed apps for known tracker code signatures, offline | Power-user tool; no guidance |
| [Exodus Privacy](https://exodus-privacy.eu.org/en/post/tracking-trackers) | App + website | Reports trackers per app from a community-maintained database | Per-app reports, not a phone-wide plan |
| Universal Android Debloater (from memory) | Desktop tool over ADB | Removes or disables system packages, with risk ratings | Needs a computer; removal only |
| [Canta](https://github.com/samolego/Canta) | Android app (LGPL-3.0; F-Droid, IzzyOnDroid, Play) | Uninstalls any app, system apps included, through Shizuku; badges and descriptions from UAD's list, downloaded at run time (holds `INTERNET`) | Removal only: no replacements, trackers or Play Services check. A complement: where Settings cannot disable an app (ColorOS), Canta can remove it |
| [De-Google lists](https://www.alternativeto.net/lists/39627/de-google-your-life-top-alternatives/) | Static web lists | Alternatives per Google service | Not tied to your phone; no progress tracking |

Unhook's angle: one scan across apps, services and trackers, then a ranked checklist with the replacement and how to migrate your data.

## MVP scope

The MVP is an Android app that scans offline, scores your "Google footprint" and gives you a checklist of swaps; it never removes anything itself.

**Core flow**

1. User opens the app and taps Scan; everything runs on the phone.
2. Results group into three buckets: Google apps, apps that depend on Play Services, apps with Google trackers.
3. A footprint score and a checklist ordered by impact vs. effort (e.g. "Chrome → Firefox: 5 min" first, "Gmail → Proton: 1 hour" later).
4. Each item opens a card: 2–3 alternatives, why, and step-by-step data migration.
5. User swaps an app; the next scan marks it done and updates the score.
6. For Google apps that can't be uninstalled, the card shows how to disable them in Settings.

**Features**

- ✅ Offline scan of all installed apps, including system apps
- ✅ Tracker detection using the Exodus signature list, bundled and updated with the app
- ✅ Play Services dependency check per app: "may not work", "parts may not work", "no sign that it needs Google" or "cannot tell" without Google, each with the permission, manifest entry or class it rests on (read from what the app contains, never from running it, so the app never says "will break")
- ✅ Account step: a to-do to review Google accounts on the phone, with a shortcut to the right Settings screen (ticked by hand, no points: the app cannot see accounts)
- ✅ Curated replacement database with migration guides
- ✅ Progress over time; export results as text (a list of the scans at which the score changed; the export goes through the share sheet or into a file the user places)

**Non-goals for the MVP**

- ➖ Uninstalling or disabling packages automatically (needs ADB or root)
- ➖ iOS (no way to list installed apps)
- ➖ Web services outside the phone (Google Search in the browser, YouTube on TV)
- ➖ Installing the replacement apps for the user

## What it detects and how

All four checks read data Android already exposes to an app that can see the installed-app list; nothing needs root or a computer.

| Check | How it's detected | Example result |
| --- | --- | --- |
| Google apps | Signing certificate (any in the app's signing history) matches a bundled list of Google's certificates; package names alone never decide, since OEM overlays and microG reuse Google's | Chrome, Gmail, Maps, Photos, YouTube |
| Play Services dependency | App manifest declares the Google Play Services version; code contains `com.google.android.gms` classes. What the app uses it for is read from the permissions it asks for, its manifest entries and the parts of Play services in its code | "Parts may not work without Google: can get push messages through Google" |
| Google trackers | App code matched against Exodus tracker signatures ([Exodus trackers API](https://reports.exodus-privacy.eu.org/api/trackers)), filtered to Google-owned ones | Firebase Analytics, Google AdMob, Crashlytics |
| Google system services | Presence and enabled state of Play Services, Play Store, Google app; the default keyboard, browser, launcher, SMS and phone app as Android reports them | "Gboard is your keyboard" |

**Scoring:** each app gets points from a fact the scan can show, and takes its highest row: a Google app that is the default keyboard or browser 10; the default launcher, SMS or phone app 8; Play services, the Services Framework, the Play Store and the Google app 8; a Google app whose swap in the replacement database moves data out of the Google account (mail, photos, places, history) 6; any other Google app 3, or 1 where the database says to leave it in place (Android System WebView, for one); another company's app 2 per Google tracker up to 4, or 1 for Crashlytics alone or Play services alone; anything disabled 0. The footprint score is the plain sum, lower is better. No usage data is read: it would need another permission. The checklist sorts Google apps by points divided by the effort band of their swap (5 minutes, 15 minutes, an hour, half a day); apps to disable sort with the swaps, then come the apps without an entry, Play services ("do this last") and the apps to leave in place; other companies' apps form their own group.

**Replacement database:** a bundled JSON file mapping each Google app or service to up to five alternatives, each saying how much of the Google app it replaces (fully, most or part, and what it lacks) and listed in that order, with effort estimate, Play Store / F-Droid links and a migration guide. It is `assets/replacements.json`: each entry has a verdict (swap, can be disabled, leave it, do this last), and a swap has its alternatives with `https` links to F-Droid or the project's site, an effort band, the why and the migration steps. Every entry carries the day a person reviewed it; an app without an entry gets no advice. No Play Store links: they would open the store the card is about leaving. Maintained in a public Git repo so the community can send corrections, like Exodus does for trackers.

## Tech stack and architecture

Recommended stack: native Android in Kotlin with Jetpack Compose. The scan needs deep PackageManager and APK access that cross-platform frameworks would only reach through native bridges anyway, and there is no iOS version to share code with.

| Layer | Choice | Why |
| --- | --- | --- |
| Language and UI | Kotlin + Jetpack Compose | Native access to PackageManager and APK files; modern UI |
| App list | PackageManager with QUERY\_ALL\_PACKAGES | Sees every installed app, including system apps |
| Manifest check | PackageManager metadata and shared-library info | Finds Play Services declarations without unpacking APKs |
| Code scan | Read the class names each APK's DEX files define, with the app's own small reader (no bytecode library) | Same method Exodus-style scanners use to match tracker signatures |
| Background work | Kotlin coroutines in a ViewModel (WorkManager only if a scan must outlive the screen) | Scans hundreds of apps without freezing the UI |
| Data | Bundled JSON: packages, Exodus tracker signatures and replacement database, each entry tagged with an owner company (Google at launch; Microsoft, Meta, Amazon later) | Works offline; updated with each release |
| Local storage | Room (SQLite), and one JSON file for the last scan | Scan history and checklist progress; the last scan's apps, so the app reopens on its results |
| Network | None; no INTERNET permission | The privacy claim can be checked; data updates ship as app updates |
| Distribution | F-Droid and IzzyOnDroid first, Play Store optional | Avoids depending on Play's permission review |

Scan pipeline (diagram in the [spec doc](https://claude.ai/artifact/Qoj9C8aRt44CHxg3hwoJWB)): three checks run over every installed app, feed one score, and produce the checklist; swapping an app and rescanning ticks items off.

## Roadmap

Phases are an order of work, not gates: the user dropped "each phase ships only when the one before it has real users" on 2026-10-12, and phase 2 is specified below.

1. **MVP:** offline scan, footprint score, replacement checklist, migration guides, F-Droid release.
2. **"Ready to switch OS?" report:** predicts which of your apps will work on GrapheneOS, CalyxOS (microG) or LineageOS, using Plexus's community data if its licence and API allow.
3. **Beyond Google:** add Microsoft (Outlook, Teams, OneDrive, Edge, SwiftKey), Meta (Facebook, Instagram, WhatsApp, preinstalled Meta system services) and Amazon, with a score per company. App and tracker checks carry over through the owner field; the Play Services dependency check stays Google-only. Likely needs a broader name than "de-Google".
4. **Optional removal helper:** guided ADB commands (or Shizuku) to disable Google system apps safely, with undo.
5. **Beyond the phone:** checklist for Google web services (Search, Drive, Calendar sharing) and Google account data export via Takeout.
6. **Desktop companion:** scan browsers for Google defaults, extensions and fonts.

## Phase 2: "Ready to switch OS?"

Specified 2026-10-12. The question after de-Googling the apps is whether the phone itself can go: to GrapheneOS, CalyxOS or LineageOS. Today people guess, or look each app up on Plexus. Unhook already knows, per app, which parts of Google it uses and the evidence for each; this phase turns that into a prediction per kind of setup, with the same promises: offline, no new permission, evidence for every line, and "may not work", never "will break".

**The setups.** Not one per OS, since what decides is how Google is replaced, not the OS's name:

1. **No Google Play services** (LineageOS or any OS without them). The verdict the app already gives.
2. **microG** (CalyxOS, LineageOS for microG, /e/OS): an open reimplementation of parts of Play services.
3. **Sandboxed Google Play** (GrapheneOS): Google's own Play services as an ordinary app without special rights.

**What it shows**

- ✅ A report screen, opened from the results ("Switch OS" in the bar at the bottom): for each setup, how many apps likely work, how many may lose a part, how many may not work, and how many Unhook cannot tell; each count opens its apps.
- ✅ Per app and setup, the parts that may not work there, each with the evidence the card already shows (the same `GoogleUse` and mark). An app's verdict per setup is its worst use there, as today.
- ✅ The apps that may block a switch first: an app that may not work in a setup ("May stop you switching"), then, in their own open section, the apps whose Play Integrity check may fail there ("Checks the phone with Google"): a bank may refuse to run, but the library alone cannot tell a bank from an app that guards one feature with it, so the section says so rather than calling them blockers. Default apps (SMS, phone, keyboard, browser, launcher) come before the rest in each. A setup's systems are named beside its choice ("Sandboxed Google Play: GrapheneOS").
- ✅ The user can mark apps they cannot do without; the report then leads with those, and a setup is summed up by them ("2 of your 5 must-have apps may not work with microG"). Kept on the phone like the account step.
- ✅ Whether this phone can run each OS, from its model as Android reports it (`Build.MANUFACTURER`, `Build.DEVICE`, no permission): GrapheneOS and CalyxOS support short lists of phones, bundled with their source and date; LineageOS's list is long, so the report links to its device page instead. A phone that cannot run an OS says so plainly ("GrapheneOS runs only on Pixel phones; this is a Motorola") and the report still shows the prediction, for a next phone.
- ✅ Google's own apps per setup: which run under microG or sandboxed Play, and which need the real Play services with special rights, wherever a source names the app (a closed section per setup, each app with its level, step and source); the rest are counted as not looked up, never guessed. Play services and the Services Framework, which the setup replaces, and parts without a drawer icon are not counted. The checklist's swaps stay the advice.
- ✅ The report in the text export, under its own heading.

**Support data**

- ✅ `assets/setups.json`: for every `GoogleUse` that can fail and for microG and sandboxed Play (without Play services the verdict itself answers), one of works, partly, does not work or unknown, with a sentence for the partly cases, the source it rests on (the GrapheneOS usage guide, the microG wiki's implementation status, an app tested on a phone) and the day a person reviewed it. A use with no sourced claim for a setup is unknown, and an app with an unknown use there is "cannot tell" for that setup, never guessed. A check (unit test) fails when a `GoogleUse` lacks a row, so a new use cannot ship without one.
- ⬜ Checked on a phone where at hand: at least one setup (microG or sandboxed Play) on a real device, with a few apps the report predicts each way.
- Plexus (community reports per app and OS) would sharpen the prediction with real results. Only if its licence allows bundling, checked as Exodus' was; the report ships on Unhook's own evidence without it.

**Not in phase 2**

- ➖ Installing an OS, unlocking a bootloader or any step on the phone: the report links to each project's own install guide.
- ➖ A verdict of "will work": the report reads what apps contain and never runs them.

## Risks and open questions

The biggest risk is distribution: the app needs to see every installed app, which Google Play restricts. Play treats the installed-app list as personal and sensitive data and allows the QUERY\_ALL\_PACKAGES permission only when it is the app's core purpose, with named examples like device search, antivirus, file managers and browsers ([Play policy](https://support.google.com/googleplay/android-developer/answer/10158779?hl=en)). An app built to move people off Google is also an awkward fit for Google's own store.

| Risk | Impact | Mitigation |
| --- | --- | --- |
| Play rejects or removes the app | High | Launch on F-Droid and IzzyOnDroid first; treat Play as optional, submitting the permission declaration as a privacy scanner |
| False positives on trackers or dependencies | Medium: lost trust | Show the evidence (class name, manifest entry); let users report mistakes |
| Replacement database goes stale | Medium | Public repo, community edits, review dates on each entry |
| User breaks their phone disabling core services | High for them | MVP never removes anything; warnings on Play Services and banking apps |
| Small audience | Medium | Target privacy communities (r/degoogle, Techlore, GrapheneOS forums); free and open source |

**Open questions**

- [x] Open source from day one? (Recommended for trust in this audience. The user: "not yet", 2026-10-12; the owners: yes, now, 2026-11-22.)
- [ ] Partner with Plexus or Exodus instead of building overlapping data? (Exodus' database and API results are ODbL 1.0 since their v1.32.0, 2025-09-28; their code is AGPL-3.0. The public `/api/trackers` endpoint needs no key.)
- [ ] Free with donations, or a paid tier for the removal helper?
- [ ] Final product name
