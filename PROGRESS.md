# Unhook: Project Board

> Kanban-style progress board, in the shape of `../battery-passport/PROGRESS.md`. Claude reads
> this at the start of each session and updates it as work is completed. The spec lives in
> `Planning.md` (source of truth for scope and rules); where the Notes & Decisions below amend
> it, the decision log wins.
>
> **This board is a summary, not the record.** Full decision write-ups and finished history live
> in [`PROGRESS-archive.md`](PROGRESS-archive.md). `node scripts/check-board.mjs` enforces the
> shape (hook and CI). See "How to update this board" at the bottom.

_Last updated: 2026-09-30. On GitHub as `SilentPixel-VOF/unhook`, private. Every MVP feature is built: the scan with evidence, the score (148 points on the Oppo, 407 on the Motorola) and its history, the checklist with reviewed cards, the account step, a text export, a Play services verdict per app. Next: the release items._

---

## 📋 Backlog

### Decisions for the user

- [ ] **Open source from day one, or not.** `Planning.md` recommends it for trust; the repository stays private until this is decided.
- [ ] **Partner with Plexus or Exodus**, or build overlapping data. Checked 2026-09-30: Exodus' tracker data is ODbL 1.0 (entries DbCL 1.0), code AGPL-3.0. Bundling a filtered copy needs attribution and that file under ODbL, not an open-source app; their code is not copied.

### MVP (`Planning.md`, "MVP scope")

- [ ] **Refresh the tracker list before each release**: save `/api/trackers`, run `scripts/build-google-trackers.mjs`, check on the phone.
- [ ] **Publish the tracker file before release**: the ODbL asks that a filtered copy be offered in machine-readable form; the repository is private.
- [ ] **Play services verdict, open ends**: three sentences accepted "for now" that could be plainer (Play Integrity, Google sign-in, "cannot tell"); ReVanced's GmsCore is listed as a user of Play services; parts left unknown (on the Motorola: ML Kit barcode and vision, clearcut, auth, net, vision; FIDO and more elsewhere).
- [ ] **New wording to read** (all written by Claude, shipped unread): the note on apps a phone left out of its list; the evidence lines for renamed Play services code and the app set ID; the section heading "Apps that use Google Play services or the Play Store", the other apps' intro and the reason "relies on the Play Store".
- [ ] **Certificate list coverage**: read on an Oppo (Android 11) and a Motorola (Android 16); a Pixel and a Samsung are still to do. Google apps signed with a certificate not yet listed are missed silently and shown as another company's.
- [ ] **Cards still open** (`docs/cards-draft.md`): a few sentences on the Messages, Phone and Contacts cards shipped on acceptance but were not seen on a phone; six apps at "No advice yet" (33 on the Motorola).
- [ ] **F-Droid release** (reproducible build, metadata that matches the app).

## 🔨 In Progress

_Nothing yet._

## 📌 Standing facts

- **No `INTERNET` permission, ever, without a recorded decision.** It is the product's privacy claim, and a dependency can add it silently at manifest merge.

## ✅ Done

- **Apps that rely on the Play Store alone**: listed with their verdict and on the checklist at 1 point; the Motorola's one, 133 apps in the section, 407 points, both themes (2026-09-30).
- **Today's scan changes on the Motorola**: all 542 packages given, so nothing left out; 406 points over 165 items unchanged; verdicts 13, 100, 14 no sign, 5 cannot tell (2026-09-30).
- **App set ID known to the verdict**: a use the app does not need; Lock Screen Magazine now "no sign", two more apps show it; both themes on the Oppo (2026-09-30).
- **Renamed Play services code said once**, in its own sentence, and a part with its `internal` package counted as one; on the Oppo only those lines changed, both themes (2026-09-30).
- **Apps a phone leaves out of its list**: found by app ID and named on the screen and in the export; the Oppo's two, 306 apps, 148 points, both themes (2026-09-30).
- **Play services verdict per app**: may not work, parts, no sign or cannot tell, each with its permission, manifest entry or class; 132 apps on the Motorola, score unchanged, both themes (2026-09-30).
- **Progress over time and export**: the scans at which the score changed, listed under it; the scan as text with evidence, shared or saved; run on the Motorola in both themes (2026-09-30).
- **Account step**: a section after the Google apps checklist with a button to Android's accounts screen and a hand tick kept on the phone; run on the Motorola in both themes (2026-09-30).
- **Second phone**: run on a stock Motorola (Android 16) in both themes; 53 certificates added, apps inside Android modules set apart, 428 points matching the raw data (2026-09-30).
- **Replacement cards**: 29 reviewed entries (14 swaps with links and steps, 15 verdicts), a card per checklist item, internet-access evidence; Messages, Phone and Contacts walked through on the Motorola (2026-09-30).
- **Score and checklist**: points per app, Google apps ordered by points over effort, Room keeps scans, a rescan ticks items off; run on the test phone in both themes (2026-09-30).
- **Exodus tracker list bundled**: 7 Google trackers from the live endpoint (2026-09-30 01:10 GMT); data tests on, and now re-run when a data file changes (2026-09-30).

