# 第三方软件与中文普通话模型声明

LocalCaption 是面向听障人士的离线中文普通话识别与实时字幕应用。本声明必须随公开的 APK/AAB 发行产物一同提供，不得从 Release 中删除。

## 中文普通话 Zipformer 14M 模型

- 项目：`csukuangfj/sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23`
- 贡献者与发布者：`csukuangfj` 及该模型仓库贡献者
- 用途：本机流式中文普通话语音识别
- 许可证：Apache License 2.0（模型仓库元数据明确标注 `apache-2.0`）
- 模型来源：https://huggingface.co/csukuangfj/sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23
- 随包许可证全文：[`LICENSES/Apache-2.0.txt`](LICENSES/Apache-2.0.txt)
- 官方许可证来源：https://www.apache.org/licenses/LICENSE-2.0.txt

发行包使用该仓库的 INT8 encoder、decoder、joiner 与 `tokens.txt`。应用中的“短停顿模式”和“长停顿模式”共用同一套模型，只调整停顿切分策略。旧的 2025 CTC 模型不属于当前发行包。

Apache-2.0 允许复制与再分发，但发行者仍须向接收者提供许可证、保留来源与归属，并标示自己对上游文件所做的修改。本项目不使用模型作者或贡献者的名称为 LocalCaption 背书，也不对识别准确率作出承诺。

## English Zipformer 20M model / 英文 Zipformer 20M 模型

- Project / 项目：`csukuangfj/sherpa-onnx-streaming-zipformer-en-20M-2023-02-17`
- Use / 用途：experimental on-device English recognition / 实验性本机英文识别
- License / 许可证：Apache License 2.0 (model repository metadata: `apache-2.0`)
- Source / 来源：https://huggingface.co/csukuangfj/sherpa-onnx-streaming-zipformer-en-20M-2023-02-17 (revision `d42f2d9f7ca24806fb667456a18a9f1b60f70d16`)
- License text / 许可证全文：[`LICENSES/Apache-2.0.txt`](LICENSES/Apache-2.0.txt)

## sherpa-onnx

- 版权所有：sherpa-onnx contributors
- 许可证：Apache License 2.0
- 源代码：https://github.com/k2-fsa/sherpa-onnx
- 随包许可证全文：[`LICENSES/Apache-2.0.txt`](LICENSES/Apache-2.0.txt)
- 上游许可证：https://github.com/k2-fsa/sherpa-onnx/blob/master/LICENSE

## ONNX Runtime

- 版权所有：Copyright (c) Microsoft Corporation
- 许可证：MIT License
- 源代码：https://github.com/microsoft/onnxruntime
- 随包许可证全文：[`LICENSES/MIT.txt`](LICENSES/MIT.txt)
- 上游许可证：https://github.com/microsoft/onnxruntime/blob/main/LICENSE

## AndroidX

- 版权所有：Android Open Source Project
- 许可证：Apache License 2.0
- 源代码：https://android.googlesource.com/platform/frameworks/support/
- 随包许可证全文：[`LICENSES/Apache-2.0.txt`](LICENSES/Apache-2.0.txt)

## Kotlin 与 kotlinx.coroutines

- 版权所有：JetBrains s.r.o. and Kotlin contributors
- 许可证：Apache License 2.0
- 源代码：
  - https://github.com/JetBrains/kotlin
  - https://github.com/Kotlin/kotlinx.coroutines
- 随包许可证全文：[`LICENSES/Apache-2.0.txt`](LICENSES/Apache-2.0.txt)

## 发行要求

GitHub Release 必须同时提供：

1. 可直接安装的已签名 APK；
2. `SHA256SUMS.txt`；
3. 本文件 `THIRD_PARTY_NOTICES.md`；
4. `license-review.md`；
5. `LICENSES/Apache-2.0.txt` 与 `LICENSES/MIT.txt` 两份完整许可证文本。

AAB 可作为附加产物提供。关于版本、校验和与审查边界，见 `docs/license-review.md`。

## English summary

LocalCaption redistributes the Apache-2.0-licensed `csukuangfj/sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23` model (plus the Apache-2.0 English `sherpa-onnx-streaming-zipformer-en-20M-2023-02-17` model for the experimental English mode) for offline Mandarin speech recognition. Both pause-segmentation modes use this one model. Public releases must preserve the model source and attribution and accompany the signed APK with the applicable license texts, third-party notices, and SHA-256 checksums. The previous unlicensed 2025 CTC models are not part of the current release.
