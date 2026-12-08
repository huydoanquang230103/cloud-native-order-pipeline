$ErrorActionPreference = "Stop"
Push-Location "$PSScriptRoot\.."
try {
  Write-Host "Starting infrastructure (Postgres, Redis, Kafka, LocalStack)..." -ForegroundColor Cyan
  docker compose up -d
  Write-Host "Waiting for containers to report healthy..." -ForegroundColor Cyan
  docker compose ps
} finally {
  Pop-Location
}
