$ErrorActionPreference = "Stop"

& (Join-Path $PSScriptRoot "build.ps1")

& java -cp (Join-Path $PSScriptRoot "out") com.example.notify.web.WebServer @args
exit $LASTEXITCODE
