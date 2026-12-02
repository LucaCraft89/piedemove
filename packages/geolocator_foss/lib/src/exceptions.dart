/// Location permission refused (or missing from the manifest).
class PermissionDeniedException implements Exception {
  const PermissionDeniedException(this.message);
  final String? message;
  @override
  String toString() => 'PermissionDeniedException($message)';
}

/// Location is switched off in the system settings.
class LocationServiceDisabledException implements Exception {
  const LocationServiceDisabledException();
  @override
  String toString() => 'The location service on the device is disabled.';
}

/// A second `requestPermission` while one is still showing.
class PermissionRequestInProgressException implements Exception {
  const PermissionRequestInProgressException(this.message);
  final String? message;
  @override
  String toString() => 'PermissionRequestInProgressException($message)';
}

/// No foreground activity to show the permission dialog on.
class ActivityMissingException implements Exception {
  const ActivityMissingException(this.message);
  final String? message;
  @override
  String toString() => 'ActivityMissingException($message)';
}
