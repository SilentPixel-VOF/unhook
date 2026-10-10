# Quality baseline

Written on **2026-09-29**, before any app code, from the practices of the three sibling projects
(`../battery-passport`, the product; `../tailmeds`, the small Expo app; `../silentpixel-site`, the
studio site). `CLAUDE.md` holds the rules; this file holds the plan. When a row is done, delete it
here rather than adding a "done" paragraph.

## What carries over

| Lesson | Where it comes from | Unhook |
| --- | --- | --- |
| One written source of rules that a session reads first | all three `CLAUDE.md` | `CLAUDE.md` (2026-09-29) |
| The spec lives in the repository, with markers saying what is built | product `Planning.md` | `Planning.md` (2026-09-29) |
| A board with a decision log, kept lean by a check | product `PROGRESS.md`, `board:check` | `PROGRESS.md`, `scripts/check-board.mjs` (2026-09-29) |
| A recurring defect becomes an enforced check | product (twenty-odd checks), TailMeds | the house shape is in `CLAUDE.md` |
| No em dashes, enforced | all three | `scripts/check-no-em-dash.mjs`, hook and CI (2026-09-29) |
| A pre-commit hook moves failures before the commit | all three | `scripts/hooks/pre-commit` (2026-09-29) |
| Lint, a formatter and unit tests gate every commit | all three (their stacks' equivalents) | Spotless with ktfmt, Lint with warnings as errors, unit tests; hook and CI (2026-09-30) |
| CI is one short job, because minutes are shared | site and TailMeds `ci.yml` | `.github/workflows/ci.yml`, `main` and pull requests only |
| Detection is tested against real files, both ways | product and TailMeds fixtures | DEX fixtures built by `scripts/build-dex-fixtures.mjs`, packed into APKs in the tests; clean fixtures must find nothing (2026-09-30) |
| Bundled third-party data keeps its licence, beside the data | CLAUDE.md, "Hard constraints" | `_licence`, `_attribution` and `_source` inside `google-trackers.json`, checked by `GoogleTrackersTest`; the certificate list is our own (2026-09-30) |
| LF in the repository, whatever the Windows machine says | all three `.gitattributes` | `.gitattributes` (2026-09-29) |
| Native config is read back, because templates and libraries add permissions nobody asked for | product `perms:check`, TailMeds `native:check` | `scripts/check-manifest.mjs`, hook and CI (2026-09-30) |
| Two builds of one commit give the same APK, so F-Droid can ship ours | F-Droid's reproducible builds | `dependenciesInfo` off, checked by two clean builds and a Linux build in Docker; `docs/reproducible-builds.md` (2026-10-11) |
| Green checks are not evidence a screen works on a phone | product `run-mobile`, TailMeds `run-android` | `.claude/skills/run-android` (2026-09-30) |
| WCAG 2.2 AA with a contrast test over the palette | TailMeds `tests/contrast.test.ts`, product tokens | `ContrastTest` over the real light and dark schemes (2026-09-30) |

**Not carried over, on purpose:** Supabase, row-level security and every database check (there is
no backend and no network); the product's security, continuity and incident documents, SBOM and
OWASP walk (they answer risks of a platform holding other companies' data); the dev log (the board's
decision log does that job here). Revisit if a backend ever appears.

## Order of work

**Tier 3: decisions for the user, not tasks.** Open source from day one, and whether to submit to Play at all.
