# ROXY PANEL 1.0.0

A standalone, unofficial Android gaming companion. Package `com.roxy.panel`. Android 6.0+ with an updated Android System WebView; target and compile SDK 35. No affiliation with Garena.

## What is implemented

- Six manual sensitivity sliders (illustrative 0–200 reference scale), three starting presets, up to 30 named personal presets, save/load/delete/reset.
- Android logical DPI reading, personal DPI reference and scaling explanation. No system setting changes.
- Draggable five-control HUD reference layout, keyboard controls, size adjustment and local saving. No game-specific HUD import/export or direct application.
- 20-second abstract touch-target drill with hits, center taps, accuracy, best score and three target sizes. A randomized reaction-time drill with early-tap detection and best time. These are independent touch exercises, not simulations of weapons or automated gameplay.
- Panel UI frame-callback rate estimate, Android available/total memory, battery and display refresh. Not game FPS, CPU/GPU utilization or game performance telemetry.
- Explicitly initiated TCP connection latency to 1.1.1.1:443, optional 10-second repeat while monitor screen is active. Not ICMP or game server ping. No application payload is transmitted; the endpoint receives the normal source IP associated with a connection. An already-running check may complete after the screen is closed.
- Four themes, reduced motion, responsive layout, Android private SharedPreferences storage and full reset. Offline except for optional network tests.

## Build an installable APK

This source was not compiled in the delivery environment: Android SDK/build tools and Gradle were absent and their downloads were inaccessible. An APK and signing verification are therefore **not included**. Android-specific code must be built and tested on a supported Android device before distribution.

Use Android Studio with JDK 17 and Android SDK Platform 35 / Build Tools 35.0.0, or install Gradle 8.9 and those SDK components. Open the project directory. For a local test build:

```sh
gradle assembleDebug
```

The Android Gradle plugin signs the debug APK automatically using your machine's debug key. Output: `app/build/outputs/apk/debug/app-debug.apk`. A debug build is for personal testing, not a production release.

### GitHub Actions build (software compilation only)

Upload the project contents, including `.github/workflows/build.yml`, to a repository with branch `main`. In Actions, choose **Build ROXY PANEL** and run it. On a successful build, download the `ROXY-PANEL-debug-signed` artifact ZIP and extract `app-debug.apk`. The workflow verifies the debug APK signature before uploading. The CI debug signing key can change between runs; use your own retained signing key for release updates. This workflow has not been run in this environment.

### Release APK with your private signing key

In Android Studio use Build > Generate Signed Bundle / APK > APK, then select your own signing keystore. Alternatively, with SDK Build Tools 35.0.0 and Gradle 8.9 installed, create a signing key locally if you do not already have one:

```sh
keytool -genkeypair -v -keystore roxy-release.jks -alias roxy -keyalg RSA -keysize 2048 -validity 10000
export ROXY_KEYSTORE="$PWD/roxy-release.jks"
export ROXY_KEY_ALIAS=roxy
./build-release.sh
```

The script builds the unsigned release, aligns, signs, and verifies it; output `dist/ROXY-PANEL-release.apk`. Keep your keystore and passwords private, and retain them for app updates. No private key is bundled. Follow your device's normal app installation and security procedures.

## Preview and tests

Open `app/src/main/assets/index.html` in a modern browser; no libraries or network requests are needed. Browser preview cannot access native diagnostics. Local persistence in the browser depends on the browser's storage policy. Run `python tests/smoke.py` with Python Playwright and Chromium installed (set `CHROMIUM` to the executable if needed). The supplied browser smoke test uses an in-memory localStorage adapter because file and localhost navigation are restricted in the delivery environment; it tests serialization and reload reconstruction rather than real browser persistence. It passed navigation, presets, DPI guide, HUD controls, touch scoring, reaction timing, diagnostics fallback, FPS toggle, themes and reset with no JavaScript errors. Native Android bridge, network, installation, release build and signatures remain untested.

## Security and scope

Only Android's INTERNET permission is declared. No overlays, game access, accessibility service, storage permission, root, injection, memory modification, automation, analytics, credentials or anti-cheat interaction. All web content is bundled locally; navigation, external web resources, file access and content access are restricted. The optional native socket connects only to the fixed endpoint listed above. Settings and scores remain local; Android backup is disabled. No claim of Garena approval or ban immunity. Review Garena's policies before use: https://freefireindiasupport.garena.com/hc/en-us/articles/5832141632794-Abuse-Policy and https://ffsupport.garena.com/hc/en-us/articles/4412913789978-Account-Ban.
