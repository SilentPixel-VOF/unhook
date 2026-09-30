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
- Contacts: the import itself (cancelled, as this phone's contacts live in Tuta, WhatsApp and
  Signal and would have been doubled), the count check after an import, and switching Contacts
  off in the Google account's sync options: no contact on this phone is kept in a Google account.
  The tab is "Organise" on a phone set to English (United Kingdom); what it is called in other
  languages was not looked at.

## 2. The 34 apps that were at "No advice yet"

Drafted, tested and accepted on 2026-09-30, and 33 entries moved into the data file the same day
(7 swaps, 18 to disable, 8 to leave). The draft with every claim's footing and the tests behind
it is in this file's history (commit 4625515). Two wordings changed on the way in: three
"Nothing ..." sentences now start "You lose nothing ..." so they read under the card's "Can be
disabled" heading, and Device setup's "This phone does not allow it to be disabled" became "on
at least one of the phones we tried", since the card shows on every phone. What is still open:

- **The seven swaps' steps, drafted and walked on 2026-09-30, wait for the user's acceptance.**
  Walked on the Oppo's Test profile (Fossify Calculator 1.4.0, Fossify File Manager 1.6.1,
  Offline Translator 0.8.5, F-Droid 1.23.2, Collabora Office 26.04.3.1, RustDesk 1.4.9) and, for
  Clock, on the Motorola (Fossify Clock 1.6.0). "Not walked" marks what was not.

  - **Calculator:** 1. Install Fossify Calculator. There is nothing to move over: past
    calculations stay behind. (Walked: opens straight to the keypad, 7 × 6 = 42.)
  - **Clock:** 1. Install Fossify Clock. 2. Set your alarms again in it, and any timers and world
    clocks you use: they do not move over. (Walked: an alarm rang with Google's Clock disabled.)
  - **Files by Google:** 1. If you keep files in Files by Google's Safe folder, move them out
    first: open Safe folder, enter your PIN, press and hold the files, then tap More and Move out
    of Safe folder. Stay in Safe folder until it finishes. (Not walked: Google's help page.)
    2. Install Fossify File Manager. When it asks, allow it access to all files: a file manager
    needs that to show them. (Walked: it asks at first start and opens the setting.)
  - **Translate:** 1. To keep your saved translations, export them first on a computer: at
    translate.google.com, click Saved, then Export to Google Sheets. (Not walked: Google's help
    page; Android has no export.) 2. Install Offline Translator. 3. Download each language you
    use while on Wi-Fi: a language takes about 45 to 80 MB. After that, translating works without
    internet. (Walked: Dutch, 79 MB, translated with Wi-Fi and mobile data off.)
  - **Docs and Sheets:** 1. Move your documents (spreadsheets) out of Google Drive first: the
    Drive card has the steps. 2. Install F-Droid if you do not have it. In F-Droid, open Settings,
    then Repositories, tap the + button and choose Enter repository URL manually. Enter
    https://www.collaboraoffice.com/downloads/fdroid/repo/ and tap Add, then Add repository.
    3. Install Collabora Office from it, not Collabora Office Snapshot. The first time, Android
    asks whether F-Droid may install apps: tap Settings and allow it. 4. Open a few of your files
    with the folder icon to check them. (Walked 2 and 3; 4 not walked: adb cannot put a file in
    the Test profile's storage. Collabora's blog gives the address at collaboraonline.com, which
    now redirects, and F-Droid refuses the redirect with "Error connecting to the repository".)
  - **Remote Desktop:** 1. Install RustDesk on each computer you reach from the phone, from
    rustdesk.com. (Not walked, by the user's choice.) 2. Install RustDesk on the phone from
    F-Droid. 3. Enter the ID that RustDesk shows on the computer under Remote ID, tap the arrow,
    and enter the password it shows. (Walked up to the Remote ID field; the password is from
    RustDesk's documentation.) 4. To use a server of your own, enter it under Settings, ID/Relay
    server, on the phone and on each computer. (Walked: the setting is there.)

- **RustDesk's note should say what F-Droid says.** F-Droid marks it with the Tracking
  anti-feature: it connects to its developer's site and sends the date it starts, the device's IP
  address and details, session times and RustDesk IDs. Proposed note: "Controls a computer from
  the phone and moves files between them. It is installed on the computer too. F-Droid marks it
  as reporting to its developer: the device's IP address and details, and when sessions start
  and how long they last."
- **Docs and Sheets could move from about 5 minutes to about 15**: adding a repository and a
  255 MB download.
- **Android Developer Verifier stays at "No advice yet"** (the user's decision): Google does not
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
