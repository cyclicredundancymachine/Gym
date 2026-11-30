[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$projectRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$toolingRoot = Join-Path $projectRoot '.tooling'
$downloadRoot = Join-Path $toolingRoot 'downloads'
$sdkRoot = Join-Path $toolingRoot 'android-sdk'
$javaHome = Join-Path $toolingRoot 'jdk-21'
$commandLineRoot = Join-Path $sdkRoot 'cmdline-tools\15859902'
$manifestPath = Join-Path $toolingRoot 'toolchain.json'
$jdkVersion = '21.0.13.1+2-LTS'
$jdkUrl = 'https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.13.1%2B2/OpenJDK21U-jdk_x64_windows_hotspot_21.0.13.1_2.zip'
$jdkSha256 = 'bbebea1469996b276683c9299c227b294f85c847039c82633218186a4ad4fbf2'
$sdkUrl = 'https://dl.google.com/android/repository/commandlinetools-win-15859902_latest.zip'
$sdkSha256 = '90ae805d20434428bffcb699c290860f19bb5f66a67e6b330067e3de801fb04a'

function Assert-ToolingPath([string]$Path) {
    $resolved = [IO.Path]::GetFullPath($Path)
    if (-not $resolved.StartsWith($toolingRoot + [IO.Path]::DirectorySeparatorChar, [StringComparison]::OrdinalIgnoreCase)) {
        throw "Tool destination is outside the workspace tooling directory: $resolved"
    }
    return $resolved
}

function Get-VerifiedArchive([string]$Url, [string]$Name, [string]$Sha256) {
    $destination = Assert-ToolingPath (Join-Path $downloadRoot $Name)
    if (Test-Path -LiteralPath $destination) {
        if ((Get-FileHash -LiteralPath $destination -Algorithm SHA256).Hash -ine $Sha256) {
            throw "Existing download checksum differs; preserving file: $destination"
        }
        Write-Host "Using verified cached archive: $Name"
        return $destination
    }
    $candidate = Get-ChildItem -LiteralPath $downloadRoot -File |
        Where-Object { $_.Name.StartsWith($Name + '.', [StringComparison]::OrdinalIgnoreCase) -and $_.Name.EndsWith('.partial') } |
        Sort-Object Length -Descending | Select-Object -First 1
    $partial = if ($candidate) { Assert-ToolingPath $candidate.FullName } else {
        Assert-ToolingPath ($destination + '.' + [guid]::NewGuid().ToString('N') + '.partial')
    }
    Write-Host "Downloading/resuming $Name"
    $headers = & curl.exe --fail --head --location --connect-timeout 10 --max-time 30 --silent --show-error $Url
    if ($LASTEXITCODE -ne 0) { throw "Cannot inspect download: $Name" }
    $lengthHeader = @($headers | Where-Object { $_ -match '^Content-Length:\s*(\d+)' }) | Select-Object -Last 1
    if (-not $lengthHeader) { throw "Server omitted download length: $Name" }
    $length = [long]($lengthHeader -replace '^Content-Length:\s*','').Trim()
    $offset = if (Test-Path -LiteralPath $partial) { (Get-Item -LiteralPath $partial).Length } else { 0L }
    if ($offset -gt $length) { throw 'Partial file exceeds server length; preserved.' }
    while ($offset -lt $length) {
        $end = [Math]::Min($offset + 4194304 - 1, $length - 1)
        $chunk = Assert-ToolingPath ($partial + '.' + [guid]::NewGuid().ToString('N') + '.chunk')
        & curl.exe --fail --location --range "$offset-$end" --connect-timeout 10 --max-time 90 --silent --show-error --output $chunk $Url
        if ($LASTEXITCODE -ne 0) { throw "Chunk download failed: $Name. Verified progress preserved." }
        if ((Get-Item -LiteralPath $chunk).Length -ne ($end - $offset + 1)) { throw 'Unexpected range length; preserving files.' }
        $inputStream = [IO.File]::OpenRead($chunk)
        $outputStream = [IO.File]::Open($partial, [IO.FileMode]::Append, [IO.FileAccess]::Write)
        try { $inputStream.CopyTo($outputStream) } finally { $inputStream.Dispose(); $outputStream.Dispose() }
        Remove-Item -LiteralPath $chunk
        $offset = $end + 1
        Write-Host "$Name : $offset / $length bytes"
    }
    if ((Get-FileHash -LiteralPath $partial -Algorithm SHA256).Hash -ine $Sha256) {
        throw "Downloaded archive checksum mismatch: $partial"
    }
    Move-Item -LiteralPath $partial -Destination $destination
    Write-Host "SHA-256 verified: $Name"
    return $destination
}

function Expand-NewArchive([string]$Archive) {
    $stagingRoot = Assert-ToolingPath (Join-Path $toolingRoot ('staging\' + [guid]::NewGuid().ToString('N')))
    [IO.Directory]::CreateDirectory($stagingRoot) | Out-Null
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $zip = [IO.Compression.ZipFile]::OpenRead($Archive)
    try {
        foreach ($entry in $zip.Entries) {
            $target = [IO.Path]::GetFullPath((Join-Path $stagingRoot $entry.FullName))
            if (-not $target.StartsWith($stagingRoot + '\', [StringComparison]::OrdinalIgnoreCase)) { throw 'Unsafe archive path.' }
        }
    } finally { $zip.Dispose() }
    [IO.Compression.ZipFile]::ExtractToDirectory($Archive, $stagingRoot)
    return $stagingRoot
}

foreach ($path in @($toolingRoot, $downloadRoot, $sdkRoot, (Join-Path $toolingRoot 'logs'), (Join-Path $toolingRoot 'temp'), (Join-Path $toolingRoot 'android-user-home'), (Join-Path $toolingRoot 'java-user-home'))) {
    [IO.Directory]::CreateDirectory($path) | Out-Null
}

$jdkArchive = Get-VerifiedArchive $jdkUrl 'OpenJDK21U-jdk_x64_windows_hotspot_21.0.13.1_2.zip' $jdkSha256
if (-not (Test-Path -LiteralPath $javaHome)) {
    $stage = Expand-NewArchive $jdkArchive
    $jdkDirectory = @(Get-ChildItem -LiteralPath $stage -Directory)
    if ($jdkDirectory.Count -ne 1 -or -not (Test-Path -LiteralPath (Join-Path $jdkDirectory[0].FullName 'bin\java.exe'))) { throw 'Unexpected JDK archive layout.' }
    $source = Assert-ToolingPath $jdkDirectory[0].FullName
    $destination = Assert-ToolingPath $javaHome
    Move-Item -LiteralPath $source -Destination $destination
}
if (-not (Test-Path -LiteralPath (Join-Path $javaHome 'bin\java.exe'))) { throw 'Existing JDK directory is incomplete; preserved.' }

$sdkArchive = Get-VerifiedArchive $sdkUrl 'commandlinetools-win-15859902_latest.zip' $sdkSha256
if (-not (Test-Path -LiteralPath $commandLineRoot)) {
    $stage = Expand-NewArchive $sdkArchive
    $source = Assert-ToolingPath (Join-Path $stage 'cmdline-tools')
    if (-not (Test-Path -LiteralPath (Join-Path $source 'bin\sdkmanager.bat'))) { throw 'Unexpected SDK archive layout.' }
    [IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($commandLineRoot)) | Out-Null
    $destination = Assert-ToolingPath $commandLineRoot
    Move-Item -LiteralPath $source -Destination $destination
}
$sdkManager = Join-Path $commandLineRoot 'bin\sdkmanager.bat'
if (-not (Test-Path -LiteralPath $sdkManager)) { throw 'Existing command-line tools directory is incomplete; preserved.' }

$environmentNames = @('JAVA_HOME', 'ANDROID_HOME', 'ANDROID_SDK_ROOT', 'ANDROID_USER_HOME', 'ANDROID_PREFS_ROOT', 'JAVA_TOOL_OPTIONS', 'TEMP', 'TMP')
$oldEnvironment = @{}
foreach ($name in $environmentNames) { $oldEnvironment[$name] = [Environment]::GetEnvironmentVariable($name, 'Process') }
try {
    $env:JAVA_HOME = $javaHome
    $env:ANDROID_HOME = $sdkRoot
    $env:ANDROID_SDK_ROOT = $sdkRoot
    $env:ANDROID_USER_HOME = Join-Path $toolingRoot 'android-user-home'
    $env:ANDROID_PREFS_ROOT = $null
    $env:TEMP = Join-Path $toolingRoot 'temp'
    $env:TMP = $env:TEMP
    $env:JAVA_TOOL_OPTIONS = '-Duser.home="' + (Join-Path $toolingRoot 'java-user-home') + '" -Djava.io.tmpdir="' + $env:TEMP + '"'
    Write-Host 'Validating portable JDK runtime.'
    & (Join-Path $javaHome 'bin\java.exe') -version
    if ($LASTEXITCODE -ne 0) { throw 'JDK runtime validation failed.' }
    Write-Host 'Accepting standard free Android SDK licenses for the authorized workspace-local installation.'
    (1..100 | ForEach-Object { 'y' }) | & $sdkManager "--sdk_root=$sdkRoot" --licenses 2>&1 | Set-Content -LiteralPath (Join-Path $toolingRoot 'logs\sdk-licenses.log')
    if ($LASTEXITCODE -ne 0) { throw 'SDK license acceptance failed; inspect .tooling/logs/sdk-licenses.log.' }
    Write-Host 'Installing platform-tools, platforms;android-36 and build-tools;36.0.0.'
    (1..100 | ForEach-Object { 'y' }) | & $sdkManager "--sdk_root=$sdkRoot" 'platform-tools' 'platforms;android-36' 'build-tools;36.0.0' 2>&1 | Set-Content -LiteralPath (Join-Path $toolingRoot 'logs\sdk-install.log')
    if ($LASTEXITCODE -ne 0) { throw 'SDK package installation failed; inspect .tooling/logs/sdk-install.log.' }
    & $sdkManager "--sdk_root=$sdkRoot" --list_installed 2>&1 | Set-Content -LiteralPath (Join-Path $toolingRoot 'logs\sdk-installed.log')
    if ($LASTEXITCODE -ne 0) { throw 'SDK package inventory failed.' }
    foreach ($required in @('platform-tools\adb.exe', 'platforms\android-36\android.jar', 'build-tools\36.0.0\aapt2.exe', 'build-tools\36.0.0\apksigner.bat')) {
        if (-not (Test-Path -LiteralPath (Join-Path $sdkRoot $required))) { throw "Installed SDK missing $required" }
    }
    $manifest = [ordered]@{
        schemaVersion = 1
        installedAtUtc = [DateTime]::UtcNow.ToString('o')
        javaHome = $javaHome
        sdkRoot = $sdkRoot
        javaVersion = $jdkVersion
        commandLineToolsBuild = '15859902'
        compileSdk = 36
        buildTools = '36.0.0'
        recommendedAgp = '8.11.1'
        recommendedGradle = '8.13'
        recommendedKotlin = '2.2.21'
        jvmTarget = 17
        sdkPackages = @('platform-tools', 'platforms;android-36', 'build-tools;36.0.0')
        downloads = @(
            @{ name = [IO.Path]::GetFileName($jdkArchive); url = $jdkUrl; sha256 = $jdkSha256 },
            @{ name = [IO.Path]::GetFileName($sdkArchive); url = $sdkUrl; sha256 = $sdkSha256 }
        )
        licenseAcceptance = 'Standard free SDK licenses accepted through sdkmanager --licenses as part of the authorized local install; records remain under android-sdk/licenses.'
        scope = 'Workspace-local only; no user or machine environment persistence; no Android Studio or system package installation.'
        sources = @('https://api.adoptium.net/v3/assets/latest/21/hotspot?architecture=x64&heap_size=normal&image_type=jdk&jvm_impl=hotspot&os=windows&vendor=eclipse', 'https://developer.android.com/studio', 'https://developer.android.com/tools/sdkmanager', 'https://developer.android.com/build/releases/agp-8-11-0-release-notes', 'https://kotlinlang.org/docs/gradle-configure-project.html')
    }
    $json = $manifest | ConvertTo-Json -Depth 8
    [IO.File]::WriteAllText($manifestPath, $json, [Text.UTF8Encoding]::new($false))
    $saved = Get-Content -LiteralPath $manifestPath -Raw | ConvertFrom-Json
    if ($saved.javaHome -ne $javaHome -or $saved.sdkRoot -ne $sdkRoot) { throw 'Manifest readback mismatch.' }
    Write-Host "Toolchain ready. Verified manifest: $manifestPath"
} finally {
    foreach ($name in $environmentNames) { [Environment]::SetEnvironmentVariable($name, $oldEnvironment[$name], 'Process') }
}
