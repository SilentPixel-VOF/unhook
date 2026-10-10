# Unhook

An Android app that shows every Google hook on your phone (Google apps, apps that depend on Google
Play Services, Google trackers inside other apps) and walks you through swapping them out one at a
time. Offline, no account, no network permission. Working name.

**Status (2026-10-11):** every MVP feature is built: the scan with evidence (Google apps by signing certificate, apps that use Google Play services and what may stop working without Google, Google trackers from the Exodus Privacy list), the footprint score and its history, the checklist with migration steps, and a text export. The release build is reproducible (`docs/reproducible-builds.md`); the F-Droid release waits on the items in `PROGRESS.md`.

- [`Planning.md`](Planning.md): what it does and how, the source of truth.
- [`PROGRESS.md`](PROGRESS.md): what is being worked on, and the decisions.
- [`CLAUDE.md`](CLAUDE.md): the rules of the repository.
- [`docs/quality-baseline.md`](docs/quality-baseline.md): the checks, built and planned.

After cloning, enable the pre-commit hook once:

```bash
git config core.hooksPath scripts/hooks
```
