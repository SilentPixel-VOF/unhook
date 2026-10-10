# Unhook: Project Board

> Kanban-style progress board, in the shape of `../battery-passport/PROGRESS.md`. Claude reads
> this at the start of each session and updates it as work is completed. The spec lives in
> `Planning.md` (source of truth for scope and rules); where the Notes & Decisions below amend
> it, the decision log wins.
>
> **This board is a summary, not the record.** Full decision write-ups and finished history live
> in [`PROGRESS-archive.md`](PROGRESS-archive.md). `node scripts/check-board.mjs` enforces the
> shape (hook and CI). See "How to update this board" at the bottom.

_Last updated: 2026-10-11. On GitHub as `SilentPixel-VOF/unhook`, private. Every MVP feature is built: the scan with evidence, the score (140 points on the Oppo, 378 on the Motorola) and its history, the checklist with reviewed cards, the account step, a text export, a Play services verdict per app. The release build is reproducible. Next: the release items._

---

## 📋 Backlog

### Decisions for the user

- [ ] **Open source from day one, or not.** `Planning.md` recommends it for trust; the repository stays private until this is decided.
- [ ] **Partner with Plexus or Exodus**, or build overlapping data. Checked 2026-09-30: Exodus' tracker data is ODbL 1.0 (entries DbCL 1.0), code AGPL-3.0. Bundling a filtered copy needs attribution and that file under ODbL, not an open-source app; their code is not copied.

### MVP (`Planning.md`, "MVP scope")

- [ ] **Refresh the tracker list before each release**: save `/api/trackers`, run `scripts/build-google-trackers.mjs`, check on the phone.
- [ ] **Publish the tracker file before release**: the ODbL asks that a filtered copy be offered in machine-readable form; the repository is private.
- [ ] **Play services verdict, open ends**: ML Kit's speech recognition and Firebase-hosted custom models (`mlkit_linkfirebase`) stay unknown. The Oppo's OplusExSystemService stays "cannot tell" (renamed code), though its strings name only the advertising ID: judging renamed code by its strings would be a new rule, for the user.
- [ ] **Certificate list coverage**: read on an Oppo (Android 11) and a Motorola (Android 16); a Pixel and a Samsung are still to do. Google apps signed with a certificate not yet listed are missed silently and shown as another company's.
- [ ] **Cards still open** (`docs/cards-draft.md`): a few steps on the Messages, Phone, Contacts, Files, Translate, Docs, Sheets and Remote Desktop cards shipped on acceptance but were not seen on a phone.
- [ ] **Disable greyed out on the Oppo**: all 13 "disable it" apps in its Test profile, none of the 25 on the Motorola (2026-10-01). The row and card now say "if this phone allows it"; still open whether ColorOS or the secondary user causes it.
- [ ] **F-Droid release**: the listing is drafted in `fastlane/metadata/android/en-US/` for the user's review; no screenshots yet (they show a phone's apps). A Linux build matching ours waits on the open-source decision.

## 🔨 In Progress

_Nothing yet._

## 📌 Standing facts

- **No `INTERNET` permission, ever, without a recorded decision.** It is the product's privacy claim, and a dependency can add it silently at manifest merge.

## ✅ Done

- **Reproducible release build**: no Google dependency blob in the signing block; two clones built byte-identical signed APKs (`docs/reproducible-builds.md`, 2026-10-11).
- **Card review fixes**: YouTube, Gmail, Play Store, Docs, Sheets and Lens texts, no row label, `docs/cards.md`; the Play Store and YouTube cards on the Oppo, both themes (2026-10-02).
- **Lens's steps**: walked on the Oppo with Binary Eye and MakeACopy (QR from a picture, a searchable PDF, no internet permission), accepted, shipped; every swap has steps (2026-10-02).
- **Platforms and gaps on every alternative**: 36 alternatives, 20 with a "what it does not do" line; seen on the Gboard and Chrome cards on the Oppo (2026-10-01).
- **Cards from the user's list**: FUTO Keyboard for Gboard, Lens a swap, Clock, Messages and Wellbeing warnings checked against UAD-NG, the Verifier "leave it"; no app left without advice (2026-10-01).
- **The last scan survives closing the app**: reopens on its results with their date; the Oppo after a force-stop, both themes (2026-10-01).
- **Background parts and apps the phone won't disable**: 17 of the Oppo's 29 Google apps in a closed section, a box for greyed-out Disable; both themes (2026-10-01).
- **Search and filters on the checklist**: by name (package names with a dot), five filter chips that wrap, matches shown open; the Oppo, both themes (2026-10-01).
- **Evidence on the cards**: every row opens a card, findings as a sentence with their identifiers apart, the Evidence tab gone; the Oppo in both themes, the Motorola's replacements (2026-10-01).
- **Look and usability pass**: own green palette, a start screen with the promises, points badges on rows, the score's change in words; the Oppo, both themes (2026-10-01).
- **Verdict open ends**: FIDO, the rest of ML Kit and the Oppo gallery's Photos backup kit known; the Oppo's gallery now "parts may not work", score 140, both themes (2026-10-01).
- **Results in three tabs**: Checklist, Evidence (sections start closed) and Progress; app bars, cards with each app's own icon, a checkbox for the account step; the Oppo at 140, both themes (2026-10-01).

