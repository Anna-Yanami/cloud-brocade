@echo off
:: Yunjin Admin - Nginx Startup Script

echo ============================================
echo   Yunjin Culture Admin - Nginx Deploy Tool
echo ============================================
echo.

:: Check nginx
where nginx >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Nginx not found. Please install Nginx first.
    echo Download: https://nginx.org/en/download.html
    pause
    exit /b 1
)

echo [1/4] Checking configuration...
if not exist nginx.conf (
    echo [ERROR] nginx.conf not found
    pause
    exit /b 1
)

echo [2/4] Copying configuration...
set NGINX_CONF=C:\nginx\conf\conf.d
if not exist %NGINX_CONF% mkdir %NGINX_CONF%
copy /Y nginx.conf %NGINX_CONF%\yunjin-admin.conf >nul 2>nul

echo [3/4] Testing configuration...
nginx -t
if %errorlevel% neq 0 (
    echo [ERROR] Configuration test failed
    pause
    exit /b 1
)

echo [4/4] Starting Nginx...
start nginx

echo.
echo ============================================
echo [SUCCESS] Nginx started!
echo.
echo Access URLs:
echo   - Admin Panel: http://localhost:8081
 echo   - Backend API: http://localhost:8080
  echo.
    echo Default Account:
     echo   Username: admin
      echo   Password: 123456
       echo ============================================
        echo.

         timeout /t 2 >nul
          start http://localhost:8081

           pause