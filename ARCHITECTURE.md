# VANTA architecture

## Runtime boundaries

- app: Android entry point and Compose presentation.
- core: deterministic host-owned match rules. It has no Android, network, or rendering dependencies.
- ar: ARCore session lifecycle, Augmented Images, and shared-reference calibration.
- render: Filament scene and camera-background composition.
- network: NSD discovery and bounded TCP protocol; transport never mutates UI state directly.
- data: Room match history and DataStore preferences.
- diagnostics: tracking/network quality snapshots and structured local logs.

## Authority model

The host is the only authority for score, target consumption, match clock, and phase transitions. Clients submit interaction intents with a bounded event ID and monotonically increasing sequence number. The host validates ownership, target availability, event freshness, and match phase before broadcasting a revisioned state snapshot. Client-provided score values are never accepted.

## Shared spatial frame

Both devices independently detect the same VANTA reference image through ARCore Augmented Images. The image's physical width is fixed by the marker specification. Each device maps its local ARCore image pose to the marker-local coordinate frame. A match may enter READY only when the image is TRACKING, pose confidence remains stable across a sampling window, and the local calibration residual is within the configured tolerance. Tracking loss freezes interactions and requires relocalization. The system reports quality; it does not claim exact cross-device registration.

## Transport

NSD advertises a host TCP service on the local Wi-Fi network. TCP carries room negotiation, reliable intents, snapshots, heartbeat, and phase transitions. Frames use a bounded length prefix and strict schema validation. Sequence and event identifiers protect against stale and duplicate messages. UDP is intentionally not used until a measured need and loss/reordering policy exist. Wi-Fi Direct is an interface extension point, not an implemented transport.

## Rendering

Filament is the selected real-time renderer. ARCore camera texture integration and lifecycle ownership remain in the AR/render boundary. Compose is not used as a per-frame renderer. Render work must stay off the main thread and avoid per-frame allocations.
