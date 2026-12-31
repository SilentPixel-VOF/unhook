#!/usr/bin/env node
// Shape check for PROGRESS.md: the live project board.
//
// WHY THIS EXISTS. Copied unchanged in its logic from ../battery-passport on
// 2026-09-29, where the board was split into PROGRESS-archive.md on 2026-07-21 to
// keep it scannable and had re-bloated to 42 KB by 2026-07-29 anyway: 19 decision
// entries of 200+ words each, several of which existed ONLY on the live board, so
// nobody could shorten them without losing the reasoning. Prose rules did not
// hold. This does, from the first commit here.
//
// It is deliberately dependency-free (Node >=22, no imports beyond node:*) so the
// pre-commit hook and CI run it as `node scripts/check-board.mjs` whatever the
// project's own toolchain is.
//
// The last check is the load-bearing one: every date summarized on the live board
// must have a full write-up in the archive. That is what makes "summarize here"
// impossible to satisfy by simply not writing the long version.
//
// Limits are stated once, here. Raising one is a decision: make it deliberately,
// and prefer rolling old entries into the archive instead.

import { execFileSync } from 'node:child_process';
import { readFile } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';
import { dirname, join } from 'node:path';

const REPO_ROOT = join(dirname(fileURLToPath(import.meta.url)), '..');
const BOARD = 'PROGRESS.md';
const ARCHIVE = 'PROGRESS-archive.md';

const LIMITS = {
  // The whole board. A reader should be able to take it in; the archive is where
  // length is free. Both are ceilings with headroom, not targets.
  totalBytes: 16_000,
  totalLines: 160,

  // Board-wide status belongs in one short line, not in section blurbs.
  lastUpdatedWords: 60,

  sections: {
    '✅ Done': { maxEntries: 12, maxWords: 32 },
    '📝 Notes & Decisions': { maxEntries: 12, maxWords: 75 },
    '📋 Backlog': { maxEntries: 24, maxWords: 70 },
    '📌 Standing facts': { maxEntries: 8, maxWords: 80 },
    '🔨 In Progress': { maxEntries: 4, maxWords: 40 },
  },
};

const problems = [];
const fail = (msg) => problems.push(msg);

const words = (text) => text.trim().split(/\s+/).filter(Boolean).length;

