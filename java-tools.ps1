function Find-JavaTool {
    param([string]$Name)
    $candidates = @()
    if ($env:JAVA_HOME) {
        $candidates += Join-Path $env:JAVA_HOME "bin\$Name.exe"
    }
    $javaFolder = Join-Path $env:ProgramFiles "Java"
    if (Test-Path -LiteralPath $javaFolder) {
        $jdkFolders = Get-ChildItem -LiteralPath $javaFolder -Directory -Filter "jdk*"
        foreach ($folder in $jdkFolders) {
            $candidates += Join-Path $folder.FullName "bin\$Name.exe"
        }
    }
    foreach ($candidate in $candidates) {
        if (Test-Path -LiteralPath $candidate) {
            return $candidate
        }
    }
    $command = Get-Command "$Name.exe" -ErrorAction SilentlyContinue
    if ($command) {
        return $command.Source
    }
    throw "Java tool $Name was not found. Install a JDK 17 or later and set JAVA_HOME."
}
