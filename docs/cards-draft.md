# Replacement cards: what is still in draft

Updated 2026-09-30, after the user's review. The reviewed cards now live in
`app/src/main/assets/replacements.json` (62 entries: 29 at first, with LibreTube and Thunderbird added the same day, then 33 more). **Nothing in this file is shipped.** A text
moves into the data file only after the user has accepted it, and the entry's `reviewed` date
moves then. Delete this file when the last item below is gone.

## 1. Shipped on the user's acceptance, not yet seen on a phone

The steps for Messages, Phone and Contacts were walked through on 2026-09-30 on the second test
phone (a stock Motorola edge 60 fusion, Android 16; Fossify Messages 1.9.1, Phone 1.11.1 and
Contacts 1.6.0 from F-Droid), corrected to what it showed, accepted by the user and moved into
the data file the same day. Google's Messages and Phone were then disabled from their cards'
Settings button, and the next scan took both off the checklist. What the cards say that nobody
has watched happen, to check when a phone allows it:

- Messages: that RCS chats do not come along, and that messages "may keep going out as chats"
  when RCS is left on. The way from the conversation list to the settings screen was not walked
  (the screen was opened directly).
- Phone: that Google's caller ID and spam screening stop. It follows from the app being
  disabled, but no call from a flagged number was there to show it.
- Contacts: switching Contacts off in the Google account's sync options: no contact on the
  Motorola is kept in a Google account, and the Oppo's Test profile has no Google Contacts. The
  import and the count check were walked on 2026-10-01 on the Oppo's Test profile (Fossify
  Contacts 1.6.0, a .vcf of five made-up contacts in Download): Settings, "Migrating", "Import
  contacts from a .vcf file" as step 2 says; the dialog offered "Phone storage (not visible by
  other apps)" and the phone maker's account ("oppo"); with Phone storage the five arrived and
  the list showed five. They do not appear in Android's own contacts store, as the option's name
  says, so step 3 now says that other apps cannot see them (decided by Claude, the user having
  left the wording to it).
  The tab is "Organise" on a phone set to English (United Kingdom); what it is called in other
  languages was not looked at.
  Looked for on 2026-10-02 on the Motorola (Android 16, Google Contacts disabled): Account sync
  lists Docs, Drive, Gmail, Play Movies and Sheets but no Contacts, and Settings, Google, All
  services has no contacts sync either. Contacts sync is done by Play services there and is "not
  syncable" on all four Google accounts (`dumpsys content`, last run February 2026), so the
  switch step 5 names could not be seen. It may sit in Google Contacts' own settings; turning
  that app on to look was not approved. Step 5 stays as it is until a phone shows the switch.

## 2. Added on 2026-10-20, not walked on a phone

Shipped at the user's request of 2026-10-20 and written from each project's own pages; none of
these steps has been done on a phone yet, and none of the apps was on the Oppo:

- Tasks: verified in F-Droid APK (`org.tasks` 151504, 2026-12-29) that Synchronization lists
  `"Google Tasks"` (with a pay-what-you-want unlock prompt); still open: walking moving tasks
  from a Google list to a local one with a live Google account.
- YouTube Music: verified in F-Droid APK (`org.schabi.newpipe` 1017, 2026-12-29) that NewPipe's
  search filter for YouTube Music songs is `"Songs"`.
- Google News: verified in F-Droid APK (`com.nononsenseapps.feeder` 4243, 2026-12-29) that Feeder
  calls adding a feed `"Add feed"` (`"Feed URL"`).
- Recorder: how Pixel Recorder shares a recording.
- Calendar: that Tuta's and Proton's web apps import the .ics files from Google's export.
- Photos: the gallery step, on a phone where Google Photos is the gallery (none at hand).
- Google Home: Home Assistant's steps, and whether its F-Droid build finds devices on the network.
- The coverage of every alternative is Claude's reading of the card's own claims.
- Recorder: Diktafon's model download and its transcripts (added later on 2026-10-20).
- Digital Wellbeing: Curbox's accessibility setup, and the "allow restricted settings" path on
  Android 13 and later as Curbox's own page describes it.
