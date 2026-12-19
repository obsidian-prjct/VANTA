# Two-device validation
1. Use two ARCore-compatible phones with updated Google Play Services for AR.
2. Connect both to the same Wi-Fi network with client isolation disabled.
3. Print the VANTA marker at exactly 18 cm square, 100% scale.
4. Install the same debug APK and grant camera permission.
5. Confirm both phones detect the same image and remain fully tracked.
6. Record marker-relative position/orientation stability for at least 30 seconds.
7. Verify NSD discovery, joining, disconnect, reconnect, rematch and duplicate-event rejection.
8. Repeat after app background/foreground, screen lock, Wi-Fi interruption and temporary marker occlusion.
Record device model, Android version, ARCore version, network topology, build SHA and logs. Do not mark shared AR or multiplayer verified until physically tested.