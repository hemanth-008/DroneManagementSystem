$ErrorActionPreference = "Stop"
Set-Location -LiteralPath $PSScriptRoot
. .\java-tools.ps1
$compiler = Find-JavaTool "javac"
$runtime = Find-JavaTool "java"
$classes = Join-Path $PSScriptRoot "build\classes"
$testClasses = Join-Path $PSScriptRoot "build\test-classes"
if (-not (Test-Path -LiteralPath $classes)) { throw "Run .\build.ps1 first." }
New-Item -ItemType Directory -Path $testClasses -Force | Out-Null
$sources = @()
foreach ($file in Get-ChildItem -LiteralPath .\tests -Recurse -Filter "*.java") {
    $sources += $file.FullName
}
& $compiler --release 17 -Xlint:all -cp $classes -d $testClasses @sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& $runtime -cp "$classes;$testClasses" com.smartdrone.tests.TestRunner
exit $LASTEXITCODE