- Speech Services: on the Oppo (owner, 2026-10-20) the screen is "Text to speech (TTS) settings"
  with "Preferred engine" and "Play", as step 3 says; stock Android calls it "Text-to-speech
  output", so the step searches for "text to speech". Not seen: Settings' search finding it, and
  SherpaTTS or RHVoice listed as engines (neither was installed).
- Supervision: TimeLimit's parent and child setup; no supervised phone is at hand.

## 3. What each alternative needs from Google: not settled by any source

Checked on 2026-10-20 (`_google` in the data file). F-Droid's builds are free of Google's
libraries; its anti-features turned up one tie to Google, Aurora Store's, now on its card. The
cards now also say what Brave, Proton Mail and Signal need, and that FUTO and Proton
Authenticator come through F-Droid repositories. Then settled the same day by installing each
app on the Oppo (owner) and reading Unhook's scan of its code: Cromite and FUTO Keyboard hold no
Google Play services; Proton Calendar uses them only for Google sign-in and passkeys, Proton
Drive only for passkeys and Play billing (neither for push); Brave for push, location, billing,
Cast, Vision, Play Integrity and AICore. The four were uninstalled afterwards. Still open, as it
takes a phone without Google Play services to watch it:

- Brave: whether sync works without Google Play services (only old user reports say it does not).

## 4. The 34 apps that were at "No advice yet"

33 entries moved into the data file on 2026-09-30 (7 swaps, 18 to disable, 8 to leave), and the
seven swaps' steps, RustDesk's tracking sentence and Docs and Sheets at about 15 minutes followed
the same day on the user's acceptance. The drafts with every claim's footing are in this file's
history (commits 5538ef1 and 8dbe721).

Walked on 2026-10-01:

- Docs and Sheets, step 4: on the Oppo's Test profile, Collabora's folder icon opens Android's
  file picker, and a .docx and an .xlsx (the formats Drive exports) opened, the spreadsheet's
  formula calculated. The files went in through `content write` to the media store, which adb
  can do for a profile whose storage it cannot list. Collabora's blog gives the repository at
  collaboraonline.com, which redirects, and F-Droid refuses the redirect: if the address in the
  steps ever moves, check it in F-Droid, not in a browser.
- Files by Google, step 1: on the Motorola (the user typed a throwaway PIN), a file moved into
  the Safe folder and out again as the step says; out took a second for one file, landed back in
  Download and showed "1 file moved". Decided 2026-10-01 (the user left the wording to Claude):
  step 1 now names "More options" and "Move out of safe folder" as the phone shows them, and says
  that uninstalling Files by Google deletes what is in the Safe folder, as the folder itself warns.
- Remote Desktop: RustDesk 1.4.9 installed on a Windows computer (from the release that
  rustdesk.com links to). On the Oppo, the Remote ID field and the arrow work as step 3 says,
  and after "Password required" and the password the computer showed, the computer's screen
  appeared on the phone. That connection went by the computer's LAN address with "Enable
  direct IP access" on, not through RustDesk's public server: by ID it failed every time with
  "Failed to connect via rendezvous server: Please try later". Two causes on this setup, not
  in the steps: the computer showed "Not ready" behind its VPN (Mullvad), and without the VPN
  both devices were on one home network, which RustDesk's own discussion #14770 describes as
  failing with that dialog. RustDesk's Windows service also vanished once after quitting from
  the tray, which leaves the computer "Not ready" until the service is installed again. The
  public server does not take "Use WebSocket". Decided 2026-10-01 (the user left the wording to
  Claude): none of this goes on the card. It was seen once, on one setup, with two causes mixed
  (the VPN and one home network), so a sentence would rest on a guess; a walk from another
  network (below) may show which of them it was.

Still not watched:

