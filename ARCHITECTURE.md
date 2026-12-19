# VANTA architecture
- `game`: deterministic match state and scoring rules.
- `network`: NSD discovery and bounded TCP framing.
- `ar`: ARCore Augmented Images marker configuration and calibration stability heuristic.
- `data`: Room match history and DataStore preferences.
- `ui`: Jetpack Compose presentation.

## Shared coordinates
Each phone detects the same 18 cm image. Its center pose defines the local origin. Device-local poses must be transformed through the inverse marker pose before comparison; camera-local coordinates are never interchangeable.

## Authority and transport
The host must own score, timer, target consumption and phase transitions. Client messages are requests, never score updates. Frames are length-prefixed and capped at 16 KiB. Reconnect/session resumption, heartbeat and complete authoritative match orchestration remain unfinished. UDP and Wi-Fi Direct are not implemented.

## AR status
SceneView 4.34.0 is selected for compileSdk 36 / AGP 8.9.1 / Kotlin 2.3.20 / JDK 21. It provides the Filament + ARCore integration. The marker width is 0.18 m. The stability heuristic is not a physical guarantee. The current calibration screen scans the image and reports local stability; cross-device pose exchange and target rendering remain to be integrated.