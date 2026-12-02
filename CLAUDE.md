# CLAUDE.md

Guidance for Claude Code in this repository. Written 2026-09-29 by
carrying over what `../battery-passport`, `../tailmeds` and `../silentpixel-site` learned the hard
way, filtered for a small native Android app. `docs/quality-baseline.md` is the audit behind it and
the order in which the rest gets built.

## What this is

Unhook (working name) is an Android app that scans the phone for Google apps, apps that depend on
Google Play Services, and Google trackers inside third-party apps, then turns the result into a
checklist of swaps with migration guides. It never removes anything itself. Offline, no account, no
network.

Distribution: F-Droid and IzzyOnDroid first, Play optional. The stack and its reasons are in
`Planning.md` ("Tech stack and architecture"); versions in `gradle/libs.versions.toml`.

## Where things are recorded

- `Planning.md`: the spec and **source of truth** for scope and rules. Every MVP feature carries a
  marker (⬜ not built, ✅ built, ➖ decided against); mark a line only when it is true in this
  repository.
- `PROGRESS.md`: the board plus a **decision log**. Where a decision amends the spec, the decision
  wins and `Planning.md` is corrected to match. Full write-ups go in `PROGRESS-archive.md` first,
  then a one-line summary on the board; `node scripts/check-board.mjs` enforces the shape (hook and
  CI). The rules are at the bottom of `PROGRESS.md`.
- `docs/quality-baseline.md`: which sibling practices apply here, which are built, and in what
  order the rest comes. Delete a row when it is done rather than adding a "done" paragraph.

## Commands

```bash
node scripts/check-no-em-dash.mjs   # no em dash in a tracked file (--staged: the hook's form)
node scripts/check-board.mjs        # PROGRESS.md within its limits, every decision archived
node ../leesbaar/bin/leesbaar.js --strict   # strings readable, nothing new beyond leesbaar.baseline.json (CI, not the hook)
node scripts/build-cards.mjs        # docs/cards.md: every card's text, for review (--check: hook and CI)
./gradlew spotlessCheck lint testDebugUnitTest   # format, Lint (warnings are errors), unit tests
./gradlew spotlessApply             # fixes formatting
./gradlew :app:processReleaseMainManifest && node scripts/check-manifest.mjs   # reviewed permissions only, no INTERNET
./gradlew installDebug              # onto the connected phone
git config core.hooksPath scripts/hooks   # once per clone: the pre-commit hook runs all of these
```

The hook runs the Gradle gates and the manifest check only when a commit touches `app/` or the
build files.

## Branches

Work on `dev`; `main` is what is released (an F-Droid or Play build). A release tags the commit its
build came from, and `main` is fast-forwarded to that tag; never merge `dev` into `main`. Each
release is tagged `v<version>`, or `release-YYYY-MM-DD` where there is no version number. GitHub
does not protect `main` on a private repository on this plan, so this rule is the only thing that
holds it. Commit verified work in small logical commits and push `dev` freely: CI runs only on
`main` and pull requests, so a push to `dev` costs nothing. Never end a session with uncommitted
work: usage can run out mid-task, so every stopping point stays green and resumable. Anything that
moves `main`, makes a tag or releases waits until the user asks for that release; Claude then runs
it only after CI has passed on that exact commit, and checks the result where it went live. The
remote is `SilentPixel-VOF/unhook` (private, created 2026-09-30), like its siblings.

## Hard constraints

- **The privacy claim must stay checkable.** The app holds no `INTERNET` permission, so anyone can
  verify nothing leaves the phone. A library that merges `INTERNET` (or any other permission) into
  the release manifest breaks the product's promise even if no code uses it.
  `node scripts/check-manifest.mjs` (hook and CI) fails on any permission outside its reviewed
  list; a new entry there changes the listing, the metadata and any privacy policy in the same
  commit.
- **The MVP never removes, disables or installs anything.** It shows how; the user acts. Removal
  helpers (ADB, Shizuku) are roadmap phase 4, behind a decision.
- **Show the evidence for every finding** (the class name, the manifest entry, the signing
  certificate). A false positive with no evidence is the fastest way to lose this audience.
- **Nothing published that is not true.** The store listing, the F-Droid metadata, any privacy
  policy and the app's own copy must each match what the app does. A new data flow updates all of
  them before it ships.
