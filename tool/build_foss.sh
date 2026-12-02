#!/usr/bin/env bash
# FOSS (IzzyOnDroid) build: the same app, but with the Google-free location
# plugin (packages/geolocator_foss) standing in for `geolocator`, and no GitHub
# self-update check. Same applicationId, signing key and version code as the
# normal build, so the APK is the one the store pulls from the GitHub release.
#
#   tool/build_foss.sh
#
# Writes build/out/universal-foss.apk and build/out/arm64-foss.apk. Signing is
# the usual one (android/key.properties or PM_* env); without a keystore the
# release build fails unless PM_ALLOW_DEBUG_SIGNING=true.
set -euo pipefail
cd "$(dirname "$0")/.."

test -f packages/geolocator_foss/pubspec.yaml || {
  echo "packages/geolocator_foss is missing" >&2
  exit 1
}

# The override changes the resolved dependencies, so put pubspec.lock and the
# plugin set back however this ends.
lock_backup=$(mktemp)
cp pubspec.lock "$lock_backup"
restore() {
  rm -f pubspec_overrides.yaml
  cp "$lock_backup" pubspec.lock
  rm -f "$lock_backup"
  flutter pub get >/dev/null 2>&1 || true
}
trap restore EXIT

cat > pubspec_overrides.yaml <<'YAML'
dependency_overrides:
  geolocator:
    path: packages/geolocator_foss
YAML
flutter pub get

mkdir -p build/out
flutter build apk --release --dart-define=PM_UPDATER=false
cp build/app/outputs/flutter-apk/app-release.apk build/out/universal-foss.apk
flutter build apk --release --dart-define=PM_UPDATER=false \
  --target-platform android-arm64
cp build/app/outputs/flutter-apk/app-release.apk build/out/arm64-foss.apk
ls -l build/out/*-foss.apk
