# Unhook: Project Board

> Kanban-style progress board, in the shape of `../battery-passport/PROGRESS.md`. Claude reads
> this at the start of each session and updates it as work is completed. The spec lives in
> `Planning.md` (source of truth for scope and rules); where the Notes & Decisions below amend
> it, the decision log wins.
>
> **This board is a summary, not the record.** Full decision write-ups and finished history live
> in [`PROGRESS-archive.md`](PROGRESS-archive.md). `node scripts/check-board.mjs` enforces the
> shape (hook and CI). See "How to update this board" at the bottom.

_Last updated: 2026-10-01. On GitHub as `SilentPixel-VOF/unhook`, private. Every MVP feature is built: the scan with evidence, the score (140 points on the Oppo, 395 on the Motorola) and its history, the checklist with reviewed cards, the account step, a text export, a Play services verdict per app. Next: the release items._

---

## 📋 Backlog

### Decisions for the user

- [ ] **Open source from day one, or not.** `Planning.md` recommends it for trust; the repository stays private until this is decided.
- [ ] **Partner with Plexus or Exodus**, or build overlapping data. Checked 2026-09-30: Exodus' tracker data is ODbL 1.0 (entries DbCL 1.0), code AGPL-3.0. Bundling a filtered copy needs attribution and that file under ODbL, not an open-source app; their code is not copied.

### MVP (`Planning.md`, "MVP scope")

- [ ] **Refresh the tracker list before each release**: save `/api/trackers`, run `scripts/build-google-trackers.mjs`, check on the phone.
- [ ] **Publish the tracker file before release**: the ODbL asks that a filtered copy be offered in machine-readable form; the repository is private.
- [ ] **Play services verdict, open ends**: ML Kit translation, entity extraction, digital ink and custom models stay unknown until a phone shows one. The Oppo's OplusExSystemService stays "cannot tell" (renamed code), though its strings name only the advertising ID: judging renamed code by its strings would be a new rule, for the user.
- [ ] **Certificate list coverage**: read on an Oppo (Android 11) and a Motorola (Android 16); a Pixel and a Samsung are still to do. Google apps signed with a certificate not yet listed are missed silently and shown as another company's.
- [ ] **Cards still open** (`docs/cards-draft.md`): a few steps on the Messages, Phone, Contacts, Files, Translate, Docs, Sheets and Remote Desktop cards shipped on acceptance but were not seen on a phone; Android Developer Verifier stays at "No advice yet".
- [ ] **Disable greyed out on the Oppo**: all 13 "disable it" apps in its Test profile, none of the 25 on the Motorola (2026-10-01). The row and card now say "if this phone allows it"; still open whether ColorOS or the secondary user causes it.
- [ ] **F-Droid release** (reproducible build, metadata that matches the app).

## 🔨 In Progress

_Nothing yet._

## 📌 Standing facts

- **No `INTERNET` permission, ever, without a recorded decision.** It is the product's privacy claim, and a dependency can add it silently at manifest merge.

## ✅ Done

- **Verdict open ends**: FIDO, the rest of ML Kit and the Oppo gallery's Photos backup kit known; the Oppo's gallery now "parts may not work", score 140, both themes (2026-10-01).
- **Results in three tabs**: Checklist, Evidence (sections start closed) and Progress; app bars, cards with each app's own icon, a checkbox for the account step; the Oppo at 140, both themes (2026-10-01).
- **Steps for the seven new swaps**: walked, accepted, shipped; RustDesk's tracking noted, Docs and Sheets about 15 minutes; the Motorola at 395, the Oppo at 140, both themes (2026-09-30).
- **Advice for 33 more Google apps**: 7 swaps, 18 to disable, 8 to leave; the Oppo at 144 points, the Motorola at 395, both themes (2026-09-30).
- **Play services open ends**: GmsCore a replacement by its push permission; Cronet, account tokens and clearcut known; the Motorola at 403 points, nothing "cannot tell", both themes (2026-09-30).
- **Scan report for checks on a phone**: debug builds write the whole result to private files, read with `run-as` in seconds, not ten minutes; none in release (2026-09-30).
- **ML Kit and Mobile Vision known to the verdict**: on the Motorola 3 apps left "cannot tell" (now 2), no unknown ML Kit parts left, both themes (2026-09-30).
- **Apps that rely on the Play Store alone**: listed with their verdict and on the checklist at 1 point; the Motorola's one, 133 apps in the section, 407 points, both themes (2026-09-30).
- **Today's scan changes on the Motorola**: all 542 packages given, so nothing left out; 406 points over 165 items unchanged; verdicts 13, 100, 14 no sign, 5 cannot tell (2026-09-30).
- **App set ID known to the verdict**: a use the app does not need; Lock Screen Magazine now "no sign", two more apps show it; both themes on the Oppo (2026-09-30).
- **Renamed Play services code said once**, in its own sentence, and a part with its `internal` package counted as one; on the Oppo only those lines changed, both themes (2026-09-30).
- **Apps a phone leaves out of its list**: found by app ID and named on the screen and in the export; the Oppo's two, 306 apps, 148 points, both themes (2026-09-30).

