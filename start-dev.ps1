# SmartQA Development Environment Startup Script

Write-Host "===================================" -ForegroundColor Cyan
Write-Host "SmartQA Development Environment" -ForegroundColor Cyan
Write-Host "===================================" -ForegroundColor Cyan
Write-Host ""

# 1. Start Redis
Write-Host "[1/4] Starting Redis..." -ForegroundColor Yellow
Start-Process -FilePath "D:\develop\redis\redis-server.exe" -WindowStyle Minimized
Start-Sleep -Seconds 2

# 2. Start Backend
Write-Host "[2/4] Starting Backend (Spring Boot)..." -ForegroundColor Yellow
$backendPath = "D:\develop\projects\smartqa"
Start-Process -FilePath "powershell" -ArgumentList "-NoExit", "-Command", "cd '$backendPath'; `$env:JAVA_HOME='D:\develop\jdk-21'; D:\develop\maven\bin\mvn.cmd spring-boot:run" -WindowStyle Normal
Start-Sleep -Seconds 5

# 3. Start Frontend
Write-Host "[3/4] Starting Frontend (Vue3)..." -ForegroundColor Yellow
$frontendPath = "D:\develop\projects\smartqa\frontend"
Start-Process -FilePath "powershell" -ArgumentList "-NoExit", "-Command", "cd '$frontendPath'; npm run dev" -WindowStyle Normal
Start-Sleep -Seconds 3

# 4. Open browser
Write-Host "[4/4] Opening browser..." -ForegroundColor Yellow
Start-Process "http://localhost:5173"

Write-Host ""
Write-Host "===================================" -ForegroundColor Green
Write-Host "All services started!" -ForegroundColor Green
Write-Host "===================================" -ForegroundColor Green
Write-Host ""
Write-Host "Backend:  http://localhost:8080/api" -ForegroundColor Cyan
Write-Host "Frontend: http://localhost:5173" -ForegroundColor Cyan
Write-Host ""
Write-Host "Press any key to exit..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")