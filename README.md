# Unhook

An Android app that shows every Google hook on your phone (Google apps, apps that depend on Google
Play Services, Google trackers inside other apps) and walks you through swapping them out one at a
time. Offline, no account, no network permission. Working name.

**Status (2026-09-30):** the scan finds Google apps (by signing certificate) and apps that use Google Play services, with evidence, and says for each of those what may stop working without Google. Google trackers inside other apps are found with the Exodus Privacy tracker list.

- [`Planning.md`](Planning.md): what it does and how, the source of truth.
- [`PROGRESS.md`](PROGRESS.md): what is being worked on, and the decisions.
- [`CLAUDE.md`](CLAUDE.md): the rules of the repository.
- [`docs/quality-baseline.md`](docs/quality-baseline.md): the checks, built and planned.

After cloning, enable the pre-commit hook once:

```bash
git config core.hooksPath scripts/hooks
```
