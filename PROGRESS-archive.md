# Unhook: board archive

The record behind `PROGRESS.md`: full decision write-ups and finished history. It only grows. The
board carries a one-line summary of each; `node scripts/check-board.mjs` fails if a decision dated
on the board has no write-up here.

## 📝 Decisions

- **2026-12-28 · Unhook uses its own curated data only (no Plexus or Exodus partnership).** Owners
  closed the Plexus/Exodus partnership question. Unhook continues using its own curated app/swap
  cards and the ODbL 1.0 filtered Exodus tracker list (with attribution and notice), without
  bundling Plexus ratings or seeking a formal partnership.

- **2026-11-22 · Unhook goes open source now, and the tracker file is published in a public release.**
  The owners reversed the "not yet" of 2026-10-12. For this audience trust is the product, and a
  public repository is what F-Droid's own build and an NLnet proposal (`../handbook/funding/nlnet-unhook-restack.md`,
  kept for a later call) need. The ODbL copy of `google-trackers.json` with `tracker-data/README.md`
  is attached to the public GitHub release, and the app names that release as where it is offered.
  The same day the owners chose GPL-3.0-or-later (`LICENSE`, the FSF text): a distributed fork has
  to stay open, so nobody can repackage Unhook with ads or trackers; it matches its neighbours
  (Plexus GPL-3.0, Canta LGPL-3.0, Exodus AGPL-3.0); every dependency is Apache-2.0, which GPL-3.0
  takes in; and AGPL's network clause adds nothing to an app without the INTERNET permission. The
  tracker file keeps ODbL 1.0. SilentPixel holds the copyright, so another licence stays possible
  while outside contributions come with a contributor agreement. Before the repository goes
  public: a look through the history for anything that should not be public.

- **2026-11-20 · leesbaar checks the strings in CI, v0.1.0, with a baseline.** SilentPixel's own readability checker (`SilentPixel-VOF/leesbaar`, MIT, no network when it checks) runs as a CI step on `app/src/main/res`, pinned to the full commit of its v0.1.0 tag (`leesbaar.config.json`). It fails on a finding `leesbaar.baseline.json` does not list: a sentence over 18 words, a hard word, an error message that does not say what to do next; hints never fail. The baseline holds what the strings had on 2026-11-20 (13 long sentences, most of them the uses and evidence lines, and 2 hints), so only new copy is held to it. In CI only, not the hook: one more step in the same job, about five seconds. A dependency of CI, not of the app: nothing of it ships, and the app keeps no INTERNET permission.

- **2026-11-19 · While a scan runs, the screen counts the Google apps to deal with among the apps checked so far; the score still waits for the end.** The user chose this middle step over showing the whole list first, which would move the score and the order while they are read, since trackers count. Each time a Google app finishes (`Classifier.isGoogleApp`, the certificate and module rule the results use), and once at the end, the apps finished so far go through the same classifier, scorer and grouping as the results, with the user's "cannot disable" marks, so the count ends on the checklist's "Google apps to deal with" number. Updates happen under one lock and the bar never goes back. Copy: "Google apps to deal with so far: N". A first try counted every Google-signed app ("Signed by Google so far"), which would have ended near 53 against the headline's 31 on the Oppo (21 background parts, 1 disabled), and was changed before commit. Seen on the Oppo on 2026-11-19 (release build, 454 apps): 8 at 93 checked in light, 9 at 118 in dark, 31 at 452, and the results said 31; rescans still about 3 s. Tests in `ClassifierTest` and `ScanViewModelTest`, each seen failing with its rule broken.

- **2026-11-19 · A rescan takes over the code results of apps that have not changed, rather than reading every app's code again.** Asked after comparing Canta's speed (it reads only the package list and looks names up in UAD's list; Unhook unpacks every DEX file, about 100 ms an app). Each app whose code is read now carries a `CodeStamp`: its version code, last update time, APK paths (base and splits) and the build of Unhook that read it (`versionCode@lastUpdateTime` of Unhook itself, since the tracker signatures and Google's library list ship inside it). A rescan loads the last saved scan and reuses a result only when the stamp is identical; a result of `UNREADABLE` is read again, since what stopped it may have passed; an unreadable or older saved scan means every app is read. Nothing new is stored beyond the stamp in `last-scan.json`, which stays in private storage. Measured on the Oppo (owner, release build, 454 apps) on 2026-11-19: the first scan after the update 42.8 s, the next two 3.1 s and 3.0 s (polled about once a second), with the same counts and the screen saying "The same as at the previous scan". `CodeReuseTest` and two `ScanViewModelTest` cases guard it, each seen failing with the rule broken. An update being read again was then checked on the Oppo with a throwaway app built from the SDK tools (`org.example.unhookcheck`, own key): v1 with no Google code was not listed; updated to v2 with a `com.google.firebase.analytics.FirebaseAnalytics` class, the rescan showed "1 Google tracker in its code (Google Firebase Analytics)"; a rescan with nothing changed kept it (taken over); updated to v3 without the class, it moved to Done. The app was uninstalled afterwards.

- **2026-11-03 · The release data refreshed, and the tracker file prepared for the ODbL's offer.** Exodus' `/api/trackers` fetched directly on 2026-11-03 13:59 GMT (HTTP Date header; 432 trackers) and run through `scripts/build-google-trackers.mjs`: the same 7 Google trackers as on 2026-09-30, with the same signatures (27 CrashLytics, 48 Analytics, 49 Firebase Analytics, 105 Tag Manager, 240 the Cordova Analytics plugin, 312 AdMob, 387 Anvato), DoubleClick (5) and Google Ads (71) still left out for having no code signature; only `_source` changed. GrapheneOS' FAQ and CalyxOS' install page read the same day: GrapheneOS unchanged (21 phones, Pixel 6 to Pixel 10a); CalyxOS added the Pixel 10a (stallion), its device-support page giving March 2033 for it, and its extended-support list is unchanged (December 2026); both lists' `read` moved to 2026-11-03, with a test for the 10a (seen red with the line removed). The ODbL (4.6) asks that anyone who receives a work made with a derivative database be offered that database in machine-readable form; the repository is private, so nobody outside can get the filtered file except by unpacking the APK. The build script now writes `tracker-data/README.md` beside the asset: the licence and attribution, the source and date, the filter with its domains and reasons, what was left out, the renamed fields, the 7 trackers and the SHA-256 of the asset (`e24f7965...`), so `app/src/main/assets/google-trackers.json` and that notice can be published together as they are. Where (the SilentPixel site, a public release, the repository once open) is the user's choice; until it is published, the app's attribution line names Exodus and the licence but cannot point to a copy, and adding that pointer is part of publishing. On the Oppo (owner, release build installed over the tester's, fresh scan, 452 apps, no crash): both "This phone" lists read "read 3 Nov 2026", the Oppo still outside both brands, light only (no screen changed).

