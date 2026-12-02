# IzzyOnDroid inclusion request (draft)

Status: draft, nothing filed. Written 2026-12-02 from the repository.

**Where:** IzzyOnDroid takes inclusion requests as an issue (and/or a metadata merge request) on
their GitLab project, `https://gitlab.com/IzzyOnDroid/repo`. Open the project's README and issue
template first: the required fields change. Paste the text below into whatever form it asks for.

**Before you file, all of these must be true** (I could not verify them from this container):

- [ ] A **signed** release exists on GitHub whose assets include `piedemove-<version>-foss.apk`
      (the CI job for this build is being written separately; until it runs, there is nothing to
      point Izzy at).
- [ ] The `-foss` APK really has **no Google Play Services / Firebase** classes. Check with
      `./gradlew :app:dependencies --configuration releaseRuntimeClasspath | grep -i gms` (no hits)
      and `apkanalyzer dex packages piedemove-<version>-foss.apk | grep -i gms` (no hits). Do not
      make the "no gms" claim below until you have seen this.
- [ ] The APK is signed with the real release key (`apksigner verify --print-certs`), the same key
      as the normal GitHub APK, whose certificate fingerprint is in
      `android/release-cert-sha256.txt`.
- [ ] You have installed that exact APK on a phone and the golden trip works.

---

## Request text

**Title:** Inclusion request: PiedeMove (`com.piedemove.piedemove`)

**App:** PiedeMove, an offline-first public-transport planner for Turin that minimises walking
(for riders with the free student pass). Bus, tram, metro, funicular. No accounts, no backend, no
ads, no analytics, no Google services.

**Source code:** https://github.com/LucaCraft89/piedemove
**Licence:** MIT (`LICENSE`). Third-party data licences are listed in `NOTICE.md`.
**Category (suggested):** Navigation / Public Transport
**Languages:** Italian and English store texts (`fastlane/metadata/android/{en-US,it-IT}`).

**Release / APK:** GitHub Releases, https://github.com/LucaCraft89/piedemove/releases. The Izzy
build is the asset named `piedemove-<version>-foss.apk`. It is signed by the project's release key
(the same key as the other release APKs; fingerprint in `android/release-cert-sha256.txt`).
Please tell me how you want me to name it so your updater picks only that file: the release also
carries other APKs for sideloaders (the full APK, plus `-arm64` and `-armv7` splits).

**Pre-releases:** the current line is `0.9.0-beta.N` (GitHub pre-releases). Please tell me whether
you include pre-releases, or whether I should wait for a stable 1.0 tag.

**Store listing metadata:** already in the repo in fastlane format
(`fastlane/metadata/android/<locale>/`: `title.txt`, `short_description.txt`,
`full_description.txt`, `images/icon.png`, `images/phoneScreenshots/`, `changelogs/<versionCode>.txt`).

**The FOSS build is a separate variant.** The same source is built twice:

| | GitHub APK | `-foss` APK (this request) |
|---|---|---|
| Location plugin | `geolocator` (pulls in Google Play Services location) | small in-repo replacement plugin, plain Android `LocationManager`, no Google libraries |
| Self-update check against `api.github.com` | on | **off** (`--dart-define=PM_UPDATER=false`); Izzy delivers updates |
| MapLibre Play-Services location | n/a | off (`maplibre_gl.playServicesLocation=false`) |

I confirmed with `<fill in the command and date you ran>` that the `-foss` APK contains no
`com.google.android.gms` classes.

**Anti-features I expect, and why (please correct me):**

- **NonFreeNet** (depends on non-free network services): the timetable and real-time feeds come from
  GTT S.p.A., published under a licence that allows **non-commercial use only**
  (https://www.gtt.to.it/gtt_gtfs_license.html), plus Regione Piemonte open data (CC BY 4.0). The
  other services the app contacts are open: OpenFreeMap (map tiles) and Photon (place search),
  both OpenStreetMap-based; line and walking data come from the project's own GitHub releases. I would label NonFreeNet
  because the main data source is not under a free licence. The app is useless for Turin without it,
  and GTT's feed is not an app-specific proprietary API, but I'd rather you decide.
- **NonFreeAssets** (possible): `assets/lines.bin.gz`, `ambient.json.gz` and `connectors.json.gz`
  are derived partly from GTT line data and therefore inherit GTT's non-commercial terms; the other
  bundled assets (`walk_graph.pmwg.gz`, `entrances.json.gz`) are OpenStreetMap-derived under ODbL.
  The source code is MIT, the data files are not. Details in `NOTICE.md`. If this means the repo
  doesn't meet your inclusion rules, tell me and I will talk to GTT or ship those assets as a
  separate download.
- **NonFreeDep:** none intended in the `-foss` build; this is what the gms check above is for.
- **Tracking / Ads / NonFreeAdd:** none. No analytics SDKs, no advertising, no accounts.

**Permissions** (`AndroidManifest.xml`): `INTERNET`, `ACCESS_NETWORK_STATE`,
`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `FOREGROUND_SERVICE`,
`FOREGROUND_SERVICE_LOCATION`, `POST_NOTIFICATIONS`, `VIBRATE`, `WAKE_LOCK`. Location is processed on
the device; it is never sent anywhere (apart from an optional reference point sent to the Photon
geocoder to rank nearby search results; see `docs/store/privacy-policy.md`). The foreground service
runs only during a live trip started by the user, with an ongoing notification.

**Maintenance:** one maintainer, actively developed, issues at
https://github.com/LucaCraft89/piedemove/issues. Contact: `<CONTACT_EMAIL>`.

**Reproducible build?** Not claimed. CI (GitHub Actions) builds the release; a pinned Flutter
version is used. I have not verified byte-for-byte reproducibility.

---

## Notes for the owner

- The fastlane tree already exists and is the same one Izzy and F-Droid read, so no extra metadata
  work is needed for Izzy; just keep `changelogs/<versionCode>.txt` in step with each release.
- Izzy may ask for `Binaries:` or release-notes details in its own metadata file. That's their side
  of the process; they'll tell you.
- You may get questions about the non-commercial data; the honest answer is the one in `NOTICE.md`.
