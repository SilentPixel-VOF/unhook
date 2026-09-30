# Replacement cards: draft for review

Drafted 2026-09-30. **Nothing in this file is shipped.** Each card is a published claim, so the text
goes into `app/src/main/assets/replacements.json` only after the user has accepted it, and the
entry's `reviewed` date moves then (PROGRESS.md, 2026-09-30). Delete this file when the last card
has moved.

How to review: strike, change or accept each card. Under every card, **Checked** lists what was
read at the source on 2026-09-30 and **From memory** lists what was not, so a claim's footing is
visible. Every link below answered on 2026-09-30. Settings paths differ per phone, so the steps
name the screen and say "search Settings for ..." where the path is not the same everywhere.

The effort bands are the ones already reviewed. Where the draft suggests another band, it says so.

## Questions that came out of drafting

1. **Keep: Joplin has no import for Google Keep of its own.** Its documentation lists Evernote,
   Markdown and OneNote; Keep goes through a community plugin on the desktop app. Standard Notes
   documents a Keep import. The draft puts Standard Notes first and says this about Joplin. Keep
   that order, or drop Joplin?
2. **Chrome: is "about 5 minutes" still right?** Installing and setting the default is 5 minutes.
   Bookmarks cannot move on the phone: Mozilla's own answer is a computer and Firefox Sync. The
   draft keeps 5 minutes and says the bookmarks step is optional and takes longer. The other choice
   is 15 minutes.
3. **Gmail, Photos, Drive: the band covers starting, not finishing.** Proton's import runs in the
   background, and telling every sender a new address takes weeks. The cards say so in the steps.
   Is that enough, or should the row say "about an hour, then over time"?
4. **Firefox on F-Droid is called Fennec F-Droid.** The card says so beside the link. Brave, Proton
   Mail and Proton Drive are on neither F-Droid nor IzzyOnDroid, so they get a link to the
   project's site only.
