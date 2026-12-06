$ErrorActionPreference = "Stop"

$root = $PSScriptRoot
$out = Join-Path $root "out"

if (Test-Path $out) {
    Remove-Item -Recurse -Force $out
}
New-Item -ItemType Directory -Path $out | Out-Null

$sources = @(Get-ChildItem -Path (Join-Path $root "src\main\java") -Recurse -Filter *.java |
    Select-Object -ExpandProperty FullName)

if ($sources.Count -eq 0) {
    throw "No Java sources found."
}

& javac -d $out $sources
if ($LASTEXITCODE -ne 0) {
    throw "Compilation failed."
}

Write-Host "Compiled $($sources.Count) source files to $out"