- Translate: exporting saved translations at translate.google.com (from Google's help page;
  Android has no export). The user walks it on a computer.
- Remote Desktop: a connection by ID through RustDesk's public server, from a phone on another
  network (the Oppo has no SIM).
  Tried on 2026-10-02 on the Motorola (Android 16): installing RustDesk from F-Droid was stopped
  by Play Protect, "Unsafe app blocked", because the app "was built for an older version of
  Android", with "Install anyway" under "More details". The user chose to stop there, so the
  connection was not tried. Step 2 says nothing about this block; whether it should is open.

**Android Developer Verifier**: "No advice yet" until 2026-10-01, then "leave it" (section 4).

## 3. Claims that were softened or dropped, for the record

What the first draft said from memory, and what shipped instead:

- Chrome: the password export path now follows Google's help page; the WebView sentence is backed
  by Chrome's developer documentation.
- Gboard: "words Gboard learned do not move" dropped. "Gboard asks for internet access" was read
  on the test phone.
- YouTube: "cannot comment or like" dropped.
- Messages, Keep, Photos: the unsourced claims about RCS servers, encryption and analysis are
  gone; each why now says only where the data is kept.
- Maps: "no live traffic" and the sentence about maps inside other apps dropped; the import step
  now says that anything Organic Maps cannot read has to be added by hand. Whether Takeout's own
  files import cleanly was not tried.
- Calendar: the Fossify import menu path is gone (its F-Droid page does not describe it); the
  step says to import each .ics file into the new app. The invitation sentence is gone.
- Photos: "the phone's own gallery still shows" dropped.
- Drive: shared files "may be missing" rather than "are not in the export".
- Play Store: the paid-apps sentence about Aurora dropped; its note follows its F-Droid
  description.
- The Google app: only the search bar and Google Assistant are named as lost.
- Accessibility Suite: "only does something when you switch one on" dropped.
- `https://tuta.com/` did not answer a plain request from this machine on 2026-09-30, though its
  support pages were readable through a browser fetch the same day.

## 4. Accepted 2026-10-01

The drafts of 2026-10-01 (FUTO Keyboard on the Gboard card, Lens as a swap, the Clock, Messages
and Digital Wellbeing warnings checked against UAD-NG, Android Developer Verifier as "leave it")
were accepted by the user and moved into the data file the same day; their footing is in this
file's history (commit 236bfc9). UAD-NG (GPL-3.0) stays a reference only: none of its text is
copied. Lens's steps were walked on the Oppo on 2026-10-02 with Binary Eye 1.75.4 and MakeACopy
4.6.2, accepted and shipped the same day; the walk is in this file's history (commit 56df74a).
Binary Eye's internet access only forwards scans to an address the user sets, off by default.

## 5. Drafted 2026-11-06: Google apps with no entry yet

Not shipped. Two things hold each draft back: the user's acceptance of the text, and the app's
certificate in `google-certificates.json`. ReplacementsTest refuses an entry whose package no
phone (or, as decided on 2026-10-12, APKMirror marked as such) has shown signed with Google's
key, and none of these apps is on the Oppo (all three profiles checked on 2026-11-06). Steps are
written from the sources named and walked on no phone.

Left out on purpose: **Pixel Launcher** (its releases carry two certificates that look like
per-device platform keys, so it cannot go on the certificate list: 2026-10-12) and **Snapseed**
(no source says what it sends to Google or keeps in the account, so a card would be a guess).

### Fit (`com.google.android.apps.fitness`): SWAP, holds data, ONE_HOUR

- why: "Google Fit keeps your steps, workouts and other activity in your Google account."
- OpenTracks (F-Droid `de.dennisguse.opentracks`), covers MOST: "Open source tracker for
  running, walking and cycling, with heart rate and other Bluetooth sensors. Asks for no internet
  access." missing: "Counts no steps through the day: it records the workouts you start."
  Platforms: none.
