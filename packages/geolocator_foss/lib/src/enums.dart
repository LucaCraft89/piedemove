/// Same members, same order as geolocator's `LocationAccuracy`.
enum LocationAccuracy {
  lowest,
  low,
  medium,
  high,
  best,
  bestForNavigation,
  reduced,
}

/// Same members, same order as geolocator's `LocationPermission`.
enum LocationPermission {
  denied,
  deniedForever,
  whileInUse,
  always,
  unableToDetermine,
}
