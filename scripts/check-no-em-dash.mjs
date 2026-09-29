#!/usr/bin/env node
// Fails if an em dash (U+2014) is anywhere in a tracked text file outside ALLOW.
//
// WHY THIS EXISTS. The house style (CLAUDE.md, "House style") bans the character in copy, comments,
// docs and commit messages, and a rule that only lives in prose comes back a few commits later: the
// sibling battery-passport removed 3,065 and wrote this check so they stayed gone, and TailMeds and
// silentpixel-site carry the same check. This repository starts with it, so there is nothing to sweep.
// When one does turn up, rewording is a reading job, not a find and replace: in TailMeds three were
// load-bearing (a dash standing for a value never entered).
//
// EN DASHES (U+2013) ARE NOT FLAGGED: they are right for ranges.
//
// Commit messages are not files, so this cannot see them; that part of the rule stays prose.
//
// Dependency-free (node:* only). `--staged` judges the staged blobs, so the pre-commit hook checks
// exactly what is about to be committed. This file names the character by its code rather than
// writing it, so it does not have to exempt itself.

import { execFileSync } from 'node:child_process';
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { dirname, join } from 'node:path';

const EM_DASH = String.fromCharCode(0x2014);
const REPO_ROOT = join(dirname(fileURLToPath(import.meta.url)), '..');

// Every entry is a decision with its reason. Prefer rewording, or the escape (backslash, u, 2014) in
// prose that must quote the character, over a new entry.
const ALLOW = new Map([
  ['docs/log-archive.md', 'old log entries move here unchanged (CLAUDE.md)'],
]);

const staged = process.argv.includes('--staged');
const git = (args) => execFileSync('git', args, { cwd: REPO_ROOT, maxBuffer: 1 << 28 });

const files = (
  staged
    ? git(['diff', '--cached', '--name-only', '--diff-filter=ACMR', '-z'])
    : git(['ls-files', '-z'])
)
  .toString()
  .split('\0')
  .filter(Boolean);

const hits = [];
let scanned = 0;

for (const file of files) {
  if (ALLOW.has(file)) continue;

  let text;
  try {
    text = staged
      ? git(['show', `:${file}`]).toString('utf8')
      : readFileSync(join(REPO_ROOT, file), 'utf8');
  } catch {
    continue; // unreadable, or deleted from the worktree
  }
  if (text.includes(String.fromCharCode(0))) continue; // binary
  scanned++;
  if (!text.includes(EM_DASH)) continue;

  text.split(/\r?\n/).forEach((line, n) => {
    let col = line.indexOf(EM_DASH);
    while (col !== -1) {
      hits.push({ file, line: n + 1, col: col + 1, text: line.trim() });
      col = line.indexOf(EM_DASH, col + 1);
    }
  });
}

if (hits.length > 0) {
  console.error(
    `\nEm dash found in ${new Set(hits.map((h) => h.file)).size} file(s), ${hits.length} place(s):\n`,
  );
  for (const h of hits.slice(0, 40)) {
    console.error(`  ${h.file}:${h.line}:${h.col}`);
    console.error(`    ${h.text.length > 140 ? `${h.text.slice(0, 140)}...` : h.text}`);
  }
  if (hits.length > 40) console.error(`\n  ...and ${hits.length - 40} more.`);
  console.error(
    '\nPick the punctuation the sentence needs rather than swapping the character:\n' +
      '  a colon        when what follows explains what came before\n' +
      '  a full stop    when what follows stands on its own\n' +
      '  parentheses    for an aside\n' +
      '  a comma        before and/but/so/or\n' +
      'A dash standing for a missing value needs words ("Not recorded"). A path that genuinely needs\n' +
      'the character goes in ALLOW at the top of scripts/check-no-em-dash.mjs, with its reason.\n',
  );
  process.exit(1);
}

console.log(`No em dashes in ${scanned} ${staged ? 'staged' : 'tracked'} text files.`);
