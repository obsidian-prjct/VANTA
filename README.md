# VANTA — Shared Reality
**ENTER THE SHARED REALITY.**

Offline-first local 1v1 AR arcade game for two ARCore-compatible Android devices sharing one physical reference marker and one local Wi-Fi network.

## Current implementation status
This branch adds the Android/Compose project foundation, match rules, bounded TCP codec/transport, NSD discovery, Room history schema, DataStore preferences, ARCore Augmented Images configuration, a live marker-scanning calibration screen, tests and Android CI.

**Not yet acceptance-complete:** complete shared-coordinate exchange, host-authoritative network orchestration, heartbeat/reconnect, live 3D target rendering and interactions, result persistence wiring, full permission/error recovery, complete Gradle wrapper distribution and physical two-device validation. The UI flow is not proof of completed multiplayer. UDP and Wi-Fi Direct are not implemented.

## Build
Requirements: Android Studio, JDK 21, Android SDK 36, Gradle 8.13, AGP 8.9.1, Kotlin 2.3.20.

```bash
gradle testDebugUnitTest
gradle lintDebug
gradle assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`.

SceneView 4.34.0 is pinned for the compileSdk 36 toolchain. Its documented compatibility floor is AGP 8.9.1, Kotlin 2.3.20 and JVM target 21; it supplies a Filament-based renderer and ARCore transitively. See the [SceneView requirements](https://sceneview.github.io/docs/quickstart/).

See [Architecture](ARCHITECTURE.md), [marker instructions](docs/REFERENCE_MARKER.md), and [device testing](docs/DEVICE_TESTING.md). CI success verifies only compilation/tests; no physical-device test is claimed.