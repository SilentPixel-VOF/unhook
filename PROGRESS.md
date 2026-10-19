# Unhook: Project Board

> Kanban-style progress board, in the shape of `../battery-passport/PROGRESS.md`. Claude reads
> this at the start of each session and updates it as work is completed. The spec lives in
> `Planning.md` (source of truth for scope and rules); where the Notes & Decisions below amend
> it, the decision log wins.
>
> **This board is a summary, not the record.** Full decision write-ups and finished history live
> in [`PROGRESS-archive.md`](PROGRESS-archive.md). `node scripts/check-board.mjs` enforces the
> shape (hook and CI). See "How to update this board" at the bottom.

_Last updated: 2026-10-19. On GitHub as `SilentPixel-VOF/unhook`, private. The MVP is built, the release build reproducible, the listing text approved. Phase 2 ("Ready to switch OS?") is built and seen in both themes, Google's own apps included where a source names them (12 so far); a de-Googled phone check is still to do. Next: more sources, then the release items._

---

## 📋 Backlog

### Decisions for the user

- [ ] **Open source from day one, or not.** `Planning.md` recommends it for trust; the user said "not yet" (2026-10-12), so the repository stays private and the F-Droid release waits.
- [ ] **Partner with Plexus or Exodus**, or build overlapping data. Exodus' tracker data is ODbL 1.0, code AGPL-3.0 (2026-09-30). Plexus states no licence for its ratings (code GPL-3.0, 2026-10-13): bundling them needs Techlore's permission, which only the user can ask for.

### MVP (`Planning.md`, "MVP scope")

- [ ] **Refresh the tracker list before each release**: save `/api/trackers`, run `scripts/build-google-trackers.mjs`, check on the phone.
- [ ] **Publish the tracker file before release**: the ODbL asks that a filtered copy be offered in machine-readable form; the repository is private.
- [ ] **Certificate list coverage**: read on an Oppo (Android 11) and a Motorola (Android 16), six Pixel-only apps from APKMirror marked as such (2026-10-12); a Pixel (to confirm those, and Pixel Launcher) and a Samsung are still to do.
- [ ] **Cards still open** (`docs/cards-draft.md`): a few steps on the Messages, Phone, Contacts, Files, Translate, Docs, Sheets and Remote Desktop cards shipped on acceptance but were not seen on a phone.
- [ ] **F-Droid release**: the listing text in `fastlane/metadata/android/en-US/` is approved (2026-10-12); no screenshots yet (they show a phone's apps). A Linux build matches ours (2026-10-11); F-Droid's own build waits on the open-source decision.

### Phase 2: "Ready to switch OS?" (`Planning.md`)

- [ ] **Google Pay in apps on sandboxed Play** is the last unknown row that costs (7 apps on the Motorola): GrapheneOS' guide is silent on it and what search finds is tap-to-pay (looked again 2026-10-19: Calyx says the Google Pay app needs full Play services, not what Pay inside an app does). Rows from community posts (FIDO, Cast) want a project source or a phone.
- [ ] **Refresh `assets/devices.json` before each release**: GrapheneOS' and CalyxOS' lists change every few months (read 2026-10-13).
- [ ] **A check on a real microG or sandboxed Play phone** where at hand: a few apps the report predicts each way.
- [ ] **More of Google's own apps per setup**: 12 apps have a source (GrapheneOS' guide, microG's wiki, Calyx's pages, 2026-10-19); Gmail, Drive, Chrome and the rest want one. Searched without result: /e/OS' microG page, CalyxOS' apps page.

## 🔨 In Progress

_Nothing yet._

## 📌 Standing facts

- **No `INTERNET` permission, ever, without a recorded decision.** It is the product's privacy claim, and a dependency can add it silently at manifest merge.

## ✅ Done