5. **"Leave it" apps still weigh 3 points each**, so on the test phone the score cannot go below
   about 20 without disabling things the cards advise against. Two honest options: keep the points
   (the app is Google's, and the card explains why it stays), or give a "leave it" verdict 0 points
   and say so on the row. This amends the scoring decision, so it is yours.
6. **The Play Store needs an effort band** if it gets alternatives (the draft says 15 minutes). It
   keeps its 8 points as a core service either way.
7. **Two more names worth a look**, not in the reviewed set: LibreTube for YouTube and Thunderbird
   for Gmail (it keeps the Gmail account and only swaps the app). Both are on F-Droid. Not drafted.
8. **An evidence line the scan could add**: three of the apps below request no internet access
   (Tags, Google Location History, Google One Time Init). "Does not ask for internet access" would
   be shown evidence for a "leave it" verdict. It needs no permission. Not built.

---

## Part 1: the 13 apps with a swap

### Chrome (`com.android.chrome`) · about 5 minutes

**Why:** When you are signed in to Chrome with sync on, your history, bookmarks and passwords are
stored in your Google account. A browser from someone else keeps your browsing out of it.

**Alternatives**

- **Firefox.** From Mozilla. Takes extensions, including content blockers. On F-Droid it is
  published as Fennec F-Droid, a build of Firefox without Mozilla's proprietary parts.
  - F-Droid: https://f-droid.org/packages/org.mozilla.fennec_fdroid/
  - Site: https://www.mozilla.org/firefox/browsers/mobile/android/
- **Brave.** Built on the same engine as Chrome, and blocks ads and trackers without setup. Not on
  F-Droid.
  - Site: https://brave.com/

**Steps**

1. Install one of them.
2. Make it your default browser: search Settings for "Default apps", then choose it under Browser
   app.
3. Bookmarks (optional, and it needs a computer): Firefox for Android cannot import from Chrome.
   On a computer, sign in to Chrome, import its bookmarks into Firefox, sign in to a Mozilla
   account there and in Firefox on the phone, and let them sync.
4. Passwords: export them from Chrome (Settings, Google Password Manager, Settings, Export
   passwords) and import the file into a password manager. Delete the file afterwards: it is not
   encrypted.

**When Chrome is disabled:** Links open in your new browser. On Android 8 and 9, Chrome also draws
web pages inside other apps; Android System WebView takes that over.

- Checked: Mozilla Support says there is no direct import on Android and describes the computer
  route.
- From memory: Chrome's export path; Brave's description; the Android 8 and 9 WebView behaviour.

### Gboard (`com.google.android.inputmethod.latin`) · about 5 minutes

**Why:** A keyboard sees everything you type, in every app. Gboard can use the internet. HeliBoard
cannot: it asks for no internet permission.

**Alternatives**

- **HeliBoard.** Works offline only. Suggestions and spell check come from dictionaries you add.
  Glide typing needs a closed-source library that is not included.
  - F-Droid: https://f-droid.org/packages/helium314.keyboard/
  - Site: https://github.com/Helium314/HeliBoard
- **FlorisBoard.** In beta. Current releases have no word suggestions or spell check.
  - F-Droid: https://f-droid.org/packages/dev.patrickgold.florisboard/
  - Site: https://florisboard.org/

**Steps**

1. Install one of them and open it: it walks you through switching it on.
2. Android warns that the keyboard can collect what you type. That warning is shown for every
   keyboard.
3. Choose it as the keyboard in use: tap the keyboard icon that appears while typing, or search
   Settings for "On-screen keyboard".
4. Restart the phone once and check that you can type your PIN or password with it.
5. Only then disable Gboard. Never disable the only keyboard on the phone.

**When Gboard is disabled:** Voice typing through Gboard stops. Words Gboard learned do not move
to the new keyboard.

- Checked: HeliBoard's and FlorisBoard's own READMEs for the statements above.
- From memory: that Gboard's learned words do not carry over; the restart advice is caution, not a
  known defect.

### YouTube (`com.google.android.youtube`) · about 5 minutes

**Why:** The YouTube app is signed in to your Google account, so what you watch and search for is
kept with it.

**Alternatives**

- **NewPipe.** Plays YouTube without an account and without ads. Subscriptions and history stay on
  the phone. It cannot comment or like.
  - F-Droid: https://f-droid.org/packages/org.schabi.newpipe/
  - Site: https://newpipe.net/

**Steps**

1. Install NewPipe.
2. To bring your subscriptions: in a browser, open https://takeout.google.com/ , deselect
   everything, select YouTube, and inside it only "subscriptions". Create the export and download
   it.
3. In NewPipe, open Subscriptions, tap "Import from", choose YouTube, and pick the downloaded .zip
   file.
4. Playlists and watch history do not come along.

**When YouTube is disabled:** YouTube links open in NewPipe or in your browser.

- Checked: NewPipe's FAQ for the import steps and what is not imported.
- From memory: that NewPipe cannot comment or like.

### Messages (`com.google.android.apps.messaging`) · about 5 minutes

**Why:** Google Messages adds RCS chats on top of SMS, and those run through Google's servers.

**Alternatives**

- **Fossify Messages.** SMS and MMS only, no ads, no internet permission needed for texting.
  - F-Droid: https://f-droid.org/packages/org.fossify.messages/
  - Site: https://www.fossify.org/

**Steps**

1. In Google Messages, turn RCS chats off first (Settings, RCS chats). Otherwise messages from
   people who also use it may keep going out as chats and not reach you.
2. Install Fossify Messages and open it. Android asks whether it may be the default SMS app: say
   yes.
3. Your SMS and MMS are already there. Android stores them, not the app.
4. RCS chats are not stored that way and do not come along.

**When Messages is disabled:** Nothing else changes once another app is the default SMS app.

- Checked: nothing at a source. Not installed on the test phone, and the package name is unconfirmed.
- From memory: all of it. **"no internet permission needed for texting" should go unless checked.**

### Phone (`com.google.android.dialer`) · about 5 minutes

**Why:** Google's Phone app can look up callers and screen spam with Google's services.

**Alternatives**

- **Fossify Phone.** A plain dialer with no ads.
  - F-Droid: https://f-droid.org/packages/org.fossify.phone/
  - Site: https://www.fossify.org/

**Steps**

1. Install Fossify Phone and open it. Android asks whether it may be the default phone app: say
   yes.
2. Your call history is already there. Android stores it, not the app.
3. Call yourself from another phone, and make one call out, before you disable Google's Phone app.

**When Phone is disabled:** Google's caller ID and spam screening stop.

- Checked: nothing at a source. Not installed on the test phone, and the package name is unconfirmed.
- From memory: all of it.

### Maps (`com.google.android.apps.maps`) · about 15 minutes

**Why:** Signed in, Google Maps keeps your searches and the places you look up with your Google
account, and can keep a timeline of where you have been.

**Alternatives**

- **Organic Maps.** Offline maps made from OpenStreetMap. No ads. No live traffic.
  - F-Droid: https://f-droid.org/packages/app.organicmaps/
  - Site: https://organicmaps.app/
- **OsmAnd.** Also OpenStreetMap, with more detail and more settings to learn. On F-Droid it is
  published as OsmAnd~.
  - F-Droid: https://f-droid.org/packages/net.osmand.plus/
  - Site: https://osmand.net/

**Steps**

1. Install one of them and download the map of your region inside the app.
2. To bring your saved places: in a browser, open https://takeout.google.com/ , deselect
   everything, select "Saved" and "Maps (your places)", create the export and download it.
3. Unpack it. In Organic Maps, open Bookmarks and tracks, tap "Import bookmarks and tracks" and
   choose the folder. It reads KML, KMZ, GPX and GeoJSON files.
4. Reviews, photos and your timeline stay with Google.

**When Maps is disabled:** Address links open in your new maps app once you choose it. Apps that
show a Google map inside themselves still do: that comes from Play services.

- Checked: Organic Maps' FAQ for the import steps and formats.
- From memory: what Takeout's Maps export contains and whether every file in it imports cleanly
  (not tried); "No live traffic"; the OsmAnd description; the embedded-maps sentence.

### Contacts (`com.google.android.contacts`) · about 15 minutes

**Why:** Google Contacts keeps your address book in your Google account.

**Alternatives**

- **Fossify Contacts.** Keeps contacts on the phone, with no ads.
  - F-Droid: https://f-droid.org/packages/org.fossify.contacts/
  - Site: https://www.fossify.org/

**Steps**

1. In Google Contacts, export everything to a .vcf file (Fix and manage, Export to file).
2. Install Fossify Contacts, open its menu, choose "Import contacts from a .vcf file" and store
   them on the phone, not in the Google account.
3. Check that the count matches.
4. Then turn off contact sync for the Google account: search Settings for "Accounts", open the
   Google account, and switch Contacts off. The copies that lived in the account disappear from the
   phone; the imported ones stay.

**When Contacts is disabled:** Nothing else changes once another contacts app is installed.

- Checked: nothing at a source. Not installed on the test phone, and the package name is unconfirmed.
- From memory: all of it, including both menu paths.

### Google Authenticator (`com.google.android.apps.authenticator2`) · about 15 minutes

**Why:** Google Authenticator can copy your codes to your Google account. Aegis keeps them in an
encrypted vault on the phone, with backups you control.

**Alternatives**

- **Aegis Authenticator.** Encrypted vault, backups to a file, imports from other authenticator
  apps.
  - F-Droid: https://f-droid.org/packages/com.beemdevelopment.aegis/
  - Site: https://getaegis.app/

**Steps**

1. Install Aegis and set a password for its vault.
2. In Google Authenticator, open the menu, choose "Transfer accounts", then "Export accounts". It
   shows one or more QR codes.
3. In Aegis, choose Import, then Google Authenticator, and scan the codes. The codes are on the
   same screen you need to scan with, so show them to a second phone running Aegis, or add each
   account again at the service itself.
4. Sign in somewhere with a code from Aegis, for every account, before you remove anything.
5. Make a backup of the Aegis vault and keep it off the phone.

**When Google Authenticator is removed:** Any account you did not move is locked out. Check step 4
twice.

- Checked: Aegis' README lists Google Authenticator among its imports.
- From memory: the export path in Google Authenticator and the QR route in Aegis. **Step 3 should
  be tried on a phone before it ships.**

### Gmail (`com.google.android.gm`) · about an hour

**Why:** Gmail is a Google account with your mail in it. Leaving it means a new address with
another provider, not only another app.

**Alternatives**

- **Proton Mail.** Encrypted mail from Switzerland, with a free plan. Its import tool copies mail,
  contacts and calendars from Google. The Android app is not on F-Droid.
  - Site: https://proton.me/mail
- **Tuta.** Encrypted mail from Germany, with a free plan. Importing old mail is a feature of its
  paid plans.
  - F-Droid: https://f-droid.org/packages/de.tutao.tutanota/
  - Site: https://tuta.com/

**Steps** (for Proton Mail)

1. Create the account and install the app.
2. In a browser, sign in at mail.proton.me and open Settings, All settings, Import via Easy Switch.
   Choose Google, select Emails, Contacts and Calendars, and grant the access it asks for. The
   import runs in the background.
3. In Gmail's settings on the web, forward new mail to the new address, so nothing is missed.
4. Change your address at the accounts that matter, starting with banks and government. This is
   the long part: expect weeks, not an hour.
5. When mail to the old address has dried up, disable the Gmail app.

**When Gmail is disabled:** Mail still arrives in the Google account; you just no longer see it on
the phone. Keep the forwarding on.

- Checked: Proton's support pages for the Easy Switch path and what it imports; Tuta's own posts
  for the import being limited to paid plans (in beta when written, so **check the current state**).
- From memory: Gmail's forwarding; that Proton's Android app is outside F-Droid was checked only as
  "no page on F-Droid or IzzyOnDroid".

### Calendar (`com.google.android.calendar`) · about an hour

**Why:** Google Calendar keeps your appointments in your Google account.

**Alternatives**

- **Fossify Calendar.** Keeps events on the phone and imports .ics files.
  - F-Droid: https://f-droid.org/packages/org.fossify.calendar/
  - Site: https://www.fossify.org/
- **Etar.** Shows the calendars stored on the phone, including ones a sync app brings in.
  - F-Droid: https://f-droid.org/packages/ws.xsoh.etar/
  - Site: https://github.com/Etar-Group/Etar-Calendar

**Steps**

1. In a browser, open calendar.google.com, then Settings, Import and export, Export. You get a
   .zip with one .ics file per calendar.
2. Install Fossify Calendar, open its menu, choose "Import events from an .ics file" and pick each
   file.
3. Check a few dates you know.
4. Turn off calendar sync for the Google account: search Settings for "Accounts", open the Google
   account, and switch Calendar off.
5. If you want the calendar on more than one device, you need a calendar service that is not
   Google's, and DAVx5 to sync it: https://f-droid.org/packages/at.bitfire.davdroid/

**When Calendar is disabled:** Invitations sent to your Gmail address still land in the Google
calendar, where you no longer look. Tell people your new address first.

- Checked: nothing at a source beyond the links.
- From memory: Google's export path, Fossify's import menu, Etar's description.

### Keep notes (`com.google.android.keep`) · about an hour

**Why:** Keep stores your notes in your Google account, unencrypted to Google.

**Alternatives**

- **Standard Notes.** Encrypted notes that sync through its own account, with a free plan. It has
  an import for Google Keep.
  - F-Droid: https://f-droid.org/packages/com.standardnotes/
  - Site: https://standardnotes.com/
- **Joplin.** Notes in Markdown, on the phone or synced to a place you choose. It has no Keep
  import of its own: that takes a community plugin in its desktop app.
  - F-Droid: https://f-droid.org/packages/net.cozic.joplin/
  - Site: https://joplinapp.org/

**Steps** (for Standard Notes)

1. In a browser, open https://takeout.google.com/ , deselect everything, select Keep, create the
   export and download it. Unpack it.
2. In Standard Notes, open the Account menu, choose Import, then Google Keep.
3. Select all the .html files in the Keep folder (not the .json files).
4. Check that your notes and lists arrived before you delete anything in Keep.

**When Keep is disabled:** Notes stay in your Google account until you delete them there.

- Checked: Standard Notes' help page for the import; Joplin's import documentation, which lists
  Evernote, Markdown and OneNote only.
- From memory: "unencrypted to Google" (**reword or drop unless sourced**); whether the import
  runs in the Android app or only on web and desktop.

### Photos (`com.google.android.apps.photos`) · about half a day

**Why:** Google Photos uploads your pictures to your Google account, where Google can analyse
them.

**Alternatives**

- **Ente Photos.** Encrypted cloud storage for photos, paid beyond a small free plan. Imports a
  Google Takeout export with its dates, albums and favourites.
  - F-Droid: https://f-droid.org/packages/io.ente.photos.fdroid/
  - Site: https://ente.io/
- **Immich.** The same idea on a server you run yourself. Only a fit if you have one.
  - F-Droid: https://f-droid.org/packages/app.alextran.immich/
  - Site: https://immich.app/

**Steps** (for Ente Photos)

1. On a computer, open https://takeout.google.com/ , deselect everything, select Google Photos,
   choose .zip, create the export and download every part. A large library takes Google hours to
   prepare.
2. Unpack all parts into one folder.
3. In the Ente desktop app, click Upload, choose "Google takeout" and pick the folder.
4. Install Ente on the phone and check that albums and dates are right.
5. In Google Photos, turn Backup off. Your pictures stay in the Google account until you delete
   them there; do that only when you trust the copy.

**When Photos is disabled:** New pictures are no longer uploaded to Google. The phone's own gallery
app still shows what is on the phone.

- Checked: Ente's migration guide for steps 1 to 3 and what is preserved.
- From memory: "where Google can analyse them" (**reword or drop unless sourced**); Immich's
  description; the Backup switch; "the phone's own gallery" assumes the phone has one.

### Drive (`com.google.android.apps.docs`) · about half a day

**Why:** Drive keeps your files in your Google account.

**Alternatives**

- **Nextcloud.** File storage on a server you run or rent from a provider. The app is on F-Droid.
  - F-Droid: https://f-droid.org/packages/com.nextcloud.client/
  - Site: https://nextcloud.com/
- **Proton Drive.** Encrypted storage from Proton, with a free plan. Not on F-Droid.
  - Site: https://proton.me/drive

**Steps**

1. On a computer, open https://takeout.google.com/ , deselect everything, select Drive, create the
   export and download every part.
2. Google Docs, Sheets and Slides arrive converted to office files. Open a few to check them.
3. Files that other people shared with you are not in the export. Download the ones you need by
   hand.
4. Upload the folder to the new storage from the computer, then install its app on the phone.
5. Delete from Drive only when the copy is complete.

**When Drive is disabled:** Drive links open in the browser. Files stay in the Google account until
you delete them there.

- Checked: nothing at a source beyond the links.
- From memory: steps 2 and 3, and both descriptions.

---

## Part 2: the 22 Google apps on the test phone without a swap

Three verdicts. **Swap** has alternatives like Part 1. **Can be disabled** says what you lose.
**Leave it** says why. The labels are the ones the test phone shows. "Internet: no" is what the
package itself requests on the test phone (read with `dumpsys package`, 2026-09-30).

### Core services (8 points each)

**Google Play Store (`com.android.vending`) · Swap · about 15 minutes (proposed)**

- Why: The Play Store ties every install and update to your Google account.
- Alternatives:
  - **F-Droid.** A catalogue of free and open source apps. Installed from its own site.
    Site: https://f-droid.org/
  - **Aurora Store.** Installs apps from Google Play without your own Google account. Paid apps
    still need the account that bought them.
    F-Droid: https://f-droid.org/packages/com.aurora.store/ · Site: https://auroraoss.com/
- Steps: 1. Install F-Droid from its site; Android asks you to allow your browser to install apps.
  2. Install Aurora Store from F-Droid. 3. Look up each app you rely on in one of the two before
  you disable the Play Store.
- When disabled: apps stop updating through Google Play, and in-app purchases and paid-app licence
  checks can fail.
- From memory: all of it. The Aurora sentence about paid apps needs a source.

**Google (`com.google.android.googlequicksearchbox`) · Can be disabled**

- You lose the Google search bar on the home screen, Google Assistant, the news feed beside the
  home screen and Lens.
- From memory: all of it; which of these an Oppo home screen uses was not tried.

**Google Play services (`com.google.android.gms`) · Do this last**

- Many apps from other companies lean on it: for notifications, for finding your location quickly,
  for signing in with Google, for maps inside the app. The list "Apps that use Google Play
  services" further down the results shows which of yours do. Unhook cannot yet say which of them
  stop working without it, so swap and disable everything else first. Many phones grey out Disable
  for it.
- From memory: the list of what apps use it for. The per-app verdict is on the backlog.

**Google Services Framework (`com.google.android.gsf`) · Do this last**

- It belongs with Google Play services: the two share one identity on the phone. Treat them as
  one, and leave it until Play services go.
- Checked: on the test phone both packages run under the shared user `com.google.uid.shared`.

### Can be disabled (3 points each)

| App | Package | What you lose | Footing |
| --- | --- | --- | --- |
| Android Auto | `com.google.android.projection.gearhead` | The phone on a car's display. Nothing, if you never plug it into a car. | From memory |
| Digital Wellbeing | `com.google.android.apps.wellbeing` | Screen time figures, app timers, bedtime mode. | From memory |
| Google Play Services for AR | `com.google.ar.core` | Augmented reality in apps that use it. | From memory |
| Sound Amplifier | `com.google.android.accessibility.soundamplifier` | Its sound boosting through headphones. Keep it if you use it. | From memory |
| Market Feedback Agent | `com.google.android.feedback` | Sending feedback and crash reports to Google from Google's apps. | From memory |
| Print Service Recommendation Service | `com.google.android.printservice.recommendation` | Suggestions for which print plug-in to install. Printing itself stays. | From memory |
| Data restore tool | `com.google.android.apps.restore` | Copying data from an old phone during setup. Nothing, once the phone is set up. | From memory |
| Google Contacts Sync | `com.google.android.syncadapters.contacts` | Contacts stop syncing with your Google account. Export them first (see Contacts). | From memory |
| Speech Recognition and Synthesis from Google | `com.google.android.tts` | The voice that reads text aloud, including spoken directions and the screen reader's voice. Keep it if anything on the phone speaks to you. | From memory |

### Leave it (3 points each)

| App | Package | Why | Footing |
| --- | --- | --- | --- |
| Android System WebView | `com.google.android.webview` | Other apps use it to show web pages inside themselves, and its updates fix security holes. Disabling it breaks those apps. | From memory |
| Android Accessibility Suite | `com.google.android.marvin.talkback` | The screen reader and other accessibility tools. It only does something when you switch one of them on. Disable it only if you are sure nobody using this phone needs it. | From memory |
| Android Setup | `com.google.android.setupwizard` | It runs when the phone is first set up and after a reset. | From memory |
| ConfigUpdater | `com.google.android.configupdater` | It receives small system updates, such as security settings, between Android versions. | From memory, and the weakest of these |
| Tags | `com.google.android.tag` | It shows what is on an NFC tag you tap. It asks for no internet access. | Internet: no (checked on the test phone); the rest from memory |
| Google One Time Init | `com.google.android.onetimeinitializer` | It ran once when the phone was first started. It asks for no internet access. | Internet: no (checked); the rest from memory |
| Google Location History | `com.google.android.gms.location.history` | A small part of the location timeline. It asks for no internet access. The timeline itself is switched off in your Google account, not here. | Internet: no (checked); the rest from memory |

### No advice yet (stays unreviewed unless you know better)

| App | Package | Why no verdict |
| --- | --- | --- |
| Google Partner Setup | `com.google.android.partnersetup` | I cannot say from a source what breaks without it. |
| Device setup | `com.google.android.apps.work.oobconfig` | The same. It appears to belong to setting up a phone for work. |

## What happens after review

- Accepted cards move into `replacements.json` in the agreed shape (`why`, `alternatives` with
  links, `steps`, `whenDisabled`), and `reviewed` takes the day you accepted them.
- The "Checked" and "From memory" notes do not ship. A claim still marked "from memory" when you
  accept it is accepted on your word, so strike what you would not sign.
- Tests that come with the data: every link is `https` and on a reviewed host list, every entry has
  a why and at least one step, no alternative is a Google app, and each verdict is one of the
  three.