- Gadgetbridge (F-Droid `nodomain.freeyourgadget.gadgetbridge`), covers PART: "For a watch or
  fitness band: uses it without its maker's app or account, and keeps its data on the phone."
  missing: "Only for the devices on its list."
- Steps: 1. Open takeout.google.com, deselect everything, select Fit and create the export. 2.
  Keep the export: your history is in it, as files other fitness apps read (TCX) and as tables
  (CSV). 3. Install OpenTracks, or Gadgetbridge for a watch or band. 4. Delete the data in Fit
  only when you trust the copy.
- whenDisabled: "Activity already in your Google account stays there until you delete it there."
- Footing: OpenTracks 4.29.0's and Gadgetbridge 0.95.1's F-Droid pages (read 2026-11-06; neither
  lists an anti-feature; OpenTracks says "No Internet access"; Gadgetbridge holds no standard
  internet permission, only its own internet helper's). Google's Takeout help page names Fit in
  its example URL. The TCX and CSV formats come from a How-To Geek guide and a 2021 script, not
  from Google: **check on an export before shipping**. Google's developer pages say Fit's APIs
  are deprecated in 2026, and 9to5Google (2026-05-07) that Fit users "will be able to migrate
  data to the Google Health app" later in 2026. The card says neither: Google has not said in its
  own words what happens to the Fit app. If Fit's data moves into Google Health (Fitbit's app,
  renamed 2026-05-19), Google Health needs a card of its own.

### Play Books (`com.google.android.apps.books`): SWAP, holds data, ONE_HOUR

- why: "Play Books keeps your library, reading position, notes and highlights in your Google
  account."
- KOReader (F-Droid `org.koreader.launcher.fdroid`, GITHUB github.com/koreader/koreader), covers
  PART: "Open source reader for EPUB, PDF, comics and more, with its own sync of your reading
  position between devices." missing: "Cannot open books exported with Adobe's copy
  protection." Platforms: Linux and e-readers, to check on its site before shipping.
- Steps: 1. On a computer, open play.google.com, then your profile, Library and devices, Books.
  2. For each book, More, Export, then Download EPUB or Download PDF. Rented books, very large
  books and books whose publisher does not allow it cannot be exported. 3. A book that downloads
  as an ASCM file has Adobe's copy protection: it opens in Adobe Digital Editions, not in
  KOReader. 4. Copy the EPUB and PDF files to the phone and open them in KOReader. 5. For notes
  and highlights, turn on saving notes to Google Drive in Play Books' settings: each book's notes
  become a document you can download.
- whenDisabled: "Books you bought stay in your Google library, readable at play.google.com."
- Footing: Google Play help 179863 (export steps, ASCM and Adobe Digital Editions, the three
  limits; read 2026-11-06) and 3165868 (notes to Drive). KOReader v2026.07.1's F-Droid page
  (formats, no anti-feature; it holds internet access for sync and its content providers). The
  page says nothing on Adobe DRM: "cannot open" rests on Google's page sending ASCM files to
  Adobe's software. Reading on the web after disabling the app is Claude's reading: the library
  belongs to the account, not the app.

### Pixel Camera (`com.google.android.GoogleCamera`): LEAVE

- why: "On a Pixel it has features no other camera app has there. CalyxOS sets it up with its
  network access turned off."
- Footing: setups.json's two rows (GrapheneOS' usage guide: features its own camera lacks;
  CalyxOS' getting-started guide: network off in its Firewall app). Open Camera (F-Droid
  `net.sourceforge.opencamera`, 1.56.2, no internet permission) was weighed as a swap and left
  out: no source says what Pixel Camera sends to Google, so a swap would claim a gain nobody has
  shown.

### Find Hub (`com.google.android.apps.adm`): DISABLE

- whenDisabled: "You lose the app for finding your other devices and the people who share their
  location with you. This phone stays findable from your Google account: that part is in Google
  Play services. To stop it, open Settings, Security & privacy, Device finders."
