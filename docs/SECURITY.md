# Security and Cyber Resilience Act (CRA) readiness

Unhook is published by **SilentPixel V.O.F.** under the GNU General Public License v3.0 or later
(`LICENSE`), distributed via F-Droid and IzzyOnDroid (with Google Play optional). It is free and
open source and not monetised, so the EU Cyber Resilience Act (CRA) does not apply to it; a paid
version would bring that version in (`../handbook/ai-act-cra.md`, assessed 2027-01-01).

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
- We warn users of an actively exploited vulnerability or a severe security incident without delay.

## Security updates

Security fixes are published as signed releases tagged in this repository and distributed through
F-Droid (and any other store where Unhook is listed).

## Software Bill of Materials (SBOM)

All Kotlin/Android dependencies are pinned in `gradle/libs.versions.toml`. Generate the release
dependency tree for a release record with:

```bash
./gradlew :app:dependencies --configuration releaseRuntimeClasspath
```
