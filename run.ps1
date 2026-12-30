param(
    [ValidateRange(1, 60000)][int]$TickMillis = 500,
    [ValidateRange(1, 1000)][int]$TicksPerKm = 6,
    [double]$ChargePerTick = 2.5
)
$ErrorActionPreference = "Stop"
Set-Location -LiteralPath $PSScriptRoot
. .\java-tools.ps1
$runtime = Find-JavaTool "java"
$classes = Join-Path $PSScriptRoot "build\classes"
if (-not (Test-Path -LiteralPath $classes)) { throw "Run .\build.ps1 first." }
& $runtime -cp $classes com.smartdrone.app.Main $TickMillis $TicksPerKm $ChargePerTick
exit $LASTEXITCODE
