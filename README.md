# VANTA — Shared Reality

**ENTER THE SHARED REALITY.**

VANTA is an offline-first local 1v1 AR arcade game for two ARCore-compatible Android devices sharing one printed reference marker and one local Wi-Fi network.

## Current implementation

- Kotlin, Jetpack Compose and Android Gradle Plugin.
- Host-authoritative match engine and bounded TCP packet protocol.
- Android NSD service discovery for local Wi-Fi room discovery.
- ARCore Augmented Images calibration through SceneView / Filament.
- Deterministic in-app reference-marker generation.
- Room local match-history persistence and DataStore preferences.
- GitHub Actions workflow for unit tests, Android lint and debug APK artifact upload.

The project is still under development. Create/Join UI integration, synchronized match lifecycle, target rendering, results/history screens and physical-device validation are not complete. See [implementation status](docs/IMPLEMENTATION_STATUS.md).

## Build requirements

- JDK 21
- Android SDK Platform 36 and Build Tools 36.0.0
- Gradle 8.13
- Android Studio version compatible with AGP 8.13.2
- Two ARCore-certified phones for physical AR testing

The CI currently uses a pinned Gradle distribution directly. The Gradle wrapper JAR and scripts have not yet been committed, so use the installed Gradle 8.13 distribution until the wrapper is added.

## Build and test

```bash
gradle testDebugUnitTest
gradle lintDebug
gradle assembleDebug
```

The debug APK, when a build succeeds, is produced at:

`app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions uploads the APK as the `VANTA-debug` workflow artifact after tests, lint and build all pass.

## Reference marker

VANTA generates the same deterministic reference image on both devices. Print it at exactly **180 mm** wide (18 cm), at 100% scale, without cropping or fit-to-page resizing. See [reference marker instructions](docs/REFERENCE_MARKER.md).

## Device requirements

Both phones must support Google Play Services for AR (ARCore), have a rear camera, and be connected to the same local Wi-Fi network. No account, cloud backend or mandatory internet login is used.

## Verification policy

A source commit is not a successful build. CI verification and physical-device verification are tracked separately. Shared AR alignment and two-device multiplayer are not considered verified until both devices have been tested simultaneously in the same physical space.