- **It ships under SilentPixel** (decided 2026-09-30), so the sibling rule holds: write the
  company's name exactly as registered, **SilentPixel V.O.F.**, never another legal form
  (`../handbook/company.md`).
- **No real personal email** in tests, fixtures, screenshots or demo data. Use `@example.com`.
- **Third-party data keeps its licence.** The Exodus signatures and anything taken from Plexus are
  bundled only under terms that allow it; record the licence beside the data file.

## House style

Carried over from the siblings.

- **No em dashes anywhere**: copy, comments, docs, commit messages. A colon when what follows
  explains, a full stop when it stands alone, parentheses for an aside, a comma before a
  conjunction. En dashes stay for ranges. `node scripts/check-no-em-dash.mjs` enforces it (hook and
  CI); a file that genuinely needs one goes in `ALLOW` with its reason.
- Never cite a spec section in visible copy. Say the rule instead.
- **WCAG 2.2 AA**, and status is never carried by colour or icon alone: "May not work without
  Google" is text, not a red dot. Both themes (light and dark) are looked at before a screen is
  called done.
- Copy is English first; Dutch users exist, so numbers and dates follow the device locale.
- LF line endings (`.gitattributes` enforces them).

## Dependencies

- **Check a package before adding it.** Confirm on its registry that it exists and is the one
  meant, with a real maintainer and recent releases. Never install a name from memory: an invented
  name can be registered by anyone.
- **A new dependency is a decision**: recorded with why it earns its place.
- **Commit the lockfile** where the stack has one, and install from it.
- **Read a service's privacy terms before recommending it.** Before proposing any third-party
  service, SDK or tool that may see personal data, read its privacy policy, terms and processing
  agreement on the provider's own pages: processor or controller, where data is stored, transfers
  outside the EU and on what basis, subprocessors, and whether a processing agreement exists and
  how it is accepted. Say what they say and mark what was not checked; never recommend from
  memory. `../handbook/client-sites.md` is an example of the check.
- **A privacy notice change updates the handbook's register in the same sitting**, once this
  project has one. When its privacy text changes what is processed, by whom, where or for how long,
  update this product's row in `../handbook/processing-register.md`, close any gap there it
  settles, and push the handbook. The register copies the notice and nothing checks it: on
  2026-11-22 two of its gaps had been fixed in the products for two weeks without the register
  knowing.

## Secrets

Keys and passwords live in the environment or the password manager, never in a tracked file.
`node scripts/check-no-secrets.mjs` (hook and CI) is a net, not a proof. A secret that reaches a
commit is revoked: deleting the line does not take it out of the history. `.claude/settings.json`
denies Claude reading `.env` and key files, force-pushing and `--no-verify`; do not loosen it to
get past an error.

## Checking a change

1. The hook's checks and the Gradle gates are clean.
2. **Run it on a device** (the `run-android` skill has the steps and the traps). A scan result
   depends on what is installed, so an emulator with a clean image proves little: check on a stock
   phone with Google apps, and on a de-Googled one if at hand.
3. **Find the problems yourself.** Walk every state of the screen you changed (no findings, one,
   hundreds, scan running, scan failed) in light and dark before saying it works. The user should
   confirm fixes, not discover defects.
4. **A test never seen failing proves nothing.** Sabotage the thing it guards, watch it go red,
   restore it.

## A recurring defect becomes a check

When a defect that could recur is pointed out, fix the instances and offer the check in the same
session. The house shape is a dependency-free `scripts/check-*.mjs` with a header saying why it
exists, an `ALLOW` list where every entry carries its reason, `--staged` support, a line in
`scripts/hooks/pre-commit` and a step in CI. Sabotage-verify a check before trusting it. **Keep the
tooling proportionate**: take the cheap high-value checks first, in the order in the baseline.

## When a check or CI fails

- **A local check that fails on code the change did not touch** (a test timing out on a cold
  start, a flaky run): run it once more. If it fails again, do not get past it: the hook is never
  skipped. Leave the work uncommitted on `dev`, the one exception to "never end a session with
  uncommitted work", say which check failed and why it looks unrelated, and stop.
- **CI is followed to the end.** After a push or pull request that starts a CI run, watch it until
  it finishes. If it fails, read the log, fix the cause on `dev`, run the same check locally, and
  push the fix; repeat until CI passes. A rerun without a change happens once at most, for a
  failure the change did not cause; if it fails again, stop and say so, as above. A fix that would
  loosen a check, skip a job or bypass a gate is not a fix.
