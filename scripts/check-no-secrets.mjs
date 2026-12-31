#!/usr/bin/env node
// Fails if a tracked text file holds something that looks like a credential, or if a file that
// exists to hold credentials is tracked at all.
//
// WHY THIS EXISTS. .gitignore only stops the names it lists, and only when nobody forces them in; a
// key pasted into a source file passes it untouched. A pushed secret stays in the history after the
// line is deleted, so the only real fix is to revoke it. This check moves the failure to before the
// commit. It catches the known shapes and quoted assignments, not every secret, so it is a net and
// not a proof.
//
// Dependency-free (node:* only). `--staged` judges the staged blobs, so the pre-commit hook checks
// exactly what is about to be committed. A match prints its place and kind, never its value, so
// the secret does not land in a terminal log or a CI log.

import { execFileSync } from 'node:child_process';
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { basename, dirname, join } from 'node:path';

const REPO_ROOT = join(dirname(fileURLToPath(import.meta.url)), '..');

// Every entry is a decision with its reason: a path, and why what looks like a secret there is not.
const ALLOW = new Map([]);

const SHAPES = [
  ['private key', /-----BEGIN [A-Z ]*PRIVATE KEY-----/],
  ['Anthropic key', /\bsk-ant-[A-Za-z0-9_-]{20,}/],
  ['OpenAI key', /\bsk-(?!ant-)(?:proj-)?[A-Za-z0-9_-]{32,}/],
  ['GitHub token', /\b(?:gh[pousr]_[A-Za-z0-9]{30,}|github_pat_[A-Za-z0-9_]{30,})/],
  ['AWS access key', /\b(?:AKIA|ASIA)[A-Z0-9]{16}\b/],
  ['Scaleway access key', /\bSCW[A-Z0-9]{17}\b/],
  ['Google API key', /\bAIza[A-Za-z0-9_-]{35}\b/],
  ['Slack token', /\bxox[abeoprs]-[A-Za-z0-9-]{20,}/],
  ['Stripe live key', /\b[sr]k_live_[A-Za-z0-9]{20,}/],
  ['Supabase token', /\b(?:sbp|sb_secret)_[A-Za-z0-9_]{20,}/],
  ['Resend key', /\bre_[A-Za-z0-9]{8,}_[A-Za-z0-9]{16,}/],
];

// Database URL with a literal password (checked against PLACEHOLDER below so docs and .env.example
// with postgres://user:password@localhost or ${DB_PASS} do not trigger false positives).
const DB_URL = /\bpostgres(?:ql)?:\/\/[^:/@\s"']+:([^@\s"']+)@/gi;

// A long quoted value assigned to a name that says what it is.
const ASSIGNMENT =
  /(?:api[_-]?key|secret|token|password|passwd)[a-z0-9_-]*["']?\s*[:=]\s*["']([^"'\s]{16,})["']/gi;
const PLACEHOLDER =
  /example|placeholder|changeme|dummy|your|test|fake|xxxx|<|\$\{|\{\{|process\.env|^env\(|^https?:|^\//i;
// A real credential is rarely letters alone, and a test holds made-up ones on purpose. The known
// shapes above still apply in tests: only this looser guess stands down there.
const looksGenerated = (value) => /\d/.test(value) && /[a-z]/i.test(value);
const TEST_PATH = /(\.test\.|\.spec\.|\.e2e\.|_test\.|(^|\/)(e2e|tests?|__tests__)\/)/i;

const forbiddenFile = (file) => {
  const name = basename(file).toLowerCase();
  if (/^\.env(\..+)?$/.test(name)) return !/\.(example|sample|template)$/.test(name);
  return /\.(pem|key|p12|pfx|jks|keystore)$/.test(name);
};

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
  if (forbiddenFile(file)) {
    hits.push({ file, line: 0, kind: 'a file that holds credentials' });
    continue;
  }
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
  text.split(/\r?\n/).forEach((line, n) => {
    for (const [kind, shape] of SHAPES) {
      if (shape.test(line)) hits.push({ file, line: n + 1, kind });
    }
    if (!TEST_PATH.test(file)) {
      for (const dbUrl of line.matchAll(DB_URL)) {
        const pw = dbUrl[1];
        if (!PLACEHOLDER.test(pw) && !/^(?:password|pass|secret|postgres|root|\*+|\.\.\.)$/i.test(pw)) {
          hits.push({ file, line: n + 1, kind: 'database URL with password' });
        }
      }
      for (const assigned of line.matchAll(ASSIGNMENT)) {
        if (looksGenerated(assigned[1]) && !PLACEHOLDER.test(assigned[1])) {
          hits.push({ file, line: n + 1, kind: 'a value assigned to a secret name' });
        }
      }
    }
  });
}

if (hits.length > 0) {
  console.error(`\nPossible secret in ${new Set(hits.map((h) => h.file)).size} file(s):\n`);
  for (const h of hits.slice(0, 40)) {
    console.error(`  ${h.file}${h.line ? `:${h.line}` : ''}  ${h.kind}`);
  }
  if (hits.length > 40) console.error(`\n  ...and ${hits.length - 40} more.`);
  console.error(
    '\nMove the value to the environment or the password manager. If it was ever committed or\n' +
      'pushed, revoke it: deleting the line does not take it out of the history. A file that\n' +
      'genuinely trips this goes in ALLOW at the top of scripts/check-no-secrets.mjs, with its reason.\n',
  );
  process.exit(1);
}

console.log(`No secrets found in ${scanned} ${staged ? 'staged' : 'tracked'} text files.`);
