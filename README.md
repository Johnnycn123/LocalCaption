<div align="center">

<img src="docs/assets/localcaption-hero.png" alt="LocalCaption — private, on-device live captions for Android" width="100%">

# LocalCaption · 本地实时字幕

**让每一句话都看得见。**  
**Private, on-device live captions for Android.**

[简体中文](#简体中文) · [English](#english)

![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin 2.0.21](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Offline first](https://img.shields.io/badge/ASR-Offline--first-12B886?style=flat-square)
![arm64-v8a](https://img.shields.io/badge/ABI-arm64--v8a-5C7CFA?style=flat-square)
[![Android CI](https://github.com/Johnnycn1213/LocalCaption/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Johnnycn1213/LocalCaption/actions/workflows/android-ci.yml)

</div>

---

## 简体中文

LocalCaption 是一款面向听力辅助场景的 Android 离线实时字幕应用。它在手机本地完成音频采集和中文语音识别，将对话持续转换成大字、高对比度字幕；音频不会上传到服务器，也不会保存为录音文件。

> [!IMPORTANT]
> 项目目前处于真机 POC 阶段，仅支持 `arm64-v8a`。它是辅助沟通工具，不是医疗器械，也不应作为紧急信息或安全关键场景中的唯一沟通方式。

### 为什么选择 LocalCaption

- **真正离线**：基于 sherpa-onnx 流式 Zipformer CTC，在设备端完成识别。
- **隐私优先**：不上传音频，不保存 PCM、WAV 或其他录音文件。
- **双模式识别**：快速模式优先低延迟，精准模式优先识别效果。
- **无障碍设计**：大字号、高对比、大触控区域、少层级，并提供基础 TalkBack 语义。
- **记录可控**：每次会话保存为一条纯文本记录，可复制、收藏或删除。
- **后台可用**：通过麦克风前景服务和持续通知维持识别任务。

### 功能一览

| 能力 | 当前实现 |
| --- | --- |
| 实时字幕 | partial 持续刷新，final 结果写入会话 |
| 快速模式 | 约 25 MB Zipformer Small，低延迟优先 |
| 精准模式 | 约 155 MB Zipformer，准确率优先 |
| 字幕显示 | 标准 / 大 / 超大三档字号，自动滚动 |
| 本地记录 | Room 纯文本历史、收藏、复制与删除 |
| 隐私 | 音频仅在内存中处理，不上传、不落盘 |
| 无障碍 | TalkBack 标签、状态播报、清晰的焦点顺序 |
| 系统支持 | Android 8.0+，当前仅构建 `arm64-v8a` |

### 真机实测

以下画面来自 OnePlus PHB110（Android 16）上的真实离线识别，未使用界面模型或生成式截图。安装、启动、精准模型加载和实时字幕均已通过。

<p align="center">
  <img src="docs/assets/device/oneplus-phb110-live-caption.png" alt="OnePlus PHB110 上的真实离线字幕" width="31%">
  <img src="docs/assets/device/oneplus-phb110-mode-sheet.png" alt="OnePlus PHB110 上的识别模式选择" width="31%">
  <img src="docs/assets/device/oneplus-phb110-settings.png" alt="OnePlus PHB110 上的设置页面" width="31%">
</p>

<p align="center">
  <img src="docs/assets/device/oneplus-phb110-demo.gif" alt="LocalCaption 真实设备演示" width="42%">
</p>

OxygenOS 阻止了 ADB 录屏，因此仓库提供由上述真实设备帧组成的 GitHub 原生演示 GIF。完整测试记录见[真机验证报告](docs/device-validation.md)。

### 识别链路

```text
麦克风
  └─ AudioRecord · 16 kHz · PCM 16-bit · Mono
       └─ sherpa-onnx Streaming Zipformer CTC
            ├─ partial → 实时字幕
            └─ final   → 会话文本 → Room
```

### 快速开始

#### 环境要求

- Windows PowerShell 5.1 或更高版本
- 可联网下载 Android 构建工具、sherpa-onnx AAR 与模型
- 一台 Android 8.0+ 的 arm64 真机

仓库提供了完整的本地准备脚本。大体积模型、AAR、Android SDK 和 JDK 都不会提交到 Git：

```powershell
# 1. 准备 JDK 17、Gradle 8.10.2 和 Android SDK 35
powershell -ExecutionPolicy Bypass -File .\tools\setup-build-toolchain.ps1

# 2. 下载 sherpa-onnx AAR 与快速/精准模型
powershell -ExecutionPolicy Bypass -File .\tools\setup-runtime-assets.ps1

# 3. 检查运行资产
powershell -ExecutionPolicy Bypass -File .\tools\verify-runtime-assets.ps1

# 4. 构建 Debug APK
powershell -ExecutionPolicy Bypass -File .\tools\build-debug-apk.ps1
```

构建完成后，APK 位于：

```text
app/build/outputs/apk/debug/app-debug.apk
```

如已配置 `adb`，可安装到设备：

```powershell
adb install -r .\app\build\outputs\apk\debug\app-debug.apk
```

> [!NOTE]
> 缺少官方 AAR 时，工程会使用 `app/src/stub/java` 中的编译 stub，方便同步和检查 UI；stub 不能执行真实语音识别。

### 自动化测试

仓库包含 9 个 JVM 单元测试，覆盖端点控制、识别模式、终稿修正和时间格式化。每次 push 和 pull request 都会由 GitHub Actions 执行单元测试、Android Lint 和 Debug 构建：

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

CI 未下载大模型，因此其中的 APK 是用于编译验证的 stub 构建；真实识别构建请先运行运行资产准备脚本。

### 模型与运行资产

运行脚本后，文件应位于以下目录：

```text
app/libs/sherpa-onnx-static-link-onnxruntime-1.13.4.aar

app/src/main/assets/
├─ sherpa-onnx-streaming-zipformer-small-ctc-zh-int8-2025-04-01/
│  ├─ model.int8.onnx
│  └─ tokens.txt
└─ sherpa-onnx-streaming-zipformer-ctc-zh-int8-2025-06-30/
   ├─ model.int8.onnx
   └─ tokens.txt
```

这些二进制文件体积较大，并可能受各自许可证约束，因此已通过 `.gitignore` 排除。请不要直接提交到源码仓库。

### 项目结构

```text
app/src/main/java/com/johnny/localcaption/
├─ asr/       # 模型管理、流式识别、端点检测与终稿修正
├─ audio/     # AudioRecord 采集与音频分块
├─ data/      # Room 数据库、DAO 与仓库
├─ service/   # 前景服务、通知与识别状态
├─ ui/        # Compose 页面、组件与主题
└─ util/      # 权限、时间与调度器工具

tools/        # 构建工具链、运行资产、校验与 APK 构建脚本
docs/         # 真机 POC 检查单与项目图片
```

### 隐私说明

LocalCaption 默认只在设备本地处理语音。应用不会把音频上传到服务器，也不会保存原始音频、PCM 或 WAV 缓存。用户选择保留的转写文本和元数据存储在本机 Room 数据库中，并可随时删除。

### 当前状态与路线图

- [x] Compose + Material 3 主界面
- [x] 流式识别、前景服务与持续通知
- [x] 快速 / 精准双模型切换与模式持久化
- [x] 历史记录、收藏与字号设置
- [x] 基础 TalkBack 支持
- [x] 补充真实设备截图和演示（真实帧 GIF）
- [x] 增加自动化测试与 GitHub Actions
- [x] 完成依赖、模型及发行包许可证审查
- [x] 建立可重复、可验证的签名 Release 构建流程
- [ ] 完成多机型 30 分钟稳定性与功耗测试（本轮按要求略过）

详细资料：[真机验证报告](docs/device-validation.md) · [许可证审查](docs/license-review.md) · [签名发布流程](docs/release-signing.md) · [第二阶段 POC 检查单](docs/phase2-poc-checklist.md)

### 许可证

仓库暂未附加开源许可证，在许可证正式确定前源码保留全部权利。依赖审查已确认 sherpa-onnx、ONNX Runtime 和常规 Android/Kotlin 依赖的许可证；但两个语音模型仓库均未声明明确的再分发许可证。因此，**当前不得公开分发包含模型的 APK/AAB**。详见[许可证审查](docs/license-review.md)与[第三方声明](THIRD_PARTY_NOTICES.md)。

---

## English

LocalCaption is an offline live-caption app for Android, designed for hearing-assistance scenarios. It captures speech and performs Chinese streaming ASR entirely on the device, presenting the conversation as large, high-contrast captions. Audio is never uploaded or stored as a recording.

> [!IMPORTANT]
> This project is currently a device-POC and supports `arm64-v8a` only. It is an assistive communication tool, not a medical device, and should not be the sole communication channel for emergencies or safety-critical situations.

### Why LocalCaption

- **Fully on-device** — streaming Zipformer CTC inference powered by sherpa-onnx.
- **Privacy first** — no audio uploads and no PCM, WAV, or recording files written to disk.
- **Two recognition modes** — Quick favors lower latency; Accurate favors recognition quality.
- **Accessible by design** — large type, high contrast, generous touch targets, shallow navigation, and basic TalkBack semantics.
- **User-controlled history** — sessions are stored as plain text and can be copied, favorited, or deleted.
- **Background continuity** — a microphone foreground service keeps recognition active with a persistent notification.

### Feature overview

| Capability | Current implementation |
| --- | --- |
| Live captions | Continuously updated partial results and finalized session text |
| Quick mode | ~25 MB Zipformer Small model, optimized for latency |
| Accurate mode | ~155 MB Zipformer model, optimized for accuracy |
| Caption display | Standard / Large / Extra Large text with auto-scroll |
| Local history | Room-backed text history, favorites, copy, and delete |
| Privacy | In-memory audio processing; no upload and no audio persistence |
| Accessibility | TalkBack labels, status announcements, and ordered focus |
| Platform | Android 8.0+; `arm64-v8a` builds only for now |

### Real-device proof

The following captures come from real offline recognition on a OnePlus PHB110 running Android 16. No UI mockups or generated screenshots are used. Installation, launch, Accurate-model loading, and live captions all passed.

<p align="center">
  <img src="docs/assets/device/oneplus-phb110-live-caption.png" alt="Real offline captions on a OnePlus PHB110" width="31%">
  <img src="docs/assets/device/oneplus-phb110-mode-sheet.png" alt="Recognition mode selection on a OnePlus PHB110" width="31%">
  <img src="docs/assets/device/oneplus-phb110-settings.png" alt="Settings on a OnePlus PHB110" width="31%">
</p>

<p align="center">
  <img src="docs/assets/device/oneplus-phb110-demo.gif" alt="LocalCaption real-device demo" width="42%">
</p>

OxygenOS blocked ADB screen recording, so the repository uses a GitHub-native animated demo assembled from the real device frames above. See the [device validation report](docs/device-validation.md) for details.

### Recognition pipeline

```text
Microphone
  └─ AudioRecord · 16 kHz · PCM 16-bit · Mono
       └─ sherpa-onnx Streaming Zipformer CTC
            ├─ partial → live caption
            └─ final   → session text → Room
```

### Quick start

#### Requirements

- Windows PowerShell 5.1 or later
- Network access for the Android toolchain, sherpa-onnx AAR, and model downloads
- An arm64 device running Android 8.0 or later

The repository includes scripts for a reproducible local setup. Large models, the AAR, Android SDK, and JDK remain outside Git:

```powershell
# 1. Prepare JDK 17, Gradle 8.10.2, and Android SDK 35
powershell -ExecutionPolicy Bypass -File .\tools\setup-build-toolchain.ps1

# 2. Download the sherpa-onnx AAR and both ASR models
powershell -ExecutionPolicy Bypass -File .\tools\setup-runtime-assets.ps1

# 3. Verify runtime assets
powershell -ExecutionPolicy Bypass -File .\tools\verify-runtime-assets.ps1

# 4. Build a debug APK
powershell -ExecutionPolicy Bypass -File .\tools\build-debug-apk.ps1
```

The resulting APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Install it with `adb` if available:

```powershell
adb install -r .\app\build\outputs\apk\debug\app-debug.apk
```

> [!NOTE]
> When the official AAR is missing, the project falls back to compile-only stubs under `app/src/stub/java`. This keeps source and UI checks available, but the stubs cannot perform real speech recognition.

### Automated checks

Nine JVM unit tests cover endpoint control, recognition modes, final-result correction, and time formatting. GitHub Actions runs unit tests, Android Lint, and a Debug build for every push and pull request:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

CI intentionally omits the large model assets, so its APK is a compile-validation stub build. Run the runtime-asset setup script before building an APK with real recognition.

### Runtime assets

After setup, the expected local layout is:

```text
app/libs/sherpa-onnx-static-link-onnxruntime-1.13.4.aar

app/src/main/assets/
├─ sherpa-onnx-streaming-zipformer-small-ctc-zh-int8-2025-04-01/
│  ├─ model.int8.onnx
│  └─ tokens.txt
└─ sherpa-onnx-streaming-zipformer-ctc-zh-int8-2025-06-30/
   ├─ model.int8.onnx
   └─ tokens.txt
```

These binaries are intentionally excluded by `.gitignore` because of their size and separate licensing requirements.

### Project layout

```text
app/src/main/java/com/johnny/localcaption/
├─ asr/       # Model management, streaming ASR, endpointing, correction
├─ audio/     # AudioRecord capture and chunking
├─ data/      # Room database, DAO, and repository
├─ service/   # Foreground service, notification, recognition state
├─ ui/        # Compose screens, components, and theme
└─ util/      # Permissions, time, and dispatcher utilities

tools/        # Toolchain, runtime-asset, verification, and build scripts
docs/         # Device POC checklist and project artwork
```

### Privacy

LocalCaption processes speech locally by default. It does not upload audio or persist raw audio, PCM, or WAV caches. Transcript text and metadata that the user chooses to keep are stored in the on-device Room database and can be deleted at any time.

### Status and roadmap

- [x] Compose + Material 3 interface
- [x] Streaming recognition, foreground service, and persistent notification
- [x] Quick / Accurate model switching with persisted mode selection
- [x] History, favorites, and caption-size settings
- [x] Basic TalkBack support
- [x] Add real-device screenshots and a real-frame animated demo
- [x] Add automated tests and GitHub Actions
- [x] Review dependency, model, and distribution licenses
- [x] Create a reproducible, verified signed-release pipeline
- [ ] Complete 30-minute stability and power tests across multiple devices (skipped for this iteration as requested)

References: [device validation](docs/device-validation.md) · [license review](docs/license-review.md) · [signed releases](docs/release-signing.md) · [Phase 2 POC checklist](docs/phase2-poc-checklist.md)

### License

No open-source license has been attached to this repository; all rights are reserved until one is selected. The dependency review identified the licenses for sherpa-onnx, ONNX Runtime, and the normal Android/Kotlin dependencies. However, neither ASR model repository states explicit redistribution terms. **Do not publicly distribute model-containing APK/AAB files at this time.** See the [license review](docs/license-review.md) and [third-party notices](THIRD_PARTY_NOTICES.md).

---

<div align="center">

Built for clearer conversations · 为更清晰的沟通而设计

</div>
