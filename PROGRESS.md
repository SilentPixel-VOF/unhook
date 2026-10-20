# Unhook: Project Board

> Kanban-style progress board, in the shape of `../battery-passport/PROGRESS.md`. Claude reads
> this at the start of each session and updates it as work is completed. The spec lives in
> `Planning.md` (source of truth for scope and rules); where the Notes & Decisions below amend
> it, the decision log wins.
>
> **This board is a summary, not the record.** Full decision write-ups and finished history live
> in [`PROGRESS-archive.md`](PROGRESS-archive.md). `node scripts/check-board.mjs` enforces the
> shape (hook and CI). See "How to update this board" at the bottom.

_Last updated: 2026-10-20. On GitHub as `SilentPixel-VOF/unhook`, private. MVP built, release build reproducible, listing approved, interface redone (bottom bar, grouped rows). Phase 2 is built and seen in both themes on the Oppo, every source searched (six rows stay unknown); a de-Googled phone check is still to do. Next: the release items._

---

## 📋 Backlog

### Decisions for the user

- [ ] **Open source from day one, or not.** `Planning.md` recommends it for trust; the user said "not yet" (2026-10-12), so the repository stays private and the F-Droid release waits. An NLnet Restack proposal is drafted on that condition (`docs/nlnet-restack-proposal.md`, not sent; the call closes 2026-11-03, 12:00 CET).
- [ ] **Partner with Plexus or Exodus**, or build overlapping data. Exodus' tracker data is ODbL 1.0, code AGPL-3.0 (2026-09-30). Plexus states no licence for its ratings (code GPL-3.0, 2026-10-13): bundling them needs Techlore's permission, which only the user can ask for.

### MVP (`Planning.md`, "MVP scope")

