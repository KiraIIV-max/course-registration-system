$ErrorActionPreference = "Stop"

$originalLocation = Get-Location

try {

    Set-Location (
        Join-Path $PSScriptRoot "backend\course-service"
    )

    $env:DB_USERNAME = "course_user"

    $securePassword = Read-Host `
        "Enter course_user database password" `
        -AsSecureString

    $credential = [System.Management.Automation.PSCredential]::new(
        $env:DB_USERNAME,
        $securePassword
    )

    $env:DB_PASSWORD = $credential.GetNetworkCredential().Password

    $env:DB_URL = "jdbc:postgresql://localhost:5432/course_test_db"

    Write-Host ""
    Write-Host "========================================"
    Write-Host " Running Course Service Tests"
    Write-Host "========================================"
    Write-Host ""

    & .\mvnw.cmd test `
        "-Dtest=CourseServiceTest,CourseIntegrationTest,CourseSearchIntegrationTest" `
        "-Djunit.jupiter.execution.parallel.enabled=false"

    if ($LASTEXITCODE -ne 0) {

        throw "Course Service tests failed."
    }

    Write-Host ""
    Write-Host "========================================" -ForegroundColor Green
    Write-Host " ALL COURSE SERVICE TESTS PASSED" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green

} finally {

    Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue

    Remove-Item Env:DB_USERNAME -ErrorAction SilentlyContinue

    Remove-Item Env:DB_URL -ErrorAction SilentlyContinue

    Set-Location $originalLocation
}