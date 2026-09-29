# Unhook: board archive

The record behind `PROGRESS.md`: full decision write-ups and finished history. It only grows. The
board carries a one-line summary of each; `node scripts/check-board.mjs` fails if a decision dated
on the board has no write-up here.

## 📝 Decisions

- **2026-09-29 · The repository starts from the siblings' practices, before any code.** The three
  existing SilentPixel repositories each reached their quality bar by retrofitting: battery-passport
  swept 3,065 em dashes and wrote its board check after the board had re-bloated, TailMeds wrote its
  `CLAUDE.md` and quality baseline in its fifth month. Starting with them costs a few files and
  saves the sweeps. What was set up: the Claude Docs spec moved in as `Planning.md` (em dashes
  reworded, a ⬜/✅/➖ marker on every MVP feature, as in the product's `Planning.md`); this board and
  archive with battery-passport's `check-board.mjs`; TailMeds' `check-no-em-dash.mjs`; a pre-commit
  hook running both; LF line endings; a CI job on `main` and pull requests only, because Actions
  minutes come from the organization's shared pool. The stack's own gates (Android Lint, a
  formatter, unit tests, and a check that the merged release manifest never gains `INTERNET`) are
  deliberately not stubbed: each lands in the commit that scaffolds the app, so no gate ever
  pretends to check code that does not exist. `docs/quality-baseline.md` has the order.

## ✅ Done (archived)

_Nothing yet._
