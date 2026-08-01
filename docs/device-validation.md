# 中文普通话实时字幕真机验证

本项目面向听障人群，在 Android 设备上提供离线中文普通话语音识别与实时字幕。本页仅记录已经完成的单机 POC 事实，不将单台设备的结果外推为多机型兼容性、识别准确率、无障碍效果或性能结论。当前已无法继续使用该实机，因此不会安排或暗示已完成新的真机验证。

验证日期：2026-07-23

> [!IMPORTANT]
> 本页记录的是迁移前 2025 CTC 模型配置的历史 POC。当前 Release 已改用 Apache-2.0 的 `sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23` Transducer 模型；由于实机已无法连接，新模型只完成桌面构建、签名和静态验证，未做新的真机运行验证。以下旧配置结果不得外推为当前模型已经通过真机验证。

| 验证项 | 结果 |
| --- | --- |
| 设备 | OnePlus PHB110 |
| Android 版本 | Android 16 |
| ABI | `arm64-v8a` |
| 当时使用的模型配置 | 旧版 2025 CTC 模型，不是当前 14M Transducer 模型 |
| Debug APK 安装 | 通过；使用 `adb install -r` |
| 应用启动 | 通过 |
| 旧版大模型启动（当时界面称“精准模式”） | 通过 |
| 实时识别状态 | 通过 |
| 真机观察到的中文转写 | `那` / `那呢` |
| Debug APK SHA-256 | `c551d4b985d7634a52dcf88c046c0278b1c04db42c5b9eea2229e1981652b3d2` |
| 30 分钟多机型稳定性与功耗测试 | 未执行；当前无可用实机 |
| 性能、功耗与无障碍效果的真机量化验证 | 未执行 |

## 验证边界

现有证据只能说明上述旧配置 Debug APK 曾在一台 OnePlus PHB110 上完成安装、启动、模型启动并观察到短文本转写。它不能证明当前 14M Transducer 模型在这台设备上可运行。尚未执行多机型覆盖、连续 30 分钟运行、耗电与温升测量、识别延迟统计、准确率评测，也未邀请听障用户进行可用性或无障碍效果验证。后续若重新具备合适的设备与测试参与条件，应另行制定测试方案；本次项目收尾不把这些未完成项计为已验证能力。

## 真机截图与演示

- `oneplus-phb110-home.png` — 中文实时字幕待机界面
- `oneplus-phb110-live-caption.png` — 真机离线中文普通话识别结果
- `oneplus-phb110-mode-sheet.png` — 识别模式选择界面
- `oneplus-phb110-settings.png` — 无障碍与模型设置界面
- `oneplus-phb110-demo.gif` — 仅使用上述真机截图制作、可直接在 GitHub 展示的动态演示

该设备的 OxygenOS 安全策略拒绝了 ADB `screenrecord`，返回 `Permission denied`；系统录屏授权界面也不会暴露给 ADB 截图。因此，仓库使用基于真实设备截图制作的动态演示，不包含模拟界面或生成式截图。

## 英文摘要

LocalCaption completed a limited single-device proof of concept on one OnePlus PHB110 using the previous 2025 CTC model configuration. The current release uses a different Apache-2.0 Mandarin Zipformer 14M Transducer model and has received desktop build, signing, and static validation only; it has not been run on the unavailable device. Multi-device, 30-minute, performance, power, accessibility, and user-outcome validation were not performed.
