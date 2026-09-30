# Replacement cards: what is still in draft

Updated 2026-09-30, after the user's review. The reviewed cards now live in
`app/src/main/assets/replacements.json` (29 entries; LibreTube and Thunderbird were accepted and added the same day). **Nothing in this file is shipped.** A text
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

## 2. The 34 apps at "No advice yet": draft cards for review

Drafted 2026-09-30. Six are on the Oppo; the Motorola has five of those (not Device setup) and 28
more, 33 of its 54 checklist items. Until a card is accepted, each keeps 3 points and shows only
its evidence and the Settings button.

How to review: accept, change or strike each card. Under each one, **Footing** says where every
claim comes from:

- **Google**: Google's own help page, Play listing or blog, read on 2026-09-30.
- **Oppo**: read from the app's manifest or APK on the Oppo the same day.
- **UAD**: the Universal Android Debloater list (`uad_lists.json`, GPL-3.0). It is volunteers'
  notes, so it points at a risk but is not proof of one. No text is taken from it.
- **Tried on the Oppo**: disabled in its Test profile, the phone restarted, then the Google app,
  the Play Store, Chrome, the location settings and the camera opened with no crash and no error
  naming the part, and a scan dropped each from the checklist (148 to 136 points). Everything was
  enabled again afterwards (148). A few minutes of use, not a day.
- **Unverified**: not checked anywhere.

Only the apps marked "Tried on the Oppo" were disabled there. On the Motorola, the user's own
phone, only Google's Clock was disabled, for the alarm test on its card, and enabled again. Every link below answered on 2026-09-30. A SWAP
card has its steps drafted, but it ships with empty `steps` (the data file's rule for steps not
walked on a phone) until someone has walked them.

### Questions that came out of drafting

1. **Android Developer Verifier: a card, or "No advice yet"?** It checks whether apps you install
   from outside the Play Store come from a developer registered with Google. Google applies that
   from September 2026 in Brazil, Indonesia, Singapore and Thailand, and everywhere in 2027. Its
   help page says nothing about what happens when the app is disabled: installs might be blocked,
   or might be let through unchecked. Trying it now would prove nothing: Google does not enforce
   the check in the Netherlands yet, so a test here cannot show what disabling does once it does.
   The draft gives it a LEAVE card that only says what it is. The other choice is to leave it at
   "No advice yet".
2. **Five phone-network parts get LEAVE on thin footing** (Carrier Settings, SIM Manager, Operator
   setup, Wi-Fi Provisioner, ConfigUpdater). Each carries 1 point that way. It is the cautious
   choice: a phone that loses mobile data or an eSIM is worse off than one keeping a Google part.

### Apps with a swap (7)

#### Calculator (`com.google.android.calculator`) · SWAP · about 5 minutes · Motorola

**Why:** A calculator needs nothing from Google, and one without internet access cannot send
anything anywhere.

**Alternative:** **Fossify Calculator.** Works entirely offline and asks for no internet access.
F-Droid: https://f-droid.org/packages/org.fossify.math/

**Steps (not walked):** 1. Install it. 2. Disable Calculator from this card's Settings button.

- Footing: the "no internet access" claim is from its F-Droid page.

#### Clock (`com.google.android.deskclock`) · SWAP · about 5 minutes · Motorola

**Why:** Your alarms, timers and world clocks can live in an app that asks for nothing from
Google.

**Alternative:** **Fossify Clock.** Alarms, timers, a stopwatch and world clocks.
F-Droid: https://f-droid.org/packages/org.fossify.clock/

**Steps (not walked):** 1. Install it. 2. Set your alarms again in it: they do not move over.
3. Disable Clock from this card's Settings button.

- Footing: alarms not moving over is unverified (no import is listed on the F-Droid page).
- Tried on the Motorola, 2026-09-30: UAD warns that on some phones, without Google's Clock,
  alarms only vibrate. With Fossify Clock 1.6.0 from F-Droid and Google's Clock disabled, an alarm
  set for 22:31 went off on time over the lock screen and played as an alarm sound. Fossify fades
  the sound in: Android reported it muted for the first seconds, then the alarm volume rose to the
  phone's own 6 of 7. So the warning does not hold on this phone, and the step to test an alarm
  was dropped. Other phones were not tried. Whether Settings loses its alarm sound section (UAD's
  second symptom) was not looked at: the phone stayed locked.

#### Files by Google (`com.google.android.apps.nbu.files`) · SWAP · about 5 minutes · Motorola

**Why:** A file manager needs no internet access, so your files stay on the phone.

**Alternatives:**
- **Fossify File Manager.** Asks for no internet access, and can lock hidden files.
  F-Droid: https://f-droid.org/packages/org.fossify.filemanager/
