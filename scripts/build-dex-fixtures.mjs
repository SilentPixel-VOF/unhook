#!/usr/bin/env node
// Compiles the Java sources in app/src/test/fixtures/<name>/ into app/src/test/resources/dex/<name>.dex.
//
// WHY THIS EXISTS. The code reader must be tested against real DEX files (docs/quality-baseline.md,
// "Detection tests against real APK fixtures"), and a binary fixture nobody can rebuild is a fixture
// nobody can trust. This script is how each one was made. It is a tool, not a check: run it after
// changing a fixture source and commit both.
//
// Needs `javac` on the PATH and the Android SDK (ANDROID_HOME, or X:/Android/Sdk). Dependency-free.

import { execFileSync } from 'node:child_process';
import { copyFileSync, existsSync, mkdirSync, mkdtempSync, readdirSync, rmSync, statSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const REPO_ROOT = join(dirname(fileURLToPath(import.meta.url)), '..');
const FIXTURES = join(REPO_ROOT, 'app/src/test/fixtures');
const OUT = join(REPO_ROOT, 'app/src/test/resources/dex');
const SDK = process.env.ANDROID_HOME || 'X:/Android/Sdk';
const BUILD_TOOLS = '36.0.0';
const D8 = join(SDK, 'build-tools', BUILD_TOOLS, process.platform === 'win32' ? 'd8.bat' : 'd8');

if (!existsSync(D8)) {
  console.error(`d8 not found at ${D8}. Set ANDROID_HOME or install build-tools ${BUILD_TOOLS}.`);
  process.exit(1);
}

const javaFiles = (dir) =>
  readdirSync(dir).flatMap((entry) => {
    const path = join(dir, entry);
    if (statSync(path).isDirectory()) return javaFiles(path);
    return entry.endsWith('.java') ? [path] : [];
  });
const classFiles = (dir) =>
  readdirSync(dir).flatMap((entry) => {
    const path = join(dir, entry);
    if (statSync(path).isDirectory()) return classFiles(path);
    return entry.endsWith('.class') ? [path] : [];
  });

mkdirSync(OUT, { recursive: true });
for (const name of readdirSync(FIXTURES)) {
  const src = join(FIXTURES, name);
  if (!statSync(src).isDirectory()) continue;
  const work = mkdtempSync(join(tmpdir(), `dex-${name}-`));
  try {
    execFileSync('javac', ['--release', '8', '-d', join(work, 'classes'), ...javaFiles(src)], { stdio: 'inherit' });
    // --min-api 26 is the app's minSdk: the DEX version apps like it ship.
    const d8Args = ['--min-api', '26', '--output', work, ...classFiles(join(work, 'classes'))];
    // A .bat file only runs through cmd on Windows.
    if (process.platform === 'win32') execFileSync('cmd', ['/c', D8, ...d8Args], { stdio: 'inherit' });
    else execFileSync(D8, d8Args, { stdio: 'inherit' });
    copyFileSync(join(work, 'classes.dex'), join(OUT, `${name}.dex`)); // a copy: the temp folder may be on another drive
    console.log(`${name}.dex`);
  } finally {
    rmSync(work, { recursive: true, force: true });
  }
}