## 📝 Notes & Decisions

- **2026-10-11 · ML Kit's translation, entity extraction and digital ink need no Play services (they download their models from Google's servers themselves); AutoML labels and custom objects carry their model; ML Kit's generative AI is a part, through Google's AICore app.** Read from the libraries on Google's Maven; speech recognition and Firebase-hosted models stay unknown.

- **2026-10-02 · From the user's card review: rows carry no "open" label (the user's choice), phone-only swaps drop "Only on Android", Gmail and the Play Store say what takes longer than the band, and `docs/cards.md` holds every card's text** (`node scripts/build-cards.mjs`, checked in hook and CI).

- **2026-10-01 · Every alternative says where else it runs (empty: Android only) and, where it stood out, what the Google app does that it does not**, each checked against the project's own pages or the app's manifest; the user asked for both.

- **2026-10-01 · The last scan's apps are kept in the app's private files and the app reopens on them**, sorted and scored again, with the scan's date on the score card; amends "nothing has to survive the app closing" (2026-09-30).

- **2026-10-01 · Google apps with no drawer icon go to a closed "Background Google parts" section (not core services or default apps), and a ticked box on a card moves an app to "Can't change on this phone"**; every app keeps its points.

- **2026-10-01 · The checklist has a search by name and six filters (All, Swap, Disable, Trackers, Needs Google Play, and Uses the internet, added the same day on the user's request)**, one at a time; a package name is searched only when what is typed has a dot.

- **2026-10-01 · The app draws in a green family around the launcher tile (#1B4332)**, hand-picked and held to AA by `ContrastTest`, still no dynamic colour; the start screen lists the three promises with the button at the bottom.

- **2026-10-01 · The verdict knows FIDO (a part), ML Kit part by part (bundled needs nothing, the Play services form is a part) and Google Photos' backup kit (a part, through the Google Photos app)**; ML Kit translation, entity extraction, digital ink and custom models stay unknown.

- **2026-10-01 · Each app's evidence is on its card, and the Evidence tab is gone (amends the three tabs of the same day)**: every checklist row opens a card, other companies' apps included; disabled Google apps, replacements and the scan's notes close the checklist; two tabs, Checklist and Progress.

- **2026-09-30 · A Google app weighs 6 points for what it holds, not for having a swap**: `holdsData` on the 12 swaps whose why says the data is in the Google account; any other swap weighs 3. Amends the scoring decision (archive).

- **2026-09-30 · The user chose plainer wording for three verdict sentences**: Play Integrity, Google sign-in, and "Uses Google Play services for something Unhook does not recognise" in place of "Unhook cannot tell what it needs Google for".

- **2026-09-30 · An app that declares a push service of its own (a permission ending `.c2dm.permission.SEND`) is a replacement for Play services, whatever its name**, as ReVanced's GmsCore; Cronet from Play services is a part unless the app has its own, account tokens are sign-in, clearcut is measurement.

## 🧹 How to update this board

Carried over from battery-passport, where the board re-bloated to 42 KB in a week because prose
rules alone did not hold. `node scripts/check-board.mjs` is the gate; it states every limit in one
place.

- **Done** = one line: title + a short clause + date. Never a paragraph.
- **Notes & Decisions** = the decision, why, and the key identifiers, in one or two sentences. The
  **full write-up goes into `PROGRESS-archive.md` first**: the check fails if a date summarized
  here has no `- **<date> · …**` entry there.
- **Status lives in one place**: the "Last updated" line.
- When a phase finishes, roll its older Done lines and decision summaries into the archive.
- When a ⬜ in `Planning.md` is built, make it ✅ in the same commit.
