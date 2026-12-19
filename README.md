# VANTA — Shared Reality
**ENTER THE SHARED REALITY.**

Offline-first local 1v1 AR arcade game for two ARCore-compatible Android devices sharing one physical reference marker and one local Wi-Fi network.

## Current implementation status
This branch adds the Android/Compose project foundation, match rules, bounded TCP codec/transport, NSD discovery, Room history schema, DataStore preferences, ARCore Augmented Images configuration, a live marker-scanning calibration screen, tests and Android CI.

**Not yet acceptance-complete:** complete shared-coordinate exchange, host-authoritative network orchestration, heartbeat/reconnect, live 3D target rendering and interactions, result persistence wiring, complete permission/error recovery, wrapper JAR, and physical two-device validation. The UI flow is not proof of completed multiplayer. UDP and Wi-Fi Direct are not implemented.

## Build
Requirements: Android Studio, JDK 21, Android SDK 37, Gradle 9.5.1, AGP 9.4.1, Kotlin 2.3.20.

```bash
gradle testDebugUnitTest
gradle lintDebug
gradle assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`.

SceneView 4.81.0 provides the Filament/ARCore integration. Its documented consumer floor is compileSdk 37, AGP 9.4.1, Kotlin 2.3.20 and JDK 21; it supplies Filament 1.77.3 and ARCore 1.57.0 transitively.

See [Architecture](ARCHITECTURE.md), [marker instructions](docs/REFERENCE_MARKER.md), and [device testing](docs/DEVICE_TESTING.md). CI success verifies only compilation/tests; no physical-device test is claimed.