- **2026-10-20 · Four cards gain open source alternatives found by a wider search: Recorder (Diktafon), and Digital Wellbeing (Curbox, Screen Time), Speech Services (SherpaTTS, RHVoice) and Family Link supervision (TimeLimit), which turn from "disable" into swaps.** At the user's word ("update unhook with this new info"), after the same session checked `../ideas/google-app-gaps.md` against the web and found that several apps the cards named nothing for have open source alternatives. Taken in only from each app's F-Droid page, read 2026-10-20: Diktafon (`cz.mod42.diktafon`, MIT, 1.0.9 of 2026-08-01; records and transcribes in 20 languages on the phone, summaries, a tap on a word plays from there; models of about 2 GB from Hugging Face, flagged NonFreeNet), rated most, since its page says nothing of backup or search; Curbox (`neth.iecal.curbox`, formerly DigiPaws, GPL-3.0, version 6 of 2026-10-18, no network permission; blocking, limits, schedules, usage figures), rated most, as nothing is called bedtime mode; Screen Time by Atharok (`com.atharok.screentime`, GPL-3.0, 1.4.1 of 2026-09-23, no internet permission), rated part, figures only; SherpaTTS (`org.woheller69.ttsengine`, GPL-3.0, 3.4 of 2026-07-21, Piper and Coqui voices, NonFreeNet for the voice download) and RHVoice (`com.github.olga_yakovleva.rhvoice.android`, GPL-3.0-or-later, 1.18.4 of 2026-04-03, 23 languages, none of them Dutch, German or French, NonFreeAdd and NonFreeNet), both rated part, since neither recognises speech; TimeLimit (`io.timelimit.android.aosp.direct`, GPL-3.0, 7.8.0 of 2026-10-03; categories, times, limits, parent and child users; its page names Huawei and Wiko as working poorly, and remote control costs 1 euro a month or 10 a year without one's own server), rated most, as it shows no location. None of them is from Google, and F-Droid's builds carry no Google library. The Speech Services card is `phoneOnly`, an engine for the phone. No points change: none of the four holds data in the Google account by its why, so each still weighs 3. Left out, with reasons: OpenHearing for Sound Amplifier (alpha, by its own README not yet tested on real hardware, not on F-Droid; an untested amplifier is a risk to hearing); RTranslator for Translate (GitHub APKs only, its stable 2.x uses Google's closed ML Kit, 3.0 still a beta; revisit when it reaches F-Droid); Scrib (transcribes files, not a recorder); LiveCaptionN for Live Caption (ads, not on F-Droid); Ambient Music Mod for Now Playing (needs Shizuku and reuses Google's model); Dicio for Assistant (not weighed this time); Hypatia for Play Protect (discontinued 2024). The new steps follow each app's page and Android's own Settings and were not walked on a phone (`docs/cards-draft.md`), except that the Oppo's text-to-speech screen was opened to name it, which changed step 3 to search for "text to speech". Seen on the Oppo (owner, release build): Digital Wellbeing's card in light and Speech Services' in dark, with their rows ("Suggested swap: Curbox or Screen Time · about 15 minutes"); two "What it does not do" lines that began "Only shows" and "Reads aloud only" were reworded to read as the others do. Supervision and Recorder are on neither test phone's owner.

- **2026-10-20 · Every alternative says how much of the Google app it replaces, a swap may name up to five, and 17 Google apps gain advice.** The user's list of 2026-10-20 asked for more browsers, authenticators, calendars that are also on a computer and notes apps, Morphe for YouTube, a rating per alternative, an answer on whether games stop working without Play Games, on F-Droid as the store, on Sound Amplifier, and advice for the Google apps that had none. The rating is `covers` on each alternative (`Coverage`: FULL "Replaces it fully", MOST "Replaces most of it", PART "Replaces part of it"), shown in words right under the name on the card and in `docs/cards.md`; `ReplacementsTest` makes it required and ties it to `missing`: anything short of FULL says what it lacks, and FULL names nothing (sabotaged: Firefox rated MOST turned it red). Rated by Claude on what each card already claims, for the user to review. The limit of one to three alternatives became one to five, and a row with more than three reads "Firefox, Brave or 3 more". Added: DuckDuckGo (F-Droid), IronFox (its site; F-Droid repository, Accrescent or Obtainium) and Cromite (GitHub) for Chrome; Morphe (morphe.software, GitHub MorpheApp, GPL-3.0; patches YouTube's and YouTube Music's own apps, signs in through its MicroG-RE) for YouTube and YouTube Music; Ente Auth (F-Droid) and Proton Authenticator for Authenticator; Tuta Calendar (F-Droid; free plan one calendar, tuta.com/pricing) and Proton Calendar (computer apps a 14-day trial) for Calendar, with the sync step naming both; Notesnook (F-Droid; Keep import on web or desktop only) and Fossify Notes for Keep; Obtainium for the Play Store. New cards for apps on the test phones with no advice: swaps for Slides (as Docs), Tasks (Tasks.org), YouTube Music (NewPipe, OuterTune, Morphe), Meet (Jitsi Meet, Signal), Google News (Feeder), Recorder (Fossify Voice Recorder) and Pixel Weather (Breezy Weather); to disable: Wallet, Gemini, Assistant, Google Home, Pixel Studio, Data Restore Tool, SafetyCore, supervision, Earth, Pixel Ambient Services. Left without advice: Pixel Screenshots' guessed package (`apps.pixel.psi`), not identified. Answered on cards: the Google app's card says a browser widget (Firefox's) brings a search bar back; Play Games says games keep working, their sign-in and saves going through Play services; Sound Amplifier says what it does and who keeps it. "The app keeps its points" became "It still counts in your score, since it keeps running, but moves out of the way to a section of its own", which is what the checklist does. The card of Play services said "Do this last" twice (the tile and the heading); the heading is now "Why it comes last". Sources read 2026-10-20: each app's F-Droid page, morphe.software and github.com/MorpheApp, ironfoxoss.org/download, proton.me/authenticator and /calendar/download, tuta.com/pricing, notesnook.com/help/importing-notes, Mozilla's help on the Firefox search widget; Play Games rests on community reports, not a Google page. The new steps were not walked on a phone (`docs/cards-draft.md`). Seen on the Oppo (owner, release build): Chrome's card with five rated alternatives and the row's "or 3 more" in light and dark, Play services' card in dark; the rescan rose 9 points as Slides, Tasks and YouTube Music now hold data. Later the same day, from the user's second list: a link to github.com is its own kind, GITHUB, with the button "… on GitHub", since Morphe showed two buttons both reading "Morphe: project site" (`ReplacementsTest` now keeps SITE off github.com and GITHUB on it; a GitHub link put back as SITE turned it red; seen on the Oppo). Google Home became a swap to Home Assistant (F-Droid's minimal build of its app, home-assistant.io; rated part, since setting up Google and Nest devices still takes Google Home), about half a day, holding data in the Google account, so 6 points instead of 3. Bitwarden Authenticator was not added: its own page offers it only through Google Play and the App Store, and its backups go through the phone's own backup, which on a stock phone is Google's. Then, at the user's request, every alternative was checked for what it still needs from Google (`_google` in the data file): the anti-features of all 42 F-Droid apps, read from f-droid.org and each app's fdroiddata metadata, show no Google library (F-Droid's rules forbid them) and one tie to Google, Aurora Store, which by default sends the list of apps and the phone's details to Google Play's servers; its note says so. NewPipe, LibreTube and OuterTune rely on YouTube, as their cards already say. From the makers' pages: Proton Mail's notifications go through Google Play services (proton.me/support/not-receiving-push-notifications), now under what it does not do; Brave runs its own F-Droid repository and says its VPN, Leo and Rewards need a Google account; FUTO Keyboard is in FUTO's own F-Droid repository; Proton Authenticator is now on F-Droid (`proton.android.authenticator.fdroid`, flagged for contacting Proton's servers), so it gains that link; Signal's download from its site works without Play services on a connection of its own. Those four were then settled by installing them on the Oppo (owner, at the user's word: Cromite v153 arm64 from GitHub, Proton Calendar from Proton's own APK link, Proton Drive 3.2.0 and FUTO Keyboard 0.1.30 from GitHub; 454 apps scanned) and reading Unhook's own scan: Cromite and FUTO hold no Google Play services or trackers; Proton Calendar uses them only for Google sign-in and FIDO, Proton Drive for FIDO and Play billing, neither for push; Brave, already on the phone from Google Play, for push, location, billing, Cast, Vision, Play Integrity and AICore. The cards say so, and the four were uninstalled. Brave's sync without Play services stays open: it needs a phone without them. Last, from the user's third list: Photos gains Fossify Gallery (rated part) and a step for phones where Google Photos is also the gallery, Pixels among them; the Files card's Quick Share line names LocalSend (F-Droid, local Wi-Fi, all platforms). Sound Amplifier keeps no alternative: F-Droid's search for hearing and amplifier apps found none. Then, at the user's word, the card, the row, the export and `docs/cards.md` list alternatives by how much they replace, fully first, in the data file's order within a rating (`Replacement.ranked`; a test with four alternatives, red when the sort is removed). Four cards changed order: Morphe now leads YouTube and YouTube Music, Ente Auth and Proton Authenticator come before Aegis, Aurora Store before F-Droid; their steps name their app, so they still read right. Seen on the Oppo: the rows and the Play Store card. Last, Aves (Aves Libre on F-Droid, github.com/deckerst/aves) joins Photos beside Fossify Gallery, rated part: a gallery for finding pictures by album, tag, date and map, whose README gives its internet access as the map and naming places. Then, at the user's word, Play services' card gains "What you lose" (`Replacement.loses`, a LAST entry only; a test red when the list is emptied): ten features built into Play services, each with what replaces it or "Nothing replaces it": other apps' push (UnifiedPush through ntfy), location accuracy (GPS), Autofill with Google (KeePassDX, Proton Pass), Quick Share (LocalSend), Find Hub (FMD), backup (Seedvault on the systems that ship it), Fast Pair (Bluetooth settings), Play Protect, the Emergency Location Service (the call still goes through) and earthquake alerts (cell broadcast still arrives). Sources are in `_loses` in the data file; most are news coverage, as Google's own help pages did not come up. Bitwarden was first left out as not in F-Droid's catalogue; the user found that it runs an F-Droid repository of its own (bitwarden.com/download, `mobileapp.bitwarden.com/fdroid/repo`), so the passwords line names it too (Bitwarden Authenticator still has none). Seen on the Oppo in light and dark. Then, at the user's word to improve that page freely: ten sentences in a row read as a wall, so each loss gained a short name (`Loss.name`), and the section became a count ("10 features are built into it and go with it. 7 of them have a replacement.") and two groups of rows, "Something replaces these (7)" and "Nothing replaces these (3)", the group heading saying in words what the tint only repeats; each replacement sits on a tinted tile with "Instead:" in bold inline (a label on its own line first made the list twice as long). Seen on the Oppo in light and dark; 200% text not seen (adb cannot set it on ColorOS). Then, at the user's choice of four: the losses with an app to install (notifications, passwords and passkeys, Quick Share, Find Hub) list it under `Loss.alternatives` in a swap's form, and their row ends in an arrow and opens a page of its own over the card (the feature's name, "Built into Google Play services, and lost with it.", what it does, then the alternatives in a swap's blocks, ranked; no points, evidence or Settings button; Back returns to the card where it was). The other six stay plain rows. The apps: ntfy (part), Bitwarden (its own F-Droid repository) and Proton Pass (fully), KeePassDX (most, its F-Droid page calls it a passkey and password vault), LocalSend (most), FMD (most). `ReplacementsTest` holds a feature's alternatives to a swap's rules and their links to the reviewed hosts (a missing rating turned it red). Seen on the Oppo: the arrows, Quick Share's page in light, the passwords page in dark, Back.

