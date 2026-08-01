param(
    [Alias("ConfirmModelDistributionRights")]
    [switch]$PublicRelease,
    [switch]$PrivateValidationOnly
)

$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

if ($PublicRelease -eq $PrivateValidationOnly) {
    throw "Choose exactly one mode: -PublicRelease or -PrivateValidationOnly."
}

$root = Split-Path -Parent $PSScriptRoot
$requiredSecrets = @(
    "LOCALCAPTION_STORE_FILE",
    "LOCALCAPTION_STORE_PASSWORD",
    "LOCALCAPTION_KEY_ALIAS",
    "LOCALCAPTION_KEY_PASSWORD"
)

foreach ($name in $requiredSecrets) {
    $value = [Environment]::GetEnvironmentVariable($name)
    if ([string]::IsNullOrWhiteSpace($value)) {
        throw "Missing release-signing value: $name"
    }
}

$storeFile = [Environment]::GetEnvironmentVariable("LOCALCAPTION_STORE_FILE")
if (-not [IO.Path]::IsPathRooted($storeFile)) {
    $storeFile = Join-Path $root $storeFile
    $env:LOCALCAPTION_STORE_FILE = $storeFile
}
if (-not (Test-Path -LiteralPath $storeFile -PathType Leaf)) {
    throw "Release keystore does not exist: $storeFile"
}

$localJdk = Join-Path $root ".toolchain/jdk-17"
$localSdk = Join-Path $root ".toolchain/android-sdk"
if ((Test-Path (Join-Path $localJdk "bin/java.exe")) -and [string]::IsNullOrWhiteSpace($env:JAVA_HOME)) {
    $env:JAVA_HOME = $localJdk
}
if ((Test-Path (Join-Path $localSdk "platforms/android-35/android.jar")) -and [string]::IsNullOrWhiteSpace($env:ANDROID_HOME)) {
    $env:ANDROID_HOME = $localSdk
    $env:ANDROID_SDK_ROOT = $localSdk
}

& (Join-Path $PSScriptRoot "verify-runtime-assets.ps1")

$localGradle = Join-Path $root ".toolchain/gradle/bin/gradle.bat"
$gradle = if (Test-Path $localGradle) {
    $localGradle
} else {
    Join-Path $root "gradlew.bat"
}
if (-not (Test-Path $gradle)) {
    throw "Neither the local Gradle toolchain nor Gradle Wrapper is available."
}

Push-Location $root
try {
    & $gradle --no-daemon clean testDebugUnitTest lintRelease assembleRelease bundleRelease
    if ($LASTEXITCODE -ne 0) {
        throw "Signed release build failed."
    }
} finally {
    Pop-Location
}

$apk = Join-Path $root "app/build/outputs/apk/release/app-release.apk"
$bundle = Join-Path $root "app/build/outputs/bundle/release/app-release.aab"
if (-not (Test-Path $apk) -or -not (Test-Path $bundle)) {
    throw "Release output is incomplete. Expected both APK and AAB."
}

$sdkRoot = if (-not [string]::IsNullOrWhiteSpace($env:ANDROID_HOME)) {
    $env:ANDROID_HOME
} else {
    $env:ANDROID_SDK_ROOT
}
$apksigner = Get-ChildItem -LiteralPath (Join-Path $sdkRoot "build-tools") -Directory |
    Sort-Object Name -Descending |
    ForEach-Object { Join-Path $_.FullName "apksigner.bat" } |
    Where-Object { Test-Path $_ } |
    Select-Object -First 1
if ($null -eq $apksigner) {
    throw "Could not find apksigner in Android SDK build-tools."
}

& $apksigner verify --verbose --print-certs $apk
if ($LASTEXITCODE -ne 0) {
    throw "APK signature verification failed."
}

$jarsigner = Join-Path $env:JAVA_HOME "bin/jarsigner.exe"
$jar = Join-Path $env:JAVA_HOME "bin/jar.exe"
$bundleEntries = & $jar tf $bundle
if (
    $LASTEXITCODE -ne 0 -or
    -not ($bundleEntries -match "^META-INF/[^/]+\.(RSA|DSA|EC)$") -or
    -not ($bundleEntries -match "^META-INF/[^/]+\.SF$")
) {
    throw "AAB does not contain the expected JAR signing blocks."
}

$jarsignerOutput = & $jarsigner -verify $bundle 2>&1
if ($LASTEXITCODE -ne 0) {
    $jarsignerOutput | ForEach-Object { Write-Host $_ }
    throw "AAB signature verification failed."
}
Write-Host "AAB JAR signature verified."

$outputDir = if ($PublicRelease) {
    Join-Path $root "dist/release"
} else {
    Join-Path $root "artifacts/private-release-validation"
}
New-Item -ItemType Directory -Force -Path $outputDir | Out-Null
Get-ChildItem -LiteralPath $outputDir -File -ErrorAction SilentlyContinue | Remove-Item -Force

$outputApk = Join-Path $outputDir "LocalCaption-release.apk"
$outputBundle = Join-Path $outputDir "LocalCaption-release.aab"
Copy-Item -LiteralPath $apk -Destination $outputApk
Copy-Item -LiteralPath $bundle -Destination $outputBundle
Copy-Item -LiteralPath (Join-Path $root "THIRD_PARTY_NOTICES.md") -Destination $outputDir
Copy-Item -LiteralPath (Join-Path $root "docs/license-review.md") -Destination $outputDir
Copy-Item -LiteralPath (Join-Path $root "LICENSES/Apache-2.0.txt") -Destination $outputDir
Copy-Item -LiteralPath (Join-Path $root "LICENSES/MIT.txt") -Destination $outputDir

$hashes = Get-FileHash -Algorithm SHA256 -LiteralPath $outputApk, $outputBundle
$hashLines = $hashes | ForEach-Object { "$($_.Hash.ToLowerInvariant())  $(Split-Path -Leaf $_.Path)" }
$hashLines | Set-Content -LiteralPath (Join-Path $outputDir "SHA256SUMS.txt") -Encoding UTF8

Write-Host "Signed release verified."
Write-Host "Mode: $(if ($PrivateValidationOnly) { 'private validation only' } else { 'public Apache-2.0 model release' })"
Write-Host "Output: $outputDir"
$hashLines | ForEach-Object { Write-Host $_ }
