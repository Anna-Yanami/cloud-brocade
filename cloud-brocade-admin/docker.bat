@echo off
:: Docker Startup Script

echo ============================================
echo   Yunjin Culture Admin - Docker Deploy
echo ============================================
echo.

:: Check Docker
docker --version >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Docker not found. Please install Docker Desktop.
    echo Download: https://www.docker.com/products/docker-desktop
    pause
    exit /b 1
)

echo [1/3] Building Docker image...
docker-compose -f docker-compose.simple.yml build

echo [2/3] Starting services...
docker-compose -f docker-compose.simple.yml up -d

echo [3/3] Checking status...
timeout /t 3 >nul
docker ps | findstr yunjin-admin-web >nul
if %errorlevel% equ 0 (
    echo.
    echo ============================================
    echo [SUCCESS] Service started!
    echo.
    echo Access URL: http://localhost:8081
    echo.
    echo Default Account:
    echo   Username: admin
    echo   Password: 123456
    echo.
    echo Commands:
    echo   Stop: docker-compose -f docker-compose.simple.yml down
    echo   Logs: docker-compose -f docker-compose.simple.yml logs -f
    echo ============================================
    echo.
    start http://localhost:8081
) else (
    echo [ERROR] Service failed to start
    docker-compose -f docker-compose.simple.yml logs
)

pause