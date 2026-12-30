$ErrorActionPreference = "Stop"
Set-Location -LiteralPath $PSScriptRoot
. .\java-tools.ps1
$compiler = Find-JavaTool "javac"
$classes = Join-Path $PSScriptRoot "build\classes"
New-Item -ItemType Directory -Path $classes -Force | Out-Null
$sources = @()
foreach ($file in Get-ChildItem -LiteralPath .\src -Recurse -Filter "*.java") {
    $sources += $file.FullName
}
if ($sources.Count -eq 0) { throw "No Java sources found." }
& $compiler --release 17 -Xlint:all -d $classes @sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host "Build completed."
