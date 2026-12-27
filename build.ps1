$ErrorActionPreference = 'Stop'
$GradleVersion = '8.14.3'
$GradleHome = Join-Path $env:LOCALAPPDATA "FlowerPoter\gradle-$GradleVersion"
$GradleExe = Join-Path $GradleHome 'bin\gradle.bat'

if (-not (Test-Path $GradleExe)) {
    New-Item -ItemType Directory -Force -Path (Split-Path $GradleHome) | Out-Null
    $Zip = Join-Path $env:TEMP "gradle-$GradleVersion-bin.zip"
    Write-Host "Downloading Gradle $GradleVersion ..."
    Invoke-WebRequest "https://services.gradle.org/distributions/gradle-$GradleVersion-bin.zip" -OutFile $Zip
    Expand-Archive -Path $Zip -DestinationPath (Split-Path $GradleHome) -Force
}

& $GradleExe --no-daemon build
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host "Build complete: build\libs\flower-poter-$((Get-Content gradle.properties | Select-String '^mod_version=').ToString().Split('=')[1]).jar"
