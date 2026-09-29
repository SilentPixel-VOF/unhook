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
| CI is one short job, because minutes are shared | site and TailMeds `ci.yml` | `.github/workflows/ci.yml`, `main` and pull requests only |
| LF in the repository, whatever the Windows machine says | all three `.gitattributes` | `.gitattributes` (2026-09-29) |
| Native config is read back, because templates and libraries add permissions nobody asked for | product `perms:check`, TailMeds `native:check` | not yet: row 3 below |
| Green checks are not evidence a screen works on a phone | product `run-mobile`, TailMeds `run-android` | not yet: row 5 below |
| WCAG 2.2 AA with a contrast test over the palette | TailMeds `tests/contrast.test.ts`, product tokens | not yet: row 4 below |

**Not carried over, on purpose:** Supabase, row-level security and every database check (there is
no backend and no network); the product's security, continuity and incident documents, SBOM and
OWASP walk (they answer risks of a platform holding other companies' data); the dev log (the board's
decision log does that job here). Revisit if a backend ever appears.

## Order of work

**Tier 1: with the scaffold.** Each lands in the commit that makes it possible, not later.

1. Gradle wrapper committed and pinned; Kotlin, Compose and AGP versions chosen deliberately and
   recorded as a decision. The toolchain on the machine: JDK, Gradle 9.7 and the Android SDK are
   installed (checked 2026-09-29).
2. The hook and CI run `./gradlew lint` (Android Lint, warnings as errors), a formatter check
   (ktfmt or ktlint through Spotless) and the unit tests.
3. **A manifest check** in the house shape: the merged release manifest holds exactly the reviewed
   permissions (`QUERY_ALL_PACKAGES`, nothing else), and above all no `INTERNET`. This is the one the
   pitch depends on.

**Tier 2: before the first release.**

4. Palette tokens and a contrast test (4.5:1 text, 3:1 for icons and borders people act on), as in
   TailMeds.
5. A `run-android` skill: install on the test phone, scan, screenshot both themes, read the logs.
6. Detection tests against real APK fixtures: one app per bucket with a known answer, and a clean
   app that must produce no finding (assert symmetrically).
7. A licence note beside each bundled data file (Exodus signatures, the Google package list).
8. Reproducible-build settings for F-Droid.

**Tier 3: decisions for the user, not tasks.** Where the repository lives, open source from day
one, the publisher's name, and whether to submit to Play at all.
