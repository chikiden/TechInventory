$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
if (-not $env:JAVA_HOME) {
    $jbr = Join-Path $env:ProgramFiles 'Android\Android Studio\jbr'
    if (Test-Path (Join-Path $jbr 'bin\java.exe')) { $env:JAVA_HOME = $jbr }
}
if ($env:JAVA_HOME) { $env:PATH = (Join-Path $env:JAVA_HOME 'bin') + ';' + $env:PATH }
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'Set JAVA_HOME to Android Studio jbr (JDK 17 or 21) and add its bin to PATH.' }
$cache = Join-Path $env:LOCALAPPDATA 'TechInventoryGradle'
$gradle = Join-Path $cache 'gradle-8.7\bin\gradle.bat'
if (-not (Test-Path $gradle)) {
    New-Item -ItemType Directory -Force $cache | Out-Null
    $zip = Join-Path $cache 'gradle-8.7-bin.zip'
    Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-8.7-bin.zip' -OutFile $zip
    Expand-Archive $zip $cache -Force
}
$tmp = Join-Path $cache 'wrapper-project'
New-Item -ItemType Directory -Force $tmp | Out-Null
Set-Content (Join-Path $tmp 'settings.gradle') "rootProject.name = 'wrapper-bootstrap'"
& $gradle -p $tmp wrapper --gradle-version 8.7 --distribution-type bin
if ($LASTEXITCODE -ne 0) { throw 'Gradle wrapper generation failed.' }
Copy-Item (Join-Path $tmp 'gradlew') $root -Force
Copy-Item (Join-Path $tmp 'gradlew.bat') $root -Force
Copy-Item (Join-Path $tmp 'gradle\wrapper\*') (Join-Path $root 'gradle\wrapper') -Force
Write-Host 'Wrapper ready. Open TechInventory in Android Studio.'
