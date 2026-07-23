# 第二阶段真机 POC 检查单

## 运行资产

先确认：

```powershell
powershell -ExecutionPolicy Bypass -File .\tools\verify-runtime-assets.ps1
```

期望三项均为 `OK`：

- `app/libs/sherpa-onnx-static-link-onnxruntime-1.13.4.aar`
- `app/src/main/assets/sherpa-onnx-streaming-zipformer-ctc-zh-int8-2025-06-30/model.int8.onnx`
- `app/src/main/assets/sherpa-onnx-streaming-zipformer-ctc-zh-int8-2025-06-30/tokens.txt`
- `app/src/main/assets/sherpa-onnx-streaming-zipformer-small-ctc-zh-int8-2025-04-01/model.int8.onnx`
- `app/src/main/assets/sherpa-onnx-streaming-zipformer-small-ctc-zh-int8-2025-04-01/tokens.txt`

## 构建

在有 JDK、Android SDK 或 Android Studio 的环境中执行：

```bash
./gradlew assembleDebug
```

当前仓库只启用 `arm64-v8a`，优先用 arm64 真机验证。

## 首次启动

1. 安装 Debug APK。
2. 打开应用，确认主屏显示“本地实时字幕”。
3. 点击“开始实时转写”。
4. 授权麦克风权限。
5. Android 13 及以上授权通知权限。
6. 确认系统通知栏出现“正在实时转写”常驻通知。

## 识别链路

1. 正常说一段中文，例如“大家好，我们正在测试本地实时字幕”。
2. 观察临时字幕区域是否持续更新 partial。
3. 停顿 1 到 3 秒，观察最终字幕区域是否出现 final。
4. 停止转写，打开历史记录，确认本次开始到停止的整段文本只生成一条历史。
5. 点击复制、收藏、删除，确认操作可用。
6. 回到首页打开收藏夹，确认收藏记录独立显示。

## 后台与服务

1. 开始识别后按 Home 键。
2. 确认通知仍存在。
3. 在后台继续说话 20 秒。
4. 回到应用，确认字幕和历史记录仍更新。
5. 点击通知里的停止按钮，确认服务停止、通知消失。

## 无障碍

1. 开启 TalkBack。
2. 主屏读屏顺序应为：状态 -> 字号 -> 实时字幕 -> 控制按钮 -> 隐私说明。
3. 历史记录卡片应合并朗读摘要、时间和收藏状态。
4. 删除按钮应朗读“删除这条转写记录”。
5. 收藏按钮应朗读“收藏这条转写记录”或“取消收藏这条转写记录”。

## 稳定性

1. 连续识别 30 分钟。
2. 记录是否发生崩溃、ANR、明显卡顿。
3. 记录大致内存占用与电量消耗。
4. 测试模型缺失时错误提示是否可读。
