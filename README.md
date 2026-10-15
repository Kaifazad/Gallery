<h1 align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/logo_foreground.png" width="120" alt="Gallery Logo">
  <br>
  Gallery
</h1>

<h4 align="center">A beautiful, blazing fast, and 100% offline gallery app built for modern Android.</h4>

<p align="center">
  <a href="#features">Features</a> •
  <a href="#tech-stack">Tech Stack</a> •
  <a href="#performance">Performance</a> •
  <a href="#build-instructions">Build Instructions</a> •
  <a href="PRIVACY_POLICY.md">Privacy Policy</a> •
  <a href="#developer">Developer</a>
</p>

---

## Overview

Gallery is an open-source, premium photo and video gallery application designed to be completely private and exceptionally fast. By stripping away heavy SDKs, cloud syncing, and internet requirements, the app provides a pure, uncompromised media viewing experience. 

It fully embraces modern Android design guidelines, featuring fluid micro-animations (like a bouncy navigation bar) and a UI that dynamically adapts to your system theme.

## Screenshots

> **Note to Developer:** Add screenshots of your app running on a device here!
> 
> You can place your screenshot images in a `screenshots/` folder and link them like this:
> `<img src="screenshots/home_light.png" width="250">` `<img src="screenshots/home_dark.png" width="250">`

## Features

- **Privacy First & 100% Offline:** The app is completely sandboxed. It does not even request the `INTERNET` permission. Your photos never leave your device.
- **Modern & Adaptive UI:** Built completely with Jetpack Compose. Includes support for Light Mode, Dark Mode, deep AMOLED themes, and dynamic Material You color schemes.
- **Micro-Animations:** Fluid interactions, bouncy navigation bar icons, and seamless page transitions make the app feel alive and premium.
- **Smart Organization:** View your media cleanly categorized by Albums, Favorites, and Trash. 
- **Secure Setup:** Proper handling of Android 11+ storage permissions natively within the OS for ultimate security compliance.

## Tech Stack

This project is built using the absolute cutting-edge of the Android ecosystem:

* **Language:** [Kotlin](https://kotlinlang.org/) (100%)
* **UI Toolkit:** [Jetpack Compose](https://developer.android.com/jetpack/compose) for a declarative, reactive UI
* **Dependency Injection:** [Dagger Hilt](https://dagger.dev/hilt/)
* **Database:** [Room](https://developer.android.com/training/data-storage/room) & SQLCipher for secure, encrypted local caching
* **Concurrency:** [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & Flow
* **Background Tasks:** [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
* **Image Loading:** Optimized image decoding with Coil & Sketch implementations

## Performance Optimizations

We built Gallery to be *blazing fast*:
- **Baseline Profiles:** Shipped with heavily tuned Baseline Profiles that pre-compile critical paths (like the Compose UI pipeline) Ahead-Of-Time (AOT), boosting startup times by up to **30%**.
- **R8 Minification:** Aggressive R8 dead-code elimination and obfuscation are enabled for production builds, ensuring the APK remains tiny and incredibly lightweight.
- **Zero Cloud Overhead:** Because the AI and cloud features have been explicitly stripped, the CPU and battery footprint is near zero when idle.

## Build Instructions

This project uses Gradle. To build a clean release APK:

1. Clone the repository and open the project in **Android Studio**.
2. Sync the project with Gradle files.
3. Select `Build > Clean Project` in the top menu.
4. Select `Build > Generate Signed Bundle / APK...`
5. Choose `APK`, create or select your keystore, and select the **release** variant (e.g., `arm64-v8aRelease` or `universalRelease`).

*Note: For the best performance on a physical device, always build the `release` variant. The `debug` variant skips Minification and Baseline Profiles to speed up developer build times.*

## Developer

Developed and maintained by **[Kaif Azad](https://github.com/Kaifazad)**.

Contributions, issues, and feature requests are always welcome! Feel free to check the [issues page](https://github.com/Kaifazad/Gallery/issues) if you want to contribute.

---

<p align="center">
  Released under the Apache 2.0 License.
</p>
