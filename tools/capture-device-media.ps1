param(
    [string]$OutputDirectory = "docs/assets/device",
    [int]$VideoSeconds = 20
)

$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$root = Split-Path -Parent $PSScriptRoot
$adb = Join-Path $root ".toolchain/android-sdk/platform-tools/adb.exe"
if (-not (Test-Path $adb)) {
    $adbCommand = Get-Command adb -ErrorAction SilentlyContinue
    if ($null -eq $adbCommand) {
        throw "adb was not found. Run tools/setup-build-toolchain.ps1 first."
    }
    $adb = $adbCommand.Source
}

$devices = & $adb devices |
    Select-Object -Skip 1 |
    Where-Object { $_ -match "\tdevice$" }
if ($devices.Count -ne 1) {
    throw "Exactly one authorized Android device is required; found $($devices.Count)."
}

$output = Join-Path $root $OutputDirectory
New-Item -ItemType Directory -Force -Path $output | Out-Null
$stamp = Get-Date -Format "yyyyMMdd-HHmmss"
$model = (& $adb shell getprop ro.product.model).Trim() -replace "[^A-Za-z0-9._-]", "-"
$screenshot = Join-Path $output "$model-$stamp.png"
$video = Join-Path $output "$model-$stamp.mp4"

$remoteScreenshot = "/sdcard/localcaption-$stamp.png"
& $adb shell screencap -p $remoteScreenshot
& $adb pull $remoteScreenshot $screenshot
& $adb shell rm -f $remoteScreenshot

$remoteVideo = "/sdcard/Download/localcaption-$stamp.mp4"
& $adb shell screenrecord --time-limit $VideoSeconds $remoteVideo
if ($LASTEXITCODE -eq 0) {
    & $adb pull $remoteVideo $video
    & $adb shell rm -f $remoteVideo
    Write-Host "Video: $video"
} else {
    Write-Warning "This device blocks ADB screenrecord. Use the phone's system recorder and copy the MP4 into $OutputDirectory."
}

Write-Host "Screenshot: $screenshot"
