# Unhook: Project Board

> Kanban-style progress board, in the shape of `../battery-passport/PROGRESS.md`. Claude reads
> this at the start of each session and updates it as work is completed. The spec lives in
> `Planning.md` (source of truth for scope and rules); where the Notes & Decisions below amend
> it, the decision log wins.
>
> **This board is a summary, not the record.** Full decision write-ups and finished history live
> in [`PROGRESS-archive.md`](PROGRESS-archive.md). `node scripts/check-board.mjs` enforces the
> shape (hook and CI). See "How to update this board" at the bottom.

_Last updated: 2026-11-22. On GitHub as `SilentPixel-VOF/unhook`, private. MVP and phase 2 built; release data refreshed (trackers unchanged, CalyxOS adds the Pixel 10a) and the tracker file ready to publish; rescans take over unchanged apps' code results (3 s instead of 43 s on the Oppo). Open: where to publish it, and the checks under "Needs a phone"._

---

## 📋 Backlog

### Decisions for the user

- [ ] **Open source from day one, or not.** `Planning.md` recommends it for trust; the user said "not yet" (2026-10-12), so the repository stays private and the F-Droid release waits. The NLnet Restack proposal drafted on that condition (`docs/nlnet-restack-proposal.md`) was not sent before that call closed on 2026-11-03; it stays for a later call.
- [ ] **Where the tracker file is published**: `app/src/main/assets/google-trackers.json` with `tracker-data/README.md` (licence, source, filter, checksum) is the copy the ODbL asks to be offered; the SilentPixel site or a public release, before the first public build. The app then names where.
- [ ] **Partner with Plexus or Exodus**, or build overlapping data. Exodus' tracker data is ODbL 1.0, code AGPL-3.0 (2026-09-30). Plexus states no licence for its ratings (code GPL-3.0, 2026-10-13): bundling them needs Techlore's permission, which only the user can ask for.

### Needs a phone

