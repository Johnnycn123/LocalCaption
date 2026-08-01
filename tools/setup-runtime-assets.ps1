param(
    [switch]$Force
)

$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$root = Split-Path -Parent $PSScriptRoot
$libsDir = Join-Path $root "app/libs"
$assetsDir = Join-Path $root "app/src/main/assets"
$modelName = "sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23"
$modelRevision = "204ad334e2e683fd295359930cc16fc0432a23ac"
$modelBaseUrl = "https://huggingface.co/csukuangfj/$modelName/resolve/$modelRevision"
$modelTarget = Join-Path $assetsDir $modelName
$aarName = "sherpa-onnx-static-link-onnxruntime-1.13.4.aar"

New-Item -ItemType Directory -Force -Path $libsDir, $modelTarget | Out-Null

function Install-VerifiedFile {
    param(
        [Parameter(Mandatory=$true)][string]$Url,
        [Parameter(Mandatory=$true)][string]$OutFile,
        [Parameter(Mandatory=$true)][string]$ExpectedSha256
    )

    if ((Test-Path $OutFile) -and -not $Force) {
        $existingHash = (Get-FileHash -LiteralPath $OutFile -Algorithm SHA256).Hash
        if ($existingHash -eq $ExpectedSha256) {
            Write-Host "Already verified: $OutFile"
            return
        }
    }

    $downloadFile = "$OutFile.download"
    if (Test-Path $downloadFile) {
        Remove-Item -LiteralPath $downloadFile -Force
    }

    Write-Host "Downloading $Url"
    $curlOk = $false
    if (Get-Command curl.exe -ErrorAction SilentlyContinue) {
        & curl.exe -L --fail --retry 3 --retry-delay 2 --connect-timeout 30 -o $downloadFile $Url
        $curlOk = ($LASTEXITCODE -eq 0)
    }

    if (-not $curlOk) {
        Write-Host "curl download failed or unavailable; trying Invoke-WebRequest"
        try {
            Invoke-WebRequest -Uri $Url -OutFile $downloadFile -TimeoutSec 300 -Headers @{ "User-Agent" = "LocalCaption" }
        } catch {
            if (Test-Path $downloadFile) {
                Remove-Item -LiteralPath $downloadFile -Force
            }
            throw "Download failed: $Url. Original error: $($_.Exception.Message)"
        }
    }

    $actualHash = (Get-FileHash -LiteralPath $downloadFile -Algorithm SHA256).Hash
    if ($actualHash -ne $ExpectedSha256) {
        Remove-Item -LiteralPath $downloadFile -Force
        throw "Checksum mismatch for $Url. Expected $ExpectedSha256, got $actualHash."
    }

    Move-Item -LiteralPath $downloadFile -Destination $OutFile -Force
    Write-Host "SHA256 $OutFile $actualHash"
}

$runtimeFiles = @(
    @{
        Url = "https://github.com/k2-fsa/sherpa-onnx/releases/download/v1.13.4/$aarName"
        Path = (Join-Path $libsDir $aarName)
        Sha256 = "DC5AC19A28DEE3BFFC5E5A5D50CB6AFA977703FC4A7EE535A308506990FDD295"
    },
    @{
        Url = "$modelBaseUrl/encoder-epoch-99-avg-1.int8.onnx?download=true"
        Path = (Join-Path $modelTarget "encoder-epoch-99-avg-1.int8.onnx")
        Sha256 = "1C556EA57CEC304E55EC4B72E52C1CC098BB01476ED7D90F3DE939FE126487B1"
    },
    @{
        Url = "$modelBaseUrl/decoder-epoch-99-avg-1.int8.onnx?download=true"
        Path = (Join-Path $modelTarget "decoder-epoch-99-avg-1.int8.onnx")
        Sha256 = "22F123BB8CBA9B38974B3DF18A3F45E7081F4985EBB2E075D9F21F618C468BBF"
    },
    @{
        Url = "$modelBaseUrl/joiner-epoch-99-avg-1.int8.onnx?download=true"
        Path = (Join-Path $modelTarget "joiner-epoch-99-avg-1.int8.onnx")
        Sha256 = "A7CF9D82757BDCF786059454495A9CA95E4BD7347F72473FC08D794475C36169"
    },
    @{
        Url = "$modelBaseUrl/tokens.txt?download=true"
        Path = (Join-Path $modelTarget "tokens.txt")
        Sha256 = "8B294DB9045D6E5F94647F4C1EEC1AF4DA143A75053C399611444B378FF966AC"
    }
)

foreach ($file in $runtimeFiles) {
    Install-VerifiedFile -Url $file.Url -OutFile $file.Path -ExpectedSha256 $file.Sha256
}

# These legacy CTC directories have unclear redistribution terms and must never
# be included in a public release package.
$legacyModelNames = @(
    "sherpa-onnx-streaming-zipformer-ctc-zh-int8-2025-06-30",
    "sherpa-onnx-streaming-zipformer-small-ctc-zh-int8-2025-04-01"
)
foreach ($legacyModelName in $legacyModelNames) {
    $legacyModelPath = Join-Path $assetsDir $legacyModelName
    if (Test-Path $legacyModelPath) {
        Write-Host "Removing legacy model from release assets: $legacyModelPath"
        Remove-Item -LiteralPath $legacyModelPath -Recurse -Force
    }
}

& (Join-Path $PSScriptRoot "verify-runtime-assets.ps1")
Write-Host "Runtime assets are ready for a publicly distributable build."
