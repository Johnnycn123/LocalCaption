$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$root = Split-Path -Parent $PSScriptRoot
$modelName = "sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23"
$englishModelName = "sherpa-onnx-streaming-zipformer-en-20M-2023-02-17"
$expectedHashes = [ordered]@{
    "app/libs/sherpa-onnx-static-link-onnxruntime-1.13.4.aar" = "DC5AC19A28DEE3BFFC5E5A5D50CB6AFA977703FC4A7EE535A308506990FDD295"
    "app/src/main/assets/$modelName/encoder-epoch-99-avg-1.int8.onnx" = "1C556EA57CEC304E55EC4B72E52C1CC098BB01476ED7D90F3DE939FE126487B1"
    "app/src/main/assets/$modelName/decoder-epoch-99-avg-1.int8.onnx" = "22F123BB8CBA9B38974B3DF18A3F45E7081F4985EBB2E075D9F21F618C468BBF"
    "app/src/main/assets/$modelName/joiner-epoch-99-avg-1.int8.onnx" = "A7CF9D82757BDCF786059454495A9CA95E4BD7347F72473FC08D794475C36169"
    "app/src/main/assets/$modelName/tokens.txt" = "8B294DB9045D6E5F94647F4C1EEC1AF4DA143A75053C399611444B378FF966AC"
    "app/src/main/assets/$englishModelName/encoder-epoch-99-avg-1.int8.onnx" = "3810755CE7C3AB26B42A8BCF39D191308FA27FB0F53358823BA46141D03B7EB3"
    "app/src/main/assets/$englishModelName/decoder-epoch-99-avg-1.int8.onnx" = "21E2A2ACD961B3AC72F55BE2F10F1A285E1B0B0BA010D7C0B6EAB141411B163C"
    "app/src/main/assets/$englishModelName/joiner-epoch-99-avg-1.int8.onnx" = "E085D73B593CF9B0707F370DBD656D58327D3FE36D80D849202EF81DF02CB01E"
    "app/src/main/assets/$englishModelName/tokens.txt" = "49E3C2646595FD907228B3C6787069658F67B17377C60AEB8619C4551B2316FB"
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

$legacyModelNames = @(
    "sherpa-onnx-streaming-zipformer-ctc-zh-int8-2025-06-30",
    "sherpa-onnx-streaming-zipformer-small-ctc-zh-int8-2025-04-01"
)
foreach ($legacyModelName in $legacyModelNames) {
    $legacyModelPath = Join-Path $root "app/src/main/assets/$legacyModelName"
    if (Test-Path $legacyModelPath) {
        throw "Legacy model must not be packaged in a public release: $legacyModelPath"
    }
}

Write-Host "Runtime assets are complete, Apache-2.0-compatible, and checksum-verified."
