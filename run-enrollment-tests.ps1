$ErrorActionPreference = "Stop"

$projectRoot = $PSScriptRoot

$enrollmentServicePath = Join-Path `
    $projectRoot `
    "backend\enrollment-service"

$exitCode = 1

$environmentNames = @(
    "DB_URL",
    "DB_USERNAME",
    "DB_PASSWORD",
    "JWT_SECRET",
    "INTERNAL_API_KEY"
)

$originalEnvironment = @{}

foreach ($name in $environmentNames) {

    $originalEnvironment[$name] =
        [Environment]::GetEnvironmentVariable(
            $name,
            "Process"
        )
}

Write-Host ""

Write-Host "========================================"
Write-Host " ENROLLMENT SERVICE AUTOMATED TESTS"
Write-Host "========================================"

Write-Host ""

$securePassword = Read-Host `
    "Enter enrollment_user database password" `
    -AsSecureString

$credential = New-Object `
    System.Management.Automation.PSCredential(
        "enrollment_user",
        $securePassword
    )

try {

    $env:DB_URL = `
        "jdbc:postgresql://localhost:5432/enrollment_test_db"

    $env:DB_USERNAME = "enrollment_user"

    $env:DB_PASSWORD = `
        $credential.GetNetworkCredential().Password

    $bytes = New-Object byte[] 32

    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()

    try {

        $rng.GetBytes($bytes)

    }
    finally {

        $rng.Dispose()
    }

    $env:JWT_SECRET = `
        [Convert]::ToBase64String($bytes)

    $env:INTERNAL_API_KEY = `
        "enrollment-test-key-only"

    Set-Location $enrollmentServicePath

    & .\mvnw.cmd clean test `
        "-Dtest=EnrollmentTest,EnrollmentServiceTest,EnrollmentIntegrationTest" `
        "-Dspring.profiles.active=test" `
        "-Djunit.jupiter.execution.parallel.enabled=false"

    $exitCode = $LASTEXITCODE

    Write-Host ""

    Write-Host "========================================"

    if ($exitCode -eq 0) {

        Write-Host `
            " ALL ENROLLMENT SERVICE TESTS PASSED" `
            -ForegroundColor Green

    }
    else {

        Write-Host `
            " ENROLLMENT SERVICE TESTS FAILED" `
            -ForegroundColor Red
    }

    Write-Host "========================================"

}
finally {

    foreach ($name in $environmentNames) {

        [Environment]::SetEnvironmentVariable(
            $name,
            $originalEnvironment[$name],
            "Process"
        )
    }

    Set-Location $projectRoot
}

exit $exitCode
