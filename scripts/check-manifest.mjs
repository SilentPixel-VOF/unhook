#!/usr/bin/env node
// Fails if the merged release manifest asks for a permission outside ALLOW, and above all INTERNET.
//
// WHY THIS EXISTS. The product's privacy claim is that anyone can check nothing leaves the phone:
// the app holds no INTERNET permission (CLAUDE.md, "Hard constraints"). A library can add that
// permission, or any other, when Gradle merges its manifest into the app's, with no line in this
// repository saying so. The siblings learned it the same way: battery-passport's perms:check and
// TailMeds' native:check read the generated native config back because templates and libraries
// added permissions nobody asked for. On the day this check was written, reading the merged
// manifest found androidx.core's own permission (allowed below) and emoji2 calling into Play
// Services at start-up (removed in AndroidManifest.xml).
//
// WHAT IT READS. The release manifest after merging, which is what ships:
//   app/build/intermediates/merged_manifest/release/<task>/AndroidManifest.xml
// so `./gradlew :app:processReleaseMainManifest` runs first (the hook and CI do this). A merged
// manifest is a build output, not a tracked file, so `--staged` has nothing narrower to read: it is
// accepted, for the hook's uniform call, and reads the same file. Stash unstaged changes to the
// manifest or the build files if the difference matters.
//
// A permission missing from the manifest is not an error: the scan adds QUERY_ALL_PACKAGES when it
// is built. Every permission present must be in ALLOW, with its reason.
//
// Dependency-free (node:* only).

import { existsSync, readdirSync, readFileSync, statSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { dirname, join, relative } from 'node:path';

const REPO_ROOT = join(dirname(fileURLToPath(import.meta.url)), '..');
const MERGED_DIR = join(REPO_ROOT, 'app/build/intermediates/merged_manifest/release');
const INTERNET = 'android.permission.INTERNET';

// Every entry is a decision with its reason. A new entry updates the store listing, the F-Droid
// metadata (the permission list in fastlane/metadata/android/en-US/full_description.txt) and any
// privacy policy in the same commit (CLAUDE.md, "Nothing published that is not
// true"). INTERNET never goes here without a recorded decision in PROGRESS.md.
const ALLOW = new Map([
  [
    'android.permission.QUERY_ALL_PACKAGES',
    'the scan: the installed-app list is what the app is for (Planning.md, "Tech stack")',
  ],
  [
    'net.silentpixel.unhook.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION',
    "androidx.core's own signature permission: declared by the app itself, holdable by no other app",
  ],
]);

function findManifest(dir) {
  if (!existsSync(dir)) return null;
  for (const entry of readdirSync(dir)) {
    const path = join(dir, entry);
    if (statSync(path).isDirectory()) {
      const found = findManifest(path);
      if (found) return found;
    } else if (entry === 'AndroidManifest.xml') {
      return path;
    }
  }
  return null;
}

const manifestPath = findManifest(MERGED_DIR);
if (!manifestPath) {
  console.error(
    '\nNo merged release manifest found. Build it first:\n' +
      '  ./gradlew :app:processReleaseMainManifest\n',
  );
  process.exit(1);
}

// Comments may mention a permission by name (the app's own manifest does), so they go first.
const xml = readFileSync(manifestPath, 'utf8').replace(/<!--[\s\S]*?-->/g, '');

// <uses-permission> and <uses-permission-sdk-23> both grant; either can arrive from a library.
const requested = [...xml.matchAll(/<uses-permission(?:-sdk-23)?\b[^>]*?\bandroid:name\s*=\s*"([^"]+)"/g)].map(
  (m) => m[1],
);

const unreviewed = [...new Set(requested)].filter((p) => !ALLOW.has(p));
const where = relative(REPO_ROOT, manifestPath).replaceAll('\\', '/');

if (unreviewed.length > 0) {
  console.error(`\nThe merged release manifest asks for ${unreviewed.length} unreviewed permission(s):\n`);
  for (const p of unreviewed) {
    console.error(`  ${p}${p === INTERNET ? '   <- breaks the privacy claim' : ''}`);
  }
  console.error(
    `\nRead ${where} to see which library brought it: the merge log beside it,\n` +
      'app/build/outputs/logs/manifest-merger-release-report.txt, names the source of each line.\n' +
      'Remove it with tools:node="remove" in app/src/main/AndroidManifest.xml, or drop the library.\n' +
      'A permission the app truly needs goes in ALLOW in scripts/check-manifest.mjs, with its reason,\n' +
      'and the store listing, F-Droid metadata and privacy policy change in the same commit.\n',
  );
  process.exit(1);
}

console.log(
  `Merged release manifest: ${requested.length} permission(s), all reviewed, no INTERNET (${where}).`,
);
