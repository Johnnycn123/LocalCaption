param(
    [switch]$Force,
    [switch]$UseHuggingFaceModel
)

$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$root = Split-Path -Parent $PSScriptRoot
$cacheDir = Join-Path $root ".runtime-cache"
$libsDir = Join-Path $root "app/libs"
$assetsDir = Join-Path $root "app/src/main/assets"
$modelName = "sherpa-onnx-streaming-zipformer-ctc-zh-int8-2025-06-30"
$quickModelName = "sherpa-onnx-streaming-zipformer-small-ctc-zh-int8-2025-04-01"

$modelUrl = "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/$modelName.tar.bz2"
$hfBaseUrl = "https://huggingface.co/csukuangfj/$modelName/resolve/main"
$quickHfBaseUrl = "https://huggingface.co/csukuangfj/$quickModelName/resolve/main"
$aarName = "sherpa-onnx-static-link-onnxruntime-1.13.4.aar"
$aarUrl = "https://github.com/k2-fsa/sherpa-onnx/releases/download/v1.13.4/$aarName"

New-Item -ItemType Directory -Force -Path $cacheDir, $libsDir, $assetsDir | Out-Null

function Download-File {
    param(
        [Parameter(Mandatory=$true)][string]$Url,
        [Parameter(Mandatory=$true)][string]$OutFile
    )

    if ((Test-Path $OutFile) -and -not $Force) {
        $existing = Get-Item $OutFile
        if ($existing.Length -gt 0) {
            Write-Host "Already exists: $OutFile"
            return
        }
        Remove-Item -LiteralPath $OutFile -Force
    }

    Write-Host "Downloading $Url"
    $curlOk = $false
    if (Get-Command curl.exe -ErrorAction SilentlyContinue) {
        & curl.exe -L --fail --retry 3 --retry-delay 2 --connect-timeout 30 -o $OutFile $Url
        $curlOk = ($LASTEXITCODE -eq 0)
    }

    if (-not $curlOk) {
        Write-Host "curl download failed or unavailable; trying Invoke-WebRequest"
        try {
            Invoke-WebRequest -Uri $Url -OutFile $OutFile -TimeoutSec 300 -Headers @{ "User-Agent" = "Codex" }
        } catch {
            throw "Download failed: $Url. You can manually download it and place it at $OutFile. Original error: $($_.Exception.Message)"
        }
    }
}

$aarOut = Join-Path $libsDir $aarName
Download-File -Url $aarUrl -OutFile $aarOut

$modelArchive = Join-Path $cacheDir "$modelName.tar.bz2"
if (-not $UseHuggingFaceModel) {
    try {
        Download-File -Url $modelUrl -OutFile $modelArchive
    } catch {
        Write-Host "GitHub model archive download failed; will try Hugging Face file download. $($_.Exception.Message)"
    }
}

$extractDir = Join-Path $cacheDir "model-extract"
if ((Test-Path $extractDir) -and $Force) {
    Remove-Item -LiteralPath $extractDir -Recurse -Force
}
New-Item -ItemType Directory -Force -Path $extractDir | Out-Null

$modelTarget = Join-Path $assetsDir $modelName
if ((Test-Path $modelTarget) -and -not $Force) {
    Write-Host "Model already installed: $modelTarget"
} else {
    if (Test-Path $modelTarget) {
        Remove-Item -LiteralPath $modelTarget -Recurse -Force
    }

    if ((Test-Path $modelArchive) -and ((Get-Item $modelArchive).Length -gt 0)) {
        Write-Host "Extracting model archive"
        & tar.exe -xjf $modelArchive -C $extractDir
        if ($LASTEXITCODE -eq 0) {
            $sourceDir = Get-ChildItem -LiteralPath $extractDir -Directory |
                Where-Object { $_.Name -eq $modelName } |
                Select-Object -First 1
            if ($null -ne $sourceDir) {
                New-Item -ItemType Directory -Force -Path $modelTarget | Out-Null
                Copy-Item -LiteralPath (Join-Path $sourceDir.FullName "model.int8.onnx") -Destination $modelTarget -Force
                Copy-Item -LiteralPath (Join-Path $sourceDir.FullName "tokens.txt") -Destination $modelTarget -Force
            }
        }
    }

    if (-not (Test-Path $modelTarget)) {
        New-Item -ItemType Directory -Force -Path $modelTarget | Out-Null
        Download-File -Url "$hfBaseUrl/model.int8.onnx?download=true" -OutFile (Join-Path $modelTarget "model.int8.onnx")
        Download-File -Url "$hfBaseUrl/tokens.txt?download=true" -OutFile (Join-Path $modelTarget "tokens.txt")
    }
}

$quickModelTarget = Join-Path $assetsDir $quickModelName
if ((Test-Path $quickModelTarget) -and -not $Force) {
    Write-Host "Quick model already installed: $quickModelTarget"
} else {
    if (Test-Path $quickModelTarget) {
        Remove-Item -LiteralPath $quickModelTarget -Recurse -Force
    }
    New-Item -ItemType Directory -Force -Path $quickModelTarget | Out-Null
    Download-File -Url "$quickHfBaseUrl/model.int8.onnx?download=true" -OutFile (Join-Path $quickModelTarget "model.int8.onnx")
    Download-File -Url "$quickHfBaseUrl/tokens.txt?download=true" -OutFile (Join-Path $quickModelTarget "tokens.txt")
}

$requiredFiles = @(
    (Join-Path $libsDir $aarName),
    (Join-Path $modelTarget "model.int8.onnx"),
    (Join-Path $modelTarget "tokens.txt"),
    (Join-Path $quickModelTarget "model.int8.onnx"),
    (Join-Path $quickModelTarget "tokens.txt")
)

foreach ($path in $requiredFiles) {
    if (-not (Test-Path $path)) {
        throw "Missing required runtime asset: $path"
    }
}

$expectedHashes = [ordered]@{
    "app/libs/$aarName" = "DC5AC19A28DEE3BFFC5E5A5D50CB6AFA977703FC4A7EE535A308506990FDD295"
    "app/src/main/assets/$modelName/model.int8.onnx" = "24FFDC19BA9AAED5A6A9BEAEDE1E087745217D82425CF4041BCA0C696661801E"
    "app/src/main/assets/$modelName/tokens.txt" = "6193C7EA1C96D0D9A1E9652789B40D13A8A913B434A5451E93158F5A09FD6652"
    "app/src/main/assets/$quickModelName/model.int8.onnx" = "68C9C943840F7D9CF3E8A4970BA50F404FEB5277F611FA82B7E72267786FA84A"
    "app/src/main/assets/$quickModelName/tokens.txt" = "6FED8C6C248516F38E7FAA19404B57413E8CE259F1CBC1FA4AEBC86EAC32FDFD"
}

foreach ($relative in $expectedHashes.Keys) {
    $path = Join-Path $root $relative
    $actual = (Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash
    if ($actual -ne $expectedHashes[$relative]) {
        throw "Checksum mismatch for $relative. Expected $($expectedHashes[$relative]), got $actual."
    }
    Write-Host "SHA256 $relative $actual"
}

Write-Host "Runtime assets are ready and checksum-verified."
Write-Host "AAR: $aarOut"
Write-Host "Model: $modelTarget"