## 📝 Notes & Decisions

- **2026-10-01 · The verdict knows FIDO (a part), ML Kit part by part (bundled needs nothing, the Play services form is a part) and Google Photos' backup kit (a part, through the Google Photos app)**; ML Kit translation, entity extraction, digital ink and custom models stay unknown.

- **2026-10-01 · A finished scan is shown in three tabs (Checklist, Evidence, Progress), and its long sections start closed**, each heading saying "Show" or "Hide" in words; still no navigation library, and three icons drawn in `ui/Icons.kt` rather than a new dependency.

- **2026-09-30 · A Google app weighs 6 points for what it holds, not for having a swap**: `holdsData` on the 12 swaps whose why says the data is in the Google account; any other swap weighs 3. Amends the scoring decision (archive).

- **2026-09-30 · The user chose plainer wording for three verdict sentences**: Play Integrity, Google sign-in, and "Uses Google Play services for something Unhook does not recognise" in place of "Unhook cannot tell what it needs Google for".

- **2026-09-30 · An app that declares a push service of its own (a permission ending `.c2dm.permission.SEND`) is a replacement for Play services, whatever its name**, as ReVanced's GmsCore; Cronet from Play services is a part unless the app has its own, account tokens are sign-in, clearcut is measurement.

- **2026-09-30 · ML Kit barcode scanning with the model inside the app needs nothing; with the model from Play services, or through Mobile Vision, a part may not work.** Checked against the libraries on Google's Maven: the bundled library always brings the downloading one, so only the bundled package decides.

- **2026-09-30 · An app that uses the Play Store without Play services (a licence check, Play Integrity, purchases) is listed with its verdict and weighs 1 point, "relies on the Play Store"**, the same as an app with Play services alone; amends the scoring decision (archive, 2026-09-30). Other uses without Play services list nothing.

- **2026-09-30 · The app set ID is a use of its own that the app does not need to work**, like ads and measurement, so it moves no verdict towards "may not work"; it has its own sentence rather than being called ads.

- **2026-09-30 · In the verdict, renamed Play services code (a package name of one or two letters) is one entry with its own sentence, and a part and its `internal` package are one part.** The verdict itself is unchanged: renamed code still means "cannot tell".

- **2026-09-30 · Apps a phone leaves out of its list of installed apps are found by asking for every app ID of this user** (`packagesLeftOut`). ColorOS kept back Phone Manager and Security Centre; a library with an ID of its own is passed over, so the count equals `pm list packages`.

- **2026-09-30 · The Play services verdict is read from what an app contains, so it says "may", never "will break".** Twelve uses from permissions, manifest entries and class names (`GoogleUses.kt`); only a Play Store licence check makes "may not work", Play Integrity is a part, an unknown part means "cannot tell". It moves no points. The user read the wording the same day and accepted it for now.

- **2026-09-30 · Progress is a text list of the scans at which the score changed; the export is plain text with the evidence, out through the share sheet or a file the user places.** No chart, no new permission, no file provider. The export's English wording is its own (`Export.kt`), not the screen's resources.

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
