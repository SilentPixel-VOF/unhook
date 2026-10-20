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

- Tasks: that Tasks.org's settings offer Google Tasks under Synchronization, and how tasks move
  from a Google list to a local one (step 3 names no menu, for that reason).
- YouTube Music: the name of NewPipe's search filter for YouTube Music.
- Google News: what Feeder calls adding a feed.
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
history (commits 4625515 and d60ad4a).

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
file's history (commit 2d70b56). UAD-NG (GPL-3.0) stays a reference only: none of its text is
copied. Lens's steps were walked on the Oppo on 2026-10-02 with Binary Eye 1.75.4 and MakeACopy
4.6.2, accepted and shipped the same day; the walk is in this file's history (commit d5c1041).
Binary Eye's internet access only forwards scans to an address the user sets, off by default.
