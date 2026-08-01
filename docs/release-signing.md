# 中文普通话实时字幕签名发布流程

## 发布结论

LocalCaption 面向听障人士提供离线中文普通话识别与实时字幕。项目使用单一 Apache-2.0 中文普通话 Zipformer 14M（INT8）模型，本地和 GitHub Actions 两条路径都可生成可公开分发的签名 APK/AAB。

本次发布目标为 `v0.5.0-beta.1` 预发行版，至少提供一个可直接安装的 `arm64-v8a` 签名 APK。AAB 可一并附带，供应用商店或后续分发流程使用。新模型尚未完成真机验证，因此不得把该版本标为稳定版。两条构建路径都会执行运行资产 SHA-256 校验、单元测试、Release Lint、APK/AAB 构建、签名验证和发行文件校验和生成。

模型仓库已经明确标注 Apache-2.0，因此不再设置“另行取得模型权利”的人工确认项。发行者仍必须随包保留模型归属、许可证与 `THIRD_PARTY_NOTICES.md`。

## 创建上传密钥

推荐按照 [Android 官方签名文档](https://developer.android.com/studio/publish/app-signing)创建独立的上传密钥，并使用 Play App Signing 管理正式应用签名密钥。

```powershell
keytool -genkeypair `
  -keystore .secrets/localcaption-upload.jks `
  -alias localcaption-upload `
  -keyalg RSA `
  -keysize 4096 `
  -validity 10000
```

`.secrets/`、`*.jks` 和 `*.keystore` 已被 Git 忽略。不要把私钥或密码提交到仓库。

## 本地构建与验证

先准备并校验 sherpa-onnx AAR 与 14M 中文普通话模型，再设置签名变量：

```powershell
powershell -ExecutionPolicy Bypass -File .\tools\setup-runtime-assets.ps1

$env:LOCALCAPTION_STORE_FILE = ".secrets/localcaption-upload.jks"
$env:LOCALCAPTION_STORE_PASSWORD = "<store password>"
$env:LOCALCAPTION_KEY_ALIAS = "localcaption-upload"
$env:LOCALCAPTION_KEY_PASSWORD = "<key password>"
```

仅验证构建、签名和校验链路，不生成公开发行目录：

```powershell
powershell -ExecutionPolicy Bypass -File .\tools\build-signed-release.ps1 `
  -PrivateValidationOnly
```

生成可公开发布的发行目录：

```powershell
powershell -ExecutionPolicy Bypass -File .\tools\build-signed-release.ps1 `
  -PublicRelease
```

公开发行输出包括：

```text
dist/release/
├─ LocalCaption-release.apk
├─ LocalCaption-release.aab
├─ SHA256SUMS.txt
├─ THIRD_PARTY_NOTICES.md
├─ license-review.md
├─ Apache-2.0.txt
└─ MIT.txt
```

其中 APK 是 GitHub Release 必须提供的直接安装文件；AAB 是可选的附加发行格式。`SHA256SUMS.txt` 用于核对下载文件，许可证审查和第三方声明必须与二进制一起保留。

## GitHub Actions 签名密钥

在仓库 `Settings → Secrets and variables → Actions` 中配置：

| Secret | 内容 |
| --- | --- |
| `RELEASE_KEYSTORE_BASE64` | JKS 文件的 Base64 内容 |
| `RELEASE_STORE_PASSWORD` | keystore 密码 |
| `RELEASE_KEY_ALIAS` | 上传密钥别名 |
| `RELEASE_KEY_PASSWORD` | 上传密钥密码 |

Windows 可用以下命令生成 Base64：

```powershell
[Convert]::ToBase64String(
  [IO.File]::ReadAllBytes(".secrets/localcaption-upload.jks")
) | Set-Clipboard
```

随后从 Actions 页面手动运行 **中文普通话 Android 签名发布**：

1. 填写唯一的 Release 标签；本次使用 `v0.5.0-beta.1`。
2. 保持“发布为 GitHub Release”为启用状态。
3. 工作流下载并校验 AAR 与 14M 模型，构建和验证签名产物。
4. 工作流上传短期 Actions artifact，并创建包含签名 APK、AAB、SHA-256 清单和许可证文件的 GitHub 预发行版。

工作流不会在普通 push 或 pull request 中接触签名密钥。公开 Release 不依赖任何实机步骤；当前无法进行的新实机验证不阻塞发行，但既有单机 POC 的限制必须继续如实披露。

## English summary

LocalCaption provides reproducible local and GitHub-hosted signed builds for its offline Mandarin live-caption app. The release uses one Apache-2.0 Mandarin Zipformer 14M model, so no separate model-rights confirmation is required. Every public GitHub Release must include a signed APK; an AAB may also be attached. Tests, Release Lint, runtime checksums, signature verification, and third-party notices remain mandatory.
