# VANTA — Shared Reality

**ENTER THE SHARED REALITY.**

VANTA is an offline-first local 1v1 AR arcade game for two ARCore-compatible Android devices sharing one physical reference marker and one local Wi-Fi network.

## Product constraints

- No account, cloud backend, analytics, or mandatory internet connection.
- Local Wi-Fi multiplayer; host-authoritative scoring and match transitions.
- ARCore Augmented Images using the supplied VANTA reference marker with a declared physical width.
- Abstract energy targets only. No weapon simulation, human-body targeting, or physical combat.
- Calibration quality is surfaced to players; alignment is never represented as perfect.
- Wi-Fi Direct is an extension point only and is not claimed as implemented.

## Build

Open this repository in Android Studio with a JDK 17 installation and Android SDK installed. The project uses Gradle Kotlin DSL.

```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
```

The debug APK is produced at app/build/outputs/apk/debug/app-debug.apk.

## Device requirements

Both phones must support Google Play Services for AR (ARCore), have a rear camera, and be connected to the same local Wi-Fi network. Install the same debug APK on both devices. Print the reference marker at its documented physical size; do not resize it independently.

## Verification status

This repository was created empty. Features are marked verified only after the corresponding build, automated tests, or physical-device tests have actually passed. A successful CI build does not establish that two-device networking or shared-world AR alignment works on hardware.

See ARCHITECTURE.md and docs/DEVICE_TESTING.md for implementation boundaries and the two-device validation procedure.