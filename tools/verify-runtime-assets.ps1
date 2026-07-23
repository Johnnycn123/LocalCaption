$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$root = Split-Path -Parent $PSScriptRoot
$modelName = "sherpa-onnx-streaming-zipformer-ctc-zh-int8-2025-06-30"
$quickModelName = "sherpa-onnx-streaming-zipformer-small-ctc-zh-int8-2025-04-01"
$paths = @(
    "app/libs/sherpa-onnx-static-link-onnxruntime-1.13.4.aar",
    "app/src/main/assets/$modelName/model.int8.onnx",
    "app/src/main/assets/$modelName/tokens.txt",
    "app/src/main/assets/$quickModelName/model.int8.onnx",
    "app/src/main/assets/$quickModelName/tokens.txt"
)

$missing = @()
foreach ($relative in $paths) {
    $path = Join-Path $root $relative
    if (Test-Path $path) {
        $item = Get-Item $path
        Write-Host "OK      $relative ($($item.Length) bytes)"
    } else {
        Write-Host "MISSING $relative"
        $missing += $relative
    }
}

if ($missing.Count -gt 0) {
    throw "Runtime assets are incomplete. Run tools/setup-runtime-assets.ps1 or copy the files manually."
}

Write-Host "Runtime assets are complete."