- **Material Files.** F-Droid: https://f-droid.org/packages/me.zhanghai.android.files/

**Steps (not walked):** 1. Install one. 2. Disable Files by Google from this card's Settings
button. Your files stay where they are.

- Footing: Fossify's claims are from its F-Droid page. Material Files' page answered, but its
  description was not read, so it gets no note. "Files stay where they are" is unverified,
  though a file manager does not own the files it shows.

#### Translate (`com.google.android.apps.translate`) · SWAP · about 5 minutes · Motorola

**Why:** Google Translate sends what you translate to Google. An app that translates on the
phone keeps it there.

**Alternative:** **Offline Translator.** Translates text, pictures and PDF or ODT documents on
the phone, in 61 languages, using the translation models from Firefox. After a language is
downloaded, it needs no internet.
F-Droid: https://f-droid.org/packages/dev.davidv.translator/

**Steps (not walked):** 1. Install it. 2. Download the languages you use while you have a
connection. 3. Disable Translate from this card's Settings button.

- Footing: the F-Droid page for what it does and the language count; the Firefox models are from
  its source repository's description. "Google Translate sends what you translate to Google" is
  unverified as worded: Translate also has offline languages, so this may need softening to
  "can send".

#### Docs (`com.google.android.apps.docs.editors.docs`) · SWAP · about 5 minutes · Motorola

**Why:** Documents written in Docs are stored in your Google account. An office app that edits
files on the phone keeps them out of it.

**Alternative:** **Collabora Office.** Built on LibreOffice. Opens and edits Word, Excel and
PowerPoint files as well as ODF, and works without an account. It is in Collabora's own F-Droid
repository, not F-Droid's main one.
Site: https://www.collaboraoffice.com/

**Steps (not walked):** 1. Install it. 2. Move your documents out of Google Drive first: the
Drive card has the steps. 3. Disable Docs from this card's Settings button.

- Footing: Collabora's own blog (formats, open source, offline, its F-Droid repository). The
  band covers the swap only; moving the documents is the Drive card's work.

#### Sheets (`com.google.android.apps.docs.editors.sheets`) · SWAP · about 5 minutes · Motorola

The same card as Docs, with "spreadsheets" for "documents".

#### Remote Desktop (`com.google.chromeremotedesktop`) · SWAP · about 15 minutes · Motorola

**Why:** Chrome Remote Desktop connects through your Google account and Google's servers.
RustDesk needs no account and can run through a server you host yourself.

**Alternative:** **RustDesk.** Controls a computer from the phone and moves files between them.
F-Droid: https://f-droid.org/packages/com.carriez.flutter_hbb/
Site: https://rustdesk.com/

**Steps (not walked):** 1. Install RustDesk on the phone. 2. Install it on each computer you
reach from the phone (from its site). 3. Connect once to check. 4. Disable Remote Desktop from
this card's Settings button.

- Footing: RustDesk's F-Droid page. "Connects through your Google account" is unverified as
  worded, though Chrome Remote Desktop has you sign in with one.

### Apps to disable (18)

Each card is the `whenDisabled` sentence. Footing follows.

