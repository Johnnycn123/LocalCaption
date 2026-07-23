# Dependency and distribution license review

Review date: 2026-07-23
Scope: source dependencies, Android runtime AAR, both bundled ASR models, and APK/AAB distribution.

> This is an engineering compliance review, not legal advice.

## Decision

**Source build: allowed to continue. Public APK/AAB distribution: blocked pending model-license clarification.**

The application code and normal Android/Kotlin dependencies have identifiable permissive or test-only licenses. The two selected ASR model repositories do not publish license metadata or a license file. The Accurate model also points to a gated upstream repository whose access conditions must be accepted separately. Consequently, the project must not publish an APK/AAB containing either model until the model owner provides explicit redistribution terms.

## Reviewed components

| Component | Version/source | License finding | Distribution action |
| --- | --- | --- | --- |
| sherpa-onnx Android AAR | `1.13.4`, k2-fsa release | Apache-2.0 | Include Apache-2.0 notice and upstream attribution |
| ONNX Runtime, statically linked in AAR | bundled by sherpa-onnx | MIT | Include Microsoft copyright and MIT notice |
| Kotlin / Kotlin Gradle plugin | `2.0.21` | Apache-2.0 | Retain notice |
| KSP | `2.0.21-1.0.27` | Apache-2.0 | Build-time only |
| Android Gradle Plugin | `8.7.3` | Apache-2.0 | Build-time only |
| Gradle Wrapper/distribution | `8.10.2` | Apache-2.0 | Build-time only; distribution checksum pinned |
| AndroidX Core, Activity, Lifecycle, Room, Compose, Test | versions in `libs.versions.toml` | Apache-2.0 | Retain AndroidX notices |
| kotlinx.coroutines | `1.9.0` | Apache-2.0 | Retain notice |
| JUnit 4 | `4.13.2` | EPL-1.0 | Test-only; not packaged in release APK |
| Quick ASR model | `sherpa-onnx-streaming-zipformer-small-ctc-zh-int8-2025-04-01` | **No license metadata or license file found** | Do not redistribute |
| Accurate ASR model | `sherpa-onnx-streaming-zipformer-ctc-zh-int8-2025-06-30` | **No license metadata or license file found**; converted from a gated model repository | Do not redistribute |
| LocalCaption source and artwork | this repository | No public project license selected | All rights reserved until a license is selected |

## Primary sources checked

- [sherpa-onnx LICENSE](https://github.com/k2-fsa/sherpa-onnx/blob/master/LICENSE)
- [ONNX Runtime LICENSE](https://github.com/microsoft/onnxruntime/blob/main/LICENSE)
- [AndroidX source repository](https://android.googlesource.com/platform/frameworks/support/)
- [Android Gradle Plugin source and license](https://android.googlesource.com/platform/tools/base/)
- [Gradle LICENSE](https://github.com/gradle/gradle/blob/master/LICENSE)
- [Kotlin LICENSE](https://github.com/JetBrains/kotlin/blob/master/license/LICENSE.txt)
- [kotlinx.coroutines LICENSE](https://github.com/Kotlin/kotlinx.coroutines/blob/master/LICENSE.txt)
- [KSP LICENSE](https://github.com/google/ksp/blob/main/LICENSE)
- [JUnit 4 license](https://github.com/junit-team/junit4/blob/main/LICENSE-junit.txt)
- [Quick converted model card](https://huggingface.co/csukuangfj/sherpa-onnx-streaming-zipformer-small-ctc-zh-int8-2025-04-01)
- [Quick source model card](https://huggingface.co/csukuangfj/icefall-streaming-zipformer-small-ctc-zh-2025-04-01)
- [Accurate converted model card](https://huggingface.co/csukuangfj/sherpa-onnx-streaming-zipformer-ctc-zh-int8-2025-06-30)
- [Accurate gated source model](https://huggingface.co/yuekai/icefall-asr-multi-zh-hans-zipformer-large)

## Required clearance before distribution

1. Obtain a license or written authorization covering redistribution and commercial/non-commercial use for each exact model.
2. Record the model revision/commit, license version, author, training-data restrictions, and required attribution.
3. Add the full required model notices to `THIRD_PARTY_NOTICES.md`.
4. Re-run the checksum-verified release workflow.
5. Retain the review evidence with the release tag.

The signed-release workflow requires an explicit model-rights confirmation to prevent accidental publishing.