- [ ] **Refresh the tracker list before each release**: save `/api/trackers`, run `scripts/build-google-trackers.mjs`, check on the phone.
- [ ] **Publish the tracker file before release**: the ODbL asks that a filtered copy be offered in machine-readable form; the repository is private.
- [ ] **Certificate list coverage**: read on an Oppo (Android 11) and a Motorola (Android 16), six Pixel-only apps from APKMirror marked as such (2026-10-12); a Pixel (to confirm those, and Pixel Launcher) and a Samsung are still to do.
- [ ] **Cards still open** (`docs/cards-draft.md`): a few steps on the Messages, Phone, Contacts, Files, Translate, Docs, Sheets and Remote Desktop cards shipped on acceptance but were not seen on a phone.
- [ ] **F-Droid release**: the listing text in `fastlane/metadata/android/en-US/` is approved (2026-10-12); no screenshots yet (they show a phone's apps). A Linux build matches ours (2026-10-11); F-Droid's own build waits on the open-source decision.

### Phase 2: "Ready to switch OS?" (`Planning.md`)

- [ ] **Two sandboxed Play rows rest on users' reports**: Google Pay in apps (GrapheneOS forum, 2026-04) and Cast (OpenSongApp); GrapheneOS' pages are silent on both. A project source or a phone would settle them.
- [ ] **Unknown after every source was searched (2026-10-19)**: Photos backup, AICore and Firebase-hosted models in both setups, Speech Services under microG. Only a phone answers these.
- [ ] **Refresh `assets/devices.json` before each release**: GrapheneOS' and CalyxOS' lists change every few months (read 2026-10-13).
- [ ] **A check on a real microG or sandboxed Play phone** where at hand: a few apps the report predicts each way.
- [ ] **More of Google's own apps per setup**: 15 apps have a source (2026-10-19); Gmail, Drive and the rest have none in any project's pages, issues or code, nor in Google's help.

## 🔨 In Progress

_Nothing yet._

## 📌 Standing facts

- **No `INTERNET` permission, ever, without a recorded decision.** It is the product's privacy claim, and a dependency can add it silently at manifest merge.

## ✅ Done

- **Alternatives rated and widened**: five browsers, Morphe, Ente and Proton for codes, Tuta and Proton calendars, two notes apps, 17 new cards; "Do this last" once; the Oppo, both themes (2026-10-20).
- **Interface redone**: bottom bar, score first, filters behind a button, grouped rows, card action fixed; the Oppo, both themes, 200% text not seen (2026-10-19).
- **Switch OS clearer**: "Which system?" names each setup's systems; Play Integrity apps in their own section (microG: 19 blockers, 27 checks); the Oppo, both themes (2026-10-19).
- **The support table from every source**: microG's code, GrapheneOS' changelog, /e/OS, Google's Wallet help; both setups on the Oppo, screen and export, light and dark (2026-10-19).
- **Google's own apps per setup**: a closed section per setup, 9 sourced apps (Android Auto, Wallet, Play Store, Maps and more), the rest counted; the Oppo, both themes (2026-10-19).
- **"Switch OS" in light**: every section, a must-have and two setups on the Oppo; "this is a OPPO" now reads "this phone is made by OPPO" (2026-10-19).
- **The switch report in the export**: "Ready to switch OS?" after the other apps: this phone, then per setup counts, must-haves, every app with its parts, sources; the Motorola (2026-10-13).
- **This phone and each system**: GrapheneOS and CalyxOS lists bundled with page and date, matched on maker and codename; LineageOS by link; the Motorola, dark (2026-10-13).
- **Must-have apps**: a box on the card, kept on the phone; each setup leads with "1 of your 2 must-have apps may stop you switching"; the Motorola, dark (2026-10-13).
- **The tabs at 200% text**: the row scrolls when the names do not fit ("Checklis"); a card from the report says "Back to the report"; the Motorola, dark (2026-10-13).
- **"Switch OS" tab**: three setups, counts, apps that may stop a switch first, each part explained once, sources with dates; the Motorola, dark (2026-10-13).
- **Phase 2 support table**: `assets/setups.json`, 38 rows from microG's wiki and GrapheneOS' guide, unsourced ones unknown, `Setups.predict` with tests (2026-10-12).

## 📝 Notes & Decisions

- **2026-10-20 · Recorder gains Diktafon; Digital Wellbeing (Curbox, Screen Time), Speech Services (SherpaTTS, RHVoice) and supervision (TimeLimit) become swaps** (the user, after a wider search). From F-Droid pages only; OpenHearing, RTranslator and others left out with reasons in the archive. Steps not walked on a phone.

- **2026-10-20 · Each alternative says how much it replaces (fully, most, part), a swap names up to five, and 17 Google apps gain advice** (the user's list). Anything short of fully says what it lacks; rated by Claude for review. Later: GitHub links get their own button, Google Home is a swap to Home Assistant (6 points), and every alternative was checked for what it needs from Google. New steps not walked on a phone.

- **2026-10-19 · The interface redone: three places in a bar at the bottom, the score before the search, lists as grouped rows, the card's Settings button fixed at the bottom** (the user). UI only; the eight problems it answers are in the archive.

- **2026-10-19 · Play Integrity alone is "Checks the phone with Google", an open section of its own, not "May stop you switching"** (the user, on Brave): the library cannot tell a bank from a browser. Must-haves still count by either.

- **2026-10-19 · Every source exhausted: microG's code settles barcodes, ML Kit (faces only), Vision and Cronet; GrapheneOS' changelog Speech Services; Google's help Wallet; a forum report Google Pay in apps on sandboxed Play.**

- **2026-10-19 · /e/OS' documentation and microG's maintainers and code count as sources: under microG, Google Pay in apps does not work, Android Auto and YouTube work in part, Messages lacks RCS, Wear OS does not work.**

- **2026-10-19 · GrapheneOS' changelog counts as a source: FIDO on sandboxed Play now rests on it rather than a forum post, and it names the Google app, Chrome and Wear OS.**

- **2026-10-19 · Google's own apps are listed per setup only where a source names them; Play services, the Services Framework and drawer-less parts are not counted, and Calyx's "Google Pay" is read as Google Wallet.**

- **2026-10-13 · Plexus' ratings carry no stated licence (its code is GPL-3.0), so the report ships without them unless Techlore allows it.**

- **2026-10-13 · Must-have apps lead each setup, counted by "may stop you switching" (not only "may not work", so a bank app that may refuse counts), and are listed once.**

- **2026-10-13 · The switch report is a third tab; a row names its parts and each part is explained once per setup; an app whose known parts all work but whose code is not fully read is "cannot tell", with that reason on the row.**

- **2026-10-12 · Licence checks and purchases under microG are partly (microG issue 2495), FIDO on sandboxed Play works and Cast partly (user reports, named as such); Google Pay in apps stays unknown.**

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
