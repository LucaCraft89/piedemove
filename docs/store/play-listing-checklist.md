# Google Play listing checklist (draft)

Ordered Console steps. Written 2026-12-02. **Play's rules and Console labels move: check each item
against what the Console shows today** (especially the testing requirement). Nothing here has been
done.

## 0. Before touching the Console

- [ ] Real release keystore exists and is **backed up** in two places (password manager + offline).
      Losing the signing key means you can't update the app under the same identity.
- [ ] GitHub secrets `PM_KEYSTORE_BASE64`, `PM_KEYSTORE_PASSWORD`, `PM_KEY_ALIAS`, `PM_KEY_PASSWORD`
      are set, so the release workflow isn't `[debug-signed]`. A debug-signed AAB is rejected.
- [ ] `flutter analyze`, `flutter test` green; the release workflow built `play-aab`.
- [ ] Privacy policy published at a public URL (`docs/store/privacy-policy.md`, with
      luca@dallh2o.com filled in).
- [ ] Courtesy note to GTT sent (below).

## 1. Developer account

1. Create a Google Play developer account at https://play.google.com/console (one-time fee, about
   US$25 at the time of writing).
2. Choose **personal** or **organisation**. Personal accounts created recently have extra
   requirements (step 5). An organisation account needs a D-U-N-S number and, as far as I know, is exempt
   from the closed-test requirement, but needs a registered organisation: this project isn't one, so
   *personal* is the realistic choice.
3. Complete identity verification (government ID, address, a verified phone). A personal account
   shows your legal name and address on the store page unless Google offers a hiding option for
   your account type: check before paying, because it's public.

## 2. Signing key choice (decide before the first upload; hard to undo)

Play App Signing is mandatory for new apps. Two ways:

| | A. Upload your own key **as the app signing key** | B. Let Google generate the app signing key; your key is only the **upload key** |
|---|---|---|
| Play-installed APK is signed with | your release key | Google's key |
| Same signature as the GitHub and Izzy APKs | **yes**: users can move between sources and update across them | **no**: a user can't update a Play install with the GitHub or Izzy APK (and vice versa) without uninstalling, losing app data |
| Risk | the key is also your update lifeline, so protect it (same as today) | you can reset a lost upload key through Play support |

**Recommendation: A**, because you are distributing the same app through three channels and shared
signatures keep the data-keeping update path. In the Console, when creating the app and enrolling in
Play App Signing, choose "Upload a key exported from Java Keystore" using Google's `pepk.jar` tool
(the Console gives the exact command), and use the same key as the upload key too, or a second one.
*Verify the current wording and the `pepk` procedure in the Console.*

## 3. Create the app

- [ ] App name `PiedeMove`; default language Italian (it-IT) or English: the fastlane texts exist
      in both (`fastlane/metadata/android/`).
- [ ] App or game: App. Free or paid: **Free** (and it must stay free: GTT's data licence is
      non-commercial).
- [ ] Declarations: no ads, no in-app purchases.

## 4. App content (all of these, before any release)

- [ ] Privacy policy URL.
- [ ] Data safety form: `play-data-safety.md`.
- [ ] Foreground service (location) declaration + demo video: `play-data-safety.md`.
- [ ] Content rating questionnaire (expected "Everyone").
- [ ] Target audience: 18+ is the simplest.
- [ ] Ads: no. Government app: no. Financial features: none. Health: none. News: no.
- [ ] Store listing: short and full descriptions (from `fastlane/metadata/android/*`), the icon
      (512×512), a feature graphic (1024×500, **not yet made**), and phone screenshots (already in
      fastlane, check they meet Play's size/ratio rules).

## 5. Testing track (before production)

As far as I know, **new personal developer accounts must run a closed test with at least 12
testers who stay opted in for 14 days before they can apply for production access.** Verify the
current numbers in the Console; Google has changed them before.

1. Testing → Closed testing → create a track; add testers by email list or Google Group.
2. Upload the AAB (step 6), add release notes, roll out to the track.
3. Get 12+ real people to opt in via the link and keep the app installed for 14 days. Friends,
   classmates, the Turin student communities are the natural source.
4. Then Production → "Apply for access"; Google reviews, answer the questions about testing
   honestly.

## 6. The bundle

- Take `play-aab` from the release workflow run (Actions → the run → Artifacts) and upload
  `play.aab` to the track.
- It's built with `PM_UPDATER=false`, so the app does not check GitHub for updates. Verify on a
  phone: Settings has no "check for updates" row.
- Every upload needs a higher `versionCode` (the `+N` in `pubspec.yaml`) than any earlier upload.

## 7. Review and release

- Expect the review to ask about: the foreground-service location use, the data-safety form, the
  data licence/attribution and the beta label in the version name (`0.9.0-beta.N`). A production
  1.0 name looks better to reviewers; a closed-test beta name is fine.
- After production approval, keep `CHANGELOG`/fastlane changelogs in step with each `versionCode`.

## 8. Courtesy note to GTT (send before going public)

GTT's licence allows non-commercial use with attribution; it also requires written authorisation for
anything commercial. A free app on Play is not commercial, but a heads-up is cheap and avoids
surprises. Fill in the contact; GTT's open-data page lists one at https://www.gtt.to.it/open.

**Italiano**

> Oggetto: App gratuita e open source che usa i dati GTT (PiedeMove)
>
> Buongiorno,
> sono `<NOME>`, sviluppatore di PiedeMove, un'app Android gratuita e open source
> (https://github.com/LucaCraft89/piedemove) che aiuta gli studenti con la PieMove card a
> pianificare spostamenti a Torino riducendo i metri a piedi. Usa i dati GTFS e GTFS-Realtime
> pubblicati da GTT secondo la licenza GTT GTFS Open Data License, solo per uso non commerciale e
> con l'attribuzione richiesta ("Data source: GTT S.p.A. – Gruppo Torinese Trasporti").
> Vorrei pubblicarla anche su Google Play e IzzyOnDroid, sempre gratuita, senza pubblicità né
> acquisti. Se avete obiezioni o richieste (attribuzione, frequenza delle richieste ai server), vi
> prego di scrivermi a luca@dallh2o.com.
> Grazie, `<NOME>`

**English**

> Subject: Free open-source app using GTT data (PiedeMove)
>
> Hello,
> I'm Luca Dall'Acqua, the developer of PiedeMove, a free open-source Android app
> (https://github.com/LucaCraft89/piedemove) that helps students with the PieMove card plan trips
> in Turin with less walking. It uses the GTFS and GTFS-Realtime data GTT publishes under the GTT
> GTFS Open Data License, for non-commercial use only and with the required attribution
> ("Data source: GTT S.p.A. – Gruppo Torinese Trasporti"). I'd like to also publish it on Google
> Play and IzzyOnDroid, still free, with no ads and no purchases. If you have any objection or
> request (attribution, request rate to your servers), please write to luca@dallh2o.com.
> Thanks, Luca Dall'Acqua

## 9. After release

- [ ] Keep the version row/update check out of the Play build (it is, via `PM_UPDATER=false`).
- [ ] Watch the load on third-party services at Play scale: Photon (`photon.komoot.io`) and
      OpenFreeMap tiles are public fair-use services, and the GitHub release downloads of the line
      and walking-path data are served by GitHub. (Overpass is used only by CI, not by the app.)
