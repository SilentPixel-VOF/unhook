# Unhook: Project Board

> Kanban-style progress board, in the shape of `../battery-passport/PROGRESS.md`. Claude reads
> this at the start of each session and updates it as work is completed. The spec lives in
> `Planning.md` (source of truth for scope and rules); where the Notes & Decisions below amend
> it, the decision log wins.
>
> **This board is a summary, not the record.** Full decision write-ups and finished history live
> in [`PROGRESS-archive.md`](PROGRESS-archive.md). `node scripts/check-board.mjs` enforces the
> shape (hook and CI). See "How to update this board" at the bottom.

_Last updated: 2026-10-12. On GitHub as `SilentPixel-VOF/unhook`, private. Every MVP feature is built (scan with evidence, score and history, reviewed cards, account step, export, Play services verdict); the release build is reproducible and the listing text approved. Next: the release items, and phase 2 ("Ready to switch OS?"), now specified._

---

## 📋 Backlog

### Decisions for the user

- [ ] **Open source from day one, or not.** `Planning.md` recommends it for trust; the user said "not yet" (2026-10-12), so the repository stays private and the F-Droid release waits.
- [ ] **Partner with Plexus or Exodus**, or build overlapping data. Checked 2026-09-30: Exodus' tracker data is ODbL 1.0 (entries DbCL 1.0), code AGPL-3.0. Bundling a filtered copy needs attribution and that file under ODbL, not an open-source app; their code is not copied.

### MVP (`Planning.md`, "MVP scope")