- Footing: the rename from Find My Device in May 2025 and the settings path (Android Authority,
  2025: Find Hub under Security & privacy, Device finders, rolled out through Play services
  25.20.37). FMD is already on the Play services card for finding this phone. The path differs
  between phone makers: **check on the Oppo**, where it exists without the app.

### Google Chat (`com.google.android.apps.dynamite`): SWAP, holds data, ONE_HOUR

- why: "Google Chat keeps your conversations in your Google account."
- effortNote: "The people you chat with have to move too."
- Signal, with the Meet card's note and missing word for word, covers MOST.
- Steps: 1. If Chat comes with a work or school account, your organisation decides: ask them
  first. 2. Install Signal and ask the people you talk to most to install it. 3. To keep your
  history, open takeout.google.com, deselect everything, select Google Chat and create the
  export.
- whenDisabled: "Conversations stay in your Google account until you delete them there."
- Footing: Chat in Takeout comes from university IT guides (Toronto Metropolitan University), not
  Google: its help page did not load (404 on 2026-11-06), so **find Google's page before
  shipping**. The work-account step rests on no source.

### Google Go (`com.google.android.apps.searchlite`): DISABLE

- whenDisabled: "You lose the Google search bar this app puts on the home screen. For a search
  bar back, add another app's widget: Firefox has one, for example. Touch and hold an empty spot
  on the home screen, tap Widgets, and pick the app."
- Footing: the Google app's reviewed entry, with Assistant left out: whether Google Go brings it
  was not checked.

### Gmail Go (`com.google.android.gm.lite`): SWAP, as Gmail

The Gmail entry word for word (why, alternatives, steps, effort, effortNote): the account and
the mail are the same, only the app is lighter.

### Gallery (`com.google.android.apps.photosgo`): SWAP, holds no data, FIVE_MINUTES

- why: "Google's gallery for the pictures on the phone. It keeps nothing in your Google account:
  swapping it only moves the gallery to an app from someone else."
- Fossify Gallery and Aves, with the Photos card's notes, both covers FULL (Gallery has no backup
  either, so the Photos card's "missing" does not apply).
- Steps: 1. Install Fossify Gallery or Aves. 2. Open a picture from Files and pick the new app,
  with Always.
- Footing: 9to5Google and GSMArena (May 2022): Gallery Go renamed Gallery, built to be used
  offline, under 10 MB. Whether it still ships and under this package name **needs a phone or
  APKMirror**.

### YouTube Kids (`com.google.android.apps.youtube.kids`): DISABLE

- whenDisabled: "You lose YouTube Kids on this phone. If a parent signed in, the children's
  profiles, settings and history stay in that Google account until you delete them there."
- Footing: YouTube Kids help 7555328 ("Profiles are available only when the parent is signed in
  ... with their Google Account") and 6130561 (it can be used without signing in). No swap:
  nothing open source does its job, and NewPipe has no profiles for children.

### Google Voice (`com.google.android.apps.googlevoice`): LEAVE

- why: "Google Voice is a phone number held by Google. Leaving it means taking the number to
  another provider, which Unhook cannot choose for you: unlock it in Voice's settings first
  (Google charges $3), then ask the new provider to move it. Only in the US."
- Footing: Google Voice help 1065667 (unlock first, $3, free when the number was ported in). A
  LEAVE weighs 1 point, though texts and voicemail sit in the account; the user chose LEAVE on
  2026-11-06 over a SWAP, for which no alternative has been sourced.

### Google Fi (`com.google.android.apps.tycho`): LEAVE

- why: "Google Fi is your mobile service, and this app manages it. Leaving Fi means moving to
  another carrier: in the app, Manage plan, then Leave Google Fi gives you the number and PIN the
  new carrier needs."
- Footing: Google Fi help 6079398 and 7157379 (the leave flow, port-out number and PIN, 60 days
  before the number is released). LEAVE chosen by the user on 2026-11-06, as for Voice.
