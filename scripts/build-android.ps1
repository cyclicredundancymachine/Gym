param(
    [string[]] $Tasks = @(':core:test', ':app:assembleDebug', ':app:assembleDebugAndroidTest', ':app:lintDebug'),
    [switch] $Offline
)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$manifestPath = Join-Path $projectRoot '.tooling\toolchain.json'
if (-not (Test-Path -LiteralPath $manifestPath)) {
    throw 'Local Android toolchain is missing. Run scripts/setup-android-toolchain.ps1 first.'
}
$toolchain = Get-Content -LiteralPath $manifestPath -Raw | ConvertFrom-Json
$javaPath = Join-Path $toolchain.javaHome 'bin\java.exe'
$adbPath = Join-Path $toolchain.sdkRoot 'platform-tools\adb.exe'
if (-not (Test-Path -LiteralPath $javaPath)) { throw "JDK missing: $javaPath" }
if (-not (Test-Path -LiteralPath $adbPath)) { throw "Android SDK missing: $adbPath" }
$previousJava = $env:JAVA_HOME
$previousSdk = $env:ANDROID_HOME
$previousSdkRoot = $env:ANDROID_SDK_ROOT
$previousGradle = $env:GRADLE_USER_HOME
$previousAndroidUser = $env:ANDROID_USER_HOME
$previousAndroidPrefs = $env:ANDROID_PREFS_ROOT
$previousJavaOptions = $env:JAVA_TOOL_OPTIONS
$previousTemp = $env:TEMP
$previousTmp = $env:TMP
$previousPath = $env:PATH
try {
    $env:JAVA_HOME = $toolchain.javaHome
    $env:ANDROID_HOME = $toolchain.sdkRoot
    $env:ANDROID_SDK_ROOT = $toolchain.sdkRoot
    $env:GRADLE_USER_HOME = Join-Path $projectRoot '.tooling\gradle-cache'
    $env:ANDROID_USER_HOME = Join-Path $projectRoot '.tooling\android-user-home'
    $env:ANDROID_PREFS_ROOT = $null
    $env:TEMP = Join-Path $projectRoot '.tooling\temp'
    $env:TMP = $env:TEMP
    $javaUserRoot = Join-Path $projectRoot '.tooling\java-user-home'
    foreach ($directory in @($env:ANDROID_USER_HOME, $env:TEMP, $javaUserRoot)) {
        [IO.Directory]::CreateDirectory($directory) | Out-Null
    }
    $env:JAVA_TOOL_OPTIONS = '-Duser.home="' + $javaUserRoot + '" -Djava.io.tmpdir="' + $env:TEMP + '"'
    $env:PATH = (Join-Path $toolchain.javaHome 'bin') + ';' + $previousPath
    $arguments = @('--no-daemon', '--console=plain', '--stacktrace', '-p',
        (Join-Path $projectRoot 'android'), '--project-cache-dir',
        (Join-Path $projectRoot '.tooling\project-cache')) + $Tasks
    if ($Offline) { $arguments += '--offline' }
    & (Join-Path $projectRoot 'android\gradlew.bat') @arguments
    if ($LASTEXITCODE -ne 0) { throw "Gradle failed with exit code $LASTEXITCODE" }
} finally {
    $env:JAVA_HOME = $previousJava
    $env:ANDROID_HOME = $previousSdk
    $env:ANDROID_SDK_ROOT = $previousSdkRoot
    $env:GRADLE_USER_HOME = $previousGradle
    $env:ANDROID_USER_HOME = $previousAndroidUser
    $env:ANDROID_PREFS_ROOT = $previousAndroidPrefs
    $env:JAVA_TOOL_OPTIONS = $previousJavaOptions
    $env:TEMP = $previousTemp
    $env:TMP = $previousTmp
    $env:PATH = $previousPath
}
