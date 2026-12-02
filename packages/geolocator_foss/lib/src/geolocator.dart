import 'dart:async';

import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

import 'enums.dart';
import 'exceptions.dart';
import 'position.dart';
import 'settings.dart';

/// The calls PiedeMove makes on geolocator, same names and semantics.
class Geolocator {
  Geolocator._();

  @visibleForTesting
  static const MethodChannel methods =
      MethodChannel('piedemove/geolocator_foss/methods');
  @visibleForTesting
  static const EventChannel updates =
      EventChannel('piedemove/geolocator_foss/updates');

  /// Location switched on in the system settings.
  static Future<bool> isLocationServiceEnabled() async =>
      await _call<bool>('isLocationServiceEnabled') ?? false;

  /// Current permission, without asking. `denied` until the user has been
  /// asked; `deniedForever` only comes out of [requestPermission].
  static Future<LocationPermission> checkPermission() async =>
      permissionFromName(await _call<String>('checkPermission'));

  /// Shows the system dialog when it can; otherwise returns at once.
  static Future<LocationPermission> requestPermission() async =>
      permissionFromName(await _call<String>('requestPermission'));

  /// Newest fix any enabled provider remembers, or null. Throws
  /// [PermissionDeniedException] without permission.
  static Future<Position?> getLastKnownPosition(
      {bool forceAndroidLocationManager = false}) async {
    final m = await _call<Map<dynamic, dynamic>>('getLastKnownPosition');
    return m == null ? null : Position.fromMap(m);
  }

  static Future<bool> openLocationSettings() async =>
      await _call<bool>('openLocationSettings') ?? false;

  static Future<bool> openAppSettings() async =>
      await _call<bool>('openAppSettings') ?? false;

  /// Fixes as they come. Errors arrive in the stream (permission refused,
  /// location switched off), and the stream then ends, as geolocator's does.
  static Stream<Position> getPositionStream({
    LocationSettings? locationSettings,
  }) {
    final settings = locationSettings ?? const LocationSettings();
    late final StreamController<Position> out;
    StreamSubscription<dynamic>? sub;
    out = StreamController<Position>(
      onListen: () {
        sub = updates.receiveBroadcastStream(settings.toMap()).listen(
          (event) {
            try {
              out.add(Position.fromMap(event));
            } catch (e, st) {
              out.addError(e, st);
            }
          },
          onError: (Object e, StackTrace st) => out.addError(translate(e), st),
          onDone: () {
            if (!out.isClosed) out.close();
          },
        );
      },
      onCancel: () async {
        await sub?.cancel();
        sub = null;
      },
    );
    return out.stream;
  }

  /// Extra, not in geolocator: rewrite the foreground service's notification
  /// text while a stream with a foregroundNotificationConfig is running.
  static Future<bool> updateForegroundNotification(
          {required String title, required String text}) async =>
      await _call<bool>(
          'updateForegroundNotification', {'title': title, 'text': text}) ??
      false;

  static Future<T?> _call<T>(String method, [Object? args]) async {
    try {
      return await methods.invokeMethod<T>(method, args);
    } on PlatformException catch (e) {
      throw translate(e);
    }
  }

  /// `denied` for anything unknown, like geolocator's `unableToDetermine` path
  /// would be too eager: the app treats both as "ask again".
  @visibleForTesting
  static LocationPermission permissionFromName(String? name) {
    switch (name) {
      case 'whileInUse':
        return LocationPermission.whileInUse;
      case 'always':
        return LocationPermission.always;
      case 'deniedForever':
        return LocationPermission.deniedForever;
      case 'denied':
        return LocationPermission.denied;
      default:
        return LocationPermission.unableToDetermine;
    }
  }

  /// Native error codes to the exceptions geolocator throws.
  @visibleForTesting
  static Object translate(Object e) {
    if (e is! PlatformException) return e;
    switch (e.code) {
      case 'PERMISSION_DENIED':
      case 'PERMISSION_DEFINITIONS_NOT_FOUND':
        return PermissionDeniedException(e.message);
      case 'LOCATION_SERVICES_DISABLED':
        return const LocationServiceDisabledException();
      case 'PERMISSION_REQUEST_IN_PROGRESS':
        return PermissionRequestInProgressException(e.message);
      case 'ACTIVITY_MISSING':
        return ActivityMissingException(e.message);
      default:
        return e;
    }
  }
}
