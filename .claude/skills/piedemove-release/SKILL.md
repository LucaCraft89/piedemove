---
name: piedemove-release
description: Licensing, data attribution, fair use, the regional-feed phase, and the GitHub APK release checklist. Load for phase 9, phase 10 or any licence/attribution question.
---

# Release

## Phase 9 — regional buses — **done**

Ingest rules and merged-feed numbers live in `piedemove-data`
("Regional feed"). What the UI does with them:

- `RideOption.scheduledOnly` / `Leg.scheduledOnly` carry the flag out of the
  planner; `ScheduledOnlyNote` (`lib/ui/widgets/scheduled_only.dart`) is the
  marker, shown on each scheduled-only trip leg and at the top of the line
  sheet ("Bus extraurbano · solo orario").
- Regional legs have no snapped geometry, so they draw as approximate chords.
- About lists Regione Piemonte, CC-BY 4.0, "senza tempo reale".

## Phase 10 — release

- README with the full description, plus the **truthful** data-gap list: GTT has
  no transfers file, footpaths are estimated, the regional feed has no realtime,
  OSM path quality varies.
- Licence file: MIT or Apache-2.0, chosen at release.
- **Verify each dataset's licence text at release time**, not from memory.
- Confirm the OSM-derived cache stays on-device and is **not redistributed**.
- In-app About complete (see `piedemove-ui` §11.8).
- APK published on GitHub (`github.com/LucaCraft89/piedemove`). No monetisation.
- Then **GATE 3**: final acceptance on the phone by the user.

## Fair use, always

Attribute all data. Cache Overpass, Photon and tile requests. Identify the app
in the User-Agent. **Never use Google Maps data or APIs.** No credentials in
prompts, notes, skills or commits.

## Licences verified 2026-09-24

GTT's own page (gtt.to.it/gtt_gtfs_license.html) is **non-commercial only** with fixed attribution
("Data source: GTT S.p.A. – Gruppo Torinese Trasporti" + link), stricter than the CC-BY on
dati.gov.it/aperTO. So: no ads, no monetisation, ever. Regione Piemonte: CC BY 4.0. OSM-derived
assets: ODbL. Details in `NOTICE.md`.

## Store builds (drafted 2026-12-02; paperwork in `docs/store/`)

Three builds of one source, one `applicationId` (`com.piedemove.piedemove`), one signing key:

| Build | Where | Location plugin | Updater (`PM_UPDATER`) | Asset |
|---|---|---|---|---|
| Normal APK | GitHub releases (sideload) | `geolocator` | **on** (default) | `piedemove-<v>.apk` (+ arm64/armv7) |
| `-foss` APK | IzzyOnDroid (pulls from the GitHub release) | `packages/geolocator_foss` via `pubspec_overrides`, plain `LocationManager`, **no gms** | off | `piedemove-<v>-foss.apk` |
| AAB | Google Play | `geolocator` (gms accepted) | off | `play.aab`, workflow artifact `play-aab` |

- **The `-foss` build and `packages/geolocator_foss` are being written separately.** Before claiming
  "no gms" anywhere, check the APK: `./gradlew :app:dependencies --configuration
  releaseRuntimeClasspath | grep -i gms` and `apkanalyzer dex packages <apk> | grep -i gms`.
  Also needs `maplibre_gl.playServicesLocation=false` in `android/gradle.properties` (maplibre has its
  own gms path; unverified default).
- **Switches.** `--dart-define=PM_UPDATER=false` drops the GitHub self-update check and its UI (Play
  forbids self-updating outside Play; Izzy updates the app itself). `PM_ALLOW_DEBUG_SIGNING=true`
  (env) or `-PpmAllowDebugSigning=true` lets a *release* build sign with the debug key; without it a
  release build with no keystore **fails**. Never use it for anything published.
- **Signing.** All three use the same release key (`PM_KEYSTORE_*` secrets / `key.properties`,
  fingerprint in `android/release-cert-sha256.txt`). Same key means users can update across the GitHub
  and Izzy installs. For Play, upload this key as the *app signing key* at app creation, otherwise the
  Play install has Google's signature and can't be updated from the other sources. Decide before the
  first upload. A `[debug-signed]` AAB is rejected by Play.
- **What leaves the device** (feeds, OpenFreeMap tiles, Photon search text + a reference point,
  GitHub release manifests): see `docs/store/privacy-policy.md`. The app does **not** call Overpass
  (only CI/tools do). Photon's reference point is sent at full precision; Data safety answers assume
  that.
- **Paperwork:** `docs/store/privacy-policy.md` (EN+IT, needs `<CONTACT_EMAIL>`),
  `play-data-safety.md` (Data safety + foreground-service-location declaration + demo script),
  `play-listing-checklist.md` (Console steps, key choice, 12-tester/14-day closed test for new
  personal accounts, GTT courtesy email), `izzyondroid-request.md`.
- **GTT licence still rules:** free, no ads, no purchases, exact attribution, on every store.
