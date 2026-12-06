$ErrorActionPreference = "Stop"

$root = $PSScriptRoot

& (Join-Path $root "build.ps1")
& (Join-Path $root "get-deps.ps1")

$mainOut = Join-Path $root "out"
$testOut = Join-Path $root "out-test"
$lib = Join-Path $root "lib"

$junit = Get-ChildItem -Path $lib -Filter "junit-platform-console-standalone-*.jar" |
    Sort-Object Name -Descending |
    Select-Object -First 1

if (-not $junit) {
    throw "JUnit standalone jar not found in $lib."
}

if (Test-Path $testOut) {
    Remove-Item -Recurse -Force $testOut
}
New-Item -ItemType Directory -Path $testOut | Out-Null

$sources = @(Get-ChildItem -Path (Join-Path $root "src\test\java") -Recurse -Filter *.java |
    Select-Object -ExpandProperty FullName)

if ($sources.Count -eq 0) {
    throw "No test sources found."
}

$separator = [System.IO.Path]::PathSeparator

& javac -cp "$mainOut$separator$($junit.FullName)" -d $testOut $sources
if ($LASTEXITCODE -ne 0) {
    throw "Test compilation failed."
}

& java -jar $junit.FullName execute `
    --class-path "$mainOut$separator$testOut" `
    --scan-class-path `
    --details=tree `
    --disable-ansi-colors `
    --disable-banner `
    --fail-if-no-tests
exit $LASTEXITCODE
