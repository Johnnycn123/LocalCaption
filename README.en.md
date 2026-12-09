<div align="center">

# LocalCaption | Offline Live Captions on Your Phone

**Turns nearby Mandarin Chinese speech into large, real-time captions on Android.**

Built for deaf and hard-of-hearing people · speech is recognized on the device, never uploaded or recorded

[简体中文](README.md) · [Features](#features) · [Screenshots](#screenshots) · [Build](#build-from-source) · [Status](#project-status)

[![Android CI](https://github.com/Johnnycn123/LocalCaption/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Johnnycn123/LocalCaption/actions/workflows/android-ci.yml)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Recognition](https://img.shields.io/badge/ASR-Mandarin%20%7C%20English%20(experimental)-D93025?style=flat-square)
![UI](https://img.shields.io/badge/UI-English%20%7C%20中文-5C7CFA?style=flat-square)
![On-device](https://img.shields.io/badge/audio-on--device%20only-12B886?style=flat-square)

</div>

A speaker talks near the phone's microphone; LocalCaption runs streaming speech recognition locally with [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) and shows high-contrast captions. The app requests no Internet permission, and audio stays in memory: no recording files are written.

> [!IMPORTANT]
> LocalCaption is not a medical device and must not be the only way to communicate in emergency, medical, or other safety-critical situations. The current models have not been tested on a physical device; see [Project status](#project-status).

## Features

| | |
| --- | --- |
| Recognition | Mandarin Chinese (primary, Zipformer 14M); English (experimental, Zipformer 20M) |
| Interface | English / Simplified Chinese, following the system language; Android 13+ per-app language |
| Captions | Live partial text, final segments, three text sizes, high contrast, auto-scroll, screen kept on while running |
| Pause modes | Short-pause and long-pause modes share one Mandarin model and differ only in when a pause ends a segment |
| History | Each start-to-stop session is saved locally; expand, search, copy, share, favorite, delete |
| Privacy | No Internet permission; audio never touches storage; the database is excluded from cloud backup |
| Background | Foreground service with a stop action in the notification; swiping the app away stops recognition |
| Accessibility | Large touch targets, TalkBack semantics, new captions announced through a polite live region |
| Platform | Android 8.0+, `arm64-v8a` |

## Screenshots

<p align="center">
  <img src="docs/assets/device/oneplus-phb110-live-caption.png" alt="Live captions" width="31%">
  <img src="docs/assets/device/oneplus-phb110-mode-sheet.png" alt="Recognition modes" width="31%">
  <img src="docs/assets/device/oneplus-phb110-settings.png" alt="Settings" width="31%">
</p>

Screenshots come from an earlier proof of concept (OnePlus PHB110, Android 16, previous model) and differ slightly from the current UI. See the [device validation record](docs/device-validation.md).

## How it works

```text
Microphone ─ AudioRecord 16 kHz / 16-bit / mono / 100 ms chunks
   └─ sherpa-onnx streaming Zipformer transducer (Mandarin 14M or English 20M, INT8)
        ├─ partial  → live caption
        ├─ endpoint → final segment
        └─ stop     → tail flush → session text → local Room database
```

## Build from source

Requires Windows PowerShell 5.1+. The scripts set up JDK 17, Gradle and Android SDK 35, then download the sherpa-onnx AAR and both models with pinned SHA-256 checksums (about 100 MB).

```powershell
powershell -ExecutionPolicy Bypass -File .\tools\setup-build-toolchain.ps1
powershell -ExecutionPolicy Bypass -File .\tools\setup-runtime-assets.ps1
powershell -ExecutionPolicy Bypass -File .\tools\build-debug-apk.ps1
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. For signed releases see [docs/release-signing.md](docs/release-signing.md).

> [!NOTE]
> Without the sherpa-onnx AAR the build switches to compile-only stubs in `app/src/stub/java`: it compiles, runs unit tests and Lint, but cannot recognize speech. GitHub Actions uses this path.

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

## Project status

`1.0.0` is the final version of this project. It is feature-complete and no further features are planned.

- [x] Streaming Mandarin recognition, foreground service, persistent notification
- [x] Experimental English recognition mode
- [x] Bilingual (English/Chinese) app and documentation
- [x] Large captions, high contrast, local history, sharing, basic accessibility semantics
- [x] Unit tests, Android Lint, GitHub Actions
- [x] Dependency and model license review, reproducible signed-build process
- Known limitations (not planned): no WER/CER, latency, noise or accent benchmarks; the current models have no physical-device validation and no multi-device, 30-minute stability, power or full TalkBack testing; there is no signed 1.0.0 APK yet. GitHub Releases has only `v0.5.0-beta.1`.

## Documentation

- [Device validation record](docs/device-validation.md) · [Device test checklist](docs/phase2-poc-checklist.md)
- [License review](docs/license-review.md) · [Third-party notices](THIRD_PARTY_NOTICES.md)
- [Signed release guide](docs/release-signing.md) · [1.0.0 release notes](docs/releases/v1.0.0.md)

## License

App source is published in this repository. Model and dependency licenses are listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md); both speech models are Apache-2.0.