| App | Package | Phone | When disabled | Footing |
| --- | --- | --- | --- | --- |
| Android System Intelligence | `com.google.android.as` | Motorola | You lose the features it runs on the phone itself, such as Live Caption, smart text selection, app suggestions, recognising music playing nearby and keeping the screen on while you look at it. Keep it if you rely on Live Caption. | Google (Pixel help lists the features) |
| Private Compute Services | `com.google.android.as.oss` | Motorola | Android System Intelligence stops receiving updates to its features through it. | Google (security blog, 2021) |
| Android System Key Verifier | `com.google.android.contactkeys` | Motorola | You lose checking a contact's encryption keys in Google Messages and Contacts. | Google (help page) |
| Personal Safety | `com.google.android.apps.safetyhub` | Motorola | You lose car crash detection, safety check, emergency sharing and crisis alerts. Keep it if you count on any of them. | Google (Android help); UAD notes most features need a Google account |
| Switch Access | `com.google.android.accessibility.switchaccess` | Motorola | You lose Switch Access, which controls the phone with switches, a keyboard or face gestures instead of the touch screen. Keep it if anybody using this phone needs it. | Google (accessibility help) |
| Google One | `com.google.android.apps.subscriptions.red` | Motorola | You lose the app for managing your Google storage. Disabling it does not end a paid plan: cancel that first, in the app or under Subscriptions in the Play Store. | Google (Google One help, cancelling) |
| Google Play Games | `com.google.android.play.games` | Motorola | You lose the Play Games app. Game progress saved to your Google account stays there. | Google (Play help: only deleting Play Games data removes it) |
| Google TV | `com.google.android.videos` | Motorola | You can no longer watch films and shows bought on Google Play on this phone. They stay in your library. | Google (Play help) |
| Lens | `com.google.ar.lens` | Motorola | You lose Google Lens: searching with the camera. | Unverified wording; UAD rates it safe |
| YT Studio | `com.google.android.apps.youtube.creator` | Motorola | You lose managing a YouTube channel from this phone. The channel itself is not touched. | Unverified; UAD rates it safe |
| Cross-device services | `com.google.ambient.streaming` | Motorola | You lose using this phone's apps from a Chromebook. | Google's Play listing, as reported by 9to5Google |
| Google VR Services | `com.google.vr.vrcore` | Motorola | Apps for Google's Daydream VR headsets stop working. | Unverified; UAD names its Play listing |
| Search engine selector | `com.google.android.apps.setupwizard.searchselector` | Motorola | You lose the screen for choosing a search engine while setting up the phone. Nothing changes once the phone is set up. | UAD; the wording matches the reviewed Data restore tool card |
| Market Feedback Agent | `com.google.android.feedback` | both | When an app stops, you can no longer send Google a report about it for its developer. | Google (Android Developers blog, 2010); tried on the Oppo. The crash window itself was not seen: this Android shows none on a first crash, and ColorOS refused the setting that forces it |
| Google Location History | `com.google.android.gms.location.history` | both | Nothing that we could find. It holds no code that runs, only a name, an icon and permission to use your location. | Oppo: a 45 KB APK with 1.3 KB of code, no activities, services or receivers, asking for location in the background; UAD says the same; tried on the Oppo |
| Google One Time Init | `com.google.android.onetimeinitializer` | both | Nothing once the phone is set up: it does its work the first time the phone starts. | Oppo: one receiver, for the phone starting, and permission to switch other apps' parts on and off; tried on the Oppo, including a restart |
| Google Partner Setup | `com.google.android.partnersetup` | both | Nothing that you would notice, as far as we can tell. It tells Google which phone maker's deal your Google searches came through. | Oppo: RLZ and client ID parts in its manifest; Google's open-source blog for what RLZ is; tried on the Oppo, where Google search still worked |
| Carrier Services | `com.google.android.ims` | Motorola | You lose chat features (RCS) in Google Messages. | Google's Play listing. On the Motorola Android marks it as never launched, while its calls over 4G (the IMS connection) are up, so calls there do not go through it |


### Apps to leave (9, 1 point each)

| App | Package | Phone | Why | Footing |
| --- | --- | --- | --- | --- |
| Android Developer Verifier | `com.google.android.verifier` | Motorola | It checks that apps you install from outside the Play Store come from a developer registered with Google, where Google requires it. What disabling it does is not known yet. | Google (Android help, developer verification) |
| Device setup | `com.google.android.apps.work.oobconfig` | Oppo | It sets up phones that an employer manages. This phone does not allow it to be disabled. | Oppo: zero-touch activities in its manifest; Android refused `disable-user` ("protected package") and Settings greys out Disable |
| Carrier Settings | `com.google.android.carrier` | Motorola | It holds your carrier's settings. Disabling it can cost you mobile data. | UAD ("required for 4G") |
| SIM Manager | `com.google.android.euicc` | Motorola | It manages eSIMs. Without it you may not be able to add or switch an eSIM. | UAD; the eSIM role is in its package name (`euicc`) |
| Operator setup | `com.google.android.wfcactivation` | Motorola | Some carriers need it to turn on Wi-Fi calling. | UAD; unverified |
| Google Wi-Fi Provisioner | `com.google.android.apps.carrier.carrierwifi` | Motorola | It updates the settings for your carrier's Wi-Fi networks. | Google's update note as reported by 9to5Google (2022) |
| ConfigUpdater | `com.google.android.configupdater` | both | It installs updates to security data between Android updates, such as the certificate pins for secure connections and the emergency numbers. | UAD, which lists the update intents from Android's `ConfigUpdate` class; not read at Android's source |
| Device Health Services | `com.google.android.apps.turbo` | Motorola | It estimates how long the battery will last. Disabling it can break the phone's battery settings. | Google's Play listing for the estimates, via 9to5Google; UAD for the battery settings |
| Wallpaper and style | `com.google.android.apps.wallpaper` | Motorola | The phone's settings may use it to change the wallpaper. Disabling it can take that screen away. Your current wallpaper stays. | UAD |

Together: 7 swaps, 18 to disable and 9 to leave, 34 apps.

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
