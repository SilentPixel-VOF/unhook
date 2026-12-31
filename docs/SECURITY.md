# Security and Cyber Resilience Act (CRA) readiness

Unhook is published by **SilentPixel V.O.F.** under the GNU General Public License v3.0 or later
(`LICENSE`), distributed via F-Droid and IzzyOnDroid (with Google Play optional). Once published by
the company, the EU Cyber Resilience Act (CRA) applies (`../handbook/ai-act-cra.md`, reporting
active since 2026-09-11, full compliance by 2027-12-11).

## Attack surface

- **Offline only:** no `INTERNET` permission, verified on the merged release manifest by
  `scripts/check-manifest.mjs` (pre-commit hook and CI) and independently confirmed by MobSF before
  release.
- **Read-only scanning, no account or cloud backend:** Unhook inspects installed packages and APK
  metadata locally on the phone. It never removes, disables, or installs apps, and nothing leaves
  the device.
- **Bundled data integrity:** Google signing certificates, filtered Exodus tracker signatures
  (ODbL 1.0, `tracker-data/README.md`), and device/setup lists live in `app/src/main/assets/` and
  are verified by unit tests.
- **Reproducible builds:** `dependenciesInfo` is disabled (`app/build.gradle.kts`,
  `docs/reproducible-builds.md`) so F-Droid and users can verify release APKs against the public
  source.

## Reporting a vulnerability

- Contact: `security@silentpixel.net` (published in `https://silentpixel.net/.well-known/security.txt`).
- Please report undisclosed vulnerabilities privately to `security@silentpixel.net` rather than
  opening a public GitHub issue.
- Actively exploited vulnerabilities or severe security incidents follow the CRA 24-hour early
  warning and 72-hour notification schedule (`../handbook/breach-procedure.md`).

## Security updates

Security fixes are published as signed releases tagged in this repository and distributed through
F-Droid (and any other store where Unhook is listed).

## Software Bill of Materials (SBOM)

All Kotlin/Android dependencies are pinned in `gradle/libs.versions.toml`. Generate the release
dependency tree for a release record with:

```bash
./gradlew :app:dependencies --configuration releaseRuntimeClasspath
```
