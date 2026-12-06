$ErrorActionPreference = "Stop"

$root = $PSScriptRoot
$lib = Join-Path $root "lib"
$version = "1.14.5"
$jar = Join-Path $lib "junit-platform-console-standalone-$version.jar"

if (Test-Path $jar) {
    Write-Host "JUnit $version already available."
    return
}

New-Item -ItemType Directory -Path $lib -Force | Out-Null

$url = "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/$version/junit-platform-console-standalone-$version.jar"
Write-Host "Downloading JUnit $version from Maven Central..."
Invoke-WebRequest -Uri $url -OutFile $jar -UseBasicParsing
Write-Host "Saved to $jar"