- **Five more of Google's apps under microG**: Maps, Photos, Camera and Voice from CalyxOS' guide, YouTube from microG's wiki; the Oppo, 5 sourced and 25 more, both themes (2026-10-19).
- **Google's own apps per setup**: a closed section per setup, 9 sourced apps (Android Auto, Wallet, Play Store, Maps and more), the rest counted; the Oppo, both themes (2026-10-19).
- **"Switch OS" in light**: every section, a must-have and two setups on the Oppo; "this is a OPPO" now reads "this phone is made by OPPO" (2026-10-19).
- **The switch report in the export**: "Ready to switch OS?" after the other apps: this phone, then per setup counts, must-haves, every app with its parts, sources; the Motorola (2026-10-13).
- **This phone and each system**: GrapheneOS and CalyxOS lists bundled with page and date, matched on maker and codename; LineageOS by link; the Motorola, dark (2026-10-13).
- **Must-have apps**: a box on the card, kept on the phone; each setup leads with "1 of your 2 must-have apps may stop you switching"; the Motorola, dark (2026-10-13).
- **The tabs at 200% text**: the row scrolls when the names do not fit ("Checklis"); a card from the report says "Back to the report"; the Motorola, dark (2026-10-13).
- **"Switch OS" tab**: three setups, counts, apps that may stop a switch first, each part explained once, sources with dates; the Motorola, dark (2026-10-13).
- **Phase 2 support table**: `assets/setups.json`, 38 rows from microG's wiki and GrapheneOS' guide, unsourced ones unknown, `Setups.predict` with tests (2026-10-12).
- **A long app name at large text**: the card opens on the whole name when its bar cuts it (200%); WhatsApp's card seen in light; the Motorola, both themes (2026-10-12).
- **Reproducible release build**: no Google dependency blob in the signing block; two clones built byte-identical signed APKs (`docs/reproducible-builds.md`, 2026-10-11).
- **Card review fixes**: YouTube, Gmail, Play Store, Docs, Sheets and Lens texts, no row label, `docs/cards.md`; the Play Store and YouTube cards on the Oppo, both themes (2026-10-02).

## 📝 Notes & Decisions

- **2026-10-19 · Google's own apps are listed per setup only where a source names them; Play services, the Services Framework and drawer-less parts are not counted, and Calyx's "Google Pay" is read as Google Wallet.**

- **2026-10-13 · Plexus' ratings carry no stated licence (its code is GPL-3.0), so the report ships without them unless Techlore allows it.**

- **2026-10-13 · Must-have apps lead each setup, counted by "may stop you switching" (not only "may not work", so a bank app that may refuse counts), and are listed once.**

- **2026-10-13 · The switch report is a third tab; a row names its parts and each part is explained once per setup; an app whose known parts all work but whose code is not fully read is "cannot tell", with that reason on the row.**

- **2026-10-12 · Licence checks and purchases under microG are partly (microG issue 2495), FIDO on sandboxed Play works and Cast partly (user reports, named as such); Google Pay in apps stays unknown.**

- **2026-10-12 · The phase 2 support table claims only what microG's wiki or GrapheneOS' guide says; every other row is unknown, and an app with an unknown use is "cannot tell" for that setup.**

- **2026-10-12 · Phase 2, "Ready to switch OS?", is specified in `Planning.md`, and roadmap phases are no longer gated on the one before having real users** (the user). Three setups (no Play services, microG, sandboxed Play), predicted from the existing verdict and a sourced support table.

- **2026-10-12 · Renamed code is not judged by its strings: OplusExSystemService stays "cannot tell"** (the user). Text in code proves it is there, not that it is used.

- **2026-10-12 · ML Kit's speech recognition is a part through Google's Speech Services app; a custom model from Firebase is a part, since its download needs a token from Play services.** Read from `genai-speech-recognition` 1.0.0-alpha1, `linkfirebase` 17.0.0 and `firebase-iid` 20.1.5 on Google's Maven.

- **2026-10-12 · The user's answers: not open source yet, the two ML Kit sentences kept, the ColorOS hedge kept, Pixel-only certificates from APKMirror marked "mirror"** (six apps; Pixel Launcher left out, its two certificates look like platform keys). The card and export say a mirror digest was not read on a phone.

- **2026-10-11 · ML Kit's translation, entity extraction and digital ink need no Play services (they download their models from Google's servers themselves); AutoML labels and custom objects carry their model; ML Kit's generative AI is a part, through Google's AICore app.** Read from the libraries on Google's Maven; speech recognition and Firebase-hosted models stay unknown.

- **2026-10-02 · From the user's card review: rows carry no "open" label (the user's choice), phone-only swaps drop "Only on Android", Gmail and the Play Store say what takes longer than the band, and `docs/cards.md` holds every card's text** (`node scripts/build-cards.mjs`, checked in hook and CI).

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