- [ ] **Refresh the tracker list before each release**: save `/api/trackers`, run `scripts/build-google-trackers.mjs`, check on the phone.
- [ ] **Publish the tracker file before release**: the ODbL asks that a filtered copy be offered in machine-readable form; the repository is private.
- [ ] **Certificate list coverage**: read on an Oppo (Android 11) and a Motorola (Android 16), six Pixel-only apps from APKMirror marked as such (2026-10-12); a Pixel (to confirm those, and Pixel Launcher) and a Samsung are still to do.
- [ ] **Cards still open** (`docs/cards-draft.md`): a few steps on the Messages, Phone, Contacts, Files, Translate, Docs, Sheets and Remote Desktop cards shipped on acceptance but were not seen on a phone.
- [ ] **F-Droid release**: the listing text in `fastlane/metadata/android/en-US/` is approved (2026-10-12); no screenshots yet (they show a phone's apps). A Linux build matches ours (2026-10-11); F-Droid's own build waits on the open-source decision.

### Phase 2: "Ready to switch OS?" (`Planning.md`)

- [ ] **Google Pay in apps on sandboxed Play** is the last unknown row that costs (7 apps on the Motorola): the sources found are about tap-to-pay with Wallet, not paying inside an app. Rows from community posts (FIDO, Cast) want a project source or a phone.
- [ ] **Report screen, the rest**: must-have apps marked by the user; look at the "Switch OS" tab in light (dark seen at 100% and 200%, every section open, 2026-10-13; Bedtime mode forces dark at night).
- [ ] **This phone and each OS**: GrapheneOS and CalyxOS device lists bundled with source and date; LineageOS by link.
- [ ] **Report in the export**, and a check on a real microG or sandboxed Play phone where at hand.
- [ ] **Plexus' licence**: whether its per-app reports may be bundled.

## 🔨 In Progress

_Nothing yet._

## 📌 Standing facts

- **No `INTERNET` permission, ever, without a recorded decision.** It is the product's privacy claim, and a dependency can add it silently at manifest merge.

## ✅ Done

- **The tabs at 200% text**: the row scrolls when the names do not fit ("Checklis"); a card from the report says "Back to the report"; the Motorola, dark (2026-10-13).
- **"Switch OS" tab**: three setups, counts, apps that may stop a switch first, each part explained once, sources with dates; the Motorola, dark (2026-10-13).
- **Phase 2 support table**: `assets/setups.json`, 38 rows from microG's wiki and GrapheneOS' guide, unsourced ones unknown, `Setups.predict` with tests (2026-10-12).
- **A long app name at large text**: the card opens on the whole name when its bar cuts it (200%); WhatsApp's card seen in light; the Motorola, both themes (2026-10-12).
- **A damaged or crafted app no longer stops the scan**: headers checked, a 64 MB cap per DEX file, a failure costs one app; the Motorola unchanged (2026-10-11).
- **Why Disable is greyed out on the Oppo**: ColorOS, not the Test profile; greyed for the owner too, on Google's and Oppo's own apps alike, no user restriction or device admin (2026-10-11).
- **Reproducible release build**: no Google dependency blob in the signing block; two clones built byte-identical signed APKs (`docs/reproducible-builds.md`, 2026-10-11).
- **Card review fixes**: YouTube, Gmail, Play Store, Docs, Sheets and Lens texts, no row label, `docs/cards.md`; the Play Store and YouTube cards on the Oppo, both themes (2026-10-02).
- **Lens's steps**: walked on the Oppo with Binary Eye and MakeACopy (QR from a picture, a searchable PDF, no internet permission), accepted, shipped; every swap has steps (2026-10-02).
- **Platforms and gaps on every alternative**: 36 alternatives, 20 with a "what it does not do" line; seen on the Gboard and Chrome cards on the Oppo (2026-10-01).
- **Cards from the user's list**: FUTO Keyboard for Gboard, Lens a swap, Clock, Messages and Wellbeing warnings checked against UAD-NG, the Verifier "leave it"; no app left without advice (2026-10-01).
- **The last scan survives closing the app**: reopens on its results with their date; the Oppo after a force-stop, both themes (2026-10-01).

## 📝 Notes & Decisions

- **2026-10-13 · The switch report is a third tab; a row names its parts and each part is explained once per setup; an app whose known parts all work but whose code is not fully read is "cannot tell", with that reason on the row.**

- **2026-10-12 · Licence checks and purchases under microG are partly (microG issue 2495), FIDO on sandboxed Play works and Cast partly (user reports, named as such); Google Pay in apps stays unknown.**

- **2026-10-12 · The phase 2 support table claims only what microG's wiki or GrapheneOS' guide says; every other row is unknown, and an app with an unknown use is "cannot tell" for that setup.**

- **2026-10-12 · Phase 2, "Ready to switch OS?", is specified in `Planning.md`, and roadmap phases are no longer gated on the one before having real users** (the user). Three setups (no Play services, microG, sandboxed Play), predicted from the existing verdict and a sourced support table.

- **2026-10-12 · Renamed code is not judged by its strings: OplusExSystemService stays "cannot tell"** (the user). Text in code proves it is there, not that it is used.

- **2026-10-12 · ML Kit's speech recognition is a part through Google's Speech Services app; a custom model from Firebase is a part, since its download needs a token from Play services.** Read from `genai-speech-recognition` 1.0.0-alpha1, `linkfirebase` 17.0.0 and `firebase-iid` 20.1.5 on Google's Maven.

- **2026-10-12 · The user's answers: not open source yet, the two ML Kit sentences kept, the ColorOS hedge kept, Pixel-only certificates from APKMirror marked "mirror"** (six apps; Pixel Launcher left out, its two certificates look like platform keys). The card and export say a mirror digest was not read on a phone.

- **2026-10-11 · ML Kit's translation, entity extraction and digital ink need no Play services (they download their models from Google's servers themselves); AutoML labels and custom objects carry their model; ML Kit's generative AI is a part, through Google's AICore app.** Read from the libraries on Google's Maven; speech recognition and Firebase-hosted models stay unknown.

- **2026-10-02 · From the user's card review: rows carry no "open" label (the user's choice), phone-only swaps drop "Only on Android", Gmail and the Play Store say what takes longer than the band, and `docs/cards.md` holds every card's text** (`node scripts/build-cards.mjs`, checked in hook and CI).

- **2026-10-01 · Google apps with no drawer icon go to a closed "Background Google parts" section (not core services or default apps), and a ticked box on a card moves an app to "Can't change on this phone"**; every app keeps its points.

- **2026-10-01 · The app draws in a green family around the launcher tile (#1B4332)**, hand-picked and held to AA by `ContrastTest`, still no dynamic colour; the start screen lists the three promises with the button at the bottom.

- **2026-10-01 · The verdict knows FIDO (a part), ML Kit part by part (bundled needs nothing, the Play services form is a part) and Google Photos' backup kit (a part, through the Google Photos app)**; ML Kit translation, entity extraction, digital ink and custom models stay unknown.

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
