#!/usr/bin/env node
// Writes docs/cards.md: the text of every card in app/src/main/assets/replacements.json, laid out
// as the card shows it, so a person can read and review all of them, not only the ones for apps on
// the phone at hand.
//
// WHY THIS EXISTS. Every entry is a published claim a person accepted (CLAUDE.md, "Nothing
// published that is not true"), yet the app only shows the cards for the Google apps installed, so
// on 2026-10-02 the user had no way to read the twenty entries for apps on neither test phone.
// The headings and labels come from strings.xml, so the file reads as the card does.
//
// `--check` (hook and CI) fails when docs/cards.md does not match the data, so it is never stale:
// run `node scripts/build-cards.mjs` after changing either file. Dependency-free (node:* only).

import { readFileSync, writeFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { dirname, join } from 'node:path';

const REPO_ROOT = join(dirname(fileURLToPath(import.meta.url)), '..');
const DATA = 'app/src/main/assets/replacements.json';
const STRINGS = 'app/src/main/res/values/strings.xml';
const OUT = 'docs/cards.md';

// The name each app usually shows. The app itself reads the name from the phone; this file has no
// phone, so the names live here. A new entry without one fails the build, so the list keeps up.
const NAMES = {
  'com.google.android.apps.docs.editors.slides': 'Slides',
  'com.google.android.apps.tasks': 'Tasks',
  'com.google.android.apps.youtube.music': 'YouTube Music',
  'com.google.android.apps.tachyon': 'Meet',
  'com.google.android.apps.magazines': 'Google News',
  'com.google.android.apps.recorder': 'Recorder',
  'com.google.android.apps.weather': 'Weather',
  'com.google.android.apps.walletnfcrel': 'Google Wallet',
  'com.google.android.apps.bard': 'Gemini',
  'com.google.android.apps.googleassistant': 'Assistant',
  'com.google.android.apps.chromecast.app': 'Google Home',
  'com.google.android.apps.pixel.creativeassistant': 'Pixel Studio',
  'com.google.android.apps.pixelmigrate': 'Data Restore Tool',
  'com.google.android.safetycore': 'Android System SafetyCore',
  'com.google.android.gms.supervision': 'Google Play services for supervision',
  'com.google.earth': 'Google Earth',
  'com.google.intelligence.sense': 'Pixel Ambient Services',
  'com.android.chrome': 'Chrome',
  'com.google.android.inputmethod.latin': 'Gboard',
  'com.google.android.youtube': 'YouTube',
  'com.google.android.apps.messaging': 'Messages',
  'com.google.android.dialer': 'Phone',
  'com.google.android.apps.maps': 'Maps',
  'com.google.android.contacts': 'Contacts',
  'com.google.android.apps.authenticator2': 'Google Authenticator',
  'com.google.android.gm': 'Gmail',
  'com.google.android.calendar': 'Calendar',
  'com.google.android.keep': 'Keep Notes',
  'com.google.android.apps.photos': 'Photos',
  'com.google.android.apps.docs': 'Drive',
  'com.android.vending': 'Play Store',
  'com.google.android.calculator': 'Calculator',
  'com.google.android.deskclock': 'Clock',
  'com.google.android.apps.nbu.files': 'Files by Google',
  'com.google.android.apps.translate': 'Translate',
  'com.google.android.apps.docs.editors.docs': 'Docs',
  'com.google.android.apps.docs.editors.sheets': 'Sheets',
  'com.google.chromeremotedesktop': 'Chrome Remote Desktop',
  'com.google.android.googlequicksearchbox': 'Google (the search app)',
  'com.google.android.gms': 'Google Play services',
  'com.google.android.gsf': 'Google Services Framework',
  'com.google.android.projection.gearhead': 'Android Auto',
  'com.google.android.apps.wellbeing': 'Digital Wellbeing',
  'com.google.ar.core': 'Google Play Services for AR',
  'com.google.android.accessibility.soundamplifier': 'Sound Amplifier',
  'com.google.android.printservice.recommendation': 'Print service recommendations',
  'com.google.android.apps.restore': 'Data Restore Tool',
  'com.google.android.syncadapters.contacts': 'Google Contacts Sync',
  'com.google.android.tts': 'Speech Services by Google',
  'com.google.android.as': 'Android System Intelligence',
  'com.google.android.as.oss': 'Private Compute Services',
  'com.google.android.contactkeys': 'Contact key verification',
  'com.google.android.apps.safetyhub': 'Personal Safety',
  'com.google.android.accessibility.switchaccess': 'Switch Access',
  'com.google.android.apps.subscriptions.red': 'Google One',
  'com.google.android.play.games': 'Google Play Games',
  'com.google.android.videos': 'Google TV (Play Movies)',
  'com.google.ar.lens': 'Google Lens',
  'com.google.android.apps.youtube.creator': 'YouTube Studio',
  'com.google.ambient.streaming': 'App streaming to a Chromebook',
  'com.google.vr.vrcore': 'Google VR Services',
  'com.google.android.apps.setupwizard.searchselector': 'Search engine choice at setup',
  'com.google.android.feedback': 'Google Feedback',
  'com.google.android.gms.location.history': 'Location History',
  'com.google.android.onetimeinitializer': 'One-time setup',
  'com.google.android.partnersetup': 'Google Partner Setup',
  'com.google.android.ims': 'Carrier Services (RCS chat)',
  'com.google.android.verifier': 'Google Play Protect',
  'com.google.android.webview': 'Android System WebView',
  'com.google.android.marvin.talkback': 'TalkBack',
  'com.google.android.setupwizard': 'Android Setup',
  'com.google.android.tag': 'NFC tags',
  'com.google.android.carrier': 'Carrier settings',
  'com.google.android.euicc': 'eSIM manager',
  'com.google.android.wfcactivation': 'Wi-Fi calling setup',
  'com.google.android.apps.carrier.carrierwifi': 'Carrier Wi-Fi',
  'com.google.android.configupdater': 'ConfigUpdater',
  'com.google.android.apps.turbo': 'Device Health Services',
  'com.google.android.apps.wallpaper': 'Wallpapers',
  'com.google.android.apps.work.oobconfig': 'Work phone setup',
};

const read = (path) => readFileSync(join(REPO_ROOT, path), 'utf8');

function strings() {
  const out = {};
  for (const [, name, text] of read(STRINGS).matchAll(/<string name="([^"]+)">(.*?)<\/string>/g)) {
    out[name] = text.replace(/\\'/g, "'").replace(/\\"/g, '"').replace(/&amp;/g, '&');
  }
  return (name, ...args) => {
    const text = out[name];
    if (text === undefined) throw new Error(`${STRINGS} has no string ${name}`);
    return args.reduce((t, arg, i) => t.replace(`%${i + 1}$s`, arg), text);
  };
}

