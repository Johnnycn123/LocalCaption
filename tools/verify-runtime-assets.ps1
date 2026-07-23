$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$root = Split-Path -Parent $PSScriptRoot
$modelName = "sherpa-onnx-streaming-zipformer-ctc-zh-int8-2025-06-30"
$quickModelName = "sherpa-onnx-streaming-zipformer-small-ctc-zh-int8-2025-04-01"
$expectedHashes = [ordered]@{
    "app/libs/sherpa-onnx-static-link-onnxruntime-1.13.4.aar" = "DC5AC19A28DEE3BFFC5E5A5D50CB6AFA977703FC4A7EE535A308506990FDD295"
    "app/src/main/assets/$modelName/model.int8.onnx" = "24FFDC19BA9AAED5A6A9BEAEDE1E087745217D82425CF4041BCA0C696661801E"
    "app/src/main/assets/$modelName/tokens.txt" = "6193C7EA1C96D0D9A1E9652789B40D13A8A913B434A5451E93158F5A09FD6652"
    "app/src/main/assets/$quickModelName/model.int8.onnx" = "68C9C943840F7D9CF3E8A4970BA50F404FEB5277F611FA82B7E72267786FA84A"
    "app/src/main/assets/$quickModelName/tokens.txt" = "6FED8C6C248516F38E7FAA19404B57413E8CE259F1CBC1FA4AEBC86EAC32FDFD"
}

$missing = @()
foreach ($relative in $expectedHashes.Keys) {
    $path = Join-Path $root $relative
    if (Test-Path $path) {
        $item = Get-Item $path
        $actual = (Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash
        if ($actual -ne $expectedHashes[$relative]) {
            throw "Checksum mismatch for $relative. Expected $($expectedHashes[$relative]), got $actual."
        }
        Write-Host "OK      $relative ($($item.Length) bytes, SHA256 $actual)"
    } else {
        Write-Host "MISSING $relative"
        $missing += $relative
    }
}

if ($missing.Count -gt 0) {
    throw "Runtime assets are incomplete. Run tools/setup-runtime-assets.ps1 or copy the files manually."
}

Write-Host "Runtime assets are complete and checksum-verified."
