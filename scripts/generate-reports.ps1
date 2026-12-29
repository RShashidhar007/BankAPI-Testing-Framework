$ErrorActionPreference = 'Stop'
if (Test-Path 'C:\Program Files\Java\latest\jdk-21\bin\java.exe') {
    $env:JAVA_HOME = 'C:\Program Files\Java\latest\jdk-21'
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
}
& node (Join-Path $PSScriptRoot 'tasks.cjs') 'generate-reports'
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