function build() {
  const s = strings();
  const { replacements } = JSON.parse(read(DATA));
  const missingNames = replacements.map((e) => e.packageName).filter((p) => !NAMES[p]);
  if (missingNames.length) {
    throw new Error(`scripts/build-cards.mjs has no name for: ${missingNames.join(', ')}`);
  }

  const effort = (band) => s(`effort_${band.toLowerCase()}`);
  const platform = (p) => s(`platform_${p.toLowerCase()}`);
  const ORDER = ['WINDOWS', 'MAC', 'LINUX', 'IPHONE', 'WEB'];

  const groups = [
    ['SWAP', 'Swap'],
    ['DISABLE', 'Disable'],
    ['LAST', 'Do this last'],
    ['LEAVE', 'Leave in place'],
  ];

  const lines = [
    '# Every card',
    '',
    `Generated by \`node scripts/build-cards.mjs\` from \`${DATA}\`; do not edit by hand. It shows`,
    "what each app's card says, whether or not the app is on a phone at hand. The app's own name",
    'comes from the phone; the names here are the usual ones.',
    '',
  ];
  for (const [verdict, title] of groups) {
    const n = replacements.filter((e) => e.verdict === verdict).length;
    lines.push(`- ${title}: ${n}`);
  }

  for (const [verdict, title] of groups) {
    lines.push('', `## ${title}`);
    for (const e of replacements.filter((x) => x.verdict === verdict)) {
      lines.push('', `### ${NAMES[e.packageName]}`, '');
      lines.push(`\`${e.packageName}\`, reviewed ${e.reviewed}`);
      const section = (name, text) => {
        if (text) lines.push('', `**${s(name)}**`, '', text);
      };
      if (verdict === 'SWAP') {
        section('card_section_why', e.why);
        lines.push('', `**${s('card_section_alternatives')}**`, '');
        // As the card lists them: the most it replaces first, the data's order within a rating
        // (Replacement.ranked).
        const RANK = ['FULL', 'MOST', 'PART'];
        const ranked = e.alternatives
          .map((a, i) => [a, i])
          .sort(([a, i], [b, j]) => RANK.indexOf(a.covers) - RANK.indexOf(b.covers) || i - j)
          .map(([a]) => a);
        for (const a of ranked) {
          const parts = [`${s(`card_covers_${a.covers.toLowerCase()}`)}.`, a.note];
          if (a.missing) parts.push(s('card_alternative_missing', a.missing));
          if (a.platforms.length) {
            const names = [...a.platforms].sort((x, y) => ORDER.indexOf(x) - ORDER.indexOf(y));
            parts.push(s('card_platforms_also', names.map(platform).join(', ')));
          } else if (!e.phoneOnly) {
            parts.push(s('card_platforms_android_only'));
          }
          parts.push(a.links.map((l) => `<${l.url}>`).join(', '));
          lines.push(`- **${a.name}**: ${parts.join(' ')}`);
        }
        lines.push('', `**${s('card_section_steps')}**`, '');
        lines.push([s('card_effort', effort(e.effort)), e.effortNote].filter(Boolean).join(' '));
        if (e.steps.length) {
          lines.push('');
          e.steps.forEach((step, i) => lines.push(`${i + 1}. ${step}`));
        } else {
          lines.push('', s('card_steps_missing'));
        }
        section('card_section_after', e.whenDisabled);
      } else if (verdict === 'DISABLE') {
        section('card_section_lose', e.whenDisabled);
      } else if (verdict === 'LAST') {
        section('card_section_last', e.why);
        if (e.loses?.length) {
          // As the card groups them: the ones something replaces, then the rest.
          lines.push('', `**${s('card_section_lose')}**`);
          const replaced = e.loses.filter((l) => l.instead);
          const gone = e.loses.filter((l) => !l.instead);
          for (const [name, group] of [['card_loss_replaced', replaced], ['card_loss_gone', gone]]) {
            if (!group.length) continue;
            lines.push('', `*${s(name).replace('%1$d', group.length)}*`, '');
            for (const l of group) {
              const instead = l.instead ? ` ${s('card_loss_instead')} ${l.instead}` : '';
              lines.push(`- **${l.name}**: ${l.what}${instead}`);
              // The apps its own page lists, in the card's order.
              const RANK = ['FULL', 'MOST', 'PART'];
              const ranked = (l.alternatives ?? [])
                .map((a, i) => [a, i])
                .sort(([a, i], [b, j]) => RANK.indexOf(a.covers) - RANK.indexOf(b.covers) || i - j)
                .map(([a]) => a);
              for (const a of ranked) {
                const parts = [`${s(`card_covers_${a.covers.toLowerCase()}`)}.`, a.note];
                if (a.missing) parts.push(s('card_alternative_missing', a.missing));
                parts.push(a.links.map((k) => `<${k.url}>`).join(', '));
                lines.push(`  - **${a.name}**: ${parts.join(' ')}`);
              }
            }
          }
        }
      } else {
        section('card_section_leave', e.why);
      }
    }
  }
  return lines.join('\n') + '\n';
}

const text = build();
if (process.argv.includes('--check')) {
  let current = '';
  try {
    current = read(OUT);
  } catch {}
  if (current !== text) {
    console.error(`${OUT} does not match ${DATA}: run node scripts/build-cards.mjs`);
    process.exit(1);
  }
  console.log(`${OUT} matches the data.`);
} else {
  writeFileSync(join(REPO_ROOT, OUT), text);
  console.log(`Wrote ${OUT}.`);
}
