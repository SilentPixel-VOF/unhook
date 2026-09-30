# Replacement cards: what is still in draft

Updated 2026-09-30, after the user's review. The reviewed cards now live in
`app/src/main/assets/replacements.json` (29 entries). **Nothing in this file is shipped.** A text
moves into the data file only after the user has accepted it, and the entry's `reviewed` date
moves then. Delete this file when the last item below is gone.

## 1. Two alternatives waiting for the user's review

Asked for on 2026-09-30, to be shown before they ship. Both links answered that day, and both
notes are taken from the apps' own descriptions on F-Droid.

**LibreTube, on the YouTube card (second, after NewPipe)**

- Note: "Plays YouTube without a Google account. It can sync your subscriptions and playlists
  between devices through a Piped account."
- F-Droid: https://f-droid.org/packages/com.github.libretube/
- Site: https://libretube.dev/ (a new host for the list in `ReplacementsTest`)

**Thunderbird, on the Gmail card (third, after Proton Mail and Tuta)**

- Note: "An open source mail app that works with your existing Gmail account. It swaps the app,
  not where your mail lives: a first step if you are not ready for a new address."
- F-Droid: https://f-droid.org/packages/net.thunderbird.android/
- Site: https://www.thunderbird.net/mobile/ (a new host for the list in `ReplacementsTest`)
- Open point: the Gmail card's steps are for Proton Mail. With Thunderbird there, the card should
  say that choosing it means only steps "install it, add your Gmail account, disable the Gmail
  app". That sentence needs writing and review too.

## 2. Steps for Messages, Phone and Contacts

None of the three is on the test phone, so these steps are from memory and the package names
(`com.google.android.apps.messaging`, `com.google.android.dialer`, `com.google.android.contacts`)
are unconfirmed. The cards ship the alternative and its links and say no checked steps exist yet.
Walk each through on a phone that has the app, correct it, then move it over and take the entry
off the list in `ReplacementsTest`.

**Messages to Fossify Messages**

1. In Google Messages, turn RCS chats off first (Settings, RCS chats). Otherwise messages from
   people who also use it may keep going out as chats and not reach you.
2. Install Fossify Messages and open it. Android asks whether it may be the default SMS app: say
   yes.
3. Your SMS and MMS are already there. Android stores them, not the app.
4. RCS chats are not stored that way and do not come along.

**Phone to Fossify Phone**

1. Install Fossify Phone and open it. Android asks whether it may be the default phone app: say
   yes.
2. Your call history is already there. Android stores it, not the app.
3. Call yourself from another phone, and make one call out, before you disable Google's Phone app.

When disabled: Google's caller ID and spam screening stop.

**Contacts to Fossify Contacts**

1. In Google Contacts, export everything to a .vcf file (Fix and manage, Export to file).
2. Install Fossify Contacts, open its menu, choose "Import contacts from a .vcf file" and store
   them on the phone, not in the Google account.
3. Check that the count matches.
4. Then switch Contacts off in the sync options of your Google account. The copies that lived in
   the account disappear from the phone; the imported ones stay.

## 3. Six apps at "No advice yet"

On the test phone these are Google's, enabled, and no source I could find says what breaks
without them. They keep 3 points and their card shows the evidence and the Settings button only.

| App | Package | What I would have guessed, unsourced |
| --- | --- | --- |
| Google Partner Setup | `com.google.android.partnersetup` | Nothing I can state. |
| Device setup | `com.google.android.apps.work.oobconfig` | Belongs to setting up a phone for work. |
| ConfigUpdater | `com.google.android.configupdater` | Receives small system updates between Android versions. |
| Google One Time Init | `com.google.android.onetimeinitializer` | Ran once at first start. Its manifest asks for no internet access. |
| Google Location History | `com.google.android.gms.location.history` | A part of the location timeline. Its manifest asks for no internet access. |
| Market Feedback Agent | `com.google.android.feedback` | Sends feedback and crash reports from Google's apps. |

## 4. Claims that were softened or dropped, for the record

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
