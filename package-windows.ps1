$ErrorActionPreference = "Stop"
Set-Location -LiteralPath $PSScriptRoot
. .\java-tools.ps1

$compiler = Find-JavaTool "javac"
$jar = Find-JavaTool "jar"
$packager = Find-JavaTool "jpackage"
$work = Join-Path $PSScriptRoot ("build\package-work-" + [guid]::NewGuid().ToString("N"))
$classes = Join-Path $work "classes"
$input = Join-Path $work "input"
$dist = Join-Path $PSScriptRoot "dist"
New-Item -ItemType Directory -Path $classes, $input, $dist -Force | Out-Null

$sources = @(Get-ChildItem -LiteralPath .\src -Recurse -Filter "*.java" | ForEach-Object { $_.FullName })
if ($sources.Count -eq 0) { throw "No Java sources found." }
& $compiler --release 17 -Xlint:all -encoding UTF-8 -d $classes @sources
if ($LASTEXITCODE -ne 0) { throw "Java compilation failed." }

$appJar = Join-Path $input "smart-drone.jar"
& $jar --create --file $appJar --main-class com.smartdrone.app.Main -C $classes .
if ($LASTEXITCODE -ne 0) { throw "JAR creation failed." }

& $packager --type app-image --name SmartDrone --app-version 1.0.0 --input $input `
    --dest $work --main-jar smart-drone.jar --main-class com.smartdrone.app.Main `
    --java-options '-Dsmartdrone.dataDir=$APPDIR/../data'
if ($LASTEXITCODE -ne 0) { throw "Windows application packaging failed." }

$image = Join-Path $work "SmartDrone"
$zip = Join-Path $dist "SmartDrone-Windows.zip"
Compress-Archive -LiteralPath $image -DestinationPath $zip -Force
Write-Host "Portable Windows package created at $zip"
Write-Host "Unpacked application image is at $image"
