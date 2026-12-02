import 'package:flutter/foundation.dart';

/// One location fix. Constructor, fields, `fromMap`, `toJson` and equality
/// mirror geolocator's `Position`, so call sites and tests compile unchanged.
@immutable
class Position {
  const Position({
    required this.longitude,
    required this.latitude,
    required this.timestamp,
    required this.accuracy,
    required this.altitude,
    required this.altitudeAccuracy,
    required this.heading,
    required this.headingAccuracy,
    required this.speed,
    required this.speedAccuracy,
    this.floor,
    this.isMocked = false,
  });

  final double longitude;
  final double latitude;

  /// When the fix was taken (UTC), not when it arrived.
  final DateTime timestamp;

  /// Horizontal accuracy, metres.
  final double accuracy;
  final double altitude;
  final double altitudeAccuracy;

  /// Course in degrees from north. Meaningless when standing still.
  final double heading;
  final double headingAccuracy;

  /// Metres per second.
  final double speed;
  final double speedAccuracy;
  final int? floor;
  final bool isMocked;

  @override
  bool operator ==(Object other) =>
      other is Position &&
      other.latitude == latitude &&
      other.longitude == longitude &&
      other.accuracy == accuracy &&
      other.altitude == altitude &&
      other.altitudeAccuracy == altitudeAccuracy &&
      other.heading == heading &&
      other.headingAccuracy == headingAccuracy &&
      other.speed == speed &&
      other.speedAccuracy == speedAccuracy &&
      other.timestamp == timestamp &&
      other.floor == floor &&
      other.isMocked == isMocked;

  @override
  int get hashCode => Object.hash(latitude, longitude, accuracy, altitude,
      altitudeAccuracy, heading, headingAccuracy, speed, speedAccuracy,
      timestamp, floor, isMocked);

  @override
  String toString() => 'Latitude: $latitude, Longitude: $longitude';

  /// Parses what the Android side sends. `timestamp` is epoch milliseconds;
  /// absent numbers become 0 (a provider with no bearing, say).
  static Position fromMap(dynamic message) {
    final map = message as Map<dynamic, dynamic>;
    double d(String k) => (map[k] as num?)?.toDouble() ?? 0.0;
    final ts = map['timestamp'] as num?;
    return Position(
      longitude: d('longitude'),
      latitude: d('latitude'),
      timestamp: ts == null
          ? DateTime.fromMillisecondsSinceEpoch(0, isUtc: true)
          : DateTime.fromMillisecondsSinceEpoch(ts.toInt(), isUtc: true),
      accuracy: d('accuracy'),
      altitude: d('altitude'),
      altitudeAccuracy: d('altitude_accuracy'),
      heading: d('heading'),
      headingAccuracy: d('heading_accuracy'),
      speed: d('speed'),
      speedAccuracy: d('speed_accuracy'),
      floor: (map['floor'] as num?)?.toInt(),
      isMocked: map['is_mocked'] == true,
    );
  }

  Map<String, dynamic> toJson() => <String, dynamic>{
        'longitude': longitude,
        'latitude': latitude,
        'timestamp': timestamp.millisecondsSinceEpoch,
        'accuracy': accuracy,
        'altitude': altitude,
        'altitude_accuracy': altitudeAccuracy,
        'floor': floor,
        'heading': heading,
        'heading_accuracy': headingAccuracy,
        'speed': speed,
        'speed_accuracy': speedAccuracy,
        'is_mocked': isMocked,
      };
}
