# DEX fixtures

Tiny apps compiled to real DEX files, so the code reader and the tracker matching are tested
against the format Android uses, not against a list of strings. The classes only borrow the names
of real Google classes; they contain no code of Google's.

- `trackers/`: Firebase Analytics and an AdMob class, plus the app's own classes.
- `playservices/`: a Play services class and nothing a tracker signature matches.
- `clean/`: no Google class; the name of one appears only inside a string, which must not match.

Rebuild after changing a source: `node scripts/build-dex-fixtures.mjs` (needs `javac` and the
Android SDK's `d8`). The output goes to `app/src/test/resources/dex/`.
