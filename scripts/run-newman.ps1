$ErrorActionPreference = 'Stop'
& node (Join-Path $PSScriptRoot 'newman.cjs')
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
