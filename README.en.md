# LocalCaption | Offline Mandarin Live Captions for Deaf and Hard-of-Hearing People

[简体中文主页 / Chinese home page](README.md)

LocalCaption is an Android communication aid built specifically for Mandarin Chinese speech recognition. A nearby speaker talks into the phone microphone; on-device streaming ASR turns the speech into large, high-contrast captions for a deaf or hard-of-hearing reader.

Audio is processed in memory and is neither uploaded nor saved as a recording. Sessions containing text are saved automatically in the local Room database when recognition stops, and individual records can be copied, favorited, or deleted.

> [!IMPORTANT]
> This is a proof of concept for Android 8.0+ on `arm64-v8a`. Download the signed `v0.5.0-beta.1` prerelease APK from [GitHub Releases](https://github.com/Johnnycn1213/LocalCaption/releases). The new model has not received device validation, so this is not a stable release. LocalCaption is not a medical device and must not be the only communication channel in emergency, medical, or other safety-critical situations.

## Scope and current limits

- Recognition is intended for Mandarin Chinese, not multiple languages or Chinese dialects such as Cantonese or Wu.
- “Short-pause mode” and “long-pause mode” use the same Mandarin Zipformer 14M (INT8) model. They differ only in how quickly a pause ends a caption segment; the mode names do not claim different recognition accuracy.
- The app captures nearby microphone audio only. It does not directly capture calls or system media audio.
- Large captions, high contrast, large touch targets, and basic TalkBack semantics are implemented, but accessibility has not received systematic device testing.
- Recognition can continue through a foreground service after pressing Home; removing the app from Recent Apps stops it.
- Existing device evidence is limited to the previous 2025 CTC configuration on a OnePlus PHB110 running Android 16; it does not validate the current 14M Transducer model. There are no WER, latency, noise, accent, power, 30-minute stability, multi-device, or complete TalkBack results. No further device testing is currently available.

See the [device validation record](docs/device-validation.md) for the exact evidence and limitations.

## Download and build

The `v0.5.0-beta.1` GitHub prerelease includes a signed `arm64-v8a` APK as the primary installable file. An AAB may also be attached for store-oriented workflows. Checksums and third-party notices accompany the release artifacts. This prerelease does not claim that the newly migrated model has been tested on a physical device.

To build from source on Windows PowerShell, run:

```powershell
powershell -ExecutionPolicy Bypass -File .\tools\setup-build-toolchain.ps1
powershell -ExecutionPolicy Bypass -File .\tools\setup-runtime-assets.ps1
powershell -ExecutionPolicy Bypass -File .\tools\verify-runtime-assets.ps1
powershell -ExecutionPolicy Bypass -File .\tools\build-debug-apk.ps1
```

The Debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

When the sherpa-onnx AAR is absent, the project uses compile-only stubs under `app/src/stub/java`. CI uses this path to run JVM unit tests, Android Lint, and a Debug build; it does not validate real ASR behavior.

## Privacy and distribution

The installed app does not request Internet permission. Runtime microphone audio stays in memory and is not written as PCM, WAV, or another recording format. Preparing the Android toolchain, sherpa-onnx AAR, and Mandarin model for a first source build still requires downloads.

The release uses `csukuangfj/sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23`, whose model repository declares Apache-2.0. It may be redistributed inside the APK/AAB provided that the required copyright attribution, license, and third-party notices accompany the distribution. The reproducible signed-release process runs tests and Release Lint, verifies APK/AAB signatures, and generates SHA-256 checksums.

See the [license review](docs/license-review.md), [third-party notices](THIRD_PARTY_NOTICES.md), and [signed release guide](docs/release-signing.md).
