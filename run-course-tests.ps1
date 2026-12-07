$ErrorActionPreference = "Stop"

$projectRoot = $PSScriptRoot

$courseServicePath = Join-Path `
    $projectRoot `
    "backend\course-service"

$exitCode = 1

$originalEnvironment = @{}

$environmentNames = @(
    "DB_URL",
    "DB_USERNAME",
    "DB_PASSWORD",
    "JWT_SECRET",
    "INTERNAL_API_KEY"
)

foreach ($name in $environmentNames) {
    $originalEnvironment[$name] =
        [Environment]::GetEnvironmentVariable(
            $name,
            "Process"
        )
}

Write-Host ""
Write-Host "========================================"
Write-Host " COURSE SERVICE AUTOMATED TESTS"
Write-Host "========================================"
Write-Host ""

$securePassword = Read-Host `
    "Enter course_user database password" `
    -AsSecureString

$credential = New-Object `
    System.Management.Automation.PSCredential(
        "course_user",
        $securePassword
    )

try {

    $env:DB_URL = `
        "jdbc:postgresql://localhost:5432/course_test_db"

    $env:DB_USERNAME = "course_user"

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
        "course-regression-test-key-only"

    Set-Location $courseServicePath

    & .\mvnw.cmd clean test `
        "-Dtest=CourseServiceTest,CourseIntegrationTest,CourseSearchIntegrationTest,CourseReservationIntegrationTest" `
        "-Djunit.jupiter.execution.parallel.enabled=false"

    $exitCode = $LASTEXITCODE

    Write-Host ""

    Write-Host "========================================"

    if ($exitCode -eq 0) {

        Write-Host " ALL COURSE SERVICE TESTS PASSED" `
            -ForegroundColor Green

    }
    else {

        Write-Host " COURSE SERVICE TESTS FAILED" `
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
