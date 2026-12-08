$ErrorActionPreference = "Stop"
Push-Location "$PSScriptRoot\.."
try {
  Write-Host "Stopping and removing Docker Compose stack & volumes..." -ForegroundColor Yellow
  docker compose down -v --remove-orphans

  if (Get-Command kind -ErrorAction SilentlyContinue) {
    $clusters = kind get clusters 2>$null
    if ($clusters -contains "order-lab") {
      Write-Host "Deleting Kind cluster 'order-lab'..." -ForegroundColor Yellow
      kind delete cluster --name order-lab
    }
  }

  Write-Host "Cleanup complete." -ForegroundColor Green
} finally {
  Pop-Location
}
