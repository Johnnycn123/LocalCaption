$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$root = Split-Path -Parent $PSScriptRoot
$jdkDir = Join-Path $root ".toolchain/jdk-17"
$androidSdk = Join-Path $root ".toolchain/android-sdk"
$cmdlineLatest = Join-Path $androidSdk "cmdline-tools/latest"

if (-not (Test-Path (Join-Path $jdkDir "bin/java.exe"))) {
    throw "Missing local JDK. Run tools/setup-build-toolchain.ps1 first."
}
if (-not (Test-Path (Join-Path $androidSdk "platforms/android-35/android.jar"))) {
    throw "Missing Android SDK platform. Run tools/setup-build-toolchain.ps1 first."
}

$env:JAVA_HOME = $jdkDir
$env:ANDROID_HOME = $androidSdk
$env:ANDROID_SDK_ROOT = $androidSdk
$env:Path = "$jdkDir\bin;$cmdlineLatest\bin;$androidSdk\platform-tools;$env:Path"

Set-Location $root

& .toolchain\gradle\bin\gradle.bat --no-daemon assembleDebug
if ($LASTEXITCODE -ne 0) {
    throw "Gradle assembleDebug failed"
}
