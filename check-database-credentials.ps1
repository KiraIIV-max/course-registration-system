$ErrorActionPreference = "Stop"

Set-Location $PSScriptRoot

$psql = "C:\Program Files\PostgreSQL\18\bin\psql.exe"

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
    @{
        Name = "auth-service"
        Database = "auth_db"
    },
    @{
        Name = "course-service"
        Database = "course_db"
    },
    @{
        Name = "enrollment-service"
        Database = "enrollment_db"
    }
)

$originalPassword = $env:PGPASSWORD

try {

    foreach ($service in $services) {

        $name = $service.Name
        $database = $service.Database

        $environment = $config.services.$name.environment

        $username = $environment.DB_USERNAME
        $password = $environment.DB_PASSWORD

        Write-Host ""
        Write-Host "========================================"
        Write-Host "Service:  $name"
        Write-Host "Database: $database"
        Write-Host "Username: $username"
        Write-Host "JDBC URL: $($environment.DB_URL)"
        Write-Host "========================================"

        if ([string]::IsNullOrEmpty($password)) {

            Write-Host "PASSWORD IS EMPTY" -ForegroundColor Red
            continue
        }

        $env:PGPASSWORD = $password

        & $psql `
            -h localhost `
            -p 5432 `
            -U $username `
            -d $database `
            -w `
            -c "SELECT current_database(), current_user;"

        if ($LASTEXITCODE -ne 0) {

            Write-Host "LOCAL AUTHENTICATION FAILED" `
                -ForegroundColor Red

            continue
        }

        Write-Host "LOCAL AUTHENTICATION PASSED" `
            -ForegroundColor Green

        & docker run --rm `
            -e PGPASSWORD `
            postgres:18-alpine `
            psql `
            -h host.docker.internal `
            -p 5432 `
            -U $username `
            -d $database `
            -w `
            -c "SELECT current_database(), current_user;"

        if ($LASTEXITCODE -eq 0) {

            Write-Host "DOCKER AUTHENTICATION PASSED" `
                -ForegroundColor Green

        } else {

            Write-Host "DOCKER CONNECTION TEST FAILED" `
                -ForegroundColor Red
        }
    }

} finally {

    $env:PGPASSWORD = $originalPassword
}

Write-Host ""
Write-Host "DATABASE DIAGNOSTICS COMPLETED"
