# Two-device validation guide

This guide is a test procedure, not a claim that device testing has been completed.

## Preparation

1. Use two ARCore-supported Android phones with rear cameras and current Google Play Services for AR.
2. Connect both phones to the same local Wi-Fi network; disable VPN isolation and guest-network client isolation.
3. Install the same debug APK on both devices.
4. Print the VANTA reference marker at the physical width specified in the marker document. Do not crop, stretch, or add a glossy laminate.
5. Grant camera permission on both devices.

## Required test passes

- Compatibility: both devices report ARCore supported and can create/resume an AR session.
- Marker tracking: each device independently detects the same marker and reports TRACKING.
- Calibration: both devices show stable confidence before enabling READY; deliberately occlude the marker and verify that interaction freezes.
- Discovery: host advertises a room; client discovers it through NSD without internet access.
- Transport: verify TCP room handshake, sequence progression, heartbeat timeout, reconnect, and bounded-message rejection.
- Authority: submit duplicate target events and verify only one score award is committed by the host.
- Match lifecycle: verify 180-second timer, disconnect behavior, results, rematch, and persisted history.
- Thermal/performance: run repeated matches and record frame pacing, memory, and thermal throttling on both devices.

## Evidence to record

For each phone, record model, Android version, ARCore version, camera permission state, calibration quality samples, median/1% low frame time, and network RTT. Keep logs from both devices. Do not label shared alignment verified until both phones have been tested simultaneously in the same physical space.
