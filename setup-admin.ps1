$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrEmpty($env:DB_PASSWORD)) {
    $secure = Read-Host 'PostgreSQL password for DB_USER' -AsSecureString
    $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    try {
        $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer)
    } finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer)
    }
}
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$wrapper = Join-Path $projectRoot 'mvnw.cmd'
& $wrapper -q compile exec:java '-Dexec.mainClass=ru.jobplatform.AdminSetup'
exit $LASTEXITCODE
