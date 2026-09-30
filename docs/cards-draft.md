# Replacement cards: what is still in draft

Updated 2026-09-30, after the user's review. The reviewed cards now live in
`app/src/main/assets/replacements.json` (29 entries; LibreTube and Thunderbird were accepted and added the same day). **Nothing in this file is shipped.** A text
moves into the data file only after the user has accepted it, and the entry's `reviewed` date
moves then. Delete this file when the last item below is gone.

## 1. Steps for Messages, Phone and Contacts

All three were walked through on 2026-09-30 on the second test phone (a stock Motorola edge 60
fusion, Android 16, Google Messages, Phone and Contacts as shipped, Fossify Messages 1.9.1, Phone
1.11.1 and Contacts 1.6.0 from F-Droid). The texts below are corrected to what the phone showed,
and each says what was seen and what was not. They still wait for the user's review: until then
the cards ship the alternative and its links and say no checked steps exist yet. On acceptance,
move them over and take the entry off the list of swaps without steps in `ReplacementsTest`.

**Messages to Fossify Messages**

1. In Google Messages, open its settings, then "RCS chats", and switch "Turn on RCS chats" off.
   Confirm with "Turn off". Otherwise messages from people who also use it may keep going out as
   chats and not reach you.
2. Install Fossify Messages and open it. Android asks "Set Messages as your default SMS app?".
   Both apps are called Messages there: choose the one that is not marked "Current default", then
   "Set as default".
3. Your SMS and MMS are already there. Android stores them, not the app.
4. RCS chats are not stored that way and do not come along.

Seen: the settings entry and the switch (the settings screen was opened directly, so the way to
it from the conversation list was not walked); Google's own warning on switching off, "You will
be removed from all RCS group chats after 30 days", which the card should repeat; the default
prompt with two entries both named Messages; the conversation list filled in Fossify Messages
straight after. Not seen: step 4 (nobody compared the RCS chats), and the "otherwise" in step 1.

**Phone to Fossify Phone**

1. Install Fossify Phone and open it. Android asks "Set Phone as your default phone app?". Both
   apps are called Phone there: choose the one that is not marked "Current default", then "Set as
   default".
2. Your call history is already there, under "Call History". Android stores it, not the app.
3. Call yourself from another phone, and make one call out, before you disable Google's Phone app.

When disabled: Google's caller ID and spam screening stop.

Seen: the prompt, the role change, the call history filled. The user made the test calls of step
3, in and out, and both worked. Not seen: the "when disabled" sentence (Google's Phone app is
still enabled).

**Contacts to Fossify Contacts**

1. In Google Contacts, open the "Organise" tab and choose "Export to file". Tick every account
   you want to take along, tap "Export" and save the .vcf file.
2. Install Fossify Contacts and open it. In its menu choose "Settings", and at the bottom, under
   "Migrating", "Import contacts from a .vcf file". Pick the file you saved.
3. It then asks where to store them and may offer an account first: change that to "Phone
   storage", so they are not put back into an account.
4. Check that the count matches.
5. Then switch Contacts off in the sync options of your Google account. The copies that lived in
   the account disappear from the phone; the imported ones stay.

Seen: the tab is "Organise" on this phone (English, United Kingdom; "Fix and manage" was wrong),
the account checkboxes start empty and "Export" stays grey until one is ticked, the file held 126
entries for 126 contacts. In Fossify Contacts the import sits under Settings, not in the menu
itself, and its dialog preselected the WhatsApp account, with "Phone storage" further down the
list. Not seen: the import itself (cancelled, as the phone's contacts live in Tuta, WhatsApp and
Signal and would have been doubled), and steps 4 and 5, because no contact on this phone is kept
in a Google account.

## 2. Six apps at "No advice yet"

On the first test phone these are Google's, enabled, and no source I could find says what breaks
without them. They keep 3 points and their card shows the evidence and the Settings button only.
The Motorola has five of the six (not Device setup) and 28 more Google apps without advice, among
them Docs, Sheets, Translate, Clock, Calculator, Files by Google, Lens and Google One: 33 of its
54 checklist items.

| App | Package | What I would have guessed, unsourced |
| --- | --- | --- |
| Google Partner Setup | `com.google.android.partnersetup` | Nothing I can state. |
| Device setup | `com.google.android.apps.work.oobconfig` | Belongs to setting up a phone for work. |
| ConfigUpdater | `com.google.android.configupdater` | Receives small system updates between Android versions. |
| Google One Time Init | `com.google.android.onetimeinitializer` | Ran once at first start. Its manifest asks for no internet access. |
| Google Location History | `com.google.android.gms.location.history` | A part of the location timeline. Its manifest asks for no internet access. |
| Market Feedback Agent | `com.google.android.feedback` | Sends feedback and crash reports from Google's apps. |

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
