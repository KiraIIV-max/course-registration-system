$ErrorActionPreference = "Stop"

Set-Location $PSScriptRoot

$composeArgs = @(
    "-f", "compose.yaml",
    "-f", "compose.auth.yaml",
    "-f", "compose.course.yaml",
    "-f", "compose.enrollment.yaml"
)

$configJson = & docker compose @composeArgs config --format json

if ($LASTEXITCODE -ne 0) {
    throw "Failed to read Docker Compose configuration."
}

$config = ($configJson -join "`n") | ConvertFrom-Json

$services = @(
    "auth-service",
    "course-service",
    "enrollment-service"
)

$referenceSecret = $null

foreach ($name in $services) {

    $secret = $config.services.$name.environment.JWT_SECRET

    if ([string]::IsNullOrWhiteSpace($secret)) {
        throw "$name JWT_SECRET is missing."
    }

    try {
        $decoded = [Convert]::FromBase64String($secret)
    }
    catch {
        throw "$name JWT_SECRET is not valid Base64."
    }

    if ($decoded.Length -lt 32) {
        throw "$name JWT_SECRET must be at least 256 bits."
    }

    if ($null -eq $referenceSecret) {
        $referenceSecret = $secret
    }
    elseif ($referenceSecret -cne $secret) {
        throw "$name JWT_SECRET does not match."
    }

    Write-Host "$name : JWT CONFIG PASSED" -ForegroundColor Green
    Write-Host "Key size: $($decoded.Length * 8) bits"
}

Write-Host ""
Write-Host "ALL JWT CONFIGURATION CHECKS PASSED" -ForegroundColor Green