- **2026-10-19 · The interface redone: a bar at the bottom, the score first, lists as grouped rows, the card's Settings button always in reach.** The user asked for the problems with the interface and a complete redo. Walked on the Oppo (owner, release build, 450 apps) before any change, the problems were: (1) the Checklist tab opened on a search field and six filter chips, so the score sat under them and the first app was cut off at the bottom of the first screen; (2) the score card was six lines of prose of one weight (score, "lower is better", the comparison, the app count, the date) with nothing to say what the number is made of; (3) every app was an outlined card with 16 dp inside and 12 dp between, so about four apps fitted a screen and the 31 to do took eight screens; every row looked the same whatever its points, and the advice, the line to act on, was in the same plain text as the reason above it; (4) section headings were as large as the screen title, and the closed sections ("Show") looked like headings, not like something to tap; a long one wrapped its count onto a second line; (5) the app bar and tab row held about 16% of the screen at all times, and the tabs sat at the top, the furthest point from a thumb; (6) the Progress tab was two lines and two buttons on an empty screen; (7) the Switch OS tab opened on two paragraphs and a card of six more (the phone's fit, its sources as raw addresses) before the setup chooser, so what the choice changes was three screens down; (8) the card put its one action, "Open in Settings", under every section and the evidence, two to five screens down, and its title bar cut long names, which needed a second copy of the name under it at large text. The redo, UI only (no scan logic, data, copy rules or strings changed in meaning): the three places move to a bar at the bottom (Checklist, Switch OS, Progress; built by hand rather than Material's NavigationBar, whose fixed height cut names at 200% text in the tabs of 2026-10-13; the chosen place has a filled pill, a bold name and "selected" for a screen reader, never colour alone); the app bar names the place, carries "Scan again" with an icon, slides away while scrolling down and comes back on each place change. The Checklist opens on the score: the number large, "lower is better", the comparison with the last scan on a light tile of its own, then three counts (Google apps to deal with, other apps to reconsider, apps checked). The search field follows, with the filters behind a "Filter" button that names the chosen one ("Filter: Swap") and opens the same wrapping chips; the score steps aside while a search is on. Lists of apps are one group of filled rows, rounded at the ends and split by a 2 dp gap (`Components.kt`, `GroupRow`); the advice is in the brand colour, and a tag of 8 points or more (a default app or a core service) is filled, its number saying the same. The closed sections sit under one heading ("Everything else the scan found", "The other apps") as filled rows the width of the screen with "Show" or "Hide". The card opens on a header (the icon at 56 dp, the whole name, the package name), the points and reason, and the advice on a tile; the evidence parts sit on filled panels after the advice; "Open … in Settings" is a bar at the bottom that never scrolls away; the app bar shows the name only once the header has scrolled off. Switch OS opens on its title and the chooser, then the summary as tiles (the count large, the verdict in words), then this phone; its rows are grouped like the checklist's. Progress keeps its lines on a panel, the export under a heading with "Share as text" as the main button. The start screen leads with the mark, the question and the promises on a panel, the button still at the bottom. New strings: three count labels, "Filter" and "Filter: %1$s", the two group headings; `scan_checked` and `report_count_line` went unused and were removed. `ContrastTest` gains the pairs the new screens draw (the advice on a row, text, secondary text and the radio button on the lightest tile). Seen on the Oppo in light and dark: the checklist top, its rows, the filters open, every closed section, one open (other apps, with the tracker notice), a card with its bottom bar, Switch OS (chooser, summary, phone, rows), Progress, the scan-again dialog, a scan running and its result (451 points over 31 to do, the same as before the change). Not seen: 200% text (ColorOS refuses `settings put system font_scale` from adb), the idle and failed start screens (the phone holds a scan, and clearing it loses the history), a search with results.

- **2026-10-19 · Play Integrity alone no longer puts an app in "May stop you switching"; it has its own open section, and the setup chooser names each setup's systems.** The user asked why Brave, the default browser, was listed as an app that may stop a switch. Brave on the Oppo carries `com.google.android.play.core.integrity` (in its `split_chrome` APK) and no licence check (`CHECK_LICENSE` is not requested, no licensing classes), so it was there by the rule of 2026-10-13 that any app whose Play Integrity check may fail in a setup may block. That rule contradicted the verdict's own of 2026-09-30 (`GoogleUse.INTEGRITY` reaches a part, since a third of the Motorola's apps carry the library, among them apps known to run without Google), and a blocker list padded with browsers loses the user's trust in the rest. Moving those apps to "Parts may not work", closed, would hide a bank that refuses to start. So: "May stop you switching" holds the apps that may not work at all (`SetupApp.mayBlock`, the licence check today); "Checks the phone with Google (n)", open, right below it, holds the apps whose Play Integrity part may fail there and nothing worse (`checksPhoneHere`), with an intro that says banking apps and some games refuse to run when the check fails, other apps guard one feature with it, and Unhook cannot tell which from the code; the closed sections hold the rest. Must-have apps still count by either (`atRisk`), as decided on 2026-10-13, so a marked bank still reads "may stop you switching" at the top. The export splits the same way. On the Oppo (owner, release build) under microG: "May stop you switching" fell from 46 to 19, equal to "May not work: 19", and 27 apps, Brave first as the default browser, moved to the new section; light and dark. Earlier the same day, at the user's word that the chips did not show which OS goes with which filter: the setup chips became a headed radio group ("Which system?"), each row with the setup's systems (LineageOS; CalyxOS, /e/OS and LineageOS for microG; GrapheneOS), and the summary card dropped its systems line; seen on the Oppo in both themes. Tests: integrity apps in their section with default apps first, a licence check listed among the blockers only, an app whose Play Integrity works in a setup not in the section, a must-have counted, the export's line; putting Play Integrity back into `mayBlock` turned four red.

- **2026-10-19 · Every source exhausted.** Searched end to end on 2026-10-19: all 109 English pages of /e/OS' documentation (sitemap, device and build pages left out), the 66 pages of CalyxOS' documentation reachable from /docs and /features, the 66 pages of Calyx's help centre, iodéOS' 145 pages, LineageOS for microG and microg.org, GrapheneOS' usage guide, FAQ and full changelog, microG's whole wiki (cloned), microG's file tree on master (2026-09-29, v0.3.17) and the code of its Wallet, Pay, TapAndPay, Vision, ML Kit and Cronet modules, microG's issues searched by 39 Google app names and by each unknown use (keeping only those with a maintainer's comment), Google's Wallet help (US and UK) and GrapheneOS' forum. Rows written: under microG, ML Kit barcodes work (microG's ML Kit barcode scanner, 2023-12-24), ML Kit is "works in part" (face detection since 2025-04-16; no text, labels, language, smart reply, document scanner or subject segmentation), Vision finds faces as well as barcodes (the wiki's "only barcode scanning" is older than the code), Cronet works (built into microG's app since 2023-01-05); on sandboxed Play, Speech Services works, the app being asked for by GrapheneOS when an app needs it and made reachable to other apps (changelog 2022101200, 2024070201, 2024112700); Google Wallet does not work on sandboxed Play (Google's UK help: Wallet does not run on a phone with a custom ROM, and contactless payments need the original operating system); Google Pay inside apps on sandboxed Play does not work by users' reports on GrapheneOS' forum (Revolut asks for the card's security code, then fails; it worked in the browser; no staff post), the same standing as the Cast row. iodéOS' Android Auto page (works from iodéOS 6) agrees with the /e/OS row; microG issues 2831 and 3071 (YouTube stops after a minute, open) agree with /e/OS' YouTube page. Not used: microG issue 176/184 (Photos sync, maintainer 2016, hedged 2018), issue 580 and its duplicates (Cast "not working", 2022, older than the status page's "partial"), issue 1553 (Speech Services under microG, users only), CalyxOS' location page (Maps needs Location Accuracy, but says nothing of Maps working). Still unknown, with nothing found anywhere: Photos backup, AICore and Firebase-hosted models in both setups, Speech Services under microG; Gmail, Drive, Calendar, Keep, Contacts, Gboard and the other Google apps without a row. Seen on the Oppo (owner, release build, fresh scan) in light and dark, screen and text export alike: microG 19 may not work, 73 parts, 19 likely, 6 cannot tell (unchanged, as a failing part outranks an unknown one, and no app here has barcodes or Cronet alone; the 6 are five apps with renamed code and the gallery, on Photos backup); its parts show the new Pay, Vision and ML Kit lines, its Google apps Android Auto and YouTube in part, Wallet not, Maps and Photos working, 25 more. Sandboxed Play 0, 48, 28, 41 (all 41 for renamed code); its parts show the users' Pay report, its Google apps add Wallet "does not work" to Android Auto, Chrome, Google, Play Games, Play Store and Maps, 23 more. The YouTube note first read "On /e/OS it stops loading videos after about a minute, /e/OS reports, with no fix yet" and was reworded on the phone.

- **2026-10-19 · /e/OS' documentation, microG's maintainers and microG's code as sources.** Under microG: Google Pay in apps (the PAY use) is "does not work", from microG's code on master, read 2026-10-19: OwServiceImpl.isReadyToPay always answers that Google Pay is not available (last changed 2025-07-11, as the maintainer said on issue 1245 on 2020-11-27) and TapAndPayService answers that there is no Google Wallet, also to pushTokenize, which adds a card (last changed 2026-02-11); this was the microG half of the last unknown row that costs, the sandboxed Play half stays unknown. Android Auto moves from "does not work" (microG's status page) to "works in part": /e/OS has supported it since /e/OS 2.0 on Android 13, with Google, Maps and Speech Recognition & Synthesis installed and Android Auto shipped as a system stub, and microG's maintainer wrote on issue 897 (2023-12-26) that microG is somewhat compatible but Android Auto needs privileges a custom OS must grant. YouTube moves from "works" (microG's wiki, install after microG) to "works in part": /e/OS' troubleshooting page says the app stops loading videos after about a minute, with no fix yet; the wiki line is dropped as a source. Google Messages: RCS does not work yet; issue 2994 is open, the maintainer plans to test and merge a contribution (2026-08-01), no release up to v0.3.17 (2026-09-29) mentions RCS. Wear OS: microG's status page lists the Wearable API as not built (issue 2843, a bounty, is open). Looked at and not used: issue 184 (Photos backup, maintainer 2016 and 2018, inconclusive), issues 533 and 1799 (Gmail sign-in fixes, 2019 and 2022, say nothing of the app now), issue 1874 (Find My Device network, no maintainer word), /e/OS' Gmail page (Gmail data in /e/OS' own apps, not the Gmail app). The new rows pass the gates (format, Lint, unit tests) but were not seen on a phone: the user asked to skip the walk.

- **2026-10-19 · GrapheneOS' changelog as a source.** GrapheneOS' release notes (grapheneos.org/releases, read 2026-10-19) record each change to the sandboxed Google Play compatibility layer, so a line there is the project's own word. Used: the FIDO2 service fixed to work without Nearby devices (2022041900) and Google's credential service usable for passkeys (2025020200), which replace the forum guide of 2024-04-11 as the source of FIDO "works" on sandboxed Play; the Google Search app made to work as a regular sandboxed app (2022052500); Google Chrome installable from the Play Store (2022080900); a notice when Play services needs Nearby devices to connect to Wear OS (2023071100). Not used: Chromecast screen casting without audio (2023012500), which is mirroring, not Cast inside an app, so the Cast row keeps the OpenSongApp report; stubs against Find My Device crashes (2024101900), which say nothing about whether it works. No line names Google Pay or Wallet. Also sourced the same day, under microG: Maps works and Google Voice does not (CalyxOS' user guide, "CalyxOS Limitations"), Google Photos and Google Camera set up with all network access off in the Firewall app (same guide, "Google Camera"), YouTube runs when installed after microG (microG wiki, Helpful Information). Searched without result: /e/OS' microG page, CalyxOS' apps page, GrapheneOS' FAQ. The Oppo, owner: microG 5 sourced and 25 more, sandboxed Play 6 and 24 more, light and dark.

- **2026-10-19 · Google's own apps per setup, from sources only.** The report gains a closed section "Google's own apps (n)" for microG and sandboxed Play (not for no Play services, where there is nothing to look up): each Google app on the phone that a source names, with "Works", "Works in part" or "Does not work", the step it needs as a sentence, and the source among "Where this comes from"; then "n more of Google's apps: no source says how they do here". The count leaves out Play services and the Services Framework (what the setup replaces) and parts without a drawer icon, which first gave 52 on the Oppo against 30 now. Rows, in `assets/setups.json` under `apps`: sandboxed Play from GrapheneOS' usage guide read 2026-10-19 (Play Store, Play Games, Maps with the location-sharing permissions, Android Auto from GrapheneOS' App Store with its permissions, Messages with RCS known only in the main profile, Google's Phone suggested for visual voicemail, Pixel Camera on Pixels); microG from its status page (Android Auto: no support, maybe as a privileged system app), Calyx's banking page (Google Pay needs full Play services, read as Google Wallet, Pay's earlier name, and said so on the row) and CalyxOS' microG guide (Google Fi with a Google account in microG). Searched and found nothing usable: microG's Problem Apps page (last edited 2021, Hangouts only), GrapheneOS' FAQ, CalyxOS' app guide. Google Pay inside other apps stays unknown: Calyx's sentence is about the app. The Oppo, owner: microG 2 sourced (Android Auto, Wallet) and 28 more, sandboxed Play 4 (Android Auto, Play Games, Play Store, Maps) and 26 more, light and dark. The first build capitalised every note, turning "microG" into "MicroG"; notes are now written as sentences in the data and a test holds the form. Tests: the table's rows are sourced claims with notes where they fail, a setup's sources include its app rows', the report counts and skips as above, the export's line; each sabotaged and seen red.

- **2026-10-13 · Plexus' ratings carry no stated licence.** Techlore's Plexus site (plexus.techlore.tech) shows only "2026 © Techlore" and links an API and the GitHub repository; the repository's README says "This project is licensed under the terms of GPL v3.0 license" and of the data only that it is crowdsourced by the community. No data licence (ODbL, CC) or API terms were found. With the code's licence not covering a dataset, and Unhook not open source, the ratings are not bundled; the report ships on Unhook's own evidence, as `Planning.md` allows. Bundling or calling the API would need Techlore's written permission, an outward request that is the user's to make. Same day: GrapheneOS' usage guide mentions in-app purchases and licence checks under sandboxed Play but nothing on Google Pay, and search still finds only tap-to-pay reports, so Google Pay in apps stays unknown there.

- **2026-10-13 · Must-have apps lead the report, and its tabs keep whole names at large text.** A box "I can't do without this app" sits on the card of any app the report lists (enabled, uses Play services), under its Play services evidence, since that is what the report predicts from; the marks are a set of package names in their own preferences file (`must_have`), beside the cannot-disable marks, which share one `PackageMarks` interface and `PreferencesPackageMarks` class now. Each setup's summary card opens with the must-haves' line: it counts those that "may stop you switching" (may not work at all, or check the phone with Play Integrity where it does not fully work), not only "may not work", because a bank app that refuses to run counts as much and the line must agree with the section of that name; one app and none have sentences of their own ("Your must-have app may stop you switching."). Under the summary, "Your must-have apps (n)" lists them with their verdicts and parts and they are not listed again below, so "May stop you switching" fell from 42 to 41 with 9292 marked; the summary's counts stay over every app. With none marked the section says how to mark one. A mark on an app that leaves the report is kept but not shown. Motorola, dark: 9292 and E-Bike Battery Passport marked gave "1 of your 2" under microG and "None of your 2" under sandboxed Play, and survived a force-stop; the test marks were removed after. At 200% text the three tabs read "Checklis" and "Switch"; the row now scrolls when the widest name plus the tab's padding does not fit its share and stays fixed otherwise, and a card opened from the report says "Back to the report". Walked at 200% in dark: all three setups, every closed section open, a row's card.

- **2026-10-13 · The "Switch OS" report.** A third results tab beside Checklist and Progress, shown only when the support table loads. Three chips choose the setup (no Play services, microG, sandboxed Google Play; microG first). A summary card names the systems that use the setup and counts the enabled apps that use Play services by prediction ("Likely works" is the most it says). "May stop you switching" lists, open, the apps that may not work at all and those that use Play Integrity where it does not fully work, default apps first; the rest sit in closed sections titled as the rest ("Other apps where parts may not work"), so the counts above and the section counts are not read as a mismatch. The first build repeated each part's note on every row, which made 42 blocking rows a wall of text on the Motorola; a row now says "Parts to check:" with names only, and "What each part does here" (closed) says each part's note or "no source says how this works here" once. Under sandboxed Play 38 of 115 apps came out "cannot tell" against 7 in the dry run of 2026-10-12, which had left out the rule that an app with renamed or unread Google code is "cannot tell" when nothing known fails; the rule stands (it is the verdict's own), and such a row now says "Every part Unhook recognised works here, but some of the app's Google code is renamed or could not be read". Sources close the tab with their pages and the day read in the phone's date format. Motorola, 115 enabled apps: no Play services 14 / 88 / 13 / 0 (may not work, parts, likely works, cannot tell), microG 14 / 73 / 25 / 3, sandboxed Play 0 / 35 / 42 / 38. Rows open the app's card and Back returns to the row. Seen in dark at 100% only: Bedtime mode held the phone dark after 22:00. Five tests for the report; removing the Play Integrity rule from "may block" turned one red.

- **2026-10-12 · Four unknown rows sourced; Google Pay in apps stays unknown.** Licence checks under microG: PARTLY, from a microG member in issue 2495 ("already support license verification", "may not work with all apps", microG Companion "must be enabled in microG settings"); with its whole-app reach that makes the 14 Motorola apps that check their licence "may not work" under microG. Purchases under microG: PARTLY, from a contributor in the same open issue ("doesn't work with the in-app purchase ordered not in the current device"). FIDO on sandboxed Play: WORKS, from a user's guide on the GrapheneOS forum (2024-04-11) that signs in with passkeys in Vanadium and in apps; registering on the phone fails there as on stock Pixel OS, so it is not a difference. A forum summary that said passkeys fail in apps other than browsers came up in search, but its thread and its gist are gone (404), so it was not used. Cast on sandboxed Play: PARTLY, from a user's report in the OpenSongApp group (2026-06-28): YouTube casts, that app finds no device. Google Pay stays UNKNOWN: what search found (Wallet refuses tap-to-pay on GrapheneOS as uncertified) is about paying at a till, while Unhook's Pay use is the in-app Google Pay API. Sources from users are named as such in the file. Motorola dry run after: microG 14 may not work, 84 parts, 35 no sign, none cannot tell; sandboxed Play 86 no sign, 40 parts, 7 cannot tell (all Pay).

- **2026-10-12 · The phase 2 support table: per use and setup, only what a source says.** `assets/setups.json` holds a row for every `GoogleUse` that can fail, for microG and sandboxed Google Play; without Play services the existing verdict answers, so that setup has no rows. Sources read the same day: microG's wiki "Implementation status" (push and fused location full; account sign-in, Cast, Games and Vision partial, Vision only barcodes; Maps through Mapbox mostly, with minor glitches; FIDO mostly, security keys over USB or NFC only; Play Integrity "mostly") and GrapheneOS' usage guide (the vast majority of Play services works including dynamically loaded modules, which covers Maps, ML Kit, Mobile Vision and Cronet from Play services; push with a battery exception; Play Store purchases, licence checks and Games; location rerouted to the OS; and it passes basic integrity but is not certified, so apps that insist may refuse). Anything neither page names is `UNKNOWN` with source "none", and `Setups.predict` turns an app with such a use into "cannot tell" for that setup, unless a failing whole-app use already says "may not work"; an unknown whole-app use beside a failing part stays "cannot tell" rather than "parts". Dry run on the Motorola's 133 Play services apps: microG 35 likely work, 76 may lose a part, 22 cannot tell; sandboxed Play 69, 34, 30. The unknowns that cost most: FIDO on sandboxed Play (23 apps), purchases (18) and licence checks (14) on microG, Pay (9) and Cast (6) on sandboxed Play. Ten tests; removing one row turned two red.

- **2026-10-12 · Phase 2 is specified, and phases no longer wait for real users.** Asked which roadmap feature is worth most, the "Ready to switch OS?" report was recommended: it answers the question that follows de-Googling the apps, most of it already exists in the Play services verdict (each `GoogleUse` with its evidence), and it keeps every promise (offline, no new permission). The user asked for its spec and dropped the roadmap's rule that a phase ships only once the one before has real users. The spec in `Planning.md` predicts per setup rather than per OS (no Play services, microG, sandboxed Google Play), since how Google is replaced decides, not the OS's name; it rests on a reviewed `assets/setups.json` where every claim has a source and a date and an unsourced cell is "unknown", so an app is "cannot tell" there rather than guessed; it leads with apps that may block a switch (may not work, or Play Integrity), lets the user mark must-have apps, and says whether this phone can run GrapheneOS or CalyxOS from bundled device lists. Plexus is optional, behind a licence check. Installing an OS and any "will work" verdict are out of scope.

- **2026-10-12 · Renamed code is not judged by the text it contains.** The Oppo's OplusExSystemService carries Play services code under renamed classes, so the verdict cannot match it and says "cannot tell"; the only Google text left in it names the advertising ID, which would have made it "no sign". The user chose to keep "cannot tell": a string in the code proves it is there, not that the code uses it, every finding must rest on evidence that holds, and the rule would serve one system app on one phone. "Cannot tell" is the true statement.

- **2026-10-12 · ML Kit's speech recognition and Firebase-hosted models are known: both parts.** With the user's go-ahead to download from Google's Maven. `genai-speech-recognition` 1.0.0-alpha1 (packages `mlkit_genai_speech`) asks for `INTERNET` and queries `com.google.android.tts`, but its only network code is a gRPC binder channel to a `GoogleAsrService` in that app, checked with `GoogleSignatureVerifier`; no address of its own. So it is a new use, `SPEECH_SERVICES`, a part: "Can recognise speech with Google's ML Kit through Google's Speech Services app; that may not work", naming the app as AICore and Photos backup do. `linkfirebase` 17.0.0 (`mlkit_linkfirebase`) downloads from `mlkit.googleapis.com/v1beta1/projects/%s/models/%s/versions/active` itself, but first takes `FirebaseInstanceId.getToken(senderId, "*")` and refuses without it ("Firebase instance token is null. Cannot retrieve model info."); `firebase-iid` 20.1.5 gets that token from Play services (`com.google.iid.TOKEN_REQUEST`, "Google Play services missing or without correct permission"). So `FIREBASE_MODEL`, a part: "Can download a model from Google's Firebase with Google's ML Kit, which needs Google Play services for that; the download may not work". On the Motorola: WhatsApp and X show speech recognition; no verdict changed (14, 102 and 17 of 133, 378 points over 164 items); WhatsApp's card seen in both themes. Two tests changed; removing both mappings turned three red. The ML Kit verdict now has no unknown parts left. The user kept both sentences as written the same day.

- **2026-10-12 · The user's answers of 2026-10-12: not open source yet, the two ML Kit sentences kept, the ColorOS hedge kept, and certificates for Pixel-only apps taken from APKMirror, marked as such.** Open source stays undecided for now ("not yet"), so the repository stays private and the F-Droid and IzzyOnDroid releases and the published tracker file wait. The sentences of 2026-10-11 ("Translates, finds addresses and dates in text, or reads handwriting with Google's ML Kit, ..." and "Can use Google's on-device AI (Gemini Nano) through Android AICore; that may not work") stay as written. Disable keeps "if this phone allows it" on every phone, ColorOS included; the user can still tick "Can't change on this phone". For Google apps that only Pixels carry, of waiting for a Pixel, flagging `com.google.*` apps with an unknown certificate, or taking certificates from a mirror marked as such, the user chose the mirror. `GoogleCertificate` gained `mirror` (the site's name; null when read on a phone) and `subject` became optional, since a mirror's page shows only the digest; the card says "Signed with a certificate Google signs its apps with, as APKMirror lists it for this app; Unhook has not yet read it on a phone" and the export adds ", as APKMirror lists it; not yet read on a phone". Six entries, each read from the "APK certificate fingerprints" on APKMirror's download page for the package named (no APK downloaded): Recorder (`com.google.android.apps.recorder`, 26ec42c1...), Pixel Studio (`...pixel.creativeassistant`, f53ab353...), Pixel Screenshots (`...pixel.psi`, d439bedf...), the Data restore tool (`...pixelmigrate`, afee62fb...), Pixel Weather (`...apps.weather`, 7751c458...) and Now Playing (`com.google.intelligence.sense`, 2f1d55bb...). Pixel Camera turned out to be signed with the main Google certificate already listed. Left out: Pixel Launcher, whose every release carries two certificates (a86bdb05..., 4b4d9abd...), which looks like the Pixels' per-device platform keys; listing a platform key would mark every system app on a Pixel as Google's. My Pixel (`com.google.android.apps.tips`) and other split bundles show no fingerprint; APKMirror's search by digest started a bot check, so the reading stopped there. One test added (the export line), seen red with the marking removed. The card's line was not seen on a phone: no phone at hand carries these apps.

- **2026-10-11 · The verdict knows the rest of ML Kit: what downloads its own models, what carries them, and what runs through AICore.** The open end of 2026-10-01 ("whether their model download needs Play services was not established") was settled from the libraries on Google's Maven rather than waiting for a phone. `translate` 17.0.3, `entity-extraction` 16.0.0-beta6 and `digital-ink-recognition` 19.0.0 (with `digital-ink-common`) each ask for `INTERNET`, bring OkHttp, and carry their own download addresses (`dl.google.com/translate/offline/...`, `www.gstatic.com/android/text_classifier/...`, and `dl.google.com/handwriting/models/...` in digital ink's `assets/manifest.json`); their only touch of Play services' module loader is `DynamiteModule.getRemoteVersion` in the logging class every ML Kit library has. So they are a new use, `ML_KIT_DOWNLOADS`, reach nothing: "Translates, finds addresses and dates in text, or reads handwriting with Google's ML Kit, which downloads its models from Google's servers itself; works without Google Play services". It does not say "works without Google", since the models come from Google's servers. `image-labeling-automl` 16.2.1 (TensorFlow Lite inside) and `object-detection-custom` 17.0.2 run a model the app gives them, so they join the bundled parts (`ML_KIT_BUNDLED`); a model fetched from Firebase comes through `linkfirebase` (`mlkit_linkfirebase`, which brings `firebase-iid`), left unknown. ML Kit's generative AI (`genai-prompt`, `-summarization`, `-proofreading`, `-rewriting`, `-image-description`, packages `mlkit_genai_*`) binds to `com.google.android.aicore`'s service and carries no model: a new use `AI_CORE`, a part, "Can use Google's on-device AI (Gemini Nano) through Android AICore; that may not work", naming the app it talks to as Photos backup does; `mlkit_genai_common` is known without a use. `genai-speech-recognition` (an alpha that queries Google's text-to-speech app) stays unknown. On the Motorola: Bluesky and the two Moto AI apps show translation, Brave, WhatsApp and the disabled Weather app the AICore part; none changed verdict (each had a part already), the counts stayed 14, 102 and 17 of 133, and the score added up (378 over 164 items). WhatsApp's card was seen in dark; light could not be shown, because the phone's Bedtime mode forced dark at 01:20 and its setting was left alone. The Oppo holds the signed release build in its Test profile, so a debug build could not go on without removing it. Three tests added; removing one rule of each kind turned each red.

- **2026-10-02 · The user's review of the cards: one row label, platform lines only where they tell something, the long tail of an effort said, and every card readable in a file.** From the user's notes of 2026-10-02. Every checklist row with advice now says "What to do" (the user chose one label over "How to switch", "What you lose" and "Why", which read as different kinds of card); a row without advice still says "What was found". `phoneOnly` on nine swaps whose job belongs to the phone (Gboard, Messages, Phone, Authenticator, Play Store, Calculator, Clock, Files, Lens) leaves "Only on Android." off their cards; "Also on" still shows. `effortNote` says what takes longer than the band: Gmail ("Changing your address at the accounts that use it takes weeks", and its step no longer says "not an hour") and the Play Store (checking each app you rely on, with the list in the results). Texts changed after checking: NewPipe and LibreTube pick nothing for you from what you watch (no account; YouTube dropped its trending page on 2025-07-21, so the claim names subscriptions, searches and related videos only); Collabora Office has no sync of its own (its page says "no external storage needed"); Lens says what nothing replaces (searching the web with a picture, recognising plants, products and places), Binary Eye reads codes only, and Offline Translator joins as a third alternative for the text in a picture (its F-Droid page lists the image overlay; whether it translates live through the camera was not sourced, so the card does not say). `scripts/build-cards.mjs` writes `docs/cards.md`, every card's text with names, because the app shows only the cards for apps on the phone at hand; `--check` in the hook and CI keeps it from going stale. Google One's card was raised and left for later at the user's word. The user accepted the new texts the same day, and Collabora Office's site link moved to collaboraonline.com, where collaboraoffice.com now redirects (its F-Droid repository address still answers at the old host, so the step keeps it). Later the same day the user did not like "What to do" either, and chose no label: a row is an outlined card that opens on a tap (TalkBack calls it a button), and nothing more says so.

- **2026-10-01 · Each alternative carries where else it runs and what it does not do.** The user
  asked whether the alternatives are mobile only and whether they do everything the Google app
  does. `Alternative` gained `platforms` (required in the data file: an empty list is the claim
  "only on Android") and an optional `missing`; the card shows "What it does not do:" and "Only
  on Android." or "Also on: ...". The gaps rest on the projects' own pages (Tuta has no IMAP;
  Proton Mail's Bridge, and its computer app after a 14-day trial, need a paid plan; Standard
  Notes is plain text on the free plan; Ente's free plan is 10 GB) or on manifests (HeliBoard and
  FlorisBoard request no microphone, nor does Offline Translator 0.8.5 on the Oppo). Left out on
  purpose: Proton Drive on Linux (a command-line tool only), Thunderbird on iPhone (in testing),
  and any gap nobody could source.

- **2026-10-01 · The last scan is kept on the phone, and the app reopens on it.** The user found
  that leaving the app lost the results: the scan lived only in the ViewModel, so Android stopping
  the app in the background (ColorOS does it quickly) or Back from the results meant a new scan,
  32 seconds on the Motorola. Of keeping the last result or scanning again on every reopen, the
  user chose keeping it. What is kept is the list of `InstalledApp` the scan read, with when, as
  `files/last-scan.json` (`FileLastScanStore`, written beside and renamed over, about 160 KB for
  313 apps); on opening it is sorted and scored again with the data the build carries, and its
  history read from the database without recording a scan (`ProgressTracker.read`). The score card
  then says which scan it is from and to scan again for changes. A file that cannot be read opens
  on the start screen; one that cannot be saved costs nothing but this. Like the rest of the app's
  data it never leaves the phone (no network permission, backups off). Amends the scan decision of
  2026-09-30, "nothing has to survive the app closing". Seen on the Oppo's Test profile: scan,
  force-stop, reopen in under 2 seconds on the same 140 points, light and dark.

- **2026-10-01 · Google apps without a drawer icon are "Background Google parts", and the user can
  mark an app this phone will not let them disable.** The user asked whether system apps should be
  separated; not by "preinstalled", since nearly every Google app is (Gboard, Chrome, Maps
  included) and Disable worked for all 25 on the Motorola. What a user cannot act on is a part
  they never open, or an app Settings will not disable. The first is checkable:
  `InstalledApp.hasLauncherIcon`, from one launcher query, matched `cmd package query-activities`
  on the Oppo. A Google app without one moves to a closed section, except core services and
  default apps (a keyboard has no drawer icon on many phones); on the Oppo the list goes from 29
  to 12 with 17 parts. The second is not checkable (Android does not say whether Disable is
  greyed out), so a card whose way out is Disable has a box, ticked by hand like the account step
  and kept in preferences (`PreferencesCannotDisableStore`); a ticked app moves to "Can't change
  on this phone" and the score card says how many points those apps hold. Every app keeps its
  points; the score and the export are unchanged. `checklist/Groups.kt` (`GroupsTest`) and
  `ScanViewModelTest`, sabotage-checked; checked on the Oppo in both themes (tick, restart,
  untick).

- **2026-10-01 · The checklist has a search field and five filters (All, Swap, Disable, Trackers,
  Needs Google Play).** Asked for by the user after the Evidence tab went, and it brings back what
  that tab's sections gave: every app with trackers, or every app that needs Google Play, at once.
  One filter at a time, as chips that wrap; a name matches ignoring case and accents, a package
  name only when what is typed has a dot ("goo" found 28 of 29 Google apps by package name on the
  Oppo before that rule). While a search or filter is on, the score, the account step and the
  notes step aside and the matches show open under their headings; disabled apps, replacements
  and done items are matched by name, without a filter. Rules in `checklist/Search.kt`
  (`SearchTest`, both rules sabotage-checked). Checked on the Oppo in both themes: typing, a
  filter, no matches, a card and Back with the filter kept.
  Later the same day the user asked for a sixth, "Uses the internet": apps whose manifest asks for
  `INTERNET`, the ones that can send what they collect. An app sharing its user id is left out,
  since its manifest alone cannot say. On the Oppo it kept 35 of the 39 items, as the raw package
  data does.

- **2026-10-01 · Each app's evidence is on its card; the Evidence tab is gone.** Amends the
  three tabs decided the same morning. The user, looking at the app as a user would, asked whether
  the evidence belonged with the app on the checklist rather than on a tab of its own, and chose
  it. The tab sorted findings by how Unhook found them (Google apps, Play services, trackers,
  replacements), so the answer to "why is this app on the list?" sat apart from the app, and its
  rows ran the plain sentence and the identifiers together. Now every checklist row opens a card,
  other companies' apps included (`cardFor` looks in both lists; a card carries the Play services
  finding and the tracker matches beside the certificate). Each finding is a sentence with its
  permission, manifest entry, class or certificate on lines of its own in a small fixed-width face
  (`Finding` in `ui/Evidence.kt`). What only the tab showed moved to the end of the checklist:
  disabled Google apps and replacements in closed sections, and the notes under "About this scan".
  The Exodus notice now sits wherever tracker names are shown: above the other apps' rows and on a
  card with trackers. A Google app never has Play services or tracker findings (the classifier
  stops at its certificate), so its card shows only the certificate and facts. Lost: browsing all
  apps with trackers at once; the export still lists every section. Checked on the Oppo in both
  themes (other apps' rows and a card, a disabled app, About this scan) and on the Motorola (the
  replacements section, MicroG RE).

- **2026-10-01 · The app draws in its own green, and the start screen explains it before the scan.**
  Asked for better usability and look. The schemes were Material's baseline purple, which matched
  nothing the app is; they are now a green family around the launcher tile (#1B4332 is the dark
  theme's primary container), hand-picked rather than generated, still without dynamic colour so
  `ContrastTest` can hold them to WCAG 2.2 AA. The start screen shows the mark, a question as its
  heading, what the scan finds and the three promises (offline, changes nothing, evidence for
  every finding), with the button at the bottom of the screen. A checklist row puts its points in
  a badge beside the name and the reason under it, without the arrow that only repeated the row's
  last line; the score card says how the score moved since the previous scan. Checked on the Oppo
  in light and dark: start, running, results, a card, Progress.

- **2026-10-01 · The verdict knows FIDO, the rest of ML Kit and Google Photos' backup kit.** Three
  uses were added, each with its own sentence on the screen and in the export. FIDO
  (`play-services-fido`, packages `gms.fido` and `internal.fido`): passkeys and security keys
  through Play services, a part. ML Kit other than barcodes, part by part, from the libraries on
  Google's Maven: each part comes in a Play services form (`internal.mlkit_vision_face`, `_label`,
  `_label_custom`, `_text_common`, `mlkit_language_id`, `mlkit_smart_reply`, and the document
  scanner and subject segmentation, which exist only in that form) and a bundled one
  (`..._bundled`, and for text the module descriptor `dynamite.descriptors...mlkit.dynamite.text`,
  as the bundled text libraries bring the Play services form along, like barcodes do; so do faces).
  A part with its bundled form is "ML Kit, which it carries itself" and needs nothing; one with only
  the Play services form is a part that may not work; each part is judged on its own, so bundled
  faces do not hide labels from Play services. The common packages of labels, custom labels, pose,
  language ID, smart reply and `mlkit_vision_internal_vkp` come with both forms and are known
  without a use. Left unknown, so "cannot tell": translation, entity extraction, digital ink and
  the AutoML and custom object models, because whether their model download needs Play services
  was not established. Photos backup: the Oppo's gallery (`com.coloros.gallery3d`, its
  `cloudsyncpage` split) carries `com.google.android.libraries.photos.sdk.backup` with
  `internal.photos_backup` (version 1.1.0-eap08, not on Maven), which binds to the Google Photos
  app's `PhotosSdkBackupApiService`: the gallery's switch for backup to Google Photos. A part, and
  the sentence names the Google Photos app rather than Play services, since that is what it talks
  to. On the Oppo only the gallery changed, from "cannot tell" to "parts may not work" (verdicts
  1, 7, 1 no sign, 1 cannot tell); the score stayed 140. Seen in both themes. Six new test cases;
  five sabotaged rules each turned one red. Not changed: OplusExSystemService's renamed code stays
  "cannot tell" by the rule for renamed code, although its strings name only the advertising ID
  service (`ads.identifier.service.START`) besides the base library; reading strings to judge
  renamed code would be a new rule, for the user to decide.

- **2026-10-01 · A finished scan is shown in three tabs, and its long sections start closed.** Asked
  to improve the app's usability, Claude found the results to be one list about 105 screens long
  on the Motorola, with the score history and the export between the score and the checklist. Now
  an app bar carries "Scan again", and three tabs split the result: Checklist (the score in a card,
  the checklist as tappable cards, the account step, other companies' apps, done items), Evidence
  (Google apps, Play services, trackers, replacements, each a section that opens and closes and
  starts closed, then the notes) and Progress (the score over time, then the export). A section's
  heading says "Show" or "Hide" in words; the arrow beside it only repeats that. The account step
  became a checkbox with its label, the state still said in words under it. The card has an app
  bar with a back arrow (described as "Back to the checklist") and numbered steps. Still no
  navigation library: the tab and the open sections are saved state in `ScanScreen`, one bit per
  section. Three icons are drawn from Material's path data in `ui/Icons.kt` rather than taken from
  an icon library, which would be a new dependency. `ContrastTest` gained the new colour pairs
  (secondary text, filled cards, the checkbox, tabs, step numbers) and was seen failing on a faint
  pair. Walked on the Oppo in both themes: idle, running, all three tabs, a section opened, the
  checkbox ticked and unticked, the Gboard card and back to the same row; the score (140) is
  unchanged. Not yet seen on the Motorola.

- **2026-09-30 · A Google app weighs 6 points for what it holds, not for having a swap.** The 33
  cards of the same day gave Calculator, Clock, Files by Google, Translate and Remote Desktop a
  swap, and with it the 6 points meant for "the ones that hold mail, photos, places and so on":
  the Motorola went from 403 to 410 while Calculator weighed as much as Gmail. The user chose to
  tie the weight to what the app holds. A swap entry now carries `holdsData`, set on the 12 whose
  reviewed why says the data is kept in the Google account (Chrome, YouTube, Maps, Contacts,
  Authenticator, Gmail, Calendar, Keep, Photos, Drive, Docs, Sheets); only those weigh 6, and any
  other swap weighs 3 like any other Google app. `ReplacementsTest` holds the flag to a swap whose
  why names the Google account. Gboard, Messages and Phone also drop to 3 when they are not the
  default app (as the default they weigh 10 or 8, unchanged); the Play Store stays a core service
  at 8. The reason reads "a Google app that keeps your data in your Google account" on the
  screen and in the export. **This amends the scoring decision below.** Planning.md's scoring
  line says the same.

- **2026-09-30 · The user read and chose the wording Claude had shipped unread that day.** For
  each, Claude offered the current text and one or two drafts. Chosen: the note on hidden apps
  ("This phone hides 2 apps from other apps: …. Unhook found them anyway and checked them like
  the rest."); renamed code ("Contains Google Play services code under changed names, so what it
  does cannot be read"); the app set ID ("a number Google uses to link one company's apps on a
  phone"); a replacement under its own name ("Delivers push messages to other apps, as only
  Google Play services and replacements such as microG do"); ML Kit ("which it carries itself;
  works without Google" and "which it gets through Google Play services; scanning may not
  work"); Mobile Vision ("Scans barcodes, text or faces through Google Play services"); Cronet
  ("Gets its internet connection code (Cronet) from Google Play services; going online may not
  work" and "Uses Google Play services' internet connection code (Cronet) when it can, and its own
  otherwise; works without Google"); the section heading "Apps that need Google Play"; the other
  apps' intro, shorter. Kept: the reason "relies on the Play Store", and its weight of 1 point.
  The screen and the export changed together; seen on the Oppo in both themes.

- **2026-09-30 · Plainer wording for three verdict sentences, chosen by the user.** The three
  that were accepted "for now" when the verdict was built. Claude drafted a plainer version of
  each beside the current one, and the user chose all three drafts: Play Integrity is "Checks
  with Google that the phone and the app have not been changed (Play Integrity); features that
  rely on this check may not work"; Google sign-in is "Lets you sign in with your Google account;
  that sign-in may not work"; the verdict once called "Unhook cannot tell what it needs Google
  for" is "Uses Google Play services for something Unhook does not recognise". The rule behind
  each is unchanged. The screen's strings and the export's own wording changed together; seen on
  the Oppo in both themes (the verdict line; the other two show on the Motorola only).

- **2026-09-30 · Replacements under a name of their own, and the last unknown parts on the
  Motorola.** Three open ends of the verdict, taken together. ReVanced's GmsCore
  (`app.revanced.android.gms`) was listed as an app that uses Play services, with 4 points for
  "trackers": it is microG under a name of its own, so its code is Play services' API from the
  inside. What sets it apart, read from `dumpsys package` on both phones: it declares a permission
  ending in `.c2dm.permission.SEND`, the one push messages are sent to other apps with. The only
  packages on the two phones that declare one are Google's Play services (or its Services
  Framework), ReVanced's GmsCore and Vanced microG (`com.mgoogle.android.gms`, in the Oppo's
  owner profile); apps that get push messages ask for Google's permission and declare none. Such
  an app is now a replacement, like microG under Google's package names, with that permission as
  its evidence. The last unknown parts on the Motorola, each checked against Google's Maven
  repository: `gms.net` is `play-services-cronet`, which loads Cronet from Play services (its
  dynamite module); Cronet's own providers (`org.chromium.net.impl.JavaCronetProvider` and
  `NativeCronetProvider`, in `org.chromium.net:cronet`, which newer releases always bring along)
  are what it falls back on, so NETWORK is a part only without them, and NETWORK_OWN is said only
  beside it. `gms.auth` classes such as `AccountChangeEvent` and `GoogleAuthUtil` are
  `play-services-auth-base`, tokens for the phone's Google accounts, which of Google's common
  libraries only the sign-in one brings along: counted as SIGN_IN, by whole class name so the SMS
  code retriever under `auth.api.phone` is not caught. Clearcut (`play-services-clearcut`) is
  Google's own logging: measurement. A whole class name is now allowed as a mark (its last part
  capitalised); the test that keeps marks inside one package says so. New wording, written by
  Claude and not yet read by the user: the replacement's evidence line and the two Cronet lines.
  On the Motorola: 403 points over 165 items (407 over 166 before), 132 apps in the section
  (14 may not work, 101 parts, 17 no sign, none cannot tell), GmsCore under replacements, no
  unknown part left; Setup to parts (account tokens), Live lock screen to no sign (its own
  Cronet). The Oppo unchanged (148). Both themes looked at.

- **2026-09-30 · ML Kit and Mobile Vision in the Play services verdict.** The most common
  unknown parts on the Motorola. What each library brings was read from Google's Maven
  repository (the POM files and the classes in the AARs), not guessed. `com.google.mlkit:
  barcode-scanning` 17.3.0, the bundled one, is 9.9 MB with the model and native code, and its
  classes are in `gms.internal.mlkit_vision_barcode_bundled`; it depends on
  `play-services-mlkit-barcode-scanning` 18.3.1, the one whose model "is dynamically downloaded
  via Google Play Services" (Google's barcode scanning page), with its classes in
  `gms.internal.mlkit_vision_barcode`. So an app with the bundled library carries both, and only
  the bundled package can decide: `BARCODES_BUNDLED` (reach nothing) removes `BARCODES` (a part)
  from the same app. ML Kit's base (`mlkit_common`, `mlkit_vision_common`, from
  `com.google.mlkit:common` and `vision-common`) is known and moves nothing. Mobile Vision
  (`play-services-vision`, 95 KB, no model; `vision-common` names the Play services module
  `com.google.android.gms.vision.dynamite`) loads its detectors from Play services, so any class
  in `gms.vision` or `gms.internal.vision` is `VISION`, a part. Other ML Kit parts (face, text,
  labeling) are not marked yet: no phone showed them. Three sentences, written by Claude and not
  yet read by the user. On the Motorola: 133 apps, 14 may not work, 101 parts, 16 no sign, 2
  cannot tell (Motorola Camera and Orbot to "no sign", Anderzorg to parts); no app shows both
  barcode lines; no unknown ML Kit part left; points unchanged at 407; both themes looked at.

- **2026-09-30 · Apps that rely on the Play Store alone are listed, and weigh 1 point.** An open
  end of the verdict: an app entered the section only if it declared or contained Play services,
  so one that uses only the Play Store was missed, although a Play Store licence check is the one
  use that makes "may not work". On the Motorola the raw data showed one such app among other
  companies' apps, the Pydroid repository plugin (`com.android.vending.CHECK_LICENSE` and the
  licensing library's classes, nothing of Play services); the Oppo had none. Now three uses are
  marked as the Play Store's (`GoogleUse.playStore`: the licence check, Play Integrity and
  purchases), and an app with any of them is listed even without Play services. Other uses do
  not list an app on their own: the advertising ID permission alone says nothing about either.
  Such an app also goes on the checklist of other apps, like every app in the section, at 1
  point with the reason "relies on the Play Store" (`Reason.PLAY_STORE_ONLY`), the weight of an
  app with Play services alone; this amends the scoring decided the same day, and the user may
  set it otherwise. Claude chose this so the section and the checklist keep listing the same
  apps and the export (which lists the checklist) shows it too. Visible wording changed with it,
  written by Claude and not yet read by the user: the section is "Apps that use Google Play
  services or the Play Store", the other apps' intro names the Play Store, and the reason reads
  "relies on the Play Store". On the Motorola: 542 apps, 407 points over 166 items (was 406 over
  165), 133 apps in the section (14 may not work, 100 parts, 14 no sign, 5 cannot tell), the
  plugin at "may not work" with its permission and class; both themes looked at.

- **2026-09-30 · The app set ID is a use of its own that the app does not need to work.** The
  user asked for it to be taught to the verdict, the one unknown part the Oppo showed that could
  be settled on that phone. The app set ID is a number Play services gives all the apps of one
  company on a phone, for their analytics and fraud checks; Google's ads and measurement
  libraries bring it along. It gets its own `GoogleUse.APP_SET_ID` with reach "nothing", marked
  by classes under `com.google.android.gms.appset.` and `.internal.appset.`, and a sentence of its
  own rather than being counted as ads: the ads sentence speaks of ads and the advertising ID, and
  an app can hold the app set ID without either. The sentence was written by Claude and is not
  yet read by the user: "Can read the app set ID, which Google gives all the apps of one company
  on a phone; not something the app needs to work". On the Oppo Lock Screen Magazine went from
  "cannot tell" to "no sign" (its ads, measurement and app set ID all need nothing), and Phone
  Manager and My Files show the line beside their other uses; 10 apps: 1 may not work, 6 parts,
  1 no sign, 2 cannot tell. Points unchanged at 148, both themes looked at. Not run on the
  Motorola, where apps with ads were at "cannot tell" for the same reason and may move.

- **2026-09-30 · In the Play services verdict, renamed code is said once, and a part and its
  `internal` package are one part.** Two things the run on the Oppo showed. OplusExSystemService
  got three "a part of Google Play services that Unhook does not know" lines, for
  `com.google.android.gms.a.a.a$a`, `gms.b.a` and `gms.c.a.a`: packages a build tool shortened,
  not parts. Lock Screen Magazine got the same line twice for app set ID, once for `gms.appset`
  and once for `gms.internal.appset`. Now a package under `com.google.android.gms` (or under its
  `internal`) with a name of one or two letters counts as renamed, and all renamed packages in an
  app are one entry with its first class; the shortest names Google gives a part have three
  letters (`ads`, `gcm`, `iid`, `pay`). The part of a class under `internal` is the name after
  it, so it falls together with the part itself. The verdict does not change: renamed code still
  means "cannot tell", as an unknown part does. Renamed code has its own evidence sentence on the
  screen and in the export, written by Claude and not yet read by the user: "Some of its Google
  Play services code has been renamed, so Unhook cannot tell what it is for (class ...)". On the
  Oppo the results differ from the scan before in these lines only: still 10 apps (1, 6 and 3)
  and 148 points. Both themes looked at. Not run on the Motorola.

- **2026-09-30 · Apps a phone leaves out of its list of installed apps are found by their app
  ID.** Found while running the Play services verdict on the Oppo (ColorOS 11): `pm list packages`
  gave 306 packages for the user, the scan said 304. `getInstalledPackages` and
  `getInstalledApplications` both leave out `com.coloros.phonemanager` (Phone Manager) and
  `com.coloros.safecenter` (Security Centre), while `getPackageInfo` by name answers for both in
  full. Phone Manager is the one app on that phone that asks for
  `com.android.vending.CHECK_LICENSE`, so the one "may not work" verdict was missing, along with
  its two trackers. Three ways of finding them were tried on the phone: a launcher or `MAIN`
  intent query (finds both here, but only apps with such an activity), a list of known package
  names (needs upkeep per maker), and `getPackagesForUid` for every id a package of this user can
  have (1000 to 19999 above the user's base), which finds every package whatever it declares. The
  last one is built (`packagesLeftOut` in `InstalledApp.kt`, called from `PackageSource.kt`). It
  took 2.2 s one id at a time on the Oppo, so the ids are shared over the scan's thread pool. Only
  this user's ids are asked for: the first user's ids also answer on that phone, and those are
  someone else's apps. It also returns Chrome's Trichrome library, a static shared library with
  an id of its own; Android gives no application for that name, so it is passed over, and the
  count then equals `pm list packages`. The screen and the export name the apps that were left
  out, in a note at the end. On the Oppo after the change: 306 apps, 148 points (Phone Manager 4,
  for two trackers), 10 apps that use Play services (1 may not work, 6 parts, 3 cannot tell), 4
  apps with trackers, both themes looked at. Not yet run on the Motorola, where Android 16 may
  answer differently.

- **2026-09-30 · The Play services verdict per app: what an app contains decides, and every
  answer is a "may".** The last MVP feature. The rule and its wording were drafted by Claude in
  the session that built it; the user then read all of it (the four verdicts, the section intro,
  the twelve use sentences, the changed intro of the other apps and the changed sentence on the
  Play services card) and accepted it "for now". Three sentences were named as the least sure and
  may be reworded: Play Integrity's "what it guards that way may not work", "Contains signing in
  with a Google account", and "Unhook cannot tell what it needs Google for". The spec
  asked for "will break", "partly" and "fine". A scan reads what an app contains and never runs
  it, so "will break" and "fine" are claims it cannot show; the four answers are "May not work
  without Google", "Parts may not work without Google", "No sign that it needs Google to work"
  and "Unhook cannot tell what it needs Google for", and `Planning.md` is corrected to match.
  "Without Google" means Play services and the Play Store gone or disabled. What an app uses
  Google for is read from three places (`scan/GoogleUses.kt`): the permissions its manifest asks
  for (already read for the internet line, so no new flag), the names of its manifest entries, and
  the start of the class names its code defines, in the DEX pass the tracker scan already makes.
  Twelve uses, each a sentence on the screen with the mark that shows it: a Play Store licence
  check (`com.android.vending.CHECK_LICENSE`, Play's `com.pairip.licensecheck` classes, the
  licensing library), Play Integrity, push messages, maps, Google sign-in, location, Play Store
  purchases, Google Pay and Wallet, Cast, Play Games, ads and the advertising ID, and measurement.
  Only the licence check makes "may not work": such an app asks the Play Store at start whether
  it was installed there. The rest are "parts", except ads and measurement, which nobody misses.
  "No sign" is said only when all of the app's code was read, Play services was seen in it, and
  every part of Play services in it is on the list; a part that is not on the list, code that
  could not be read, or a declared version with no Play services class in the code (renamed code)
  gives "cannot tell", with the unknown classes as its evidence. The list was tuned on the
  Motorola, from a temporary log of every part of Play services in 304 apps' code (removed before
  the commit). Three findings there changed the first draft. Play Integrity was "may not work" at
  first and is a part now: its library is in 32 of the 132 apps, WhatsApp, Brave and Spotify
  among them, which are known to run without Google, so its presence does not show that an app
  insists on the answer. The classes `com.google.android.gms.auth.api.signin.*` are in 123 of
  132 apps because the base library carries them, so only the sign-in screen itself
  (`SignInHubActivity`, in 54) counts as Google sign-in. And listing every unknown part under
  every app made items of up to 69 lines and an export of 254 KB, so they are listed only where
  they are why the answer is "cannot tell" (163 KB). Parts left unknown on purpose, because no
  true sentence about them was at hand: ML Kit and vision, FIDO, the app set ID, Cronet, Wear,
  Fitness, Nearby, Drive, SafetyNet. The verdict moves no points: an app that only uses Play
  services still weighs 1. It is shown three times: a line under the app's points in "Other apps
  to reconsider", the row in "Apps that use Google Play services" (sorted by verdict, then name,
  under an intro with the count per verdict), and the export. The Play services card said "Unhook
  cannot yet say which of them stop working without it"; that sentence now points to the list.
  On the Motorola: 132 apps, 13 may not work, 100 parts, 12 no sign, 7 cannot tell; the score
  stayed 406 and the points in the export add up to it; the permission evidence of the 114 listed
  apps matched `dumpsys package` in 451 of 456 comparisons, and the other 5 are two apps that
  share a user id, whose permissions the all-packages dump leaves out (a per-package dump shows
  them). Seen in both themes: the intro with its four counts, a "may not work" row, the line in
  the other apps, the card. 27 new test cases; 21 sabotaged rules each turned a test red. Not
  seen on a phone: the section with no app in it, and the Oppo, which was not connected. Known
  gaps, on the board: an app that checks its licence or sells through the Play Store but carries
  no Play services is not listed at all (one on the Motorola), because listing it would add a
  point and change what the section is; ReVanced's GmsCore, a microG build under its own package
  name, is listed as an app that uses Play services because it contains its classes; and a row
  with its evidence fills a screen, so the section is about 130 screens long on this phone.

