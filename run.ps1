$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

& "$PSScriptRoot\gradlew.bat" lwjgl3:run
if ($LASTEXITCODE -ne 0) { throw 'Game failed to start.' }
