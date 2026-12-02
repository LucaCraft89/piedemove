# geolocator_foss

A drop-in stand-in for the `geolocator` plugin, Android only, built on
`android.location.LocationManager`. **No Google Play Services, no Firebase.**
It exists so the IzzyOnDroid build has no non-free dependency.

The pubspec `name:` is `geolocator`, so the app keeps
`import 'package:geolocator/geolocator.dart'` and no call site changes. The app
selects this package with:

```yaml
dependency_overrides:
  geolocator:
    path: packages/geolocator_foss
```

`dependency_overrides` is project-wide, not per build flavor: it applies to every
build made from that pubspec. Whoever wires it in decides how the Izzy and Play
builds differ (a second pubspec, a CI step that appends the override, ...).

## Surface

Only what PiedeMove calls, same names and semantics as geolocator 14:

| API | Notes |
| --- | --- |
| `Geolocator.isLocationServiceEnabled()` | master switch (API 28+), else GPS or network provider |
| `Geolocator.checkPermission()` | `denied` until asked; `whileInUse`; `always` only with background location |
| `Geolocator.requestPermission()` | asks fine + coarse together; `deniedForever` when refused and the system will not ask again |
| `Geolocator.getLastKnownPosition()` | newest fix of any enabled provider; throws `PermissionDeniedException` |
| `Geolocator.getPositionStream(locationSettings:)` | typed errors in the stream, then the stream ends |
| `Geolocator.openLocationSettings()` / `openAppSettings()` | |
| `Position`, `LocationAccuracy`, `LocationPermission` | same fields, constructor, enum order |
| `LocationSettings`, `AndroidSettings`, `ForegroundNotificationConfig`, `AndroidResource` | |
| exceptions | `PermissionDeniedException`, `LocationServiceDisabledException`, `PermissionRequestInProgressException`, `ActivityMissingException` |

Extra, not in geolocator: `Geolocator.updateForegroundNotification(title:, text:)`.

## Differences from geolocator

- Providers are GPS and network only (no passive, no fused). High accuracy
  prefers GPS and falls back to network if GPS is off; lower accuracy prefers
  network. Fixes can be coarser indoors than with Google's fused provider.
- `forceLocationManager` and `enableWifiLock` are accepted and ignored
  (always LocationManager; no Wi-Fi lock, which would need another permission).
  `timeLimit`, `useMSLAltitude`, `serviceStatusStream`, `getCurrentPosition`,
  `distanceBetween`, `bearingBetween` and the iOS/web settings are not provided.
- Foreground service: notification id `75415` and channel `geolocator_channel_01`,
  the same as geolocator_android's, because the app rewrites that notification
  from `MainActivity`. A stream restart keeps the notification already showing
  instead of resetting it to the start-up text.
- If Android refuses to start the foreground service (started from the
  background), the stream still runs while the app is in front.
- Default interval is 5 s when none is given, like geolocator.

## Tests

`flutter test` covers the Dart side: `Position` parsing, enum mapping, settings
serialisation, error translation, method and stream wiring on mocked channels.
The Kotlin side needs a device (a real ride for the foreground service).