- **2026-09-30 · Progress over time and the export as text.** The user decided three things.
  The history is a text list, changes only: under the score, a "Progress" list of each scan at
  which the score changed, newest first, with the difference in words ("6 fewer", "18 more"), and
  the first scan last. Repeat scans with the same score are left out, since the session that built
  this had scanned the Motorola about ten times and only four of those moved the number. No chart:
  a list reads the same to a screen reader and needs no contrast work. The screen lists the ten
  newest changes and says how many older ones it leaves to the export. The "Previous scan" line
  stays; the separate "First scan" line now shows only while the score has never changed. Every
  scan was already stored, so this needed one query (all scans, in the order they ran) and no
  change to the database; `scoreChanges` is the rule, with tests. The export leaves the app by two
  doors: "Share as text" hands it to Android's share sheet (`ACTION_SEND`, `text/plain`), and
  "Save as a file" opens the system file picker (`ACTION_CREATE_DOCUMENT`) for
  `unhook-scan-<date>.txt`. Neither needs a permission, and the manifest is unchanged (no file
  provider either: the text travels in the intent). The section says that the text lists the
  apps on the phone, that Unhook sends it nowhere, and that an app it is shared with may send it
  on. Contents, the fullest of the three options: date, app count, score, the score over time, every
  checklist item with its points, reason and advice, the account step, the other apps, the done
  items, the disabled Google apps, any replacements for Google's core apps, and under each app the
  evidence, with certificate digests in full where the screen shortens them; then the notes,
  including the Exodus notice the Open Database License asks for wherever tracker results are
  shown. No card texts and no device name. `exportText` is pure Kotlin with its own English
  wording, not the screen's string resources: that keeps it testable without Android (ten tests,
  six seen failing under sabotage), at the price that a translation would have to move it. On the
  Motorola: the list showed 406, 412, 424 and 428 with their differences, matching what was done
  that afternoon; the share sheet opened with the text and was closed without choosing an app;
  the saved file was 68 KB and 1,150 lines with LF endings, and the points in it add up to the 406
  it states. Both themes looked at. Not seen on a phone: the list with more than ten changes, a
  first scan, a failed share or save, and a text too large for the share sheet (the code catches
  the refusal and points to the file).

