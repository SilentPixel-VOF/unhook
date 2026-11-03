# Google trackers from the Exodus Privacy database

`google-trackers.json` is the tracker data inside the Unhook app (made by SilentPixel V.O.F.): a
filtered copy of the Exodus Privacy tracker database, offered here in machine-readable form as its
licence asks.

## Licence

The Exodus Privacy tracker database (https://exodus-privacy.eu.org) is made available under the
Open Database License 1.0 (https://opendatacommons.org/licenses/odbl/1.0/); its individual entries
under the Database Contents License 1.0 (https://opendatacommons.org/licenses/dbcl/1.0/). This
filtered copy is itself offered under the ODbL 1.0.

Attribution: tracker signatures from Exodus Privacy (https://exodus-privacy.eu.org).

## Source

https://reports.exodus-privacy.eu.org/api/trackers, fetched directly on 2026-11-03 13:59 GMT (HTTP Date header).

## How it was made

From every tracker in the source, kept: those whose website, as Exodus records it, is on one of
these domains (the domain itself or a subdomain), and that have a code signature.

- google.com: Google's own domain
- withgoogle.com: a Google domain (Google's product sites)
- doubleclickbygoogle.com: DoubleClick, owned by Google since 2008
- crashlytics.com: Crashlytics, owned by Google since 2017 (now Firebase Crashlytics)

A name or a signature that mentions Google decides nothing. Trackers without a code signature are
left out: Exodus knows them only by network traffic, which an app without network access cannot
see. Left out for that reason: 5 Google DoubleClick, 71 Google Ads.

Fields are renamed to camelCase (`code_signature` becomes `codeSignature`) and each entry gains
`ownerEvidence`, the reason it counts as Google's. Nothing else is changed.

## The file

- 7 trackers: 27 Google CrashLytics, 48 Google Analytics, 49 Google Firebase Analytics, 105 Google Tag Manager, 240 Google Analytics Plugin (Cordova), 312 Google AdMob, 387 Anvato (A Google Company).
- SHA-256 of `google-trackers.json`: `e24f7965f51a6e4a9aba4ff44de4e47fce6d868beda2ab203adbe38383c6a985`
