<div align="center">

# LocalCaption｜本机离线实时字幕

**把身边的中文普通话，在 Android 手机上实时显示为大字字幕。**

面向听障人士和有听力损失的用户 · 语音全程在手机本地识别，不上传、不录音

[English](README.en.md) · [功能](#功能) · [截图](#截图) · [构建](#从源码构建) · [项目状态](#项目状态)

[![Android CI](https://github.com/Johnnycn123/LocalCaption/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Johnnycn123/LocalCaption/actions/workflows/android-ci.yml)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![识别语言](https://img.shields.io/badge/识别-普通话%20%7C%20英文(实验)-D93025?style=flat-square)
![界面语言](https://img.shields.io/badge/界面-中文%20%7C%20English-5C7CFA?style=flat-square)
![本机识别](https://img.shields.io/badge/音频-仅本机处理-12B886?style=flat-square)

</div>

说话者靠近手机麦克风说话，LocalCaption 用 [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) 在本机做流式语音识别，屏幕持续显示高对比度大字字幕。应用不申请网络权限；音频只在内存中处理，不生成录音文件。

> [!IMPORTANT]
> LocalCaption 不是医疗器械，不能作为急救、医疗或其他安全关键场景中的唯一沟通方式。当前模型未做真机验证，详见[项目状态](#项目状态)。

## 功能

| | |
| --- | --- |
| 识别语言 | 中文普通话（主要，Zipformer 14M）；英文（实验，Zipformer 20M） |
| 界面语言 | 简体中文 / English，跟随系统；Android 13+ 可单独为本应用选择语言 |
| 字幕显示 | partial 实时刷新、final 分段；标准 / 大 / 超大三档字号；高对比度；自动滚动；运行时屏幕常亮 |
| 断句模式 | 短停顿 / 长停顿两种模式共用同一普通话模型，只改变停顿切分时机 |
| 本地记录 | 每次开始到停止自动保存为一条记录；可展开全文、搜索、复制、分享、收藏、删除 |
| 隐私 | 无网络权限；音频不落盘；数据库不参与云备份 |
| 后台 | 前台服务 + 常驻通知，可从通知直接停止；从最近任务划掉会停止识别 |
| 无障碍 | 大触控区域、TalkBack 语义、新字幕以 polite live region 播报 |
| 系统 | Android 8.0+，`arm64-v8a` |

## 截图

<p align="center">
  <img src="docs/assets/device/oneplus-phb110-live-caption.png" alt="实时字幕" width="31%">
  <img src="docs/assets/device/oneplus-phb110-mode-sheet.png" alt="识别模式" width="31%">
  <img src="docs/assets/device/oneplus-phb110-settings.png" alt="设置" width="31%">
</p>

截图来自早期 POC（OnePlus PHB110，Android 16，旧版模型），界面与当前版本略有差异，仅作示意。见[真机验证记录](docs/device-validation.md)。

## 工作原理

```text
麦克风 ─ AudioRecord 16 kHz / 16-bit / 单声道 / 100 ms 分块
   └─ sherpa-onnx Streaming Zipformer Transducer（普通话 14M 或 英文 20M，INT8）
        ├─ partial → 屏幕实时字幕
        ├─ endpoint → final 分段
        └─ 停止 → 尾部补零冲刷 → 整段文本 → Room 本地数据库
```

## 从源码构建

需要 Windows PowerShell 5.1+。脚本会准备 JDK 17、Gradle 和 Android SDK 35，并按固定 SHA-256 下载 sherpa-onnx AAR 与两个模型（约 100 MB）。

```powershell
powershell -ExecutionPolicy Bypass -File .\tools\setup-build-toolchain.ps1
powershell -ExecutionPolicy Bypass -File .\tools\setup-runtime-assets.ps1
powershell -ExecutionPolicy Bypass -File .\tools\build-debug-apk.ps1
```

APK 输出到 `app/build/outputs/apk/debug/app-debug.apk`。签名发行见 [docs/release-signing.md](docs/release-signing.md)。

> [!NOTE]
> 没有 sherpa-onnx AAR 时会自动启用 `app/src/stub/java` 下的编译 stub：可以编译、跑单元测试和 Lint，但不能识别语音。GitHub Actions 走的就是这条路径。

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

## 项目状态

`1.0.0` 是本项目的收尾版本，功能已完整，后续不再计划新功能。

- [x] 普通话流式识别、前景服务、常驻通知
- [x] 实验性英文识别模式
- [x] 中英双语界面与文档
- [x] 大字字幕、高对比度、本地历史、分享、基础无障碍语义
- [x] 单元测试、Android Lint、GitHub Actions
- [x] 依赖与模型许可证审查、可复现的签名构建流程
- 已知限制（不再计划）：没有 WER/CER、延迟、噪声或口音基准；当前模型没有真机验证，也没有多机型、30 分钟稳定性、功耗与完整 TalkBack 测试；1.0.0 暂无已签名 APK，GitHub Releases 中只有 `v0.5.0-beta.1`。

## 文档

- [真机验证记录](docs/device-validation.md) · [真机检查单](docs/phase2-poc-checklist.md)
- [许可证审查](docs/license-review.md) · [第三方声明](THIRD_PARTY_NOTICES.md)
- [签名发布流程](docs/release-signing.md) · [1.0.0 发布说明](docs/releases/v1.0.0.md)

## 许可证

应用代码随仓库发布；模型与依赖的许可证见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)（普通话与英文模型均为 Apache-2.0）。