- [ ] **A Pixel and a Samsung** for the certificate list: confirm the six Pixel-only apps read from APKMirror (2026-10-12) and Pixel Launcher, and read a Samsung's Google apps.
- [ ] **Card steps not walked** (`docs/cards-draft.md`): Messages, Phone, Contacts, Files, Translate, Docs, Sheets and Remote Desktop, and the alternatives and swaps added 2026-10-20.
- [ ] **A microG phone and a sandboxed Play phone** (none at hand): a few apps the report predicts each way; Google Pay in apps and Cast on sandboxed Play (users' reports only); Photos backup, AICore and Firebase-hosted models in both, Speech Services under microG (no source anywhere).
- [ ] **The redone interface at 200% text** (2026-10-19): ColorOS refuses the font scale from adb, so the user sets it on the Oppo.
- [ ] **F-Droid screenshots**: a phone whose apps may be shown, both themes.

### MVP (`Planning.md`, "MVP scope")

- [ ] **Refresh the tracker list before each release**: save `/api/trackers`, run `scripts/build-google-trackers.mjs` (it also writes the notice), check on the phone. Last 2026-11-03: unchanged.
- [ ] **F-Droid release**: the listing text in `fastlane/metadata/android/en-US/` is approved (2026-10-12); screenshots under "Needs a phone". A Linux build matches ours (2026-10-11); F-Droid's own build waits on the open-source decision.

### Phase 2: "Ready to switch OS?" (`Planning.md`)

- [ ] **Refresh `assets/devices.json` before each release**: GrapheneOS' and CalyxOS' lists change every few months (read 2026-11-03: CalyxOS added the Pixel 10a).
- [ ] **More of Google's own apps per setup**: 15 apps have a source (2026-10-19); Gmail, Drive and the rest have none in any project's pages, issues or code, nor in Google's help.

## 🔨 In Progress

_Nothing yet._

## 📌 Standing facts

- **No `INTERNET` permission, ever, without a recorded decision.** It is the product's privacy claim, and a dependency can add it silently at manifest merge.

## ✅ Done

- **Count while scanning**: "Google apps to deal with so far: N", ending on the results' number (31 on the Oppo); light and dark (2026-11-19).
- **Fast rescans**: unchanged apps' code results taken over from the last scan (`CodeStamp`, `CodeReuse`); the Oppo, 454 apps, 42.8 s to 3.1 s, same counts; an updated app read again (2026-11-19).
- **Release data refreshed**: Exodus list unchanged (7 trackers), CalyxOS adds the Pixel 10a, the ODbL notice built beside the asset; the Oppo, light (2026-11-03).
- **Alternatives rated and widened**: five browsers, Morphe, Ente and Proton for codes, Tuta and Proton calendars, two notes apps, 17 new cards; "Do this last" once; the Oppo, both themes (2026-10-20).
- **Interface redone**: bottom bar, score first, filters behind a button, grouped rows, card action fixed; the Oppo, both themes, 200% text not seen (2026-10-19).
- **Switch OS clearer**: "Which system?" names each setup's systems; Play Integrity apps in their own section (microG: 19 blockers, 27 checks); the Oppo, both themes (2026-10-19).
- **The support table from every source**: microG's code, GrapheneOS' changelog, /e/OS, Google's Wallet help; both setups on the Oppo, screen and export, light and dark (2026-10-19).
- **Google's own apps per setup**: a closed section per setup, 9 sourced apps (Android Auto, Wallet, Play Store, Maps and more), the rest counted; the Oppo, both themes (2026-10-19).
- **"Switch OS" in light**: every section, a must-have and two setups on the Oppo; "this is a OPPO" now reads "this phone is made by OPPO" (2026-10-19).
- **The switch report in the export**: "Ready to switch OS?" after the other apps: this phone, then per setup counts, must-haves, every app with its parts, sources; the Motorola (2026-10-13).
- **This phone and each system**: GrapheneOS and CalyxOS lists bundled with page and date, matched on maker and codename; LineageOS by link; the Motorola, dark (2026-10-13).
- **Must-have apps**: a box on the card, kept on the phone; each setup leads with "1 of your 2 must-have apps may stop you switching"; the Motorola, dark (2026-10-13).

## 📝 Notes & Decisions

- **2026-11-20 · leesbaar v0.1.0 checks the strings in CI, failing only on a finding not in `leesbaar.baseline.json` (15 on 2026-11-20); hints never fail.** CI only, pinned by commit; nothing ships.

- **2026-11-19 · During a scan the screen counts the Google apps to deal with so far, worked out by the results' own rules and marks, so it ends on the checklist's number; no score until the end.**

- **2026-11-19 · A rescan reuses the code result of every app whose version, update time, APK paths and reading Unhook build are unchanged; unreadable results are read again.** The Oppo: 42.8 s first, 3.1 s after.

- **2026-11-03 · The tracker file the ODbL asks to offer is the bundled asset with `tracker-data/README.md`, which the build script writes (licence, source, filter, SHA-256); where it is published is the user's call.** Exodus' list and GrapheneOS' unchanged; CalyxOS added the Pixel 10a.

- **2026-10-20 · Recorder gains Diktafon; Digital Wellbeing (Curbox, Screen Time), Speech Services (SherpaTTS, RHVoice) and supervision (TimeLimit) become swaps** (the user, after a wider search). From F-Droid pages only; OpenHearing, RTranslator and others left out with reasons in the archive. Steps not walked on a phone.

- **2026-10-20 · Each alternative says how much it replaces (fully, most, part), a swap names up to five, and 17 Google apps gain advice** (the user's list). Anything short of fully says what it lacks; rated by Claude for review. Later: GitHub links get their own button, Google Home is a swap to Home Assistant (6 points), and every alternative was checked for what it needs from Google. New steps not walked on a phone.

- **2026-10-19 · The interface redone: three places in a bar at the bottom, the score before the search, lists as grouped rows, the card's Settings button fixed at the bottom** (the user). UI only; the eight problems it answers are in the archive.

- **2026-10-19 · Play Integrity alone is "Checks the phone with Google", an open section of its own, not "May stop you switching"** (the user, on Brave): the library cannot tell a bank from a browser. Must-haves still count by either.

- **2026-10-19 · Every source exhausted: microG's code settles barcodes, ML Kit (faces only), Vision and Cronet; GrapheneOS' changelog Speech Services; Google's help Wallet; a forum report Google Pay in apps on sandboxed Play.**

- **2026-10-19 · /e/OS' documentation and microG's maintainers and code count as sources: under microG, Google Pay in apps does not work, Android Auto and YouTube work in part, Messages lacks RCS, Wear OS does not work.**

- **2026-10-19 · GrapheneOS' changelog counts as a source: FIDO on sandboxed Play now rests on it rather than a forum post, and it names the Google app, Chrome and Wear OS.**

- **2026-10-19 · Google's own apps are listed per setup only where a source names them; Play services, the Services Framework and drawer-less parts are not counted, and Calyx's "Google Pay" is read as Google Wallet.**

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