/** Split a markdown file into { title -> body } by its `## ` headings. */
function sections(markdown) {
  const found = new Map();
  let current = null;
  let buffer = [];
  let inFence = false;
  for (const line of markdown.split(/\r?\n/)) {
    if (/^\s*```/.test(line)) inFence = !inFence;
    const heading = !inFence ? /^##\s+(.*?)\s*$/.exec(line) : null;
    if (heading) {
      if (current !== null) found.set(current, buffer.join('\n'));
      current = heading[1];
      buffer = [];
    } else if (current !== null) {
      buffer.push(line);
    }
  }
  if (current !== null) found.set(current, buffer.join('\n'));
  return found;
}

/**
 * Top-level bullets in a section body, each with its indented continuation lines
 * folded in, so a paragraph smuggled in under a bullet still counts as its words.
 */
function bullets(body) {
  const entries = [];
  let inBullet = false;
  for (const line of body.split('\n')) {
    if (/^[-*]\s+/.test(line)) {
      entries.push([line.replace(/^[-*]\s+/, '')]);
      inBullet = true;
    } else if (/^(---|###\s)/.test(line.trim())) {
      inBullet = false;
    } else if (inBullet && line.trim() !== '') {
      entries.at(-1).push(line.trim());
    }
  }
  return entries.map((parts) => parts.join(' '));
}

/** A short label for an entry, so a failure message points at the right bullet. */
const label = (entry) => {
  const plain = entry.replace(/\*\*/g, '').replace(/\[([^\]]*)\]\([^)]*\)/g, '$1');
  return plain.length > 72 ? `${plain.slice(0, 72)}…` : plain;
};

const staged = process.argv.includes('--staged');
const readBoardFile = async (name) => {
  if (!staged) return readFile(join(REPO_ROOT, name), 'utf8');
  try {
    return execFileSync('git', ['show', `:${name}`], {
      cwd: REPO_ROOT,
      encoding: 'utf8',
      maxBuffer: 1 << 28,
    });
  } catch {
    fail(`${name} is not in the git index; stage it before committing`);
    return '';
  }
};

if (staged) {
  const stagedFiles = execFileSync(
    'git',
    ['diff', '--cached', '--name-only', '--diff-filter=ACMRD', '-z'],
    { cwd: REPO_ROOT, encoding: 'utf8' },
  )
    .split('\0')
    .filter(Boolean);
  if (!stagedFiles.includes(BOARD) && !stagedFiles.includes(ARCHIVE)) {
    console.log(`${BOARD}: neither ${BOARD} nor ${ARCHIVE} staged; skipped.`);
    process.exit(0);
  }
}

const board = await readBoardFile(BOARD);
const archive = await readBoardFile(ARCHIVE);

const stats = process.argv.includes('--stats');

// ── Whole-file size ────────────────────────────────────────────────────────────
const bytes = Buffer.byteLength(board, 'utf8');
const lines = board.replace(/\r?\n$/, '').split(/\r?\n/).length;
if (bytes > LIMITS.totalBytes) {
  fail(
    `${BOARD} is ${bytes} bytes (limit ${LIMITS.totalBytes}). Roll finished work and old decision summaries into ${ARCHIVE}.`,
  );
}
if (lines > LIMITS.totalLines) {
  fail(`${BOARD} is ${lines} lines (limit ${LIMITS.totalLines}). Same fix: archive the old entries.`);
}

// ── The single status line ─────────────────────────────────────────────────────
const lastUpdated = /^_Last updated:.*$/m.exec(board);
if (!lastUpdated) {
  fail(`${BOARD} has no "_Last updated: …_" line: board-wide status belongs there and nowhere else.`);
} else if (words(lastUpdated[0]) > LIMITS.lastUpdatedWords) {
  fail(
    `The "Last updated" line is ${words(lastUpdated[0])} words (limit ${LIMITS.lastUpdatedWords}). It is a status line, not a summary of the whole project.`,
  );
}

// ── Per-section entry counts and entry lengths ─────────────────────────────────
const boardSections = sections(board);
for (const [name, rule] of Object.entries(LIMITS.sections)) {
  if (!boardSections.has(name)) {
    fail(`${BOARD} is missing the "## ${name}" section (or it was renamed: update ${BOARD} and this check together).`);
    continue;
  }
  const entries = bullets(boardSections.get(name));
  if (stats) {
    const longest = entries.reduce((max, e) => Math.max(max, words(e)), 0);
    console.log(`  ${name}: ${entries.length} entries, longest ${longest} words`);
  }
  if (entries.length > rule.maxEntries) {
    fail(
      `"${name}" has ${entries.length} entries (limit ${rule.maxEntries}). Move the oldest into ${ARCHIVE}.`,
    );
  }
  for (const entry of entries) {
    const count = words(entry);
    if (count > rule.maxWords) {
      fail(
        `"${name}" entry is ${count} words (limit ${rule.maxWords}): "${label(entry)}"\n` +
          `      → Put the full version in ${ARCHIVE} and leave a summary here.`,
      );
    }
  }
}

// ── The load-bearing check: no summary without an archived write-up ────────────
const notes = boardSections.get('📝 Notes & Decisions') ?? '';
const summarizedDates = new Set();
for (const entry of bullets(notes)) {
  const date = /^(?:\*\*)?(\d{4}-\d{2}-\d{2})\b/.exec(entry);
  if (!date) {
    fail(`A Notes & Decisions entry does not start with a date: "${label(entry)}"`);
    continue;
  }
  summarizedDates.add(date[1]);
}
for (const date of [...summarizedDates].sort()) {
  const hasWriteUp = new RegExp(`^- \\*\\*${date} · `, 'm').test(archive);
  if (!hasWriteUp) {
    fail(
      `${date} is summarized on the board but has no "- **${date} · …**" write-up in ${ARCHIVE}.\n` +
        `      → The archive is the record; the board is the summary. Write the long version there first.`,
    );
  }
}

if (stats) {
  console.log(`  total: ${bytes} bytes, ${lines} lines`);
}

if (problems.length > 0) {
  console.error(`\n${BOARD} needs tidying, ${problems.length} problem(s):\n`);
  for (const problem of problems) console.error(`  • ${problem}`);
  console.error(
    `\nThe rules and the reasoning are in "How to update this board" at the bottom of ${BOARD}.\n` +
      `Limits live in scripts/check-board.mjs.\n`,
  );
  process.exit(1);
}

console.log(`${BOARD} is within its limits (${bytes} bytes, ${lines} lines).`);
