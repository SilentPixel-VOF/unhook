# Unhook

An Android app that shows every Google hook on your phone (Google apps, apps that depend on Google
Play Services, Google trackers inside other apps) and walks you through swapping them out one at a
time. Offline, no account, no network permission. Working name.

**Status (2026-10-31):** every MVP feature is built: the scan with evidence (Google apps by signing certificate, apps that use Google Play services and what may stop working without Google, Google trackers from the Exodus Privacy list), the footprint score and its history, the checklist with migration steps, and a text export. Phase 2, "Ready to switch OS?", is built too; a check on a de-Googled phone is still to do. The release build is reproducible (`docs/reproducible-builds.md`) and the listing is approved. The owners decided on 2026-11-22 to open source it under GPL-3.0-or-later; the repository stays private until its history is checked, and the F-Droid release waits on that and the other items in `PROGRESS.md`. Work happens on `dev`; `main` moves to what is released.

- [`Planning.md`](Planning.md): what it does and how, the source of truth.
- [`PROGRESS.md`](PROGRESS.md): what is being worked on, and the decisions.
- [`CLAUDE.md`](CLAUDE.md): the rules of the repository.
- [`docs/quality-baseline.md`](docs/quality-baseline.md): the checks, built and planned.

After cloning, enable the pre-commit hook once:

```bash
git config core.hooksPath scripts/hooks
```

## Licence

Unhook's code is under the GNU General Public License, version 3 or (at your option) any later
version: [`LICENSE`](LICENSE). Copyright (c) 2026 SilentPixel V.O.F.

The Google tracker list the app ships (`app/src/main/assets/google-trackers.json`) is drawn from
Exodus Privacy's database and keeps its own licence, the Open Database License 1.0; see
[`tracker-data/README.md`](tracker-data/README.md).
