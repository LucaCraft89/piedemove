import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:geolocator/geolocator.dart';

Map<String, Object?> _fix({double lat = 45.07, double lon = 7.68}) => {
      'latitude': lat,
      'longitude': lon,
      'timestamp': 1760000000000,
      'accuracy': 8.5,
      'altitude': 240.0,
      'altitude_accuracy': 3.0,
      'heading': 90.0,
      'heading_accuracy': 5.0,
      'speed': 4.2,
      'speed_accuracy': 0.5,
      'is_mocked': false,
    };

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  final messenger =
      TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;

  tearDown(() {
    messenger.setMockMethodCallHandler(Geolocator.methods, null);
    messenger.setMockStreamHandler(Geolocator.updates, null);
  });

  group('Position', () {
    test('fromMap reads what the Android side sends', () {
      final p = Position.fromMap(_fix());
      expect(p.latitude, 45.07);
      expect(p.longitude, 7.68);
      expect(p.accuracy, 8.5);
      expect(p.altitudeAccuracy, 3.0);
      expect(p.heading, 90.0);
      expect(p.headingAccuracy, 5.0);
      expect(p.speed, 4.2);
      expect(p.speedAccuracy, 0.5);
      expect(p.isMocked, isFalse);
      expect(p.floor, isNull);
      expect(p.timestamp.isUtc, isTrue);
      expect(p.timestamp.millisecondsSinceEpoch, 1760000000000);
    });

    test('integers and missing numbers are tolerated', () {
      final p = Position.fromMap({'latitude': 45, 'longitude': 7, 'timestamp': 5});
      expect(p.latitude, 45.0);
      expect(p.accuracy, 0.0);
      expect(p.speed, 0.0);
    });

    test('toJson round-trips and equality is by value', () {
      final p = Position.fromMap(_fix());
      expect(Position.fromMap(p.toJson()), p);
      expect(Position.fromMap(p.toJson()).hashCode, p.hashCode);
      expect(Position.fromMap(_fix(lat: 46)) == p, isFalse);
    });

    test('the constructor takes what the app and its tests pass', () {
      final p = Position(
        latitude: 45,
        longitude: 7,
        timestamp: DateTime(2026),
        accuracy: 10,
        altitude: 0,
        altitudeAccuracy: 0,
        heading: 0,
        headingAccuracy: 0,
        speed: 0,
        speedAccuracy: 0,
      );
      expect(p.isMocked, isFalse);
    });
  });

  group('enums', () {
    test('enum order matches geolocator', () {
      expect(LocationAccuracy.values.map((e) => e.name), [
        'lowest', 'low', 'medium', 'high', 'best', 'bestForNavigation', 'reduced',
      ]);
      expect(LocationPermission.values.map((e) => e.name), [
        'denied', 'deniedForever', 'whileInUse', 'always', 'unableToDetermine',
      ]);
    });

    test('permission names from Android map to the enum', () {
      expect(Geolocator.permissionFromName('denied'), LocationPermission.denied);
      expect(Geolocator.permissionFromName('deniedForever'),
          LocationPermission.deniedForever);
      expect(Geolocator.permissionFromName('whileInUse'),
          LocationPermission.whileInUse);
      expect(Geolocator.permissionFromName('always'), LocationPermission.always);
      expect(Geolocator.permissionFromName(null),
          LocationPermission.unableToDetermine);
      expect(Geolocator.permissionFromName('???'),
          LocationPermission.unableToDetermine);
    });

    test('native error codes become geolocator exceptions', () {
      expect(Geolocator.translate(PlatformException(code: 'PERMISSION_DENIED')),
          isA<PermissionDeniedException>());
      expect(
          Geolocator.translate(
              PlatformException(code: 'LOCATION_SERVICES_DISABLED')),
          isA<LocationServiceDisabledException>());
      expect(
          Geolocator.translate(
              PlatformException(code: 'PERMISSION_REQUEST_IN_PROGRESS')),
          isA<PermissionRequestInProgressException>());
      expect(Geolocator.translate(PlatformException(code: 'ACTIVITY_MISSING')),
          isA<ActivityMissingException>());
      expect(Geolocator.translate(PlatformException(code: 'OTHER')),
          isA<PlatformException>());
    });
  });

  group('settings', () {
    test('plain settings carry no foreground service', () {
      final m = const LocationSettings(
              accuracy: LocationAccuracy.high, distanceFilter: 5)
          .toMap();
      expect(m['accuracy'], 'high');
      expect(m['distanceFilter'], 5);
      expect(m['foreground'], isNull);
    });

    test('the live-trip settings reach the platform intact', () {
      final m = const AndroidSettings(
        accuracy: LocationAccuracy.bestForNavigation,
        intervalDuration: Duration(seconds: 1),
        foregroundNotificationConfig: ForegroundNotificationConfig(
          notificationTitle: 'Titolo',
          notificationText: 'Testo',
          notificationChannelName: 'Viaggio live',
          notificationIcon:
              AndroidResource(name: 'ic_stat_piedemove', defType: 'drawable'),
          enableWakeLock: true,
          setOngoing: true,
          color: Color(0xFF112233),
        ),
      ).toMap();
      expect(m['accuracy'], 'bestForNavigation');
      expect(m['intervalMs'], 1000);
      final fg = m['foreground']! as Map<String, Object?>;
      expect(fg['title'], 'Titolo');
      expect(fg['text'], 'Testo');
      expect(fg['channelName'], 'Viaggio live');
      expect(fg['icon'], {'name': 'ic_stat_piedemove', 'defType': 'drawable'});
      expect(fg['wakeLock'], isTrue);
      expect(fg['ongoing'], isTrue);
      expect(fg['color'], 0xFF112233);
    });
  });

  group('method channel', () {
    void mock(Future<Object?>? Function(MethodCall) h) =>
        messenger.setMockMethodCallHandler(Geolocator.methods, h);

    test('simple calls', () async {
      final seen = <String>[];
      mock((c) async {
        seen.add(c.method);
        return switch (c.method) {
          'isLocationServiceEnabled' => true,
          'checkPermission' => 'denied',
          'requestPermission' => 'whileInUse',
          'openLocationSettings' || 'openAppSettings' => true,
          _ => null,
        };
      });
      expect(await Geolocator.isLocationServiceEnabled(), isTrue);
      expect(await Geolocator.checkPermission(), LocationPermission.denied);
      expect(await Geolocator.requestPermission(), LocationPermission.whileInUse);
      expect(await Geolocator.openLocationSettings(), isTrue);
      expect(await Geolocator.openAppSettings(), isTrue);
      expect(seen, hasLength(5));
    });

    test('getLastKnownPosition: a fix, null, and a refusal', () async {
      mock((c) async => _fix());
      expect((await Geolocator.getLastKnownPosition())!.latitude, 45.07);
      mock((c) async => null);
      expect(await Geolocator.getLastKnownPosition(), isNull);
      mock((c) async => throw PlatformException(code: 'PERMISSION_DENIED'));
      await expectLater(Geolocator.getLastKnownPosition(),
          throwsA(isA<PermissionDeniedException>()));
    });
  });

  group('position stream', () {
    test('settings go out, fixes come in, cancel reaches the platform', () async {
      Object? listenArgs;
      var cancelled = false;
      messenger.setMockStreamHandler(
        Geolocator.updates,
        MockStreamHandler.inline(
          onListen: (args, sink) {
            listenArgs = args;
            sink.success(_fix(lat: 45.1));
            sink.success(_fix(lat: 45.2));
          },
          onCancel: (args) => cancelled = true,
        ),
      );
      final stream = Geolocator.getPositionStream(
        locationSettings: const AndroidSettings(
          accuracy: LocationAccuracy.high,
          intervalDuration: Duration(seconds: 1),
        ),
      );
      final got = <double>[];
      final sub = stream.listen((p) => got.add(p.latitude));
      await Future<void>.delayed(Duration.zero);
      await Future<void>.delayed(Duration.zero);
      expect(got, [45.1, 45.2]);
      expect((listenArgs! as Map)['accuracy'], 'high');
      expect((listenArgs! as Map)['intervalMs'], 1000);
      await sub.cancel();
      await Future<void>.delayed(Duration.zero);
      expect(cancelled, isTrue);
    });

    test('a native error arrives typed, then the stream ends', () async {
      messenger.setMockStreamHandler(
        Geolocator.updates,
        MockStreamHandler.inline(
          onListen: (args, sink) {
            sink.error(code: 'LOCATION_SERVICES_DISABLED', message: 'off');
            sink.endOfStream();
          },
        ),
      );
      final errors = <Object>[];
      var done = false;
      Geolocator.getPositionStream().listen(
        (_) {},
        onError: errors.add,
        onDone: () => done = true,
      );
      await Future<void>.delayed(Duration.zero);
      await Future<void>.delayed(Duration.zero);
      expect(errors.single, isA<LocationServiceDisabledException>());
      expect(done, isTrue);
    });
  });
}
