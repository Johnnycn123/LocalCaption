param(
    [switch]$Force
)

$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$root = Split-Path -Parent $PSScriptRoot
$toolchainDir = Join-Path $root ".toolchain"
$downloadDir = Join-Path $toolchainDir "downloads"
$jdkDir = Join-Path $toolchainDir "jdk-17"
$gradleDir = Join-Path $toolchainDir "gradle"
$androidSdk = Join-Path $toolchainDir "android-sdk"
$cmdlineLatest = Join-Path $androidSdk "cmdline-tools/latest"

New-Item -ItemType Directory -Force -Path $toolchainDir, $downloadDir, $androidSdk | Out-Null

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
    if (Get-Command curl.exe -ErrorAction SilentlyContinue) {
        & curl.exe -L --fail --retry 3 --retry-delay 2 --connect-timeout 30 -o $OutFile $Url
        if ($LASTEXITCODE -eq 0) {
            return
        }
        Write-Host "curl failed; trying Invoke-WebRequest"
    }

    Invoke-WebRequest -Uri $Url -OutFile $OutFile -TimeoutSec 600 -Headers @{ "User-Agent" = "LocalCaption-build" }
}

function Expand-Zip {
    param(
        [Parameter(Mandatory=$true)][string]$Archive,
        [Parameter(Mandatory=$true)][string]$Destination
    )

    if ((Test-Path $Destination) -and $Force) {
        Remove-Item -LiteralPath $Destination -Recurse -Force
    }
    New-Item -ItemType Directory -Force -Path $Destination | Out-Null
    # Expand-Archive in Windows PowerShell 5.1 fails on some SDK archives;
    # the .NET extractor is faster and handles them reliably.
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    [System.IO.Compression.ZipFile]::ExtractToDirectory($Archive, $Destination)
}

if ((-not (Test-Path (Join-Path $jdkDir "bin/java.exe"))) -or $Force) {
    $jdkArchive = Join-Path $downloadDir "temurin-jdk17.zip"
    $jdkUrl = "https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse"
    Download-File -Url $jdkUrl -OutFile $jdkArchive

    $jdkExtract = Join-Path $toolchainDir "jdk-extract"
    if (Test-Path $jdkExtract) {
        Remove-Item -LiteralPath $jdkExtract -Recurse -Force
    }
    Expand-Zip -Archive $jdkArchive -Destination $jdkExtract
    $extractedJdk = Get-ChildItem -LiteralPath $jdkExtract -Directory |
        Where-Object { Test-Path (Join-Path $_.FullName "bin/java.exe") } |
        Select-Object -First 1
    if ($null -eq $extractedJdk) {
        throw "Could not find java.exe in extracted JDK"
    }
    if (Test-Path $jdkDir) {
        Remove-Item -LiteralPath $jdkDir -Recurse -Force
    }
    Move-Item -LiteralPath $extractedJdk.FullName -Destination $jdkDir
}

if ((-not (Test-Path (Join-Path $cmdlineLatest "bin/sdkmanager.bat"))) -or $Force) {
    $cmdlineArchive = Join-Path $downloadDir "commandlinetools-win.zip"
    $cmdlineUrl = "https://dl.google.com/android/repository/commandlinetools-win-13114758_latest.zip"
    Download-File -Url $cmdlineUrl -OutFile $cmdlineArchive

    $cmdlineExtract = Join-Path $toolchainDir "cmdline-tools-extract"
    if (Test-Path $cmdlineExtract) {
        Remove-Item -LiteralPath $cmdlineExtract -Recurse -Force
    }
    Expand-Zip -Archive $cmdlineArchive -Destination $cmdlineExtract

    $rawCmdline = Join-Path $cmdlineExtract "cmdline-tools"
    if (-not (Test-Path $rawCmdline)) {
        throw "Could not find cmdline-tools in Android commandline tools archive"
    }
    $cmdlineRoot = Join-Path $androidSdk "cmdline-tools"
    New-Item -ItemType Directory -Force -Path $cmdlineRoot | Out-Null
    if (Test-Path $cmdlineLatest) {
        Remove-Item -LiteralPath $cmdlineLatest -Recurse -Force
    }
    Move-Item -LiteralPath $rawCmdline -Destination $cmdlineLatest
}

if ((-not (Test-Path (Join-Path $gradleDir "bin/gradle.bat"))) -or $Force) {
    $gradleArchive = Join-Path $downloadDir "gradle-8.10.2-bin.zip"
    $gradleUrl = "https://services.gradle.org/distributions/gradle-8.10.2-bin.zip"
    Download-File -Url $gradleUrl -OutFile $gradleArchive

    $gradleExtract = Join-Path $toolchainDir "gradle-extract"
    if (Test-Path $gradleExtract) {
        Remove-Item -LiteralPath $gradleExtract -Recurse -Force
    }
    Expand-Zip -Archive $gradleArchive -Destination $gradleExtract
    $extractedGradle = Get-ChildItem -LiteralPath $gradleExtract -Directory |
        Where-Object { Test-Path (Join-Path $_.FullName "bin/gradle.bat") } |
        Select-Object -First 1
    if ($null -eq $extractedGradle) {
        throw "Could not find gradle.bat in extracted Gradle distribution"
    }
    if (Test-Path $gradleDir) {
        Remove-Item -LiteralPath $gradleDir -Recurse -Force
    }
    Move-Item -LiteralPath $extractedGradle.FullName -Destination $gradleDir
}

$env:JAVA_HOME = $jdkDir
$env:ANDROID_HOME = $androidSdk
$env:ANDROID_SDK_ROOT = $androidSdk
$env:Path = "$jdkDir\bin;$gradleDir\bin;$cmdlineLatest\bin;$androidSdk\platform-tools;$env:Path"

$licensesDir = Join-Path $androidSdk "licenses"
New-Item -ItemType Directory -Force -Path $licensesDir | Out-Null

Write-Host "Accepting Android SDK licenses"
$yes = "y`n" * 100
$yes | & (Join-Path $cmdlineLatest "bin/sdkmanager.bat") --sdk_root=$androidSdk --licenses | Out-Host

Write-Host "Installing Android SDK packages"
& (Join-Path $cmdlineLatest "bin/sdkmanager.bat") --sdk_root=$androidSdk `
    "platform-tools" `
    "platforms;android-35" `
    "build-tools;35.0.0" | Out-Host

@"
sdk.dir=$($androidSdk -replace '\\','\\')
"@ | Set-Content -LiteralPath (Join-Path $root "local.properties") -Encoding UTF8

Write-Host "Toolchain ready"
& (Join-Path $jdkDir "bin/java.exe") -version
Write-Host "ANDROID_HOME=$androidSdk"
& (Join-Path $gradleDir "bin/gradle.bat") --version
