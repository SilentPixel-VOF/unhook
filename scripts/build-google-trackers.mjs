#!/usr/bin/env node
// Builds app/src/main/assets/google-trackers.json from a saved copy of Exodus' tracker list.
//
// WHY THIS EXISTS. The tracker scan bundles Google's trackers from the Exodus Privacy list, which is
// under the Open Database License (ODbL 1.0; entries under the DbCL 1.0). Filtering it makes a
// derivative database, so the bundled file carries the licence and attribution, says where its data
// came from, and can be rebuilt by anyone from the same input. It is a tool, not a check: run it
// when refreshing the data (before each release) and commit its output.
//
// Usage:
//   node scripts/build-google-trackers.mjs <saved /api/trackers JSON> "<where and when it was taken>"
// The second argument goes into the file's `_source` and must name
// reports.exodus-privacy.eu.org/api/trackers (GoogleTrackersTest checks it): the data comes from
// Exodus, directly or through an archive of their endpoint, never from someone else's copy.
//
// Which trackers are Google's: those whose website, as Exodus records it, is on a domain Google owns.
// A name or a signature that mentions Google decides nothing (WeChat Location's signature does).
// Trackers without a code signature are left out: Exodus knows them only by network traffic, and
// an app that cannot use the network cannot see that.
//
// Dependency-free (node:* only).

import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const REPO_ROOT = join(dirname(fileURLToPath(import.meta.url)), '..');
const OUT = join(REPO_ROOT, 'app/src/main/assets/google-trackers.json');

// Every domain is here with its reason. A host counts when it is the domain or a subdomain of it.
const GOOGLE_DOMAINS = new Map([
  ['google.com', "Google's own domain"],
  ['withgoogle.com', "a Google domain (Google's product sites)"],
  ['doubleclickbygoogle.com', 'DoubleClick, owned by Google since 2008'],
  ['crashlytics.com', 'Crashlytics, owned by Google since 2017 (now Firebase Crashlytics)'],
]);

const [input, source] = process.argv.slice(2);
if (!input || !source) {
  console.error('Usage: node scripts/build-google-trackers.mjs <saved api/trackers JSON> "<source>"');
  process.exit(1);
}
if (!source.includes('reports.exodus-privacy.eu.org/api/trackers')) {
  console.error('The source must name reports.exodus-privacy.eu.org/api/trackers: the data comes from Exodus.');
  process.exit(1);
}

const raw = JSON.parse(readFileSync(input, 'utf8'));
// The API answers {"trackers": {"<id>": {...}}}; tolerate a list of objects with an `id` too.
const entries = Array.isArray(raw.trackers ?? raw)
  ? (raw.trackers ?? raw).map((t) => [String(t.id), t])
  : Object.entries(raw.trackers);

const googleReason = (website) => {
  let host;
  try {
    host = new URL(website).hostname.toLowerCase();
  } catch {
    return null;
  }
  for (const [domain, reason] of GOOGLE_DOMAINS) {
    if (host === domain || host.endsWith(`.${domain}`)) return `Website ${host}: ${reason}`;
  }
  return null;
};

const trackers = [];
const leftOut = [];
for (const [id, t] of entries) {
  const reason = googleReason(t.website ?? '');
  if (!reason) continue;
  if (!String(t.code_signature ?? '').trim()) {
    leftOut.push(`${id} ${t.name} (no code signature)`);
    continue;
  }
  trackers.push({
    id: Number(id),
    name: t.name,
    codeSignature: t.code_signature,
    website: t.website,
    ownerEvidence: reason,
  });
}
trackers.sort((a, b) => a.id - b.id);

const doc = {
  _licence:
    'This file is a filtered copy of the Exodus Privacy tracker database (https://exodus-privacy.eu.org), ' +
    'made available under the Open Database License 1.0 (https://opendatacommons.org/licenses/odbl/1.0/); ' +
    'individual entries under the Database Contents License 1.0 (https://opendatacommons.org/licenses/dbcl/1.0/). ' +
    'This filtered copy is itself offered under the ODbL 1.0.',
  _attribution: 'Tracker signatures: Exodus Privacy (https://exodus-privacy.eu.org).',
  _source: source,
  _filter:
    "Kept: trackers whose website is on a domain Google owns (see scripts/build-google-trackers.mjs) and that " +
    'have a code signature. Fields renamed to camelCase; ownerEvidence added.',
  trackers,
};
writeFileSync(OUT, `${JSON.stringify(doc, null, 2)}\n`);

console.log(`${trackers.length} Google trackers written to app/src/main/assets/google-trackers.json`);
for (const t of trackers) console.log(`  ${t.id} ${t.name}`);
if (leftOut.length) console.log(`Left out:\n  ${leftOut.join('\n  ')}`);