- **2026-09-30 · The account step: ticked by hand, no points, after the Google apps.** The spec
  asks for "a to-do to review Google accounts on the phone, with a shortcut to the right Settings
  screen". The user decided two things. How it behaves: an item with a button to Android's
  accounts screen and a button "I have reviewed my accounts"; the tick and its date are kept on
  the phone and can be undone; it adds no points. Where it sits: its own section, "Your Google
  account", after the Google apps checklist and before "Other apps to reconsider", because most
  cards have the user move data out before touching the account. It is shown whatever the scan
  found, since an account can be on a phone without a Google app. Why no detection: since Android
  8 an app sees the accounts on a phone only if their owner shares them with it or it holds a
  contacts permission, and the manifest gains no permission for this. Checked on the Motorola with
  a temporary log line: `AccountManager` gave Unhook 0 accounts, of any type, on a phone with
  several Google accounts. Why no points: the score is a sum anyone can add up from what a scan
  found; an item that drops because the user says so would make the number unverifiable. The rule
  in `ProgressTracker`, "nothing is ticked by hand, so done always means a scan saw it", still
  holds for every scanned item: this tick lives apart from it, outside the Done section, and its
  text says "You ticked this yourself; Unhook did not check it". The shortcut is
  `Settings.ACTION_SYNC_SETTINGS`, which needs no permission; on the Motorola (Android 16) it
  opens "Passwords, passkeys & accounts", where the accounts are listed. It was not tried on the
  Oppo (Android 11), which was not connected. Storage: one number in the app's own preferences
  (`PreferencesAccountReviewStore`), not the Room database, where a single value would have
  needed a table and the project's first migration; like the database it never leaves the phone
  (no network permission, backups off). The tick shows only once it is saved, and an unreadable
  value shows as open; both have a test seen failing. The copy makes no claim about what removing
  an account does: advice of that kind (what leaves the phone, what the Play Store needs) would
  be a published claim and waits for a source and the user's review. Not seen: the section on a
  phone where the scan finds no Google app.

