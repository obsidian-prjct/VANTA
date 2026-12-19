# VANTA implementation status

The project is being built incrementally. A successful source commit is not evidence of a successful build or hardware test.

| Subsystem | Current status |
|---|---|
| Android / Compose foundation | Implemented; CI build pending |
| Match engine | Implemented with unit tests |
| TCP host/client + NSD discovery | Initial implementation committed; requires integration and testing |
| ARCore Augmented Images | Marker generator and calibration screen added |
| Shared frame | Per-device marker pose tracking; cross-device alignment still requires validation |
| Filament | SceneView integration selected; dependency/toolchain compatibility documented |
| Room / DataStore | Not yet integrated |
| Results / history / rematch | Not yet integrated |
| Full gameplay HUD / target scene | Not yet integrated |
| Debug APK | Not yet verified |
| Physical two-device test | Not performed |
