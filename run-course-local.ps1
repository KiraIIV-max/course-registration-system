$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath 'D:\course-registration-system\backend\course-service'
if (-not (Test-Path -LiteralPath '.\mvnw.cmd')) { throw 'Maven wrapper not found.' }
$env:DB_URL = 'jdbc:postgresql://localhost:5432/course_db'
$env:DB_USERNAME = 'course_user'
$env:EUREKA_URL = 'http://localhost:8761/eureka/'
$env:EUREKA_INSTANCE_HOSTNAME = 'host.docker.internal'
try {
    $password = Read-Host 'Enter course_user password' -AsSecureString
    $env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $password).Password
    Remove-Variable password
    $secret = docker exec auth-service printenv JWT_SECRET
    if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace($secret)) {
        throw 'Unable to read JWT secret from running Auth Service.'
    }
    $env:JWT_SECRET = $secret.Trim()
    Remove-Variable secret
    if ([Convert]::FromBase64String($env:JWT_SECRET).Length -lt 32) { throw 'JWT secret is too short.' }
    & .\mvnw.cmd spring-boot:run
    if ($LASTEXITCODE -ne 0) { throw 'Course Service startup failed. Review Maven logs.' }
} finally {
    Remove-Item Env:DB_PASSWORD, Env:JWT_SECRET -ErrorAction SilentlyContinue
}
