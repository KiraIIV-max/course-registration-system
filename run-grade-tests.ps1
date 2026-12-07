$ErrorActionPreference = "Stop"

$projectRoot = $PSScriptRoot

$serviceDirectory = Join-Path `
    $projectRoot `
    "backend/grade-service"

$environmentVariables = @(

    "DB_URL",

    "DB_USERNAME",

    "DB_PASSWORD",

    "JWT_SECRET"
)

$previousValues = @{}

foreach ($name in $environmentVariables) {

    $previousValues[$name] =
        [Environment]::GetEnvironmentVariable(
            $name,
            "Process"
        )
}

$pointer = [IntPtr]::Zero

$locationPushed = $false

$exitCode = 1

try {

    Write-Host ""
    Write-Host "========================================"
    Write-Host " GRADE SERVICE AUTOMATED TESTS"
    Write-Host "========================================"

    $securePassword = Read-Host `
        "Enter PostgreSQL password for grade_user" `
        -AsSecureString

    $pointer = `
        [Runtime.InteropServices.Marshal]::SecureStringToBSTR(
            $securePassword
        )

    $plainPassword = `
        [Runtime.InteropServices.Marshal]::PtrToStringBSTR(
            $pointer
        )

    if ([string]::IsNullOrWhiteSpace($plainPassword)) {

        throw "Database password cannot be empty."
    }

    $env:DB_URL = `
        "jdbc:postgresql://localhost:5432/grade_test_db"

    $env:DB_USERNAME = "grade_user"

    $env:DB_PASSWORD = $plainPassword

    # Generate an isolated JWT secret for testing.

    $randomBytes = New-Object byte[] 32

    $randomGenerator = `
        [System.Security.Cryptography.RandomNumberGenerator]::Create()

    try {

        $randomGenerator.GetBytes($randomBytes)

    } finally {

        $randomGenerator.Dispose()
    }

    $env:JWT_SECRET = `
        [Convert]::ToBase64String($randomBytes)

    Write-Host ""
    Write-Host "Database: grade_test_db"
    Write-Host "Database user: grade_user"
    Write-Host "Spring profile: test"
    Write-Host ""

    Push-Location $serviceDirectory

    $locationPushed = $true

    & .\mvnw.cmd clean test `
        "-Dtest=GradeTest,GradeServiceTest,GradeIntegrationTest" `
        "-Dspring.profiles.active=test" `
        "-Dspring.datasource.url=jdbc:postgresql://localhost:5432/grade_test_db" `
        "-Dspring.datasource.username=grade_user" `
        "-Djunit.jupiter.execution.parallel.enabled=false"

    $exitCode = $LASTEXITCODE

    if ($exitCode -ne 0) {

        Write-Host ""
        Write-Host "GRADE SERVICE TESTS FAILED" `
            -ForegroundColor Red

    } else {

        Write-Host ""
        Write-Host "========================================"

        Write-Host " ALL GRADE SERVICE TESTS PASSED" `
            -ForegroundColor Green

        Write-Host "========================================"
    }

} catch {

    Write-Host "Grade test execution failed." `
        -ForegroundColor Red

    $exitCode = 1

} finally {

    if ($locationPushed) {

        Pop-Location
    }

    foreach ($name in $environmentVariables) {

        [Environment]::SetEnvironmentVariable(

            $name,

            $previousValues[$name],

            "Process"
        )
    }

    if ($pointer -ne [IntPtr]::Zero) {

        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR(
            $pointer
        )
    }

    $plainPassword = $null
}

exit $exitCode
