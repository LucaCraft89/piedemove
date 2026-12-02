import 'dart:ui' show Color;

import 'enums.dart';

/// Base settings, as in geolocator.
class LocationSettings {
  const LocationSettings({
    this.accuracy = LocationAccuracy.best,
    this.distanceFilter = 0,
  });

  final LocationAccuracy accuracy;

  /// Minimum movement in metres between two fixes. 0 = every fix.
  final int distanceFilter;

  Map<String, Object?> toMap() => <String, Object?>{
        'accuracy': accuracy.name,
        'distanceFilter': distanceFilter,
        'intervalMs': 0,
        'foreground': null,
      };
}

/// Android settings. `forceLocationManager` is accepted for source
/// compatibility: this package always uses LocationManager.
class AndroidSettings extends LocationSettings {
  const AndroidSettings({
    super.accuracy,
    super.distanceFilter,
    this.forceLocationManager = false,
    this.intervalDuration,
    this.foregroundNotificationConfig,
  });

  final bool forceLocationManager;

  /// Wanted time between fixes. Android treats it as a hint.
  final Duration? intervalDuration;

  /// Set: the stream runs inside a foreground service with this notification,
  /// so fixes keep coming with the screen off.
  final ForegroundNotificationConfig? foregroundNotificationConfig;

  @override
  Map<String, Object?> toMap() => <String, Object?>{
        ...super.toMap(),
        'intervalMs': intervalDuration?.inMilliseconds ?? 0,
        'foreground': foregroundNotificationConfig?.toMap(),
      };
}

/// An Android resource, found by name in the app's own resources.
class AndroidResource {
  const AndroidResource({required this.name, this.defType = 'drawable'});
  final String name;
  final String defType;

  Map<String, Object?> toMap() =>
      <String, Object?>{'name': name, 'defType': defType};
}

/// The foreground service's notification. `enableWifiLock` is accepted but
/// ignored (a Wi-Fi lock would need another permission, and nothing uses it).
class ForegroundNotificationConfig {
  const ForegroundNotificationConfig({
    required this.notificationText,
    required this.notificationTitle,
    this.notificationChannelName = 'Background Location',
    this.notificationIcon = const AndroidResource(name: 'ic_launcher', defType: 'mipmap'),
    this.enableWifiLock = false,
    this.enableWakeLock = false,
    this.setOngoing = false,
    this.color,
  });

  final String notificationText;
  final String notificationTitle;
  final String notificationChannelName;
  final AndroidResource notificationIcon;
  final bool enableWifiLock;
  final bool enableWakeLock;
  final bool setOngoing;
  final Color? color;

  Map<String, Object?> toMap() => <String, Object?>{
        'text': notificationText,
        'title': notificationTitle,
        'channelName': notificationChannelName,
        'icon': notificationIcon.toMap(),
        'wakeLock': enableWakeLock,
        'ongoing': setOngoing,
        'color': color?.toARGB32(),
      };
}
