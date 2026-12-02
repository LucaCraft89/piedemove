# Play Console – Data safety and permission declarations (draft)

Draft answers written from the source on 2026-12-02. **Re-check each answer in the Console against
the wording Play shows on the day**: Google rewords these forms often. Nothing here has been
submitted.

Owner placeholders: `https://github.com/LucaCraft89/piedemove/blob/main/docs/store/privacy-policy.md`, luca@dallh2o.com.

## 0. Principle

Play's definition of **"collect"** is *transmitting data off the device*; data that is only
processed on the device is **not** collected. "Share" means transferring to a third party. So:

- Location used only on the phone: not collected.
- Location or search text sent to Photon, a third party: **collected and shared**, and the form must
  say so even though it is optional and the developer never sees it.

Being honest here is the safe course; under-declaring is what gets apps rejected.

## 1. Data safety form

**Does your app collect or share any of the required user data types?** Yes.

**Is all of the user data collected by your app encrypted in transit?** Yes (every request is HTTPS).

**Do you provide a way for users to request that their data be deleted?** The developer stores no
user data. Answer "No" for the question about a deletion mechanism only if Play lets you state that
no data is retained by you; otherwise state it in the policy (already there). *Owner to confirm
wording in the Console.*

### Data types

| Category / type | Collected | Shared | Optional | Purpose | Notes |
|---|---|---|---|---|---|
| Location → **Approximate location** | Yes | Yes (Photon / Komoot, third-party geocoder) | Yes (only sent when you use place search with a known reference point) | App functionality | The reference point is your position or the map's position, used to rank nearby results. Sent at full precision in the current code (see "Open items" below). If you later round it to ~1 km, approximate is the right type. |
| Location → **Precise location** | Yes, while the reference point is the GPS fix | Yes (same) | Yes | App functionality | Declare it as long as the app sends the unrounded value. |
| App activity → **In-app search history** | Yes | Yes (Photon) | Yes | App functionality | The text typed into place search. Not stored by the developer. |
| Everything else (name, email, contacts, financial, health, photos, files, audio, calendar, web history, device or other IDs, diagnostics, crash logs) | No | No | – | – | The app has no accounts, no analytics, no crash reporting, no advertising ID. |

**Processed ephemerally?** For Photon, this depends on Komoot's own retention, which is unverified.
Do not tick "ephemeral" unless you have confirmed it; leaving it unticked is the conservative
answer.

**IP address.** Play's form has no separate IP-address type; every network service sees the IP as
with any web request. The privacy policy states it.

### Not collected (state in the policy and in the Console)

Location used for the position dot, nearby stops and live-trip progress is processed on the device
only. Saved places, favourites, shortcuts, trip history and the live-trip log are stored on the
device only.

### Other App content answers

- **Ads:** no. **In-app purchases:** none. **Paid app:** no (the data licence from GTT is
  non-commercial; keep it free).
- **Target audience:** 18+ is the simple answer; the app is aimed at university students, which
  means adults and older teens. If you pick an age group that includes children, Play applies the
  Families policy. Do not tick "appeals to children".
- **News app / COVID / health / financial / government:** none of these. (The app uses a public
  authority's open data but is not a government app and does not claim to be: the in-app About
  already attributes GTT and Regione Piemonte.)
- **Content rating questionnaire:** no violence, no user-generated content, no sharing of location
  with other users (location goes only to a geocoder). Expected rating: "Everyone".

## 2. Permissions declaration

Declared in `AndroidManifest.xml`:

| Permission | Needed for |
|---|---|
| `INTERNET`, `ACCESS_NETWORK_STATE` | Timetables, real-time feeds, map tiles, place search |
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` | Position dot, "from my location", nearby stops, live trip |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_LOCATION` | Live trip with the screen off |
| `POST_NOTIFICATIONS` | The live-trip notification (Android 13+) |
| `VIBRATE` | "Get off now" cues |
| `WAKE_LOCK` | Keeps the live trip running while the screen is off |

Location is requested **at runtime, when you use a feature that needs it**, not at launch.
*(Owner/test: confirm on a device that the prompt appears on first use and that the app works if you
decline. I could not run the app here.)*

### Background location

The app declares **no** `ACCESS_BACKGROUND_LOCATION`. The live trip's location runs in a
foreground service with a visible notification, which Play handles under the foreground-service
declaration below, not under background location. Do not request the background permission.

### Foreground service – location declaration (Play Console → App content)

**Foreground service type:** Location.

**What user-facing feature uses it?**
> Live trip. A rider who has chosen a journey taps "Start" and the app follows their progress
> along the route: it tells them when to get off the bus, tram or metro, whether they missed their
> vehicle, and whether a connection is at risk. To do this while the phone is in a pocket, the app
> must keep receiving the device's location after the screen turns off.

**Why can't it be done without a foreground service?**
> Android stops delivering location to an app that is not on screen. A "get off now" cue that only
> works while the app is visible is useless on a bus, where the phone is in a pocket and the screen
> is off. The service runs only during a trip the user started, always shows an ongoing
> notification ("Viaggio live") with the current instruction, progress, and a "Termina" button, and
> stops when the trip ends or the user taps "Termina".

**Is the service user-initiated and visible?** Yes: started by the user's explicit action, with a
persistent notification.

**Is location shared with anyone during the service?** No. It is processed on the device and not
transmitted.

*Owner check before submitting:* confirm that the service really only runs during a live trip and
stops with it, on a device. The source says so, but the live-trip file's header comment still reads
"Foreground only … No background service", which contradicts the code (see Open items). Test on a
phone: start a trip, lock the screen, confirm the notification appears and fixes keep arriving, then
tap "Termina" and confirm the notification disappears.

### Demo video script (about 40 s, for the declaration)

Record the screen on a real phone; use an unlisted YouTube link or the Console's upload field.

1. **0–5 s** Home screen. Say/caption: "PiedeMove, live trip."
2. **5–12 s** Plan a trip, open the result, tap **Start** (or the live-trip button). Show the
   runtime permission prompts for location and notifications and tap allow.
3. **12–20 s** The live-trip screen follows the position. Caption: "Location is used only during
   this trip."
4. **20–28 s** Press the power button. Wake the phone: show the lock screen with the ongoing
   "Viaggio live" notification, progress bar and buttons.
5. **28–34 s** Walk or ride a short way (or use the simulated route); show the instruction in the
   notification changing, and the vibration cue if the video captures it.
6. **34–40 s** Tap **Termina** in the notification. Show the notification disappearing and the app
   back to normal.

Do not show private places or addresses in the video.

## 3. Open items found while writing this (not changed – outside this task's files)

1. **Stale comment.** `lib/location/live_trip.dart` header says "Foreground only … No background
   service", but `_listen()` configures `ForegroundNotificationConfig` (a foreground service that
   runs with the screen off). The Play declaration above follows the *code*. Fix the comment so a
   reviewer reading the source is not confused.
2. **Photon reference point precision.** `lib/places/photon.dart` rounds the reference point to
   ~1 km for its cache key, but sends the full-precision `lat`/`lon` to Photon. Rounding the sent
   value to two decimals would be enough for ranking, would let you declare approximate rather than
   precise location, and is a smaller thing to explain to Komoot's logs. Decision for the owner.
3. **Replacement location plugin.** If the Play build keeps `geolocator` (with Play Services in the
   APK), Play does not mind, but the Data safety form should still state accurately that no
   location leaves the device apart from the Photon bias above.
4. **GTT licence.** The GTT data licence is non-commercial: keep the Play listing free, with no ads
   or purchases. A courtesy note to GTT is drafted in `play-listing-checklist.md`.
