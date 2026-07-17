@echo off
:: Nginx Deploy Script

set NGINX_DIR=C:\Users\cyk\Desktop\毕业设计相关\毕业设计相关\cloud-brocade-admin\nginx-1.28.3
set ADMIN_DIR=C:\Users\cyk\Desktop\毕业设计相关\毕业设计相关\cloud-brocade-admin

echo ============================================
echo   Nginx Deploy Tool
echo ============================================
echo.

echo [1/4] Checking Nginx directory...
if not exist "%NGINX_DIR%" (
    echo [ERROR] Nginx directory not found: %NGINX_DIR%
    pause
    exit /b 1
)
echo [OK] Nginx found
echo.

echo [2/4] Copying configuration...
if not exist "%NGINX_DIR%\conf\conf.d" mkdir "%NGINX_DIR%\conf\conf.d"
copy /Y "%ADMIN_DIR%\nginx.conf" "%NGINX_DIR%\conf\conf.d\yunjin-admin.conf" >nul
echo [OK] Configuration copied
echo.

echo [3/4] Copying static files...
if not exist "%NGINX_DIR%\html\admin" mkdir "%NGINX_DIR%\html\admin"
xcopy /E /Y "%ADMIN_DIR%\*.html" "%NGINX_DIR%\html\admin\" >nul 2>&1
xcopy /E /Y "%ADMIN_DIR%\css" "%NGINX_DIR%\html\admin\css\" >nul 2>&1
xcopy /E /Y "%ADMIN_DIR%\js" "%NGINX_DIR%\html\admin\js\" >nul 2>&1
xcopy /E /Y "%ADMIN_DIR%\pages" "%NGINX_DIR%\html\admin\pages\" >nul 2>&1
echo [OK] Static files copied
echo.

echo [4/4] Testing configuration...
"%NGINX_DIR%\nginx.exe" -t -p "%NGINX_DIR%"
if %errorlevel% neq 0 (
    echo [ERROR] Configuration test failed
    pause
    exit /b 1
)
echo [OK] Configuration test passed
echo.

echo ============================================
echo [SUCCESS] Deploy completed!
echo.
echo Starting Nginx...
start "" "%NGINX_DIR%\nginx.exe" -p "%NGINX_DIR%"
echo.
echo Access URLs:
echo   Admin: http://localhost/admin
echo   Backend API: http://localhost:8080
echo.
echo Default Account:
echo   Username: admin
echo   Password: 123456
echo ============================================
echo.

timeout /t 2 >nul
start http://localhost/admin

pause