- **2026-09-30 · A second phone: 53 more certificates, and an app kept inside an Android module is
  part of Android.** The app ran for the first time on a stock Motorola edge 60 fusion (Android 16,
  bootloader locked, the owner's profile, 539 packages). The first scan showed what the backlog
  line "Certificate list coverage" had predicted: 383 points and 37 Google apps on the checklist,
  while Messages, Phone, Contacts, Files by Google, Calculator, Gemini, Meet and about twenty-five
  more of Google's apps sat under "Other apps to reconsider" as apps "from other companies" at 1
  point each, because the certificates they are signed with were not on a list read from one Oppo.
  Messages and Phone are the default SMS and phone apps there, 8 points each, and were counted as
  1. The list grew from 39 to 92 certificates: every signer PackageManager reports (on Android 16
  the signing history includes rotated keys) for a `com.google` package that is preinstalled or was
  installed by `com.android.vending`, and whose every signer names Google; a certificate that also
  signs any package outside that set would have been refused, and none did. The same phone showed
  again why a subject proves nothing: eighteen third-party apps from Play (Decathlon, Mullvad,
  Organic Maps, our own TailMeds) carry "CN=Android, O=Google Inc." certificates, which Play's app
  signing issues per app, and `com.google.android.packageinstaller` is signed with a key whose
  subject names Android, not Google, so it stays unlisted. Second finding: Android's module list
  (`getInstalledModules`) answered on this phone but named 8 packages, while 22 of Google's
  packages are installed from inside a module, under `/apex/` (ad privacy, Health Connect, the
  Wi-Fi dialogs, `com.google.android.signature`), and one of them was on the first checklist as a
  Google app with "No advice yet". An app whose APK path starts with `/apex/` now counts as part of
  a module (`isInsideAndroidModule`, tested and seen failing); as before, that only sets a package
  apart when it is also Google-signed, and the name list stays as the fallback for Android 11.
  After both changes: 428 points, 54 Google apps on the checklist of 64 found (10 disabled), 114
  other apps, 29 parts of Android. Added up from the screen: 168 items, 428 points. The counts
  match the raw package data. The three cards' package names are confirmed by this phone, so
  `ReplacementsTest` no longer excepts them; their steps are still not walked through. The scan
  took 32 seconds. Play Protect asks at every install whether to send the app to Google; "Don't
  send" was chosen each time. What this does not settle: a Pixel and a Samsung will carry
  certificates neither phone has, and the app still misses those silently.

- **2026-09-30 · How the replacement cards are shaped.** The user decided six things before any
  card code. One file: each entry in `assets/replacements.json` gains a `why`, 1 to 3
  `alternatives` (a name, a one-line note, and links of kind `FDROID`, `IZZY` or `SITE`), the
  migration `steps` and an optional `whenDisabled`; `swaps` goes, because the names come from the
  alternatives; one `reviewed` date covers the whole entry, and card text enters the file only
  after the user has accepted it (drafts wait in `docs/cards-draft.md`, which is not shipped). The
  second screen has no navigation library: the package whose card is open is saved state in
  `ScanScreen`, a `BackHandler` closes it, and the list's position is held above both screens.
  Links are `https` only and open through an `ACTION_VIEW` intent, with the address printed under
  each: this needs no permission, because `INTERNET` gates the app's own sockets and the intent
  hands the address to another app (on the test phone Chrome answers a web link and
  `com.android.settings` the app page), so the manifest and `check-manifest.mjs` are unchanged;
  the card says the link opens in the browser, since that app does go online. No `market://`
  links: on a stock phone they open the Play Store. Every card has a button to the app's page in
  Settings (`ACTION_APPLICATION_DETAILS_SETTINGS`, no permission); the user disables or
  uninstalls there, so the app still changes nothing itself. A Google app without a swap gets a
  reviewed verdict of its own, "can be disabled" with what is lost or "leave it" with why, because
  a blanket "disable it" would point people at Android System WebView, TalkBack and the setup
  wizard; an app nobody has reviewed says "No advice yet" and its card shows the evidence and the
  Settings button only. The four core services are drafted with the rest: alternatives for the
  Play Store, "can be disabled" for the Google app, and a "do this last" card for Play services and
  the Services Framework that names no per-app verdict (that rule is still on the backlog); their
  8 points stay. Built first, on the data already reviewed: `checklist/Card.kt` (`cardFor`, with
  the way out: disable for a preinstalled app, uninstall otherwise, none without an entry) and
  `ui/CardScreen.kt`. Seen on the test phone in both themes: the Gboard card, its Settings page
  (which has Disable), Back to the card and Back to the same row, and the card of an app without
  an entry. Not done here: cards for other companies' apps, which keep their evidence further down
  the results.
  **Later the same day, after the user's review of the draft texts:** the 13 swaps, the Play Store
  and 14 verdicts went into the file (29 entries), each claim checked against the project's or
  Google's own documentation or on the test phone, and reworded or dropped where it could not be.
  Decided in that review: Keep lists Standard Notes before Joplin, because Joplin has no Keep
  import of its own; Chrome stays at 5 minutes with bookmarks as an optional step that needs a
  computer; the Play Store gets 15 minutes and keeps its 8 points as a core service; Messages,
  Phone and Contacts ship their alternative and links but no steps, until someone has walked them
  through on a phone that has those apps; Google Authenticator's steps are to add each account
  again, with Aegis' import as a hint. **This amends the scoring decision below:** a Google app
  with a "leave it" verdict weighs 1 point instead of 3 (`Weights.LEFT_IN_PLACE`), so the test
  phone went from 152 to 144; a default role or core-service row still wins when higher. The
  checklist order is swaps and apps to disable (points over effort), then apps without an entry,
  then "do this last", then "leave it". Six apps on the test phone stay at "No advice yet" because
  no source says what breaks without them: Google Partner Setup, Device setup, ConfigUpdater,
  Google One Time Init, Google Location History and Market Feedback Agent. Link kinds are `FDROID`
  and `SITE` only (nothing needed IzzyOnDroid). New evidence on the card: whether the app's
  manifest asks for internet access, read with `GET_PERMISSIONS` (no new permission of our own);
  for an app that shares a user id the card says nothing, since such apps share their permissions.
  Seen on the test phone in both themes: the Chrome card top to bottom, a link opening Chrome at
  the F-Droid address, the card surviving the theme change, and the cards of the Google app (can
  be disabled), Play services (do this last), Android System WebView and Tags (leave it; Tags
  shows "does not ask for internet access"). Not seen on a phone: a card without steps (none of
  the three apps is installed) and the "no app can open this link" line. The user then accepted
  two more alternatives, LibreTube on the YouTube card and Thunderbird on the Gmail card (it keeps
  the Gmail account and only swaps the app, which the card's first step says).

- **2026-09-30 · How the footprint score and the checklist are weighted.** The user decided four
  things. Impact is points per app, from a fact the scan can show: a Google app that is the default
  keyboard or browser 10; the default launcher, SMS or phone app 8; Play services, the Services
  Framework, the Play Store and the Google app 8; a Google app in the replacement set 6; any other
  enabled Google app 3; another company's app 2 per Google tracker up to 4, 1 when its only tracker
  is Crashlytics, 1 when it only uses Play services; anything disabled, Android's modules and
  microG 0. An app takes its highest row, never a sum. No usage data: "rarely used" would need
  `PACKAGE_USAGE_STATS`, a new permission on the reviewed list, so the tiers and the disabled state
  stand in for it. Effort comes from a first small bundled set, `assets/replacements.json` (13
  Google apps, swaps by name, a review date each), in four bands with divisors 1, 2, 4 and 8:
  5 minutes, 15 minutes, an hour, half a day. The checklist orders Google apps by points over that
  divisor; Google apps without an entry follow by points alone and say no swap is suggested yet;
  other companies' apps are a separate group, because there is no honest effort figure for
  replacing someone's bank app. The score is the plain sum, lower is better, 0 at the bottom: a
  0 to 100 scale would need an invented maximum, and then the number could not be added up from
  the list. The default roles are read without a permission (the selected input method, who would
  open a web link or the home screen, the default SMS and dialer packages); when no default is
  chosen Android answers with its chooser, which counts as nobody. Progress is kept with Room
  (2.8.5, compiled through KSP 2.3.12): a row per scan and a row per item. Nothing is ticked by
  hand; an item is done when a later scan no longer finds it, and open again if it comes back. Room
  merges one non-exported service and no permission into the release manifest. On the test phone:
  152 points (Chrome and Gboard 10 each as defaults, 5 listed apps, 4 core services, 18 other Google
  apps, 9 other apps at 16 together); disabling Keep in the test profile gave 146 and a Done entry,
  enabling it gave 152 again. The replacement entries were drafted by Claude; the user reviewed the 13 swaps and effort bands
  and accepted them the same day, which is what each entry's review date stands for.

- **2026-09-30 · How the tracker scan works, and where its data may come from.** The user chose
  to use Exodus Privacy's tracker list under its licence (database ODbL 1.0, entries DbCL 1.0,
  code AGPL-3.0: read from their README and API docs). Nothing of Exodus' code is copied.
  Class names come from our own DEX reader (`DexReader`, written from the format's documentation)
  rather than dexlib2: the scan needs only the classes a file defines, three fixed tables, and a
  bytecode library with Guava would be more to vet in an app whose point is being checkable. It
  reads DEX 035 to 039, all d8 writes (039 even for API 36, tried); the newer container format
  (041) is refused as unreadable rather than guessed at, and the screen counts such apps. Classes
  referred to but not defined, and class names inside strings, never count (fixture-tested).
  Signatures are matched with Exodus' meaning, a regular expression searched anywhere in a dotted
  class name; plain ones take a fast path that finds a distinctive word first, held equal to the
  regular expression by a test over 5,000 generated names. Which trackers are Google's is decided
  by the website Exodus records, on a listed Google domain with its reason
  (`scripts/build-google-trackers.mjs`): a name or signature mentioning Google decides nothing
  (WeChat Location's signature does). Entries without a code signature (DoubleClick, Google Ads)
  are left out: an empty pattern matches every class, and a guard in the matcher keeps it so.
  Google-signed apps are not read (they are Google apps already, and the largest code on the
  phone); the same pass records the first Play services class, so an app's Play services use is
  evidenced by its code as well as its manifest. Measured on the phone: reading code costs about
  100 ms an app across 193 apps (19 s one at a time), so four apps are read at once: 12 s for the
  whole scan, results identical. The data could not be fetched: Exodus refused connections all
  day, and the Internet Archive answered 429 to this machine after a few requests. A recent-looking
  copy in a third-party GitHub project was used locally to measure speed and design the filter,
  and deliberately not committed: the file's `_source` must name Exodus' endpoint and must not say
  INTERIM, which `GoogleTrackersTest` checks. Until the real file lands, those tests are ignored
  (visibly) and the app says trackers were not checked, never "none found". Seen on the phone with
  the local copy: trackers in three of Oppo's own preinstalled apps (AdMob, Firebase Analytics,
  Crashlytics), each with the class that matched.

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

- **2026-09-30 · Published under SilentPixel, as the private repository `SilentPixel-VOF/unhook`.** The user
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

- **The tabs at 200% text**: the row scrolls when the names do not fit ("Checklis"); a card from the report says "Back to the report"; the Motorola, dark (2026-10-13).
- **"Switch OS" tab**: three setups, counts, apps that may stop a switch first, each part explained once, sources with dates; the Motorola, dark (2026-10-13).
- **Phase 2 support table**: `assets/setups.json`, 38 rows from microG's wiki and GrapheneOS' guide, unsourced ones unknown, `Setups.predict` with tests (2026-10-12).
- **A long app name at large text**: the card opens on the whole name when its bar cuts it (200%); WhatsApp's card seen in light; the Motorola, both themes (2026-10-12).
- **Reproducible release build**: no Google dependency blob in the signing block; two clones built byte-identical signed APKs (`docs/reproducible-builds.md`, 2026-10-11).
- **Card review fixes**: YouTube, Gmail, Play Store, Docs, Sheets and Lens texts, no row label, `docs/cards.md`; the Play Store and YouTube cards on the Oppo, both themes (2026-10-02).
- **Lens's steps**: walked on the Oppo with Binary Eye and MakeACopy (QR from a picture, a searchable PDF, no internet permission), accepted, shipped; every swap has steps (2026-10-02).
- **Platforms and gaps on every alternative**: 36 alternatives, 20 with a "what it does not do" line; seen on the Gboard and Chrome cards on the Oppo (2026-10-01).
- **Cards from the user's list**: FUTO Keyboard for Gboard, Lens a swap, Clock, Messages and Wellbeing warnings checked against UAD-NG, the Verifier "leave it"; no app left without advice (2026-10-01).
- **Why Disable is greyed out on the Oppo**: ColorOS, not the Test profile; greyed for the owner too, on Google's and Oppo's own apps alike, no user restriction or device admin (2026-10-11).
- **A damaged or crafted app no longer stops the scan**: headers checked, a 64 MB cap per DEX file, a failure costs one app; the Motorola unchanged (2026-10-11).
- **The last scan survives closing the app**: reopens on its results with their date; the Oppo after a force-stop, both themes (2026-10-01).
- **Background parts and apps the phone won't disable**: 17 of the Oppo's 29 Google apps in a closed section, a box for greyed-out Disable; both themes (2026-10-01).
- **Search and filters on the checklist**: by name (package names with a dot), five filter chips that wrap, matches shown open; the Oppo, both themes (2026-10-01).
- **Evidence on the cards**: every row opens a card, findings as a sentence with their identifiers apart, the Evidence tab gone; the Oppo in both themes, the Motorola's replacements (2026-10-01).
- **Look and usability pass**: own green palette, a start screen with the promises, points badges on rows, the score's change in words; the Oppo, both themes (2026-10-01).
- **Verdict open ends**: FIDO, the rest of ML Kit and the Oppo gallery's Photos backup kit known; the Oppo's gallery now "parts may not work", score 140, both themes (2026-10-01).
- **Results in three tabs**: Checklist, Evidence (sections start closed) and Progress; app bars, cards with each app's own icon, a checkbox for the account step; the Oppo at 140, both themes (2026-10-01).
- **Steps for the seven new swaps**: walked, accepted, shipped; RustDesk's tracking noted, Docs and Sheets about 15 minutes; the Motorola at 395, the Oppo at 140, both themes (2026-09-30).
- **Advice for 33 more Google apps**: 7 swaps, 18 to disable, 8 to leave; the Oppo at 144 points, the Motorola at 395, both themes (2026-09-30).
- **Play services open ends**: GmsCore a replacement by its push permission; Cronet, account tokens and clearcut known; the Motorola at 403 points, nothing "cannot tell", both themes (2026-09-30).
- **Scan report for checks on a phone**: debug builds write the whole result to private files, read with `run-as` in seconds, not ten minutes; none in release (2026-09-30).
- **ML Kit and Mobile Vision known to the verdict**: on the Motorola 3 apps left "cannot tell" (now 2), no unknown ML Kit parts left, both themes (2026-09-30).
- **Apps that rely on the Play Store alone**: listed with their verdict and on the checklist at 1 point; the Motorola's one, 133 apps in the section, 407 points, both themes (2026-09-30).
- **Today's scan changes on the Motorola**: all 542 packages given, so nothing left out; 406 points over 165 items unchanged; verdicts 13, 100, 14 no sign, 5 cannot tell (2026-09-30).
- **App set ID known to the verdict**: a use the app does not need; Lock Screen Magazine now "no sign", two more apps show it; both themes on the Oppo (2026-09-30).
- **Renamed Play services code said once**, in its own sentence, and a part with its `internal` package counted as one; on the Oppo only those lines changed, both themes (2026-09-30).
- **Apps a phone leaves out of its list**: found by app ID and named on the screen and in the export; the Oppo's two, 306 apps, 148 points, both themes (2026-09-30).
- **Play services verdict per app**: may not work, parts, no sign or cannot tell, each with its permission, manifest entry or class; 132 apps on the Motorola, score unchanged, both themes (2026-09-30).
- **Progress over time and export**: the scans at which the score changed, listed under it; the scan as text with evidence, shared or saved; run on the Motorola in both themes (2026-09-30).
- **Account step**: a section after the Google apps checklist with a button to Android's accounts screen and a hand tick kept on the phone; run on the Motorola in both themes (2026-09-30).
- **Second phone**: run on a stock Motorola (Android 16) in both themes; 53 certificates added, apps inside Android modules set apart, 428 points matching the raw data (2026-09-30).
- **Replacement cards**: 29 reviewed entries (14 swaps with links and steps, 15 verdicts), a card per checklist item, internet-access evidence; Messages, Phone and Contacts walked through on the Motorola (2026-09-30).
- **Score and checklist**: points per app, Google apps ordered by points over effort, Room keeps scans, a rescan ticks items off; run on the test phone in both themes (2026-09-30).
- **Exodus tracker list bundled**: 7 Google trackers from the live endpoint (2026-09-30 01:10 GMT); data tests on, and now re-run when a data file changes (2026-09-30).
- **Tracker scan**: own DEX reader, Exodus signatures with class evidence, Play services in code, 12 s for 304 apps; "not checked" until the data lands (2026-09-30).
- **Scan**: every installed app including system apps, off the main thread, Google apps and Play services buckets with evidence, 19 unit tests; run on the test phone in both themes (2026-09-30).
- **Manifest check**: any permission outside the reviewed list fails hook and CI; seen catching an ads SDK's 8 permissions (2026-09-30).
- **Gradle gates**: ktfmt through Spotless, Lint with warnings as errors, unit tests; hook and CI, each seen failing (2026-09-30).
- **App scaffolded**: Kotlin and Compose, pinned wrapper, one screen, run on the test phone in both themes (2026-09-30).
- **Spec moved in as `Planning.md`, with coverage markers** (2026-09-29).
- **Quality foundation from the siblings**: `CLAUDE.md`, the board, em dash and board checks, pre-commit hook, CI (2026-09-29).
