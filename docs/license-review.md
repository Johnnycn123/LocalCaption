# 中文普通话语音识别项目依赖与发行许可证审查

审查更新日期：2026-08-01

审查范围：源代码依赖、Android 运行时 AAR、随发行包提供的中文普通话 ASR 模型，以及 APK/AAB 分发。

> 本文是工程合规审查记录，不构成法律意见。

## 审查结论

**当前使用的 14M 中文普通话模型可随签名 APK/AAB 公开分发，不再需要“另行取得模型再分发权利”的人工确认闸门。**

项目已统一使用 `csukuangfj/sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23`。该模型仓库的许可证元数据明确标注为 Apache-2.0，因此允许复制和再分发，包括放入公开的 APK/AAB。发行时必须保留模型来源和作者归属，并随发行产物提供 Apache-2.0 许可证及本项目的第三方声明。

旧的两套无明确再分发条款模型不再用于当前实现，也不得误放入发行包。运行时资源校验脚本固定实际模型文件的 SHA-256；签名 Release 工作流在构建前执行校验，避免混入未审查资产。

## 已审查组件

| 组件 | 版本或来源 | 许可证审查结果 | 发行处理 |
| --- | --- | --- | --- |
| sherpa-onnx Android AAR | `1.13.4`，k2-fsa release | Apache-2.0 | 保留上游归属与 Apache-2.0 许可证 |
| ONNX Runtime（静态链接在 AAR 中） | 由 sherpa-onnx 捆绑 | MIT | 保留 Microsoft 版权与 MIT 许可证 |
| Kotlin / Kotlin Gradle plugin | `2.0.21` | Apache-2.0 | 保留声明 |
| KSP | `2.0.21-1.0.27` | Apache-2.0 | 仅构建时使用 |
| Android Gradle Plugin | `8.7.3` | Apache-2.0 | 仅构建时使用 |
| Gradle Wrapper/distribution | `8.10.2` | Apache-2.0 | 仅构建时使用；校验和已固定 |
| AndroidX Core、Activity、Lifecycle、Room、Compose、Test | 版本见 `libs.versions.toml` | Apache-2.0 | 保留 AndroidX 声明 |
| kotlinx.coroutines | `1.9.0` | Apache-2.0 | 保留声明 |
| JUnit 4 | `4.13.2` | EPL-1.0 | 仅测试使用，不打包进 Release APK |
| 中文普通话 ASR 模型 | `csukuangfj/sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23` | Apache-2.0；模型仓库元数据已明确标注 | 可随 APK/AAB 再分发；保留模型来源、归属、许可证和第三方声明 |
| LocalCaption 源代码与美术资源 | 本仓库 | 尚未选择公开项目许可证 | 不影响项目所有者发布二进制；第三方不得据此推定获得源代码再许可 |

## 已核查的一手来源

- [14M 中文普通话模型仓库与 Apache-2.0 元数据](https://huggingface.co/csukuangfj/sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23)
- [模型文件清单](https://huggingface.co/csukuangfj/sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23/tree/main)
- [Apache License 2.0 全文](https://www.apache.org/licenses/LICENSE-2.0)
- [sherpa-onnx 许可证](https://github.com/k2-fsa/sherpa-onnx/blob/master/LICENSE)
- [ONNX Runtime 许可证](https://github.com/microsoft/onnxruntime/blob/main/LICENSE)
- [AndroidX 源代码仓库](https://android.googlesource.com/platform/frameworks/support/)
- [Android Gradle Plugin 源代码与许可证](https://android.googlesource.com/platform/tools/base/)
- [Gradle 许可证](https://github.com/gradle/gradle/blob/master/LICENSE)
- [Kotlin 许可证](https://github.com/JetBrains/kotlin/blob/master/license/LICENSE.txt)
- [kotlinx.coroutines 许可证](https://github.com/Kotlin/kotlinx.coroutines/blob/master/LICENSE.txt)
- [KSP 许可证](https://github.com/google/ksp/blob/main/LICENSE)
- [JUnit 4 许可证](https://github.com/junit-team/junit4/blob/main/LICENSE-junit.txt)

## 每次公开发行必须满足

1. 发行包只包含当前已审查的 14M 中文普通话模型，不包含旧模型或其他未审查模型。
2. 通过 `tools/verify-runtime-assets.ps1` 核对 AAR 与全部模型文件的 SHA-256。
3. 随 Release 提供 `THIRD_PARTY_NOTICES.md`、`license-review.md` 和 `SHA256SUMS.txt`；不得删除模型来源、Apache-2.0 许可证或必需归属。
4. 完成 Release 单元测试、Lint、APK/AAB 签名和签名验证。
5. GitHub Release 至少提供可直接安装的已签名 APK；AAB 可作为附加产物提供。

Apache-2.0 许可解决的是复制与分发权利，不代表识别准确率、适用场景或训练数据质量得到本项目背书。项目仍需如实保留 POC、设备覆盖和安全用途限制。

## English summary

The release now uses one Mandarin Zipformer 14M model whose repository explicitly declares Apache-2.0. It may be redistributed in signed APK/AAB files when the model attribution, Apache-2.0 license, third-party notices, and verified checksums accompany the release. The previous manual “separately obtained model rights” gate is no longer required.
