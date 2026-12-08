<p align="center">
  <img src="assets/feature_graphic.png" width="100%" alt="Gallery Feature Graphic">
</p>

<h1 align="center">
  <img src="assets/logo.png" width="80" alt="Gallery Logo" style="vertical-align: middle;">
  <br>
  Gallery: Simple &amp; Private
</h1>

<p align="center">
  <strong>A fast, offline-first photo and video gallery for Android with a built-in editor and AES-256 encrypted vault.</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android_10%2B-3DDC84?style=flat&logo=android&logoColor=white" alt="Android 10+">
  <img src="https://img.shields.io/badge/Network-100%25_Offline-059669?style=flat" alt="100% Offline">
  <img src="https://img.shields.io/badge/Vault-AES--256--GCM-111827?style=flat" alt="AES-256-GCM">
  <img src="https://img.shields.io/badge/Ads-None-000000?style=flat" alt="No Ads">
  <img src="https://img.shields.io/badge/License-Apache_2.0-2563EB?style=flat" alt="Apache 2.0">
</p>

<p align="center">
  <a href="#overview">Overview</a> |
  <a href="#features">Features</a> |
  <a href="#privacy-architecture">Privacy Architecture</a> |
  <a href="#download--installation">Download</a> |
  <a href="PRIVACY_POLICY.md">Privacy Policy</a> |
  <a href="#developer--contact">Contact</a>
</p>

---

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.kaifazad.gallery">
    <img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" width="220" alt="Get it on Google Play">
  </a>
</p>

---

## Overview

**Gallery: Simple &amp; Private** is designed for users who want full ownership of their personal media without cloud uploads, accounts, trackers, or advertisements.

Everything runs **100% locally on your device**—from timeline indexing and EXIF inspection to photo editing and encrypted vault storage. Internet permissions are explicitly stripped from the application manifest at build time, ensuring zero background network traffic.

---

## Features

### Privacy &amp; Encrypted Vault
- **100% Offline by Design:** `INTERNET`, `ACCESS_WIFI_STATE`, and `ACCESS_NETWORK_STATE` permissions are removed from the final Android package.
- **AES-256-GCM Media Vault:** Encrypt private photos and videos into isolated app-private storage, invisible to Android MediaStore, external apps, and file browsers.
- **Database Encryption &amp; Biometrics:** Protected by Android Keystore hardware-backed keys, SQLCipher database encryption, biometric prompt support, custom PIN/pattern lock, and progressive failed-attempt lockouts.
- **Multiple Vaults &amp; Portable Keys:** Organize private media across separate vaults with optional portable backup keys.

### Rich Viewer &amp; Format Support
- **Wide Format Coverage:** Smoothly view JPEG, PNG, WebP, HEIF/HEIC, AVIF, JPEG XL (JXL), JPEG 2000, RAW, TIFF, PSD, SVG, and animated GIF/WebP/APNG images.
- **Deep Zoom &amp; Subsampling:** Fluid pinch-to-zoom rendering even on ultra-high-resolution photos.
- **360-Degree Panoramas &amp; Motion Photos:** Interactive OpenGL ES sphere/cylinder panorama viewer and integrated Motion Photo playback.
- **Built-in Video Player:** Media3 ExoPlayer-powered playback with double-tap seek, playback speed control, subtitle selection, zoom-to-fill, and orientation-aware controls.

### Non-Destructive Photo Editor
- **Lighting, Color &amp; Effects:** Real-time adjustments for brightness, contrast, saturation, warmth, highlights, shadows, vignette, sharpness, denoise, and color filters with adjustable intensity.
- **Crop, Rotate &amp; Markup:** Aspect-ratio cropping, rotation, mirroring, freehand pen/highlighter drawing, and movable text annotations.
- **Original Backups &amp; Revert:** Save as a copy or override in place while keeping a recoverable backup of the original photo.

### Clean Organization &amp; Performance
- **Fast Timeline Navigation:** Pinch-to-resize grid columns, month-snap fast scrollbar, and smart grouping for edited copies, bursts, and RAW+JPEG pairs.
- **Albums, Collections &amp; Recycle Bin:** Pin or lock albums behind authentication, create custom collections, exclude folders cleanly, add home screen photo widgets, and restore accidentally deleted media from Trash.
- **Adaptive Light &amp; Dark Themes:** Consistent monochrome Material 3 interface across all screens—including timeline, viewer, vault, settings, and editor.

---

## Privacy Architecture

| Safeguard | Implementation |
| :--- | :--- |
| **Network Isolation** | No network permissions in the shipped manifest; zero remote API calls. |
| **Zero Telemetry** | No analytics, crash reporting SDKs, usage tracking, or third-party ad networks. |
| **Encrypted Secrets** | Vault contents encrypted with AES-256-GCM; metadata database encrypted with SQLCipher. |
| **On-Device Processing** | Image decoding, EXIF parsing, and editing execute entirely locally inside the app. |

For full details, see the [Privacy Policy](PRIVACY_POLICY.md) or the [Online Privacy Policy](https://kaifazad.github.io/Gallery/).

---

## Download &amp; Installation

- **Minimum OS:** Android 10 (API 29) or higher
- **Google Play:** Install directly from [Google Play](https://play.google.com/store/apps/details?id=com.kaifazad.gallery)
- **GitHub Releases:** Download the signed APK from the [Releases](https://github.com/Kaifazad/Gallery/releases) page:
  - Choose the `arm64-v8a` APK for modern 64-bit Android phones (smaller download size).
  - Choose the `universal` APK if you are unsure of your device architecture.

---

## Developer &amp; Contact

- **Developer:** Kaif Azad
- **Email:** [itzkaifazad@gmail.com](mailto:itzkaifazad@gmail.com)
- **Instagram:** [@kaif.azad](https://instagram.com/kaif.azad)
- **Google Play:** [com.kaifazad.gallery](https://play.google.com/store/apps/details?id=com.kaifazad.gallery)

---

<p align="center">
  <sub>Copyright 2026 Kaif Azad. Released under the Apache 2.0 License.</sub>
</p>
