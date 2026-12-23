param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]] $MavenArguments
)

$ErrorActionPreference = 'Stop'
$version = '3.10.3'

# Maven requires a JDK. Look in the common per-user JDK folder if javac is not on PATH.
if (-not (Get-Command javac.exe -ErrorAction SilentlyContinue)) {
    $jdkRoot = Join-Path $env:USERPROFILE '.jdks'
    if (Test-Path -LiteralPath $jdkRoot) {
        $jdk = Get-ChildItem -LiteralPath $jdkRoot -Directory |
            Where-Object { Test-Path -LiteralPath (Join-Path $_.FullName 'bin\javac.exe') } |
            Sort-Object Name -Descending |
            Select-Object -First 1
        if ($jdk) {
            $env:JAVA_HOME = $jdk.FullName
            $env:Path = (Join-Path $jdk.FullName 'bin') + ';' + $env:Path
        }
    }
}

if (-not (Get-Command javac.exe -ErrorAction SilentlyContinue)) {
    Write-Error 'A JDK is required. Install JDK 8 or newer and add bin\javac.exe to PATH.'
    exit 1
}

$cacheRoot = Join-Path $env:LOCALAPPDATA 'Workline\maven'
$mavenCommand = Join-Path $cacheRoot "apache-maven-$version\bin\mvn.cmd"

if (-not (Test-Path -LiteralPath $mavenCommand)) {
    New-Item -ItemType Directory -Force -Path $cacheRoot | Out-Null
    $archive = Join-Path $cacheRoot "apache-maven-$version-bin.zip"
    $url = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$version/apache-maven-$version-bin.zip"
    Write-Host "Downloading Apache Maven $version into the local cache..."
    Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $archive

    $checksumText = (Invoke-WebRequest -UseBasicParsing -Uri "$url.sha512").Content.Trim()
    $expectedHash = ($checksumText -split '\s+')[0].ToLowerInvariant()
    $sha = [System.Security.Cryptography.SHA512]::Create()
    $fileStream = [System.IO.File]::OpenRead($archive)
    try {
        $actualHash = ([BitConverter]::ToString($sha.ComputeHash($fileStream))).Replace('-', '').ToLowerInvariant()
    } finally {
        $fileStream.Dispose()
        $sha.Dispose()
    }
    if ($actualHash -ne $expectedHash) {
        throw 'Maven archive SHA-512 checksum did not match.'
    }

    Expand-Archive -LiteralPath $archive -DestinationPath $cacheRoot -Force
}

& $mavenCommand @MavenArguments
exit $LASTEXITCODE


