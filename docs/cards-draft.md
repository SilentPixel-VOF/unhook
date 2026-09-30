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

33 entries moved into the data file on 2026-09-30 (7 swaps, 18 to disable, 8 to leave), and the
seven swaps' steps, RustDesk's tracking sentence and Docs and Sheets at about 15 minutes followed
the same day on the user's acceptance. The drafts with every claim's footing are in this file's
history (commits 4625515 and d60ad4a). What the steps say that nobody has watched happen, to
check when a phone allows it:

- Files by Google: moving files out of the Safe folder (from Google's help page).
- Translate: exporting saved translations at translate.google.com (from Google's help page;
  Android has no export).
- Docs and Sheets: opening files with Collabora's folder icon (adb cannot put a file in the
  Oppo's Test profile's storage). Collabora's blog gives the repository at collaboraonline.com,
  which redirects, and F-Droid refuses the redirect: if the address in the steps ever moves,
  check it in F-Droid, not in a browser.
- Remote Desktop: installing RustDesk on a computer (by the user's choice), and connecting past
  the Remote ID field (the password step is from RustDesk's documentation).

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
