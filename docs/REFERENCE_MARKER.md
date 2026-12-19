# VANTA reference marker

VANTA generates its reference image deterministically in the Android app using `ReferenceMarkerGenerator`. Both devices generate the same bitmap and register it with ARCore's Augmented Images database under the same image name.

## Print requirements

- Physical image width: **180 mm** (18 cm), measured across the outer image boundary.
- Print at 100% scale; disable fit-to-page, borderless expansion, auto-crop, and image enhancement.
- Use matte white paper with dark, crisp artwork. Avoid glare, folds, shadows, and perspective distortion.
- Keep the full printed image flat and visible during initial detection.
- Do not substitute a QR code. The artwork is an asymmetric visual reference designed for image-feature tracking.

## Calibration behavior

Each phone independently detects the same image. ARCore's image pose defines that device's marker-local origin. VANTA requires full image tracking for at least 45 sampled frames and checks the measured physical width against the declared 180 mm width with an 8% tolerance. This is a conservative readiness heuristic, not a measured cross-device reprojection error and not a guarantee of exact alignment.

The match must not start until both devices independently report READY. Loss of full tracking must freeze interactions and require relocalization. Physical two-device alignment still requires hardware validation.
