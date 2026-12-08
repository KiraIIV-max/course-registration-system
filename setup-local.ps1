$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (Test-Path .env) { throw '.env already exists. Keep your existing credentials or move the file before regenerating.' }
function New-Secret([int]$length = 32) {
    $bytes = New-Object byte[] $length
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    return [Convert]::ToBase64String($bytes)
}
$adminEmail = Read-Host 'Admin email'
if ($adminEmail -notmatch '^[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}$') { throw 'Invalid email' }
$adminPassword = 'Admin!' + (New-Secret 18)
@(
'DB_USERNAME=auth_user', "DB_PASSWORD=$(New-Secret)",
'COURSE_DB_USERNAME=course_user', "COURSE_DB_PASSWORD=$(New-Secret)",
'ENROLLMENT_DB_USERNAME=enrollment_user', "ENROLLMENT_DB_PASSWORD=$(New-Secret)",
'GRADE_DB_USERNAME=grade_user', "GRADE_DB_PASSWORD=$(New-Secret)",
"JWT_SECRET=$(New-Secret)", "INTERNAL_API_KEY=$(New-Secret)",
'ADMIN_BOOTSTRAP_ENABLED=true', "ADMIN_EMAIL=$adminEmail", "ADMIN_PASSWORD=$adminPassword"
) | Set-Content -Encoding ascii .env
Write-Host 'Created .env. Admin credentials are stored in .env; keep them private.'
