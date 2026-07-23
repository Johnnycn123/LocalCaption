# Signed release pipeline / 签名发布流程

## 结论

项目同时提供本地和 GitHub Actions 两条签名构建路径。两条路径都执行单元测试、Release Lint、APK/AAB 构建、签名验证和 SHA-256 清单生成。

模型仓库目前没有给出足以确认再分发权利的许可证，因此发布流程默认关闭。只有在权利人或模型卡明确授权后，才能使用 `-ConfirmModelDistributionRights` 或勾选 GitHub Actions 中的同名确认项。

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

## 本地验证

```powershell
$env:LOCALCAPTION_STORE_FILE = ".secrets/localcaption-upload.jks"
$env:LOCALCAPTION_STORE_PASSWORD = "<store password>"
$env:LOCALCAPTION_KEY_ALIAS = "localcaption-upload"
$env:LOCALCAPTION_KEY_PASSWORD = "<key password>"

# 仅验证构建与签名，不产生可分发结论
powershell -ExecutionPolicy Bypass -File .\tools\build-signed-release.ps1 `
  -PrivateValidationOnly
```

许可证权利确认后，才可生成待分发目录：

```powershell
powershell -ExecutionPolicy Bypass -File .\tools\build-signed-release.ps1 `
  -ConfirmModelDistributionRights
```

输出包含：

```text
dist/release/
├─ LocalCaption-release.apk
├─ LocalCaption-release.aab
├─ SHA256SUMS.txt
├─ THIRD_PARTY_NOTICES.md
└─ license-review.md
```

## GitHub Actions secrets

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

随后从 Actions 页面手动运行 **Signed Android release**。工作流不会在普通 push 或 pull request 中接触签名密钥。

## English summary

The repository supports local and GitHub-hosted signed release builds. Both paths run unit tests and Release Lint, build APK/AAB outputs, verify both signatures, and generate SHA-256 checksums. Distribution remains intentionally gated until redistribution rights for both ASR models are documented.
