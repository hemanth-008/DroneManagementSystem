$ErrorActionPreference = "Stop"
Set-Location -LiteralPath $PSScriptRoot
. .\java-tools.ps1
$runtime = Find-JavaTool "java"
$classes = Join-Path $PSScriptRoot "build\classes"
if (-not (Test-Path -LiteralPath $classes)) { throw "Run .\build.ps1 first." }
& $runtime -cp $classes com.smartdrone.app.Main
exit $LASTEXITCODE
