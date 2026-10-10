# Reproducible builds

F-Droid can publish an app with the developer's own signature when its build server, building the
same commit, produces the same APK byte for byte. Then users of the F-Droid build and of an APK sent
directly get the same key, and anyone can check that the published APK comes from this source.
Checked 2026-10-11.

## What was checked

Two fresh clones of the same commit, in different folders, each built with
`./gradlew --no-build-cache :app:assembleRelease` (Windows, Temurin JDK 21.0.11, Gradle and AGP as
in `gradle/libs.versions.toml`):

- Before: every file in the two APKs was identical, but the APKs were not. AGP put the dependency
  list into the APK signing block (block ID `0x504b4453`), encrypted with a key only Google holds and
  a fresh random value each build. F-Droid's scanner also rejects that block.
- After `dependenciesInfo { includeInApk = false }` in `app/build.gradle.kts`: the two signed APKs
  were byte-identical (the same SHA-256). The signature itself is deterministic (RSA), so signed
  builds of one commit match.

Nothing else had to change: the class files, resources, baseline profile
(`assets/dexopt/baseline.prof`) and the commit recorded in `META-INF/version-control-info.textproto`
came out the same, and file paths do not leak into the APK.

## Not checked yet

- A build on Linux, which is where F-Droid builds. The JDK can differ there; if the APKs differ,
  compare them file by file first (`unzip -l`, then the CRCs), since a different JDK usually shows
  in one place.
- F-Droid's own builder (`fdroid build` with the metadata's `Binaries:` and
  `AllowedAPKSigningKeys:`). That needs the repository to be public, which waits on the open-source
  decision in `PROGRESS.md`.

## Repeating the check

```bash
git clone <this repository> a
git clone <this repository> b
(cd a && ./gradlew --no-build-cache :app:assembleRelease)
(cd b && ./gradlew --no-build-cache :app:assembleRelease)
sha256sum a/app/build/outputs/apk/release/app-release.apk b/app/build/outputs/apk/release/app-release.apk
```

`--no-build-cache` matters: `gradle.properties` turns the build cache on, so the second build would
otherwise reuse the first one's outputs and match without proving anything. With the signing
properties in the Gradle user home (`docs/release-signing.md`) both APKs are signed; without them
both are unsigned, and the comparison holds either way.

A change that could break this: a new library or Gradle plugin that writes a timestamp, a path or a
random value into the APK. Repeat the check after a version bump before a release.