## 📝 Notes & Decisions

- **2026-09-30 · An app that uses the Play Store without Play services (a licence check, Play Integrity, purchases) is listed with its verdict and weighs 1 point, "relies on the Play Store"**, the same as an app with Play services alone; amends the scoring below. Other uses without Play services list nothing.

- **2026-09-30 · The app set ID is a use of its own that the app does not need to work**, like ads and measurement, so it moves no verdict towards "may not work"; it has its own sentence rather than being called ads.

- **2026-09-30 · In the verdict, renamed Play services code (a package name of one or two letters) is one entry with its own sentence, and a part and its `internal` package are one part.** The verdict itself is unchanged: renamed code still means "cannot tell".

- **2026-09-30 · Apps a phone leaves out of its list of installed apps are found by asking for every app ID of this user** (`packagesLeftOut`). ColorOS kept back Phone Manager and Security Centre; a library with an ID of its own is passed over, so the count equals `pm list packages`.

- **2026-09-30 · The Play services verdict is read from what an app contains, so it says "may", never "will break".** Twelve uses from permissions, manifest entries and class names (`GoogleUses.kt`); only a Play Store licence check makes "may not work", Play Integrity is a part, an unknown part means "cannot tell". It moves no points. The user read the wording the same day and accepted it for now.

- **2026-09-30 · Progress is a text list of the scans at which the score changed; the export is plain text with the evidence, out through the share sheet or a file the user places.** No chart, no new permission, no file provider. The export's English wording is its own (`Export.kt`), not the screen's resources.

- **2026-09-30 · The account step is ticked by hand and carries no points.** Android shows an app no accounts without a contacts permission (0 of the Motorola's Google accounts were visible), so a scan cannot check it and the score stays a sum of what scans found. The tick is one value in the app's preferences.

- **2026-09-30 · A second phone added 53 certificates (92 now), and an app installed under `/apex/` counts as part of an Android module.** On the Motorola the first scan showed Messages, Phone and some thirty more Google apps as other companies' apps; a certificate is added only from a preinstalled or Play-installed `com.google` package.

- **2026-09-30 · Replacement cards: one extended `replacements.json`, a second screen from saved state and a `BackHandler`, `https` links through the browser with the address shown, a Settings button on every card.** Apps without a swap get a reviewed "can be disabled", "leave it" (1 point, amending the scoring below) or "do this last"; unreviewed ones say "No advice yet". Text ships only after the user's review.

- **2026-09-30 · The score is a plain sum of points per app, and the checklist sorts by points over effort.** Defaults 10 or 8, core services 8, listed Google apps 6, others 3, trackers up to 4, disabled 0; effort from a small bundled replacement set, reviewed by the user; no usage data, no new permission.

- **2026-09-30 · Trackers: Exodus' list under the ODbL, read by our own DEX reader, Google's by website domain.** Data only from Exodus' endpoint (directly or archived), never a third party's copy; signature-less entries left out.

- **2026-09-30 · Google apps are found by signing certificate, never by name alone**, against 39 certificates read from the test phone; Google-signed Android modules are set apart, and microG under Google's package names is a replacement. The scan is a ViewModel coroutine, not WorkManager.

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
