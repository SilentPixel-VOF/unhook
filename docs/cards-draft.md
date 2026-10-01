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

## 2. The 34 apps that were at "No advice yet"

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

**Android Developer Verifier stays at "No advice yet"** (the user's decision): Google does not
say what disabling it does, and it is not enforced in the Netherlands yet.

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

## 4. Drafts of 2026-10-01, waiting for the user

From the user's list of 2026-10-01. Universal Android Debloater Next Generation (UAD-NG, GPL-3.0)
is used as a reference only (the user's decision): its notes point at what to check, and nothing
of its text is copied. A claim found only in UAD-NG is marked so.

**Gboard: FUTO Keyboard as a third alternative.** Checked: the Play build 0.1.30 on the Motorola
requests no internet permission (`dumpsys package`); keyboard.futo.tech says offline voice input
and swipe typing, and "still under active development"; the repository says "FUTO Source First
License 1.1". Not on f-droid.org (404), so a SITE link only (a new host, keyboard.futo.tech).

- Note: "From FUTO. Swipe typing and voice typing, both on the phone, and it asks for no internet
  permission. Its code is published under FUTO's own licence, which is not an open-source one. Not
  on F-Droid; get it from its site or the Play Store."
- Why, second sentence: "Gboard asks for internet access. HeliBoard and FUTO Keyboard do not."
- When disabled: "Voice typing through Gboard stops. FUTO Keyboard has voice typing of its own."

**Lens: a swap rather than "disable".** Nothing open source searches what the camera sees as Lens
does, so the swap covers its everyday jobs and says what is missing. Same weight as now (3).

- Why: "Lens sends what your camera sees to Google to search for it. No other app searches
  pictures the same way, but its everyday jobs, reading codes and copying text from paper, work
  on the phone."
- Binary Eye (F-Droid, MIT): "Reads QR codes and barcodes, and makes them. No ads."
  Its F-Droid page lists network access; to check on a phone before this ships.
- MakeACopy (F-Droid, Apache 2.0, Android 10 and later): "Scans documents and recognises their
  text on the phone, into a searchable PDF. Not a quick way to copy one line."
- Steps: empty until walked on a phone. Effort: about 5 minutes.

**Clock: one step added** (UAD-NG reports that on some phones alarms only vibrate once Google's
Clock is removed; not seen here): "Before you disable Google's Clock, set an alarm in Fossify
Clock for two minutes ahead and check that it rings with sound."

**Messages: one step added** (UAD-NG reports that some phones lean on Google Messages for codes
sent by text, and needed a factory reset to get it back fully; neither seen here): "Before you
disable Google's Messages, check that a text reaches Fossify Messages, such as a sign-in code.
Disable it rather than uninstalling its updates, so it can be turned on again."

**Digital Wellbeing** (UAD-NG, Pixels on Android 12 and later; not seen here): "On a Pixel,
Settings may show an empty Digital Wellbeing entry until the phone restarts."

**Not taken from UAD-NG:** Chrome breaking passkeys. On Android passkeys are kept by the phone's
password manager, not by Chrome, so the claim does not hold as written.

**Android Developer Verifier: leave it** (amends the user's decision to keep "No advice yet").
From Android Authority and Google's announcements: it checks whether an app installed from
outside the Play Store comes from a developer registered with Google; Google installs and
updates it through system updates; it is dormant until Google switches the checks on in a
country (from 30 September 2026 in Brazil, Indonesia, Singapore and Thailand); installs over a
computer with ADB are not checked.

- Why: "It checks whether an app you install from outside the Play Store comes from a developer
  who registered with Google. Google puts it on the phone through system updates, and may put it
  back if it is removed. In most countries the check is not switched on yet, so it does nothing."
